# Module Comparison & Deployment

## Top-level folders (not git branches)

The workspace root contains **8 independent Maven modules**. Treat folder names as deployment snapshots, not verified git branches.

| Module | Default profile | Version | Notes |
|--------|-----------------|---------|-------|
| **currentuat** | dev (after local setup) / was uat | 3.3.2 | **Start here** — broadest controller set |
| currentupi | uat | 3.3.2 | UAT + UPI |
| upisip | prod | 3.3.2 | Production UPI/SIP line |
| upisip1 | dev | 0.0.1-SNAPSHOT | Newer UPI experiment |
| prod / prodQ2 | prod | 3.3.2 | Production |
| partner_dev | uat | — | Partner dev; WAR build may be commented |
| uat_emailtemp | uat | — | Email template UAT |

## Which module to use

| Goal | Module |
|------|--------|
| Learn the codebase | **currentuat** |
| Local API testing | **currentuat** with profile **dev** |
| Compare prod behavior | **prod** or **upisip** |
| UPI-specific features | **currentupi**, **upisip** |

Confirm with your team which folder Jenkins/ops deploys to UAT and production.

## Deployment shape

| Item | Value |
|------|-------|
| Artifact | `monexo-service-v1.war` |
| Servlet container | Tomcat (EC2 in config paths) |
| WAR context | `/monexo-service-v1/` |
| App context path | `/api/v1/` |
| Example UAT URL | `https://uat-lender.monexo.co/monexo-service-v1/api/v1/...` |
| Example prod URL | `https://investor.monexo.co/monexo-service-v1/api/v1/...` |

## Build for deploy

```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 1.8)
cd <target-module>
mvn clean package -DskipTests
```

Fix `maven-war-plugin` `webappDirectory` placeholder before real deploy if build fails.

Set active profile at runtime:

```bash
--spring.profiles.active=uat   # UAT server
--spring.profiles.active=prod  # Production
```

## Environment-specific config

All in `src/main/resources/application.yml`:

| Profile | MySQL | Salesforce |
|---------|-------|------------|
| dev | localhost | Sandbox URLs |
| uat | Remote UAT IP | Sandbox |
| prod | Production DB | Production org |

## External files expected on server (not on laptop)

Config references paths like:

- `/home/ec2-user/ssl/penydrop_cer/` — penny-drop certs
- `/home/ec2-user/T_AND_C_Customers_Doc/` — T&C documents
- `/home/ec2-user/reports/daily/` — report output

These may cause runtime errors for specific features locally but won't block app startup.

## Security before deploy

- `application.yml` contains inline secrets (DB, AWS, API keys)
- Move to environment variables or a secret manager for production
- Do not commit personal MySQL passwords in `launch.json` to shared git

## Pre-deploy checklist

- [ ] Confirm correct module folder with team
- [ ] Set `spring.profiles.active` for target environment
- [ ] Java 8 build on CI
- [ ] MySQL / Salesforce / Cashfree credentials for that env
- [ ] WAR deploys to Tomcat as `monexo-service-v1`
- [ ] Smoke test: `GET /getAppVersion` on deployed URL

## No CI/CD in repo

No Jenkinsfile, GitHub Actions, or deploy scripts found. Deployment appears manual or in an external pipeline — ask your team for the runbook.
