---
name: marketplace investments migration
overview: "Implement Django parity for the Java Marketplace and Investments surface: Salesforce-backed primary/secondary market, checkout, redemption, statements, portfolio, withdrawal, partner dashboards, and local side effects (balance caching, screen state, emails, engagement events)."
todos:
  - id: inspect-django-patterns
    content: Reuse the existing Django project under `investor/`, including `config/urls.py`, `config/settings.py`, `accounts.permissions`, and the completed app patterns.
    status: completed
  - id: bootstrap-marketplace-app
    content: "Create and wire Django `marketplace` app: apps.py, urls.py, constants.py, helpers.py, models, settings entries (INSTALLED_APPS, LOGGING, 17 Salesforce URL settings), Salesforce client with dual token strategy, and marketplace constants missing from accounts.constants."
    status: completed
  - id: add-marketplace-models
    content: Add unmanaged models for `Balance_Table`, `portfolio_status`, and `RedemptionConditionTable`, reusing existing auth/banking/payment models.
    status: completed
  - id: implement-read-proxies
    content: "Implement SF proxy routes: amount details, primary/secondary lists and details, statements, portfolio, partner dashboard/client/businessIncrease. Implement delinquency as a local USER_DETAILS DB read. Include partner dashboard profile-image enrichment."
    status: completed
  - id: implement-side-effects
    content: Add screen-state-4 update, Balance_Table one-time cache, first-login T&C PDF email, base64 response wrapping (import profiles/crypto.py), portfolio tab local read.
    status: completed
  - id: implement-checkout-redemption
    content: Implement primary checkout, secondary checkout, redemption amount, redemption submit, and their engagement/email side effects.
    status: completed
  - id: implement-withdrawal
    content: "Implement withdrawal: ownership check, 9AM-11PM window, 72-hour bank-change guard (manual PennyDrop graph traversal to PennyDropPaymentResponse.last_update), SF password-grant submit, AppsFlyer/MoEngage events."
    status: completed
  - id: verify-and-document
    content: Add parity tests for auth matrix, payloads, SF calls, side effects, disabled v2 routes, and update migration status documentation.
    status: completed
isProject: false
---

# Marketplace And Investments Migration Plan

## Scope

Build a Django `marketplace` app inside the existing Django migration project at [investor/](investor/). This covers the Java module tracked as "Marketplace & investments" in [doc/DJANGO_MIGRATION_STATUS.md](doc/DJANGO_MIGRATION_STATUS.md).

Java sources:

- [SalesForceController.java](src/main/java/com/monexo/marketplace/controller/SalesForceController.java) -- amount, market lists, checkout, redemption
- [StatementController.java](src/main/java/com/monexo/controller/StatementController.java) -- investor/partner statements
- [UserController.java](src/main/java/com/monexo/controller/UserController.java) -- withdrawal, portfolio, partner dashboard
- [SalesforceServiceImpl.java](src/main/java/com/monexo/serviceimpl/SalesforceServiceImpl.java) -- SF REST calls, partner enrichment

The Django project is already present. Register the new app in [investor/config/settings.py](investor/config/settings.py) and [investor/config/urls.py](investor/config/urls.py), alongside `accounts`, `profiles`, `kyc`, `banking`, `payments`, and `sip`.

Reuse patterns from completed apps:

- `accounts/permissions.py` -- `check_customer_id_ownership`
- `payments/views.py` -- function-based `@api_view` views with `@authentication_classes` / `@permission_classes`
- `payments/services/helpers.py` -- `packet()` response envelope pattern
- `accounts/constants.py` -- shared constant strings and status codes
- `profiles/crypto.py` -- `get_base64_ui_demand_for_enc()` for v2 response wrapping
- `payments/models.py` -- `managed=False` unmanaged model pattern

Auto-investment and MIP remain a separate `investing` module per [doc/MIGRATION_PLAN.md](doc/MIGRATION_PLAN.md).

## Target Architecture

