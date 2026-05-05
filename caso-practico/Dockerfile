# Stage 1: Build
FROM eclipse-temurin:17-jdk-alpine AS builder

WORKDIR /app

# Copy Maven wrapper and pom first for dependency caching
COPY pom.xml .
COPY src ./src

# Install Maven
RUN apk add --no-cache maven

# Build the application
RUN mvn -B clean package -DskipTests -q

# Stage 2: Runtime
FROM eclipse-temurin:17-jre-alpine AS runtime

# Install curl for HEALTHCHECK
RUN apk add --no-cache curl

# Create non-root user
RUN addgroup -g 1000 payments && \
    adduser -u 1000 -G payments -s /bin/sh -D payments

WORKDIR /app

# Copy artifact from builder stage
COPY --from=builder /app/target/payments-service-*.jar app.jar

# Set ownership
RUN chown -R payments:payments /app

USER payments

EXPOSE 8080

HEALTHCHECK --interval=30s --timeout=10s --start-period=60s --retries=3 \
  CMD curl -f http://localhost:8080/actuator/health || exit 1

ENTRYPOINT ["java", \
  "-XX:+UseContainerSupport", \
  "-XX:MaxRAMPercentage=75.0", \
  "-Djava.security.egd=file:/dev/./urandom", \
  "-jar", "app.jar"]
