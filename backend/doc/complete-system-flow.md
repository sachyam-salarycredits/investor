# Complete Monexo / Zap Money System Flow

## The Ecosystem -- 6 Apps, 3 Layers

The platform is a **P2P (peer-to-peer) lending marketplace** where borrowers apply for loans and investors fund those loans. There are 6 apps and 3 external systems:

### Apps

| App | Stack | Who uses it |
|-----|-------|-------------|
| **Zap Money Mobile App** (`zap-money-frontend`) | React Native | Borrowers apply for loans, complete KYC, accept offers, set up mandates, and track EMI |
| **Zap Money Backend** (`zap-money-backend`) | Django | Powers the borrower mobile app, runs credit decisions, executes EMI collection |
| **LOS Portal** (`los-frontend` + `los-backend`) | React + Django | Internal staff (telecallers, approvers, admins, collection agents) review and approve loans |
| **Investor Mobile App** (`investor-mobile-app-frontend`) | Flutter | Investors browse loans on marketplace, fund loans, manage SIP/auto-invest, redeem |
| **Investor/Partner Middleware** (`investor-partner-middleware`) | Spring Boot Java | Backend for investor + partner apps, proxies to Salesforce for marketplace operations |
| **Signup Frontend** (`signup-frontend`) | React Native | Borrower onboarding/signup flow |

### External Systems

- **Salesforce (Genesis CLM + CRM)** -- System of record for loan contracts, marketplace funding, investor accounts, P2P matching
- **Shared MySQL (Monexo_db_2)** -- Shared database between Zap Money backend and LOS backend
- **Payment providers** -- IDFC (UPI mandates), LotusPay (eNACH), CashFree (investor deposits), Setu (payment links)

---

## The Three-Layer Architecture

```
Layer 0: Mobile Apps (Borrower Zap App + Investor App + Partner App)
    |
    v
Layer 1: Backend APIs (Zap Money Django + Investor Middleware Java)
    |
    v
Layer 2: Shared MySQL (customer data, loan tables, ops pipeline)
    |
    v
Layer 3: Salesforce (loan contracts, marketplace P2P funding, investor accounts)
```

The **LOS backend** sits alongside Layer 2, reading shared MySQL and Salesforce, but writing only to its own ops tables (`CustomerReport`, `Questionnaire`, `Approvals`).

---

## Role of Each App

### 1. Zap Money (Borrower App + Backend)

**Role:** The entire borrower journey from signup to loan closure.

The borrower app handles: registration, OTP login, profile creation, address/employment, KYC (PAN, Aadhaar, VKYC), bank verification (Finbit), credit bureau pull (Equifax), automated credit decision, offer selection, mandate setup (eNACH/UPI), and EMI repayment tracking.

The backend also pushes all data to Salesforce asynchronously (via daemon threads) -- so Salesforce stays the "official loan file" while MySQL is the "working copy."

### 2. LOS (Internal Staff Portal)

**Role:** Internal operations -- the staff cannot create borrowers; they can only **view, review, and act on** borrower data.

- **Telecallers** (group_id=1): Call customers in Work-In-Progress or Referred queue, fill questionnaires
- **Approvers** (group_id=4): Review credit parameters, bureau, Finbit, KYC, documents, then approve or reject
- **Admins** (group_id=3): Full dashboard visibility, sync operations, collections
- **Managers** (group_id=5): MIS reports, oversight
- **Collection agents**: Monitor bounced mandates, make collection calls for overdue EMIs
- **Partner-agent ops** (group_id=6): Approve/reject ZAP field agents

The LOS pipeline status (`CustomerReport.status`) flows as:
`Work In Progress` -> `REFERRED` -> `APPROVED` -> `PENDING DISBURSED` -> `DISBURSED`

### 3. Investor Mobile App

**Role:** Investors (lenders) browse available loans and fund them.

Investor journey:

1. Register/login (PAN, Aadhaar, bank verification, penny drop)
2. Add funds to wallet (via CashFree payment gateway)
3. Browse **Primary Marketplace** -- see available borrower loans with risk ratings
4. **Manually fund a loan** (`saveMarketLoanCheckOut`) or set up **Auto-Invest** (split across conservative/moderate/high risk buckets)
5. Set up **SIP** (Systematic Investment Plan) for recurring investments via LotusPay e-mandate
6. Set up **MIP** (Monthly Investment Plan) with optional partner/cause donation
7. Track portfolio, returns, and statements
8. **Redeem** investments from Secondary Marketplace or **Withdraw** funds

