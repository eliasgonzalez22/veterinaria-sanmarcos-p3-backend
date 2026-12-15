-- ==========================================================
-- Modelo de datos de la API Veterinaria San Marcos (referencia)
-- Hibernate crea estas tablas automaticamente (ddl-auto=update).
-- Este script sirve para documentar el modelo y crearlo a mano si se necesita.
-- Motor: MySQL 8
-- ==========================================================
CREATE DATABASE IF NOT EXISTS sanmarcos_usuarios CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE sanmarcos_usuarios;

CREATE TABLE IF NOT EXISTS roles (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    nombre      VARCHAR(30)  NOT NULL,
    descripcion VARCHAR(150) NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_roles_nombre (nombre)
);

CREATE TABLE IF NOT EXISTS usuarios (
    id                  BIGINT       NOT NULL AUTO_INCREMENT,
    nombre              VARCHAR(80)  NOT NULL,
    email               VARCHAR(120) NOT NULL,
    clave_hash          VARCHAR(100) NOT NULL,   -- hash BCrypt, nunca la clave en texto plano
    rol_id              BIGINT       NOT NULL,
    activo              BIT(1)       NOT NULL DEFAULT b'1',
    fecha_creacion      DATETIME(6)  NOT NULL,
    fecha_actualizacion DATETIME(6)  NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_usuarios_email (email),
    CONSTRAINT fk_usuarios_rol FOREIGN KEY (rol_id) REFERENCES roles (id)
);

CREATE TABLE IF NOT EXISTS categorias (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    nombre      VARCHAR(40)  NOT NULL,
    descripcion VARCHAR(150) NULL,
    activo      BIT(1)       NOT NULL DEFAULT b'1',
    PRIMARY KEY (id),
    UNIQUE KEY uk_categorias_nombre (nombre)
);

CREATE TABLE IF NOT EXISTS servicios (
    id           BIGINT       NOT NULL AUTO_INCREMENT,
    codigo       VARCHAR(20)  NOT NULL,
    categoria_id BIGINT       NULL,
    nombre       VARCHAR(100) NOT NULL,
    especie      VARCHAR(40)  NOT NULL,
    duracion     INT          NOT NULL,              -- minutos
    precio       INT          NOT NULL,              -- pesos chilenos
    obs          VARCHAR(255) NULL,
    activo       BIT(1)       NOT NULL DEFAULT b'1',
    PRIMARY KEY (id),
    UNIQUE KEY uk_servicios_codigo (codigo),
    CONSTRAINT fk_servicios_categoria FOREIGN KEY (categoria_id) REFERENCES categorias (id)
);

CREATE TABLE IF NOT EXISTS mascotas (
    id               BIGINT       NOT NULL AUTO_INCREMENT,
    dueno_id         BIGINT       NOT NULL,
    nombre           VARCHAR(60)  NOT NULL,
    especie          VARCHAR(40)  NOT NULL,
    raza             VARCHAR(60)  NULL,
    sexo             VARCHAR(10)  NULL,               -- MACHO | HEMBRA
    fecha_nacimiento DATE         NULL,
    peso_kg          DOUBLE       NULL,
    observaciones    VARCHAR(255) NULL,
    activo           BIT(1)       NOT NULL DEFAULT b'1',
    fecha_registro   DATETIME(6)  NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_mascotas_dueno FOREIGN KEY (dueno_id) REFERENCES usuarios (id)
);

