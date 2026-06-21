# syntax=docker/dockerfile:1

# --- Stage 1: build the jar ---
FROM eclipse-temurin:21-jdk AS build
WORKDIR /workspace

# Copy the Maven wrapper and pom first so dependency resolution is layer-cached.
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN chmod +x mvnw && ./mvnw -B dependency:go-offline

# Copy sources and build (tests run in CI, not in the image build).
COPY src/ src/
RUN ./mvnw -B clean package -DskipTests

# --- Stage 2: runtime ---
FROM eclipse-temurin:21-jre AS runtime
WORKDIR /app

# The Spring Boot jar (there is exactly one non-plain jar in target/).
COPY --from=build /workspace/target/backend-0.0.1-SNAPSHOT.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