```mermaid
flowchart TB
    clientApp[InvestorAndPartnerClients] --> marketViews[MarketplaceDRFViews]
    marketViews --> permissions[CustomerOwnershipPermissions]
    marketViews --> marketService[MarketplaceService]
    marketService --> sfClient[SalesforceMarketplaceClient]
    marketService --> localModels[(BalanceTable PortfolioStatus RedemptionCondition)]
    marketService --> profileState[ScreenState UserDetail Login]
    marketService --> pennyDrop[PennyDropPaymentResponse 72hCheck]
    marketService --> asyncEvents[EmailAndEngagementTasks]
    sfClient --> salesforce[SalesforceApexREST]
    sfClient --> tokenRefresh[RefreshGrantToken]
    sfClient --> tokenPassword[PasswordGrantToken ForWithdrawal]
```



Django files to create:

- `investor/marketplace/__init__.py`, `apps.py`
- `investor/marketplace/constants.py` -- re-export `accounts.constants` plus marketplace-specific strings
- `investor/marketplace/models.py` -- unmanaged models
- `investor/marketplace/serializers.py` -- DRF request validation
- `investor/marketplace/views.py` -- function-based DRF views
- `investor/marketplace/urls.py` -- flat camelCase routes under `/api/v1/`
- `investor/marketplace/services/__init__.py`
- `investor/marketplace/services/marketplace_service.py` -- orchestration logic
- `investor/marketplace/services/helpers.py` -- local `packet()`, SF status helpers
- `investor/marketplace/integrations/__init__.py`
- `investor/marketplace/integrations/salesforce_marketplace_client.py` -- typed SF REST client
- `investor/marketplace/tasks.py` -- Celery tasks (if async engagement needed)
- `investor/marketplace/tests/` -- focused parity tests

`marketplace/constants.py` must define marketplace/withdrawal constants that are not currently present in `accounts/constants.py`:

- `WITHDRAWAL_PERMITTED_9_TO_11 = "Withdrawal transactions should be permitted between 9:00 AM to 11:00 PM."`
- `WITHDRAWAL_PERMITTED_AFTER_72_HOURS = "Withdrawal is permitted after 72 hours of the bank account number being changed."`
- `AF_WITHDRAWAL = "af_withdrawal"`
- `AF_MANUALFUNDING = "af_manualFunding"`
- `MOACTION_WITHDRAWAL = "WITHDRAWAL_COMPLETED"`
- `INVEST_LOAN = "INVEST_LOAN"`

## Route Parity and Auth Matrix

All paths below are relative to `/api/v1/`. Exact Java spellings preserved.

### JWT + customer ownership (`check_customer_id_ownership`)

- `GET /getAmountDetails` -- amount/fund details (SF `Marketplace`)
- `GET /getSecondaryMarketList` -- secondary market loans (SF `Rest_SecondaryMarketplace`)
- `GET /getprimeryMarketLoans` -- primary market loans (SF `primeryMarketLoans`)
- `GET /v2/getprimeryMarketLoans` -- primary market + base64 wrap (SF `primeryMarketLoans`)
- `GET /getPrimaryMarketLoanDetail` -- primary loan detail (SF `primeryMarketLoansDetail`)
- `POST /saveMarketLoanCheckOut` -- primary checkout, list-level ownership (SF `MarketLoanCheckOut`)
- `POST /secondaryMarketLoanCheckOut` -- secondary checkout, list-level ownership (SF `SecondaryMarketLoanCheckOut`)
- `GET /getRedimptionLoanAmount` -- redemption loan amount (SF `RedimptionLoanAmount`)
- `POST /getRedimptionLoanUpdated` -- redemption submit, list-level ownership (SF `RedimptionSubmit`)
- `GET /getStatement` -- investor statement (SF `getStatement`)
- `POST /partnerClient` -- partner client list (SF `REST_Refferrers`)
- `POST /withdrawal` -- withdrawal request (SF `Rest_Withdrawal`, password-grant token)

### JWT only (no ownership check in Java)

- `GET /getInvesmentDetails` -- investment details by orderId (SF `Rest_SecondaryMarketPlaceDetails`)

