# =====================================================================
# GeoTour API - imagen de producción (multi-stage) para Railway / EC2
# =====================================================================

# ---- Etapa 1: compilar con Maven ----
FROM maven:3.9-eclipse-temurin-17 AS build

WORKDIR /app

# Capa de dependencias (cacheable cuando no cambia pom.xml)
COPY pom.xml ./
COPY .mvn/ .mvn/
COPY mvnw ./
RUN chmod +x mvnw && ./mvnw -B -ntp dependency:go-offline -DskipTests || true

# Código fuente y empaquetado
COPY src ./src
RUN ./mvnw -B -ntp clean package -DskipTests


# ---- Etapa 2: runtime liviano ----
FROM eclipse-temurin:17-jre

WORKDIR /app

ENV TZ=UTC

# curl se usa para healthcheck de contenedor
RUN apt-get update \
    && apt-get install -y --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/*

COPY --from=build /app/target/geotour-api-1.0.0.jar app.jar

# Puerto por defecto; plataformas como Railway/EC2 pueden sobreescribir con PORT/SERVER_PORT.
EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
