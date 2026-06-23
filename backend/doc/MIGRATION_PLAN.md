# Monexo Lender Middleware Migration Plan

> **Canonical location:** this file lives in `[doc/MIGRATION_PLAN.md](doc/MIGRATION_PLAN.md)`.  
> For Django Auth/KYC/onboarding implementation status, see `[doc/08-django-auth-kyc-onboarding-plan.md](doc/08-django-auth-kyc-onboarding-plan.md)`.  
> For live Java vs Django route parity tracking, see `[doc/DJANGO_MIGRATION_STATUS.md](doc/DJANGO_MIGRATION_STATUS.md)`.

This document maps the current Spring Boot middleware so it can be migrated to Python Django and Django REST Framework.

Current application:

- Java 8, Spring Boot 2.5.3, WAR artifact `monexo-service-v1`.
- Runtime base path is expected to be `/api/v1`; deployed WAR path is typically `/monexo-service-v1/api/v1`.
- Controllers use a flat URL namespace with no module-level `@RequestMapping`.
- MySQL is accessed through Spring Data JPA repositories.
- JWT secures most routes; login, signup, webhooks, app-version, utility, and several ops routes are public through `WebSecurityConfig`.
- Salesforce is a major system of record. This service orchestrates onboarding, payments, KYC, SIP, reporting, and partner/investor engagement.

Important migration caveat: the full runtime configuration is not present in this checkout. `application.properties` only contains partial local DB hints; docs and scripts reference an `application.yml` that is not in the repository. Integration URLs, credentials, mail settings, AWS settings, and production profile values must be recovered from deployment configuration before a production Django cutover.

## 1. Business Modules


| Module                             | Current responsibility                                                                    | Suggested Django app |
| ---------------------------------- | ----------------------------------------------------------------------------------------- | -------------------- |
| Authentication and user lifecycle  | OTP login/signup, JWT issuance, mobile/customer authorization, logout, user state/profile | `accounts`           |
| Onboarding and KYC                 | PAN, Aadhaar upload, HyperVerge/Tartan/Karza checks, user stage/status                    | `kyc`                |
| Bank verification and bank data    | Penny drop, Cashfree bank verification, IFSC upload, bank detail storage                  | `banking`            |
| Address and nominee                | Residence address, office address, nominees, authorized signatory                         | `profiles`           |
| Payments and fund transfer         | Cashfree order creation, payment links, fund transfer status, Cashfree webhooks           | `payments`           |
| SIP and mandates                   | SIP creation/toggle, NACH, LotusPay webhooks, UPI e-mandates, multiple SIP                | `sip`                |
| Marketplace and investments        | Primary/secondary market, checkout, redemption, statements, portfolio                     | `marketplace`        |
| Auto-investment and MIP            | Auto-investment preferences, MIP choices, partner/cause mapping                           | `investing`          |
| Partner/investor engagement        | Flyy, AppsFlyer, MoEngage, referrals, segments, app ratings, deeplinks                    | `engagement`         |
| Surveys, quiz, videos, app content | Survey/quiz questions and responses, video data, app version                              | `content`            |
| Reporting and scheduled operations | Investor reports, API logs, PAN reports, survey/quiz backups, payment polling             | `operations`         |
| Files and documents                | S3 uploads, templates, PDF/docx generation, static mail assets                            | `files`              |
| Shared integrations                | Salesforce, Cashfree, Karza, Tartan, HyperVerge, NetCore, S3, SMTP, IDFC, LotusPay, Flyy, AppsFlyer, MoEngage, Nominatim | `integrations`       |


## 2. API Catalogue Grouped By Module

All paths below are relative to the runtime API root, usually `/api/v1`.

### Authentication and User Lifecycle

Source files:

- `src/main/java/com/monexo/controller/UserController.java`
- `src/main/java/com/monexo/controller/jwt/JwtAuthenticationController.java`
- `src/main/java/com/monexo/controller/jwt/HelloWorldController.java`


| Method | Path                            | Purpose                                                           | Auth notes                             |
| ------ | ------------------------------- | ----------------------------------------------------------------- | -------------------------------------- |
| POST   | `/signup/sendOtp`               | Send signup OTP                                                   | Public                                 |
| POST   | `/signup/verifyOtp`             | Verify signup OTP and create/link customer                        | Public                                 |
| POST   | `/login/sendOtp`                | Send login OTP                                                    | Public                                 |
| POST   | `/login/auth-sendOtp`           | Authenticated OTP send variant; currently returns failed response | JWT route but effectively disabled     |
| POST   | `/login/verifyOtp`              | Verify OTP and issue JWT                                          | Public                                 |
| POST   | `/login/auth-verifyOtp`         | Verify OTP for authenticated mobile update flow                   | JWT                                    |
| GET    | `/listOfCustomer`               | Customer IDs for mobile number                                    | JWT plus mobile authorization          |
| GET    | `/listOfPartnerCustomer`        | Partner customer IDs for mobile number                            | JWT plus mobile authorization          |
| GET    | `/getUserState`                 | Customer onboarding state                                         | JWT plus customer authorization        |
| GET    | `/getuserDetails`               | User profile details                                              | JWT plus customer authorization        |
| POST   | `/updateProfile`                | Update user profile                                               | JWT plus customer authorization        |
| POST   | `/jwt-logout`                   | Mark token state on user                                          | JWT                                    |
| GET    | `/deleteUsersByMobile/{mobile}` | Delete user by mobile                                             | Public/ops risk                        |
| POST   | `/updateUserType`               | Update Salesforce/user type                                       | Public or allowlisted route            |
| POST   | `/autoLoginByUser`              | Issue login by customer identifier                                | Public or allowlisted route            |
| POST   | `/onboardMail`                  | Send onboarding/refer-by mail                                     | Mixed; no explicit customer auth check |
| POST   | `/deleteUserOnUat`              | UAT delete helper                                                 | Public/ops risk                        |
| POST   | `/osUpdate`                     | Store user OS                                                     | JWT plus customer authorization        |
| POST   | `/appsFlyIdUpdate`              | Save AppsFlyer ID                                                 | Public or allowlisted route            |
| POST   | `/getCityBylocation`            | Reverse geocode location                                          | JWT plus customer authorization        |
| POST   | `/getAgentcode`                 | Get agent code                                                    | JWT plus customer authorization        |
| POST   | `/savedeeplinkvalue`            | Save deeplink attribution                                         | JWT plus customer authorization        |
| POST   | `/saveAppRating`                | Save app rating                                                   | JWT plus customer authorization        |
| GET    | `/jwtTokenBySfUser`             | Issue token for Salesforce user header                            | Public/allowlisted                     |
| POST   | `/authenticate`                 | Legacy username/password JWT login                                | Public                                 |
| POST   | `/register`                     | Legacy user registration                                          | Public                                 |
| GET    | `/hello`                        | Demo endpoint                                                     | Public/allowlisted                     |


Django migration notes:

- Use DRF `SimpleJWT` or a custom JWT service, but preserve token claims and 24-hour expiry during compatibility testing.
- Model OTP as a short-lived record with resend/rate-limit fields instead of storing only current state on the login row.
- Recreate `CommonService.getAuthCustomerId()` as a DRF permission or service that validates requested `customerId` belongs to authenticated mobile number.

