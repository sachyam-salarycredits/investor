---
name: cashfree_payments_migration
overview: "Implement Django parity for the Java Payments and Fund Transfer module: Cashfree order creation, partner payment links, fund-transfer status, Cashfree webhooks, and scheduled Salesforce/payment-link sync, following the completed auth/profile/banking migration patterns."
todos:
  - id: inspect-django-patterns
    content: Inspect migrated Django auth/profile/banking code and identify exact reusable patterns for responses, permissions, URLs, models, integrations, Celery, and tests.
    status: completed
  - id: add-payment-models
    content: Add managed=False payment models and repository/query helpers for ORDER_DETAILS, funds_transfer, order_status, and PaymentLinkRedirectTable.
    status: completed
  - id: build-cashfree-orders
    content: Implement Cashfree PG order creation, partner order creation, order status, and first-fund-transfer endpoints.
    status: completed
  - id: build-webhooks
    content: Implement public v1/v2 Cashfree webhook endpoints with idempotent order and fund-transfer updates.
    status: completed
  - id: build-payment-links
    content: Implement short payment-link creation and public redirect endpoint.
    status: completed
  - id: add-schedulers
    content: Implement Celery tasks for Salesforce fund-transfer sync and partner payment-link response emails.
    status: completed
  - id: wire-status
    content: Connect funds_transfer success into existing onboarding/profile status checks.
    status: completed
  - id: verify-and-document
    content: Add focused parity tests and update migration tracking docs.
    status: completed
isProject: false
---

# Cashfree Payments Migration Plan

## Scope

Build a Django `payments` app under [`investor/`](investor/) matching the Java payment/fund-transfer behavior. Java references:
- [`CashFreeOrderController.java`](src/main/java/com/monexo/controller/CashFreeOrderController.java) -- order creation, status, first-fund-transfer
- [`WebHookController.java`](src/main/java/com/monexo/controller/WebHookController.java) -- v1/v2 Cashfree webhooks
- [`CashFreeServiceImpl.java`](src/main/java/com/monexo/serviceimpl/CashFreeServiceImpl.java) -- order service logic
- [`SchedularService.java`](src/main/java/com/monexo/serviceimpl/SchedularService.java) -- SF sync, payment-link emails
- [`UserController.java`](src/main/java/com/monexo/controller/UserController.java) -- `shorternUrl`, `paymentLink`

Tracking: [`doc/MIGRATION_PLAN.md`](doc/MIGRATION_PLAN.md), [`doc/DJANGO_MIGRATION_STATUS.md`](doc/DJANGO_MIGRATION_STATUS.md)

## Route Auth Matrix

All route auth levels verified against Java `WebSecurityConfig.java` permitAll list:

| Route | Method | Auth | Java Reference |
|---|---|---|---|
| `/api/v1/cashfreeOrderCreate` | POST | JWT + customer ownership | `CashFreeOrderController` |
| `/api/v1/partnerClientOrderCreate` | POST | JWT + partner ownership | `CashFreeOrderController` |
| `/api/v1/getOrderStatusByOrderId/<orderId>` | GET | JWT (not in permitAll) | `CashFreeOrderController` |
| `/api/v1/getFirstFundTransfer` | GET | **Public** (in permitAll) | `CashFreeOrderController` |
| `/api/v1/webhookendpoint3` | POST | **Public** | `WebHookController` |
| `/api/v1/cash-free-payment-getway-envet` | POST | **Public** | `WebHookController` |
| `/api/v1/v2/webhookendpoint3` | POST | **Public** | `WebHookController` |
| `/api/v1/v2/cash-free-payment-getway-envet` | POST | **Public** | `WebHookController` |
| `/api/v1/shorternUrl` | POST | **Public** (in permitAll) | `UserController` |
| `/api/v1/paymentLink/<paymentKey>` | GET | **Public** | `UserController` |

## Implementation Approach

### 1. Set up Django `payments` app structure

