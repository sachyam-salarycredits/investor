---
name: Frontend Django Alignment
overview: Align the Flutter Monexo investor app to work end-to-end against the Django backend (`backend/investor/`) at `/api/v1/`, fixing the few endpoint gaps, wiring incomplete flows (SIP UPI), and validating every investor journey against the backend documentation in `backend/doc/`.
todos:
  - id: env-config
    content: Update frontend base URLs and local dev config to target Django /api/v1/ consistently
    status: pending
  - id: pincode-endpoint
    content: Implement GET /getGovtDataByPinCode/{pinCode} in Django profiles (or frontend direct fallback)
    status: pending
  - id: dead-endpoints
    content: Remove getCashFreeToken and saveFundTranserDetails dead code from api_constant.dart and app_state_provider.dart
    status: pending
  - id: auth-kyc-bank
    content: Test and fix auth, KYC, and banking flows against Django mocks (PAN format, multipart, penny drop)
    status: pending
  - id: profiles-payments
    content: Test and fix profiles (nominee, signatory, address, cheque) and Cashfree fund transfer flow
    status: pending
  - id: sip-upi-wire
    content: Add API URLs + provider methods and wire sip_upi_screen1/2/3 to Django mandate endpoints
    status: pending
  - id: marketplace-portfolio
    content: Validate marketplace v2 encrypted responses, checkout, portfolio, withdraw, and redemption flows
    status: pending
  - id: onboarding-nav
    content: Verify v2/checkstatus and userStage routing in moveInitialPage after each onboarding step
    status: pending
  - id: e2e-testing
    content: Run full 14-flow testing matrix and update DJANGO_MIGRATION_STATUS.md checkboxes
    status: pending
isProject: false
---

# Monexo Investor Frontend — Django Backend Alignment Plan

## Current state

The Flutter app ([`frontend/`](frontend/)) is a mature investor client (~70 API calls in [`app_state_provider.dart`](frontend/lib/providers/app_state_provider.dart), URLs in [`api_constant.dart`](frontend/lib/utils/api_constant.dart)). The Django rewrite ([`backend/investor/`](backend/investor/)) documents ~150 routes with near-complete parity per [`backend/doc/DJANGO_MIGRATION_STATUS.md`](backend/doc/DJANGO_MIGRATION_STATUS.md).

**Good news:** Most frontend `APIUrls` already match Django routes (auth, KYC, banking, profiles, payments, SIP eMandate, marketplace v2, investing, engagement, content). Dev is already pointed at Django via ngrok (`/api/v1/`).

**Gaps:** 3 endpoint mismatches, 1 unwired UI flow (SIP UPI), environment config still references legacy Java paths for QA/Prod, and no systematic E2E validation against Django mocks.

```mermaid
flowchart LR
  subgraph flutter [Flutter App]
    APIUrls[api_constant.dart]
    Provider[AppStateProvider]
    Screens[Feature Screens]
  end
  subgraph django [Django /api/v1]
    accounts[accounts]
    profiles[profiles]
    kyc[kyc]
    banking[banking]
    payments[payments]
    sip[sip]
    marketplace[marketplace]
    investing[investing]
    engagement[engagement]
    content[content]
    files[files]
  end
  Screens --> Provider --> APIUrls
  APIUrls --> django
```

---

## Phase 1 — Environment and connectivity

**Goal:** All environments can target Django consistently.

| File | Change |
|------|--------|
| [`frontend/lib/utils/constants.dart`](frontend/lib/utils/constants.dart) | Add a configurable `devBaseUrl` (localhost:8000 or deployed Django URL) instead of hardcoded ngrok; keep `Environments.Dev` as default |
| [`frontend/lib/utils/api_constant.dart`](frontend/lib/utils/api_constant.dart) | Update `prodBaseUrl` and `awsUrl` from `/monexo-service-v1/` → `/api/v1/` when Django is deployed; add comment mapping to [`backend/doc/04-local-setup.md`](backend/doc/04-local-setup.md) |
| [`frontend/lib/supporting_file/api_calling.dart`](frontend/lib/supporting_file/api_calling.dart) | Verify `Authorization: Bearer` header attachment and `ngrok-skip-browser-warning` only when URL contains ngrok |

