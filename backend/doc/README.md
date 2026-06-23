# Monexo Lender Middleware — Documentation

Newcomer guide for the **investor/partner middleware** (`monexo-service-v1`).

**Recommended module for local learning:** `currentuat` (this folder).

## Read in this order

| # | Document | What you learn |
|---|----------|----------------|
| 1 | [01-project-overview.md](01-project-overview.md) | What the app is, repo layout, tech stack |
| 2 | [02-architecture.md](02-architecture.md) | Layers, security, DB, external systems |
| 3 | [03-business-flows.md](03-business-flows.md) | Signup, login, KYC, payments, marketplace, partner, SIP |
| 4 | [04-local-setup.md](04-local-setup.md) | Java 8, MySQL, run from VS Code or terminal |
| 5 | [05-api-testing-guide.md](05-api-testing-guide.md) | Postman flows, request bodies, auth |
| 6 | [06-module-comparison.md](06-module-comparison.md) | currentuat vs prod vs upisip |
| 7 | [07-troubleshooting.md](07-troubleshooting.md) | Common errors and fixes |
| 8 | [DJANGO_MIGRATION_STATUS.md](DJANGO_MIGRATION_STATUS.md) | Java vs Django route parity tracker (update as modules ship) |

## Django migration

The Python rewrite lives in [`investor/`](../investor/). Endpoint-by-endpoint status vs Java:

- **[DJANGO_MIGRATION_STATUS.md](DJANGO_MIGRATION_STATUS.md)** — what's implemented, what's command-only, what's not started
- **[MIGRATION_PLAN.md](MIGRATION_PLAN.md)** — full Java → Django module map

```bash
cd investor
.venv/bin/python manage.py runserver 8000
```

Django base URL: `http://localhost:8000/api/v1/`

## Quick start

```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 1.8)
export PATH="$JAVA_HOME/bin:$PATH"
cd currentuat
mvn spring-boot:run -DskipTests
```

Base URL: `http://localhost:8080/api/v1/`

Smoke test: `GET http://localhost:8080/api/v1/getAppVersion`

## Key source files

- Entry: `src/main/java/com/monexo/MonexoLenderServiceApplication.java`
- Config: `src/main/resources/application.yml`
- Security: `src/main/java/com/monexo/config/jwt/WebSecurityConfig.java`
- Auth & users: `src/main/java/com/monexo/controller/UserController.java`
- Marketplace: `src/main/java/com/monexo/marketplace/controller/SalesForceController.java`

## Note on Swagger

Swagger UI may show the default **Petstore demo** (`/pet`, `/store`). That is not this app. Use Postman and this doc set for real API testing.
