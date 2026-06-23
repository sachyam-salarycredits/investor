---
name: Complete Auth and KYC Migration
overview: Implement all remaining Authentication/User Lifecycle and Onboarding/KYC endpoints in the Django investor app to achieve full parity with the Java Spring Boot project.
todos:
  - id: auth-models
    content: Add missing fields to UserDetail model (os_type, appsflyer_id, agent_code, refer_code) and new models (LocationData, DeeplinkTable, AppRating)
    status: completed
  - id: auth-serializers
    content: Add 7 new request serializers for remaining auth endpoints
    status: completed
  - id: auth-constants
    content: Add ~12 new constants matching Java MonexoConstant
    status: completed
  - id: auth-services
    content: Implement 11 new service methods in user_details_service.py + email_service stub
    status: completed
  - id: auth-views-urls
    content: Add 13 new view functions and URL paths for auth/user lifecycle endpoints
    status: completed
  - id: kyc-app-setup
    content: Create kyc Django app with models (AadharVerificationDetails), apps.py, register in settings
    status: completed
  - id: kyc-integrations
    content: Create karza_client, s3_service, hyperverge_client with mock modes
    status: completed
  - id: kyc-services-views
    content: Implement 5 KYC service methods and 5 view functions with URL routing
    status: completed
  - id: onboarding-status
    content: Implement statusCheck, statusCheckV2, videoStatus with status_check_service.py and Base64 crypto utility
    status: completed
  - id: onboarding-models
    content: Add read-only models for status checks (AutoInvestment, FundsTransfer, FileUpload, SipToggle, ChequeDeposit, update StatusTable)
    status: completed
  - id: config-env
    content: Update settings.py with Karza/S3/Nominatim/HyperVerge env vars, update .env.example
    status: completed
isProject: false
---

# Complete Authentication, User Lifecycle, and Onboarding/KYC Migration

## Current State

The Django `investor/` app has 14 of 27 auth endpoints and 1 of 6 KYC endpoints implemented. Core JWT auth, OTP login/signup, customer ownership, and PAN verification (Tartan) are done.

## Architecture

All new code follows the existing pattern in `investor/`:

- Views in `accounts/views.py` or new app views
- Services in `accounts/services/` or new app services
- Models in `profiles/models.py` or new app models (all `managed=False` sharing MySQL with Java)
- Serializers for request validation
- Constants in `accounts/constants.py`

---

## Part 1: Authentication and User Lifecycle (13 remaining endpoints)

### 1.1 New models needed in `investor/profiles/models.py`

Add `managed=False` models for tables the new endpoints need:

- `LocationData` (table: `location_data`) - fields: `customerId` (PK), `lat`, `lng`, `address`, `city`, `pincode`, `date`, `updateDate`
- `DeeplinkTable` (table: `Deeplink_table`) - fields: `id`, `customerId`, `pid` (media_source), `c` (campaign), `deep_link_value`, `is_retargeting`, `count`, `createDate`, `updateDate`
- `AppRating` (table: `app_rating_table`) - fields: `customerId` (PK), `rating`, `appMarket`, `createdDate`

Also add missing columns to `UserDetail` model (`os_type`, `appsflyer_id`, `agent_code`, `refer_code`) and to `ProfileUserDetail`.

### 1.2 New serializers in `investor/accounts/serializers.py`

```python
class UpdateRequestSerializer  # customerId, email, phoneNumber, aadharNumber
class OsUpdateRequestSerializer  # customerId, osType
class AppsFlyRequestSerializer  # customer_user_id, appsflyer_id
class LocationRequestSerializer  # customerId, lat, lng
class AgentCodeRequestSerializer  # customerId, agentCode, referCode
class UserTypeUpdateRequestSerializer  # customerId, isPartner, isEmployee, isInvestor
class CommonRequestSerializer  # customerId, enable (optional)
class DeleteUserAPIRequestSerializer  # fields TBD from Java
```

### 1.3 New service methods in `investor/accounts/services/user_details_service.py`


