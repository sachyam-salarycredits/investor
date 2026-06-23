---
name: reporting schedulers migration
overview: "Migrate the Java reporting and scheduled-operations behavior into Django with parity for investor reports, API log summaries, PAN reports, survey/quiz reporting and backups, payment polling, and the scheduler registry. The plan follows the existing docs: `operations` owns reporting/audit orchestration, while payments/content/SIP/banking/engagement keep their module-specific commands."
todos:
  - id: locate-django-project
    content: Locate the Django project referenced as `investor/` and confirm current apps/commands before implementation.
    status: pending
  - id: operations-foundation
    content: Create or extend `operations` with API log model, services, command utilities, locks, and job audit support.
    status: pending
  - id: api-log-summary
    content: Implement API log write helper and `email_api_log_summary` command with Java-compatible aggregation.
    status: pending
  - id: investor-reports
    content: Implement daily/monthly Wylth investor XLSX reports and email commands.
    status: pending
  - id: pan-report
    content: Implement PAN verification XLSX report and email command.
    status: pending
  - id: reconcile-content-payments
    content: Verify or complete survey/quiz backup/report commands and payment polling commands in their module apps.
    status: pending
  - id: schedule-manifest
    content: Document all active and disabled Java cron mappings as Django commands with cron/systemd examples.
    status: pending
  - id: tests-docs
    content: Add command/report/email parity tests and update migration status docs.
    status: completed
isProject: false
---

# Reporting And Scheduled Operations Migration Plan

## Scope And Existing Sources

This pass should implement the Java reporting/scheduler surface documented in [doc/MIGRATION_PLAN.md](doc/MIGRATION_PLAN.md) and currently marked mostly not started in [doc/DJANGO_MIGRATION_STATUS.md](doc/DJANGO_MIGRATION_STATUS.md).

Primary Java sources to port:

- [src/main/java/com/monexo/controller/SchedularController.java](src/main/java/com/monexo/controller/SchedularController.java): active cron schedule inventory.
- [src/main/java/com/monexo/service/UserService.java](src/main/java/com/monexo/service/UserService.java): daily/monthly investor reports and survey/quiz report generation.
- [src/main/java/com/monexo/serviceimpl/SchedularService.java](src/main/java/com/monexo/serviceimpl/SchedularService.java): API log email summary, survey/quiz backups, PAN report, payment-link polling, SIP notification mail hooks.
- [src/main/java/com/monexo/entity/ApiLogs.java](src/main/java/com/monexo/entity/ApiLogs.java) and [src/main/java/com/monexo/repository/ApiLogsRepository.java](src/main/java/com/monexo/repository/ApiLogsRepository.java): API log persistence/report queries.

Target Django ownership:

- `investor/operations/`: investor reports, API logs, PAN report orchestration, scheduler registry, job audit/locking utilities.
- `investor/payments/`: Cashfree fund-transfer sync and payment-link response polling.
- `investor/content/`: survey/quiz report emails and archive commands.
- `investor/kyc/`: PAN models/data ownership; `operations` can call a PAN report service or command wrapper.
- `investor/banking/`, `investor/sip/`, `investor/engagement/`: keep their already-planned scheduler commands and register them in one schedule manifest.

```mermaid
flowchart TD
    externalCron[ExternalCronOrSystemd] --> commandRegistry[CommandRegistry]
    commandRegistry --> operationsCommands[OperationsCommands]
    commandRegistry --> paymentsCommands[PaymentsCommands]
    commandRegistry --> contentCommands[ContentCommands]
    commandRegistry --> sipBankingEngagement[SipBankingEngagementCommands]
    operationsCommands --> investorReports[InvestorReports]
    operationsCommands --> apiLogSummary[ApiLogSummary]
    operationsCommands --> panReport[PanReport]
    paymentsCommands --> paymentPolling[PaymentPolling]
    contentCommands --> surveyQuizBackups[SurveyQuizBackups]
```

## Implementation Plan

1. Establish the `operations` app foundation.

- Add or extend `investor/operations/` with `models.py`, `services/`, `management/commands/`, `tests/`, and lightweight command utilities.
- Add an `ApiLog` Django model mapped to table `apilogs` with exact fields from [src/main/java/com/monexo/entity/ApiLogs.java](src/main/java/com/monexo/entity/ApiLogs.java): `id`, `customer_id`, `api_type`, `result`, `create_date`, `cause`.
- Add an operation/job audit model only if the Django project does not already have one. It should record command name, started/finished time, status, row counts, and error text.
- Add a simple DB lock or advisory-lock helper so minute-level jobs do not overlap during deployment or retry windows.

2. Port API logging and the daily API log summary.

- Implement `operations.services.api_log_service.save_api_log(api_type, customer_id, result, cause)` as the Django equivalent of Java `CommonService.saveApiLogs()`.
- Wire this helper into the migrated payment, penny-drop, SIP, and Aadhaar/KYC services where Java wrote API logs for `Pennydrop`, `cashfree`, `createSip`, and `adharupload`.
- Implement `email_api_log_summary` as a management command for Java `getApiLogsSchedular`.
- Preserve Java’s prior-day window, API type names, success/failure counts, customer ID lists, penny-drop attempt-limit section, and Salesforce push-status cross-checks for SIP and Cashfree.
- Recreate the `api-logs.html` email using Django templates and the existing Django email service pattern.

3. Port Wylth daily and monthly investor reports.