### KYC: PAN, Aadhaar, HyperVerge

Source files:

- `src/main/java/com/monexo/controller/PanController.java`
- `src/main/java/com/monexo/controller/HyperverseTokenController.java`


| Method | Path                             | Purpose                                               | Integration                                                              |
| ------ | -------------------------------- | ----------------------------------------------------- | ------------------------------------------------------------------------ |
| POST   | `/karzaPandetails`               | PAN validation through Karza                          | Karza Feign client                                                       |
| POST   | `/pandetails`                    | PAN validation through Tartan/alternate path          | Tartan/HyperVerge fallback in service                                    |
| POST   | `/aadharupload`                  | Upload Aadhaar profile/front/back images and metadata | S3 plus Salesforce                                                       |
| GET    | `/getAadharDetails/{customerId}` | Fetch Aadhaar details                                 | DB; implementation uses `@RequestParam customerId` despite path variable |
| GET    | `/setAadharEKYC`                 | Mark Aadhaar eKYC status                              | DB/Salesforce                                                            |
| POST   | `/gethyperverse`                 | HyperVerge auth/session proxy                         | HyperVerge auth URL                                                      |


Django migration notes:

- Put multipart Aadhaar upload behind DRF parser classes and S3 storage.
- Preserve original request fields because mobile apps may depend on exact parameter names such as `facematchScore`, `aadharfrontImage`, and `aadharbackImage`.
- Verify the route binding bug on `/getAadharDetails/{customerId}` before freezing Django URL compatibility.

### Bank Verification, Bank Files, and IFSC

Source files:

- `src/main/java/com/monexo/controller/PennyDropController.java`
- `src/main/java/com/monexo/controller/CashfreeBankVerificationController.java`
- `src/main/java/com/monexo/controller/BankDetailsSaveController.java`
- `src/main/java/com/monexo/controller/BankDetailsController.java`
- `src/main/java/com/monexo/serviceimpl/PinCodeGovtController.java`


| Method | Path                              | Purpose                                 | Integration/entity                       |
| ------ | --------------------------------- | --------------------------------------- | ---------------------------------------- |
| POST   | `/validateAccount`                | Penny drop account validation           | IDFC penny-drop mTLS; `penny_drop` graph |
| POST   | `/verifyBankAC`                   | Cashfree bank account verification      | Cashfree bank verify                     |
| POST   | `/authorize`                      | Cashfree authorize/token helper         | Cashfree auth                            |
| POST   | `/saveBankDetails`                | Save user bank details                  | `bank_details_save`; Salesforce sync     |
| POST   | `/getBankDetails`                 | Fetch IFSC/bank master data             | `BANKS_DATA`                             |
| POST   | `/uploadBankDetails`              | Upload bank details Excel               | `BANKS_DATA`                             |
| POST   | `/uploadFileDetails`              | Upload customer file                    | local/S3 file service                    |
| POST   | `/uploadFileAll`                  | Upload generic file                     | local file service                       |
| GET    | `/downloadFileUrl`                | Download/generate file URL              | file service                             |
| POST   | `/uploadIfsc`                     | Upload IFSC master from server filepath | ops risk                                 |
| GET    | `/hitBankDataCsvFile`             | Trigger bank CSV import                 | ops risk                                 |
| GET    | `/getGovtDataByPinCode/{pinCode}` | Pincode lookup                          | data.gov.in                              |


Django migration notes:

- Split account verification from bank master upload; do not expose server-filepath ingestion without admin authorization.
- Preserve the penny-drop child object graph if existing MySQL rows must be reused.

### Address, Nominee, Cheque, Authorized Signatory

Source files:

- `src/main/java/com/monexo/controller/AddressController.java`
- `src/main/java/com/monexo/controller/NomineeDetailsController.java`
- `src/main/java/com/monexo/controller/ChequeDepositController.java`


| Method | Path                          | Purpose                          |
| ------ | ----------------------------- | -------------------------------- |
| POST   | `/updateOfficeAddress`        | Save/update office address       |
| POST   | `/updateResidentAddress`      | Save/update residence address    |
| POST   | `/savenomineeDetails`         | Save nominee details             |
| GET    | `/getnomineeDetails`          | Fetch nominee details            |
| POST   | `/saveChequeDepositoryUpload` | Upload cheque deposit file       |
| GET    | `/getChequeDetails`           | Fetch cheque deposit details     |
| POST   | `/saveAuthorizedSignatory`    | Upload/save authorized signatory |
| GET    | `/getAuthorizedSignatory`     | Fetch authorized signatory       |


Django migration notes:

- Keep profile-owned records in one Django app with shared customer authorization.
- Move file fields to S3-backed storage and record generated URLs separately from raw upload paths.

### Onboarding Status and App Content

Source files:

- `src/main/java/com/monexo/controller/StatusCheckController.java`
- `src/main/java/com/monexo/controller/UserController.java`


| Method | Path                 | Purpose                         |
| ------ | -------------------- | ------------------------------- |
| GET    | `/checkstatus`       | Aggregate onboarding status     |
| GET    | `/v2/checkstatus`    | Base64/encrypted status variant |
| POST   | `/videoStatus`       | Save/update video status        |
| GET    | `/getAppVersion`     | Investor app version            |
| GET    | `/getAppVerPartner`  | Partner app version             |
| GET    | `/getAppVerBorrower` | Borrower app version            |
| GET    | `/getVideosData`     | Fetch video content             |
| GET    | `/getSurveyData`     | Fetch survey questions          |
| GET    | `/getQuizData`       | Fetch quiz questions            |
| POST   | `/surveyResponse`    | Store survey responses          |
| POST   | `/quizResponse`      | Store quiz responses            |
| GET    | `/sipLumpsumData`    | SIP/lumpsum static return data  |


Django migration notes:

- Treat survey/quiz data as content tables with history/archive tables.
- Keep v2 encrypted/base64 status compatibility until apps are migrated.

### SIP, UPI Mandates, NACH, and Multiple SIP

Source files:

- `src/main/java/com/monexo/controller/SipController.java`
- `src/main/java/com/monexo/controller/MultipleSIPController.java`


| Method | Path                                    | Purpose                                  |
| ------ | --------------------------------------- | ---------------------------------------- |
| POST   | `/createSip`                            | Create SIP mandate                       |
| POST   | `/v2/createSip`                         | Create SIP v2                            |
| POST   | `/getSipDetailsByCustomerIdAndSourceId` | Fetch SIP by customer/source             |
| GET    | `/getSipDetails`                        | Fetch SIP details                        |
| POST   | `/saveSipDataFromLotasPay`              | Persist LotusPay SIP data                |
| GET    | `/bankDetailByCid`                      | Bank details by customer ID              |
| POST   | `/sipTongle`                            | Toggle SIP                               |
| POST   | `/v2/sipToggle`                         | Toggle SIP v2                            |
| POST   | `/getAuthTwoToken`                      | IDFC OAuth2 token test/helper            |
| POST   | `/validateMandate`                      | Validate UPI mandate/VPA                 |
| POST   | `/createMandate`                        | Create UPI mandate                       |
| POST   | `/executeMandate`                       | Execute UPI mandate                      |
| POST   | `/checkMandateStatus`                   | Check UPI mandate status                 |
| POST   | `/cancelSipWithToggle`                  | Cancel SIP and toggle                    |
| POST   | `/predebitNotification`                 | UPI pre-debit notification               |
| POST   | `/getNameMatch`                         | Jaro-Winkler name match helper           |
| GET    | `/multipleSipType`                      | Multiple SIP type list                   |
| GET    | `/getListofSipData`                     | Multiple SIP data list                   |
| POST   | `/uploadNachResponse`                   | Upload/process NACH response             |
| GET    | `/getMsipAmount`                        | Multiple SIP amount table                |
| GET    | `/updateOldSipdata`                     | Backfill old SIP data                    |
| GET    | `/getExcelData`                         | Read NACH response Excel from S3         |
| GET    | `/testCron`                             | Trigger multiple SIP presentation report |


