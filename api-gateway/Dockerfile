FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

# Copy the pre-built jar produced by running Maven locally (run 'mvn -DskipTests package' first)
COPY target/*.jar app.jar

# Expose the port
EXPOSE 8080

# Run the application
ENTRYPOINT ["java", "-jar", "app.jar"]
