FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
# Dependencies first, so code changes don't download them again
COPY pom.xml .
RUN mvn -B dependency:go-offline
COPY src src
# Tests run in CI; Testcontainers can't run inside an image build here
RUN mvn -B package -DskipTests

FROM eclipse-temurin:21-jre
WORKDIR /app
RUN useradd --system --uid 10001 app
USER app
COPY --from=build /app/target/*.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]
