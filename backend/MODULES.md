# Platform Modules

This project represents two sides of the same lending marketplace:

- **Borrower side:** borrowers apply for loans, complete onboarding/KYC, connect bank data, accept offers, set up mandates, and repay loans.
- **Investor side:** investors fund loans, manage investments, receive statements, redeem investments, and track portfolio performance.

The migrated Django system should treat borrower and investor features as one platform with shared authentication, customer identity, KYC, payments, notifications, reports, schedulers, and integrations.

## Module Overview

| Module | Scope | Applies to |
|---|---|---|
| Authentication | OTP login/signup, JWT tokens, logout, mobile/customer ownership checks, public route allowlist | Shared |
| User Identity | Customer IDs, mobile numbers, device IDs, Salesforce IDs, user type, investor/partner/borrower identity mapping | Shared |
| Borrower Profile | Borrower personal details, employment, education/company data, profile completion, borrower app state | Borrower |
| Investor Profile | Investor personal details, partner user mapping, nominee details, address details, authorized signatory | Investor |
| KYC | PAN, Aadhaar, DigiLocker, HyperVerge, VKYC, face/liveness checks, KYC status | Shared |
| Bank Verification | IFSC master data, bank account storage, penny drop, Cashfree bank verification, bank history | Shared |
| Loan Origination | Borrower loan application, offers, final offer selection, contract creation, loan status | Borrower |
| Marketplace | Loan listing, primary market, secondary market, checkout, funding stage, marketplace application state | Shared |
| Investments | Investor funding, auto-investment, MIP, investment order details, lender checkout | Investor |
| Portfolio | Investor portfolio summary, risk, delinquency, balance, redemption, investment performance | Investor |
| Transactions | Cashfree orders, fund transfers, payment links, order status, payment webhooks, payment ledger | Shared |
| SIP and Mandates | SIP creation, toggles, NACH, UPI e-mandates, LotusPay, pre-debit notification, mandate execution | Shared |
| Borrower Repayments | EMI schedules, UPI execution, payment ledger, mandate status, loan closure | Borrower |
| Statements | Investor statements, partner statements, loan/investment transaction records | Investor |
| Documents and Files | S3 uploads, Aadhaar images, cheque uploads, bank files, contract documents, PDF/doc generation | Shared |
| Notifications | SMS OTP, email templates, server-down alerts, SIP mails, pre-debit mails, report emails | Shared |
| Engagement | Flyy offers/referrals, AppsFlyer attribution, MoEngage users/events, app ratings, deeplinks | Shared |
| Reports | Daily/monthly investor reports, PAN reports, survey/quiz reports, API logs, production data reports | Shared |
| Content | App versions, videos, survey questions/responses, quiz questions/responses, static app data | Shared |
| Schedulers | Cron jobs, payment polling, SIP processing, report generation, survey/quiz backups, AppsFlyer sync | Shared |
| Integrations | Salesforce, Cashfree, IDFC, LotusPay, Karza, Tartan, HyperVerge, NetCore/MyToday SMS, AWS S3, SMTP, AppsFlyer, Flyy, MoEngage | Shared |
| Admin and Operations | CSV imports, IFSC uploads, UAT delete helpers, data backfills, manual report triggers, migration commands | Shared |

## Shared Core Modules

These modules should be designed once and reused by borrower and investor apps.

### Authentication

Responsibilities:

- Send and verify OTP.
- Issue and validate JWT.
- Map authenticated mobile/device to allowed customer IDs.
- Enforce customer ownership on protected APIs.
- Maintain public allowlist for login, signup, webhooks, and health routes.

Current references:

- Investor Java: `UserController`, `JwtRequestFilter`, `JwtTokenUtil`, `CommonService`.
- Borrower Python: `Monexo_App.views.Register_api`, `login_api`, `rest_framework_simplejwt`.

Migration recommendation:

- Use mobile number as the common identity anchor where possible.
- Implement a Django `CustomerOwnershipPermission` equivalent to Java `CommonService.getAuthCustomerId()`.
- Keep OTP in a dedicated table with expiry and resend cooldown.

### User Identity

Responsibilities:

- Maintain borrower, investor, and partner identity mappings.
- Link mobile number, customer ID, Salesforce ID, device ID, and user type.
- Resolve customer IDs for a logged-in mobile number.

Current references:

- Investor Java: `USER_DETAILS`, `Customer_ids`, `jwt_user`, `LOGIN`.
- Borrower Python: `CustomerDetail`, `RegisteredDevice`, `UserOTP`.

### KYC

Responsibilities:

- PAN verification.
- Aadhaar/DigiLocker/VKYC flows.
- Face match and liveness checks.
- Store KYC artifacts and provider responses.

Current references:

- Investor Java: `PanController`, `AadharVerificationService`, `PanDetails`, `AadharVerificationDetails`.
- Borrower Python: `Documents`, `dataprovider` KYC models, `loan.VideoKycSession`.

### Bank Verification

Responsibilities:

- Store bank account details.
- Validate IFSC and account ownership.
- Maintain bank history.
- Support penny-drop and Cashfree verification.

Current references:

- Investor Java: `PennyDropController`, `CashfreeBankVerificationController`, `BankDetailsController`.
- Borrower Python: `BankAccountInformation`, `Bankaccounthistory`, `ConfigIfscCodes`.

### Transactions

Responsibilities:

- Create payment orders.
- Process payment callbacks.
- Record fund transfers and repayments.
- Maintain payment state and idempotency.

Current references:

- Investor Java: `CashFreeOrderController`, `WebHookController`, `OrderDetails`, `FundsTransfer`.
- Borrower Python: `loan_payment_ledger`, `payment.views`, `payment.tasks`.

### SIP and Mandates

Responsibilities:

- Create mandates.
- Validate VPA.
- Execute mandate debits.
- Cancel/revoke mandates.
- Send pre-debit notifications.
- Process LotusPay/NACH and IDFC UPI callbacks.

Current references:

- Investor Java: `SipController`, `MultipleSIPController`, `SipServiceImpl`.
- Borrower Python: `payment.views`, `payment.models`, `payment.tasks`, `integrations/idfc`, `integrations/lotuspay`.

### Notifications

Responsibilities:

- SMS OTP.
- Transactional email.
- Report emails.
- Error/server-down notifications.
- Engagement notifications through third-party platforms.

Current references:

- Investor Java: `EmailServiceImpl`, `NetCoreSMSClient`, mail templates.
- Borrower Python: `integrations/sms`, `integrations/email`, `Customer_Email_Handler`.

### Integrations

Responsibilities:

- Wrap external systems behind reusable clients.
- Provide real/mock modes for local development and tests.
- Centralize credentials, retries, logging, and error handling.

Recommended adapter groups:

- `salesforce`
- `cashfree`
- `idfc`
- `lotuspay`
- `karza`
- `tartan`
- `hyperverge`
- `sms`
- `email`
- `s3`
- `flyy`
- `appsflyer`
- `moengage`

Borrower Python already has a reusable adapter pattern under `integrations/`.

## Borrower-Side Modules

### Borrower Profile

Responsibilities:

- Store borrower personal details.
- Track device and app registration.
- Store employment, education, company, and address data.
- Show borrower home/profile state.

Current Python references:

- `Monexo_App.models.CustomerDetail`
- `Monexo_App.models.RegisteredDevice`
- `dataprovider.models.EmploymentDetails`
- `dataprovider.models.CustomerAddressInformation`
- `UserProfile.views`

### Loan Origination

Responsibilities:

- Capture borrower loan application.
- Run eligibility and duplicate checks.
- Generate offers.
- Accept final offer.
- Create loan contract and installment schedule.

Current Python references:

- `loan.models.LoanApplication`
- `loan.models.LoanContract`
- `loan.models.LoanInstallment`
- `loan.services.origination`
- `loan.services.duplicate_check`

### Borrower Repayments

Responsibilities:

- Track EMI amount, due date, delinquency, remaining principal, and fees.
- Execute UPI mandate payments.
- Record cleared/failed repayments.
- Close loan when obligations are met.

Current Python references:

- `loan.models.LoanPaymentLedger`
- `loan.services.payment_ledger`
- `loan.services.contract_status`
- `payment.tasks`

## Investor-Side Modules

### Investor Profile

Responsibilities:

- Store investor personal details.
- Manage partner/investor customer IDs.
- Maintain nominee, residence address, office address, cheque deposit, and authorized signatory data.

Current Java references:

- `UserController`
- `AddressController`
- `NomineeDetailsController`
- `ChequeDepositController`
- `UserDetails`
- `NomineeDetails`
- `ResidenceAddress`
- `OfficeAddress`

