# Business Flows

Base URL: `http://localhost:8080/api/v1`

Study and test flows in this order.

---

## 1. Registration (new user)

Registration is **not** just phone + password. PAN must be validated first.

### Step A — Validate PAN

```http
POST /pandetails
```

Body (`ValidatePanRequest`):

```json
{
  "pan": "ABCPK1234D",
  "dob": "15-01-1990"
}
```

**DOB format:** `dd-MM-yyyy` or `dd/MM/yyyy` (must match PAN records via Tartan API).

Saves row in `pan_details` table.

### Step B — Send signup OTP

```http
POST /signup/sendOtp
```

Body (`SignUpRequest`):

```json
{
  "pan": "ABCPK1234D",
  "fullName": "Test User",
  "email": "test@example.com",
  "phoneNo": "9876543210",
  "aadharNumber": "123456789012",
  "gender": "M"
}
```

Partner: add `"userType": "p"`.

Requires PAN already in DB. Sends SMS + email OTP.

### Step C — Verify signup OTP

```http
POST /signup/verifyOtp
```

Body (`CustomerIdRequest`):

```json
{
  "otp": "123456",
  "pan": "ABCPK1234D",
  "email": "test@example.com",
  "phone": "9876543210",
  "aadharNumber": "123456789012",
  "userType": "I"
}
```

Creates customer in **Salesforce**, saves `UserDetails` locally, returns **JWT** + **customerId**.

---

## 2. Login (existing user)

```http
POST /login/sendOtp
{ "phoneNo": "9876543210" }
```

Partner login:

```json
{ "phoneNo": "9876543210", "userType": "p" }
```

```http
POST /login/verifyOtp
{
  "mobileNumber": "9876543210",
  "otp": "123456"
}
```

Returns JWT. Use in header: `Authorization: Bearer <token>`.

---

## 3. Investor onboarding (after login)

| Step | API | Notes |
|------|-----|-------|
| Status | `GET /checkstatus?customerId=` | Onboarding screen state |
| Profile | `GET /getuserDetails?customerId=` | JWT required |
| Bank | `POST /getBankDetails`, `/saveBankDetails` | |
| Penny drop | `POST /validateAccount` | IDFC / Cashfree |
| Address | `POST /updateResidentAddress`, `/updateOfficeAddress` | |
| Nominee | Nominee controller endpoints | |
| KYC | Aadhaar upload, HyperVerge token | |

---

## 4. Funding & payments

| Step | API |
|------|-----|
| Create order | `POST /cashfreeOrderCreate` |
| Webhook | `POST /webhookendpoint3` or `/v2/webhookendpoint3` |
| First fund check | `GET /getFirstFundTransfer` |
| Withdrawal | `POST /withdrawal` |

---

## 5. Marketplace (investor)

All require JWT + valid `customerId`. Implemented in `SalesForceController`.

| Step | API |
|------|-----|
| Balance / amounts | `GET /getAmountDetails?customerId=` |
| Primary market list | `GET /getprimeryMarketLoans?customerId=&pageNo=` |
| Loan detail | `GET /getPrimaryMarketLoanDetail` |
| Checkout | `POST /saveMarketLoanCheckOut` |
| Secondary market | `GET /getSecondaryMarketList` |
| Secondary checkout | `POST /secondaryMarketLoanCheckOut` |
| Redemption | `GET /getRedimptionLoanAmount`, `POST /getRedimptionLoanUpdated` |
| Statement | `GET /getStatement?customerId=` |

---

## 6. Partner flows

Use `userType: "p"` at login/signup.

| Step | API |
|------|-----|
| Partner customers | `GET /listOfPartnerCustomer?phoneNumber=` |
| Referral clients | `POST /partnerClient` |
| Dashboard | `POST /dashboardSummary` |
| Growth metrics | `POST /businessIncrease` |
| Statement | `GET /getPartnerStatement?customerId=` |
| Client payment link | `POST /partnerClientOrderCreate` |

---

## 7. SIP / recurring investment

| Step | API |
|------|-----|
| Create SIP | `POST /createSip`, `/v2/createSip` |
| Toggle SIP | `POST /sipTongle`, `/v2/sipToggle` |
| Multiple SIP | `POST /multipleSipType`, `/getListofSipData` |
| LotusPay webhook | `POST /saveSipDataFromLotasPay` |
| Auto-invest | `POST /saveandModifyAutoInvestments` |

---

## Flow diagram (high level)

```
PAN validate (/pandetails)
    → Signup OTP (/signup/sendOtp → /signup/verifyOtp) → JWT
    → KYC + Bank + Address
    → Fund account (Cashfree)
    → Invest (Marketplace / SIP)
```

For returning users, replace signup with **login OTP** flow.
