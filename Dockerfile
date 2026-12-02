# =====================================================================
# GeoTour API - imagen de produccion para Railway
# =====================================================================

# ---- Etapa 1: compilar con Maven ----
FROM maven:3.9-eclipse-temurin-17 AS build

WORKDIR /app

COPY pom.xml ./
COPY .mvn/ .mvn/
COPY mvnw ./
COPY src ./src

RUN chmod +x mvnw && ./mvnw -B -q clean package -DskipTests


# ---- Etapa 2: runtime liviano ----
FROM eclipse-temurin:17-jre

WORKDIR /app

ENV TZ=UTC

COPY --from=build /app/target/geotour-api-1.0.0.jar app.jar

# Railway inyecta PORT; application.yml lo lee. Fallback local: 8080.
EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
