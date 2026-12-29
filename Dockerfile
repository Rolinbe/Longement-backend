# Build stage : compilation avec Maven et Java 21
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

COPY pom.xml ./
COPY .mvn/ .mvn/
RUN mvn -B -ntp dependency:go-offline

COPY src/ src/
RUN mvn -B -ntp -DskipTests package

# Runtime stage : image légère avec Java 21 uniquement
FROM eclipse-temurin:21-jre
WORKDIR /app

RUN groupadd --system app && useradd --system --gid app --home-dir /app app \
    && mkdir -p /app/data/documents \
    && chown -R app:app /app

COPY --from=build --chown=app:app /app/target/gestion-logement-0.0.1-SNAPSHOT.jar /app/app.jar

ENV SERVER_PORT=8080
ENV DOCUMENTS_DIR=/app/data/documents

EXPOSE 8080
USER app

ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75.0", "-jar", "/app/app.jar"]
