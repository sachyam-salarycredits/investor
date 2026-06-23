# Troubleshooting

## Java / Maven build

### `TypeTag :: UNKNOWN` or Lombok `cannot find symbol getCustomerId()`

**Cause:** Maven using Java 17+ instead of Java 8.

**Fix:**

```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 1.8)
export PATH="$JAVA_HOME/bin:$PATH"
mvn -version   # must show 1.8
mvn clean compile -DskipTests
```

### `String.isBlank()` compile error

**Cause:** Code uses Java 11 API on Java 8 project.

**Fix:** Use `str == null || str.trim().isEmpty()` instead of `isBlank()`.

---

## WAR build failure

### `Could not copy webapp sources /sample/servlet/container/deploy/directory`

**Cause:** Placeholder path in `pom.xml` `maven-war-plugin`.

**Fix for local dev:** Use `mvn spring-boot:run` instead of `mvn package`.

**Fix for deploy:** Remove or fix `<webappDirectory>` in `pom.xml`.

---

## App startup

### `Access denied for user 'root'@'localhost'`

**Cause:** MySQL password in config doesn't match your machine.

**Fix:** Update dev password in `application.yml` or set:

```bash
export SPRING_DATASOURCE_PASSWORD='your_password'
```

### `Communications link failure` to `35.200.188.243`

**Cause:** Using **uat** profile without network/VPN to remote DB.

**Fix:** Use profile **dev** and local MySQL:

```bash
--spring.profiles.active=dev
```

### Stuck after `Unable to locate appender "LOGFILE"`

**Cause:** Broken log4j2 config (fixed in `log4j2.properties`).

**Fix:** Ensure line `rootLogger.appenderRef.file.ref=LOGFILE` is removed. Wait 1–2 min for Hibernate schema creation on first run.

### App hangs on startup

First run with empty DB creates many tables (`ddl-auto: update`) — wait 2–5 minutes.

---

## HTTP errors in browser

### `401 Unauthorized` on `http://localhost:8080/api/v1/`

**Normal.** Root path has no public mapping. Use `/getAppVersion` instead.

### `404` on `/swagger-ui/`

Try:

```text
http://localhost:8080/api/v1/swagger-ui/index.html
```

Swagger may show **Petstore demo** — not real Monexo APIs. Use Postman (see `05-api-testing-guide.md`).

---

## PAN validation

### `Please enter the valid DOB`

**Causes:**

1. Wrong format — use **`dd-MM-yyyy`** (e.g. `15-01-1990`), not `1990-01-15`
2. DOB doesn't match PAN on Tartan/Karza
3. PAN already in DB with different DOB

**Example request:**

```json
{
  "pan": "ABCPK1234D",
  "dob": "22-06-1995"
}
```

### `PAN number does not exist` on signup

**Cause:** Skipped `POST /pandetails` step.

**Fix:** Validate PAN first, then `/signup/sendOtp`.

---

## Registration / login

### `USER_ALREADY_EXIST_TRY_LOGIN`

User exists — use `/login/sendOtp` instead of signup.

### `INVALID_OTP_ENTER`

Wrong OTP or expired (15 minutes). Check `pan_details.otp` in MySQL or email.

### Signup verify fails on Salesforce

**Cause:** No network or invalid Salesforce credentials in `application.yml`.

**Fix:** Ensure internet access to Salesforce sandbox; check server logs for SF errors.

---

## VS Code specific

- Open **`currentuat`** folder only (not parent)
- Java 8 in **Configure Java Runtime**
- Lombok plugin optional but helpful
- Run **Monexo Local (dev)** from `.vscode/launch.json`

If project not recognized:

```bash
mvn clean compile -DskipTests
```

Then: **Java: Clean Java Language Server Workspace** → Reload.

---

## Quick diagnostic commands

```bash
java -version
mvn -version
brew services list | grep mysql
mysql -u root -p -e "SHOW DATABASES LIKE 'monexo';"
curl http://localhost:8080/api/v1/getAppVersion
```
