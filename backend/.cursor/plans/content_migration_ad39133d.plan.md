---
name: content migration
overview: Implement the Java surveys, quiz, videos, and app content functionality in Django as a new `content` app, matching existing auth/profile migration patterns and preserving mobile API parity.
todos:
  - id: create-content-app
    content: Create and register the new Django `content` app with URL routing under `/api/v1/`.
    status: completed
  - id: map-content-models
    content: Add unmanaged Django models for survey, quiz, video, app version, and history tables using exact Java DB column names.
    status: completed
  - id: build-content-apis
    content: Implement app version, video catalog, survey fetch, quiz fetch, survey response, and quiz response endpoints with Java-compatible packets.
    status: completed
  - id: add-content-jobs
    content: Port survey/quiz report and archive jobs as Django management commands (no Celery).
    status: completed
  - id: test-content-parity
    content: Add focused tests for auth rules, payload compatibility, date filtering, ownership checks, and backup behavior.
    status: completed
  - id: update-docs
    content: Update migration status documentation after implementation is complete.
    status: completed
isProject: false
---

# Content Module Migration Plan

## Scope

Implement the Java content functionality called out in [doc/MIGRATION_PLAN.md](doc/MIGRATION_PLAN.md) and currently marked not started in [doc/DJANGO_MIGRATION_STATUS.md](doc/DJANGO_MIGRATION_STATUS.md):

- App version APIs: `GET /getAppVersion`, `GET /getAppVerPartner`, `GET /getAppVerBorrower`
- Video catalog API: `GET /getVideosData`
- Survey APIs: `GET /getSurveyData`, `POST /surveyResponse`
- Quiz APIs: `GET /getQuizData`, `POST /quizResponse`
- Survey/quiz report jobs and archive/backup jobs

Do not reimplement `POST /videoStatus`; it is already routed in [investor/profiles/urls.py](investor/profiles/urls.py) and belongs to onboarding status, not the content video catalog.

## Current Behavior To Preserve

The source behavior is split across Java controller, service, entity, repository, and scheduler code:

```java
@GetMapping("/getAppVersion")
public ResponsePacket<Object> getAppVersion() {
    return commonService.appVersion("invester");
}
```

[src/main/java/com/monexo/controller/UserController.java](src/main/java/com/monexo/controller/UserController.java) keeps the legacy `invester` app type spelling, so the Django implementation should preserve it for DB parity.

```java
if(userType != null && userType.equalsIgnoreCase("p")){
    userType = "P";
}else {
    userType = "I";
}
```

[src/main/java/com/monexo/serviceimpl/CustomerIdServiceImpl.java](src/main/java/com/monexo/serviceimpl/CustomerIdServiceImpl.java) normalizes `userType` to `P` or `I`; survey/quiz filtering also uses `dd-MM-yyyy` date strings and returns Java-style `ResponsePacket` payloads.

```java
@GetMapping("/getSurveyData")
public Object getSurveyData(Authentication authentication,
    @RequestParam(name = "userType", required = false) String userType,
    @RequestParam(name = "customer_id")String customer_id)
```

```java
@GetMapping("/getQuizData")
public Object getQuizData(Authentication authentication,
    @RequestParam(name = "userType", required = false) String userType,
    @RequestParam(name = "customerId")String customer_id)
```

[src/main/java/com/monexo/controller/UserController.java](src/main/java/com/monexo/controller/UserController.java) has inconsistent query parameter names: survey uses `customer_id`, quiz uses `customerId`. Preserve both exactly.

## Target Architecture

```mermaid
flowchart TD
    mobileApp[Mobile Apps] --> contentUrls[content.urls]
    contentUrls --> publicViews[Public Views]
    contentUrls --> protectedViews[JWT Protected Views]
    publicViews --> appVersionService[App Version Service]
    publicViews --> videoService[Video Catalog Service]
    protectedViews --> ownershipCheck[Customer Ownership Check]
    ownershipCheck --> surveyQuizService[Survey Quiz Service]
    surveyQuizService --> contentModels[Unmanaged Content Models]
    contentCommands[Management Commands] --> reportService[Report Service]
    contentCommands --> archiveService[Archive Service]
    reportService --> contentModels
    archiveService --> contentModels
```



Add a new Django app at [investor/content](investor/content) following the existing project conventions from [investor/accounts](investor/accounts) and [investor/profiles](investor/profiles): function-based DRF views, Java-equivalent docstrings, `_packet`-style response helpers, serializers for request validation, and service modules for business logic.

## Implementation Steps

1. Create and register `content`.

- Add `investor/content/apps.py`, `urls.py`, `views.py`, `serializers.py`, `models.py`, `constants.py`, `services/` package, and `management/commands/` for scheduled jobs.
- Register `"content"` in [investor/config/settings.py](investor/config/settings.py).
- Include `path("api/v1/", include("content.urls"))` in [investor/config/urls.py](investor/config/urls.py).

2. Model the existing DB tables with unmanaged Django models.