| Method                                              | Java equivalent                         | Logic                                                                                                                  |
| --------------------------------------------------- | --------------------------------------- | ---------------------------------------------------------------------------------------------------------------------- |
| `update_profile(request)`                           | `UserService.updateProfile`             | Validate customerId, call Salesforce, update PAN email/mobile/aadhaar, upsert jwt_user, issue new JWT, save UserDetail |
| `os_update(customer_id, os_type)`                   | `UserService.osUpdate`                  | Set `os_type` on UserDetail if currently null                                                                          |
| `appsfly_id_update(customer_user_id, appsflyer_id)` | `UserService.appsFlyIdUpdate`           | Set `appsflyer_id` on UserDetail if currently null                                                                     |
| `get_city_by_location(request)`                     | `UserService.getCityBylocation`         | Call Nominatim reverse geocode API, parse city, save LocationData                                                      |
| `get_agent_code(request)`                           | `UserService.getAgentcode`              | Set `agent_code` and `refer_code` on UserDetail                                                                        |
| `save_deeplink(request)`                            | `UserService.savedeeplink`              | Upsert deeplink row; increment count if exists                                                                         |
| `save_app_rating(request)`                          | Direct save                             | Save AppRating entity                                                                                                  |
| `delete_user_details_by_mobile(mobile)`             | `UserService.deleteUserDetailsByMobile` | Delete all UserDetail rows for phone                                                                                   |
| `update_user_type(request)`                         | `UserService.updateUserType`            | Set partner/employee/investor flags on UserDetail                                                                      |
| `get_auto_login_by_user(encoded_cid)`               | `UserService.getAutoLoginByUser`        | Base64 decode customer ID, look up phone, issue JWT                                                                    |
| `get_jwt_token_by_sf_user(username)`                | `UserService.getJwtTokenBySfUser`       | Check `sf_user=True` on JwtUser, issue JWT via authenticate                                                            |


### 1.4 New service: `investor/accounts/services/email_service.py`

Stub for `onboardMail` / `referByMail`:

- Send onboarding/refer-by email (uses Django email backend)
- Can start as a mock/stub like `salesforce_stub.py`

### 1.5 New views in `investor/accounts/views.py`


| Route                               | View function                 | Auth                              | Key logic                            |
| ----------------------------------- | ----------------------------- | --------------------------------- | ------------------------------------ |
| `POST /updateProfile`               | `update_profile_view`         | JWT + customer_id ownership       | Call `update_profile` service        |
| `POST /osUpdate`                    | `os_update_view`              | JWT + customer_id ownership       | Call `os_update` service             |
| `POST /appsFlyIdUpdate`             | `appsfly_id_update_view`      | Public/allowlisted                | Call `appsfly_id_update`             |
| `POST /getCityBylocation`           | `get_city_by_location_view`   | JWT + customer_id ownership       | Call `get_city_by_location`          |
| `POST /getAgentcode`                | `get_agent_code_view`         | JWT + customer_id ownership       | Call `get_agent_code`                |
| `POST /savedeeplinkvalue`           | `save_deeplink_view`          | JWT + customer_id ownership       | Call `save_deeplink`                 |
| `POST /saveAppRating`               | `save_app_rating_view`        | JWT + customer_id ownership       | Call `save_app_rating`               |
| `GET /deleteUsersByMobile/{mobile}` | `delete_users_by_mobile_view` | Public (ops risk)                 | Call `delete_user_details_by_mobile` |
| `POST /updateUserType`              | `update_user_type_view`       | Public/allowlisted                | Call `update_user_type`              |
| `POST /autoLoginByUser`             | `auto_login_by_user_view`     | Public/allowlisted                | Call `get_auto_login_by_user`        |
| `POST /onboardMail`                 | `onboard_mail_view`           | Mixed (no explicit customer auth) | Call email service                   |
| `POST /deleteUserOnUat`             | `delete_user_on_uat_view`     | Public (ops risk)                 | UAT cleanup                          |
| `GET /jwtTokenBySfUser`             | `jwt_token_by_sf_user_view`   | Public (reads `username` header)  | Call `get_jwt_token_by_sf_user`      |


### 1.6 URL registration in `investor/accounts/urls.py`

Add all 13 new `path()` entries.

### 1.7 Settings additions in `investor/config/settings.py`

```python
NOMINATIM_URL = os.getenv("NOMINATIM_URL", "https://nominatim.openstreetmap.org/reverse")
```

---

## Part 2: Onboarding and KYC (new `kyc` Django app)

### 2.1 Create new Django app: `investor/kyc/`

Files: `__init__.py`, `apps.py`, `models.py`, `views.py`, `services.py`, `serializers.py`, `urls.py`

### 2.2 Models in `investor/kyc/models.py`

```python
class AadharVerificationDetails(models.Model):
    class Meta:
        db_table = "aadhar_verification_details"
        managed = False
    id = models.AutoField(primary_key=True)
    customer_id = models.CharField(max_length=255, unique=True)
    full_name = models.CharField(max_length=255, null=True)
    date_of_birth = models.CharField(max_length=255, null=True)
    gender = models.CharField(max_length=255, null=True)
    aadhar_card_number = models.CharField(max_length=255, null=True)
    address = models.CharField(max_length=255, null=True)
    facematch = models.BooleanField(default=False)
    facematch_score = models.CharField(max_length=255, null=True, db_column="facematch_scrore")
    profile_image_url = models.CharField(max_length=500, null=True, db_column="profileImageUrl")
    liveness_score = models.CharField(max_length=255, null=True, db_column="livenessScore")
    aadhar_front_image_url = models.CharField(max_length=500, null=True, db_column="aadharfrontImageUrl")
    aadhar_back_image_url = models.CharField(max_length=500, null=True, db_column="aadharbackImageUrl")
    ip = models.CharField(max_length=255, null=True)
```

