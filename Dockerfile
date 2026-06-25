FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /build
COPY pom.xml .
COPY src ./src
RUN mvn -q clean package

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /build/target/uno.jar uno.jar
ENTRYPOINT ["java", "-jar", "uno.jar"]
