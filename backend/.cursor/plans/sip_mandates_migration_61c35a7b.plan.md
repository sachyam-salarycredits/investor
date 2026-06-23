---
name: sip_mandates_migration
overview: "Implement Django parity for the Java SIP and mandates module: SIP creation/toggle, LotusPay NACH, LotusPay webhooks, IDFC UPI e-mandates, multiple SIP, NACH uploads, and scheduler-driven Salesforce/engagement sync, reusing the completed auth/profile/banking/payments migration patterns."
todos:
  - id: locate-django-source
    content: Open or add the Django migration source tree used for completed auth/profile/banking/payments work, since this checkout currently exposes only Java sources and docs.
    status: pending
  - id: bootstrap-sip-app
    content: Create and wire the Django `sip` app structure, URLs, settings, constants, serializers, services, integrations, and tasks.
    status: pending
  - id: add-sip-models
    content: Add unmanaged Django models for the SIP graph (13 child tables), SIP toggle, multiple SIP, UPI mandate, NACH response, UPILog, and scheduler support tables.
    status: pending
  - id: implement-read-routes
    content: "Implement read/reference routes: getSipDetails (with month_duration DB update side-effect), getSipDetailsByCustomerIdAndSourceId, multipleSipType, getListofSipData, getMsipAmount, sipLumpsumData."
    status: pending
  - id: implement-lotuspay-create
    content: "Implement LotusPay NACH SIP creation for v1 and v2: amount x100, LotusPay POST /v1/sources, persist SIP graph via saveSip/saveSipV2, immediate Salesforce push on submitted (background thread), toggle auto-enable on SF success, Flyy/MoEngage events, SipTypeData auto-create for v2, MultipleSip row creation with sipNum generation."
    status: pending
  - id: implement-toggle
    content: "Implement `/sipTongle` (v1) and `/v2/sipToggle` (v2): v1 uses findByCustomerId, v2 uses findBySipNum. CRITICAL: Salesforce is called FIRST -- toggle is only saved to DB if SF returns 200. MoEngage user attribute update on success."
    status: pending
  - id: implement-lotuspay-webhooks
    content: "Implement public LotusPay handlers: (a) `/saveSipDataFromLotasPay` raw JSON save, (b) `/lotas-pay-payment-getway-envet` encrypted webhook with AES/CBC/PKCS5 (IV=first 16 bytes, ciphertext=Base64 of remainder). Route to saveSip if sipNum is null/empty, else saveSipV2. Match source by id+client_secret."
    status: pending
  - id: implement-upi-mandates
    content: "Implement IDFC UPI APIs via IVEDServiceImpl encrypt/decrypt (hex-key AES, separate from LotusPay crypto): validateMandate (VPA + IFSC check + UPILog), createMandate (UpiStorageMandateData + presentation date calc), executeMandate, checkMandateStatus, predebitNotification. Mock mode via MOCK_IDFC_UPI flag."
    status: pending
  - id: implement-upi-callback
    content: "Implement `/monexoUpiCallBack`: on CREATE success save mandate data and schedule executeMandate via Celery countdown=30 with amount=1.00. On ExecuteMandate success, set paymentFlag=1 and clear error fields."
    status: pending
  - id: implement-nach-ops
    content: Implement NACH upload (S3 + Excel), getExcelData, updateOldSipdata (backfill), testCron as protected APIs or management commands.
    status: pending
  - id: add-schedulers
    content: "Add Celery tasks: sipSchedular (every min, pushSip to SF + AppsFlyer AF_SIP + Flyy PARTNER_SIP), predebtMail (daily 12:00), sipstatusMail (daily 12:30). UPI schedulers disabled by default (matching Java commented-out crons)."
    status: pending
  - id: implement-stub-routes
    content: "Implement stub/minimal routes that are stubs in Java: cancelSipWithToggle (empty body in Java), getAuthTwoToken (broken/null-pointer in Java), getNameMatch (controller uses Jaro-Winkler >= 0.75 threshold via Apache StringUtils)."
    status: pending
  - id: test-and-document
    content: Add parity tests for auth, payloads, persistence, webhooks, UPI callback timing, AES decrypt, toggle SF-first ordering, and update migration status documentation.
    status: pending
