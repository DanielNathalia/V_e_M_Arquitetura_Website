# Build do aplicativo.
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn -B clean package -DskipTests

# Runtime compatível com o webapp-runner baseado em Tomcat 9.
FROM eclipse-temurin:21-jre
WORKDIR /app
ENV PORT=8080
COPY --from=build /app/target/traco_dois.war /app/app.war
COPY --from=build /app/target/dependency/webapp-runner.jar /app/webapp-runner.jar
EXPOSE 8080
ENTRYPOINT ["sh", "-c", "java -jar /app/webapp-runner.jar --port ${PORT:-8080} /app/app.war"]
