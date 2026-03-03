# ============================================================
# Dockerfile — LMS1 Leave Management System
# Multi-stage build: Maven build → Lightweight JRE runtime
# ============================================================

# ---------- Stage 1: Build ----------
FROM maven:3.9-eclipse-temurin-17-alpine AS build

WORKDIR /app

# Copy pom.xml first (leverage Docker layer caching for dependencies)
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copy source code and build the application
COPY src ./src
RUN mvn clean package -DskipTests -B

# ---------- Stage 2: Runtime ----------
FROM eclipse-temurin:17-jre-alpine

LABEL maintainer="LMS1 Team"
LABEL description="LeaveFlow — Leave Management System"
LABEL version="1.0"

WORKDIR /app

# Create non-root user for security
RUN addgroup -S lmsgroup && adduser -S lmsuser -G lmsgroup

# Copy the built JAR from the build stage
COPY --from=build /app/target/*.jar app.jar

# Set ownership
RUN chown -R lmsuser:lmsgroup /app

# Switch to non-root user
USER lmsuser

# Expose port 8080
EXPOSE 8080

# Health check
HEALTHCHECK --interval=30s --timeout=10s --start-period=40s --retries=3 \
  CMD wget --quiet --tries=1 --spider http://localhost:8080/api/employees || exit 1

# JVM optimizations for containers
ENV JAVA_OPTS="-Xmx256m -Xms128m -XX:+UseG1GC -XX:+UseContainerSupport"

# Run the application
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
