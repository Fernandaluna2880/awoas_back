-- Los roles, usuarios y destinos los siembra DataSeeder al iniciar la API.
-- Este script solo garantiza los roles cuando la base se inicializa con Docker.
INSERT INTO roles (nombre)
VALUES ('ROLE_ADMIN'), ('ROLE_USER')
ON CONFLICT (nombre) DO NOTHING;