isProject: false
---

# SIP And Mandates Migration Plan

## Scope And Assumptions

Build a dedicated Django `sip` module matching the Java behavior documented in [doc/MIGRATION_PLAN.md](doc/MIGRATION_PLAN.md) and tracked as not started in [doc/DJANGO_MIGRATION_STATUS.md](doc/DJANGO_MIGRATION_STATUS.md). The Java references are:

- [SipController.java](src/main/java/com/monexo/controller/SipController.java) -- SIP create, toggle, UPI mandate APIs
- [MultipleSIPController.java](src/main/java/com/monexo/controller/MultipleSIPController.java) -- Multiple SIP types, list, NACH upload
- [WebHookController.java](src/main/java/com/monexo/controller/WebHookController.java) -- LotusPay encrypted webhook + UPI callback
- [SipServiceImpl.java](src/main/java/com/monexo/serviceimpl/SipServiceImpl.java) -- Core logic (~1609 lines)
- [MultipleSipServiceImpl.java](src/main/java/com/monexo/serviceimpl/MultipleSipServiceImpl.java) -- Multiple SIP aggregation, NACH upload
- [SchedularService.java](src/main/java/com/monexo/serviceimpl/SchedularService.java) -- SF push, UPI schedulers, mail crons
- [CommonUPI.java](src/main/java/com/monexo/serviceimpl/CommonUPI.java) -- UPI timestamp, txn ID, headers, name matcher

This checkout contains the Java project and migration docs, but no Django `investor/` source tree. Implementation should be done in the Django migration project/layout already used for auth, profile, banking, and payments. If that source tree is not in the current workspace when implementation starts, first add/open it or point the agent at the correct repo.

## Target Architecture

Use the same pattern as the completed modules:

- `investor/sip/models.py` for `managed=False` models that preserve existing Java table and column names
- `investor/sip/serializers.py` for request validation while keeping Java field names like `customerId`, `sourceId`, `sipType`, `sipNum`
- `investor/sip/views.py` for thin DRF route handlers returning Java-compatible `ResponsePacket` envelopes
- `investor/sip/services/sip_service.py` -- SIP create, save graph, toggle
- `investor/sip/services/multiple_sip_service.py` -- Multiple SIP aggregation, NACH ops
- `investor/sip/services/upi_service.py` -- UPI mandate orchestration
- `investor/sip/integrations/lotuspay_client.py` -- LotusPay NACH source creation, NACH bank lookup
- `investor/sip/integrations/idfc_upi_client.py` -- IVED encrypt/decrypt, UPI API calls
- `investor/sip/integrations/lotuspay_crypto.py` -- AES/CBC/PKCS5 webhook decryption (separate from UPI crypto)
- `investor/sip/tasks.py` -- Celery jobs replacing Java schedulers and delayed callback work
- Reuse existing `accounts` JWT/customer ownership helpers, banking bank-detail models, payments Salesforce-status retry pattern, and shared response constants

```mermaid
flowchart TB
    clientApp[Client App] --> sipViews[SIP DRF Views]
    lotusWebhook[LotusPay Webhook] --> sipViews
    upiCallback[IDFC UPI Callback] --> sipViews
    sipViews --> sipServices[SIP Services]
    sipServices --> sipModels[(Existing MySQL SIP Tables)]
    sipServices --> lotusClient[LotusPay Client]
    sipServices --> lotusCrypto[LotusPay AES Crypto]
    sipServices --> idfcClient[IDFC UPI Client + IVED Crypto]
    sipServices --> celeryTasks[Celery Tasks]
    celeryTasks --> salesforce[Salesforce]
    celeryTasks --> engagement[AppsFlyer Flyy MoEngage]
    celeryTasks --> mail[SIP Mail Reports]
```

## Route Parity

Implement these flat `/api/v1` routes with Java-compatible status/message behavior:

- Core SIP routes: `POST /createSip`, `POST /v2/createSip`, `GET /getSipDetails`, `POST /getSipDetailsByCustomerIdAndSourceId`, `POST /saveSipDataFromLotasPay`
- SIP toggle routes: `POST /sipTongle`, `POST /v2/sipToggle`, `POST /cancelSipWithToggle` (stub -- Java body is empty)
- LotusPay webhook routes: `POST /lotas-pay-payment-getway-envet`, `POST /lotas-pay-payment-getway-envet-test` (both map to same handler)
- UPI e-mandate routes: `POST /getAuthTwoToken` (stub -- Java is broken/null-pointer), `POST /validateMandate`, `POST /createMandate`, `POST /executeMandate`, `POST /checkMandateStatus`, `POST /predebitNotification`, `POST /monexoUpiCallBack`, `POST /getNameMatch`
- Multiple SIP routes: `GET /multipleSipType`, `GET /getListofSipData`, `POST /uploadNachResponse`, `GET /getMsipAmount`, `GET /updateOldSipdata`, `GET /getExcelData`, `GET /testCron`
- Static data: `GET /sipLumpsumData` (in UserController in Java; assign to `sip` or `content` app)
- Keep `/bankDetailByCid` in `banking` as already migrated

### Auth Matrix (from WebSecurityConfig.java)

- JWT + customer ownership: `/createSip`, `/v2/createSip`, `/getSipDetails`, `/getSipDetailsByCustomerIdAndSourceId`, `/sipTongle`, `/v2/sipToggle`, `/getListofSipData`
- Public (permitAll): `/saveSipDataFromLotasPay`, `/lotas-pay-payment-getway-envet*`, `/multipleSipType`, `/uploadNachResponse`, `/getMsipAmount`, `/updateOldSipdata`, `/getExcelData`, `/testCron`, `/bankDetailByCid`, `/sipLumpsumData`
- Swagger/UAT public only: `/getAuthTwoToken`, `/validateMandate`, `/createMandate`, `/executeMandate`, `/checkMandateStatus`, `/predebitNotification`, `/monexoUpiCallBack`, `/getNameMatch` -- these are in the swaggerApiUrl array, not the main permitAll. In Django, keep public for UAT, consider restricting in prod.

## Data Layer

Create unmanaged Django models for the full Java persistence graph before implementing behavior:

- SIP graph from `entity/sip/` (13 files): `Sip`, `NachDebitSip`, `RedirectSip`, `ResponseSip`, `GrpHdrSip`, `MndtAccptRespSip`, `MndtRejRespSip`, `RjctRsnSip`, `DbtrSip`, `OrgnlMsgInfSip`, `UndrlygAccptncDtlsSip`, `MndtErrorDtlsSip`, `AccptncRsltSip`
- Toggle and multiple SIP: `SipToggle`, `MultipleSip`, `SipTypeData`, `MsipAmountTable`, `SipLumpsumData`
- UPI tables: `UpiStorageMandateData`, `UpiTransactionData`, `ExecuteMandateTable`, `UPILog`, `UpiResponseLog`, `UpiConfigStatus`
- NACH/reporting: `SipNachResponse`, `NachDebit`
- Reuse shared models from existing apps: `UserDetails`, `BankDetailsSave`, `SalesForceStatusRespectToTable`, `BankDetails` (IFSC lookup)

Preserve Java field names, enum string values, amount conversion behavior, date formats, and nullable behavior first. Do not consolidate the SIP child-table graph during parity migration.

## Implementation Phases

### Phase 1: Bootstrap the `sip` app

Add the Django app, URLs, settings, constants, and response helpers. Register routes under the existing `/api/v1` router without changing completed auth/profile/banking/payment routes.

### Phase 2: Models and read-only reference APIs

Start with read-only routes to validate model mappings:

- `GET /multipleSipType` -- simple `SipTypeData.findAll()`
- `GET /getMsipAmount` -- simple `MsipAmountTable.findAll()`
- `GET /getSipDetails` -- **WARNING: has DB write side-effect**. Java's `GetSipData()` recalculates `month_duration` from `date_first_collection`/`date_final_collection` and writes it back via `sipRepository.updatemonthduretaion()` on every read. Also enriches response with `sipFlag` from `SipToggle`, `authMode` from `Sip.redirect.auth_mode`, and `presdatevalue` from `Sip.pDate`.
- `POST /getSipDetailsByCustomerIdAndSourceId` -- returns Sip object by customer
- `GET /getListofSipData` -- aggregates `MultipleSip` + `SipToggle` + installment count + tenure-left calculation. Filters to `Submitted` or `Matured` status only.

### Phase 3: LotusPay NACH SIP creation

Port `createLotasPay` (v1) and `createLotasPayV2` (v2):

- Build LotusPay `/v1/sources` JSON payload with Basic Auth header
- Amount: multiply by `SIP_CONVERT_AMT` (100) before sending to LotusPay
- Date calculation: `date_first_collection` = tomorrow, `date_final_collection` = tomorrow + month_duration months
- Parse response JSON into Sip object
- v1: upsert SipToggle with presentation date, then call `saveSip()`
- v2 additional logic:
  - Auto-create `SipTypeData` if sipType not in existing types
  - Generate `sipNum` = `"S" + format("%02d", multipleSipRepo.getSipCount(customerId))`
  - Create new `SipToggle` row with sipNum
  - Create new `MultipleSip` row with start/end dates, tenure, amount, authMode, sipNum
- Error handling (CRITICAL):
  - "Wait 5 minutes" error -> `SAME_EMAIL_ADDRESS_HIT_MSG`
  - "400" error -> fetch bank name from `BankDetailsSave`, throw "XYZ Bank is not enabled for e-Mandate"
  - "Source Unavailable" / "Gateway Timed Out" / "UNAVAILABLE" / "Insufficient Credits" / "Unauthorized Access" -> send ops alert email
- API logging: call `commonService.saveApiLogs("createSip", customerId, success/fail, message)`

### Phase 4: saveSip and saveSipV2 (shared persistence logic)

These are the most complex methods (~200 lines each). Key behavior:

**saveSip (v1):**
1. Set `customerRecordId` on Sip and all child objects recursively (deep graph traversal)
2. Calculate `month_duration` from date range
3. Set customerRecordId on nested ResponseSip -> MndtRejResp OR MndtAccptResp -> all children
4. Create/update `SalesForceStatusRespectToTable` row: if status contains "pending" or manual=true -> PENDING/false; if status = "Submitted" -> SUCCESS/true
5. Divide `nach_debit.amount_maximum` by 100 (reverse the x100 from create)
6. Copy `pDate` from existing SipToggle if present
7. `sipRepository.save(sip)` (cascades entire graph)
8. **Immediate async on "submitted" status** (Java uses `new Thread(r).start()`):
   - Call `salesforceService.pushSip(sip)` synchronously
   - On SF 200: mark `salesforce_push=true`, call `sipToggleUpdate` to enable toggle + set authMode, fire Flyy `sip_completed` event, fire MoEngage SIP event with amount/tenure/debit_date/method

**saveSipV2 (v2) -- additional differences:**
1. Look up SipToggle by `findBySipNum` (not `findByCustomerId`)
2. On "Submitted" status: calculate sipType suffix (`SipType-01`, `SipType-02` etc.) and update SipToggle
3. Update existing `MultipleSip` row found by `findbySipNum(customerId, sipNum)`: set status, bank_account, client_secret, customer, mandate, sipId, sipType, and on submitted also set mndtId/mndtReqId/NPCI_RefMsgId from response
4. Immediate async: same as v1 but calls `sipToggleUpdateV2` and includes `sip_type` in MoEngage attributes

### Phase 5: SIP toggle

**CRITICAL BEHAVIOR: Salesforce-first, then save.**

