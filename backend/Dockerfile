FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /workspace
COPY pom.xml .
RUN mvn -B -q dependency:go-offline
COPY src ./src
RUN mvn -B -q clean package

FROM eclipse-temurin:21-jre
WORKDIR /app
RUN apt-get update && apt-get install -y --no-install-recommends curl && rm -rf /var/lib/apt/lists/* && useradd --system --uid 10001 appuser && mkdir -p /app/uploads && chown -R 10001:10001 /app/uploads
COPY --from=build /workspace/target/*.jar /app/app.jar
USER 10001
EXPOSE 8080
ENV SERVER_PORT=8080
ENV APP_UPLOAD_DIR=/app/uploads
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
