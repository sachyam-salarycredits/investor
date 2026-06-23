#!/usr/bin/env bash
set -euo pipefail

# Run Monexo middleware locally without building a WAR.
# Requires: Java 8, Maven, local MySQL for the dev profile.

export JAVA_HOME="${JAVA_HOME:-$(/usr/libexec/java_home -v 1.8)}"
export PATH="$JAVA_HOME/bin:$PATH"

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

PROFILE="${1:-dev}"

# Override DB settings without editing application.yml
export SPRING_PROFILES_ACTIVE="$PROFILE"
export SPRING_DATASOURCE_URL="${SPRING_DATASOURCE_URL:-jdbc:mysql://localhost:3306/monexo?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true}"
export SPRING_DATASOURCE_USERNAME="${SPRING_DATASOURCE_USERNAME:-root}"
export SPRING_DATASOURCE_PASSWORD="${SPRING_DATASOURCE_PASSWORD:-}"

if [ -z "$SPRING_DATASOURCE_PASSWORD" ]; then
  echo "MySQL password is not set."
  echo "Set it once in your terminal, then rerun:"
  echo "  export SPRING_DATASOURCE_PASSWORD='your_mysql_root_password'"
  echo "  ./run-local.sh dev"
  exit 1
fi

echo "Using Java:"
java -version

echo ""
echo "Compiling (skip tests)..."
mvn clean compile -DskipTests

echo ""
echo "Starting app with profile: $PROFILE"
echo "Base URL: http://localhost:8080/api/v1/"
echo "Smoke test: http://localhost:8080/api/v1/getAppVersion"
echo ""

mvn spring-boot:run -DskipTeststarget/monexo-service-v1.war
