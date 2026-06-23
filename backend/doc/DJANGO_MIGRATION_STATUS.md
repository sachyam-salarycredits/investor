# Django Investor Middleware — Migration Status Tracker

> **Purpose:** Compare Java Spring Boot vs Django implementation as each module is built.  
> **Java base:** `/api/v1` (local: `http://localhost:8080/api/v1`)  
> **Django base:** `/api/v1` (local: `http://localhost:8000/api/v1`)  
> **Related:** [MIGRATION_PLAN.md](MIGRATION_PLAN.md) · [05-api-testing-guide.md](05-api-testing-guide.md)

---

## Legend

| Symbol | Meaning |
|--------|---------|
| ✅ | **Done** — HTTP route implemented; test against Java |
| 🔒 | **Done (intentional diff)** — Implemented but auth/behavior differs from Java by design |
| ⚙️ | **Done via command** — No HTTP route; use Django management command instead |
| 🔄 | **Partial** — Some routes/logic done, module not complete |
| ⏳ | **Not started** — Still Java-only |
| 🧪 | **Tested** — Parity with Java confirmed (add date in Notes) |

---

## Module summary

| Module | Django app | Status | HTTP routes | Commands | Notes |
|--------|------------|--------|-------------|----------|-------|
| Authentication & user lifecycle | `accounts` | ✅ | 27/27 | — | JWT, OTP, profile updates, ops helpers |
| Onboarding status | `profiles` | 🔄 | 5/5 status routes | — | Address/nominee/cheque not done |
| KYC | `kyc` + `accounts` | ✅ | 6/6 | — | `pandetails` lives in `accounts` |
| Bank verification & bank data | `banking` | ✅ | 7/7 core | 2 | Ops routes → commands; file uploads deferred |
| Address, nominee, signatory | `profiles` (planned) | ⏳ | 0/8 | — | |
| Payments & fund transfer | `payments` | ✅ | 10/10 | 2 | Webhooks public; SF sync via commands |
| SIP & mandates | `sip` | ✅ | 28/28 | 1 | LotusPay + UPI mocks; SF sync via command |
| Marketplace & investments | `marketplace` | ✅ | 24/24 | — | SF mocks; v2 disabled stubs preserved |
| Auto-investment & MIP | `investing` | ✅ | 9/9 | 3 | SF-first; webhook default MIP via service |
| Engagement (Flyy, AppsFlyer, etc.) | `engagement` | ✅ | 18/18 | 1 | 3 legacy routes remain in `accounts` |
| Content (surveys, quiz, app version) | `content` | ✅ | 8/8 | 8 | `/videoStatus` stays in `profiles` |
| Reporting & schedulers | `operations` | ✅ | 0 | 4 | Investor/PAN/API-log reports via commands |
| Files & documents | `files` | ✅ | 3/3 + public pages | — | Upload routes + T&C PDF/mail assets |
| Shared integrations | `integrations` | ✅ | — | — | Centralized vendor clients; domain apps keep compatibility wrappers |

---

## 1. Authentication & user lifecycle (`accounts`)

**Java sources:** `UserController`, `JwtAuthenticationController`, `WebSecurityConfig`  
**Django app:** `investor/accounts/`

