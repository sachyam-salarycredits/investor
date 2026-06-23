# Monexo Lender Middleware Application Flow Analysis

This document explains the current Java middleware from a business and technical perspective so the system can be safely migrated or modified.

Source application: `Monexo-Lender-Service` / `monexo-service-v1`

Primary stack:

- Java 8, Spring Boot 2.5.x, WAR deployment.
- Runtime API root: `/api/v1`, commonly deployed below `/monexo-service-v1/api/v1`.
- Spring MVC controllers with a flat URL namespace.
- Spring Security with JWT plus a large public allowlist.
- Spring Data JPA and MySQL, with Hibernate `ddl-auto: update`.
- OpenFeign and `RestTemplate` for external integrations.

Important note: this middleware is not a full standalone core banking or investment platform. It is an orchestration layer between mobile/web clients, local MySQL state, Salesforce, payment gateways, KYC providers, file storage, and engagement systems.

---

## 1. High-Level System Overview

### Purpose

The application is middleware for Monexo's lender/investor and partner experiences. It handles user registration, OTP login, PAN and Aadhaar KYC, customer ID creation, bank verification, fund transfer, SIP/mandate setup, marketplace investment flows, partner dashboards, statements, notifications, and scheduled reconciliation.

### Business Problem Solved

The service allows:

- Investors or clients to onboard, verify identity, add funds, invest, set recurring investments, view portfolio details, and request withdrawals.
- Partners to register, refer clients, monitor referred customers, create payment links, and view dashboard/business metrics.
- Operations jobs to reconcile payments, retry Salesforce pushes, send reports, and process mandate files.

Salesforce appears to be the main business system of record for customer IDs, partner dashboards, marketplace data, statements, profile sync, and several approval-like outcomes. The Java middleware stores operational state and provider-specific payloads needed by the mobile apps and background jobs.

### User Types

| User Type | How the Code Identifies It | Notes |
|---|---|---|
| Investor / Client / Customer | `USER_DETAILS.is_investor=true`; default signup without `userType=p` | Main lender user who funds and invests. |
| Partner | Signup/login with `userType="p"`; `USER_DETAILS.is_partner=true` | Distributor or referrer who manages clients and payment links. |
| Referred Client | `USER_DETAILS.refer_by=<partnerCustomerId>` | Investor linked to a partner. Some OTP/email steps are skipped or deferred. |
| Employee | `USER_DETAILS.is_employee=true` | Treated like partner for referral validation. |
| Salesforce User / System Caller | `jwt_user.sf_user=true` or allowlisted endpoints | Used for Salesforce/system token and user-type updates. |
| Operations / Admin / Super Admin | Not modeled as formal roles | Ops endpoints exist, but no separate admin RBAC model was found. |
| Borrower | Only app-version surface found here | Borrower workflows likely live in another service. |

### External Systems

- Salesforce: customer ID, profile, bank, Aadhaar, marketplace, portfolio, partner dashboard, statements, withdrawals, email verification, reporting.
- Cashfree: order creation, payment sessions, payment webhooks, bank account verification.
- IDFC First Bank: penny-drop verification and UPI mandate APIs.
- LotusPay: NACH e-mandate creation and mandate webhooks.
- KYC providers: Tartan, Karza, HyperVerge.
- NetCore SMS: OTP delivery.
- Office365 SMTP / JavaMail: OTP, verification, T&C, reports, alerts.
- AWS S3: KYC images, files, cheques, mandate reports.
- Flyy: gamification, offers, referrals, events.
- AppsFlyer: mobile attribution and fund/investment events.
- MoEngage: user and event engagement tracking.
- Nominatim and data.gov.in: location/pincode lookup helpers.

### Overall Architecture

```mermaid
flowchart TB
    mobileApps[Investor App / Partner App] --> api[Spring Boot Middleware]
    webhooks[Provider Webhooks] --> api
    ops[Schedulers / Ops APIs] --> api

    api --> security[JWT Filter + Public Allowlist]
    security --> controllers[REST Controllers]
    controllers --> services[Services / ServiceImpl]
    services --> repos[JPA Repositories]
    repos --> mysql[(MySQL)]

    services --> sf[Salesforce Apex REST]
    services --> cashfree[Cashfree]
    services --> idfc[IDFC Penny Drop / UPI]
    services --> lotus[LotusPay NACH]
    services --> kyc[Tartan / Karza / HyperVerge]
    services --> s3[AWS S3]
    services --> messaging[NetCore SMS / SMTP]
    services --> engagement[Flyy / MoEngage / AppsFlyer]
```

---

## 2. User Types and Roles

The application does not implement classic Spring role-based authorization. There are no meaningful `ROLE_PARTNER`, `ROLE_ADMIN`, or `ROLE_SUPER_ADMIN` authorities. Instead, it uses:

- Mobile number as the JWT username.
- Local customer ownership checks in `CommonService`.
- Boolean flags on `USER_DETAILS`: `is_partner`, `is_employee`, `is_investor`.
- `user_type`, commonly `p` or partner-related values.
- Salesforce-side business filtering for partner dashboards and marketplace data.
- A public allowlist in `WebSecurityConfig`.

### Investor / Client / Customer

Permissions and responsibilities:

- Register using PAN, mobile, email, Aadhaar number, and OTP.
- Login using OTP.
- Complete onboarding: profile, bank, KYC, nominee, address, video, MIP/SIP/autoinvestment.
- Create Cashfree orders and fund the account.
- Browse marketplace data through Salesforce proxy endpoints.
- Configure SIP, MIP, and auto-investment.
- View portfolio, statements, risk details, and withdrawal data.
- Request withdrawals.

Available features:

- `/pandetails`
- `/signup/sendOtp`
- `/signup/verifyOtp`
- `/login/sendOtp`
- `/login/verifyOtp`
- `/getuserDetails`
- `/updateProfile`
- `/aadharupload`
- `/saveBankDetails`
- `/validateAccount`
- `/cashfreeOrderCreate`
- `/getAmountDetails`
- `/getprimeryMarketLoans`
- `/saveMarketLoanCheckOut`
- `/createSip`
- `/saveMipDetails`
- `/saveandModifyAutoInvestments`
- `/getStatement`
- `/withdrawal`

Related tables:

- `USER_DETAILS`
- `PAN_DETAILS`
- `LOGIN`
- `jwt_user`
- `screen_state`
- `status_api_table`
- `aadhar_verification_details`
- `bank_details_save`
- `penny_drop` and child tables
- `ORDER_DETAILS`
- `funds_transfer`
- `sip` and child tables
- `mip`
- `AutoInvestment`
- `nominee_details`
- `residence_address`
- `OfficeAddress`

### Partner

Permissions and responsibilities:

- Register and login using `userType=p`.
- View partner customer/client lists.
- View dashboard summaries, business increase metrics, and partner statements.
- Refer clients or have clients linked using `refer_by`.
- Trigger partner-client payment links.
- Assist referred client onboarding and payments.

Available features:

- Same OTP/PAN registration primitives as investor, with `userType=p`.
- `/listOfPartnerCustomer`
- `/partnerClient`
- `/dashboardSummary`
- `/businessIncrease`
- `/getPartnerStatement`
- `/partnerClientOrderCreate`
- `/getOffer`
- `/savePartnerAndCause`

Related tables:

- `USER_DETAILS` (`is_partner=true`, `user_type`)
- `jwt_user`
- `PAN_DETAILS`
- `PaymentLinkRedirectTable`
- `ORDER_DETAILS.partner_id`
- `flyy_refer_by_data`
- `mip_partner`

### Referred Client

Permissions and responsibilities:

- Complete investor onboarding under a partner referral.
- Fund through a partner-created payment link or direct payment.
- Become an active investor after funding.

Special behavior:

- `referBy` must resolve to a partner or employee customer ID.
- Signup OTP validation may be skipped when `referBy` is supplied.
- `is_first_time_login=true` is set for referred clients and later cleared.
- T&C email is deferred until first funding in some flows.

Related tables:

- `USER_DETAILS.refer_by`
- `ORDER_DETAILS.partner_id`
- `PaymentLinkRedirectTable`
- normal investor lifecycle tables.

### Admin / Operations / Super Admin

No explicit role model was found. Ops-like capabilities are implemented as normal endpoints, many public or environment-allowlisted:

- `/deleteUserOnUat`
- `/deleteUsersByMobile/{mobile}`
- `/prod-data/{fileName}`
- `/prod-mip-data-update`
- `/prod-mipFlag-updateJava`
- `/prod-mip-man-diff`
- `/uploadNachResponse`
- `/uploadIfsc`
- report and scheduler trigger endpoints.

Migration note: these should become protected admin/ops APIs before or during migration.

---

## 3. Complete Partner Lifecycle

### Lifecycle Summary

```mermaid
flowchart LR
    pan[PAN Validation] --> signupOtp[Signup OTP]
    signupOtp --> verify[Verify Signup / Create CID]
    verify --> partnerProfile[Partner Profile]
    partnerProfile --> login[OTP Login]
    login --> dashboard[Dashboard Access]
    dashboard --> clients[Client Management]
    clients --> paymentLinks[Partner Client Payment Links]
    paymentLinks --> transactions[Client Transactions]
    transactions --> reports[Statements / Business Metrics]
    reports --> statusChanges[User Type / Referral Updates]
```

### 3.1 Registration

Business flow:

1. Partner validates PAN and DOB.
2. Partner starts signup with mobile, email, PAN, Aadhaar, and `userType=p`.
3. System ensures the same mobile is not already registered as a partner.
4. OTP is sent to mobile and email unless this is a referral-style shortcut flow.
5. OTP verification creates a Salesforce customer ID and local partner profile.

Technical flow:

- API: `POST /pandetails`
- Controller: `PanController`
- Service: `PanServiceImpl.tartanPanVerify`
- Tables: `PAN_DETAILS`
- External calls: Tartan, with Karza/HyperVerge fallback paths in related PAN code.

Then:

- API: `POST /signup/sendOtp`
- Controller: `UserController`
- Service: `UserService.sendOtp`
- Repository: `PanRepository`, `UserDetailRepository`
- Tables: `PAN_DETAILS`, `USER_DETAILS`
- External calls: NetCore SMS, email.

Then:

- API: `POST /signup/verifyOtp`
- Controller: `UserController`
- Service: `CustomerIdServiceImpl.verifyOtp`
- Repositories: `PanRepository`, `UserDetailRepository`, `ScreenStateRepository`, `UserDao`
- Tables: `USER_DETAILS`, `jwt_user`, `PAN_DETAILS`, `screen_state`, address tables.
- External calls: Salesforce customer ID API.

Sequence:

```mermaid
sequenceDiagram
    participant PartnerApp
    participant UserController
    participant CustomerIdService
    participant SF as Salesforce
    participant DB as MySQL

    PartnerApp->>UserController: POST /signup/verifyOtp userType=p
    UserController->>CustomerIdService: verifyOtp
    CustomerIdService->>DB: Read PAN_DETAILS and OTP
    CustomerIdService->>SF: Create Salesforce customer ID
    SF-->>CustomerIdService: customerId
    CustomerIdService->>DB: Save USER_DETAILS is_partner=true
    CustomerIdService->>DB: Save jwt_user and screen_state=2
    CustomerIdService-->>PartnerApp: JWT + customerId
```

### 3.2 Login and Authentication

Business flow:

1. Partner enters mobile number with `userType=p`.
2. System finds partner/employee accounts for that phone.
3. OTP is issued.
4. OTP verification returns a JWT.

Technical flow:

- APIs: `POST /login/sendOtp`, `POST /login/verifyOtp`
- Controller: `UserController`
- Service: `UserService.sendLoginOtp`, `UserService.verifyLoginOtp`
- Repositories: `LoginRepository`, `UserDetailRepository`, `UserDao`
- Tables: `LOGIN`, `jwt_user`, `USER_DETAILS`
- External calls: NetCore SMS, email as applicable.

### 3.3 Dashboard Access

Business flow:

Partner views summary, inactive customers, client lists, and growth metrics.

Technical flow:

- APIs: `POST /partnerClient`, `POST /dashboardSummary`, `POST /businessIncrease`
- Controller: `UserController`
- Services: `SalesforceServiceImpl.getPartnerClient`, `getDashboardSummary`, `getBusinessIncrease`
- Repositories: `UserDetailRepository` for local enrichment such as profile images.
- External calls: Salesforce partner dashboard APIs.

Important security note: some partner dashboard methods have commented-out customer authorization checks. The main protection is JWT plus Salesforce filtering, not strict local role authorization.

### 3.4 Customer Management

Business flow:

Partner can see referred customers and initiate payment links for client funding.

Technical flow:

- API: `GET /listOfPartnerCustomer`
- Controller: `UserController`
- Service: `CustomerIdsService`
- Table: `USER_DETAILS`

- API: `POST /partnerClient`
- Controller: `UserController`
- Service: `SalesforceServiceImpl`
- External: Salesforce.

### 3.5 Transactions

Business flow:

Partner can create a payment link for a referred client. Client pays through Cashfree. Payment webhook updates local order/fund transfer and triggers Salesforce sync.

Technical flow:

- API: `POST /partnerClientOrderCreate`
- Controller: `CashFreeOrderController`
- Service: `CashFreeServiceImpl`
- Repositories: `OrderDetailsRepository`, `UserDetailRepository`
- Tables: `ORDER_DETAILS`, `PaymentLinkRedirectTable`
- External: Cashfree order creation.

Webhook:

- API: `POST /webhookendpoint3` or `POST /v2/webhookendpoint3`
- Controller: `WebHookController`
- Repositories: `OrderDetailsRepository`, `FundsTransferRepository`, `WebhookRepository`, `SalesForceStatusRespectToTableRepository`
- Tables: `ORDER_DETAILS`, `funds_transfer`, `order_status`, `sales_force_status_respect_to_table`
- External side effects: Salesforce scheduler push, AppsFlyer/Flyy/MoEngage events in success paths.

### 3.6 Notifications

Partner and referred-client communication uses:

- NetCore SMS for OTP.
- Email templates such as partner OTP/verification and T&C.
- Flyy referral and gamification events.
- MoEngage user/event APIs.
- AppsFlyer attribution events.

### 3.7 Status Changes and Deactivation

Business flow:

The middleware does not expose a full partner approval/rejection/deactivation workflow. User type flags can be updated by Salesforce/system calls. UAT delete APIs exist for test cleanup.

Technical flow:

- API: `POST /updateUserType`
- Service: `UserService.updateUserType`
- Table: `USER_DETAILS`
- Fields: `is_partner`, `is_employee`, `is_investor`

- API: `POST /jwt-logout`
- Service: `UserService.userTokenClear`
- Table: `jwt_user`
- Field: `token_clear`

- APIs: `/deleteUserOnUat`, `/deleteUsersByMobile/{mobile}`
- Intended as ops/UAT cleanup, not a production deactivation workflow.

---

## 4. Complete Client / Customer Lifecycle

### Lifecycle Summary

```mermaid
flowchart LR
    pan[PAN Validation] --> signup[Signup OTP]
    signup --> cid[Salesforce CID + JWT]
    cid --> profile[Profile / State 2]
    profile --> bank[Bank Capture]
    bank --> verifyBank[Cashfree or IDFC Verification / State 3]
    verifyBank --> kyc[Aadhaar KYC]
    kyc --> nominee[Nominee / Address / Signatory]
    nominee --> funding[Cashfree Funding]
    funding --> state4[Funded / State 4]
    state4 --> products[SIP / MIP / Auto-Invest]
    products --> market[Marketplace Investment]
    market --> ongoing[Portfolio / Statements / Withdrawal]
```

### 4.1 Registration

Business flow:

1. Customer validates PAN and DOB.
2. Customer requests signup OTP.
3. Customer verifies OTP.
4. Salesforce creates or returns a customer ID.
5. Local profile is created with JWT account and onboarding state.

Technical flow:

- API sequence:
  - `POST /pandetails`
  - `POST /signup/sendOtp`
  - `POST /signup/verifyOtp`
- Controllers: `PanController`, `UserController`
- Services: `PanServiceImpl`, `UserService`, `CustomerIdServiceImpl`, `JwtUserDetailsService`
- Repositories: `PanRepository`, `UserDetailRepository`, `ScreenStateRepository`, `UserDao`
- Tables: `PAN_DETAILS`, `USER_DETAILS`, `jwt_user`, `screen_state`, address tables.
- External: Tartan/Karza/HyperVerge for PAN, NetCore SMS, SMTP email, Salesforce customer ID.

### 4.2 Login

Business flow:

Existing customer logs in with mobile OTP and receives JWT.

Technical flow:

- APIs: `POST /login/sendOtp`, `POST /login/verifyOtp`
- Controller: `UserController`
- Service: `UserService`
- Tables: `LOGIN`, `jwt_user`
- External: NetCore SMS.

### 4.3 Onboarding and Profile

Business flow:

Customer continues from saved onboarding state. The mobile app uses status and profile APIs to decide the next screen.

Technical flow:

- `GET /getUserState`
  - Service: `CustomerStageService`
  - Tables: `USER_DETAILS`, `screen_state`, `bank_details_save`
- `GET /getuserDetails`
  - Service: `UserService.getAllDeatails`
  - Tables: profile, bank, KYC, nominee, MIP, status tables.