Django migration notes:

- Build this as a separate Django app with service classes for LotusPay and IDFC UPI, not direct HTTP calls in views.
- The current JPA SIP object graph uses many one-to-one child tables. Preserve the schema first, then consider consolidation after parity.
- UPI callbacks and delayed execution should move to Celery tasks.

### Payments and Cashfree

Source files:

- `src/main/java/com/monexo/controller/CashFreeOrderController.java`
- `src/main/java/com/monexo/controller/WebHookController.java`
- `src/main/java/com/monexo/controller/UserController.java`


| Method | Path                                 | Purpose                                                       |
| ------ | ------------------------------------ | ------------------------------------------------------------- |
| POST   | `/cashfreeOrderCreate`               | Create investor Cashfree order                                |
| POST   | `/partnerClientOrderCreate`          | Create partner/client payment link/order                      |
| GET    | `/getOrderStatusByOrderId/{orderId}` | Fetch order status                                            |
| GET    | `/getFirstFundTransfer`              | Fetch first fund transfer                                     |
| POST   | `/webhookendpoint3`                  | Cashfree v1 webhook                                           |
| POST   | `/cash-free-payment-getway-envet`    | Cashfree v1 webhook alias                                     |
| POST   | `v2/webhookendpoint3`                | Cashfree v2 webhook; note missing leading slash in annotation |
| POST   | `v2/cash-free-payment-getway-envet`  | Cashfree v2 webhook alias; note missing leading slash         |
| POST   | `/shorternUrl`                       | Create short payment redirect key                             |
| GET    | `/paymentLink/{paymentKey}`          | Redirect to long payment URL                                  |


Django migration notes:

- Model webhook idempotency explicitly. Current code checks if an order is already `SUCCESS`.
- Verify Cashfree signature validation requirements; the current code parses payload and status but does not show robust signature verification.
- Keep exact public callback URLs during migration by using reverse proxy routing or compatibility endpoints.

### Marketplace, Portfolio, Statements, and Redemption

Source files:

- `src/main/java/com/monexo/marketplace/controller/SalesForceController.java`
- `src/main/java/com/monexo/controller/StatementController.java`
- `src/main/java/com/monexo/controller/UserController.java`


| Method | Path                           | Purpose                          |
| ------ | ------------------------------ | -------------------------------- |
| GET    | `/getAmountDetails`            | Investor amount/fund details     |
| GET    | `/v2/getAmountDetails`         | v2 amount/fund details           |
| GET    | `/getSecondaryMarketList`      | Secondary market loans           |
| GET    | `/v2/getSecondaryMarketList`   | v2 secondary market list         |
| GET    | `/getPrimaryMarketLoanDetail`  | Primary loan detail              |
| POST   | `/saveMarketLoanCheckOut`      | Primary market checkout          |
| GET    | `/getRedimptionLoanAmount`     | Redemption loan amount           |
| GET    | `/v2/getRedemptionLoanAmount`  | v2 redemption amount             |
| POST   | `/secondaryMarketLoanCheckOut` | Secondary market checkout        |
| GET    | `/getInvesmentDetails`         | Investment details               |
| GET    | `/v2/getprimeryMarketLoans`    | v2 primary market loans          |
| GET    | `/getprimeryMarketLoans`       | Primary market loans             |
| POST   | `/getRedimptionLoanUpdated`    | Redemption update                |
| POST   | `/sipStausMail`                | Trigger SIP status mail          |
| GET    | `/getStatement`                | Investor statement               |
| GET    | `/getPartnerStatement`         | Partner statement                |
| POST   | `/withdrawal`                  | Withdrawal request to Salesforce |
| POST   | `/partnerClient`               | Partner client summary           |
| POST   | `/dashboardSummary`            | Partner dashboard summary        |
| POST   | `/businessIncrease`            | Business increase report         |
| GET    | `/getPortfolioDetails`         | Portfolio details                |
| GET    | `/portfolioRiskDetails`        | Portfolio risk                   |
| GET    | `/portfolioTabStatus`          | Portfolio tab status             |
| GET    | `/getDeleqDetails`             | Delinquency details              |


Django migration notes:

- Salesforce remains the backend for most marketplace reads/writes. Implement an integration client with typed request/response serializers.
- Many routes are thin Salesforce proxies. Migrate these first behind DRF with contract tests against captured responses.

### Auto-Investment and MIP

Source files:

- `src/main/java/com/monexo/controller/AutoinvestmentController.java`
- `src/main/java/com/monexo/controller/MipController.java`


| Method | Path                            | Purpose                           |
| ------ | ------------------------------- | --------------------------------- |
| POST   | `/saveandModifyAutoInvestments` | Save/update auto-investment       |
| POST   | `/autoTongle`                   | Toggle auto-investment            |
| GET    | `/getAutoinvestmentDetails`     | Fetch auto-investment details     |
| GET    | `/getAutoinvestDate`            | Fetch auto-investment dates       |
| GET    | `/getMipDetails`                | Fetch MIP option list             |
| POST   | `/saveMipDetails`               | Save user MIP choices             |
| POST   | `/mipTongle`                    | Toggle MIP                        |
| GET    | `/getMipDetail`                 | Fetch MIP detail for customer     |
| POST   | `/savePartnerAndCause`          | Save MIP partner/cause mapping    |
| GET    | `/prod-mip-data-update`         | MIP production data update helper |
| GET    | `/prod-mipFlag-updateJava`      | MIP flag update helper            |
| GET    | `/prod-mip-man-diff`            | MIP manual diff helper            |


Django migration notes:

- Treat production data update routes as Django admin commands or management commands, not public APIs.

### Engagement, Referrals, Marketing, and App Events

Source files:

- `src/main/java/com/monexo/controller/UserController.java`
- `src/main/java/com/monexo/controller/FlyyTriggerController.java`
- `src/main/java/com/monexo/controller/MoEngageController.java`
- `src/main/java/com/monexo/controller/WebHookController.java`