| Method | Path | Django | Java parity | Tested |
|--------|------|--------|-------------|--------|
| POST | `/signup/sendOtp` | ✅ | Same | ☐ |
| POST | `/signup/verifyOtp` | ✅ | Same | ☐ |
| POST | `/login/sendOtp` | ✅ | Same | ☐ |
| POST | `/login/verifyOtp` | ✅ | Same | ☐ |
| POST | `/login/auth-sendOtp` | ✅ | Same (disabled 204) | ☐ |
| POST | `/login/auth-verifyOtp` | ✅ | Same | ☐ |
| GET | `/listOfCustomer` | ✅ | Same | ☐ |
| GET | `/listOfPartnerCustomer` | ✅ | Same | ☐ |
| POST | `/updateProfile` | ✅ | Same | ☐ |
| POST | `/jwt-logout` | ✅ | Same | ☐ |
| GET | `/deleteUsersByMobile/{mobile}` | ✅ | Same (ops risk) | ☐ |
| POST | `/updateUserType` | ✅ | Same | ☐ |
| POST | `/autoLoginByUser` | ✅ | Same | ☐ |
| POST | `/onboardMail` | ✅ | Same | ☐ |
| POST | `/deleteUserOnUat` | ✅ | Same | ☐ |
| POST | `/osUpdate` | ✅ | Same | ☐ |
| POST | `/appsFlyIdUpdate` | ✅ | Same | ☐ |
| POST | `/getCityBylocation` | ✅ | Same | ☐ |
| POST | `/getAgentcode` | ✅ | Same | ☐ |
| POST | `/savedeeplinkvalue` | ✅ | Same | ☐ |
| POST | `/saveAppRating` | ✅ | Same | ☐ |
| GET | `/jwtTokenBySfUser` | ✅ | Same | ☐ |
| POST | `/authenticate` | ✅ | Legacy JWT | ☐ |
| POST | `/register` | ✅ | Legacy | ☐ |
| GET | `/hello` | ✅ | Same | ☐ |
| POST | `/pandetails` | ✅ | In `accounts` (Tartan PAN) | ☐ |

**Profile reads (implemented in `profiles`, not `accounts`):**

| Method | Path | Django | Tested |
|--------|------|--------|--------|
| GET | `/getuserDetails` | ✅ | ☐ |
| GET | `/getUserState` | ✅ | ☐ |

---

## 2. KYC (`kyc`)

**Java sources:** `PanController`, `HyperverseTokenController`  
**Django app:** `investor/kyc/`

| Method | Path | Django | Java parity | Tested |
|--------|------|--------|-------------|--------|
| POST | `/karzaPandetails` | ✅ | Same | ☐ |
| POST | `/aadharupload` | ✅ | Multipart + S3 | ☐ |
| GET | `/getAadharDetails/{customerId}` | ✅ | Same query-param quirk | ☐ |
| GET | `/setAadharEKYC` | ✅ | Same | ☐ |
| POST | `/gethyperverse` | ✅ | Same (non-ResponsePacket) | ☐ |

---

## 3. Onboarding status (`profiles`)

**Java sources:** `StatusCheckController`, `UserController` (video)

| Method | Path | Django | Tested |
|--------|------|--------|--------|
| GET | `/checkstatus` | ✅ | ☐ |
| GET | `/v2/checkstatus` | ✅ | ☐ |
| POST | `/videoStatus` | ✅ | ☐ |

---

## 4. Bank verification & bank data (`banking`)

**Java sources:** `PennyDropController`, `CashfreeBankVerificationController`, `BankDetailsSaveController`, `BankDetailsController`, `SipController`, `UserController`  
**Django app:** `investor/banking/`

### 4a. Implemented HTTP routes

| Method | Path | Django | Java parity | Tested | Notes |
|--------|------|--------|-------------|--------|-------|
| POST | `/verifyBankAC` | ✅ | Same | ☐ | Cashfree primary; IDFC fallback |
| POST | `/authorize` | ✅ | Same | ☐ | Returns **plain text** token |
| POST | `/validateAccount` | ✅ | Same | ☐ | IDFC penny drop; `referBy` auth |
| POST | `/saveBankDetails` | ✅ | Same | ☐ | Salesforce-first; state 2 |
| POST | `/getBankDetails` | ✅ | Same | ☐ | IFSC lookup from `BANKS_DATA` |
| GET | `/bankDetailByCid` | 🔒 | Partial | ☐ | Mock NACH unless env configured |
| POST | `/uploadBankDetails` | 🔒 | Stricter auth | ☐ | Java public → Django admin key |

### 4b. Implemented via management commands (not HTTP)