Mirror the existing app layout from [`investor/banking/`](investor/banking/):
- `payments/__init__.py`, `apps.py`
- `payments/models.py` -- unmanaged models
- `payments/constants.py` -- re-export from `accounts.constants` plus payment-specific values
- `payments/serializers.py` -- DRF request validation
- `payments/views.py` -- function-based views with decorators
- `payments/urls.py` -- flat routes under `/api/v1/`
- `payments/services/` -- business logic layer
- `payments/integrations/` -- Cashfree PG order client
- `payments/tasks.py` -- Celery beat tasks

Register in [`config/settings.py`](investor/config/settings.py) `INSTALLED_APPS` and [`config/urls.py`](investor/config/urls.py).

Add settings to [`config/settings.py`](investor/config/settings.py):
- `CASHFREE_PG_CLIENT_ID`, `CASHFREE_PG_CLIENT_SECRET` (separate from bank-verify credentials)
- `CASHFREE_PG_ORDER_URL`, `CASHFREE_NOTIFY_URL`, `CASHFREE_RETURN_URL`
- `MOCK_CASHFREE_ORDERS` (dev/test flag)
- `SALESFORCE_FUND_TRANSFER_URL`

### 2. Create the `payments` data layer

Add `managed=False` models for existing Java tables. Critical: preserve the Java column name typo `updaste_date` (not `update_date`) matching how [`banking/models.py`](investor/banking/models.py) already does it.

**`OrderDetails`** -- table `ORDER_DETAILS`:
- PK: `order_id` (CharField)
- Persisted columns: `order_amt`, `order_currency`, `customer_id`, `payment_mode`, `tx_msg`, `bank_code`, `ip`, `order_status` (CharField storing enum name), `create_date`, `updaste_date`, `orderExpiryTime`, `partnerId`, `upiId`, `errorCode`, `errorDescription`, `errorReason`, `errorSource`
- **NOT DB columns** (Java `@Transient`): `paymentSessionId`, `firstFundTransfer` -- these are computed per-request and only appear in API responses, never stored

**`FundsTransfer`** -- table `funds_transfer`:
- Auto PK `id`, unique `customer_id`, `ifsc`, `account_number`, `payment_mode`, `payment_id`, `amount` (Float), `order_status`, `upi_id`, `ip`, `order_id`, `create_date`, `updaste_date`
- FK `sf_status_res_to_tbl_id` -> `SalesForceStatusRespectToTable` (reuse from banking)

**`Webhook`** -- table `order_status` (orphan webhook storage):
- Auto PK `id`, unique `order_id`, `status`, `payment_mode`, `create_date`, `updaste_date`

**`PaymentLinkRedirectTable`** -- table `payment_link_redirect_table`:
- Auto PK `id`, `paymentKey`, `customerId`, `orderId`, `longUrl`

**`AutoInvestment`** (read-only) -- needed by `getFirstFundTransfer`:
- Read-only unmanaged model with `customer_id` and `enable` (Boolean) fields

### 3. Implement Cashfree order creation

