# Local Setup Guide

## Prerequisites

Install globally (not in a Python/Node venv):

| Tool | Version | Install (macOS) |
|------|---------|-----------------|
| Java | **8** (1.8.x) | `brew install --cask temurin@8` |
| Maven | 3.x | `brew install maven` |
| MySQL | 8.x | `brew install mysql` && `brew services start mysql` |

**Critical:** This project does **not** work with Java 17/21/26.

Verify before every build/run:

```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 1.8)
export PATH="$JAVA_HOME/bin:$PATH"
java -version   # must show 1.8.x
mvn -version    # Java version: 1.8.x
```

---

## Database setup

```bash
mysql -u root -p
```

```sql
CREATE DATABASE IF NOT EXISTS monexo;
EXIT;
```

---

## Configuration profiles

File: `src/main/resources/application.yml`

| Profile | Database | When to use |
|---------|----------|-------------|
| **dev** | `localhost:3306/monexo` | Local development |
| **uat** | Remote UAT server | Needs VPN/network |
| **prod** | Production | Never for learning |

Default active profile is **`dev`** (local MySQL).

Dev datasource (edit password to match your MySQL):

```yaml
spring:
  profiles: dev
  datasource:
    url: jdbc:mysql://localhost:3306/monexo?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
    username: root
    password: YOUR_MYSQL_PASSWORD
```

Override without editing YAML (recommended for secrets):

```bash
export SPRING_DATASOURCE_PASSWORD='YOUR_MYSQL_PASSWORD'
```

---

## Option A — Terminal (recommended)

```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 1.8)
export PATH="$JAVA_HOME/bin:$PATH"
cd currentuat
mvn clean compile -DskipTests
mvn spring-boot:run -DskipTests
```

Or use the helper script:

```bash
export SPRING_DATASOURCE_PASSWORD='YOUR_MYSQL_PASSWORD'
./run-local.sh dev
```

---

## Option B — VS Code

1. Open folder: **`currentuat`** (not the parent repo)
2. Install **Extension Pack for Java**
3. Set Java 8: `Cmd+Shift+P` → **Java: Configure Java Runtime** → Temurin 8
4. Edit `.vscode/launch.json` — set `SPRING_DATASOURCE_PASSWORD` to your MySQL password
5. Run and Debug → **Monexo Local (dev)** → F5

---

## Success indicators

Console should show:

```text
HikariPool-1 - Start completed.
Tomcat started on port(s): 8080 (http) with context path '/api/v1'
Started MonexoLenderServiceApplication
```

Test:

```bash
curl http://localhost:8080/api/v1/getAppVersion
```

---

## Build WAR (deployment only)

```bash
mvn clean package -DskipTests
```

Output: `target/monexo-service-v1.war`

Note: `maven-war-plugin` may have a placeholder `webappDirectory` — fix before production deploy. For local dev, use `spring-boot:run` instead.

---

## Permanent Java 8 (optional)

Add to `~/.zshrc`:

```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 1.8)
export PATH="$JAVA_HOME/bin:$PATH"
```

Then `source ~/.zshrc`.

---

## External dependencies for full flows

Local app starts with MySQL only. These need network/credentials for end-to-end testing:

- Salesforce (signup verify, marketplace)
- Tartan/Karza (PAN validate)
- Cashfree / LotusPay (payments, SIP)
- NetCore SMS (OTP delivery)
- SMTP (email OTP)

PAN OTP may be read from MySQL `pan_details.otp` if SMS does not arrive locally.