| Java route | Java behavior | Django replacement | Command |
|------------|---------------|-------------------|---------|
| POST `/uploadIfsc?filepath=` | Server filepath IFSC import | ⚙️ Admin-only command | `python manage.py import_ifsc_from_excel <filepath>` |
| GET `/hitBankDataCsvFile` | Async CSV → `BANKS_DATA` | ⏳ Not migrated | — |
| Cron `schedulePennyDropBankDetailsSave` | Every minute SF retry | ⚙️ Manual/cron command | `python manage.py sync_penny_drop_bank_details` |

### 4c. Deferred to other modules

| Method | Path | Planned Django home | Status |
|--------|------|---------------------|--------|
| GET | `/getGovtDataByPinCode/{pinCode}` | `profiles` or `content` | ⏳ |

File upload routes (`/uploadFileDetails`, `/uploadFileAll`, `/downloadFileUrl`) are implemented in the `files` app — see **Files & documents** section below.

### 4d. Banking business rules checklist

| Rule | Django | Tested |
|------|--------|--------|
| Customer ownership on protected routes | ✅ | ☐ |
| Cashfree name match ≥ 60 | ✅ | ☐ |
| 2-attempt / 7-day limits | ✅ | ☐ |
| Screen state 2 (manual save) / 3 (verified) | ✅ | ☐ |
| `bank_details_save` upsert | ✅ | ☐ |
| `cashfree_bank_response` persistence | ✅ | ☐ |
| `penny_drop` graph persistence | ✅ | ☐ |
| Salesforce async push + retry | ✅ / ⚙️ command | ☐ |
| Flyy `penny_drop` on first save | ✅ (mock) | ☐ |
| Live Cashfree (non-mock) | 🔒 env required | ☐ |
| Live IDFC mTLS (non-mock) | 🔒 certs required | ☐ |

---

## Files & documents (`files`)

**Java sources:** `FileUploadDownloadService`, `S3ServiceFile`, `PdfEditingService`, `EmailServiceImpl`, `ViewController`  
**Django app:** `investor/files/`

| Method | Path | Django | Auth | Tested |
|--------|------|--------|------|--------|
| POST | `/uploadFileDetails` | ✅ | JWT + customer ownership | ☐ |
| POST | `/uploadFileAll` | ✅ | JWT | ☐ |
| GET | `/downloadFileUrl` | ✅ | JWT | ☐ |
| GET | `/t-c` | ✅ | Public | ☐ |
| GET | `/partner-t-c` | ✅ | Public | ☐ |
| GET | `/img/<name>` | ✅ | Public | ☐ |

**Non-HTTP:** T&C DOCX→PDF generation via `docxtpl` + LibreOffice (`MOCK_PDF_GENERATION`), wired from signup verify and marketplace first-login flows. Mail templates migrated under `files/templates/files/mail/`.

---

## 5. Profiles — address, nominee, cheque (not started)

**Java sources:** `AddressController`, `NomineeDetailsController`, `ChequeDepositController`  
**Planned app:** `profiles` (extend)

| Method | Path | Status |
|--------|------|--------|
| POST | `/updateOfficeAddress` | ⏳ |
| POST | `/updateResidentAddress` | ⏳ |
| POST | `/savenomineeDetails` | ⏳ |
| GET | `/getnomineeDetails` | ⏳ |
| POST | `/saveChequeDepositoryUpload` | ⏳ |
| GET | `/getChequeDetails` | ⏳ |
| POST | `/saveAuthorizedSignatory` | ⏳ |
| GET | `/getAuthorizedSignatory` | ⏳ |

---

## 6. Payments (`payments`)

**Java sources:** `CashFreeOrderController`, `WebHookController`, `UserController` (payment links), `SchedularService`  
**Django app:** `investor/payments/`

