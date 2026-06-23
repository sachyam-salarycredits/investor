---
name: Flutter Project Flow Guide
overview: "A backend-developer-friendly walkthrough of the Monexo investor app: how the Flutter frontend is structured, how it talks to your API, and how users move through auth → onboarding → home/marketplace."
todos:
  - id: explore-provider
    content: Read app_state_provider.dart and trace 2-3 flows you will work on (auth, onboarding, or marketplace)
    status: pending
  - id: map-endpoints
    content: Cross-reference APIUrls in api_constant.dart with your Django backend modules in backend/doc/DJANGO_MIGRATION_STATUS.md
    status: pending
  - id: run-locally
    content: Set devBaseUrl to local Django, run flutter run, and test one API flow end-to-end
    status: pending
isProject: false
---

# Monexo Investor App — Project Flow for Backend Developers

## What This Project Is

This is a **monorepo** with two main parts:

| Folder | Tech | Role |
|--------|------|------|
| [`frontend/`](frontend/) | Flutter (Dart) | Mobile (Android/iOS) + Web client for **Monexo** — a P2P lending / investor platform |
| [`backend/`](backend/) | Django (migrating from Java Spring Boot) | REST API at `/api/v1/` — your domain |

The Flutter app is the **client**. As a backend dev, you already know 80% of the system — the app is essentially a mobile SPA that calls your REST endpoints.

---

## Flutter Concepts Mapped to Backend Terms

| Flutter term | Backend analogy |
|--------------|-----------------|
| **Screen** | A page/route (like a React page or a view in MVC) |
| **Widget** | UI component (button, form, chart) |
| **Provider** (`AppStateProvider`) | Global service layer + in-memory session store (like a singleton service class) |
| **Model** (`fromJson` / `toJson`) | DTO / response mapping class |
| **go_router** | URL router (like Express/React Router) |
| **SharedPreferences** | Local key-value store (like browser localStorage) |
| **APICalling** | HTTP client wrapper (like Axios/fetch utility) |

---

## High-Level Architecture

```mermaid
flowchart LR
    subgraph client [Flutter Frontend]
        Screen[Screen / UI]
        Provider[AppStateProvider]
        HTTP[APICalling singleton]
        Prefs[SharedPreferences]
    end
    subgraph server [Backend]
        API["/api/v1/* REST API"]
    end
    Screen -->|"context.read()"| Provider
    Provider --> HTTP
    Provider --> Prefs
    HTTP -->|"Bearer JWT"| API
    API -->|"JSON envelope"| HTTP
    HTTP --> Provider
    Provider -->|"notifyListeners()"| Screen
```

**Request path:** Screen → `AppStateProvider.method()` → `APICalling.postRequest/getRequest()` → your API

**Response path:** JSON → parse `statusCode` + `data` → `Model.fromJson()` → store in provider → UI rebuilds

---

## App Boot Sequence

Entry point: [`frontend/lib/main.dart`](frontend/lib/main.dart)

1. `main()` initializes Flutter bindings, notifications, SSL overrides
2. `MyApp` creates:
   - **`AppStateProvider`** — global state + all API calls (~2200 lines)
   - **`AppRouter`** — navigation config
3. App wrapped in `ChangeNotifierProvider` (Provider pattern)
4. `MaterialApp.router` uses **go_router** for URL-based navigation
5. First route: **`/` → SplashScreen**

Splash screen restores session from `SharedPreferences` (`token`, `customerId`, `isLoggedIn`), initializes Firebase, then routes to login or home.

---

## Folder Structure (What to Open When)

```
frontend/lib/
├── main.dart                    # App entry
├── modules/                     # Feature screens (grouped by domain)
│   ├── authentication/          # Login, OTP, PAN, registration
│   ├── bankDetails/             # Bank account + penny drop
│   ├── onboardingSteps/         # KYC, nominee, SIP, fund transfer
│   ├── home/                    # Dashboard, portfolio
│   ├── marketplace/             # Loan investing, redemption, withdraw
│   └── profile/                 # User profile, settings
├── providers/
│   └── app_state_provider.dart  # *** START HERE for API logic ***
├── supporting_file/
│   └── api_calling.dart         # HTTP client (auth headers, 401, session)
├── routes_management/
│   ├── app_router.dart          # Post-login routing by userStage
│   └── routes_list.dart         # Route name constants
├── utils/
│   ├── api_constant.dart        # All endpoint URLs + request param names
│   └── constants.dart           # Environment switch (Dev/QA/Prod)
└── widgets/                     # Shared UI components
```

