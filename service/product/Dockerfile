FROM maven:3.9-eclipse-temurin-25 AS build
WORKDIR /app

COPY pom.xml .
COPY service/order/pom.xml   service/order/pom.xml
COPY service/notify/pom.xml  service/notify/pom.xml
COPY service/product/pom.xml service/product/pom.xml
COPY service/gateway/pom.xml service/gateway/pom.xml
COPY service/eureka/pom.xml  service/eureka/pom.xml

RUN mvn -q -B -pl service/product dependency:go-offline

COPY service/product/src service/product/src
RUN mvn -q -B -pl service/product -DskipTests package

FROM eclipse-temurin:25-jre
WORKDIR /app
COPY --from=build /app/service/product/target/product-1.0-SNAPSHOT.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]