Update `StatusTable` model in `profiles/models.py` to add missing fields: `fund_transfer`, `authorized_signatory`, `nominee`, `youtube_video`.

### 2.3 KYC Services in `investor/kyc/services.py`


| Method                                | Java equivalent                                | Integration                                           |
| ------------------------------------- | ---------------------------------------------- | ----------------------------------------------------- |
| `karza_pan_details(pan, dob)`         | `PanServiceImpl.getPanDetails`                 | Karza HTTP client                                     |
| `save_aadhar_details(...)`            | `AadharVerificationService.saveAadharDetails`  | S3 upload + Salesforce push + DB save                 |
| `get_aadhar_details(customer_id)`     | `AadharVerificationService.getAadharDetails`   | DB lookup                                             |
| `set_aadhar_ekyc(customer_id)`        | `AadharVerificationService.setAadharKYC`       | Create AadharVerification from UserDetail, push to SF |
| `get_hyperverse_token(appId, appKey)` | `HyperverseTokenController.getHyperverseToken` | POST to `https://auth.hyperverge.co/login`            |


### 2.4 Integration clients

`**investor/kyc/integrations/karza_client.py`:**

- POST to Karza URL with `key` header
- Request: `{ "consent": "Y", "pan": "..." }`
- Mock mode via `MOCK_KARZA=True`

`**investor/kyc/integrations/s3_service.py`:**

- Upload multipart files to S3 using `boto3`
- Path pattern: `{folder}/{customerId}/{filename}`
- Mock mode via `MOCK_S3=True` (returns dummy URLs)

`**investor/kyc/integrations/hyperverge_client.py`:**

- POST `{ "appId", "appKey" }` to `https://auth.hyperverge.co/login`
- Returns `{ "status", "statusCode", "result": { "token", "expiry" } }`

### 2.5 KYC Views in `investor/kyc/views.py`


| Route                                | View                        | Auth                               | Notes                                                 |
| ------------------------------------ | --------------------------- | ---------------------------------- | ----------------------------------------------------- |
| `POST /karzaPandetails`              | `karza_pan_details_view`    | Public                             | Calls Karza client                                    |
| `POST /aadharupload`                 | `save_aadhar_details_view`  | JWT + customer_id ownership        | Multipart form data                                   |
| `GET /getAadharDetails/{customerId}` | `get_aadhar_details_view`   | JWT + customer_id ownership        | Note: Java uses `@RequestParam` despite path variable |
| `GET /setAadharEKYC`                 | `set_aadhar_ekyc_view`      | JWT (no explicit cid auth in Java) | Creates AadharVerification from profile data          |
| `POST /gethyperverse`                | `get_hyperverse_token_view` | Public                             | Proxy to HyperVerge auth                              |


### 2.6 URL registration

New file `investor/kyc/urls.py` and include in `investor/config/urls.py`:

```python
path("api/v1/", include("kyc.urls")),
```

---

## Part 3: Onboarding Status (in `profiles` app)

### 3.1 New service: `investor/profiles/status_check_service.py`

Replicates `StatusCheckService.statusCheck()` and `statusCheckV2()`:

1. Load/create `StatusTable` row for customer
2. Check each module:
  - KYC: query `aadhar_verification_details` where facematch=true AND score >= 75
  - Authorized signatory: query `file_uploads` by customer_id
  - Auto-investment: query `auto_investment` table
  - Fund transfer: query `funds_transfer` for SUCCESS status OR cheque_deposit exists
  - MIP: query `mip` table
  - Nominee: query `nominee_details` table
  - SIP: query `sip` table for "Submitted" status (v1) or `sip_toggle` (v2)
  - Video status: read from status_table
3. Save status_table, return result map

For `statusCheckV2`: same logic but checks enable/disable flags and wraps result in Base64.

### 3.2 New models (or add to existing)

In `profiles/models.py`, add models needed for status checks that dont already exist:

- `AutoInvestment` (table: `auto_investment`) - at minimum `customer_id`, `enable`
- `FundsTransfer` (table: `funds_transfer`) - `customer_id`, `order_status`
- `FileUpload` (table: `file_uploads`) - `customer_id`
- `SipToggle` (table: `sip_toggle`) - `customer_id`, `sip_enable`
- `ChequeDeposit` (table: `cheque_deposit`) - `customer_id`

Note: Some of these are read-only lookups for status; full entity models will come with their respective module migrations.

### 3.3 Views in `investor/profiles/views.py`