- `POST /updateProfile`
  - Service: `UserService.updateProfile`
  - External: Salesforce profile update.

### 4.4 KYC and Document Upload

Business flow:

Customer completes Aadhaar/liveness verification, uploads profile and Aadhaar images, and passes face-match threshold.

Technical flow:

- API: `POST /aadharupload`
- Controller: `PanController`
- Service: `AadharVerificationService.saveAadharDetails`
- Repository: `AadharVerificationRepository`, `UserDetailRepository`, address repositories.
- Tables: `aadhar_verification_details`, `USER_DETAILS`, `residence_address`, `OfficeAddress`
- External: AWS S3 for files, Salesforce `pushAadharDetail`, Flyy event `ekyc_completed`.

Validation rules:

- Submitted Aadhaar number must match profile Aadhaar.
- `facematchScore >= 75` is treated as successful face match.
- KYC images are uploaded to S3.
- Local KYC save occurs only after Salesforce accepts the Aadhaar push.

### 4.5 Bank Verification

Business flow:

Customer enters bank details and the system validates ownership/account status via Cashfree or IDFC penny drop.

Technical flow:

- `POST /saveBankDetails`
  - Controller: `BankDetailsSaveController`
  - Service: `BankDetailsSaveService`
  - External: Salesforce bank details API.
  - Table: `bank_details_save`
  - State change: updates `USER_DETAILS.state_id` to 2 after Salesforce success.

- `POST /validateAccount`
  - Controller: `PennyDropController`
  - Service: `PennyDropServiceImpl`
  - External: IDFC penny drop, Salesforce async sync.
  - Tables: penny-drop response graph, `bank_details_save`, `sales_force_status_respect_to_table`
  - State change: successful bank verification can move user to state 3.

- `POST /verifyBankAC`
  - Controller: `CashfreeBankVerificationController`
  - Service: `CashfreeBankVerificationServiceimpl`
  - External: Cashfree payout validation, possible IDFC fallback.

### 4.6 Product Selection and Application Submission

Business flow:

After identity/bank onboarding, customer configures investment preferences and products.

Technical flow:

- Nominee:
  - `POST /savenomineeDetails`
  - Tables: `nominee_details`
  - External: Salesforce `pushBankNominee`

- MIP:
  - `GET /getMipDetails`
  - `POST /saveMipDetails`
  - Tables: `mip`, `mip_option`, `mip_partner`
  - External: Salesforce `pushMip`

- SIP:
  - `POST /createSip`, `POST /v2/createSip`
  - Tables: `sip`, SIP child tables, `sip_toggle`, `MultipleSip`
  - External: LotusPay NACH, IDFC UPI, Salesforce `pushSip`

- Auto-investment:
  - `POST /saveandModifyAutoInvestments`
  - Tables: `AutoInvestment`, `auto_investment_data`
  - External: Salesforce `pushAutoInvest`

### 4.7 Funding and Account Activation

Business flow:

Customer creates a Cashfree order and completes payment. Webhook confirms the transaction. The app then fetches amount/balance details and moves to marketplace-ready state.

Technical flow:

- API: `POST /cashfreeOrderCreate`
- Controller: `CashFreeOrderController`
- Service: `CashFreeServiceImpl`
- Table: `ORDER_DETAILS`
- External: Cashfree orders API.

Webhook:

- API: `POST /webhookendpoint3` or `/v2/webhookendpoint3`
- Controller: `WebHookController`
- Tables: `ORDER_DETAILS`, `funds_transfer`, `order_status`, `sales_force_status_respect_to_table`
- State: payment success creates fund-transfer data and schedules Salesforce push.

Activation:

- API: `GET /getAmountDetails` or `/v2/getAmountDetails`
- Controller: `SalesForceController`
- External: Salesforce marketplace/balance.
- State: `USER_DETAILS.state_id` moves to 4.

### 4.8 Ongoing Usage

Business capabilities:

- View marketplace loans.
- Invest in primary/secondary marketplace.
- Submit redemption.
- View statement and portfolio.
- Request withdrawal.
- Manage SIP/MIP/auto-investment.

Core APIs:

- `GET /getprimeryMarketLoans`
- `GET /getPrimaryMarketLoanDetail`
- `POST /saveMarketLoanCheckOut`
- `GET /getSecondaryMarketList`
- `POST /secondaryMarketLoanCheckOut`
- `GET /getRedimptionLoanAmount`
- `POST /getRedimptionLoanUpdated`
- `GET /getPortfolioDetails`
- `GET /portfolioRiskDetails`
- `GET /getStatement`
- `POST /withdrawal`

Technical dependency: most marketplace, portfolio, statement, redemption, and withdrawal data is proxied to Salesforce.

---

## 5. Partner vs Client Comparison

| Area | Partner | Client / Investor |
|---|---|---|
| Registration | Uses same PAN + signup OTP flow with `userType=p`; sets `is_partner=true`. | Uses PAN + signup OTP flow; defaults to investor/client; sets `is_investor=true`. |
| Login | `/login/sendOtp` with `userType=p`; partner/employee phone lookup. | `/login/sendOtp` without partner user type; investor phone lookup. |
| KYC | Same KYC primitives are available, but partner-specific business approval is not local. | Aadhaar/liveness, PAN, bank verification, nominee, address, status checklist. |
| Permissions | No formal RBAC; partner behavior comes from flags and Salesforce partner APIs. | JWT plus customer ownership checks; no authorities. |
| Accessible APIs | Partner dashboard, client list, business increase, partner statement, partner-client payment link. | Marketplace, funding, SIP, MIP, auto-investment, portfolio, withdrawal, statement. |
| Database Tables | `USER_DETAILS`, `jwt_user`, `PAN_DETAILS`, `mip_partner`, `ORDER_DETAILS.partner_id`, referral tables. | Full onboarding and transaction tables: KYC, bank, SIP, MIP, orders, funds, status. |
| Business Purpose | Acquire/manage referred investors and monitor partner business. | Fund account and invest in products/marketplace. |
| Lifecycle Stages | Register -> login -> dashboard -> client management -> payment links -> reporting. | Register -> KYC/bank/profile -> fund -> invest -> portfolio/withdrawal. |