### Public (permitAll / weak auth in Java)

- `GET /v2/getAmountDetails` -- amount details + Balance_Table cache + screen state + T&C email
- `GET /v2/getSecondaryMarketList` -- **disabled stub** (returns 204/FAILED)
- `GET /v2/getRedemptionLoanAmount` -- **disabled stub** (returns 204/FAILED)
- `GET /getPortfolioDetails` -- portfolio details (SF `REST_PortfolioDetails`)
- `GET /portfolioRiskDetails` -- portfolio risk (SF `REST_Portfolio_RiskDetails`)
- `GET /portfolioTabStatus` -- local read from `portfolio_status` (no SF call)
- `GET /getPartnerStatement` -- partner statement (SF `getPartnerStatement`, auth commented out in Java)
- `POST /dashboardSummary` -- partner dashboard (SF `DashboardSummary`, auth commented out)
- `POST /businessIncrease` -- business increase (SF `REST_Increase`, auth commented out)
- `GET /getDeleqDetails` -- delinquency flag from local `USER_DETAILS` DB check, no SF call

**Intentional Java quirks to preserve:**

- `/v2/getSecondaryMarketList` and `/v2/getRedemptionLoanAmount` return `{"statusCode": "204", "message": "FAILED", "data": null}` immediately; SF calls are commented out
- `/v2/getprimeryMarketLoans` and `/v2/getAmountDetails` wrap response data using `profiles.crypto.get_base64_ui_demand_for_enc()`
- Partner dashboard routes have auth checks commented out in Java; match Java behavior for parity, add configurable strict-auth flag for hardening

**Excluded from this plan:**

- `POST /sipStausMail` -- belongs to `sip` module (calls `schedularService.sipStausMail`)

## Data Layer

### New unmanaged models (`marketplace/models.py`)

- `BalanceTable` for `Balance_Table`: PK `customer_id` (CharField), `firstFundDate` (DateTimeField), `totalFundsTransferred` (FloatField), `availableBalance` (FloatField), `liveLoans` (IntegerField), `marketMaker` (BooleanField), `updated_date` (DateTimeField)
- `PortfolioStatus` for `portfolio_status`: auto PK `id`, `tab_id` (CharField), `tab_name` (CharField, db_column="tab_name"), `tab_status` (BooleanField, db_column="tab_status")
- `RedemptionConditionTable` for default JPA table name: PK `id` (IntegerField), `minAmount` (FloatField), `maxAmount` (FloatField), `redeemDays` (IntegerField)

### Reuse from completed modules

- `accounts.models.UserDetail` -- `customer_id`, `phone_number`, `state_id`, `refer_by`, `os_type`, `full_name`, `email`, `first_time_login`, `profile_url`
- `profiles.models.ScreenState` -- `state` (int), `state_name`
- `accounts.models.LoginOtp` -- `phone_number`, `ip`
- `banking.models.PennyDropAPIResponse` -- `customer_record_id`, links to payment transaction
- `banking.models.PennyDropPaymentResponse` -- `last_update` (needed for 72-hour withdrawal gate)

No local transaction ledger for checkout/redemption. Java uses Salesforce as the financial system of record.

## Salesforce Integration

### Dual token strategy (prerequisite)

Java uses two distinct Salesforce token paths:

- **Refresh-grant** (`commonService.getSalesfToken()`) -- used by most marketplace reads, checkouts, and statements
- **Password-grant** (`commonService.getSalesfTokenByPassword()`) -- used specifically by `withdrawal` and `pushFunds`

The existing Django `accounts/services/salesforce_stub.py` has no token caching; it makes direct HTTP calls gated by `MOCK_SALESFORCE`. The marketplace client must either:

1. Extend the existing stub with both token methods and a simple in-memory cache, or
2. Create its own client in `marketplace/integrations/salesforce_marketplace_client.py` that handles both paths

Decision: follow approach 2 (dedicated marketplace client), keeping the existing stub untouched since other apps depend on it. The marketplace client can import shared SF configuration from settings.