| Method | Path                  | Purpose                             |
| ------ | --------------------- | ----------------------------------- |
| POST   | `/getOffer`           | Fetch Flyy offer                    |
| GET    | `/getReferByData`     | Fetch Flyy refer-by data            |
| GET    | `/setSegementForUser` | Update Flyy segment                 |
| GET    | `/getSegementByUser`  | Get Flyy segment                    |
| POST   | `/FlyyUserToken`      | Generate Flyy user token            |
| POST   | `/flyyRefer`          | Flyy referral webhook               |
| POST   | `/appsFlyIdUpdate`    | Save AppsFlyer ID                   |
| POST   | `/flyEventcount`      | Push Flyy/Salesforce event          |
| POST   | `/flyEventcounttest`  | Test event push                     |
| GET    | `/partnerIos`         | AppsFlyer partner iOS CSV sync      |
| GET    | `/partnerAndroid`     | AppsFlyer partner Android CSV sync  |
| GET    | `/investerIos`        | AppsFlyer investor iOS CSV sync     |
| GET    | `/investerAndroid`    | AppsFlyer investor Android CSV sync |
| POST   | `/createMoeuser`      | Create MoEngage user                |
| POST   | `/moEventTrigger`     | Trigger MoEngage event              |
| POST   | `/savedeeplinkvalue`  | Save deeplink attribution           |
| POST   | `/saveAppRating`      | Save app rating                     |


Django migration notes:

- Move vendor event calls into async Celery tasks to avoid user-facing latency and to support retries.
- Normalize spelling in internal code (`segment`, `investor`) while preserving external route names for compatibility.

### Webhooks and External Callbacks

Source file: `src/main/java/com/monexo/controller/WebHookController.java`


| Method | Path                                   | Purpose                      |
| ------ | -------------------------------------- | ---------------------------- |
| POST   | `/webhookendpoint3`                    | Cashfree v1 payment callback |
| POST   | `/cash-free-payment-getway-envet`      | Cashfree v1 alias            |
| POST   | `v2/webhookendpoint3`                  | Cashfree v2 callback         |
| POST   | `v2/cash-free-payment-getway-envet`    | Cashfree v2 alias            |
| POST   | `/lotas-pay-payment-getway-envet-test` | LotusPay test callback       |
| POST   | `/lotas-pay-payment-getway-envet`      | LotusPay production callback |
| POST   | `/flyyRefer`                           | Flyy refer callback          |
| POST   | `/monexoUpiCallBack`                   | IDFC UPI mandate callback    |


Django migration notes:

- Webhook endpoints should have separate authentication controls: vendor signature/basic-auth validation, idempotency, audit logs, and dead-letter handling.

### Views, Static Assets, Crypto, and Ops

Source files:

- `src/main/java/com/monexo/controller/ViewController.java`
- `src/main/java/com/monexo/controller/IVEDControlller.java`
- `src/main/java/com/monexo/controller/UserController.java`


| Method | Path                          | Purpose                             |
| ------ | ----------------------------- | ----------------------------------- |
| GET    | `/activeAccount/{cid}`        | Email verification view             |
| GET    | `/t-c`                        | Investor terms page                 |
| GET    | `/partner-t-c`                | Partner terms page                  |
| GET    | `/txn`                        | Cashfree transaction result view    |
| GET    | `/txn-partner`                | Partner transaction result view     |
| GET    | `/sip-txn`                    | SIP transaction result view         |
| GET    | `/sip-txn-partner`            | Partner SIP transaction result view |
| GET    | `/redirectView`               | Generic redirect view               |
| GET    | `img/monexo-logo-for-tc.png`  | Static image                        |
| GET    | `img/phone-call.png`          | Static image                        |
| GET    | `img/envelope.png`            | Static image                        |
| GET    | `img/g-play.png`              | Static image                        |
| GET    | `img/i-play.png`              | Static image                        |
| GET    | `img/monexo-logo.png`         | Static image                        |
| GET    | `img/monexo-logo-partner.png` | Static image                        |
| GET    | `img/correct.png`             | Static image                        |
| GET    | `img/twitter.png`             | Static image                        |
| GET    | `img/instagram.png`           | Static image                        |
| GET    | `img/linkedin.png`            | Static image                        |
| GET    | `img/facebook.png`            | Static image                        |
| POST   | `/encrypt`                    | AES encrypt helper                  |
| POST   | `/decrypt`                    | AES decrypt helper                  |
| GET    | `/test-for-enc-dec`           | Encryption smoke test               |
| GET    | `/prod-data/{fileName}`       | CSV/data migration helper           |
| GET    | `/dailyInvesterReport`        | Manual daily report trigger         |
| GET    | `/monthlyInvesterReport`      | Manual monthly report trigger       |


Django migration notes:

- Serve static assets through Django static files or CDN, not controller methods.
- Move data migration helpers to management commands.
- Avoid exposing generic encrypt/decrypt endpoints unless clients demonstrably require them.

## 3. Database Entities and Relationships

### Persistence Overview

- JPA repositories live in `src/main/java/com/monexo/repository`.
- Entities live in `src/main/java/com/monexo/entity`.
- Database is MySQL.
- No Flyway or Liquibase migrations are present.
- Most relationships are unidirectional `@OneToOne` or `@ManyToOne`; no `@OneToMany` or `@ManyToMany` relationships were found.
- Several table names are uppercase or mixed-case. Django migrations must preserve exact `db_table` values if reusing the existing database.

### Core Tables by Module


| Module                 | Tables/entities                                                                                                                                                                                                                                                                                                                                |
| ---------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Auth/user              | `jwt_user` (`DAOUser`), `LOGIN`, `USER_DETAILS`, `Customer_ids`, `screen_state`, `userdeatils_view`                                                                                                                                                                                                                                            |
| KYC                    | `PAN_DETAILS`, `aadhar_verification_details`, `VideoData`, `status_api_table`                                                                                                                                                                                                                                                                  |
| Banking                | `BANKS_DATA`, `bank_details_save`, `penny_drop`, `penny_drop_payment_transaction`, `penny_drop_msg_body`, `penny_drop_payment`, `cashfree_bank_response`                                                                                                                                                                                       |
| Payments               | `ORDER_DETAILS`, `order_status`, `funds_transfer`, `PaymentLinkRedirectTable`                                                                                                                                                                                                                                                                  |
| SIP/mandates           | `sip`, `nach_debit_Sip`, `redirect_sip`, `response_sip`, `mndt_accpt_resp_sip`, `mndt_rej_resp_sip`, `grp_hdr_sip`, `undrlyg_accptnc_dtls_sip`, `accptnc_rslt_sip`, `dbtr_sip`, `rjct_rsn_sip`, `orgnl_msg_inf_sip`, `mndt_error_dtls_sip`, `sip_toggle`, `SipTypeData`, `MultipleSip`, `MsipAmountTable`, `SipNachResponse`, `SipLumpsumData` |
| UPI                    | `upi_log`, `Upi_Response_Log`, `upi_transaction_data`, `upi_config_status`, `upi_storage_Mandate_Data`, `Execute_Mandate_Table`                                                                                                                                                                                                                |
| Marketplace/investment | `Balance_Table`, `portfolio_status`, `RedemptionConditionTable`, `AutoInvestment`, `auto_investment_data`, `mip`, `mip_option`, `mip_partner`                                                                                                                                                                                                  |
| Profile                | `nominee_details`, `authorized_signatory`, `residence_address`, `OfficeAddress`, `ChequeDeposit`                                                                                                                                                                                                                                               |
| Content                | `survey_data`, `survey_response_data`, `history_survey_data`, `history_survey_response_data`, `quiz_data`, `quiz_response_data`, `history_quiz_data`, `history_quiz_response_data`, `app_version`                                                                                                                                              |
| Files/engagement/logs  | `file_uploads`, `local_file`, `apilogs`, `fly_vedio`, `fly_event_sf`, `flyy_refer_by_data`, `Deeplink_table`, `AppRatingTable`, `LocationData`                                                                                                                                                                                                 |
| Salesforce sync        | `sales_force_status_respect_to_table`                                                                                                                                                                                                                                                                                                          |


