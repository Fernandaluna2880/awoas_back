-- =====================================================================
-- GeoTour - Esquema relacional (PostgreSQL 16)
-- Definición canónica para destinos de Mexico, reservas con horario/cupo
-- y autenticación con 2FA opcional.
-- =====================================================================

CREATE TABLE IF NOT EXISTS roles (
    id      BIGSERIAL PRIMARY KEY,
    nombre  VARCHAR(20) NOT NULL,
    CONSTRAINT uk_roles_nombre UNIQUE (nombre)
);

CREATE TABLE IF NOT EXISTS usuarios (
    id                 BIGSERIAL PRIMARY KEY,
    nombre_completo    VARCHAR(150) NOT NULL,
    email              VARCHAR(150) NOT NULL,
    telefono           VARCHAR(20),
    password           VARCHAR(255) NOT NULL,
    rol_id             BIGINT NOT NULL,
    two_factor_enabled BOOLEAN NOT NULL DEFAULT FALSE,
    two_factor_secret  VARCHAR(512),
    CONSTRAINT uk_usuarios_email UNIQUE (email),
    CONSTRAINT fk_usuarios_rol FOREIGN KEY (rol_id) REFERENCES roles(id)
);

CREATE INDEX IF NOT EXISTS idx_usuarios_rol ON usuarios(rol_id);

CREATE TABLE IF NOT EXISTS destinos (
    id                    BIGSERIAL PRIMARY KEY,
    nombre                VARCHAR(150) NOT NULL,
    estado_mexico         VARCHAR(80) NOT NULL,
    ciudad_municipio      VARCHAR(120) NOT NULL,
    descripcion           VARCHAR(2000) NOT NULL,
    descripcion_experiencia VARCHAR(500),
    duracion_minutos      INTEGER NOT NULL DEFAULT 120,
    categoria             VARCHAR(100) NOT NULL,
    latitud               DOUBLE PRECISION NOT NULL,
    longitud              DOUBLE PRECISION NOT NULL,
    precio_base           NUMERIC(12,2) NOT NULL,
    capacidad_por_horario INTEGER NOT NULL,
    horarios_disponibles  VARCHAR(500) NOT NULL,
    imagen_principal      VARCHAR(500),
    activo                BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT ck_destinos_latitud CHECK (latitud BETWEEN 14.5 AND 32.8),
    CONSTRAINT ck_destinos_longitud CHECK (longitud BETWEEN -118.5 AND -86.5)
);

CREATE INDEX IF NOT EXISTS idx_destinos_nombre ON destinos(nombre);
CREATE INDEX IF NOT EXISTS idx_destinos_estado ON destinos(estado_mexico);
CREATE INDEX IF NOT EXISTS idx_destinos_categoria ON destinos(categoria);

CREATE TABLE IF NOT EXISTS destino_imagenes (
    destino_id   BIGINT NOT NULL,
    imagen_url   VARCHAR(500) NOT NULL,
    imagen_orden INTEGER NOT NULL,
    PRIMARY KEY (destino_id, imagen_orden),
    CONSTRAINT fk_destino_imagenes FOREIGN KEY (destino_id) REFERENCES destinos(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS reservas (
    id                BIGSERIAL PRIMARY KEY,
    codigo_reserva    VARCHAR(30) NOT NULL,
    usuario_id        BIGINT NOT NULL,
    destino_id        BIGINT NOT NULL,
    fecha_reserva     DATE NOT NULL,
    hora_inicio       TIME NOT NULL,
    numero_asistentes INTEGER NOT NULL,
    precio_total      NUMERIC(12,2) NOT NULL,
    monto_reembolso   NUMERIC(12,2) NOT NULL DEFAULT 0,
    notas_especiales  VARCHAR(1000),
    estado            VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE',
    fecha_creacion    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_reservas_codigo UNIQUE (codigo_reserva),
    CONSTRAINT ck_reservas_asistentes CHECK (numero_asistentes > 0),
    CONSTRAINT fk_reservas_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios(id),
    CONSTRAINT fk_reservas_destino FOREIGN KEY (destino_id) REFERENCES destinos(id)
);

CREATE INDEX IF NOT EXISTS idx_reservas_usuario ON reservas(usuario_id);
CREATE INDEX IF NOT EXISTS idx_reservas_destino_fecha ON reservas(destino_id, fecha_reserva);
CREATE INDEX IF NOT EXISTS idx_reservas_codigo ON reservas(codigo_reserva);

CREATE TABLE IF NOT EXISTS resenas (
    id             BIGSERIAL PRIMARY KEY,
    usuario_id     BIGINT NOT NULL,
    destino_id     BIGINT NOT NULL,
    calificacion   INTEGER NOT NULL,
    comentario     VARCHAR(1000) NOT NULL,
    fecha_creacion TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_resenas_usuario_destino UNIQUE (usuario_id, destino_id),
    CONSTRAINT ck_resenas_calificacion CHECK (calificacion BETWEEN 1 AND 5),
    CONSTRAINT fk_resenas_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios(id),
    CONSTRAINT fk_resenas_destino FOREIGN KEY (destino_id) REFERENCES destinos(id)
);

CREATE INDEX IF NOT EXISTS idx_resenas_destino ON resenas(destino_id);

CREATE TABLE IF NOT EXISTS recuperacion_2fa (
    id             BIGSERIAL PRIMARY KEY,
    usuario_id     BIGINT NOT NULL,
    codigo_hash    VARCHAR(100) NOT NULL,
    usado          BOOLEAN NOT NULL DEFAULT FALSE,
    fecha_creacion TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_recuperacion_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios(id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_recuperacion_usuario ON recuperacion_2fa(usuario_id);