### New settings for `config/settings.py`

Add these environment-backed settings under a new `# -- Salesforce marketplace` section:

- `SALESFORCE_MARKETPLACE_URL` -- amount/fund details (`Marketplace` Apex endpoint)
- `SALESFORCE_PRIMARY_MARKET_URL` -- primary market loans (`primeryMarketLoans`)
- `SALESFORCE_PRIMARY_MARKET_DETAIL_URL` -- primary loan detail (`primeryMarketLoansDetail`)
- `SALESFORCE_MARKET_LOAN_CHECKOUT_URL` -- primary checkout (`MarketLoanCheckOut/`*)
- `SALESFORCE_SECONDARY_MARKET_URL` -- secondary market (`Rest_SecondaryMarketplace`)
- `SALESFORCE_SECONDARY_CHECKOUT_URL` -- secondary checkout (`SecondaryMarketLoanCheckOut/*`)
- `SALESFORCE_SECONDARY_DETAILS_URL` -- investment details (`Rest_SecondaryMarketPlaceDetails`)
- `SALESFORCE_REDEMPTION_AMOUNT_URL` -- redemption amount (`RedimptionLoanAmount`)
- `SALESFORCE_REDEMPTION_SUBMIT_URL` -- redemption submit (`RedimptionSubmit/*`)
- `SALESFORCE_STATEMENT_URL` -- investor statement (`getStatement`)
- `SALESFORCE_PARTNER_STATEMENT_URL` -- partner statement (`getPartnerStatement`)
- `SALESFORCE_WITHDRAWAL_URL` -- withdrawal (`Rest_Withdrawal/`)
- `SALESFORCE_PORTFOLIO_DETAILS_URL` -- portfolio details (`REST_PortfolioDetails/cid`)
- `SALESFORCE_PORTFOLIO_RISK_URL` -- portfolio risk (`REST_Portfolio_RiskDetails/cid`)
- `SALESFORCE_PARTNER_CLIENT_URL` -- partner client list (`REST_Refferrers`)
- `SALESFORCE_DASHBOARD_URL` -- dashboard summary (`DashboardSummary`)
- `SALESFORCE_BUSINESS_INCREASE_URL` -- business increase (`REST_Increase`)

Also add `"marketplace"` to the `LOGGING["loggers"]` dict, matching the pattern used by all other apps.

### SF client methods

The client at `marketplace/integrations/salesforce_marketplace_client.py` exposes one method per SF Apex endpoint. Each method:

1. Gets the appropriate token (refresh-grant for reads, password-grant for withdrawal)
2. Constructs the URL with query params matching Java exactly
3. Makes the HTTP call via `requests` with timeout
4. Returns the raw JSON dict (Salesforce response shapes are passed through)
5. Is gated by `MOCK_SALESFORCE` -- when true, returns a stub response

## Business Logic Phases

### Phase 1: Bootstrap and model validation

- Create the `marketplace` app directory structure
- Wire into `INSTALLED_APPS`, `config/urls.py`, and `LOGGING`
- Add all 17 new Salesforce URL settings to `config/settings.py`
- Add `marketplace/constants.py` importing from `accounts.constants` and defining marketplace-only constants missing from `accounts.constants`
- Add `marketplace/services/helpers.py` with local `packet()` function
- Add unmanaged models (`BalanceTable`, `PortfolioStatus`, `RedemptionConditionTable`)
- Create the Salesforce marketplace client with dual token support
- Validate model mappings with simple read tests

### Phase 2: Read-only Salesforce proxies

Implement all GET routes that are pure SF proxies:

