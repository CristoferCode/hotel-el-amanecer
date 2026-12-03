-- =====================================================================
-- HOTEL EL AMANECER · Script de base de datos (H2 / estándar)
-- Generado a partir de los changelogs de Liquibase de JHipster (modelo.jdl)
-- + restricciones CHECK con las validaciones del modelo.
-- Tablas jhi_*: usuarios, perfiles (roles) y la relación muchos a muchos entre ellos.
-- =====================================================================

CREATE SEQUENCE sequence_generator START WITH 1050 INCREMENT BY 50;

CREATE TABLE jhi_user (
    id BIGINT NOT NULL,
    login VARCHAR(50) NOT NULL,
    password_hash VARCHAR(60) NOT NULL,
    first_name VARCHAR(50),
    last_name VARCHAR(50),
    email VARCHAR(191),
    image_url VARCHAR(256),
    activated BOOLEAN NOT NULL,
    lang_key VARCHAR(10),
    activation_key VARCHAR(20),
    reset_key VARCHAR(20),
    created_by VARCHAR(50) NOT NULL,
    created_date TIMESTAMP,
    reset_date TIMESTAMP,
    last_modified_by VARCHAR(50),
    last_modified_date TIMESTAMP,
    CONSTRAINT pk_jhi_user PRIMARY KEY (id),
    CONSTRAINT ux_user_login UNIQUE (login),
    CONSTRAINT ux_user_email UNIQUE (email)
);

CREATE TABLE jhi_authority (
    name VARCHAR(50) NOT NULL,
    CONSTRAINT pk_jhi_authority PRIMARY KEY (name)
);

CREATE TABLE jhi_user_authority (
    user_id BIGINT NOT NULL,
    authority_name VARCHAR(50) NOT NULL,
    CONSTRAINT pk_jhi_user_authority PRIMARY KEY (user_id, authority_name)
);

CREATE TABLE jhi_date_time_wrapper (
    id BIGINT NOT NULL,
    instant TIMESTAMP,
    local_date_time TIMESTAMP,
    offset_date_time TIMESTAMP,
    zoned_date_time TIMESTAMP,
    local_time TIME,
    offset_time TIME,
    local_date DATE,
    CONSTRAINT pk_jhi_date_time_wrapper PRIMARY KEY (id)
);

CREATE TABLE correo_validacion (
    id BIGINT NOT NULL,
    correo VARCHAR(255) NOT NULL,
    codigo_verificacion VARCHAR(6) NOT NULL,
    fecha_expiracion TIMESTAMP NOT NULL,
    intentos INTEGER,
    usuario_creacion VARCHAR(255),
    fecha_creacion TIMESTAMP,
    usuario_modificacion VARCHAR(255),
    fecha_modificacion TIMESTAMP,
    CONSTRAINT pk_correo_validacion PRIMARY KEY (id),
    CONSTRAINT ux_correo_validacion__correo UNIQUE (correo)
);

CREATE TABLE usuario_temporal (
    id BIGINT NOT NULL,
    nombres VARCHAR(255) NOT NULL,
    apellidos VARCHAR(255) NOT NULL,
    correo VARCHAR(255) NOT NULL,
    estado_verificacion VARCHAR(255) NOT NULL,
    usuario_creacion VARCHAR(255),
    fecha_creacion TIMESTAMP,
    usuario_modificacion VARCHAR(255),
    fecha_modificacion TIMESTAMP,
    usuario_id BIGINT,
    correo_validacion_id BIGINT,
    CONSTRAINT pk_usuario_temporal PRIMARY KEY (id),
    CONSTRAINT ux_usuario_temporal__correo UNIQUE (correo),
    CONSTRAINT ux_usuario_temporal__usuario_id UNIQUE (usuario_id),
    CONSTRAINT ux_usuario_temporal__correo_validacion_id UNIQUE (correo_validacion_id)
);

CREATE TABLE usuario (
    id BIGINT NOT NULL,
    nombres VARCHAR(255) NOT NULL,
    apellidos VARCHAR(255) NOT NULL,
    correo VARCHAR(255) NOT NULL,
    estado VARCHAR(255) NOT NULL,
    intentos_fallidos INTEGER NOT NULL,
    usuario_creacion VARCHAR(255),
    fecha_creacion TIMESTAMP,
    usuario_modificacion VARCHAR(255),
    fecha_modificacion TIMESTAMP,
    user_id BIGINT,
    CONSTRAINT pk_usuario PRIMARY KEY (id),
    CONSTRAINT ux_usuario__correo UNIQUE (correo),
    CONSTRAINT ux_usuario__user_id UNIQUE (user_id)
);

