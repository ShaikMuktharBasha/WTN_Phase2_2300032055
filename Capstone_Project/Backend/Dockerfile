FROM maven:3.9.11-eclipse-temurin-17 AS build
ARG SERVICE
WORKDIR /app
COPY . .
RUN mvn -B -pl "${SERVICE}" -am -DskipTests package && cp "${SERVICE}/target/${SERVICE}-1.0.0.jar" /service.jar

FROM eclipse-temurin:17-jre-jammy
RUN apt-get update && apt-get install -y --no-install-recommends curl && rm -rf /var/lib/apt/lists/* \
    && useradd --system --uid 10001 portal
USER portal
COPY --from=build /service.jar /app.jar
ENTRYPOINT ["java","-XX:MaxRAMPercentage=65","-jar","/app.jar"]