**`POST /cashfreeOrderCreate`** (JWT + customer ownership):
- Validate via `check_customer_id_ownership` (from [`accounts/permissions.py`](investor/accounts/permissions.py))
- Check `UserDetail` exists, phone matches request
- Compute expiry: 20 minutes (investor) or 48 hours (partner link)
- Enrich with bank details from `BankDetailsSave` (customer's registered bank) + `BanksData` IFSC lookup for `bank_code`
- Call Cashfree PG `POST /pg/orders` via new `payments/integrations/cashfree_pg_client.py` with headers `x-client-id`, `x-client-secret`, `x-api-version: 2022-09-01`
- Persist `OrderDetails` to DB (without transient fields)
- Return response with transient fields (`paymentSessionId`, `firstFundTransfer`, formatted `orderExpiryTime`) added to the response dict
- On Cashfree outage errors (`Source Unavailable`, `Gateway Timed Out`, etc.), send ops email

**`POST /partnerClientOrderCreate`** (JWT + partner ownership):
- Validate partner owns request via `check_customer_id_ownership` on `partnerCustId`
- Verify `referById` of the client matches the partner's customer ID
- Call same `orderCreate` service with `is_partner_payment_link=True` and 48h expiry

**`GET /getOrderStatusByOrderId/<orderId>`** (JWT):
- Look up `OrderDetails` by PK
- If FAILED and `error_source == "bank"`, return `error_description` as message
- Otherwise return `tx_msg` as message

**`GET /getFirstFundTransfer`** (Public, AllowAny):
- Query param `customerId`
- Count SUCCESS orders for customer, get latest order status, check `AutoInvestment.enable`
- Preserve Java operator precedence exactly:
  - Return `true` when `(success_order_count == 1 AND latest_order_status == "SUCCESS" AND autoInvestment.enable is null) OR autoInvestment.enable is true`
  - Do not simplify this to `success_order_count == 1 AND latest_order_status == "SUCCESS" AND (enable is null OR enable is true)`, because that changes Java behavior

### 4. Implement Cashfree webhooks with idempotency

**v1 handler** (`/webhookendpoint3`, `/cash-free-payment-getway-envet`) -- Public:
- Parse raw URL-encoded string body using `StringUtils.substringBetween` equivalent (Python string slicing between delimiters)
- Extract: `orderId`, `txStatus`, `paymentMode`, `referenceId`, `txMsg`

**v2 handler** (`v2/webhookendpoint3`, `v2/cash-free-payment-getway-envet`) -- Public:
- Parse JSON body into `CashfreeWebhookresponse` structure
- Extract: `data.order.order_id`, `data.payment.payment_status`, `data.payment.payment_group`, `data.payment.cf_payment_id`, `data.payment.payment_method.upi.upi_id`

**Shared logic** (both v1 and v2):
- Message cleanup: replace `+` with space, remove `%3A`, `00`, `43`, `U69`, `30`, `K1` -- preserve this exact Java behavior
- **Idempotency**: if order already has `SUCCESS` status, return early with "Payment Already Done"
- **Known order handling** by status:
  - `FAILED`: set order status, store v2 error fields (`error_code`, `error_source`, `error_reason`, `error_description`)
  - `SUCCESS`:
    1. Upsert `FundsTransfer` (one per customer_id) with bank details from `BankDetailsSave`
    2. Deduct `NET_BANKING_AMT = 15` from amount if `paymentMode == "NET_BANKING"`
    3. Create/update `SalesForceStatusRespectToTable` with `CASHFREE_FUNDTRANSFER` and `PENDING` status
    4. Trigger SF sync task immediately
    5. Save UPI ID to `BankDetailsSave.upi_id` (v2 only)
    6. Create default MIP option 4 if none exists for customer (v2 only, deferred if MIP model not available)
    7. Fire Flyy event (`first_fundtransfer` or `fundtransfer_completed`)
    8. Fire AppsFlyer event (first fund transfer only)
    9. Fire MoEngage event + user attributes (v2 only)
  - `USER_DROPPED`: set order status
  - Other: set `ACTIVE`
- **Unknown order**: upsert `Webhook` (table `order_status`) with `orderId`, `status`, `paymentMode`

### 5. Implement custom payment links

**`POST /shorternUrl`** (Public, AllowAny):
- Generate 8-character random key (mirror `commonService.generateRandomString(8)`)
- Persist `PaymentLinkRedirectTable` with `paymentKey`, `customerId`, `orderId`, `longUrl`
- Return `packet(paymentKey, "200", "paymentUrl shortern completed")`

**`GET /paymentLink/<paymentKey>`** (Public, AllowAny):
- Look up `longUrl` from `PaymentLinkRedirectTable` by `paymentKey`
- Return `HttpResponseRedirect(longUrl)` or redirect to default view URL if not found

### 6. Implement scheduled background jobs

**`payments/tasks.py`** with Celery beat:

**`sync_cashfree_fund_transfers`** (every minute -- Java cron `0 * * * * *`):
- Query `SalesForceStatusRespectToTable` where `salesforce_push=False` and `payment_table='CASHFREE_FUNDTRANSFER'`
- For each, load `FundsTransfer` by `customer_id`, call `SalesforceServiceImpl.pushFunds` equivalent
- On HTTP 200, mark `salesforce_push=True`, `push_msg='SUCCESS'`

**`sync_payment_link_responses`** (every 30 min -- Java cron `0 */30 * * * *`):
- Query `OrderDetails` where `updaste_date > (now - 30min)` and `order_status != 'ACTIVE'` and `partner_id` is not null/empty
- For each, load partner `UserDetail`, build template context, send email via email service

### 7. Wire payment state into onboarding/profile

- In profiles `checkstatus` / `v2/checkstatus`, set `fundTransfer: "1"` when `FundsTransfer` exists with `order_status='SUCCESS'` for the customer (or cheque deposit path)
- For `getFirstFundTransfer`, add read-only `AutoInvestment` model; if marketplace module is not migrated yet, handle the missing table gracefully with try/except

### 8. Test and update docs

- Add unit tests for: order creation validation, partner `referById` check, webhook v1 parsing, webhook v2 JSON parsing, idempotency (duplicate SUCCESS), FAILED error fields, unknown order audit, NET_BANKING deduction, short URL generation/redirect, first-fund-transfer logic, SF sync task
- Update [`doc/DJANGO_MIGRATION_STATUS.md`](doc/DJANGO_MIGRATION_STATUS.md) with route completion status

## Main Flow

```mermaid
sequenceDiagram
    participant clientApp as ClientApp
    participant djangoApi as DjangoAPI
    participant cashfreePg as CashfreePG
    participant celeryWorker as CeleryWorker
    participant salesforce as Salesforce

    clientApp->>djangoApi: POST cashfreeOrderCreate (JWT)
    djangoApi->>djangoApi: ValidateCustomerAndBank
    djangoApi->>cashfreePg: POST /pg/orders
    cashfreePg-->>djangoApi: OrderAndSession
    djangoApi->>djangoApi: SaveOrderDetails
    djangoApi-->>clientApp: OrderDetails + paymentSessionId

    Note over cashfreePg,djangoApi: User completes payment

    cashfreePg->>djangoApi: POST v2/webhookendpoint3 (Public)
    djangoApi->>djangoApi: IdempotencyCheck
    djangoApi->>djangoApi: UpsertFundsTransfer
    djangoApi->>djangoApi: "Flyy/AppsFlyer/MoEngage (async)"
    djangoApi->>celeryWorker: QueueFundTransferSync
    celeryWorker->>salesforce: PushFundsTransfer

    clientApp->>djangoApi: GET getOrderStatusByOrderId (JWT)
    djangoApi-->>clientApp: OrderDetails + txMsg
```

## Key Implementation Notes

- **Transient fields**: `paymentSessionId` and `firstFundTransfer` in Java `OrderDetails` are `@Transient` -- they must NOT be database columns in Django. Add them only to the API response dict.
- **Column typo**: All payment tables use `updaste_date` (Java typo) for the update timestamp column. Use `db_column="updaste_date"` in all models, matching existing [`banking/models.py`](investor/banking/models.py).
- **NET_BANKING_AMT = 15**: Java `MonexoConstant.NET_BANKING_AMT`. Define in `payments/constants.py`.
- **Message cleanup**: Both v1/v2 webhooks strip `%3A`, `00`, `43`, `U69`, `30`, `K1` and replace `+` with space in transaction messages. Preserve this exactly.
- **MIP default option 4**: On v2 webhook SUCCESS, Java creates a default MIP record with `mipOptionId=4` if none exists. Defer this side effect if the MIP model/service is not yet migrated; log a warning instead.
- **Integration stubs**: Flyy, AppsFlyer, MoEngage events should be gated behind `MOCK_FLYY`, `MOCK_APPSFLYER`, `MOCK_MOENGAGE` flags (some already exist in settings).

## Key Risks

- Cashfree PG runtime config (`clientId`, `clientSecret`, `order-url`, `notify-url`, `return-url`) may not be fully documented; must be recovered from deployment config.
- The v1 webhook parses raw URL-encoded strings with manual substring extraction (not standard form parsing) -- fragile but must match Java exactly.
- Every-minute fund-transfer sync needs idempotency to avoid duplicate Salesforce pushes across concurrent runs.
- Exact legacy URL spellings must be preserved: `shorternUrl`, `cash-free-payment-getway-envet`, `updaste_date`.
- `getFirstFundTransfer` depends on `AutoInvestment` table (marketplace module) -- needs graceful fallback if table doesn't exist yet.
