CREATE TABLE IF NOT EXISTS usuarios (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    correo VARCHAR(100) NOT NULL UNIQUE,
    hash_contrasena VARCHAR(500) NOT NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    cuenta_no_bloqueada BOOLEAN NOT NULL DEFAULT TRUE,
    ultimo_cambio_contrasena DATETIME NULL,
    fecha_caducidad_contrasena DATETIME NULL,
    intentos_fallidos INT DEFAULT 0,
    correo_verificado BOOLEAN NOT NULL DEFAULT FALSE,
    debe_cambiar_contrasena BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE TABLE IF NOT EXISTS establecimientos (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    direccion VARCHAR(200) NOT NULL,
    nombre VARCHAR(100) NOT NULL,
    aforo_maximo INT NOT NULL CHECK (aforo_maximo > 0),
    id_usuario BIGINT NOT NULL,
    CONSTRAINT fk_establecimiento_usuario FOREIGN KEY (id_usuario) REFERENCES usuarios(id),
    UNIQUE (nombre, direccion)
);

CREATE TABLE IF NOT EXISTS tipos_entrada (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    numero INT NOT NULL CHECK (numero > 0),
    nombre VARCHAR(100) NOT NULL,
    precio_referencia DECIMAL(10,2) NOT NULL CHECK (precio_referencia >= 0),
    cupo INT NULL CHECK (cupo > 0),
    id_establecimiento BIGINT NOT NULL,
    UNIQUE (id_establecimiento, numero),
    FOREIGN KEY (id_establecimiento) REFERENCES establecimientos(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS perfiles_usuario (

    id_usuario BIGINT NOT NULL,
    nombre      VARCHAR(60)  NOT NULL,
    apellidos       VARCHAR(80)  NOT NULL,

    telefono    VARCHAR(30)  NULL,

    imagen_perfil   VARCHAR(255) NULL,

    biografia             VARCHAR(500) NULL,
    idioma          VARCHAR(10)  NULL,
    fecha_creacion      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
                                    ON UPDATE CURRENT_TIMESTAMP,

    CONSTRAINT pk_perfiles_usuario PRIMARY KEY (id_usuario),

    CONSTRAINT fk_perfiles_usuario_usuario
        FOREIGN KEY (id_usuario)
        REFERENCES usuarios(id)
        ON DELETE CASCADE
        ON UPDATE CASCADE
);

CREATE TABLE IF NOT EXISTS roles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,

    nombre VARCHAR(50) NOT NULL UNIQUE,

    nombre_visible VARCHAR(100) NOT NULL,

    descripcion VARCHAR(255) NULL
);

CREATE TABLE IF NOT EXISTS usuario_roles (
    id_usuario BIGINT NOT NULL,
    id_rol BIGINT NOT NULL,

    CONSTRAINT pk_usuario_roles PRIMARY KEY (id_usuario, id_rol),

    CONSTRAINT fk_usuario_roles_usuario
        FOREIGN KEY (id_usuario)
        REFERENCES usuarios(id)
        ON DELETE CASCADE
        ON UPDATE CASCADE,

    CONSTRAINT fk_usuario_roles_rol
        FOREIGN KEY (id_rol)
        REFERENCES roles(id)
        ON DELETE CASCADE
        ON UPDATE CASCADE
);

CREATE TABLE IF NOT EXISTS password_reset_tokens (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    token_hash VARCHAR(64) NOT NULL,
    expires_at DATETIME NOT NULL,
    used_at DATETIME NULL,
    created_at DATETIME NOT NULL,
    request_ip VARCHAR(45) NULL,
    user_agent VARCHAR(255) NULL,
    CONSTRAINT fk_prt_user FOREIGN KEY (user_id) REFERENCES usuarios(id) ON DELETE CASCADE,
    INDEX idx_prt_user_id (user_id),
    UNIQUE INDEX idx_prt_token_hash (token_hash),
    INDEX idx_prt_expires_at (expires_at)
);
