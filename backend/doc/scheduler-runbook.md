# Scheduler Runbook

Django scheduled jobs replace Java `@Scheduled` methods from `SchedularController` and `SchedularService`.

Run all commands from the `investor/` directory:

```bash
cd investor
.venv/bin/python manage.py <command>
```

## Active jobs

| Schedule | Java method | Django command | App |
|----------|-------------|----------------|-----|
| every minute | `scheduleCashFreeFundTransfer` | `sync_cashfree_fund_transfers` | payments |
| every minute | `schedulePennyDropBankDetailsSave` | `sync_penny_drop_bank_details` | banking |
| every minute | `scheduleSIP` | `sync_sip_salesforce` | sip |
| daily 01:00 | `partnerIos` | `sync_appsflyer_attribution --target=partner_ios` | engagement |
| daily 01:10 | `partnerAndroid` | `sync_appsflyer_attribution --target=partner_android` | engagement |
| daily 01:20 | `investerIos` | `sync_appsflyer_attribution --target=investor_ios` | engagement |
| daily 01:30 | `investerAndroid` | `sync_appsflyer_attribution --target=investor_android` | engagement |
| daily 01:00 | `dailyInvesterReport` | `daily_investor_report` | operations |
| monthly 09:00 on 1st | `monthlyInvesterReport` | `monthly_investor_report` | operations |
| daily 00:01 | `surveyInvestorReport` | `survey_investor_report` | content |
| daily 00:01 | `surveyPartnerReport` | `survey_partner_report` | content |
| daily 00:02 | `quizInvestorReport` | `quiz_investor_report` | content |
| daily 00:02 | `quizPartnerReport` | `quiz_partner_report` | content |
| daily 00:00:30 | `surveyBackup` | `backup_survey_data` | content |
| daily 00:00:30 | `surveyRespBackup` | `backup_survey_responses` | content |
| daily 00:02:30 | `quizBackup` | `backup_quiz_data` | content |
| daily 00:02:30 | `quizRespBackup` | `backup_quiz_responses` | content |
| every 30 min | `paymentLinkResponse` | `sync_payment_link_responses` | payments |
| daily 03:00 | `panVerifyReport` | `pan_verify_report` | operations |
| daily 23:50 | `getApiLogsSchedular` | `email_api_log_summary` | operations |

## Example crontab

Java uses 6-field cron with seconds. Standard Unix crontab is minute-level only.

```cron
* * * * * cd /path/to/investor && .venv/bin/python manage.py sync_cashfree_fund_transfers
* * * * * cd /path/to/investor && .venv/bin/python manage.py sync_penny_drop_bank_details
* * * * * cd /path/to/investor && .venv/bin/python manage.py sync_sip_salesforce
0 1 * * * cd /path/to/investor && .venv/bin/python manage.py daily_investor_report
0 9 1 * * cd /path/to/investor && .venv/bin/python manage.py monthly_investor_report
0 3 * * * cd /path/to/investor && .venv/bin/python manage.py pan_verify_report
50 23 * * * cd /path/to/investor && .venv/bin/python manage.py email_api_log_summary
*/30 * * * * cd /path/to/investor && .venv/bin/python manage.py sync_payment_link_responses
0 1 * * * cd /path/to/investor && .venv/bin/python manage.py sync_appsflyer_attribution --target=partner_ios
10 1 * * * cd /path/to/investor && .venv/bin/python manage.py sync_appsflyer_attribution --target=partner_android
20 1 * * * cd /path/to/investor && .venv/bin/python manage.py sync_appsflyer_attribution --target=investor_ios
30 1 * * * cd /path/to/investor && .venv/bin/python manage.py sync_appsflyer_attribution --target=investor_android
1 0 * * * cd /path/to/investor && .venv/bin/python manage.py survey_investor_report
1 0 * * * cd /path/to/investor && .venv/bin/python manage.py survey_partner_report
2 0 * * * cd /path/to/investor && .venv/bin/python manage.py quiz_investor_report
2 0 * * * cd /path/to/investor && .venv/bin/python manage.py quiz_partner_report
30 0 * * * cd /path/to/investor && .venv/bin/python manage.py backup_survey_data
30 0 * * * cd /path/to/investor && .venv/bin/python manage.py backup_survey_responses
30 0 * * * cd /path/to/investor && .venv/bin/python manage.py backup_quiz_data
30 0 * * * cd /path/to/investor && .venv/bin/python manage.py backup_quiz_responses
```

For second-level Java schedules (`30 1 0 * * *`), use systemd timers if exact timing is required.

## Disabled in Java (keep disabled in Django)

- `schedularUpiSip`
- `multipleSipPresReport`
- `getDatafromExcel`

## Environment variables

- `REPORT_OUTPUT_DIR`, `DAILY_REP_PATH`, `MONTHLY_REP_PATH`, `PAN_REP_PATH`
- `SALESFORCE_MONTHLY_INVESTOR_REPORT_URL`
- `API_LOG_REPORT_RECIPIENTS`, `PAN_REPORT_RECIPIENTS`, `INVESTOR_REPORT_RECIPIENTS`
- `WYLTH_USER_NAME` (default `wylth`)
- `MOCK_EMAIL`, `MOCK_SALESFORCE`, `SPRING_PROFILE`
