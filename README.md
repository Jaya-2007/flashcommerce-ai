⚡ FlashCommerce AI — High-Concurrency E-Commerce & Logistics Platform

FlashCommerce AI is a full-stack, distributed-systems-inspired e-commerce platform built with Java, Spring Boot, MySQL (TiDB Cloud), and Google Gemini AI. Designed to handle high-traffic flash sales without inventory overselling, it combines optimistic concurrency control, sliding-window API rate limiting, graph-based warehouse routing, and AI-powered product discovery.
🔗 Live Demo: https://flashcommerce-ai.onrender.com
💻 GitHub Repository: https://github.com/Jaya-2007/flashcommerce-ai

🚀 Key Engineering Features

• Zero-Oversell Concurrency Control (@Version Optimistic Locking): Prevents race conditions and negative inventory during high-concurrency flash sales using JPA @Version row locking and automatic retry/conflict handling (HTTP 409 Conflict).
• Sliding-Window API Rate Limiter: Protects checkout endpoints against automated scalper bots by enforcing a per-user sliding window (5 requests / 10 seconds), returning HTTP 429 Too Many Requests when exceeded. Includes an interactive 8-Bot Rush Simulator in the UI to test concurrency and throttling live.
• AI Semantic Search & Cached Review Summarization: Uses Google Gemini AI (with deterministic keyword fallback) to extract structured search intent (category, max budget, attributes) from natural language queries, alongside in-memory caching for AI-generated product review summaries (<5ms repeat lookup latency).
• Dijkstra Shortest-Path Warehouse Routing: Models regional fulfillment hubs and Indian cities as a weighted graph, running Dijkstra's Algorithm (\(O((V + E) \log V)\)) at checkout to assign the nearest warehouse and compute realistic delivery SLAs.
• End-to-End Checkout & 4-Stage Return State Machine: Supports a live shopping cart, dynamic UPI QR code payment generation, and a 4-stage return lifecycle (CONFIRMED → RETURN_REQUESTED → RETURN_ACCEPTED → PICKUP_READY → RETURNED) that automatically restores product inventory in MySQL upon pickup completion.

🛠️ Tech Stack

• Backend: Java 17, Spring Boot 3, Spring Data JPA, Hibernate
• Database: MySQL / TiDB Cloud Serverless (Cloud-hosted)
• AI Integration: Google Gemini REST API (RestTemplate / WebClient with fallback parser)
• Frontend: HTML5, CSS3, Vanilla JavaScript (Single-Page Storefront)
• DevOps & Hosting: Docker (Multi-stage Maven + Temurin JRE build), Render, UptimeRobot

## 🏗️ System Architecture

```text
+-------------------------------------------------------------------------------+

|                     🌐 BROWSER STOREFRONT (HTML5 / CSS3 / JS)                 |
|  [ AI Search Bar ]   [ Shopping Cart & UPI QR ]   [ 8-Bot Rush ]  [ Returns ] |
+---------------------------------------+---------------------------------------+
                                        | HTTPS / REST JSON
                                        ▼
+-------------------------------------------------------------------------------+

|                  ☁️ RENDER CLOUD — SPRING BOOT API (DOCKER)                   |
|                                                                               |
|  ┌──────────────────────────────────┐   ┌──────────────────────────────────┐  |
|  │ 🛡️ RateLimiterService            │   │ 🤖 GeminiAiService               │  |
|  │ • Sliding Window (5 req / 10s)   │   │ • NLP Intent Extraction          │  |
|  │ • Blocks Bots ──► HTTP 429       │   │ • Review Summary Cache (<5ms)    │  |
|  └────────────────┬─────────────────┘   └────────────────┬─────────────────┘  |
|                   │ Allowed                              │                    |
|                   ▼                                      │                    |
|  ┌──────────────────────────────────┐   ┌────────────────▼─────────────────┐  |
|  │ 🔒 OrderCheckoutService          │   │ 🚚 LogisticsRoutingService       │  |
|  │ • @Version Optimistic Locking    │──►│ • Dijkstra Shortest-Path Graph   │  |
|  │ • 4-Stage Return State Machine   │   │ • Nearest Warehouse & SLA Calc   │  |
|  └────────────────┬─────────────────┘   └──────────────────────────────────┘  |
+-------------------┼-----------------------------------------------------------+
                    │ JDBC / SSL                                    │ HTTPS
                    ▼                                               ▼
+---------------------------------------+   +-----------------------------------+

|   🗄️ TiDB CLOUD SERVERLESS (MySQL)    |   |        ✨ GOOGLE GEMINI API       |
|  • Products (@Version) & Orders       |   |  • Semantic Search & Summaries    |
|  • Customer Reviews (24/7 Cloud DB)   |   |  • Built-in Keyword Fallback      |
+---------------------------------------+   +-----------------------------------+
```


🔌 Core REST API Endpoints


Method	Endpoint	Description
GET
	/api/products	Fetch all seeded catalog items with live stock and DB @Version
POST
	/api/products/ai-search	Natural-language search using Gemini intent extraction
GET
	/api/products/{id}/summary	Retrieve AI-summarized customer reviews (with <5ms cache)
POST
	/api/orders/checkout	Execute rate-limited, optimistic-locked checkout with Dijkstra routing
GET
	/api/orders	List all placed orders and return statuses
POST
	/api/orders/{id}/return/advance	Advance an order through the 4-stage return & stock-restoration workflow


💻 Running Locally

1. Clone the repository:bash
git clone https://github.com/Jaya-2007/flashcommerce-ai.git
cd flashcommerce-ai
Use code with caution.
2. Configure MySQL in src/main/resources/application.properties:properties
spring.datasource.url=jdbc:mysql://localhost:3306/flashcommerce_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true
spring.datasource.username=root
spring.datasource.password=root
Use code with caution.
3. Run with Maven:bash
mvn spring-boot:run
Use code with caution.
Open http://localhost:8086/ in your browser.