- Amount details (`getAmountDetails` -- JWT+ownership, `v2/getAmountDetails` -- public)
- Primary market list (`getprimeryMarketLoans` -- JWT+ownership, `v2/getprimeryMarketLoans` -- JWT+ownership+base64)
- Primary market detail (`getPrimaryMarketLoanDetail` -- JWT+ownership)
- Secondary market list (`getSecondaryMarketList` -- JWT+ownership)
- Disabled stubs (`v2/getSecondaryMarketList`, `v2/getRedemptionLoanAmount` -- return 204/FAILED)
- Investment detail (`getInvesmentDetails` -- JWT only, no ownership)
- Redemption amount (`getRedimptionLoanAmount` -- JWT+ownership)
- Statements (`getStatement` -- JWT+ownership, `getPartnerStatement` -- public)
- Portfolio (`getPortfolioDetails`, `portfolioRiskDetails` -- public SF proxies)
- Delinquency (`getDeleqDetails` -- public local DB read)

**Partner dashboard routes** (these are NOT pure proxies -- they enrich SF data):

- `POST /partnerClient` -- JWT+ownership; SF response enriched with local `UserDetail.profile_url` for each customer
- `POST /dashboardSummary` -- public; SF response enriched with local profile images for leader/inactive customers
- `POST /businessIncrease` -- public; SF response enriched with local profile images and payment link status

The enrichment step queries `UserDetail` by customer IDs returned from SF, appends `profile_url` to each customer object. This must be preserved, not skipped.

`GET /getDeleqDetails` is local-only, matching Java `UserDetailRepository.getDeleqDetails(cid)`: return `packet("1", "200", SUCCESS)` if `USER_DETAILS.customer_id = cid` exists with `create_date >= 2020-01-01`, otherwise return `packet("0", "200", SUCCESS)`. On error, return `packet(None, "204", FAILED_TO_SAVE)`.

### Phase 3: Amount details side effects

`GET /getAmountDetails` (JWT+ownership):

- Call SF `Marketplace/?customerId=`
- On any non-null response: update `UserDetail.state_id` to `ScreenState` with `state=4`

`GET /v2/getAmountDetails` (public):

- Call SF `Marketplace/?customerId=`
- Parse response into `FundTrasferResponse` shape to extract `totalFundsTransferred`, `availableBalance`, `liveLoans`, `ffd` (firstFundDate), `marketMaker`
- **One-time balance cache**: query `BalanceTable` for matching customer + balance values; if no row or `firstFundDate` is null, insert new row
- Update `UserDetail.state_id` to state 4
- **First-login T&C email**: query `UserDetail` with `customer_id` and `first_time_login=True`; if found, clear the flag, look up `LoginOtp.phone_number` for IP, generate T&C PDF and send email via `PdfEditingService` equivalent (mock if not yet migrated)
- Wrap response data with `profiles.crypto.get_base64_ui_demand_for_enc()`

### Phase 4: Checkout flows

`POST /saveMarketLoanCheckOut` (JWT + list-level ownership):

- Validate customer ownership across all items in the request list using `getAuthCustomerIdOfmarketLoanCheckOutRequestList` equivalent
- POST list to SF `MarketLoanCheckOut/`*
- On SF `statusCode == "200"`:
  - Sum `yourFunding` across items
  - Trigger AppsFlyer `af_manualFunding` event with summed revenue
  - Trigger Flyy `INVEST_LOAN` event once per checkout item

`POST /secondaryMarketLoanCheckOut` (JWT + list-level ownership):

- Validate customer ownership across all items
- POST list to SF `SecondaryMarketLoanCheckOut/*`
- No analytics side effects (matches Java)

### Phase 5: Redemption

`GET /getRedimptionLoanAmount` (JWT+ownership):

- Direct SF proxy to `RedimptionLoanAmount/?customerId=`

`GET /v2/getRedemptionLoanAmount` (public):

- **Disabled stub** -- return `packet(None, "204", "FAILED")` immediately
- The commented Java vintage/marketMaker logic should be preserved as dead code with a feature flag (`ENABLE_REDEMPTION_VINTAGE_CHECK=false`) for potential future re-enablement

`POST /getRedimptionLoanUpdated` (JWT + list-level ownership):

- POST list to SF `RedimptionSubmit/`*
- On SF `statusCode == "200"`: parse response `data.loanList`, look up customer `UserDetail` for name/email, send redemption-list email using `redemption_mail.html` template

