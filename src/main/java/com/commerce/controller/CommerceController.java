package com.commerce.controller;

import com.commerce.model.CustomerOrder;
import com.commerce.model.Product;
import com.commerce.model.Review;
import com.commerce.repository.OrderRepository;
import com.commerce.repository.ProductRepository;
import com.commerce.repository.ReviewRepository;
import com.commerce.service.CheckoutService;
import com.commerce.service.GeminiAiService;
import com.commerce.service.RateLimiterService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class CommerceController {

    public record CheckoutRequest(Long userId, Long productId, int quantity, String city) {}
    public record AiSearchRequest(String query) {}

    private final ProductRepository productRepo;
    private final ReviewRepository reviewRepo;
    private final OrderRepository orderRepo;
    private final CheckoutService checkoutService;
    private final RateLimiterService rateLimiter;
    private final GeminiAiService geminiAiService;

    public CommerceController(ProductRepository productRepo, ReviewRepository reviewRepo,
                              OrderRepository orderRepo, CheckoutService checkoutService,
                              RateLimiterService rateLimiter, GeminiAiService geminiAiService) {
        this.productRepo = productRepo;
        this.reviewRepo = reviewRepo;
        this.orderRepo = orderRepo;
        this.checkoutService = checkoutService;
        this.rateLimiter = rateLimiter;
        this.geminiAiService = geminiAiService;
    }

    @GetMapping("/products")
    public List<Product> getAllProducts() {
        return productRepo.findAll();
    }

    @PostMapping("/products/ai-search")
    public Map<String, Object> aiSearch(@RequestBody AiSearchRequest req) {
        return geminiAiService.semanticSearch(req.query());
    }

    @GetMapping("/products/{id}/reviews")
    public List<Review> getProductReviews(@PathVariable Long id) {
        return reviewRepo.findByProductId(id);
    }

    @GetMapping("/products/{id}/summary")
    public Map<String, Object> getReviewSummary(@PathVariable Long id) {
        return geminiAiService.summarizeReviews(id);
    }

    @GetMapping("/orders")
    public List<CustomerOrder> getAllOrders() {
        return orderRepo.findAll();
    }

    @PostMapping("/orders/checkout")
    public ResponseEntity<?> checkout(@RequestBody CheckoutRequest req) {
        if (!rateLimiter.isAllowed(req.userId())) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .body(Map.of("error", "Rate limit exceeded (Max 5 checkout attempts per 10s)."));
        }
        try {
            CustomerOrder order = checkoutService.processCheckout(
                    req.userId(), req.productId(), req.quantity(), req.city()
            );
            return ResponseEntity.ok(order);
        } catch (IllegalStateException | IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/orders/{id}/return/advance")
    public ResponseEntity<?> advanceReturnStatus(@PathVariable Long id) {
        CustomerOrder order = orderRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Order not found"));

        String current = order.getStatus() == null ? "CONFIRMED" : order.getStatus().toUpperCase();
        String nextStatus = switch (current) {
            case "CONFIRMED" -> "RETURN_REQUESTED";
            case "RETURN_REQUESTED" -> "RETURN_ACCEPTED";
            case "RETURN_ACCEPTED" -> "PICKUP_READY";
            case "PICKUP_READY" -> "RETURNED";
            default -> throw new IllegalStateException("Return already completed & refunded.");
        };

        // Restore inventory in MySQL ONLY when delivery partner completes pickup
        if ("RETURNED".equals(nextStatus)) {
            productRepo.findById(order.getProductId()).ifPresent(p -> {
                p.setStock(p.getStock() + order.getQuantity());
                productRepo.save(p);
            });
        }

        CustomerOrder updated = new CustomerOrder(
                order.getUserId(), order.getProductId(), order.getQuantity(),
                order.getTotalPrice(), order.getDestinationCity(),
                order.getAssignedWarehouse(), order.getEstimatedDeliveryDays(), nextStatus
        );
        orderRepo.deleteById(id);
        return ResponseEntity.ok(orderRepo.save(updated));
    }
}