**Local dev pairing:**
- Django: `cd backend/investor && .venv/bin/python manage.py runserver 8000`
- Flutter: point `devBaseUrl` to `http://10.0.2.2:8000/api/v1/` (Android emulator) or machine IP for physical device
- Use Django mocks from [`.env.example`](backend/investor/.env.example): `MOCK_SMS=true`, `MOCK_SALESFORCE=true`, `MOCK_CASHFREE_ORDERS=true`, etc.

---

## Phase 2 — Fix endpoint gaps (blockers)

### 2a. Pincode lookup — `GET /getGovtDataByPinCode/{pinCode}`

**Status:** Frontend calls it in `getCityState()` ([`app_state_provider.dart:598`](frontend/lib/providers/app_state_provider.dart)); Java has it ([`PinCodeGovtController.java`](backend/src/main/java/com/monexo/serviceimpl/PinCodeGovtController.java)); **Django does not**.

**Used by:** nominee detail, profile address screens (city/state auto-fill from pincode).

**Fix (backend, small):** Add a proxy view in `profiles` (or `content`) mirroring Java — calls data.gov.in with the API key already in [`constants.dart`](frontend/lib/utils/constants.dart) (`pincodeApiKey`), returns `ResponsePacket` with `{ records: [...] }` shape the frontend expects:

```dart
// frontend expects:
response["data"]["records"][0]  → PinCodeDetail.fromJson
```

**Alternative (frontend-only):** Uncomment the direct data.gov.in URL in `api_constant.dart` and bypass backend — less ideal for parity but unblocks quickly.

### 2b. Dead / legacy endpoints — remove or redirect

| Frontend URL | Backend | Action |
|--------------|---------|--------|
| `getCashFreeToken` | Does not exist in Java or Django | **Remove** `getCashFreeToken()` method; fund transfer already uses `cashfreeOrderCreate` via `getCashFreeTokenWeb()` in [`fund_transfer_screen.dart`](frontend/lib/modules/onboardingSteps/screens/fund_transfer_screen.dart) |
| `saveFundTranserDetails` | Does not exist | **Remove** dead `saveFundTransferDetails()` — never called from UI; fund transfer completion is handled by Cashfree webhooks → Django `sync_cashfree_fund_transfers` |

### 2c. Confirm profiles routes (doc is stale)

[`DJANGO_MIGRATION_STATUS.md`](backend/doc/DJANGO_MIGRATION_STATUS.md) §5 marks address/nominee/cheque as "not started", but [`profiles/urls.py`](backend/investor/profiles/urls.py) already exposes all 8 routes with implemented views. **No frontend URL changes needed** — validate via testing only.

---

## Phase 3 — Flow-by-flow alignment (per [`03-business-flows.md`](backend/doc/03-business-flows.md))

Test and fix each flow against Django with mocks enabled. Primary files to touch only when responses diverge:

### 3.1 Authentication
- **Routes:** `pandetails` → `signup/sendOtp` → `signup/verifyOtp` (or `login/*`)
- **Verify:** DOB format `dd-MM-yyyy` in [`pan_varification.dart`](frontend/lib/modules/authentication/screens/pan_varification.dart); JWT stored; `listOfCustomer` populates `customerId`
- **Response:** `ResponsePacket` with `statusCode` as **string** `"200"` (frontend already checks string)

### 3.2 KYC
- **Routes:** `aadharupload` (multipart), `gethyperverse`, `getAadharDetails`
- **Verify:** HyperVerge token flow in [`hyperverge_api.dart`](frontend/lib/supporting_file/hyperverge_api.dart); multipart field names match Django `kyc` views
- **Note:** `gethyperverse` returns raw HyperVerge JSON (not `ResponsePacket`) — ensure parser handles both shapes

### 3.3 Banking
- **Routes:** `getBankDetails` → `saveBankDetails` → `validateAccount` (penny drop)
- **Verify:** `referBy` / ownership params in [`penny_drop_screen.dart`](frontend/lib/modules/bankDetails/screens/penny_drop_screen.dart); screen state updates via `v2/checkstatus`