**sipToggleUpdate (v1):**
1. Find SipToggle by customerId (or create new)
2. Set sipEnable and authMode from request
3. Call Salesforce `sipToggleSFUpdate` endpoint synchronously with `{customerRecordId, sip: flag}`
4. ONLY if SF returns 200: persist SipToggle to DB, fire MoEngage user attribute `{sip_status: enable}`
5. If SF fails: return failure, toggle is NOT saved

**sipToggleUpdateV2 (v2):**
1. Find SipToggle by `findBySipNum(customerId, sipNum)`
2. Set sipEnable, authMode, sipType
3. Call Salesforce with additional `sipType` and `sipNum` fields
4. ONLY if SF returns 200: persist, fire MoEngage `{sip_<sipType>: enable}`

### Phase 6: LotusPay webhook processing

Two entry points, one decryption path:

**`POST /saveSipDataFromLotasPay`** (raw manual save):
- Parse JSON body directly as `Sip` object
- Call `saveSip(sip, sip.nach_debit.reference1, manual=true)`
- Public, no auth

**`POST /lotas-pay-payment-getway-envet` + `-test`** (encrypted webhook):
1. Parse JSON body as `WebHookPayloadLotasPay` to get `serialized_response`
2. Decrypt: `getLotasEventData(serialized_response)`:
   - IV = first 16 bytes as UTF-8
   - Ciphertext = Base64 MIME decode of remainder (from byte 16 onward)
   - Key = `sip.basic-auth.username.web-hook-key` as raw bytes
   - Algorithm: AES/CBC/PKCS5Padding
   - Result: JSON string -> parse as `SipWebHookResponse`, extract `.data` as Sip
3. Find existing SIP: `sipRepository.getCustomerBySourceIdAndclientSecret(sip.id, sip.client_secret)`
4. Routing: if `sipDB.sipNum == null || empty` -> `saveSip(sip, customerId, false)` else -> `saveSipV2` with sipNum/sipType from DB
5. Public, no auth

### Phase 7: IDFC UPI e-mandates

**Two separate crypto systems -- do NOT confuse:**
- LotusPay: AES/CBC/PKCS5 with webhook key + 16-byte IV prefix (for webhooks only)
- IDFC UPI: `IVEDServiceImpl.encrypt/decrypt` using `authtwo.secretHexKey` (for all UPI API calls)

**CommonUPI helper utilities:**
- `getTimeStamp()` -- formatted timestamp for UPI headers
- `getUnqTxnNo(customerId)` -- unique transaction ID generation
- `getMonexoHeader()` -- HTTP headers for IDFC calls
- `getMappingJackson2HttpMessageConverter()` -- message converter config
- `getNameMatcher()` -- Jaro-Winkler name matching (>= 0.75 threshold)

**validateMandate:**
1. Validate customer exists
2. Build `ValidateVPAReq` with merchant/terminal/mobile/VPA details
3. Encrypt with IVED, POST to `vmURL`, decrypt response
4. Parse `RespVPA`: check result="OK", resCode="000"/"00", resDesc="Approved"
5. Verify IFSC matches bank account on file (name match is hardcoded `true` -- commented out)
6. On success: save `UPILog.vpaManId = "1"`, return body data
7. On failure: return `NAME_MATCH_FAIL` or `INVALID_UPI`

**createMandate:**
1. Build `CreateEmandateReq` with 30+ fields (all from constants/config)
2. Encrypt, POST to `cmURL`, decrypt response
3. On approved: create `UpiStorageMandateData` with calculated presentation dates:
   - `presDate` = request.presDate, `notifyDate` = presDate - 2
   - Complex date arithmetic for `validityStart`/`validityEnd` based on presDate vs start day
4. Save `UPILog.createManId = "1"`
5. Return `RespCreateMandate`

**executeMandate:**
1. Get `UpiStorageMandateData` by customerId
2. Build `ExecuteEmandateReq` using stored UMN and custRefId
3. Set expdate = "now|now+120min" format
4. Encrypt, POST to `exmURL`, decrypt, parse `RespExecuteMandate`
5. Returns null (fire-and-forget pattern)

