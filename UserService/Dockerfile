FROM eclipse-temurin:21-jre

WORKDIR /app

COPY target/*.jar app.jar

# Include OpenTelemetry Java Agent
COPY opentelemetry-javaagent.jar /otel/opentelemetry-javaagent.jar

EXPOSE 8086

ENTRYPOINT ["java", "-jar", "app.jar"]