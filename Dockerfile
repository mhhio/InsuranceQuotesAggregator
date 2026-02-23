# ── Stage 1: Build ────────────────────────────────────────────────────────────
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app

# Copy POM first and resolve dependencies as a separate layer.
# This layer is cached as long as pom.xml does not change.
COPY pom.xml .
RUN mvn dependency:go-offline -q

# Copy source and package the fat JAR (tests run separately in CI)
COPY src ./src
RUN mvn package -DskipTests -q

# ── Stage 2: Runtime ──────────────────────────────────────────────────────────
# eclipse-temurin:17-jre-alpine is amd64-only; jammy is multi-arch (amd64 + arm64)
FROM eclipse-temurin:17-jre-jammy AS runtime
WORKDIR /app

COPY --from=build /app/target/*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
