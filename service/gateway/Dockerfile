FROM maven:3.9-eclipse-temurin-25 AS build
WORKDIR /app

COPY pom.xml .
COPY service/order/pom.xml   service/order/pom.xml
COPY service/notify/pom.xml  service/notify/pom.xml
COPY service/product/pom.xml service/product/pom.xml
COPY service/gateway/pom.xml service/gateway/pom.xml
COPY service/eureka/pom.xml  service/eureka/pom.xml

RUN mvn -q -B -pl service/gateway dependency:go-offline

COPY service/gateway/src service/gateway/src
RUN mvn -q -B -pl service/gateway -DskipTests package

FROM eclipse-temurin:25-jre
WORKDIR /app
COPY --from=build /app/service/gateway/target/gateway-1.0-SNAPSHOT.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]