### Repository Ownership


| Repository group   | Important repositories                                                                                                                                                                                                                                                                                                                                                 |
| ------------------ | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| User/auth          | `UserDao`, `LoginRepository`, `UserDetailRepository`, `CustomerIdRepository`, `UserViewRepository`, `ScreenStateRepository`, `CustomerRepository`                                                                                                                                                                                                                      |
| KYC/profile        | `PanRepository`, `AadharVerificationRepository`, `NomineeDeatailsRepository`, `AuthorizedSignatoryRepository`, `OfficeAddressRepository`, `ResidenceAddressRepository`, `VideoDataRepository`                                                                                                                                                                          |
| Banking/payments   | `BankDetailRepository`, `BankDetailsSaveRepository`, `PennyDropRepository`, `CashfreeBankResponseRepository`, `OrderDetailsRepository`, `WebhookRepository`, `FundsTransferRepository`, `PaymentLinkRedirectRepository`                                                                                                                                                |
| SIP                | `SipRepository`, `SipToggleRepository`, `SipTypeRepo`, `MultipleSipRepo`, `MsipAmountRepo`, `SipNachRepository`, `SipLumpsumRepository`, `UPILogRepo`, `UpiStorageMandateDataRepo`                                                                                                                                                                                     |
| Investment         | `AutoInvestmentRepository`, `AutoInvestmentDataRepository`, `MipRepository`, `MipOptionRepository`, `MipPartnerRepository`, `BalanceTableRepository`, `PortfolioStatusRepository`, `RedemptionConditionRepository`                                                                                                                                                     |
| Content/engagement | `SurveyDataRepository`, `SurveyResponseRepository`, `HistorySurveyRepository`, `HistorySurveyRespRepository`, `QuizDataRepository`, `QuizResponseRepository`, `HistoryQuizRepository`, `HistoryQuizResponseRepository`, `AppVersionRepository`, `AppRatingRepository`, `FlyyReferByDataRepository`, `FlyEventSfRepository`, `FlyVideoRepository`, `DeeplinkRepository` |
| Files/logs         | `FileuploadRepository`, `LocalFileRepository`, `ApiLogsRepository`, `LocationRepository`                                                                                                                                                                                                                                                                               |
| Salesforce sync    | `SalesForceStatusRespectToTableRepository`                                                                                                                                                                                                                                                                                                                             |


### Explicit Relationships

User detail graph:

```mermaid
erDiagram
    USER_DETAILS ||--|| PAN_DETAILS : pan_id
    USER_DETAILS }o--|| jwt_user : jwt_user_id
    USER_DETAILS ||--|| screen_state : state_id
```



Salesforce sync hub:

```mermaid
erDiagram
    sales_force_status_respect_to_table ||--o{ funds_transfer : sf_status_res_to_tbl_id
    sales_force_status_respect_to_table ||--o{ bank_details_save : sf_status_res_to_tbl_id
    sales_force_status_respect_to_table ||--o{ sip : sf_status_res_to_tbl_id
```



SIP/NACH graph:

```mermaid
erDiagram
    sip ||--|| nach_debit_Sip : nach_debit_sip_id
    sip ||--|| redirect_sip : redirect_sip_id
    sip }o--|| sales_force_status_respect_to_table : sf_status_res_to_tbl_id
    redirect_sip ||--|| response_sip : response_sip_id
    response_sip ||--|| mndt_accpt_resp_sip : accepted
    response_sip ||--|| mndt_rej_resp_sip : rejected
    mndt_accpt_resp_sip ||--|| grp_hdr_sip : grp_hdr_sip_id
    mndt_accpt_resp_sip ||--|| undrlyg_accptnc_dtls_sip : undrlyg_accptnc_dtls_sip_id
    undrlyg_accptnc_dtls_sip ||--|| accptnc_rslt_sip : accptnc_rslt_sip_id
    undrlyg_accptnc_dtls_sip ||--|| orgnl_msg_inf_sip : orgnl_msg_inf_sip_id
    accptnc_rslt_sip ||--|| dbtr_sip : dbtr_sip_id
    accptnc_rslt_sip ||--|| rjct_rsn_sip : rjct_rsn_sip_id
    mndt_rej_resp_sip ||--|| grp_hdr_sip : grp_hdr_sip_id
    mndt_rej_resp_sip ||--|| orgnl_msg_inf_sip : orgnl_msg_inf_sip_id
    mndt_rej_resp_sip ||--|| mndt_error_dtls_sip : mndt_error_dtls_sip_id
```



Penny-drop graph:

```mermaid
erDiagram
    penny_drop ||--|| penny_drop_payment_transaction : payment_transaction
    penny_drop_payment_transaction ||--|| penny_drop_msg_body : msg_body
    penny_drop_msg_body ||--|| penny_drop_payment : payment_response
```



### Django Model Migration Rules

- For existing DB reuse, set `Meta.db_table` exactly, including case: for example `USER_DETAILS`, `Balance_Table`, `ORDER_DETAILS`.
- Start with `managed = False` model introspection or `inspectdb`, then convert to managed migrations only after schema parity is verified.
- Map Java `GenerationType.IDENTITY` to Django `AutoField` or `BigAutoField` based on actual MySQL column type.
- For string IDs such as `customer_id`, `order_id`, `PAN_ID`, and `customer_record_id`, use explicit `primary_key=True` where the Java entity does.
- Keep nullable/blank choices aligned with the database, not only the Java annotations; many Java fields lack validation annotations.
- Add indexes for frequent lookup fields such as `customerId`, `mobileNumber`, `orderId`, `paymentKey`, `sourceId`, and Salesforce sync status.

## 4. External Integrations


