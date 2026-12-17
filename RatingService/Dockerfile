FROM eclipse-temurin:21-jre
WORKDIR /app
COPY target/*.jar app.jar
COPY opentelemetry-javaagent.jar /otel/opentelemetry-javaagent.jar
EXPOSE 8084
ENTRYPOINT ["java", "-jar", "app.jar"]