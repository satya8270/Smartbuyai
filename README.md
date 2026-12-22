(

echo # SmartBuy AI

echo.

echo E-commerce intelligence backend built with Java 21, Spring Boot 3.5.16, PostgreSQL ^(TimescaleDB / pgvector^), Redis, and Spring AI.

echo.

echo ## Stack ^\& Runtime

echo - App port: `8082`

echo - PostgreSQL / TimescaleDB: `localhost:5433` via Docker (`smartbuy-db`)

echo - Redis: Docker (`smartbuy-redis`)

echo.

echo ## Endpoints

echo - `POST /api/v1/ingestion` — Multi-platform product ingestion, affiliate URL rewriting, TCO calculation, and `price\_history` logging

echo - `POST /api/v1/intelligence/{productId}/analyze` — Aspect-based review analysis and buyer intelligence report

echo - `POST /api/v1/automations` — Create price-drop / restock automation rules

echo - `GET /api/v1/automations/user/{userId}` — List automation rules and statuses

echo.

echo ## Environment Variables

echo Set secrets in your environment rather than committing them:

echo - `LLM\_API\_KEY`

echo - Mail/SMTP credentials ^(if enabling live email alerts^)

) > README.md

git add README.md

git commit -m "docs: add SmartBuy AI architecture and setup guide"

git push