### 3.4 Profiles (onboarding data)
- **Routes:** `savenomineeDetails`, `saveAuthorizedSignatory`, `updateOfficeAddress`, `updateResidentAddress`, `saveChequeDepositoryUpload`
- **Verify:** multipart uploads via `dataPostRequestAllPlatform`; pincode → city/state after Phase 2a fix

### 3.5 Payments (fund transfer)
- **Routes:** `cashfreeOrderCreate` → Cashfree PG (web) → `getOrderStatusByOrderId/{orderId}`
- **Verify:** [`new_fund_transfer_screen.dart`](frontend/lib/modules/onboardingSteps/screens/new_fund_transfer_screen.dart) order params (`customerId`, `orderAmount`, `orderCurrency`); poll order status after redirect
- **Dev note:** Native Cashfree in [`cashfree_api.dart`](frontend/lib/supporting_file/cashfree_api.dart) is disabled — web flow is the Django path; keep as-is for local dev

### 3.6 Onboarding status & navigation
- **Route:** `v2/checkstatus?customerId=` — drives onboarding checklist in [`whats_next_screen.dart`](frontend/lib/modules/onboardingSteps/screens/whats_next_screen.dart)
- **Verify:** `moveInitialPage()` in [`app_router.dart:515`](frontend/lib/routes_management/app_router.dart) maps `userStage` (1–4) from `getuserDetails` correctly after each step completes
- **Fix if needed:** Uncomment/finish the `userStage` bank-details override noted at `app_router.dart:546`

### 3.7 Auto-invest & MIP
- **Routes:** `saveandModifyAutoInvestments`, `getAutoinvestmentDetails`, `autoTongle`, `getMipDetails`, `saveMipDetails`, `mipTongle`
- **Verify:** toggle switches in settings/onboarding call correct endpoints with `customerId`

### 3.8 SIP (eMandate — wired)
- **Routes:** `createSip`, `getSipDetailsByCustomerIdAndSourceId`, `sipTongle`, `bankDetailByCid`
- **Verify:** LotusPay webview return URL handling in [`sip_screen.dart`](frontend/lib/modules/onboardingSteps/screens/sip_screen.dart)

### 3.9 SIP UPI (unwired — needs implementation)
- **Screens exist:** [`sip_upi_screen1.dart`](frontend/lib/modules/onboardingSteps/screens/sip_upi_screen1.dart), `sip_upi_screen2`, `sip_upi_screen3` — **no API calls**
- **Django routes ready:** `validateMandate`, `createMandate`, `executeMandate`, `getNameMatch`, `monexoUpiCallBack`
- **Work:**
  1. Add `APIUrls` entries for UPI mandate endpoints in `api_constant.dart`
  2. Add provider methods in `app_state_provider.dart`
  3. Wire screens: UPI ID validation → mandate creation → status polling → success navigation
  4. Reference Java `SipController` UPI flow in [`03-business-flows.md`](backend/doc/03-business-flows.md) for param shapes

### 3.10 Marketplace & portfolio
- **Routes:** `v2/getprimeryMarketLoans`, `v2/getSecondaryMarketList`, `saveMarketLoanCheckOut`, `secondaryMarketLoanCheckOut`, `getPortfolioDetails`, `portfolioRiskDetails`, `portfolioTabStatus`, `getDeleqDetails`, `withdrawal`, `getStatement`, redemption routes
- **Critical:** v2 list endpoints return **base64-encrypted `data`** — frontend decrypts via `decryptedData()` in provider; verify Django encryption key matches Java (`profiles/crypto.py`)
- **Verify:** filter params, cart checkout payloads in [`new_market_place.dart`](frontend/lib/modules/marketplace/screens/new_market_place.dart)

### 3.11 Engagement & content
- **Routes:** `getOffer`, `getVideosData`, `FlyyUserToken`, `flyyRefer`, `appsFlyIdUpdate`, `setSegementForUser`, `getAppVersion`
- **Verify:** splash version check in [`splash_screen.dart`](frontend/lib/modules/authentication/screens/splash_screen.dart)
- **Out of scope unless requested:** surveys/quizzes (`getSurveyData`, `getQuizData`) — backend ready, no frontend screens