### 4. Investor/Partner Middleware

**Role:** Java Spring Boot backend serving both the investor app and the partner app. It does NOT hold loan data itself -- it **proxies everything to Salesforce** via Apex REST endpoints.

Key operations it proxies:

- `getprimeryMarketLoans` -- fetch available loans from SF marketplace
- `saveMarketLoanCheckOut` -- investor funds a loan
- `getSecondaryMarketList` -- browse secondary market
- `getRedimptionLoanAmount` / `getRedimptionLoanUpdated` -- redeem investments
- `pushFunds` -- deposit money via CashFree
- `saveandModifyAutoInvestments` -- configure auto-invest percentages
- `createSip` -- set up SIP mandate

### 5. Partner App (shares middleware with Investor)

**Role:** There are **two types of partners**:

**Type A -- Referral Partners** (use the partner app via investor-partner-middleware with `userType=P`):

- Refer borrowers and track their referrals (`listOfPartnerCustomer`)
- View dashboard summary and business growth metrics
- Earn referral income
- The partner app shares the same middleware but with a different user type flag

**Type B -- ZAP Field Agents** (managed via LOS):

- Field agents who help borrowers onboard
- Onboarded through LOS by partner-agent ops (group_id=6)
- Models: `Agent_onboard`, `Partner_vendor`
- Their `partner_id` gets linked to borrower loan applications

---

## The Complete Loan Lifecycle (Borrower + Investor + LOS)

### Phase 1: Borrower Application (Zap Money App)

```
Borrower registers -> OTP login -> Profile created -> KYC completed ->
Bank verified (Finbit) -> Bureau pulled (Equifax) -> Credit Decision ->
Offer generated (APP/REF) -> Customer selects offer -> Loan file created
```

At `StoreFinalOfferSelection`, the backend creates:

- `loan_application` (MySQL)
- `loan_contract` (MySQL)
- `marketplace_application` with **stage = "Funding"** (MySQL)
- `genesis__Applications__c` in Salesforce
- CL contract via `loanApplicationService` Apex call

### Phase 2: Mandate Setup (Borrower App)

The borrower sets up a repayment mandate (eNACH via LotusPay or UPI via IDFC). This is how EMIs will be auto-debited later.

### Phase 3: LOS Review and Approval

Meanwhile, the LOS cron detects the customer (sees `equifax_completed`) and creates a `CustomerReport` entry:

```
CustomerReport.status = "Work In Progress"
    -> Telecaller calls, fills questionnaire
    -> Status becomes "REFERRED" (if evaluations pass)
    -> Approver reviews bureau, Finbit, KYC, documents
    -> Approver clicks Approve -> Status = "APPROVED"
```

### Phase 4: PENDING DISBURSED -- The Critical Bridge

After the loan is approved:

1. The `marketplace_application.stage` stays at **"Funding"**
2. The LOS cron reads this and sets `CustomerReport.status = "PENDING DISBURSED"`
3. The loan now appears in the **"Pending Disbursal"** tab on the LOS dashboard

**What "Pending Disbursed" actually means:** The loan has been approved internally, but it has NOT been disbursed to the borrower yet. It is waiting for **investor funding** on the Salesforce marketplace.

### Phase 5: Investor Funding -- How Investors Enter the Picture

The loan sits on the **Salesforce P2P Marketplace** as a `peer__Loan_Application__c` record with `stage = Funding`.

**On the investor side:**

1. The investor opens their app and sees available loans in the **Primary Marketplace**
2. The middleware calls SF `primeryMarketLoans` to get the list of loans waiting for funding
3. Investors can fund loans in two ways:
   - **Manual funding**: Browse loans, pick one, specify amount -> `saveMarketLoanCheckOut` -> SF records the partial/full funding
   - **Auto-invest**: System automatically allocates investor's money across risk buckets (conservative/moderate/high) -> SF matches to loans
4. As investors fund, `peer__Loan_Application__c.percent_funded` increases
5. A single loan may be funded by **multiple investors** (this is P2P lending)

The matching/allocation engine lives entirely in **Salesforce Apex** -- not in Django or Spring Boot. The middleware is just a pass-through.

### Phase 6: Disbursement

