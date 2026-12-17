FROM eclipse-temurin:21-jre

WORKDIR /myapp

COPY target/HotelService-0.0.1-SNAPSHOT.jar app.jar

COPY opentelemetry-javaagent.jar /otel/opentelemetry-javaagent.jar

EXPOSE 8082

ENTRYPOINT ["java","-jar","app.jar"]