- Active tables: `survey_data`, `survey_response_data`, `quiz_data`, `quiz_response_data`, `VideoData`, `app_version`.
- History tables: `history_survey_data`, `history_survey_response_data`, `history_quiz_data`, `history_quiz_response_data`.
- Match legacy column names exactly, including `userType`, `surveyId`, `surveyImg`, `quizId`, `quizImage`, `quiz_id`, and `created_time`.
- Use `managed = False` unless the project already owns migrations for these existing Java tables.

3. Implement app version and video catalog services.

- Port `CommonService.appVersion(appType)` into `content/services/app_version_service.py`.
- Return the same packet shape: `{"statusCode": "200", "message": "Success", "data": {...}}`.
- Preserve output keys: OS names from DB, `androidForceUpdate`, `iosForceUpdate`, and `callSupport`.
- Port `CustomerIdServiceImpl.getVideosData(userType)` into `content/services/video_service.py`.
- Make `getAppVersion`, `getAppVerPartner`, `getAppVerBorrower`, and `getVideosData` public with the existing pattern: `@authentication_classes([])` plus `@permission_classes([AllowAny])`.

4. Implement survey and quiz fetch flows.

- Add `GET /getSurveyData` requiring JWT and `customer_id` ownership.
- Add `GET /getQuizData` requiring JWT and `customerId` ownership.
- Normalize `userType`: `p/P` becomes `P`; everything else becomes `I`.
- Filter active questions using `start_date` and `end_date` parsed as `dd-MM-yyyy`.
- Preserve Java responses for already answered, no active content, and unexpected errors.
- Preserve Java DTO shape: survey returns four options; quiz currently returns only `option_1` and `option_2` even though the table has four options.

5. Implement survey and quiz response save flows.

- Add serializers for list payloads matching [SurveyResponseEntity](src/main/java/com/monexo/entity/SurveyResponseEntity.java) and [QuizResponseEntity](src/main/java/com/monexo/entity/QuizResponseEntity.java).
- For each POST, derive the authorized customer ID from the request rows exactly like Java does, then call the existing Django customer ownership helper from [investor/accounts](investor/accounts).
- Bulk insert response rows and preserve the success payload: `"response saved in db"`.

6. Implement archive/backup jobs.

- Port `surveyBackup`, `surveyRespBackup`, `quizBackup`, and `quizRespBackup` from [src/main/java/com/monexo/serviceimpl/SchedularService.java](src/main/java/com/monexo/serviceimpl/SchedularService.java).
- Each job should use yesterday's date in `dd-MM-yyyy`, copy matching active rows to the corresponding history table, then delete the active rows in a transaction.
- Implement as Django management commands (matching the existing `payments` pattern: `sync_cashfree_fund_transfers`, `sync_payment_link_responses`). External cron or systemd timers can schedule them. No Celery setup needed.

7. Implement survey/quiz report jobs.

- Port `surveyInvestorReport`, `surveyPartnerReport`, `quizInvestorReport`, and `quizPartnerReport` from [src/main/java/com/monexo/service/UserService.java](src/main/java/com/monexo/service/UserService.java).
- Generate XLSX files with `openpyxl` using the same columns and filename conventions; first identify the project's dependency manifest before adding the package.
- Reuse the existing email service at [investor/accounts/services/email_service.py](investor/accounts/services/email_service.py) for sending report emails; add `send_survey_report_mail` / `send_quiz_report_mail` helpers if needed.
- Implement as management commands: `survey_investor_report`, `survey_partner_report`, `quiz_investor_report`, `quiz_partner_report`.
- Keep the Java schedule mapping documented in [doc/MIGRATION_PLAN.md](doc/MIGRATION_PLAN.md): survey reports at `0 1 0 * * *`, quiz reports at `0 2 0 * * *`, survey backups at `30 1 0 * * *`, quiz backups at `30 2 0 * * *`.

8. Add focused tests and parity checks.

- Unit-test model field mapping and serializers for legacy field names.
- Test public endpoints without JWT and protected survey/quiz endpoints with/without JWT.
- Test ownership rejection using the existing auth/profile helper pattern.
- Test active-date filtering, answered/no-content responses, `userType` normalization, and legacy `customer_id` vs `customerId` query params.
- Test backup jobs using rows with yesterday's `end_date` and verify copy-then-delete behavior.

9. Update migration documentation after implementation.

- Mark content HTTP routes as implemented in [doc/DJANGO_MIGRATION_STATUS.md](doc/DJANGO_MIGRATION_STATUS.md).
- Document any deliberate Java parity quirks kept in Django, especially `invester`, `dd-MM-yyyy`, two-option quiz DTO output, and the already-migrated `/videoStatus` split.

## Validation Plan

- Run Django tests for `content`, `accounts`, and `profiles`.
- Run lints/diagnostics for newly edited Python files.
- Manually verify route parity under `/api/v1/` for the eight content APIs.
- Compare representative Django responses against Java for app version, videos, survey fetch, quiz fetch, and response save payloads.

## Notes And Boundaries

- The plan does not add new admin/CMS CRUD APIs because the Java project does not expose them for survey/quiz/video/app-version content.
- `GET /sipLumpsumData` appears near app content in the migration docs, but it is more naturally part of SIP/static investment configuration; keep it out of this content pass unless you decide it should be bundled with static app content.
- Existing working-tree changes and docs should be preserved; implementation should be scoped to the new `content` app, config routing, tests, and status docs.