| Method | Path | Django | Auth | Tested |
|--------|------|--------|------|--------|
| POST | `/cashfreeOrderCreate` | ✅ | JWT + customer ownership | ☐ |
| POST | `/partnerClientOrderCreate` | ✅ | JWT + partner ownership | ☐ |
| GET | `/getOrderStatusByOrderId/{orderId}` | ✅ | JWT | ☐ |
| GET | `/getFirstFundTransfer` | ✅ | Public | ☐ |
| POST | `/webhookendpoint3` | ✅ | Public (v1 raw body) | ☐ |
| POST | `/cash-free-payment-getway-envet` | ✅ | Public (v1 alias) | ☐ |
| POST | `/v2/webhookendpoint3` | ✅ | Public (v2 JSON) | ☐ |
| POST | `/v2/cash-free-payment-getway-envet` | ✅ | Public (v2 alias) | ☐ |
| POST | `/shorternUrl` | ✅ | Public | ☐ |
| GET | `/paymentLink/{paymentKey}` | ✅ | Public redirect | ☐ |

**Management commands (Java schedulers):**

| Command | Java equivalent | Status |
|---------|-----------------|--------|
| `sync_cashfree_fund_transfers` | `cashFreeFundTransferSchedular` (every minute) | ✅ |
| `sync_payment_link_responses` | `paymentLinkResponse` (every 30 min) | ✅ |

**Notes:** `FundsTransfer` rows written on webhook SUCCESS feed existing `profiles.status_check_service._fund_transfer_flag`. MIP default option 4 on v2 SUCCESS. `MOCK_CASHFREE_ORDERS` / `MOCK_SALESFORCE` for local dev.

---

## 7. SIP & mandates (`sip`) — done

**Java sources:** `SipController`, `MultipleSIPController`, `WebHookController` (LotusPay + UPI callback)

**Django app:** `investor/sip/`

| Method | Path | Django | Java parity | Tested |
|--------|------|--------|-------------|--------|
| POST | `/createSip` | ✅ | JWT + ownership; LotusPay amount ×100 | |
| POST | `/v2/createSip` | ✅ | Multiple SIP row + sipNum | |
| GET | `/getSipDetails` | ✅ | Recalculates month_duration on read | |
| POST | `/getSipDetailsByCustomerIdAndSourceId` | ✅ | JWT + ownership | |
| POST | `/saveSipDataFromLotasPay` | ✅ | Public; manual save | |
| POST | `/sipTongle` | ✅ | SF-first toggle | |
| POST | `/v2/sipToggle` | ✅ | SF-first toggle v2 | |
| POST | `/cancelSipWithToggle` | ✅ | Stub (Java empty) | |
| POST | `/lotas-pay-payment-getway-envet` | ✅ | AES/CBC decrypt webhook | |
| POST | `/lotas-pay-payment-getway-envet-test` | ✅ | Same handler as prod webhook | |
| POST | `/validateMandate` | ✅ | Public UAT; MOCK_IDFC_UPI | |
| POST | `/createMandate` | ✅ | Public UAT | |
| POST | `/executeMandate` | ✅ | Public; returns null body | |
| POST | `/checkMandateStatus` | ✅ | Public stub | |
| POST | `/predebitNotification` | ✅ | Public stub | |
| POST | `/monexoUpiCallBack` | ✅ | 30s delayed execute thread | |
| POST | `/getNameMatch` | ✅ | Jaro-Winkler ≥ 0.75 | |
| POST | `/getAuthTwoToken` | ✅ | Stub (Java NPE) | |
| GET | `/multipleSipType` | ✅ | Public | |
| GET | `/getListofSipData` | ✅ | JWT + ownership | |
| POST | `/uploadNachResponse` | ✅ | Public multipart | |
| GET | `/getMsipAmount` | ✅ | Public | |
| GET | `/updateOldSipdata` | ✅ | Public backfill | |
| GET | `/getExcelData` | ✅ | Stub | |
| GET | `/testCron` | ✅ | Stub | |
| GET | `/sipLumpsumData` | ✅ | If table exists | |

**Management command:** `sync_sip_salesforce` — retries pending SIP Salesforce pushes (Java minute cron).

> Note: `/bankDetailByCid` remains in `banking` for SIP bank lookup.

---

## 8. Marketplace & investments (`marketplace`)