CREATE TABLE documento_persona (
    id BIGINT NOT NULL,
    tipo_documento VARCHAR(255) NOT NULL,
    numero_documento VARCHAR(255) NOT NULL,
    fecha_vencimiento DATE,
    usuario_creacion VARCHAR(255),
    fecha_creacion TIMESTAMP,
    usuario_modificacion VARCHAR(255),
    fecha_modificacion TIMESTAMP,
    usuario_temporal_id BIGINT,
    usuario_id BIGINT,
    CONSTRAINT pk_documento_persona PRIMARY KEY (id),
    CONSTRAINT ux_documento_persona__numero_documento UNIQUE (numero_documento)
);

CREATE TABLE telefono_persona (
    id BIGINT NOT NULL,
    codigo_pais VARCHAR(255) NOT NULL,
    numero_telefono VARCHAR(255) NOT NULL,
    usuario_creacion VARCHAR(255),
    fecha_creacion TIMESTAMP,
    usuario_modificacion VARCHAR(255),
    fecha_modificacion TIMESTAMP,
    usuario_temporal_id BIGINT,
    usuario_id BIGINT,
    CONSTRAINT pk_telefono_persona PRIMARY KEY (id),
    CONSTRAINT ux_telefono_persona__numero_telefono UNIQUE (numero_telefono)
);

CREATE TABLE reporte_incidencia (
    id BIGINT NOT NULL,
    tipo_incidencia VARCHAR(255) NOT NULL,
    mensaje VARCHAR(255) NOT NULL,
    estado_revision VARCHAR(255) NOT NULL,
    usuario_creacion VARCHAR(255),
    fecha_creacion TIMESTAMP,
    usuario_modificacion VARCHAR(255),
    fecha_modificacion TIMESTAMP,
    usuario_temporal_id BIGINT,
    usuario_id BIGINT,
    reserva_id BIGINT,
    CONSTRAINT pk_reporte_incidencia PRIMARY KEY (id)
);

CREATE TABLE habitacion (
    id BIGINT NOT NULL,
    tipo_habitacion VARCHAR(255) NOT NULL,
    numero VARCHAR(255) NOT NULL,
    capacidad INTEGER NOT NULL,
    precio_por_noche DECIMAL(21,2) NOT NULL,
    estado VARCHAR(255) NOT NULL,
    fecha_fin_limpieza TIMESTAMP,
    usuario_creacion VARCHAR(255),
    fecha_creacion TIMESTAMP,
    usuario_modificacion VARCHAR(255),
    fecha_modificacion TIMESTAMP,
    CONSTRAINT pk_habitacion PRIMARY KEY (id),
    CONSTRAINT ux_habitacion__numero UNIQUE (numero)
);

CREATE TABLE promocion (
    id BIGINT NOT NULL,
    codigo_promocion VARCHAR(255) NOT NULL,
    descripcion VARCHAR(255) NOT NULL,
    categoria VARCHAR(255) NOT NULL,
    tipo_descuento VARCHAR(255) NOT NULL,
    valor_descuento DECIMAL(21,2) NOT NULL,
    min_noches INTEGER,
    min_huespedes INTEGER,
    fecha_inicio DATE NOT NULL,
    fecha_fin DATE NOT NULL,
    activo BOOLEAN NOT NULL,
    usuario_creacion VARCHAR(255),
    fecha_creacion TIMESTAMP,
    usuario_modificacion VARCHAR(255),
    fecha_modificacion TIMESTAMP,
    CONSTRAINT pk_promocion PRIMARY KEY (id),
    CONSTRAINT ux_promocion__codigo_promocion UNIQUE (codigo_promocion)
);

CREATE TABLE reserva (
    id BIGINT NOT NULL,
    codigo_reserva VARCHAR(255) NOT NULL,
    fecha_entrada DATE NOT NULL,
    hora_entrada VARCHAR(255) NOT NULL,
    fecha_salida DATE NOT NULL,
    hora_salida VARCHAR(255) NOT NULL,
    cantidad_huespedes INTEGER NOT NULL,
    cantidad_noches INTEGER NOT NULL,
    descuento_aplicado DECIMAL(21,2),
    importe_total DECIMAL(21,2) NOT NULL,
    estado VARCHAR(255) NOT NULL,
    fecha_hora_check_in TIMESTAMP,
    fecha_hora_check_out TIMESTAMP,
    recordatorio_2_dias_enviado BOOLEAN,
    recordatorio_1_dia_enviado BOOLEAN,
    usuario_creacion VARCHAR(255),
    fecha_creacion TIMESTAMP,
    usuario_modificacion VARCHAR(255),
    fecha_modificacion TIMESTAMP,
    observacion VARCHAR(500),
    usuario_id BIGINT,
    habitacion_id BIGINT,
    promocion_id BIGINT,
    CONSTRAINT pk_reserva PRIMARY KEY (id),
    CONSTRAINT ux_reserva__codigo_reserva UNIQUE (codigo_reserva)
);