- Implement `operations.services.investor_report_service` for Java `dailyInvesterReport()` and `monthlyInvesterReport()`.
- Daily report: look up the Wylth user (`MonexoConstant.W_USER_NAME = "wylth"`), query investors referred yesterday, and generate XLSX columns `SN`, `Customer Id`, `Customer Name`, `PAN`.
- Monthly report: call the Django Salesforce client equivalent of Java `monthlyInvesterReportSF`, generate the same monthly XLSX columns, and preserve the report month value based on previous month.
- Keep filename parity, including the legacy `Invester` spelling if existing downstream consumers rely on it.
- Replace Java filesystem paths (`t-c.daily-rep-path`, `t-c.mon-rep-path`) with Django settings such as `REPORT_OUTPUT_DIR`, with optional S3 upload if report storage already uses S3.
- Add management commands `daily_investor_report` and `monthly_investor_report`. Do not expose `/dailyInvesterReport` and `/monthlyInvesterReport` unless an ops-only manual trigger is explicitly required later.

4. Port PAN verification report.

- Implement `operations.services.pan_report_service` or `kyc.services.pan_report_service` for Java `panVerifyReport()`.
- Query `PAN_DETAILS` rows where `is_registered = false` and `created_date` falls in the prior-day window.
- Generate XLSX columns matching Java: PAN, Name, Phone, Email, Created Date.
- Replace the hardcoded Java `D:\PAN_Verified_Customers_Report...` path with report settings.
- Preserve recipient behavior through settings: production business recipients and UAT/low-env tech-support recipient.
- Add management command `pan_verify_report` scheduled for 03:00.

5. Verify and complete survey/quiz reporting and backups.

- Reconcile the existing content plan [`.cursor/plans/content_migration_ad39133d.plan.md`](.cursor/plans/content_migration_ad39133d.plan.md) with actual Django code.
- Ensure `backup_survey_data`, `backup_survey_responses`, `backup_quiz_data`, and `backup_quiz_responses` copy yesterday’s active rows into history tables and then delete active rows in a transaction.
- Ensure `survey_investor_report`, `survey_partner_report`, `quiz_investor_report`, and `quiz_partner_report` generate XLSX reports with Java-compatible columns, `dd-MM-yyyy` end-date filtering, `i`/`p` user type filters, and report emails.
- Keep these commands in `content`, but register their schedules in the central operations schedule manifest.

6. Verify and complete payment polling and payment sync jobs.

- Reconcile [`.cursor/plans/cashfree_payments_migration_901a1b7e.plan.md`](.cursor/plans/cashfree_payments_migration_901a1b7e.plan.md) with actual Django code.
- Ensure `sync_cashfree_fund_transfers` queries pending `CASHFREE_FUNDTRANSFER` Salesforce rows and marks push status exactly as Java does.
- Ensure `sync_payment_link_responses` queries `ORDER_DETAILS` updated in the last 30 minutes, skips `ACTIVE`, requires `partner_id`, and sends partner/client payment result emails for `SUCCESS`, `FAILED`, and `USER_DROPPED`.
- Make both commands idempotent and protected by the shared job lock.

7. Register all schedules and operational commands.

- Create a documented schedule manifest, for example `investor/operations/schedules.py` or `doc/scheduler-runbook.md`, mapping Java cron to Django command names.
- Include active commands for Cashfree, penny-drop SF retry, SIP SF sync, AppsFlyer sync, investor reports, survey/quiz reports, survey/quiz backups, payment polling, PAN report, SIP pre-debit mail, SIP status mail, and API log summary.
- Keep Java-disabled jobs disabled in Django by default: UPI SIP scheduler, multiple SIP presentation report, and Excel data import trigger.
- Prefer external cron/systemd timers for now because existing migration plans already use management commands. Celery beat can be added later only if the deployed Django project already runs Celery workers reliably.

8. Add tests and parity fixtures.

- Add unit tests for `ApiLog` model mapping and summary aggregation by API type/result.
- Add report-generation tests that assert XLSX headers, row counts, filename format, and no-file/no-data behavior.
- Add command tests for prior-day date filtering, job locking, audit status, and idempotent reruns.
- Add email tests using Django’s locmem backend to verify subject, recipients, template context, and attachments.
- Add cross-module tests for payment polling and content backup commands where those apps exist.

9. Update docs after implementation.

- Update [doc/DJANGO_MIGRATION_STATUS.md](doc/DJANGO_MIGRATION_STATUS.md) section 10 from mostly not started to command-by-command status.
- Update [doc/MIGRATION_PLAN.md](doc/MIGRATION_PLAN.md) schedule mappings only where the final Django command names differ from the current plan.
- Add a scheduler runbook with exact cron entries, environment variables, report paths, and manual command examples.

## Validation Plan

- Run Django tests for `operations`, `payments`, `content`, `kyc`, `banking`, and `sip` command integrations.
- Run representative commands locally with fixed dates or test fixtures: `email_api_log_summary`, `daily_investor_report`, `monthly_investor_report`, `pan_verify_report`, `sync_payment_link_responses`, and the survey/quiz backup/report commands.
- Compare generated XLSX headers and sample rows against Java output for daily investor, monthly investor, PAN, survey, and quiz reports.
- Verify email recipients and subjects in UAT with mocks enabled, then repeat with Salesforce/Cashfree/SIP mocks disabled where credentials are available.
- Confirm cron/systemd entries fire at the Java-equivalent times and job audit rows show success/failure clearly.

## Risks And Decisions

- The current workspace appears to contain Java and docs but no visible Django `manage.py`; implementation should start by locating or adding the Django project referenced as `investor/` in the docs.
- Java report code uses legacy spelling `Invester`; keep it in filenames/subjects if external recipients or automation expect those names.
- PAN report currently uses a hardcoded Windows path; Django should move this to settings and avoid environment-specific paths in code.
- API log summary depends on cross-module API-log writes. Report parity is incomplete until payment, penny-drop, SIP, and Aadhaar/KYC flows call the shared Django `save_api_log` helper.
- Survey/quiz and payments may already be implemented in another Django tree; first reconcile actual code before writing duplicate commands.