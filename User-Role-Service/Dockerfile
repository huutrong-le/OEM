FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

# Copy pre-built jar (build locally first: 'mvn -DskipTests package')
COPY target/*.jar app.jar

EXPOSE 8083

ENTRYPOINT ["java", "-jar", "app.jar"]