CREATE TABLE pago (
    id BIGINT NOT NULL,
    codigo_pago VARCHAR(255) NOT NULL,
    monto DECIMAL(21,2) NOT NULL,
    metodo_pago VARCHAR(255) NOT NULL,
    estado_pago VARCHAR(255) NOT NULL,
    numero_operacion VARCHAR(255),
    fecha_pago TIMESTAMP NOT NULL,
    usuario_creacion VARCHAR(255),
    fecha_creacion TIMESTAMP,
    usuario_modificacion VARCHAR(255),
    fecha_modificacion TIMESTAMP,
    reserva_id BIGINT NOT NULL,
    CONSTRAINT pk_pago PRIMARY KEY (id),
    CONSTRAINT ux_pago__codigo_pago UNIQUE (codigo_pago)
);

CREATE TABLE comprobante (
    id BIGINT NOT NULL,
    codigo_comprobante VARCHAR(255) NOT NULL,
    contenido_qr VARCHAR(255) NOT NULL,
    pdf_url VARCHAR(255),
    fecha_emision TIMESTAMP NOT NULL,
    usuario_creacion VARCHAR(255),
    fecha_creacion TIMESTAMP,
    usuario_modificacion VARCHAR(255),
    fecha_modificacion TIMESTAMP,
    reserva_id BIGINT,
    CONSTRAINT pk_comprobante PRIMARY KEY (id),
    CONSTRAINT ux_comprobante__codigo_comprobante UNIQUE (codigo_comprobante),
    CONSTRAINT ux_comprobante__reserva_id UNIQUE (reserva_id)
);

-- ---------------------------------------------------------------------
-- Relaciones (llaves foráneas)
-- ---------------------------------------------------------------------
ALTER TABLE jhi_user_authority ADD CONSTRAINT fk_authority_name FOREIGN KEY (authority_name) REFERENCES jhi_authority (name);
ALTER TABLE jhi_user_authority ADD CONSTRAINT fk_user_id FOREIGN KEY (user_id) REFERENCES jhi_user (id);
ALTER TABLE usuario_temporal ADD CONSTRAINT fk_usuario_temporal__usuario_id FOREIGN KEY (usuario_id) REFERENCES usuario (id);
ALTER TABLE usuario_temporal ADD CONSTRAINT fk_usuario_temporal__correo_validacion_id FOREIGN KEY (correo_validacion_id) REFERENCES correo_validacion (id);
ALTER TABLE usuario ADD CONSTRAINT fk_usuario__user_id FOREIGN KEY (user_id) REFERENCES jhi_user (id);
ALTER TABLE documento_persona ADD CONSTRAINT fk_documento_persona__usuario_temporal_id FOREIGN KEY (usuario_temporal_id) REFERENCES usuario_temporal (id);
ALTER TABLE documento_persona ADD CONSTRAINT fk_documento_persona__usuario_id FOREIGN KEY (usuario_id) REFERENCES usuario (id);
ALTER TABLE telefono_persona ADD CONSTRAINT fk_telefono_persona__usuario_temporal_id FOREIGN KEY (usuario_temporal_id) REFERENCES usuario_temporal (id);
ALTER TABLE telefono_persona ADD CONSTRAINT fk_telefono_persona__usuario_id FOREIGN KEY (usuario_id) REFERENCES usuario (id);
ALTER TABLE reporte_incidencia ADD CONSTRAINT fk_reporte_incidencia__usuario_temporal_id FOREIGN KEY (usuario_temporal_id) REFERENCES usuario_temporal (id);
ALTER TABLE reporte_incidencia ADD CONSTRAINT fk_reporte_incidencia__usuario_id FOREIGN KEY (usuario_id) REFERENCES usuario (id);
ALTER TABLE reporte_incidencia ADD CONSTRAINT fk_reporte_incidencia__reserva_id FOREIGN KEY (reserva_id) REFERENCES reserva (id);
ALTER TABLE reserva ADD CONSTRAINT fk_reserva__usuario_id FOREIGN KEY (usuario_id) REFERENCES usuario (id);
ALTER TABLE reserva ADD CONSTRAINT fk_reserva__habitacion_id FOREIGN KEY (habitacion_id) REFERENCES habitacion (id);
ALTER TABLE reserva ADD CONSTRAINT fk_reserva__promocion_id FOREIGN KEY (promocion_id) REFERENCES promocion (id);
ALTER TABLE pago ADD CONSTRAINT fk_pago__reserva_id FOREIGN KEY (reserva_id) REFERENCES reserva (id);
ALTER TABLE comprobante ADD CONSTRAINT fk_comprobante__reserva_id FOREIGN KEY (reserva_id) REFERENCES reserva (id);

