# Build stage
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app

# Copy source code and build
COPY pom.xml .
COPY src ./src
RUN mvn clean package -DskipTests

# Runtime stage
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

# Create non-root user
RUN addgroup -S spring && adduser -S spring -G spring
USER spring:spring

# Copy the JAR from build stage
COPY --from=build /app/target/*.jar app.jar

# Expose port
EXPOSE 8081

# Environment variables can be set at runtime:
# - SPRING_DATASOURCE_URL
# - SPRING_DATASOURCE_USERNAME  
# - SPRING_DATASOURCE_PASSWORD
# - SPRING_SECURITY_OAUTH2_RESOURCESERVER_JWT_ISSUER_URI
# - SPRING_SECURITY_OAUTH2_RESOURCESERVER_JWT_JWK_SET_URI
# - ENCRYPTION_SECRET_KEY
# See application.yml for defaults and .env.example for reference

# Run the application
ENTRYPOINT ["java", "-jar", "app.jar"]
