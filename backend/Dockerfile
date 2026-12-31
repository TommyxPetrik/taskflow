# Stage 1 - Build
FROM maven:3.9-eclipse-temurin-17-alpine AS build

WORKDIR /app

COPY .mvn .mvn
COPY mvnw pom.xml ./
COPY src ./src

RUN sed -i 's/\r$//' mvnw && chmod +x mvnw

RUN ./mvnw -B clean package -DskipTests


# Stage 2 - Runtime
FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

RUN apk add --no-cache curl

COPY --from=build /app/target/backend-0.0.1-SNAPSHOT.jar app.jar

USER 10001:10001

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]