| Integration            | Current files                                                                                 | Purpose                                                                    | Django equivalent                                                   |
| ---------------------- | --------------------------------------------------------------------------------------------- | -------------------------------------------------------------------------- | ------------------------------------------------------------------- |
| Salesforce             | `CommonService`, `SalesforceServiceImpl`, `SalesForceController`, `SFClient`, `SFTokenClient` | Customer IDs, marketplace, portfolio, withdrawal, onboarding sync, reports | `integrations.salesforce` client with token cache and typed methods |
| Cashfree orders        | `CashFreeServiceImpl`, `CashFreeOrderController`, `WebHookController`                         | Payment order/link creation and callbacks                                  | `integrations.cashfree` plus webhook views                          |
| Cashfree bank verify   | `CashfreeBankVerificationServiceimpl`, `CashfreeBankVerificationController`                   | Bank account validation                                                    | Same client namespace with separate auth                            |
| IDFC penny drop        | `PennyDropServiceImpl`, `MonexoCerService`                                                    | mTLS penny-drop account validation                                         | `requests` session with client certs                                |
| LotusPay SIP/NACH      | `SipServiceImpl`, `WebHookController`                                                         | SIP creation and mandate webhooks                                          | `integrations.lotuspay`                                             |
| IDFC UPI e-mandate     | `SipServiceImpl`, `CommonUPI`, `RSAToken`, `Private_key.pem`                                  | UPI mandate validation/create/execute/cancel                               | `integrations.upi` with RSA JWT signer                              |
| Karza                  | `KarzaClient`, `PanServiceImpl`                                                               | PAN validation                                                             | HTTP client with PAN serializer                                     |
| Tartan                 | `PanServiceImpl`                                                                              | Alternate PAN validation                                                   | HTTP client with auth token                                         |
| HyperVerge             | `PanServiceImpl`, `HyperverseTokenController`                                                 | PAN/session token                                                          | HTTP client                                                         |
| NetCore SMS            | `NetCoreSMSClient`, `NetCoreSMSServiceImpl`, `UserService`                                    | OTP SMS                                                                    | SMS service interface                                               |
| AWS S3                 | `S3Config`, `S3ServiceFile`, upload services                                                  | Aadhaar, cheque, bank files, reports                                       | `django-storages` with S3                                           |
| SMTP/Thymeleaf         | `BeanConfig`, `EmailServiceImpl`, `mail-templates`                                            | OTP, T&C, reports, server-down alerts                                      | Django email plus templates                                         |
| AppsFlyer              | `AppsFlyerService`, `UserController`, `SchedularController`                                   | Attribution CSV sync/events                                                | Async integration tasks                                             |
| Flyy                   | `FlyyTriggerService`, `FlyyTriggerController`, `WebHookController`                            | Offers, referrals, segments                                                | Async integration client                                            |
| MoEngage               | `MoEngageController`                                                                          | User creation and event trigger                                            | Async integration client                                            |
| Nominatim              | `UserService`                                                                                 | Reverse geocoding                                                          | External geocoding client                                           |
| data.gov.in pincode    | `PinCodeGovtController`                                                                       | Pincode lookup                                                             | External lookup client                                              |
| Document/PDF libraries | `PdfEditingService`, `EmailServiceImpl`, `pom.xml`                                            | PDF/docx generation and mail attachments                                   | `weasyprint`, `reportlab`, `python-docx`, or preserve templates     |


Configuration namespaces that must be recovered:

- `jwt.secret`
- `spring.datasource.*`, `spring.mail.*`, `spring.profiles.active`
- `cloud.aws.*`
- `salesforce.token.*`, `salesforce.apiurl.*`
- `cashfree.*`, `cash-free-return-url`
- `penny-drop.*`
- `sip.*`, `bank-natch.*`
- `authtwo.*`, `upiurl.*`, `upi.*`
- `karza.key`, `tartan.*`
- `moengage.*`, `moengage-partner.*`
- `flyy.partner-key`
- `netcore.sms.*`
- `nominatim.reverseGeoCoding-url`
- `serverDown.mail.to`, `verify-email-url`, `template.img.verify.*`, `t-c.*`

Security note: source files and resources include hardcoded secrets or key material such as AppsFlyer constants, pincode API key, PEM files, and commented credentials. Move these into a secret manager before migrating.

## 5. Scheduled Jobs

Scheduling is enabled by `@EnableScheduling` in `MonexoLenderServiceApplication`.

Active jobs in `src/main/java/com/monexo/controller/SchedularController.java`:


| Cron             | Method                             | Purpose                           | Django/Celery beat task                                        |
| ---------------- | ---------------------------------- | --------------------------------- | -------------------------------------------------------------- |
| `0 * * * * *`    | `scheduleCashFreeFundTransfer`     | Poll/push Cashfree fund transfers | `payments.tasks.sync_cashfree_fund_transfers` every minute     |
| `0 * * * * *`    | `schedulePennyDropBankDetailsSave` | Sync penny-drop bank details      | `banking.tasks.sync_penny_drop_bank_details` every minute      |
| `0 * * * * *`    | `scheduleSIP`                      | SIP processing                    | `sip.tasks.process_sip` every minute                           |
| `0 0 1 * * *`    | `partnerIos`                       | AppsFlyer partner iOS CSV         | `engagement.tasks.sync_appsflyer_partner_ios` daily 01:00      |
| `0 10 1 * * *`   | `partnerAndroid`                   | AppsFlyer partner Android CSV     | `engagement.tasks.sync_appsflyer_partner_android` daily 01:10  |
| `0 20 1 * * *`   | `investerIos`                      | AppsFlyer investor iOS CSV        | `engagement.tasks.sync_appsflyer_investor_ios` daily 01:20     |
| `0 30 1 * * *`   | `investerAndroid`                  | AppsFlyer investor Android CSV    | `engagement.tasks.sync_appsflyer_investor_android` daily 01:30 |
| `0 0 1 * * *`    | `dailyInvesterReport`              | Daily investor report             | `operations.tasks.daily_investor_report` daily 01:00           |
| `0 0 9 1 * ?`    | `monthlyInvesterReport`            | Monthly investor report           | `operations.tasks.monthly_investor_report` monthly             |
| `0 1 0 * * *`    | `surveyInvestorReport`             | Survey investor report mail       | `content.tasks.survey_investor_report` daily                   |
| `0 1 0 * * *`    | `surveyPartnerReport`              | Survey partner report mail        | `content.tasks.survey_partner_report` daily                    |
| `0 2 0 * * *`    | `quizInvestorReport`               | Quiz investor report mail         | `content.tasks.quiz_investor_report` daily                     |
| `0 2 0 * * *`    | `quizPartnerReport`                | Quiz partner report mail          | `content.tasks.quiz_partner_report` daily                      |
| `30 1 0 * * *`   | `surveyBackup`                     | Move/backup survey data           | `content.tasks.backup_survey_data` daily                       |
| `30 1 0 * * *`   | `surveyRespBackup`                 | Move/backup survey responses      | `content.tasks.backup_survey_responses` daily                  |
| `30 2 0 * * *`   | `quizBackup`                       | Move/backup quiz data             | `content.tasks.backup_quiz_data` daily                         |
| `30 2 0 * * *`   | `quizRespBackup`                   | Move/backup quiz responses        | `content.tasks.backup_quiz_responses` daily                    |
| `0 */30 * * * *` | `paymentLinkResponse`              | Process payment link responses    | `payments.tasks.sync_payment_link_responses` every 30 minutes  |
| `0 0 3 * * *`    | `panVerifyReport`                  | PAN verification report           | `kyc.tasks.pan_verify_report` daily 03:00                      |
| `0 0 12 * * *`   | `predebtMail`                      | SIP pre-debit notification mail   | `sip.tasks.send_predebit_mail` daily 12:00                     |
| `0 30 12 * * *`  | `sipstatusMail`                    | SIP status mail                   | `sip.tasks.send_sip_status_mail` daily 12:30                   |


Active job in `src/main/java/com/monexo/serviceimpl/SchedularService.java`:


| Cron            | Method                | Purpose                     | Django/Celery beat task                              |
| --------------- | --------------------- | --------------------------- | ---------------------------------------------------- |
| `0 50 23 * * *` | `getApiLogsSchedular` | Daily API log summary email | `operations.tasks.email_api_log_summary` daily 23:50 |