CREATE TABLE IF NOT EXISTS citas (
    id                  BIGINT       NOT NULL AUTO_INCREMENT,
    dueno_id            BIGINT       NOT NULL,
    servicio_id         BIGINT       NOT NULL,
    mascota_id          BIGINT       NULL,
    mascota_nombre      VARCHAR(60)  NOT NULL,       -- copia al momento de agendar
    mascota_especie     VARCHAR(40)  NOT NULL,
    mascota_raza        VARCHAR(60)  NULL,
    fecha_hora          DATETIME(6)  NOT NULL,       -- bloques de 30 minutos, 09:00 a 18:30
    motivo              VARCHAR(255) NULL,
    estado              VARCHAR(20)  NOT NULL,       -- PENDIENTE | CONFIRMADA | REPROGRAMADA | ATENDIDA | CANCELADA
    observacion_clinica VARCHAR(255) NULL,
    fecha_creacion      DATETIME(6)  NULL,
    PRIMARY KEY (id),
    KEY idx_citas_fecha_hora (fecha_hora),
    CONSTRAINT fk_citas_dueno FOREIGN KEY (dueno_id) REFERENCES usuarios (id),
    CONSTRAINT fk_citas_servicio FOREIGN KEY (servicio_id) REFERENCES servicios (id),
    CONSTRAINT fk_citas_mascota FOREIGN KEY (mascota_id) REFERENCES mascotas (id)
);

CREATE TABLE IF NOT EXISTS atenciones (
    id                BIGINT       NOT NULL AUTO_INCREMENT,
    mascota_id        BIGINT       NOT NULL,
    cita_id           BIGINT       NULL,
    fecha             DATETIME(6)  NOT NULL,
    diagnostico       VARCHAR(500) NOT NULL,
    tratamiento       VARCHAR(500) NULL,
    medicamentos      VARCHAR(500) NULL,
    peso_kg           DOUBLE       NULL,
    proximo_control   DATE         NULL,
    registrado_por_id BIGINT       NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_atenciones_mascota FOREIGN KEY (mascota_id) REFERENCES mascotas (id),
    CONSTRAINT fk_atenciones_cita FOREIGN KEY (cita_id) REFERENCES citas (id),
    CONSTRAINT fk_atenciones_usuario FOREIGN KEY (registrado_por_id) REFERENCES usuarios (id)
);

CREATE TABLE IF NOT EXISTS vacunas (
    id                BIGINT       NOT NULL AUTO_INCREMENT,
    mascota_id        BIGINT       NOT NULL,
    atencion_id       BIGINT       NULL,
    nombre            VARCHAR(80)  NOT NULL,
    fecha_aplicacion  DATE         NOT NULL,
    fecha_vencimiento DATE         NOT NULL,
    lote              VARCHAR(40)  NULL,
    registrado_por_id BIGINT       NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_vacunas_mascota FOREIGN KEY (mascota_id) REFERENCES mascotas (id),
    CONSTRAINT fk_vacunas_atencion FOREIGN KEY (atencion_id) REFERENCES atenciones (id),
    CONSTRAINT fk_vacunas_usuario FOREIGN KEY (registrado_por_id) REFERENCES usuarios (id)
);

INSERT IGNORE INTO roles (nombre, descripcion) VALUES
    ('ADMINISTRADOR', 'Gestiona el sistema completo, usuarios y roles'),
    ('RECEPCIONISTA', 'Personal de la clinica: ve, confirma y reagenda citas'),
    ('DUENO',         'Dueno de mascota: solicita citas y ve solo lo suyo');

-- Consultas utiles para mostrar en la presentacion:
-- SELECT u.id, u.nombre, u.email, r.nombre AS rol, u.activo, LEFT(u.clave_hash, 20) AS hash
--   FROM usuarios u JOIN roles r ON r.id = u.rol_id;
-- SELECT c.id, c.fecha_hora, c.estado, m.nombre AS mascota, u.nombre AS dueno
--   FROM citas c JOIN usuarios u ON u.id = c.dueno_id LEFT JOIN mascotas m ON m.id = c.mascota_id;
-- SELECT m.nombre, v.nombre AS vacuna, v.fecha_vencimiento FROM vacunas v JOIN mascotas m ON m.id = v.mascota_id;
-- El catalogo inicial (6 categorias y 31 servicios) lo carga DataInitializer al iniciar si las tablas estan vacias.
