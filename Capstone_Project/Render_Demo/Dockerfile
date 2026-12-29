FROM maven:3.9.11-eclipse-temurin-17 AS build
WORKDIR /app
COPY Backend/ Backend/
COPY Render_Demo/ Render_Demo/
RUN mvn -B -s Render_Demo/maven-settings.xml -f Render_Demo/pom.xml -DskipTests package
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/Render_Demo/target/render-demo-1.0.0.jar server.jar
USER 10001
EXPOSE 10000
ENTRYPOINT ["java","-Xms48m","-Xmx224m","-XX:MaxMetaspaceSize=128m","-XX:ActiveProcessorCount=2","-XX:+UseSerialGC","-jar","server.jar"]
