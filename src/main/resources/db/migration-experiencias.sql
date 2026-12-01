-- =====================================================================
-- GeoTour - Migracion manual para experiencias turisticas y reembolsos.
-- En una BD vacia no hace falta: schema.sql ya incluye estas columnas.
-- Aplicar este script en bases existentes antes de desplegar (produccion
-- usa ddl-auto=validate). Hibernate update no rellena valores derivados.
-- =====================================================================

ALTER TABLE destinos
    ADD COLUMN IF NOT EXISTS descripcion_experiencia VARCHAR(500);

ALTER TABLE destinos
    ADD COLUMN IF NOT EXISTS duracion_minutos INTEGER NOT NULL DEFAULT 120;

-- Las experiencias que ya existian heredan un resumen de su descripcion.
UPDATE destinos
SET descripcion_experiencia = CASE
    WHEN length(descripcion) > 500 THEN left(descripcion, 497) || '...'
    ELSE descripcion
    END
WHERE descripcion_experiencia IS NULL OR btrim(descripcion_experiencia) = '';

ALTER TABLE reservas
    ADD COLUMN IF NOT EXISTS monto_reembolso NUMERIC(12,2) NOT NULL DEFAULT 0;
