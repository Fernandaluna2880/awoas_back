-- =====================================================================
-- GeoTour - Migracion manual para bases de datos creadas antes de 2FA.
-- En una BD vacia no hace falta: schema.sql ya incluye estas columnas.
-- Hibernate (ddl-auto=update) no puede anadir two_factor_enabled NOT NULL
-- cuando la tabla usuarios ya tiene filas, por eso se ejecuta este script.
-- =====================================================================

ALTER TABLE usuarios
    ADD COLUMN IF NOT EXISTS two_factor_enabled BOOLEAN NOT NULL DEFAULT FALSE;

ALTER TABLE usuarios
    ADD COLUMN IF NOT EXISTS two_factor_secret VARCHAR(512);

CREATE TABLE IF NOT EXISTS recuperacion_2fa (
    id              BIGSERIAL PRIMARY KEY,
    usuario_id      BIGINT NOT NULL,
    codigo_hash     VARCHAR(100) NOT NULL,
    usado           BOOLEAN NOT NULL DEFAULT FALSE,
    fecha_creacion  TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_recuperacion_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios (id)
);

CREATE INDEX IF NOT EXISTS idx_recuperacion_usuario
    ON recuperacion_2fa (usuario_id);