Once the loan is **fully funded** (100% funded by investors):

1. Salesforce marks `peer__Loan_Application__c.stage = "Funded"` and sets the `disbursal_date`
2. The actual **money transfer** to the borrower's bank account happens (the exact disbursement mechanism is managed by the Salesforce/ops side)
3. The LOS cron picks up this change:
   - Reads `marketplace_application.disbursal_date` (MySQL) or SF `peer__Loan_Application__c` stage
   - Updates `CustomerReport.status = "DISBURSED"`
4. The `marketplace_application.stage` becomes **"Disbursed"**
5. `LoanContract.loan_status` becomes **"Active - Good Standing"**
6. The borrower sees the loan as active on their home screen

| MySQL signal | LOS status |
|---|---|
| `marketplace_application.stage = Funding` | `PENDING DISBURSED` |
| `marketplace_application.disbursal_date` is set | `DISBURSED` |

### Phase 7: EMI Servicing (Post-Disbursement)

After disbursement, the EMI collection cycle begins:

1. A scheduled cron job (`payment/tasks.py`) runs periodically
2. It checks active contracts with upcoming EMI due dates
3. For each due EMI, it reads contract details from `ClContractStatus` (Salesforce Apex)
4. It executes the UPI/eNACH mandate debit via IDFC/LotusPay
5. Payment provider sends callback -> recorded in `LoanPaymentLedger`
6. Successful payment: `LoanInstallment.status = "paid"`, cleared payment posted to SF via `LtpTransaction`
7. Failed payment: goes to collections queue in LOS; collection agents make calls

**Where investor returns come from:** When borrowers pay EMIs, the interest portion flows back to investors. This is managed on the Salesforce/marketplace side -- investors see returns in their portfolio, statements, and can redeem.

### Phase 8: Loan Closure

When all EMIs are paid:

- `LoanContract.loan_status = "Closed - Obligations met"`
- `MarketplaceApplication.stage = "Closed"`
- Investor's principal is returned (available for withdrawal or reinvestment)
- Borrower may become eligible for **top-up** or **reapply**

---

## The Complete Picture -- How All Apps Connect

```mermaid
flowchart TB
    subgraph borrowerSide [Borrower Side]
        zapApp[Zap Money Mobile App]
        zapBE[Zap Money Backend - Django]
    end

    subgraph investorSide [Investor Side]
        invApp[Investor Mobile App - Flutter]
        partnerApp[Partner App]
        invMW[Investor Partner Middleware - Spring Boot]
    end

    subgraph internalOps [Internal Operations]
        losFE[LOS Frontend - React]
        losBE[LOS Backend - Django]
    end

    subgraph dataLayer [Data Layer]
        mysql[(Shared MySQL)]
        sf[(Salesforce CRM + Marketplace)]
    end

    zapApp -->|REST API| zapBE
    zapBE -->|writes customer and loan data| mysql
    zapBE -->|pushes loan apps, mandates, payments| sf

    invApp -->|REST API| invMW
    partnerApp -->|REST API| invMW
    invMW -->|proxies marketplace ops| sf

    losFE -->|REST API| losBE
    losBE -->|reads customer data, writes ops tables| mysql
    losBE -->|reads loan stage and disbursement| sf

    sf -->|marketplace funding connects| investorSide
    sf -->|loan file and disbursement| borrowerSide
```

---

## Summary: The Money Flow

1. **Investors deposit money** into the platform via CashFree (through investor app)
2. **Borrowers apply** for loans (through Zap Money app)
3. **Automated + human review** happens (Zap backend + LOS portal)
4. Approved loans go to **"Funding"** stage on Salesforce marketplace
5. **Investors fund loans** (manually or via auto-invest) through the marketplace
6. Once fully funded, **money is disbursed** to borrower's bank account
7. Borrower **repays EMIs** via auto-debit mandates (UPI/eNACH)
8. EMI payments (principal + interest) **flow back to investors** as returns
9. When all EMIs paid, **loan closes** -- investor gets full returns, borrower can reapply

**The critical insight:** Salesforce is the marketplace engine that connects borrowers to investors. The Zap Money backend handles the borrower side (application, mandates, EMI execution). The investor middleware handles the investor side (deposits, marketplace browsing, funding). The LOS handles internal ops (review, approve, collections). They all converge on Salesforce + shared MySQL.
