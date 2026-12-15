FROM maven:3-eclipse-temurin-21 AS build
WORKDIR /build

COPY pom.xml ./
COPY src/ ./src/
RUN mvn --batch-mode --no-transfer-progress clean verify

FROM eclipse-temurin:21-jre-jammy AS runtime
WORKDIR /app

# data dir for bank service data saving and loading
RUN mkdir data && chown 10001:10001 /app /app/data
COPY --from=build /build/target/*-all.jar bank.jar

USER 10001:10001
ENTRYPOINT ["java", "-jar", "bank.jar"]