**checkMandateStatus:**
1. Build `MerchantCheckTxnStatusReq`
2. Encrypt, POST to `chkStatusURL`, decrypt
3. Returns null

**predebitNotification:**
1. Get stored `UpiStorageMandateData` for UMN
2. Build `MerchantPreDebitNotificationReq`
3. Encrypt, POST to `preDebitNotiURL`, decrypt
4. Returns null

### Phase 8: UPI callback and delayed execution

**`POST /monexoUpiCallBack`** (always public):
1. Parse JSON body as `Response` (callback DTO)
2. Check `resCode` is "00" or "000"
3. If `txnType == "CREATE"`:
   - Find `UpiStorageMandateData` by `orgCustRefId`
   - Update all fields from callback (txnId, txnRefId, UMN, timestamp, amount, VPA addresses, JSON raw)
   - Save to DB
   - **Schedule delayed execute**: set `amount = "1.00"`, fire `sipServiceImpl.executeMandate(upidata)` after 30 seconds via `ScheduledExecutorService`
   - Django equivalent: `execute_mandate_task.apply_async(args=[customer_id], countdown=30)`
4. If `txnType == "ExecuteMandate"`:
   - Find `UpiStorageMandateData` by `orgCustRefId`
   - If `amount == "1.00"`: set all fields including `paymentFlag="1"`, clear revoke/notification/status fields
   - If `amount != "1.00"`: set same fields but don't clear revoke/notification fields
   - Save to DB

### Phase 9: NACH uploads and multiple-SIP operations

- `POST /uploadNachResponse` -- multipart file upload to S3 under `nachResponse/` prefix. Returns success message but does not process the Excel content.
- `GET /getExcelData?fileDate=` -- reads NACH response Excel from S3 (in UserController). Parse and process.
- `GET /updateOldSipdata` -- backfills `MultipleSip` table from legacy `sip` table using `sipRepository.findAllSip()` -> `multipleSipRepo.saveAll()`
- `GET /testCron` -- triggers `multipleSipPresReport()` scheduler manually

These are ops/admin routes. Consider implementing as management commands if that matches the banking migration pattern.

### Phase 10: Schedulers and notifications

**`sipSchedular` (every minute):**
1. Get pending `SalesForceStatusRespectToTable` rows where `salesforce_push=false` and `payment_table='SIP'`
2. For each: load Sip by customerId, call `salesforceService.pushSip(sip)`
3. On SF 200: mark push=true, fire AppsFlyer `AF_SIP` event, fire Flyy `PARTNER_SIP` event
4. This is the retry path for SIPs where the immediate push (phase 4) failed

**`predebtMail` (daily at 12:00):**
- Send pre-debit notification emails for customers whose presentation date matches today

**`sipstatusMail` (daily at 12:30):**
- Send SIP status report emails

**UPI schedulers (DISABLED in Java -- cron commented out):**
- `upiSipSchedular` -- batch execute mandates for approved UPI data
- `upiSipPreDebtSchedular` -- batch pre-debit notifications
- Keep disabled by default in Django. Add Celery tasks but don't register in beat schedule unless explicitly enabled.

**`multipleSipPresReport` (DISABLED):**
- Generates multiple-SIP presentation report

### Phase 11: Wire cross-module status and engagement

- Profile/onboarding status: v1 checks `sip` table for "Submitted", v2 checks `sip_toggle.sip_enable`. Both already read via existing profiles app -- no change needed if SipToggle model is in place.
- Add engagement hooks at same trigger points as Java:
  - Flyy: `sip_completed` on submitted SIP save
  - AppsFlyer: `AF_SIP` on scheduler push
  - Flyy: `PARTNER_SIP` on scheduler push
  - MoEngage: event with `sip_amount`, `sip_tenure`, `sip_debit_date`, `sip_method` on submitted save
  - MoEngage: user attribute `sip_status` / `sip_<type>` on toggle update

### Phase 12: Stub routes and broken Java routes

Three routes have no real implementation in Java:

- `POST /cancelSipWithToggle` -- Java body is `try{} catch{}` (empty). Implement as a stub returning null or add intended cancel+toggle behavior if specs are known.
- `POST /getAuthTwoToken` -- Java has a null-pointer bug (accesses `accessToken.getAccess_token()` before assignment). Implement as a stub or skip.
- `POST /getNameMatch` -- controller version works: uses `StringUtils.getJaroWinklerDistance >= 0.75` and returns boolean. Service version always returns true. Implement the controller behavior.

### Phase 13: Parity tests and documentation

Add tests for:
- Route auth (JWT vs public vs swagger-only)
- Customer ownership enforcement
- LotusPay create payload structure and amount x100
- saveSipV2 multiple-SIP row creation and sipType suffix
- Toggle SF-first ordering (test that toggle is NOT saved when SF fails)
- LotusPay webhook AES decrypt (use captured ciphertext if available)
- UPI callback CREATE -> delayed execute scheduling
- UPI callback ExecuteMandate -> paymentFlag update
- getNameMatch threshold (0.75)
- getSipDetails month_duration DB update side-effect
- NACH file upload to S3

Update [doc/DJANGO_MIGRATION_STATUS.md](doc/DJANGO_MIGRATION_STATUS.md) as each route lands.

## Configuration Needed

Recover from deployment config before live-provider testing:

- LotusPay:
  - `sip.url.create` -- NACH source creation URL
  - `sip.basic-auth.username.key` -- LotusPay API key (Basic Auth)
  - `sip.basic-auth.username.web-hook-key` -- AES key for webhook decryption
  - `sip.url.redirect.return-url` -- mandate redirect URL
  - `sip.request.attribute.*` -- type, debtor_account_type, frequency, category_code, creditor_agent_code, creditor_utility_code, variant
  - `bank-natch.chk_natch_url`, `bank-natch.natch_key` -- NACH bank lookup (already in banking)
- IDFC UPI:
  - `authtwo.secretHexKey` -- IVED encryption key
  - `upiurl.vmURL`, `cmURL`, `exmURL`, `chkStatusURL`, `preDebitNotiURL` -- endpoint URLs
  - `upi.virAdd`, `frmId`, `terminalID`, `mobileNo`, `merchantID`, `payeeAddr`, `payeeAccNo`, `mandateRemarks` -- merchant config
- Salesforce:
  - `salesforce.apiurl.sipToggleSFUpdate` -- toggle update endpoint
  - Existing SF token mechanism from `CommonService.getSalesfToken()`
- AWS S3: `cloud.aws.application.bucket.name` -- NACH upload bucket
- Mail templates: `mSIP_preDebt_mail.html`, `mSIP_sts_mail.html`
- Engagement: AppsFlyer, Flyy, MoEngage keys/mock flags

## Main SIP Flow

```mermaid
sequenceDiagram
    participant clientApp as ClientApp
    participant djangoApi as DjangoAPI
    participant lotusPay as LotusPay
    participant mysqlDb as MySQL
    participant salesforce as Salesforce

    clientApp->>djangoApi: POST createSip or v2/createSip (JWT)
    djangoApi->>djangoApi: ValidateCustomerOwnership
    djangoApi->>lotusPay: POST /v1/sources (amount x100)
    lotusPay-->>djangoApi: SipObject JSON
    djangoApi->>mysqlDb: saveSip/saveSipV2 (amount /100, deep graph)
    djangoApi->>mysqlDb: Write SalesForceStatusRespectToTable
    Note over djangoApi,salesforce: Background thread on "submitted"
    djangoApi->>salesforce: pushSip (immediate)
    salesforce-->>djangoApi: 200 OK
    djangoApi->>mysqlDb: sipToggleUpdate (enable)
    djangoApi-->>clientApp: ResponsePacket with Sip

    lotusPay->>djangoApi: POST /lotas-pay-payment-getway-envet (encrypted)
    djangoApi->>djangoApi: AES/CBC decrypt with webhook key
    djangoApi->>mysqlDb: Find SIP by sourceId + client_secret
    djangoApi->>mysqlDb: saveSip or saveSipV2 based on sipNum
```

