# Project Overview

## What this application is

**Monexo Lender Service** (`monexo-service-v1`) is a Java Spring Boot **middleware** between:

- Investor / partner **mobile and web clients**
- **Salesforce** (primary business system of record)
- **MySQL** (local state: users, OTP, onboarding, orders, SIP records)
- Payment, KYC, and engagement providers (Cashfree, LotusPay, Karza, IDFC, Flyy, MoEngage, AppsFlyer, AWS S3, etc.)

It is **not** a generic HTTP proxy. It orchestrates business logic, persists local state, and calls external APIs.

## Repository layout

The parent folder `investor-partner-middleware/` is **not a single git project**. It contains **parallel copies** of the same app (likely deployment snapshots):

| Folder | Typical use |
|--------|-------------|
| **currentuat** | Best starting point for learning and UAT-style local work |
| currentupi | UAT + UPI variant |
| partner_dev | Partner development baseline |
| prod / prodQ2 | Production snapshots |
| upisip / upisip1 | UPI/SIP production/feature lines |
| uat_emailtemp | UAT email-template work |

Each folder has its own `pom.xml`, `src/`, and `application.yml`.

## Tech stack

| Layer | Technology |
|-------|------------|
| Language | Java 8 |
| Framework | Spring Boot 2.5.3 |
| Packaging | WAR (`monexo-service-v1.war`) for Tomcat |
| Persistence | Spring Data JPA, MySQL 8, Hibernate `ddl-auto: update` |
| Security | Spring Security + JWT |
| HTTP clients | OpenFeign, RestTemplate |
| API docs | springfox + springdoc (partially configured) |
| Build | Maven |

## API base path

- Context path: `/api/v1/`
- Local URL: `http://localhost:8080/api/v1/`
- Deployed (example): `https://uat-lender.monexo.co/monexo-service-v1/...`

## User types

| Type | How identified | Notes |
|------|----------------|-------|
| **Investor** | `userType` omitted or `"I"` | Default mobile app user |
| **Partner** | `userType: "p"` | Separate customer list, dashboard, statements |

Same codebase; behavior branches on `userType` and DB flags (`is_investor`, `is_partner` on `UserDetails`).

## What is NOT in this repo

- Root README or unified Maven parent
- CI/CD pipelines (Jenkins/GitHub Actions)
- Docker / Kubernetes configs
- Working Postman collection
- Meaningful automated tests (test class is commented out)

Confirm with your team which folder maps to the actual deployment pipeline.