---

## Phase 4 — Response and auth hardening

| Area | File | Check |
|------|------|-------|
| JWT header | `api_calling.dart` | Bearer token on all protected routes; excluded for OTP/signup/public routes per Django `AllowAny` list |
| `statusCode` type | `app_state_provider.dart` | Most checks use string `"200"`; `getCashFreeTokenWeb` parses `data` without status check — add guard |
| Customer ownership | All `customerId` params | Must match JWT user's phone in `USER_DETAILS` or Django returns `401` |
| Session expiry | `api_calling.dart` | 24h client session → redirect to landing; align with Django JWT 24h expiry |
| Error toasts | `Utils.showAlert` | Map Django `204`/`400` messages to user-facing text |

---

## Phase 5 — Testing matrix

Use [`05-api-testing-guide.md`](backend/doc/05-api-testing-guide.md) as the checklist. Run Django with mocks, then walk the Flutter app:

| # | Flow | Key screens | Pass criteria |
|---|------|-------------|---------------|
| 1 | New signup | PAN → personal details → OTP | JWT + customerId received |
| 2 | Login | Login → OTP | JWT, correct `userStage` routing |
| 3 | Bank + penny drop | Bank details → penny drop | `v2/checkstatus` bank step green |
| 4 | KYC | Aadhaar upload | KYC step complete |
| 5 | Nominee + signatory | Nominee, signatory screens | Pincode auto-fill works |
| 6 | Fund transfer | Cashfree web payment | Order status SUCCESS, onboarding advances |
| 7 | SIP eMandate | SIP webview | SIP record in `getSipDetails` |
| 8 | SIP UPI | UPI screens (after wiring) | Mandate created |
| 9 | Auto-invest + MIP | Setup screens | Toggles persist |
| 10 | Marketplace | Browse → cart → checkout | Encrypted loan lists decode |
| 11 | Portfolio | Home + analysis tabs | Charts load from `getPortfolioDetails` |
| 12 | Withdraw / redeem | Withdraw, redemption screens | SF mock returns success |
| 13 | Profile edit | Profile detail | Address updates persist |
| 14 | Logout | Settings | `jwt-logout` clears session |

Update `DJANGO_MIGRATION_STATUS.md` test checkboxes (☐ → 🧪) as each flow passes.

---

## Files most likely to change

**Frontend (primary):**
- [`frontend/lib/utils/api_constant.dart`](frontend/lib/utils/api_constant.dart) — env URLs, new SIP UPI endpoints, remove dead URLs
- [`frontend/lib/providers/app_state_provider.dart`](frontend/lib/providers/app_state_provider.dart) — pincode fallback, SIP UPI methods, dead code removal, response guards
- [`frontend/lib/modules/onboardingSteps/screens/sip_upi_screen*.dart`](frontend/lib/modules/onboardingSteps/screens/) — wire API calls
- [`frontend/lib/routes_management/app_router.dart`](frontend/lib/routes_management/app_router.dart) — `userStage` routing fix if needed

**Backend (one blocker):**
- New `getGovtDataByPinCode` view in [`backend/investor/profiles/`](backend/investor/profiles/) (or `content/`) + register in `urls.py`

**Docs (after testing):**
- Update [`backend/doc/DJANGO_MIGRATION_STATUS.md`](backend/doc/DJANGO_MIGRATION_STATUS.md) §5 profiles status + pincode route

---

## Risk notes

- **Salesforce mocks:** Marketplace, balance, and investment data will be stubbed locally (`MOCK_SALESFORCE=true`) — validate response **shapes**, not real SF data
- **Cashfree:** Web payment works with `MOCK_CASHFREE_ORDERS`; live PG needs prod keys in Django env, not hardcoded in [`constants.dart`](frontend/lib/utils/constants.dart)
- **Encryption:** If marketplace lists fail to decrypt, compare Django `profiles/crypto.py` with frontend `decryptedData()` key/algorithm
- **SIP UPI:** Largest net-new frontend work; eMandate SIP path is already functional
