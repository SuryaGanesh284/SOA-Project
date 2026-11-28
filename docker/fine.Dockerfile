# Multi-stage Cloud Dockerfile for Fine & Settlement Service (Render PaaS)
FROM maven:3.9.6-eclipse-temurin-21-alpine AS builder
WORKDIR /workspace

COPY Backend/pom.xml Backend/pom.xml
COPY Backend/eureka-server/pom.xml Backend/eureka-server/pom.xml
COPY Backend/api-gateway/pom.xml Backend/api-gateway/pom.xml
COPY Backend/auth-service/pom.xml Backend/auth-service/pom.xml
COPY Backend/book-service/pom.xml Backend/book-service/pom.xml
COPY Backend/borrow-service/pom.xml Backend/borrow-service/pom.xml
COPY Backend/fine-service/pom.xml Backend/fine-service/pom.xml

COPY Backend/fine-service/src Backend/fine-service/src

RUN mvn -f Backend/pom.xml clean package -pl Backend/fine-service -am -DskipTests

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=builder /workspace/Backend/fine-service/target/fine-service-1.0.0-SNAPSHOT.jar app.jar

ENV JAVA_OPTS="-XX:+UseSerialGC -Xss256k -XX:MaxRAMPercentage=75.0 -Xmx256m"
EXPOSE 8084
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