**Rule of thumb:** To find where an API is called, search `api_constant.dart` for the endpoint path, then find usages in `app_state_provider.dart`.

---

## API Contract (Critical for Backend Devs)

### Base URL

Configured in [`frontend/lib/utils/constants.dart`](frontend/lib/utils/constants.dart):

```dart
static const environment = Environments.Dev;  // Dev | QA | PROD
```

URLs in [`frontend/lib/utils/api_constant.dart`](frontend/lib/utils/api_constant.dart):
- **Dev:** `https://seclusion-repeater-habitual.ngrok-free.dev/api/v1/`
- **QA:** `https://uat-lender.monexo.co:8080/monexo-service-v1/`
- **Prod:** `https://investor.monexo.co/monexo-service-v1/`

Your Django backend also uses `/api/v1` (see [`backend/doc/DJANGO_MIGRATION_STATUS.md`](backend/doc/DJANGO_MIGRATION_STATUS.md)).

### Response Envelope

The client expects **every** response in this shape:

```json
{
  "statusCode": "200",
  "data": { ... },
  "message": "optional"
}
```

- `statusCode == "200"` → success (even if HTTP status is 200)
- Anything else → shown as error toast/alert
- HTTP `401` → session expired → redirect to landing

### Auth

- Header: `Authorization: Bearer <token>`
- Token stored in `AppStateProvider.token` after OTP verify
- 24-hour client-side session via `refresh_stamp` in SharedPreferences
- Biometric login uses `autoLoginByUser` with encoded CID (no Bearer)

### Encrypted `data` (some endpoints)

Marketplace and `v2/checkstatus` return obfuscated base64 in `data`: strip 10 chars from start and end, then base64-decode. Logic in `AppStateProvider.decryptedData()`.

---

## User Journey (End-to-End Flow)

```mermaid
flowchart TD
    Splash["/ Splash"] --> PlatformCheck{Platform?}
    PlatformCheck -->|Mobile first time| Onboarding[Onboarding carousel]
    PlatformCheck -->|Mobile returning| Login[Login OTP]
    PlatformCheck -->|Web| Landing[Landing + biometric]
    Onboarding --> Login
    Login --> OTPVerify[Verify OTP]
    OTPVerify --> UserStage{userStage from API}
    UserStage -->|1| Landing
    UserStage -->|2 or 3| FirstDeposit[First Deposit]
    UserStage -->|4| Home[Home Dashboard]
    Landing --> PAN[PAN verification]
    PAN --> PersonalDetails[Registration form]
    PersonalDetails --> SignupOTP[Signup OTP]
    SignupOTP --> OnboardingSteps[Onboarding checklist]
    OnboardingSteps --> Bank[Bank details + penny drop]
    Bank --> FundTransfer[Fund transfer / Cashfree]
    FundTransfer --> KYCExtras[SIP / MIP / Nominee / Aadhaar]
    KYCExtras --> Home
    Home --> Marketplace[Marketplace]
    Home --> Portfolio[Portfolio analysis]
    Home --> Profile[Profile / Settings]
```

### Key routing gate: `userStage`

After login, [`app_router.dart`](frontend/lib/routes_management/app_router.dart) reads `userDetails.userStage` from `GET getuserDetails`:

| `userStage` | Meaning | Next screen |
|-------------|---------|-------------|
| `1` | Not fully registered | Landing / onboarding entry |
| `2` | Registered, needs first deposit (from OTP) | First Deposit |
| `3` | Registered, needs first deposit (returning) | First Deposit |
| `4` | Fully onboarded | Home |

### Onboarding checklist: `v2/checkstatus`

`GET v2/checkstatus?customerId=` returns flags (`"0"` / `"1"`) for: `kyc`, `mip`, `authorizedSignatory`, `nominee`, `fundTransfer`, `sip`, `autoInvestment`. The "What's Next" screen uses this to show which steps remain.

---

## API Domains and Where They Live

All endpoint constants: [`frontend/lib/utils/api_constant.dart`](frontend/lib/utils/api_constant.dart)  
Backend Django modules: [`backend/doc/DJANGO_MIGRATION_STATUS.md`](backend/doc/DJANGO_MIGRATION_STATUS.md)