Disabled/commented jobs:


| Method                  | Intended purpose                 |
| ----------------------- | -------------------------------- |
| `schedularUpiSip`       | UPI SIP scheduler                |
| `multipleSipPresReport` | Multiple SIP presentation report |
| `getDatafromExcel`      | Read NACH Excel data             |


Migration notes:

- Use Celery beat or Django-Q/RQ scheduler.
- Add distributed locks for every-minute jobs to avoid duplicate execution across multiple workers.
- Add job audit tables for start time, finish time, status, retry count, and error details.

## 6. Authentication Flow

### Current JWT Flow

```mermaid
sequenceDiagram
    participant AppClient
    participant UserController
    participant UserService
    participant NetCoreSMS
    participant LoginTable
    participant JwtService
    participant ProtectedAPI
    participant CommonService

    AppClient->>UserController: POST /login/sendOtp
    UserController->>UserService: sendLoginOtp
    UserService->>NetCoreSMS: send OTP
    UserService->>LoginTable: save OTP and expiry
    AppClient->>UserController: POST /login/verifyOtp
    UserController->>UserService: verifyLoginOtp
    UserService->>LoginTable: validate OTP
    UserService->>JwtService: generate JWT with mobile subject
    JwtService-->>AppClient: token
    AppClient->>ProtectedAPI: Authorization Bearer token
    ProtectedAPI->>CommonService: getAuthCustomerId or getAuthMobile
    CommonService-->>ProtectedAPI: authorized customerId/mobile or error packet
```



### Security Components


| Component              | File                                                                   | Role                                                       |
| ---------------------- | ---------------------------------------------------------------------- | ---------------------------------------------------------- |
| Security config        | `src/main/java/com/monexo/config/jwt/WebSecurityConfig.java`           | Stateless security, public allowlist, filter registration  |
| JWT filter             | `src/main/java/com/monexo/config/jwt/JwtRequestFilter.java`            | Reads `Authorization: Bearer <token>`                      |
| JWT util               | `src/main/java/com/monexo/config/jwt/JwtTokenUtil.java`                | HS512 token generation/validation, 24h expiry              |
| Auth entry point       | `src/main/java/com/monexo/config/jwt/JwtAuthenticationEntryPoint.java` | HTTP 401 response                                          |
| User details service   | `src/main/java/com/monexo/serviceimpl/JwtUserDetailsService.java`      | Loads `DAOUser`, username is mobile number                 |
| Customer authorization | `src/main/java/com/monexo/serviceimpl/CommonService.java`              | Checks requested mobile/customer ID belongs to JWT subject |


Django migration notes:

- Use custom DRF permissions to enforce requested `customerId` ownership.
- Maintain a public route allowlist while migrating, then tighten admin/ops routes.
- Recheck current `tokenClear` semantics in `JwtTokenUtil.validateToken()` before reproducing logout behavior.
- Current CORS allows all origins; define explicit origins in Django settings.

## 7. File Ownership By Module


| Django app     | Current Java/source ownership                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                       |
| -------------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| `accounts`     | `controller/UserController.java`, `controller/jwt/*`, `config/jwt/*`, `service/UserService.java`, `serviceimpl/JwtUserDetailsService.java`, `entity/DAOUser.java`, `entity/Login.java`, `entity/UserDetails.java`, `entity/CustomerIDS.java`, `entity/ScreenState.java`, `repository/UserDao.java`, `LoginRepository.java`, `UserDetailRepository.java`, `CustomerIdRepository.java`                                                                                                                                                |
| `kyc`          | `controller/PanController.java`, `controller/HyperverseTokenController.java`, `service/PanService.java`, `serviceimpl/PanServiceImpl.java`, `service/AadharVerificationService.java`, `proxy/KarzaClient.java`, `entity/PanDetails.java`, `entity/AadharVerificationDetails.java`, `repository/PanRepository.java`, `AadharVerificationRepository.java`                                                                                                                                                                             |
| `banking`      | `controller/PennyDropController.java`, `controller/CashfreeBankVerificationController.java`, `controller/BankDetailsController.java`, `controller/BankDetailsSaveController.java`, `serviceimpl/PennyDropServiceImpl.java`, `serviceimpl/MonexoCerService.java`, `serviceimpl/CashfreeBankVerificationServiceimpl.java`, `entity/BankDetails.java`, `BankDetailsSave.java`, `CashfreeBankResponse.java`, `entity/pennydrop/*`, `repository/BankDetailRepository.java`, `BankDetailsSaveRepository.java`, `PennyDropRepository.java` |
| `profiles`     | `controller/AddressController.java`, `controller/NomineeDetailsController.java`, `controller/ChequeDepositController.java`, `service/UpdateUserAddressService.java`, `service/NomineeDetailsService.java`, `service/ChequeDepositService.java`, `service/AuthorizedSignatoryservice.java`, `entity/OfficeAddress.java`, `ResidenceAddress.java`, `NomineeDetails.java`, `ChequeDeposit.java`, `AuthorizedSignatory.java`                                                                                                            |
| `payments`     | `controller/CashFreeOrderController.java`, `controller/WebHookController.java`, `service/CashFreeService.java`, `serviceimpl/CashFreeServiceImpl.java`, `entity/OrderDetails.java`, `Webhook.java`, `FundsTransfer.java`, `PaymentLinkRedirectTable.java`, `repository/OrderDetailsRepository.java`, `WebhookRepository.java`, `FundsTransferRepository.java`, `PaymentLinkRedirectRepository.java`                                                                                                                                 |
| `sip`          | `controller/SipController.java`, `controller/MultipleSIPController.java`, `service/SipService.java`, `serviceimpl/SipServiceImpl.java`, `service/MultipleSipService.java`, `serviceimpl/MultipleSipServiceImpl.java`, `serviceimpl/CommonUPI.java`, `entity/sip/*`, `entity/SipToggle.java`, `MultipleSip.java`, `SipNachResponse.java`, `UpiStorageMandateData.java`, `repository/SipRepository.java`, `MultipleSipRepo.java`, `SipToggleRepository.java`, `UpiStorageMandateDataRepo.java`                                        |
| `marketplace`  | `marketplace/controller/SalesForceController.java`, `controller/StatementController.java`, marketplace request/response packages, `service/SalesforceService.java`, `serviceimpl/SalesforceServiceImpl.java`, `entity/BalanceTable.java`, `PortfolioStatus.java`, `RedemptionConditionTable.java`                                                                                                                                                                                                                                   |
| `investing`    | `controller/AutoinvestmentController.java`, `controller/MipController.java`, `service/AutoinvestmentService.java`, `service/MipService.java`, `serviceimpl/MipServiceImpl.java`, `entity/AutoInvestment.java`, `AutoInvestmentData.java`, `Mip.java`, `MipOption.java`, `MipPartner.java`                                                                                                                                                                                                                                           |
| `engagement`   | `controller/FlyyTriggerController.java`, `controller/MoEngageController.java`, engagement methods in `UserController.java`, `service/FlyyTriggerService.java`, `service/SegmentTriggerService.java`, `service/AppsFlyerService.java`, `entity/FlyyReferByData.java`, `FlyEventSfEntity.java`, `Deeplink.java`, `AppRatingTable.java`                                                                                                                                                                                                |
| `content`      | survey/quiz/video methods in `UserController.java`, `entity/SurveyData.java`, `SurveyResponseEntity.java`, `QuizData.java`, `QuizResponseEntity.java`, history entities, `VideoDataEntity.java`, `AppVersion.java`, related repositories                                                                                                                                                                                                                                                                                            |
| `operations`   | `controller/SchedularController.java`, `serviceimpl/SchedularService.java`, ops endpoints in `UserController.java`, `entity/ApiLogs.java`, `repository/ApiLogsRepository.java`                                                                                                                                                                                                                                                                                                                                                      |
| `files`        | `config/S3Config.java`, `utility/S3ServiceFile.java`, `service/FileUploadDownloadService.java`, `entity/FileUploads.java`, `FileForLocal.java`, `resources/mail-templates/*`                                                                                                                                                                                                                                                                                                                                                        |
| `integrations` | `proxy/*`, `serviceimpl/CommonService.java`, `config/BeanConfig.java`, `config/MonexoConstant.java`, request/response DTO packages                                                                                                                                                                                                                                                                                                                                                                                                  |


