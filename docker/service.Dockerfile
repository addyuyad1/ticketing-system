FROM maven:3.9.9-eclipse-temurin-21 AS builder

ARG MODULE_NAME

WORKDIR /workspace
COPY . .
RUN mvn -pl ${MODULE_NAME} -am clean package -DskipTests

FROM eclipse-temurin:21-jre

ARG MODULE_NAME

WORKDIR /app
COPY --from=builder /workspace/${MODULE_NAME}/target/${MODULE_NAME}-1.0.0-SNAPSHOT.jar app.jar

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