| Domain | Key Flutter screens | Backend endpoints (examples) |
|--------|--------------------|-----------------------------|
| **Auth** | `login_screen`, `otp_varification` | `login/sendOtp`, `login/verifyOtp`, `signup/*`, `autoLoginByUser` |
| **KYC** | `pan_varification`, `aadhaar_verification` | `pandetails`, `aadharupload`, `gethyperverse` |
| **Bank** | `bank_details`, `penny_drop_screen` | `getBankDetails`, `saveBankDetails`, `validateAccount` |
| **Onboarding** | `whats_next_screen`, `sip_screen`, `mip_set_up` | `v2/checkstatus`, `createSip`, `saveMipDetails`, `savenomineeDetails` |
| **Payments** | `fund_transfer_screen`, `first_deposit_screen` | `getCashFreeToken`, `cashfreeOrderCreate`, `getOrderStatusByOrderId` |
| **Marketplace** | `new_market_place_screen` | `v2/getprimeryMarketLoans`, `saveMarketLoanCheckOut`, `v2/getSecondaryMarketList` |
| **Portfolio** | `home_screen`, `portfolio_analysis_screen` | `getPortfolioDetails`, `portfolioRiskDetails` |
| **Profile** | `profile_detail_screen` | `getuserDetails`, `updateProfile`, `updateResidentAddress` |

---

## How a Typical API Call Works (Example: PAN lookup)

1. User enters PAN + DOB on `pan_varification.dart`
2. Screen calls `context.read<AppStateProvider>().getPanDetails(pan, dob)`
3. Provider in [`app_state_provider.dart`](frontend/lib/providers/app_state_provider.dart) calls:
   ```dart
   apiCalling.postRequest(url: APIUrls.panDetails, body: {...}, addToken: false)
   ```
4. [`api_calling.dart`](frontend/lib/supporting_file/api_calling.dart) checks connectivity, adds headers, sends HTTP POST
5. Response parsed: `response["statusCode"] == "200"` → `PanDetails.fromJson(response["data"])`
6. Model defined in [`modules/authentication/models/pan_details.dart`](frontend/lib/modules/authentication/models/pan_details.dart)
7. Provider stores result, calls `notifyListeners()` → screen rebuilds with pre-filled name/email

---

## State Management (No Bloc/Riverpod)

Single provider pattern:
- **One** `AppStateProvider` holds: `token`, `customerId`, `userDetails`, marketplace data, portfolio, etc.
- UI reads: `context.read<AppStateProvider>()` (one-time) or `Provider.of<AppStateProvider>(context)` (reactive)
- After data changes: `notifyListeners()` triggers UI rebuild

There is no dependency injection framework — `APICalling` is a manual singleton created inside the provider.

---

## Third-Party Integrations (Not Your Backend)

| Service | File | Used for |
|---------|------|----------|
| Cashfree | `supporting_file/cashfree_api.dart` | Payments |
| HyperVerge | `supporting_file/hyperverge_api.dart` | Aadhaar OCR + face match |
| Flyy | `supporting_file/fly_sdk.dart` | Referrals (mobile only) |
| AppsFlyer | `supporting_file/appsFlyerSdk.dart` | Attribution |
| Firebase | splash init | Push notifications, Crashlytics |

Your backend issues tokens for some of these (`getCashFreeToken`, `gethyperverse`).

---

## Practical Tips for Working on This Codebase

1. **Find any API call:** Search `APIUrls.` in `app_state_provider.dart` or grep the endpoint path (e.g. `pandetails`)
2. **Change environment:** Edit `Constants.environment` in `constants.dart`, rebuild app
3. **Add a new endpoint:** Add URL to `api_constant.dart` → add method in `app_state_provider.dart` → call from screen
4. **Understand routing:** Check `routes_list.dart` for route names, `app_router.dart` for screen mapping
5. **Models:** Each feature has `models/` folder with manual `fromJson` — mirror your API response shape exactly
6. **Backend parity:** Django migration tracker at [`backend/doc/DJANGO_MIGRATION_STATUS.md`](backend/doc/DJANGO_MIGRATION_STATUS.md) lists which endpoints are done

---

## Running the App (When You're Ready)

```bash
cd frontend
flutter pub get
flutter run          # mobile emulator/device
flutter run -d chrome  # web
```

Point Dev environment to your local Django: change `devBaseUrl` in `api_constant.dart` to `http://localhost:8000/api/v1/` (or your ngrok URL).

---

## What You Likely Care About Most

As a backend developer joining this project:

- **`userStage`** drives post-login navigation — your `getuserDetails` response controls where users land
- **`v2/checkstatus`** drives the onboarding checklist UI
- **Response envelope** (`statusCode` + `data`) is non-negotiable — the client won't parse responses otherwise
- **Some `data` fields are obfuscated** — marketplace and status endpoints use base64 padding
- **All business API logic is centralized** in one large file: `app_state_provider.dart` — treat it like your API client SDK