**Java sources:** `SalesForceController`, `StatementController`, `UserController` (withdrawal/portfolio/partner)  
**Django app:** `investor/marketplace/`

| Method | Path | Django | Auth | Notes |
|--------|------|--------|------|-------|
| GET | `/getAmountDetails` | ✅ | JWT + ownership | SF proxy; updates screen state 4 |
| GET | `/v2/getAmountDetails` | ✅ | Public | Balance cache, T&C email stub, base64 wrap |
| GET | `/getSecondaryMarketList` | ✅ | JWT + ownership | SF proxy |
| GET | `/v2/getSecondaryMarketList` | ✅ | JWT + ownership | Disabled stub 204/FAILED |
| GET | `/getprimeryMarketLoans` | ✅ | JWT + ownership | SF proxy |
| GET | `/v2/getprimeryMarketLoans` | ✅ | JWT + ownership | SF proxy + base64 wrap |
| GET | `/getPrimaryMarketLoanDetail` | ✅ | JWT + ownership | SF proxy |
| POST | `/saveMarketLoanCheckOut` | ✅ | JWT + list ownership | AppsFlyer + Flyy on success |
| POST | `/secondaryMarketLoanCheckOut` | ✅ | JWT + list ownership | SF proxy |
| GET | `/getRedimptionLoanAmount` | ✅ | JWT + ownership | SF proxy |
| GET | `/v2/getRedemptionLoanAmount` | ✅ | Public | Disabled stub 204/FAILED |
| POST | `/getRedimptionLoanUpdated` | ✅ | JWT + list ownership | Redemption email stub on success |
| GET | `/getInvesmentDetails` | ✅ | JWT only | SF proxy |
| GET | `/getStatement` | ✅ | JWT + ownership | Returns 401 packet on auth fail |
| GET | `/getPartnerStatement` | ✅ | Public | SF proxy (Java auth commented out) |
| POST | `/withdrawal` | ✅ | JWT + list ownership | 9AM–11PM window, 72h bank guard, password-grant SF |
| GET | `/getPortfolioDetails` | ✅ | Public | SF proxy |
| GET | `/portfolioRiskDetails` | ✅ | Public | SF proxy |
| GET | `/portfolioTabStatus` | ✅ | Public | Local `portfolio_status` read |
| GET | `/getDeleqDetails` | ✅ | Public | Local USER_DETAILS check (`1`/`0`) |
| POST | `/partnerClient` | ✅ | JWT + ownership | SF + profile image enrichment |
| POST | `/dashboardSummary` | ✅ | Public | SF + profile image enrichment |
| POST | `/businessIncrease` | ✅ | Public | SF + profile/link enrichment |

**Excluded:** `POST /sipStausMail` remains in `sip` module.

---

## 8.5 Auto-investment & MIP (`investing`)

**Java sources:** `AutoinvestmentController`, `AutoinvestmentService`, `MipController`, `MipServiceImpl`  
**Django app:** `investor/investing/`

| Method | Path | Django | Auth | Notes |
|--------|------|--------|------|-------|
| POST | `/saveandModifyAutoInvestments` | ✅ | JWT + ownership | SF-first PUT; AppsFlyer every save; Flyy on first create |
| POST | `/autoTongle` | ✅ | JWT + ownership | `mipFlag=false`; may pre-save stub before SF |
| GET | `/getAutoinvestmentDetails` | ✅ | JWT + ownership | Includes `flag` from preset match |
| GET | `/getAutoinvestDate` | ✅ | Public | All `auto_investment_data` rows |
| GET | `/getMipDetails` | ✅ | JWT only | `partnerList` on "Donate Full Interest" only |
| POST | `/saveMipDetails` | ✅ | JWT + ownership | SF-first POST; `enable=true`; Flyy/MoEngage on first create |
| POST | `/mipTongle` | ✅ | JWT + ownership | `mipFlag=true` before shared SF toggle |
| GET | `/getMipDetail` | ✅ | JWT + ownership | Null `statusCode` on exception (Java parity) |
| POST | `/savePartnerAndCause` | ✅ | JWT + mobile header | `deleteAll` + `saveAll` on `mip_partner` |