Where flows diverge:

- At signup/login: `userType=p` determines partner lookup and flags.
- At referral: partner-linked clients use `refer_by`.
- At dashboard: partner data is mostly Salesforce-driven.
- At transactions: partner creates client payment links instead of funding own account only.
- At authorization: there is no strong local role enforcement, so migration should explicitly model this divergence.

---

## 6. Authentication and Authorization Flow

### JWT Generation

JWT classes:

- `WebSecurityConfig`
- `JwtRequestFilter`
- `JwtTokenUtil`
- `JwtUserDetailsService`
- `JwtAuthenticationController`

Primary application login is OTP-based, not username/password based:

1. `POST /login/sendOtp` stores OTP in `LOGIN`.
2. `POST /login/verifyOtp` validates OTP.
3. `UserService.verifyLoginOtp` creates or reuses `jwt_user`.
4. `JwtUserDetailsService.authentication` authenticates mobile number with generated record ID.
5. `JwtTokenUtil.generateToken` creates HS512 JWT with 24-hour expiry.

Legacy `/authenticate` and `/register` endpoints exist, but the business flow uses OTP.

### JWT Validation

```mermaid
sequenceDiagram
    participant Client
    participant Filter as JwtRequestFilter
    participant Jwt as JwtTokenUtil
    participant Users as JwtUserDetailsService
    participant Spring as SecurityContext

    Client->>Filter: Authorization Bearer token
    Filter->>Jwt: Extract username
    Filter->>Users: loadUserByUsername mobile
    Users-->>Filter: Spring UserDetails
    Filter->>Jwt: validateToken
    Jwt-->>Filter: valid if username matches and not expired
    Filter->>Spring: Set UsernamePasswordAuthenticationToken
```

### Logout and Token Clear

`POST /jwt-logout` sets `jwt_user.token_clear=true`.

`JwtTokenUtil.generateToken` calls `userService.userTokenClear(username, false)` when a new token is generated.

Important observation: `JwtTokenUtil.validateToken` returns true when `getTokenClear(username)` is true. That appears counterintuitive for an invalidation flag and should be verified before migration.

### Authorization Model

Spring Security:

- Defines public routes in `WebSecurityConfig`.
- All other routes require authentication.
- No meaningful authorities are attached; `JwtUserDetailsService` returns an empty authority list.

Application-level authorization:

- `CommonService.getAuthCustomerId(authentication, customerId)` validates customer ID belongs to the authenticated mobile.
- `CommonService.getAuthMobile(authentication, phoneNumber)` validates phone ownership.
- Some sensitive routes have missing/commented authorization checks.

### Refresh Token Flow

No refresh-token flow was found. JWTs are regenerated through OTP login or special system/Salesforce token APIs.

---

## 7. Onboarding Flow and State Machine

### Coarse Screen State

`screen_state` is linked from `USER_DETAILS.state_id`.

```mermaid
stateDiagram-v2
    [*] --> State1
    State1 --> State2: Signup verified / local user created
    State2 --> State3: Bank account verified
    State3 --> State4: Fund/balance fetched after successful funding
    State4 --> Active: Marketplace-ready
    State3 --> State2: Bank verification failure or retry path
    State5 --> [*]: Defined in constants, active use unclear
```

| State | Meaning | Evidence |
|---|---|---|
| 1 | Pre-complete or early signup | Defined in constants, rarely set in code paths reviewed. |
| 2 | Registered/post-signup/bank capture | Set after signup verification and some bank-save paths. |
| 3 | Bank verified | Set after successful penny drop/Cashfree verification. |
| 4 | Funded/marketplace-ready | Set after amount/fund details flow. |
| 5 | Defined but unclear | Constant exists; active transition not found. |

### Fine-Grained Onboarding Status

`status_api_table` stores denormalized completion flags:

- `fund_transfer`
- `authorized_signatory`
- `adhaar_verification_details`
- `auto_investment`
- `mip`
- `sip`
- `nominee`
- `youtube_video`

Status values are string flags:

- `0`: not complete.
- `1`: complete.
- `2`: KYC failed/low face match in Aadhaar flow.

---

## 8. KYC Flow

### PAN Flow

```mermaid
flowchart LR
    user[User submits PAN + DOB] --> panApi[POST /pandetails]
    panApi --> tartan[Tartan PAN Verify]
    tartan --> panDb[PAN_DETAILS]
    tartan --> fallback[Karza / HyperVerge fallback where used]
    panDb --> signup[Signup OTP allowed]
```

Technical components:

- Controller: `PanController`
- Service: `PanServiceImpl`
- Repository: `PanRepository`
- Table: `PAN_DETAILS`
- Integrations: Tartan, Karza, HyperVerge borrower API fallback.

### Aadhaar / eKYC Flow

```mermaid
flowchart TB
    app[App / SDK] --> token[POST /gethyperverse]
    token --> hyper[HyperVerge Auth]
    app --> upload[POST /aadharupload]
    upload --> validate[Validate Aadhaar equals profile Aadhaar]
    validate --> score[Check facematchScore >= 75]
    score --> s3[Upload images to S3]
    s3 --> sf[Push Aadhaar detail to Salesforce]
    sf --> db[Save aadhar_verification_details]
    db --> event[Trigger Flyy ekyc_completed]
```

Approval/rejection logic:

- Aadhaar mismatch returns failure.
- Face match below 75 stores or reports KYC failed state.
- Salesforce failure prevents local KYC save in the primary upload path.
- `GET /setAadharEKYC` can create eKYC data from existing user profile and should be reviewed because it lacks the same controller-level customer authorization check.

Document storage:

- Profile image, Aadhaar front image, and Aadhaar back image are uploaded to S3.
- Stored URLs are saved in `aadhar_verification_details` and `USER_DETAILS.profile_url`.

---

## 9. Core Business Workflows

| Workflow | Business Purpose | Trigger | APIs | Tables | External Systems |
|---|---|---|---|---|---|
| Customer onboarding | Create verified investor/customer | Mobile app signup | `/pandetails`, `/signup/sendOtp`, `/signup/verifyOtp` | `PAN_DETAILS`, `USER_DETAILS`, `jwt_user`, `screen_state` | Tartan/Karza, NetCore, SMTP, Salesforce |
| Partner onboarding | Create partner account | Partner signup with `userType=p` | Same signup APIs | Same user tables with partner flags | Salesforce, NetCore, SMTP |
| KYC | Verify identity and liveness | Aadhaar upload | `/gethyperverse`, `/aadharupload` | `aadhar_verification_details`, `USER_DETAILS` | HyperVerge, S3, Salesforce, Flyy |
| Bank verification | Confirm bank ownership/status | Bank form | `/saveBankDetails`, `/validateAccount`, `/verifyBankAC` | `bank_details_save`, penny-drop tables, `CashfreeBankResponse` | Salesforce, IDFC, Cashfree |
| Funding | Add money to investor account | Order creation + webhook | `/cashfreeOrderCreate`, webhooks | `ORDER_DETAILS`, `funds_transfer`, `order_status` | Cashfree, Salesforce, AppsFlyer, Flyy, MoEngage |
| Partner client payment | Partner funds/reaches client | Partner creates link | `/partnerClientOrderCreate` | `ORDER_DETAILS`, `PaymentLinkRedirectTable` | Cashfree, Salesforce |
| Marketplace investment | Invest in loans | Marketplace checkout | `SalesForceController` endpoints | Local status/order where applicable | Salesforce |
| SIP/mandates | Recurring investment | SIP setup | `/createSip`, UPI mandate APIs | `sip`, SIP child tables, UPI tables | LotusPay, IDFC UPI, Salesforce |
| MIP and auto-invest | Product preferences | User setup | `/saveMipDetails`, `/saveandModifyAutoInvestments` | `mip`, `AutoInvestment` | Salesforce |
| Notifications | User engagement and compliance | OTPs, funding, KYC, reports | Multiple | app logs, engagement tables | SMS, email, Flyy, MoEngage, AppsFlyer |
| Reconciliation | Push pending records to Salesforce | Schedulers | cron only | `sales_force_status_respect_to_table` | Salesforce |

---

## 10. Database Analysis

### Entity Relationship Overview

```mermaid
erDiagram
    jwt_user ||--o{ USER_DETAILS : jwt_user_id
    PAN_DETAILS ||--o| USER_DETAILS : pan_id
    screen_state ||--o{ USER_DETAILS : state_id
    USER_DETAILS ||--o{ bank_details_save : customer_id
    USER_DETAILS ||--o{ aadhar_verification_details : customer_id
    USER_DETAILS ||--o{ ORDER_DETAILS : customer_id
    USER_DETAILS ||--o{ funds_transfer : customer_id
    USER_DETAILS ||--o{ sip : customer_id
    USER_DETAILS ||--o{ mip : customer_id
    USER_DETAILS ||--o{ AutoInvestment : customer_id
    sales_force_status_respect_to_table ||--o{ funds_transfer : sf_status_res_to_tbl_id
    sales_force_status_respect_to_table ||--o{ bank_details_save : sf_status_res_to_tbl_id
    sales_force_status_respect_to_table ||--o{ sip : sf_status_res_to_tbl_id
```

Many `customer_id` relationships are logical rather than declared JPA foreign keys.

### Major Tables

| Area | Tables |
|---|---|
| User/auth | `USER_DETAILS`, `PAN_DETAILS`, `LOGIN`, `jwt_user`, `Customer_ids`, `screen_state` |
| Onboarding status | `status_api_table`, `VideoData`, survey/quiz tables |
| KYC/profile | `aadhar_verification_details`, `nominee_details`, `authorized_signatory`, `residence_address`, `OfficeAddress`, `file_uploads` |
| Banking | `BANKS_DATA`, `bank_details_save`, `penny_drop` graph, `CashfreeBankResponse` |
| Payments | `ORDER_DETAILS`, `funds_transfer`, `order_status`, `PaymentLinkRedirectTable`, `ChequeDeposit` |
| SIP/mandates | `sip`, SIP child tables, `sip_toggle`, `MultipleSip`, `SipNachResponse`, UPI tables |
| Products | `AutoInvestment`, `auto_investment_data`, `mip`, `mip_option`, `mip_partner` |
| Salesforce sync | `sales_force_status_respect_to_table` |
| Engagement | `flyy_refer_by_data`, `fly_event_sf`, `Deeplink_table`, `AppRatingTable`, `LocationData` |
| Logs/ops | `apilogs`, report/history tables |

### User Lifecycle Tables

| Lifecycle Step | Tables Updated |
|---|---|
| PAN validation | `PAN_DETAILS` |
| Signup OTP | `PAN_DETAILS.otp`, `PAN_DETAILS.expire_at` |
| Signup verification | `USER_DETAILS`, `jwt_user`, `PAN_DETAILS.isRegistered`, `screen_state`, address tables |
| Login | `LOGIN`, `jwt_user` |
| Profile update | `USER_DETAILS`, `PAN_DETAILS`, Salesforce |
| KYC | `aadhar_verification_details`, `USER_DETAILS.profile_url`, S3 file paths |
| Bank save | `bank_details_save`, `USER_DETAILS.state_id` |
| Bank verification | penny-drop/Cashfree response tables, `USER_DETAILS.state_id`, `sales_force_status_respect_to_table` |
| Payment | `ORDER_DETAILS`, `order_status`, `funds_transfer`, `sales_force_status_respect_to_table` |
| SIP | `sip` graph, `sip_toggle`, UPI/multiple-SIP tables |
| Product configuration | `mip`, `AutoInvestment`, `nominee_details` |
| Logout | `jwt_user.token_clear` |