### Phase 6: Withdrawal

`POST /withdrawal` (JWT + list-level ownership):

- Validate customer ownership across all withdrawal items
- **Time window guard**: reject if server time is before 9:00 AM or after 11:00 PM (IST, matching `TIME_ZONE = "Asia/Kolkata"`)
- **72-hour bank-change guard**: query `banking.models.PennyDropAPIResponse` by `customer_record_id`, then manually traverse the unmanaged ID fields:
  - `PennyDropAPIResponse.payment_transaction_id`
  - `PennydropPaymentTransactionResponse.customer_record_id`
  - `PennydropPaymentTransactionResponse.msg_body_id`
  - `PennydropResponseMessageBody.customer_record_id`
  - `PennydropResponseMessageBody.payment_id`
  - `PennyDropPaymentResponse.customer_record_id`
  - `PennyDropPaymentResponse.last_update`
  If `last_update` exists and fewer than 72 hours have elapsed, return `WITHDRAWAL_PERMITTED_AFTER_72_HOURS`. **Note**: this query does not exist in the current Django banking service -- add a helper either in `banking/services/` or directly in marketplace service.
- POST to SF `Rest_Withdrawal/` using **password-grant** Salesforce token
- On SF `statusCode == "200"`:
  - Trigger AppsFlyer `af_withdrawal` event
  - Trigger MoEngage `WITHDRAWAL_COMPLETED` event with `withdraw_amount`

### Phase 7: Portfolio tab status

`GET /portfolioTabStatus` (public):

- Read all rows from `PortfolioStatus`
- Return as `packet(list_of_tabs, "200", "Success")`
- This is the only portfolio route that does NOT call Salesforce

### Phase 8: Tests and documentation

Parity tests per route group:

- Auth matrix verification (public vs JWT vs JWT+ownership for every route)
- SF URL construction and query param encoding
- Disabled v2 stub responses (exact JSON shape)
- Base64 data wrapping for v2 amount and v2 primary list
- `BalanceTable` insert-only-once behavior
- Screen state update to state 4
- Local delinquency `getDeleqDetails` `"1"` / `"0"` behavior
- Primary checkout AppsFlyer sum + Flyy per-item events
- Redemption submit email trigger
- Withdrawal time window (before 9AM, after 11PM)
- Withdrawal 72-hour bank-change hold
- Partner dashboard profile-image enrichment
- Portfolio tab local read

Update [doc/DJANGO_MIGRATION_STATUS.md](doc/DJANGO_MIGRATION_STATUS.md) section 8 as routes land.

## Key Risks

- **Salesforce config recovery**: most marketplace routes are SF proxies; without recovered UAT/production endpoint URLs, only mocked tests can run. All 17 SF URL settings default to empty string.
- **Dual SF token strategy**: withdrawal and fund-transfer push use password-grant; all other reads use refresh-grant. If the marketplace client does not implement both paths correctly, withdrawal will fail against live SF.
- **Misspelled routes**: Java paths like `getprimeryMarketLoans`, `getRedimptionLoanAmount`, `getInvesmentDetails` must be preserved exactly for mobile app compatibility.
- **Stale Balance_Table**: cached on first access only; balance/vintage data can drift from SF. Match Java first, revisit if product wants refreshed gating.
- **v2 redemption vintage logic**: exists only in commented Java code. Do not enable during parity -- it would change customer-visible behavior.
- **72-hour penny-drop query**: not yet implemented in Django banking service. Needs a new helper that manually traverses the unmanaged PennyDrop graph to `PennyDropPaymentResponse.last_update`.
- **Partner dashboard enrichment**: `partnerClient`, `dashboardSummary`, and `businessIncrease` are NOT pure proxies; they enrich SF data with local profile images. Missing this step would break partner app display.
- **Weak auth routes**: several routes (`getPartnerStatement`, `dashboardSummary`, `businessIncrease`, `getPortfolioDetails`, `portfolioRiskDetails`) are public in Java despite handling customer data. Preserve for parity but add configurable strict-auth flag.