## 8. Dependency Graph

```mermaid
flowchart TD
    MobileApps[Mobile and partner clients] --> Controllers[Spring controllers]
    Webhooks[Vendor callbacks] --> WebHookController[WebHookController]
    Schedulers[Spring scheduled jobs] --> SchedulerService[SchedularService]
    Controllers --> BaseController[BaseController shared dependencies]
    Controllers --> Services[Business services]
    WebHookController --> Services
    SchedulerService --> Services
    Services --> Repositories[Spring Data JPA repositories]
    Repositories --> MySQL[(MySQL database)]
    Services --> Salesforce[Salesforce APIs]
    Services --> Cashfree[Cashfree APIs]
    Services --> LotusPay[LotusPay SIP APIs]
    Services --> IDFC[IDFC UPI and penny-drop APIs]
    Services --> KYCProviders[Karza Tartan HyperVerge]
    Services --> Messaging[NetCore SMS SMTP]
    Services --> S3[AWS S3]
    Services --> Engagement[Flyy AppsFlyer MoEngage]
    Controllers --> JwtFilter[JWT request filter]
    JwtFilter --> JwtUtil[JwtTokenUtil]
    JwtFilter --> DaoUser[jwt_user]
```



Target Django dependency graph:

```mermaid
flowchart TD
    Clients[Mobile and partner clients] --> DRF[DRF viewsets and APIViews]
    VendorCallbacks[Vendor callbacks] --> WebhookViews[Webhook APIViews]
    CeleryBeat[Celery beat] --> CeleryTasks[Celery tasks]
    DRF --> Permissions[DRF auth and customer permissions]
    DRF --> DomainServices[Domain services]
    WebhookViews --> DomainServices
    CeleryTasks --> DomainServices
    DomainServices --> DjangoModels[Django models]
    DjangoModels --> MySQL[(Existing or migrated MySQL)]
    DomainServices --> IntegrationClients[Integration clients]
    IntegrationClients --> ExternalSystems[Salesforce Cashfree IDFC LotusPay KYC SMS S3 Engagement]
```



## 9. Dependency and Library Migration


| Java dependency                        | Current use         | Python/Django equivalent                                                     |
| -------------------------------------- | ------------------- | ---------------------------------------------------------------------------- |
| `spring-boot-starter-web`              | REST controllers    | Django + DRF                                                                 |
| `spring-boot-starter-security`, `jjwt` | JWT security        | DRF auth + `djangorestframework-simplejwt` or custom PyJWT                   |
| `spring-boot-starter-data-jpa`         | ORM/repositories    | Django ORM                                                                   |
| `mysql-connector-java`                 | MySQL driver        | `mysqlclient` or `PyMySQL`                                                   |
| `spring-cloud-starter-openfeign`       | Feign clients       | `httpx` or `requests` clients                                                |
| `RestTemplate`                         | External HTTP       | `httpx`/`requests` with retry/timeouts                                       |
| `spring-boot-starter-mail`, Thymeleaf  | Email templates     | Django email + Django templates                                              |
| `spring-cloud-starter-aws`, AWS SDK    | S3                  | `boto3`, `django-storages`                                                   |
| Apache POI/OpenCSV                     | Excel/CSV import    | `openpyxl`, `pandas`, Python `csv`                                           |
| iText/Aspose/docx4j                    | PDF/docx generation | `weasyprint`, `reportlab`, `python-docx`, commercial Aspose Python if needed |
| Log4j2                                 | Logging             | Python logging + structured JSON logs                                        |
| Spring `@Scheduled`                    | Cron jobs           | Celery beat, django-celery-beat                                              |


## 10. Suggested Migration Sequence

1. Recover runtime configuration from current deployment: `application.yml`, environment variables, secrets, cert paths, profile-specific datasource, and public callback URLs.
2. Freeze API contracts by exporting current routes, request examples, and response examples for mobile and partner clients.
3. Create Django project with apps listed above, DRF, SimpleJWT/custom JWT, Celery, S3 storage, MySQL settings, and structured logging.
4. Generate initial Django models from the existing MySQL schema using `inspectdb`, then hand-edit ownership, relationships, and `db_table` names.
5. Implement auth and customer authorization first because most protected endpoints depend on `CommonService` semantics.
6. Migrate thin Salesforce proxy APIs next, using integration contract tests.
7. Migrate KYC, banking, payments, and SIP modules with sandbox/vendor test environments.
8. Move schedulers to Celery beat with idempotency and audit tables.
9. Put public webhooks behind vendor-specific validation and replay protection.
10. Run Java and Django in parallel behind a reverse proxy, routing selected endpoints to Django until parity is proven.
11. Retire public ops endpoints or move them to Django admin/management commands before production cutover.

## 11. High-Risk Areas

- Missing runtime config and secrets in the repository.
- Public/allowlisted ops endpoints that mutate production data.
- Webhook idempotency and signature validation gaps.
- JWT logout semantics around `tokenClear`.
- Exact database table case and naming, especially mixed-case MySQL tables.
- Large Salesforce dependency and many dynamic Apex REST endpoint URLs.
- SIP and penny-drop nested object graphs with cascade persistence.
- Every-minute schedulers that can duplicate work if multiple app instances run.
- Hardcoded secrets/API keys/certificates in source or resources.
- Inconsistent route spelling that clients may depend on, such as `autoTongle`, `sipTongle`, `getRedimptionLoanAmount`, `getprimeryMarketLoans`, `investerIos`, and `shorternUrl`.

## 12. Migration Deliverables Checklist

- API compatibility matrix for every route in this document.
- Django model map with exact `db_table`, primary key, indexes, and foreign keys.
- Integration client inventory with recovered config keys and secret locations.
- Celery beat schedule matching Spring cron jobs.
- Webhook replay/idempotency strategy.
- Test fixtures for representative Salesforce, Cashfree, IDFC, LotusPay, KYC, SMS, and S3 calls.
- Parallel-run routing plan from `/monexo-service-v1/api/v1/*` to Java or Django endpoint groups.
- Data migration and rollback plan for any schema changes.

