#!/bin/bash
# Helper script to run the Corporate Travel Management System
# Sets JAVA_HOME to the Homebrew-installed JDK 17 (required by Spring Boot 3.x)

JDK17_HOME="/opt/homebrew/Cellar/openjdk@17/17.0.18/libexec/openjdk.jdk/Contents/Home"

if [ ! -d "$JDK17_HOME" ]; then
  echo "❌ JDK 17 not found at $JDK17_HOME"
  echo "Install with: /opt/homebrew/bin/brew install openjdk@17"
  exit 1
fi

export JAVA_HOME="$JDK17_HOME"
echo "✅ Using Java: $($JAVA_HOME/bin/java -version 2>&1 | head -1)"

case "$1" in
  "run")
    echo "🚀 Starting application..."
    ./mvnw spring-boot:run
    ;;
  "build")
    echo "🔨 Building..."
    ./mvnw clean package -DskipTests
    ;;
  "compile")
    echo "🔧 Compiling..."
    ./mvnw clean compile
    ;;
  *)
    echo "Usage: ./run.sh [run|build|compile]"
    echo ""
    echo "  run     - Start the Spring Boot application"
    echo "  build   - Package as JAR (skip tests)"
    echo "  compile - Compile only"
    echo ""
    echo "Database: MySQL 8 required at localhost:3306"
    echo "  DB Name : corporate_travel_db (auto-created)"
    echo "  Username: root"
    echo "  Password: root"
    echo ""
    echo "After start:"
    echo "  Swagger UI : http://localhost:8080/swagger-ui.html"
    echo "  API Docs   : http://localhost:8080/api-docs"
    ;;
esac