**Management commands (Java ops routes):**

| Java ops route | Django command |
|----------------|----------------|
| `/prod-mip-data-update` | `prod_mip_data_update` |
| `/prod-mipFlag-updateJava` | `prod_mip_flag_update` |
| `/prod-mip-man-diff` | `prod_mip_manual_diff` |

**Cross-module wiring:**

| Consumer | Django location |
|----------|-----------------|
| Onboarding status auto-invest / MIP flags | `profiles/status_check_service.py` → `investing.models` |
| Profile `getAllDetails` MIP read | `profiles/services.py` → `investing.models.Mip` |
| `getFirstFundTransfer` auto-invest enable | `payments/services/order_service.py` → `investing.models.AutoInvestment` |
| Default MIP after v2 fund transfer | `payments/services/webhook_service.py` → `investing.services.mip_service.ensure_default_mip` |

---

## 8.6 Engagement — Flyy, AppsFlyer, MoEngage, segments (`engagement`)

**Java sources:** `UserController`, `FlyyTriggerController`, `MoEngageController`, `WebHookController`, `AppsFlyerService`, `SegmentTriggerService`, `SchedularService`  
**Django app:** `investor/engagement/`

| Method | Path | Django | Auth | Notes |
|--------|------|--------|------|-------|
| POST | `/getOffer` | ✅ | Public | Uses `customerId`; enriches `fly_vedio` flags |
| GET | `/getReferByData` | ✅ | Public | Query param `userName` |
| POST | `/setSegementForUser` | ✅ | Public | Flyy segment sync |
| GET | `/getSegementByUser` | ✅ | Public | |
| POST | `/FlyyUserToken` | ✅ | JWT | |
| POST | `/flyyRefer` | ✅ | Public | Webhook; partner/customer validation paths |
| POST | `/flyEventcount` | ✅ | Public | Prod batch |
| POST | `/flyEventcounttest` | ✅ | Public | Test batch (different SF flag logic) |
| GET | `/partnerIos` | ✅ | Public | AppsFlyer CSV sync trigger |
| GET | `/partnerAndroid` | ✅ | Public | |
| GET | `/investerIos` | ✅ | Public | |
| GET | `/investerAndroid` | ✅ | Public | |
| POST | `/createMoeuser` | ✅ | Public | Dual-app fanout for partners |
| POST | `/moEventTrigger` | ✅ | Public | |
| POST | `/appsFlyIdUpdate` | ✅ | Public | Still routed via `accounts` (delegates to engagement) |
| POST | `/savedeeplinkvalue` | ✅ | Public | Still routed via `accounts` |
| POST | `/saveAppRating` | ✅ | Public | Still routed via `accounts` |

**Management commands:**

| Java scheduler | Django command |
|----------------|----------------|
| AppsFlyer CSV sync (4 app IDs) | `sync_appsflyer_attribution` |

**Cross-module wiring:**

| Trigger | Django location |
|---------|-----------------|
| Signup segment `Lender-Not-Funded` | `accounts/services/signup_service.py` |
| eKYC Flyy `ekyc_completed` | `kyc/services/aadhar_service.py` |
| Penny drop Flyy | `banking/integrations/flyy_client.py` |
| Fund transfer Flyy/AppsFlyer/MoEngage | `payments/integrations/event_stubs.py` |
| Auto-invest / MIP events | `investing/integrations/event_stubs.py` |
| Marketplace events | `marketplace/integrations/event_stubs.py` (re-exports payments) |
| SIP MoEngage + scheduler AppsFlyer/partner_sip | `sip/services/sip_service.py`, `sip/tasks.py` |

**Mock flags:** `MOCK_FLYY`, `MOCK_APPSFLYER`, `MOCK_MOENGAGE` (default `true` in dev).

---

## 9. Content — implemented