---

## 11. External Integrations

| Integration | Why It Exists | APIs/Data | Trigger Points | Migration Risk |
|---|---|---|---|---|
| Salesforce | Core business system and CRM | Customer IDs, profile, bank, Aadhaar, marketplace, partner dashboard, statements, withdrawals | Signup, profile, KYC, bank, SIP, funding, dashboard, schedulers | Highest. Many custom Apex URLs and async retry semantics. |
| Cashfree | Payment gateway and bank verification | Orders, sessions, webhook status, account/IFSC validation | Order create, payment webhook, bank verify | High. Public webhooks, v1/v2 webhook variants, mixed config. |
| IDFC Penny Drop | Bank account validation | Account number, IFSC, signed/mTLS transaction | Bank verify | High. Certificate and filesystem dependency. |
| LotusPay | NACH mandates | Mandate source, redirect, encrypted webhook payload | SIP create and webhook | High. Shared keys and webhook parsing. |
| IDFC UPI | UPI mandates | VPA, mandate create/execute/status/predebit | UPI SIP flow and callback | High. OAuth/RSA and callback timing. |
| Tartan/Karza/HyperVerge | PAN and Aadhaar/KYC | PAN, DOB, token, liveness/facematch metadata | PAN verify, Aadhaar upload | Medium-high. Provider fallback and client-trust scores. |
| NetCore SMS | OTP delivery | Mobile and OTP text | Signup/login OTP | Medium. OTP delivery is business critical. |
| Office365 SMTP | Email notifications and reports | OTP, verify link, T&C, reports | Signup, activation, scheduled reports | Medium. Templates and local report paths matter. |
| AWS S3 | File/document storage | KYC images, cheques, NACH reports | KYC, cheque/signatory uploads, reports | Medium. Bucket/key compatibility required. |
| Flyy | Referral/gamification | Events, user token, offers, referral webhook | KYC, bank, SIP, funding, referral | Medium. Partner-referral coupling. |
| AppsFlyer | Attribution | App IDs, in-app events, CSV exports | Funding, SIP, scheduled imports | Medium. Source contains hardcoded tokens. |
| MoEngage | Engagement tracking | User creation and events | User/funding/SIP events | Medium. Dual investor/partner app behavior. |
| Nominatim/data.gov.in | Location and pincode helper | Lat/lng, pincode data | Address/location APIs | Low-medium. External rate limits and keys. |

Security note: configuration and constants contain credentials/secrets. The migration should move all secrets to a managed secrets store and rotate exposed values.

---

## 12. API Journey Mapping

### Partner Journey

```text
POST /pandetails
-> POST /signup/sendOtp        (userType=p)
-> POST /signup/verifyOtp      (userType=p)
-> POST /login/sendOtp         (userType=p)
-> POST /login/verifyOtp
-> GET  /listOfPartnerCustomer
-> POST /partnerClient
-> POST /dashboardSummary
-> POST /businessIncrease
-> POST /partnerClientOrderCreate
-> GET  /getPartnerStatement
-> POST /jwt-logout
```

Optional partner/client-assist paths:

```text
POST /onboardMail
-> POST /validateAccount       (referred client)
-> POST /partnerClientOrderCreate
-> Cashfree webhook
-> POST /partnerClient         (refresh client status)
```

### Client / Investor Journey

```text
POST /pandetails
-> POST /signup/sendOtp
-> POST /signup/verifyOtp
-> GET  /getUserState
-> GET  /getuserDetails
-> POST /updateProfile
-> POST /saveBankDetails
-> POST /validateAccount or POST /verifyBankAC
-> POST /aadharupload
-> POST /savenomineeDetails
-> POST /cashfreeOrderCreate
-> Cashfree webhook
-> GET  /getAmountDetails
-> GET  /getprimeryMarketLoans
-> POST /saveMarketLoanCheckOut
-> POST /createSip or POST /saveMipDetails or POST /saveandModifyAutoInvestments
-> GET  /getPortfolioDetails
-> GET  /getStatement
-> POST /withdrawal
```

Login after registration:

```text
POST /login/sendOtp
-> POST /login/verifyOtp
-> GET /listOfCustomer
-> GET /getUserState
```

---

## 13. Status and State Machines

### Enums

| Enum | Values | Used For |
|---|---|---|
| `OrderStatus` | `SUCCESS`, `FAILED`, `PENDING`, `ACTIVE`, `USER_DROPPED` | Cashfree order/fund/Salesforce push status. |
| `PaymentTableName` | `SIP`, `PENNY_DORP_BANKDETAILSSAVE`, `CASHFREE_FUNDTRANSFER` | Salesforce sync queue discriminator. |

### Status Fields

| Domain | Field/Table | Meaning |
|---|---|---|
| User type | `USER_DETAILS.is_partner`, `is_employee`, `is_investor`, `user_type` | Actor classification. |
| Referral | `USER_DETAILS.refer_by`, `is_first_time_login` | Partner-linked client state. |
| Screen state | `USER_DETAILS.state_id`, `screen_state.state` | Coarse onboarding stage. |
| Checklist | `status_api_table` columns | Per-step completion. |
| KYC | `aadhar_verification_details.facematch`, `facematchScore` | eKYC pass/fail basis. |
| Payment | `ORDER_DETAILS.order_status`, `order_status.status`, `funds_transfer.order_status` | Cashfree payment lifecycle. |
| Salesforce sync | `sales_force_status_respect_to_table.push_msg`, `sales_force_push` | Pending/success sync. |
| SIP | `sip.status`, `sip_toggle.sip_enable`, `MultipleSip.status` | Recurring investment lifecycle. |
| UPI | `upi_log.status`, `pstatus`, `paymentFlag`, `upi_transaction_data.upi_status` | UPI mandate/execution state. |
| MIP/auto | `mip.enable`, `AutoInvestment.enable` | Product toggles. |