-- ---------------------------------------------------------------------
-- Restricciones CHECK (evitan datos inválidos: rangos, estados y fechas)
-- ---------------------------------------------------------------------
ALTER TABLE correo_validacion ADD CONSTRAINT ck_correo_validacion_codigo_verificacion_len CHECK (CHAR_LENGTH(codigo_verificacion) >= 6);
ALTER TABLE correo_validacion ADD CONSTRAINT ck_correo_validacion_intentos CHECK (intentos >= 0);
ALTER TABLE documento_persona ADD CONSTRAINT ck_documento_persona_tipo_documento CHECK (tipo_documento IN ('DNI', 'PASAPORTE', 'CARNET_EXTRANJERIA'));
ALTER TABLE habitacion ADD CONSTRAINT ck_habitacion_capacidad CHECK (capacidad BETWEEN 1 AND 10);
ALTER TABLE habitacion ADD CONSTRAINT ck_habitacion_precio_por_noche CHECK (precio_por_noche >= 0);
ALTER TABLE habitacion ADD CONSTRAINT ck_habitacion_estado CHECK (estado IN ('DISPONIBLE', 'OCUPADA', 'LIMPIEZA', 'MANTENIMIENTO'));
ALTER TABLE pago ADD CONSTRAINT ck_pago_monto CHECK (monto >= 0);
ALTER TABLE pago ADD CONSTRAINT ck_pago_metodo_pago CHECK (metodo_pago IN ('TARJETA', 'YAPE', 'PLIN', 'TRANSFERENCIA'));
ALTER TABLE pago ADD CONSTRAINT ck_pago_estado_pago CHECK (estado_pago IN ('PENDIENTE', 'EXITOSO', 'FALLIDO'));
ALTER TABLE promocion ADD CONSTRAINT ck_promocion_categoria CHECK (categoria IN ('GENERAL_CUPON', 'TEMPORADA', 'ESTANCIA_PROLONGADA', 'GRUPO_HUESPEDES'));
ALTER TABLE promocion ADD CONSTRAINT ck_promocion_tipo_descuento CHECK (tipo_descuento IN ('PORCENTAJE', 'MONTO_FIJO'));
ALTER TABLE promocion ADD CONSTRAINT ck_promocion_valor_descuento CHECK (valor_descuento >= 0);
ALTER TABLE promocion ADD CONSTRAINT ck_promocion_min_noches CHECK (min_noches >= 1);
ALTER TABLE promocion ADD CONSTRAINT ck_promocion_min_huespedes CHECK (min_huespedes >= 1);
ALTER TABLE reporte_incidencia ADD CONSTRAINT ck_reporte_incidencia_tipo_incidencia CHECK (tipo_incidencia IN ('TECNICA', 'RESERVA', 'SISTEMA', 'OTRO'));
ALTER TABLE reporte_incidencia ADD CONSTRAINT ck_reporte_incidencia_estado_revision CHECK (estado_revision IN ('PENDIENTE', 'EN_PROCESO', 'RESUELTO', 'RECHAZADO'));
ALTER TABLE reserva ADD CONSTRAINT ck_reserva_cantidad_huespedes CHECK (cantidad_huespedes >= 1);
ALTER TABLE reserva ADD CONSTRAINT ck_reserva_cantidad_noches CHECK (cantidad_noches >= 1);
ALTER TABLE reserva ADD CONSTRAINT ck_reserva_descuento_aplicado CHECK (descuento_aplicado >= 0);
ALTER TABLE reserva ADD CONSTRAINT ck_reserva_importe_total CHECK (importe_total >= 0);
-- En H2 se escribe con OR (la forma IN (...) fallaba al actualizar reservas; ver changelog 20261129100000).
ALTER TABLE reserva ADD CONSTRAINT ck_reserva_estado CHECK (estado = 'PENDIENTE_PAGO' OR estado = 'CONFIRMADA' OR estado = 'ACTIVA' OR estado = 'CERRADA' OR estado = 'CANCELADA');
ALTER TABLE usuario ADD CONSTRAINT ck_usuario_estado CHECK (estado IN ('ACTIVO', 'INACTIVO', 'BLOQUEADO'));
ALTER TABLE usuario ADD CONSTRAINT ck_usuario_intentos_fallidos CHECK (intentos_fallidos >= 0);
ALTER TABLE usuario_temporal ADD CONSTRAINT ck_usuario_temporal_estado_verificacion CHECK (estado_verificacion IN ('PENDIENTE', 'VERIFICADO', 'EXPIRADO'));
ALTER TABLE reserva ADD CONSTRAINT ck_reserva_fechas CHECK (fecha_salida > fecha_entrada);
ALTER TABLE promocion ADD CONSTRAINT ck_promocion_fechas CHECK (fecha_fin >= fecha_inicio);
