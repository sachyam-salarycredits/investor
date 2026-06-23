# API Testing Guide

Use **Postman** or **curl**. Ignore Swagger Petstore demo endpoints.

Base URL: `http://localhost:8080/api/v1`

---

## Public smoke tests (no JWT)

```http
GET /getAppVersion
GET /getAppVerPartner
GET /test-for-enc-dec
```

```bash
curl http://localhost:8080/api/v1/getAppVersion
```

Expected: JSON with `statusCode` and app version data — not 401 Whitelabel page.

---

## Registration flow (new user)

### 1. Validate PAN

```http
POST /pandetails
Content-Type: application/json

{
  "pan": "YOUR_PAN",
  "dob": "15-01-1990"
}
```

- DOB: **`dd-MM-yyyy`** only (e.g. `22-06-1995`)
- Must match government PAN records

### 2. Send signup OTP

```http
POST /signup/sendOtp
Content-Type: application/json

{
  "pan": "YOUR_PAN",
  "fullName": "Test User",
  "email": "you@example.com",
  "phoneNo": "9876543210",
  "aadharNumber": "123456789012",
  "gender": "M"
}
```

Partner: add `"userType": "p"`.

Find OTP in email or MySQL: `SELECT otp FROM pan_details WHERE pan = 'YOUR_PAN';`

### 3. Verify signup OTP

```http
POST /signup/verifyOtp
Content-Type: application/json

{
  "otp": "123456",
  "pan": "YOUR_PAN",
  "email": "you@example.com",
  "phone": "9876543210",
  "aadharNumber": "123456789012",
  "userType": "I"
}
```

Save **JWT** and **customerId** from response.

---

## Login flow (existing user)

```http
POST /login/sendOtp
{ "phoneNo": "9876543210" }
```

```http
POST /login/verifyOtp
{
  "mobileNumber": "9876543210",
  "otp": "123456"
}
```

---

## Protected API template

```http
GET /getuserDetails?customerId=CID123
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
```

---

## API checklist by domain

### Auth & user (`UserController`)

| Method | Path | Auth | DTO / params |
|--------|------|------|--------------|
| POST | `/signup/sendOtp` | Public | `SignUpRequest` |
| POST | `/signup/verifyOtp` | Public | `CustomerIdRequest` |
| POST | `/login/sendOtp` | Public | `LoginRequest` |
| POST | `/login/verifyOtp` | Public | `VerifyLoginOTPRequest` |
| GET | `/listOfCustomer` | JWT | `phoneNumber` |
| GET | `/listOfPartnerCustomer` | JWT | `phoneNumber` |
| GET | `/getuserDetails` | JWT | `customerId` |
| POST | `/updateProfile` | JWT | `UpdateRequest` |
| POST | `/partnerClient` | JWT | `PartnerClientRequest` |
| POST | `/dashboardSummary` | JWT | `PartnerClientRequest` |

### PAN & KYC (`PanController`)

| Method | Path | Auth | DTO |
|--------|------|------|-----|
| POST | `/pandetails` | Public | `ValidatePanRequest` |
| POST | `/karzaPandetails` | JWT | — |
| POST | `/aadharupload` | JWT | multipart |

### Marketplace (`SalesForceController`)

| Method | Path | Auth |
|--------|------|------|
| GET | `/getAmountDetails` | JWT |
| GET | `/getprimeryMarketLoans` | JWT |
| GET | `/getPrimaryMarketLoanDetail` | JWT |
| POST | `/saveMarketLoanCheckOut` | JWT |
| GET | `/getSecondaryMarketList` | JWT |
| POST | `/secondaryMarketLoanCheckOut` | JWT |
| GET | `/getStatement` | JWT |

### Payments (`CashFreeOrderController`, `WebHookController`)

| Method | Path | Auth |
|--------|------|------|
| POST | `/cashfreeOrderCreate` | JWT |
| POST | `/webhookendpoint3` | Public (webhook) |
| POST | `/partnerClientOrderCreate` | JWT |

### SIP (`SipController`, `MultipleSIPController`)

| Method | Path | Auth |
|--------|------|------|
| POST | `/createSip` | JWT |
| POST | `/sipTongle` | JWT |
| POST | `/multipleSipType` | Public (dev/uat) |
| POST | `/saveSipDataFromLotasPay` | Public (webhook) |

### Status (`StatusCheckController`)

| Method | Path | Auth |
|--------|------|------|
| GET | `/checkstatus` | JWT |
| GET | `/v2/checkstatus` | JWT |

---

## Suggested test order

1. `GET /getAppVersion` — server up
2. `POST /pandetails` — PAN in DB
3. `POST /signup/sendOtp` + `/signup/verifyOtp` — JWT
4. `GET /checkstatus?customerId=` — onboarding state
5. `GET /getAmountDetails?customerId=` — Salesforce marketplace (needs SF access)
6. Partner: login with `userType: "p"` → `/dashboardSummary`

---

## Response format

Most APIs return `ResponsePacket`:

```json
{
  "statusCode": "200",
  "message": "Success",
  "data": { ... },
  "sfLogs": null
}
```

Common status codes: `200` success, `204` business failure, `400` validation, `401` unauthorized.