| Method | Path | Status |
|--------|------|--------|
| GET | `/getAppVersion` | ✅ |
| GET | `/getAppVerPartner` | ✅ |
| GET | `/getAppVerBorrower` | ✅ |
| GET | `/getVideosData` | ✅ |
| GET | `/getSurveyData` | ✅ |
| GET | `/getQuizData` | ✅ |
| POST | `/surveyResponse` | ✅ |
| POST | `/quizResponse` | ✅ |

**Management commands:** `backup_survey_data`, `backup_survey_responses`, `backup_quiz_data`, `backup_quiz_responses`, `survey_investor_report`, `survey_partner_report`, `quiz_investor_report`, `quiz_partner_report`

**Note:** `POST /videoStatus` is implemented in `profiles` (onboarding flag), not in `content`.

---

## 10. Operations & schedulers

| Java scheduler / ops | Django | Status |
|---------------------|--------|--------|
| `schedulePennyDropBankDetailsSave` | `sync_penny_drop_bank_details` | ⚙️ Command only |
| `scheduleCashFreeFundTransfer` | `sync_cashfree_fund_transfers` | ⚙️ Command only |
| `scheduleSIP` | `sync_sip_salesforce` | ⚙️ Command only |
| AppsFlyer CSV sync (4 app IDs) | `sync_appsflyer_attribution --target=...` | ⚙️ Command only |
| `dailyInvesterReport` | `daily_investor_report` | ⚙️ Command only |
| `monthlyInvesterReport` | `monthly_investor_report` | ⚙️ Command only |
| `getApiLogsSchedular` | `email_api_log_summary` | ⚙️ Command only |
| `panVerifyReport` | `pan_verify_report` | ⚙️ Command only |
| Survey/quiz backup crons | `content` management commands | ✅ |
| `paymentLinkResponse` | `sync_payment_link_responses` | ⚙️ Command only |

See [scheduler-runbook.md](scheduler-runbook.md) for cron mappings.

---

## 11. Cross-module dependencies (verify when cutting over)

These Java flows **use bank data** but are **not** in the `banking` app:

| Consumer | Java location | Django status |
|----------|---------------|---------------|
| Profile shows bank account | `UserService.getAllDeatails` | 🔄 via `getuserDetails` |
| Withdrawal 72h hold after bank change | `UserController.withdrawal` | ✅ |
| Payment order uses registered bank | `CashFreeServiceImpl` | ✅ |
| Onboarding status bank flag | `StatusCheckService` | ✅ via `investing` models |
| Default MIP after fund transfer | `CashFreeServiceImpl` webhook | ✅ via `ensure_default_mip` |
| Auto-invest enable in first fund transfer | `CashFreeServiceImpl` | ✅ via `investing.models.AutoInvestment` |

---

## 12. Environment & mock flags (per module)

| Flag | Module | Default (dev) |
|------|--------|---------------|
| `MOCK_SMS` | accounts | `true` |
| `MOCK_PAN_VERIFY` | accounts | `true` |
| `MOCK_SALESFORCE` | all | `true` |
| `MOCK_KARZA` | kyc | `true` |
| `MOCK_S3` | kyc, files | `true` |
| `MOCK_PDF_GENERATION` | files | `true` |
| `MOCK_CASHFREE_BANK_VERIFY` | banking | `true` |
| `MOCK_IDFC_PENNY_DROP` | banking | `true` |
| `MOCK_FLYY` | banking, engagement | `true` |
| `MOCK_APPSFLYER` | engagement | `true` |
| `MOCK_MOENGAGE` | engagement | `true` |
| `MOCK_NACH_LOOKUP` | banking | `true` |

**UAT sign-off:** Re-test critical paths with mocks `false` and real credentials.

---

## 13. Shared integrations (`integrations`)

**Django app:** `investor/integrations/` — centralized vendor HTTP clients (no public routes).