### Investments

Responsibilities:

- Fund loans through Cashfree.
- Save marketplace checkout.
- Manage auto-investment settings.
- Manage MIP settings and partner/cause mapping.

Current Java references:

- `SalesForceController`
- `AutoinvestmentController`
- `MipController`
- `CashFreeOrderController`
- `AutoInvestment`
- `Mip`
- `MipOption`
- `MipPartner`

### Portfolio

Responsibilities:

- Show investor portfolio.
- Show investment performance and risk.
- Track delinquency.
- Calculate amount details and redemption.

Current Java references:

- `SalesForceController`
- `StatementController`
- `BalanceTable`
- `PortfolioStatus`
- `RedemptionConditionTable`

### Statements and Reports

Responsibilities:

- Investor statement.
- Partner statement.
- Daily/monthly investor reports.
- SIP status reports.
- PAN verification reports.

Current Java references:

- `StatementController`
- `SchedularController`
- `SchedularService`
- `EmailServiceImpl`

## Operational Modules

### Reports

Responsibilities:

- Generate scheduled reports.
- Email reports to internal teams.
- Maintain API log summaries.
- Export or archive survey/quiz data.

### Schedulers

Responsibilities:

- Replace Java `@Scheduled` jobs with Celery beat or Django crontab.
- Run payment, SIP, report, backup, and engagement sync jobs.
- Add locking and audit logs for every scheduled task.

### Admin and Operations

Responsibilities:

- CSV imports.
- IFSC uploads.
- Data backfills.
- UAT cleanup helpers.
- Manual report triggers.
- Migration-only commands.

Migration recommendation:

- Move public ops APIs into Django management commands or protected admin endpoints.

## Suggested Django App Layout

| Django app | Owns |
|---|---|
| `accounts` | Authentication, OTP, JWT, customer ownership |
| `identity` | Customer ID mapping, borrower/investor/partner identity |
| `profiles` | Borrower and investor profile data |
| `kyc` | PAN, Aadhaar, DigiLocker, VKYC, provider responses |
| `banking` | IFSC, bank details, penny drop, bank history |
| `loans` | Borrower loan applications, contracts, installments |
| `marketplace` | Loan marketplace, funding, primary/secondary market |
| `investments` | Investor investments, auto-investment, MIP |
| `portfolio` | Investor portfolio, redemption, risk, balances |
| `payments` | Cashfree, payment links, webhooks, ledgers |
| `mandates` | SIP, NACH, UPI mandates, LotusPay, IDFC |
| `documents` | S3 files, contracts, reports, templates |
| `notifications` | SMS, email, engagement messages |
| `content` | App version, surveys, quiz, videos |
| `reports` | Investor reports, API logs, PAN reports |
| `operations` | Scheduled jobs, imports, backfills, admin-only tasks |
| `integrations` | External service clients and mock adapters |

## High-Level Flow

```mermaid
flowchart TD
    Borrower[Borrower] --> BorrowerOnboarding[Borrower onboarding]
    BorrowerOnboarding --> KYC[KYC]
    BorrowerOnboarding --> Banking[Bank verification]
    BorrowerOnboarding --> LoanOrigination[Loan origination]
    LoanOrigination --> Marketplace[Marketplace]
    Investor[Investor] --> InvestorOnboarding[Investor onboarding]
    InvestorOnboarding --> KYC
    InvestorOnboarding --> Banking
    Investor --> Investments[Investments]
    Investments --> Marketplace
    Marketplace --> Transactions[Transactions]
    Transactions --> Mandates[SIP and mandates]
    Transactions --> Portfolio[Portfolio]
    Portfolio --> Reports[Reports]
    SharedIntegrations[Integrations] --> KYC
    SharedIntegrations --> Banking
    SharedIntegrations --> Transactions
    SharedIntegrations --> Notifications[Notifications]
```

## Migration Notes

- Keep borrower and investor as separate product domains, but share core services wherever behavior is common.
- Do not force borrower tables to replace investor tables; many are conceptually similar but physically different.
- Reuse borrower Python integration patterns, especially real/mock adapters.
- Recreate investor-specific tables and routes from the Java backend for API compatibility.
- Put shared modules such as auth, KYC, banking, notifications, files, schedulers, and integrations behind reusable Django services.
