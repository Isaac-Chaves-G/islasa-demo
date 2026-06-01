-- ============================================================
--  FITNESS APP — SCHEMA INICIAL
--  Universidad Icesi · Computación en Internet II
-- ============================================================

-- Permisos
CREATE TABLE IF NOT EXISTS permissions (
    id_permission SERIAL PRIMARY KEY,
    name          VARCHAR(100) NOT NULL UNIQUE,
    description   VARCHAR(255)
);

-- Roles
CREATE TABLE IF NOT EXISTS roles (
    id_role     SERIAL PRIMARY KEY,
    name        VARCHAR(50)  NOT NULL UNIQUE,
    description VARCHAR(255)
);

-- Tabla pivote: rol ↔ permisos
CREATE TABLE IF NOT EXISTS role_permissions (
    id_role       INT NOT NULL REFERENCES roles(id_role)           ON DELETE CASCADE,
    id_permission INT NOT NULL REFERENCES permissions(id_permission) ON DELETE CASCADE,
    PRIMARY KEY (id_role, id_permission)
);

-- Usuarios
CREATE TABLE IF NOT EXISTS usuario (
    id_usuario    SERIAL PRIMARY KEY,
    nombre        VARCHAR(100) NOT NULL,
    apellido      VARCHAR(100) NOT NULL,
    email         VARCHAR(150) NOT NULL UNIQUE,
    password_hash VARCHAR(200) NOT NULL,
    rol           VARCHAR(20),
    fecha_registro DATE,
    id_role       INT NOT NULL REFERENCES roles(id_role)
);

-- Ejercicios
CREATE TABLE IF NOT EXISTS ejercicio (
    id_ejercicio     SERIAL PRIMARY KEY,
    nombre           VARCHAR(150) NOT NULL,
    tipo             VARCHAR(20),
    descripcion      TEXT,
    duracion_minutos INT,
    dificultad       VARCHAR(20),
    url_video        VARCHAR(300),
    es_predefinido   BOOLEAN DEFAULT TRUE,
    creado_por       INT REFERENCES usuario(id_usuario)
);

-- Rutinas
CREATE TABLE IF NOT EXISTS rutina (
    id_rutina      SERIAL PRIMARY KEY,
    id_usuario     INT  NOT NULL REFERENCES usuario(id_usuario) ON DELETE CASCADE,
    id_entrenador  INT  REFERENCES usuario(id_usuario),
    nombre         VARCHAR(150) NOT NULL,
    descripcion    TEXT,
    fecha_creacion DATE,
    es_plantilla   BOOLEAN DEFAULT FALSE
);

-- Rutina ↔ Ejercicio (tabla de contenido)
CREATE TABLE IF NOT EXISTS rutina_ejercicio (
    id_rutina_ejercicio SERIAL PRIMARY KEY,
    id_rutina           INT NOT NULL REFERENCES rutina(id_rutina)     ON DELETE CASCADE,
    id_ejercicio        INT NOT NULL REFERENCES ejercicio(id_ejercicio),
    orden               INT,
    series              INT,
    repeticiones        INT,
    duracion_segundos   INT,
    notas               TEXT
);

-- Registro de progreso
CREATE TABLE IF NOT EXISTS registro_progreso (
    id_registro         SERIAL PRIMARY KEY,
    id_usuario          INT  NOT NULL REFERENCES usuario(id_usuario)  ON DELETE CASCADE,
    id_rutina           INT  NOT NULL REFERENCES rutina(id_rutina),
    fecha               DATE NOT NULL,
    nivel_esfuerzo      INT,
    minutos_completados INT,
    notas               TEXT
);

-- Detalle de progreso (por ejercicio dentro de un registro)
CREATE TABLE IF NOT EXISTS detalle_progreso (
    id_detalle              SERIAL PRIMARY KEY,
    id_registro             INT NOT NULL REFERENCES registro_progreso(id_registro) ON DELETE CASCADE,
    id_ejercicio            INT NOT NULL REFERENCES ejercicio(id_ejercicio),
    series_realizadas       INT,
    repeticiones_realizadas INT,
    duracion_realizada_seg  INT
);

-- Notificaciones
CREATE TABLE IF NOT EXISTS notificacion (
    id_notificacion SERIAL PRIMARY KEY,
    id_usuario      INT  NOT NULL REFERENCES usuario(id_usuario) ON DELETE CASCADE,
    mensaje         TEXT,
    tipo            VARCHAR(50),
    fecha_hora      TIMESTAMP,
    leida           BOOLEAN DEFAULT FALSE,
    referencia_id   INT
);

-- Reportes de progreso
CREATE TABLE IF NOT EXISTS reporte (
    id_reporte        SERIAL PRIMARY KEY,
    id_usuario        INT  NOT NULL REFERENCES usuario(id_usuario) ON DELETE CASCADE,
    fecha_generacion  DATE,
    periodo           VARCHAR(50),
    url_pdf           VARCHAR(300)
);

-- Recomendaciones de entrenador
CREATE TABLE IF NOT EXISTS recomendacion (
    id_recomendacion SERIAL PRIMARY KEY,
    id_entrenador    INT  NOT NULL REFERENCES usuario(id_usuario),
    id_usuario       INT  NOT NULL REFERENCES usuario(id_usuario),
    contenido        TEXT,
    fecha_hora       TIMESTAMP,
    activa           BOOLEAN DEFAULT TRUE
);

-- Eventos / espacios disponibles
CREATE TABLE IF NOT EXISTS evento (
    id_evento      SERIAL PRIMARY KEY,
    nombre         VARCHAR(150) NOT NULL,
    descripcion    TEXT,
    lugar          TEXT,
    fecha_inicio   TIMESTAMP,
    fecha_fin      TIMESTAMP,
    capacidad_max  INT,
    creado_por     INT REFERENCES usuario(id_usuario)
);

-- Asignaciones entrenador ↔ usuario
CREATE TABLE IF NOT EXISTS asignacion (
    id_asignacion    SERIAL PRIMARY KEY,
    id_entrenador    INT  NOT NULL REFERENCES usuario(id_usuario),
    id_usuario       INT  NOT NULL REFERENCES usuario(id_usuario),
    fecha_asignacion DATE
);
