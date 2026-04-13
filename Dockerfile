FROM maven:3.9.8-eclipse-temurin-17 AS build

WORKDIR /build
COPY pom.xml .

RUN mvn -B dependency:go-offline -Dmaven.test.skip=true -Dmaven.wagon.http.retryHandler.count=5

COPY src ./src

RUN mvn -B clean package -Dmaven.test.skip=true -Dmaven.wagon.http.retryHandler.count=5

FROM eclipse-temurin:17-jre

WORKDIR /app
COPY --from=build /build/target/order-fulfillment-service-0.0.1-SNAPSHOT.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
