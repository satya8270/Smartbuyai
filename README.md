# SmartBuy AI

E-commerce intelligence backend built with Java 21, Spring Boot 3.5.16, PostgreSQL (TimescaleDB / pgvector), Redis, and Spring AI.

## Stack & Runtime
- App port: `8082`
- PostgreSQL / TimescaleDB: `localhost:5433` via Docker (`smartbuy-db`)
- Redis: Docker (`smartbuy-redis`)

## Endpoints
- `POST /api/v1/ingestion` — Multi-platform product ingestion, affiliate URL rewriting, TCO calculation, and `price_history` logging
- `POST /api/v1/intelligence/{productId}/analyze` — Aspect-based review analysis and buyer intelligence report
- `POST /api/v1/automations` — Create price-drop / restock automation rules
- `GET /api/v1/automations/user/{userId}` — List automation rules and statuses

## Environment Variables
Set secrets in your environment rather than committing them:
- `LLM_API_KEY`
- Mail/SMTP credentials (if enabling live email alerts)