| Namespace | Clients | Legacy wrapper paths |
|-----------|---------|----------------------|
| `integrations.salesforce` | auth, marketplace, investing, segments, accounts | `marketplace/integrations/salesforce_marketplace_client.py`, `investing/integrations/salesforce_investing_client.py`, `engagement/integrations/segment_client.py`, `accounts/services/salesforce_stub.py` (payload builders only) |
| `integrations.cashfree` | bank verify, payment gateway | `banking/integrations/cashfree_client.py`, `payments/integrations/cashfree_pg_client.py` |
| `integrations.idfc` | penny drop, UPI | `banking/integrations/idfc_penny_drop_client.py`, `sip/integrations/idfc_upi_client.py` |
| `integrations.lotuspay` | NACH client, webhook crypto | `sip/integrations/lotuspay_client.py`, `sip/integrations/lotuspay_crypto.py` |
| `integrations.kyc` | Karza, HyperVerge, Tartan | `kyc/integrations/karza_client.py`, `kyc/integrations/hyperverge_client.py`, `accounts/services/pan_service.py` (business logic) |
| `integrations.storage` | S3 upload/download | `files/integrations/s3_service.py`, `kyc/integrations/s3_service.py` |
| `integrations.engagement` | Flyy, AppsFlyer, MoEngage | `engagement/integrations/*_client.py` |
| `integrations.messaging` | NetCore SMS, email delivery | `accounts/services/sms_service.py`, `accounts/services/email_service.py` |
| `integrations.utility` | Nominatim reverse geocode | `accounts/services/user_details_service.py` (business logic) |

**Not moved:** `event_stubs.py` files in `sip`, `investing`, `payments`, `marketplace` — these delegate to `engagement.services.engagement_events`.

**UAT:** Disable relevant `MOCK_*` flags and configure vendor URLs/certs from deployment `application.yml`.

---

## 14. Per-module test checklist template

Copy this block when you finish each module:

```markdown
### Module: ___________
- [ ] All HTTP routes return same `statusCode` / `message` shape as Java
- [ ] Auth rules match (public vs JWT vs customer ownership)
- [ ] DB rows written to same tables with expected values
- [ ] Screen state / SF sync behavior verified
- [ ] Tested with mocks ON (local)
- [ ] Tested with mocks OFF (UAT)
- [ ] Date tested: ___________
- [ ] Tester: ___________
```

---

## 14. Quick reference — Django apps & files

| App | `urls.py` | Management commands |
|-----|-----------|---------------------|
| `accounts` | `investor/accounts/urls.py` | — |
| `profiles` | `investor/profiles/urls.py` | — |
| `kyc` | `investor/kyc/urls.py` | — |
| `banking` | `investor/banking/urls.py` | `import_ifsc_from_excel`, `sync_penny_drop_bank_details` |
| `payments` | `investor/payments/urls.py` | `sync_cashfree_fund_transfers`, `sync_payment_link_responses` |
| `investing` | `investor/investing/urls.py` | `prod_mip_data_update`, `prod_mip_flag_update`, `prod_mip_manual_diff` |
| `engagement` | `investor/engagement/urls.py` | `sync_appsflyer_attribution` |
| `sip` | `investor/sip/urls.py` | `sync_sip_salesforce` |
| `content` | `investor/content/urls.py` | backup/report commands (8) |
| `files` | `investor/files/urls.py` | — |
| `operations` | — | `daily_investor_report`, `monthly_investor_report`, `email_api_log_summary`, `pan_verify_report` |

**Run Django locally:**

```bash
cd investor
.venv/bin/python manage.py runserver 8000
```

**Run all banking unit tests:**

```bash
cd investor && .venv/bin/python manage.py test banking.tests -v 2
```

---

## 15. Overall migration progress

| Category | Count |
|----------|-------|
| Modules complete (app-facing HTTP) | 10 — auth, KYC, banking, payments, sip, marketplace, investing, engagement, content, files |
| Modules partial | 1 — profiles (status only) |
| Modules not started | 2+ — address/nominee, legacy ops HTTP triggers |

**Banking module verdict:** Core app flows are **complete**. File upload routes now live in `files`. Cross-module consumers (address/nominee cheque/signatory) remain pending in `profiles`.