| Route                 | View                   | Auth                        |
| --------------------- | ---------------------- | --------------------------- |
| `GET /checkstatus`    | `check_status_view`    | JWT + customer_id ownership |
| `GET /v2/checkstatus` | `check_status_v2_view` | JWT + customer_id ownership |
| `POST /videoStatus`   | `video_status_view`    | JWT + customer_id ownership |


### 3.4 Base64/encryption utility

Add `investor/profiles/crypto.py`:

- `get_base64_ui_demand_for_enc(obj)` - JSON serialize then Base64 encode
- `get_base64_ui_demand_for_dec(encoded)` - Base64 decode then JSON parse

Matches Java `CommonService.getBase64UIDemandForEnc()`.

### 3.5 URL additions in `investor/profiles/urls.py`

Add 3 new paths: `checkstatus`, `v2/checkstatus`, `videoStatus`.

---

## Part 4: Configuration and Registration

### 4.1 Settings (`investor/config/settings.py`)

Add:

```python
# Karza
KARZA_URL = os.getenv("KARZA_URL", "")
KARZA_KEY = os.getenv("KARZA_KEY", "")
MOCK_KARZA = os.getenv("MOCK_KARZA", "true").lower() == "true"

# S3
AWS_BUCKET_NAME = os.getenv("AWS_BUCKET_NAME", "")
MOCK_S3 = os.getenv("MOCK_S3", "true").lower() == "true"

# Nominatim
NOMINATIM_URL = os.getenv("NOMINATIM_URL", "https://nominatim.openstreetmap.org/reverse")

# HyperVerge
HYPERVERGE_AUTH_URL = os.getenv("HYPERVERGE_AUTH_URL", "https://auth.hyperverge.co/login")
```

### 4.2 Register `kyc` app in `INSTALLED_APPS`

### 4.3 Update `.env.example` with all new config keys

---

## Part 5: Constants additions

Add to `investor/accounts/constants.py`:

```python
UPDATED_SUCCESSFULLY = "Updated Successfully"
FAILED_TO_SAVE = "Failed To Save"
ALREADY_E_KYC = "This customer already has e-KYC"
E_KYC_UPDATED = "e-KYC updated for "
INVALID_CUSTOMER_ID = "Invalid Customer Id"
CUSTOMER_ID_CANNOT_BE_NULL_OR_EMPTY = "Customer id cannot be null or empty"
SOME_INTERNAL_ERROR_CHECK_LOG = "Some internal error please check the log"
NO_DATA_FOUND = "No data found"
PLEASE_CHECK_THE_CUSTOMERID = "Please Check the customerId"
PLEASE_TRY_AGAIN = "Please Try Again"
SIP_SUBMITTED = "Submitted"
```

---

## File Change Summary


| File                                                 | Action                                                           |
| ---------------------------------------------------- | ---------------------------------------------------------------- |
| `investor/accounts/views.py`                         | Add 13 new view functions                                        |
| `investor/accounts/urls.py`                          | Add 13 new URL paths                                             |
| `investor/accounts/serializers.py`                   | Add ~7 new serializer classes                                    |
| `investor/accounts/constants.py`                     | Add ~12 new constants                                            |
| `investor/accounts/services/user_details_service.py` | Add ~11 new methods                                              |
| `investor/accounts/services/email_service.py`        | New file (stub)                                                  |
| `investor/accounts/models.py`                        | Add `os_type`, `appsflyer_id`, `agent_code`, `refer_code` fields |
| `investor/profiles/models.py`                        | Add ~7 new model classes                                         |
| `investor/profiles/views.py`                         | Add 3 new views                                                  |
| `investor/profiles/urls.py`                          | Add 3 new paths                                                  |
| `investor/profiles/status_check_service.py`          | New file                                                         |
| `investor/profiles/crypto.py`                        | New file (Base64 utility)                                        |
| `investor/kyc/__init__.py`                           | New file                                                         |
| `investor/kyc/apps.py`                               | New file                                                         |
| `investor/kyc/models.py`                             | New file (AadharVerificationDetails)                             |
| `investor/kyc/views.py`                              | New file (5 views)                                               |
| `investor/kyc/services.py`                           | New file (5 service methods)                                     |
| `investor/kyc/serializers.py`                        | New file                                                         |
| `investor/kyc/urls.py`                               | New file                                                         |
| `investor/kyc/integrations/karza_client.py`          | New file                                                         |
| `investor/kyc/integrations/s3_service.py`            | New file                                                         |
| `investor/kyc/integrations/hyperverge_client.py`     | New file                                                         |
| `investor/config/settings.py`                        | Add new env vars, register kyc app                               |
| `investor/config/urls.py`                            | Include `kyc.urls`                                               |
| `investor/.env.example`                              | Add new config keys                                              |


