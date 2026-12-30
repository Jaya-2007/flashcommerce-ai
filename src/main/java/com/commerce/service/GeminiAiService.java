package com.commerce.service;

import com.commerce.model.Product;
import com.commerce.model.Review;
import com.commerce.repository.ProductRepository;
import com.commerce.repository.ReviewRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
public class GeminiAiService {

    public record SearchIntent(String category, Double maxPrice, List<String> keywords) {}

    @Value("${gemini.api.key:}")
    private String apiKey;

    private final ProductRepository productRepo;
    private final ReviewRepository reviewRepo;
    private final ObjectMapper mapper = new ObjectMapper();
    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final ConcurrentHashMap<Long, String> summaryCache = new ConcurrentHashMap<>();

    public GeminiAiService(ProductRepository productRepo, ReviewRepository reviewRepo) {
        this.productRepo = productRepo;
        this.reviewRepo = reviewRepo;
    }

    public Map<String, Object> semanticSearch(String userQuery) {
        SearchIntent intent = extractIntentWithGemini(userQuery);
        List<Product> allProducts = productRepo.findAll();

        List<Product> matched = allProducts.stream()
                .filter(p -> intent.maxPrice() == null || intent.maxPrice() <= 0 || p.getPrice() <= intent.maxPrice())
                .filter(p -> intent.category() == null || intent.category().isBlank()
                        || p.getCategory().equalsIgnoreCase(intent.category()))
                .filter(p -> {
                    if (intent.keywords() == null || intent.keywords().isEmpty()) return true;
                    String searchable = (p.getName() + " " + p.getTags() + " " + p.getCategory()).toLowerCase();
                    return intent.keywords().stream().anyMatch(kw -> searchable.contains(kw.toLowerCase()));
                })
                .toList();

        if (matched.isEmpty() && (intent.category() != null || intent.maxPrice() != null)) {
            matched = allProducts.stream()
                    .filter(p -> intent.maxPrice() == null || intent.maxPrice() <= 0 || p.getPrice() <= intent.maxPrice())
                    .filter(p -> intent.category() == null || intent.category().isBlank()
                            || p.getCategory().equalsIgnoreCase(intent.category()))
                    .toList();
        }

        return Map.of(
                "query", userQuery,
                "extractedIntent", intent,
                "count", matched.size(),
                "results", matched
        );
    }

    public Map<String, Object> summarizeReviews(Long productId) {
        if (summaryCache.containsKey(productId)) {
            return Map.of("productId", productId, "cached", true, "summary", summaryCache.get(productId));
        }

        List<Review> reviews = reviewRepo.findByProductId(productId);
        if (reviews.isEmpty()) {
            return Map.of("productId", productId, "cached", false, "summary", "No reviews available yet.");
        }

        String joinedReviews = reviews.stream()
                .map(r -> "- (" + r.getRating() + "/5) " + r.getComment())
                .collect(Collectors.joining("\n"));

        String prompt = "Summarize these customer reviews into 'Top Pros' and 'Top Cons' in 4 short bullet points:\n" + joinedReviews;
        String aiSummary = callGeminiText(prompt);

        if (aiSummary == null || aiSummary.isBlank()) {
            double avg = reviews.stream().mapToInt(Review::getRating).average().orElse(4.0);
            aiSummary = String.format("Average Rating: %.1f/5 across %d reviews. Highlight: %s",
                    avg, reviews.size(), reviews.get(0).getComment());
        }

        summaryCache.put(productId, aiSummary);
        return Map.of("productId", productId, "cached", false, "summary", aiSummary);
    }

    private SearchIntent extractIntentWithGemini(String query) {
        String systemPrompt = """
                Convert this shopping query into strict JSON with keys:
                "category" (one of: Electronics, Footwear, Bags, Home & Kitchen, Apparel, Fitness, or null),
                "maxPrice" (number in INR or null),
                "keywords" (array of 1-3 short lowercase search terms).
                Query: """ + query;

        String rawJson = callGeminiJson(systemPrompt);
        if (rawJson != null) {
            try {
                JsonNode node = mapper.readTree(rawJson);
                String cat = node.hasNonNull("category") ? node.get("category").asText() : null;
                Double price = node.hasNonNull("maxPrice") ? node.get("maxPrice").asDouble() : null;
                List<String> kws = new ArrayList<>();
                if (node.has("keywords") && node.get("keywords").isArray()) {
                    node.get("keywords").forEach(k -> kws.add(k.asText()));
                }
                return new SearchIntent(cat, price, kws);
            } catch (Exception ignored) {}
        }
        return fallbackParser(query);
    }

    private String callGeminiJson(String prompt) {
        return sendGeminiRequest(prompt, true);
    }

    private String callGeminiText(String prompt) {
        return sendGeminiRequest(prompt, false);
    }

    private String sendGeminiRequest(String prompt, boolean jsonMode) {
        if (apiKey == null || apiKey.isBlank() || apiKey.equals("YOUR_GEMINI_API_KEY")) {
            return null;
        }
        try {
            String url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=" + apiKey;
            Map<String, Object> bodyMap = new HashMap<>();
            bodyMap.put("contents", List.of(Map.of("parts", List.of(Map.of("text", prompt)))));
            if (jsonMode) {
                bodyMap.put("generationConfig", Map.of("responseMimeType", "application/json"));
            }

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(bodyMap)))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 200) {
                JsonNode root = mapper.readTree(response.body());
                return root.path("candidates").get(0).path("content").path("parts").get(0).path("text").asText();
            }
        } catch (Exception ignored) {}
        return null;
    }

    private SearchIntent fallbackParser(String query) {
        String q = query.toLowerCase();
        Double maxPrice = null;
        for (String token : q.replaceAll("[^0-9 ]", " ").trim().split("\\s+")) {
            if (!token.isEmpty()) {
                try { maxPrice = Double.parseDouble(token); } catch (NumberFormatException ignored) {}
            }
        }
        String category = null;
        if (q.contains("shoe") || q.contains("running") || q.contains("casual")) category = "Footwear";
        else if (q.contains("headphone") || q.contains("laptop") || q.contains("phone") || q.contains("watch") || q.contains("mouse") || q.contains("keyboard")) category = "Electronics";
        else if (q.contains("bag") || q.contains("backpack") || q.contains("luggage")) category = "Bags";
        else if (q.contains("shirt") || q.contains("kurta") || q.contains("jeans")) category = "Apparel";
        else if (q.contains("yoga") || q.contains("mat")) category = "Fitness";

        List<String> kws = Arrays.stream(q.split("\\s+"))
                .filter(w -> w.length() > 3 && !List.of("under", "below", "with", "good", "best", "shoes").contains(w))
                .limit(2).toList();
        return new SearchIntent(category, maxPrice, kws);
    }
}
