# Multi-stage build for Literature Analytics Platform
# Stage 1: Build the application
FROM maven:3.9.6-eclipse-temurin-17-alpine AS builder
LABEL maintainer="Manish Singh Chouhan"
WORKDIR /build-workspace
COPY pom.xml .
COPY src ./src
RUN mvn clean package -DskipTests -B

# Stage 2: Create the runtime image
FROM eclipse-temurin:17-jre-alpine
LABEL application="Literature Analytics Platform"
LABEL version="2.0.0"
WORKDIR /application
COPY --from=builder /build-workspace/target/*.jar literature-analytics.jar
EXPOSE 8080
ENTRYPOINT ["java", "-Xms512m", "-Xmx1024m", "-jar", "literature-analytics.jar"] 