### Payment State Machine

```mermaid
stateDiagram-v2
    [*] --> ACTIVE: Order created
    ACTIVE --> SUCCESS: Cashfree success webhook
    ACTIVE --> FAILED: Cashfree failed webhook
    ACTIVE --> USER_DROPPED: User dropped webhook
    SUCCESS --> PENDING: Salesforce push queued
    PENDING --> SUCCESS: Salesforce push complete
```

### KYC State Machine

```mermaid
stateDiagram-v2
    [*] --> NotSubmitted
    NotSubmitted --> Submitted: Aadhaar upload
    Submitted --> Rejected: Aadhaar mismatch or low face score
    Submitted --> SalesforcePending: Face score accepted
    SalesforcePending --> Approved: Salesforce 200 and local save
    SalesforcePending --> Failed: Salesforce failure
```

---

## 14. Migration Notes

### Critical Business Rules

- PAN must exist in `PAN_DETAILS` before signup OTP.
- Partner signup uses `userType=p`; duplicate partner mobile is blocked.
- `referBy` must resolve to partner or employee before creating referred-client flow.
- Aadhaar number submitted in KYC must match profile Aadhaar.
- Aadhaar face match threshold is 75.
- Bank account changes restrict withdrawal for 72 hours.
- Withdrawal is allowed only between 9 AM and 11 PM.
- Cashfree payment success creates fund-transfer records and Salesforce push queue rows.
- Salesforce success often gates local persistence, especially KYC and bank/profile pushes.
- `screen_state` and `status_api_table` are both needed by the app.

### Hidden Dependencies

- Salesforce Apex endpoint names and response formats.
- S3 key/folder structure used by mobile/admin workflows.
- EC2 filesystem paths for templates, reports, certificates, and PDFs.
- Cashfree webhook URLs and v1/v2 compatibility.
- LotusPay webhook encryption key and payload shape.
- IDFC mTLS certificates and UPI RSA/OAuth keys.
- Hardcoded constants and credentials in source/config.
- Public allowlist behavior in `WebSecurityConfig`.
- Mobile app expectations for exact field names such as `customerId`, `aadharfrontImage`, `facematchScore`, and response envelope `ResponsePacket`.

### Salesforce Coupling

Areas tightly coupled with Salesforce:

- Customer ID creation.
- Email verification.
- Profile update.
- Aadhaar/KYC push.
- Bank details and penny-drop push.
- SIP, MIP, auto-investment, nominee, address, cheque upload.
- Marketplace lists, loan checkout, redemption, statements.
- Partner client list, dashboard summary, business increase, partner statements.
- Withdrawal.
- Scheduled reports and retry sync.

### Likely Breakpoints During Migration

- Recreating Salesforce retry queue semantics.
- Preserving exact API paths and request/response shapes.
- Implementing mobile/customer authorization without exposing partner/customer data.
- Handling public webhooks securely while maintaining provider compatibility.
- Migrating mixed-case table names and implicit `customer_id` relationships.
- Rebuilding SIP/UPI mandate flows with exact callback behavior.
- Replacing filesystem dependencies with cloud storage or managed config.
- Rotating and externalizing secrets.

### Reusable Components

- Entity/table mapping can inform Django models with explicit `db_table`.
- API catalogue can drive route parity tests.
- Status and screen-state semantics can drive onboarding API compatibility.
- Integration wrappers should become isolated Django services.
- Salesforce sync queue should become a first-class integration outbox.

### Recommended Migration Order

1. Establish config/secrets management, route parity testing, and response envelope compatibility.
2. Migrate auth, OTP, JWT, customer/mobile authorization, and user tables.
3. Migrate PAN/signup/customer ID creation with Salesforce.
4. Migrate onboarding state/status APIs.
5. Migrate bank verification and bank details.
6. Migrate KYC file upload and Aadhaar/S3/Salesforce flow.
7. Migrate Cashfree order creation and webhooks.
8. Migrate Salesforce sync queue and schedulers.
9. Migrate SIP/LotusPay/UPI mandates.
10. Migrate marketplace, portfolio, statement, redemption, and withdrawal proxies.
11. Migrate partner dashboard/client/payment-link flows.
12. Migrate engagement, surveys, reports, and ops tooling.

---

## Appendix: Key Source Files

| Area | Files |
|---|---|
| Security | `src/main/java/com/monexo/config/jwt/WebSecurityConfig.java`, `JwtRequestFilter.java`, `JwtTokenUtil.java` |
| Auth/user | `src/main/java/com/monexo/controller/UserController.java`, `src/main/java/com/monexo/service/UserService.java`, `src/main/java/com/monexo/serviceimpl/CustomerIdServiceImpl.java` |
| KYC | `src/main/java/com/monexo/controller/PanController.java`, `src/main/java/com/monexo/service/AadharVerificationService.java`, `src/main/java/com/monexo/serviceimpl/PanServiceImpl.java` |
| Bank | `BankDetailsSaveController.java`, `BankDetailsSaveService.java`, `PennyDropController.java`, `CashfreeBankVerificationController.java` |
| Payments | `CashFreeOrderController.java`, `WebHookController.java`, `CashFreeServiceImpl.java` |
| SIP | `SipController.java`, `MultipleSIPController.java`, `SipServiceImpl.java`, `entity/sip/*` |
| Salesforce | `SalesforceServiceImpl.java`, `SalesforceService.java`, `proxy/SFClient.java`, `proxy/SFTokenClient.java` |
| Data model | `src/main/java/com/monexo/entity/*`, `src/main/java/com/monexo/repository/*` |
| Existing docs | `doc/MIGRATION_PLAN.md`, `doc/03-business-flows.md`, `doc/02-architecture.md` |
