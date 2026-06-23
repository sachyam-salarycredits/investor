# Architecture

## Request flow

```
Client App
    → REST Controller (com.monexo.controller.*)
    → JWT Filter (WebSecurityConfig)
    → Service / ServiceImpl
    → JPA Repository → MySQL
    → Feign / RestTemplate → External APIs (Salesforce, Cashfree, etc.)
```

## Package structure

| Package | Role |
|---------|------|
| `controller/` | REST endpoints (~27 controllers) |
| `marketplace/controller/` | Salesforce-backed investment marketplace |
| `service/` + `serviceimpl/` | Business logic |
| `repository/` | Spring Data JPA (~39 repos) |
| `entity/` | JPA entities (~38 tables) |
| `request/` / `response/` / `dto/` | API contracts |
| `proxy/` | Feign clients (Salesforce token, Karza, NetCore SMS, etc.) |
| `config/jwt/` | Security, JWT filter, token utilities |
| `utility/` | S3, shared helpers |

## Main controllers

| Controller | Domain |
|------------|--------|
| `UserController` | Signup, login, profile, partner dashboard |
| `PanController` | PAN validation, Aadhaar |
| `BankDetailsController` / `BankDetailsSaveController` | Bank onboarding |
| `PennyDropController` / `CashfreeBankVerificationController` | Account verification |
| `CashFreeOrderController` | Payment orders |
| `WebHookController` | Cashfree, LotusPay, Flyy callbacks |
| `SalesForceController` | Marketplace loans, checkout, redemption |
| `SipController` / `MultipleSIPController` | SIP / NACH |
| `StatusCheckController` | Onboarding status |
| `StatementController` | Investor/partner statements |
| `AutoinvestmentController` / `MipController` | Auto-invest, MIP |
| `MoEngageController` / `FlyyTriggerController` | Engagement |
| `SchedularController` | Cron jobs (minute/daily) |
| `ViewController` | HTML return pages (T&C, payment result) |

## Security model

Configuration: `config/jwt/WebSecurityConfig.java`

- **Stateless JWT** for most business APIs
- Large **public allowlist** for OTP, signup, webhooks, app version, some partner/UPI routes
- Swagger paths allowed only when profile is `dev` or `uat`

Typical protected call:

```http
Authorization: Bearer <jwt_token>
```

JWT is issued after `POST /login/verifyOtp` or `POST /signup/verifyOtp`.

Customer-scoped APIs validate that the JWT user's phone owns the requested `customerId` (`CommonService.getAuthCustomerId`).

## Database

- Engine: MySQL
- Schema: `monexo` (local dev)
- Hibernate creates/updates tables on startup (`ddl-auto: update`)

Local state includes: `USER_DETAILS`, `pan_details`, orders, SIP, webhooks, API logs, etc.

Salesforce remains system of record for most lending/investment data.

## External integrations

| Integration | Purpose |
|-------------|---------|
| Salesforce | Customer ID, marketplace, SIP, bank, statements, partner dashboard |
| Cashfree | Payment gateway |
| LotusPay | SIP / NACH e-mandate |
| Tartan / Karza | PAN validation |
| IDFC | Penny drop, UPI mandates |
| NetCore | SMS OTP |
| AWS S3 | Document storage |
| Office365 SMTP | Transactional email |
| Flyy / MoEngage / AppsFlyer | Engagement & attribution |
| HyperVerge | KYC tokens |

## Schedulers

`SchedularController` runs cron jobs (every minute to daily) for:

- Cashfree fund transfer polling
- Penny-drop sync
- SIP reporting
- AppsFlyer / Flyy events
- UPI mandate notifications

## Entry point

`MonexoLenderServiceApplication.java`:

- `@EnableFeignClients`
- `@EnableJpaRepositories`
- `@EnableScheduling`
- Extends `SpringBootServletInitializer` (WAR deployment)