## UPI Mandate Flow

```mermaid
sequenceDiagram
    participant clientApp as ClientApp
    participant djangoApi as DjangoAPI
    participant idfcUpi as IDFCUPI
    participant celeryWorker as CeleryWorker
    participant mysqlDb as MySQL

    clientApp->>djangoApi: POST /validateMandate
    djangoApi->>djangoApi: IVED encrypt request
    djangoApi->>idfcUpi: POST vmURL (encrypted)
    idfcUpi-->>djangoApi: Encrypted response
    djangoApi->>djangoApi: IVED decrypt + check VPA + IFSC match
    djangoApi->>mysqlDb: Save UPILog
    djangoApi-->>clientApp: VPA validation result

    clientApp->>djangoApi: POST /createMandate
    djangoApi->>idfcUpi: POST cmURL (encrypted)
    idfcUpi-->>djangoApi: Approved + CustRefId
    djangoApi->>mysqlDb: Create UpiStorageMandateData

    idfcUpi->>djangoApi: POST /monexoUpiCallBack (CREATE)
    djangoApi->>mysqlDb: Update UpiStorageMandateData
    djangoApi->>celeryWorker: apply_async executeMandate countdown=30 amount=1.00
    celeryWorker->>idfcUpi: POST exmURL (encrypted, Rs 1.00)

    idfcUpi->>djangoApi: POST /monexoUpiCallBack (ExecuteMandate)
    djangoApi->>mysqlDb: Set paymentFlag=1
```

## Toggle Flow Detail

```mermaid
sequenceDiagram
    participant clientApp as ClientApp
    participant djangoApi as DjangoAPI
    participant salesforce as Salesforce
    participant mysqlDb as MySQL
    participant moEngage as MoEngage

    clientApp->>djangoApi: POST /sipTongle or /v2/sipToggle (JWT)
    djangoApi->>djangoApi: CustomerOwnershipCheck
    djangoApi->>salesforce: POST sipToggleSFUpdate
    alt SF returns 200
        salesforce-->>djangoApi: 200
        djangoApi->>mysqlDb: Save SipToggle
        djangoApi->>moEngage: User attribute sip_status
        djangoApi-->>clientApp: Success
    else SF fails
        salesforce-->>djangoApi: Error
        djangoApi-->>clientApp: Failure (toggle NOT saved)
    end
```

## Risks And Decisions

- **Deep SIP JPA graph (13 child tables):** Highest complexity. Validate model mappings with read APIs before enabling creates. Test cascading save behavior carefully.
- **Two separate crypto systems:** LotusPay webhook uses AES/CBC/PKCS5 with raw key bytes. IDFC UPI uses IVEDServiceImpl with hex secret key. Keep implementations separate and well-labeled.
- **Toggle SF-first pattern:** Unlike payments (which use async retry), SIP toggle saves ONLY after successful SF call. This is a design choice that must be preserved for parity even though it means toggle fails if SF is down.
- **Immediate push on submitted + scheduler retry:** saveSip/saveSipV2 do both: immediate push in background thread (success enables toggle) AND write a retry row. The scheduler catches cases where the immediate push failed.
- **cancelSipWithToggle is a stub:** Java has no implementation. Either implement intended cancel behavior if specs exist, or return empty response for API parity.
- **getAuthTwoToken is broken in Java:** Has null-pointer bug. Skip or implement a proper OAuth2 token endpoint if needed.
- **UPI schedulers are disabled:** Java has the cron commented out. Keep disabled by default in Django.
- **getSipDetails mutates on read:** Every GET recalculates and writes month_duration. Must preserve this side-effect for parity.
- **Live testing needs deployment secrets:** Implement mock clients first (`MOCK_LOTUSPAY`, `MOCK_IDFC_UPI`), then switch to real in UAT.
- **API logging:** Java calls `saveApiLogs()` at key points. Include this for operational parity.
