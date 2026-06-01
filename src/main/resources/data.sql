-- ============================================================
-- FITNESS APP - DATOS INICIALES
-- ============================================================

-- Permisos
INSERT INTO permissions (name, description) VALUES
  ('READ_USERS', 'Ver lista de usuarios'),
  ('WRITE_USERS', 'Crear y editar usuarios'),
  ('DELETE_USERS', 'Eliminar usuarios'),
  ('READ_EJERCICIOS', 'Ver catalogo de ejercicios'),
  ('WRITE_EJERCICIOS', 'Crear y editar ejercicios'),
  ('READ_RUTINAS', 'Ver rutinas'),
  ('WRITE_RUTINAS', 'Crear y editar rutinas'),
  ('READ_PROGRESO', 'Ver registros de progreso'),
  ('WRITE_PROGRESO', 'Registrar y editar progreso'),
  ('READ_EVENTOS', 'Ver eventos y espacios'),
  ('WRITE_EVENTOS', 'Crear y editar eventos'),
  ('WRITE_RECOMENDACIONES', 'Enviar recomendaciones a usuarios'),
  ('READ_REPORTES', 'Descargar reportes de progreso'),
  ('MANAGE_ROLES', 'Gestionar roles y permisos')
ON CONFLICT (name) DO NOTHING;

-- Roles
INSERT INTO roles (name, description) VALUES
  ('ADMIN', 'Administrador con acceso total'),
  ('ENTRENADOR', 'Entrenador certificado de la universidad'),
  ('USUARIO', 'Estudiante o colaborador universitario'),
  ('SIN_ROL', 'Usuario sin permisos asignados')
ON CONFLICT (name) DO NOTHING;

-- Rol -> Permisos
INSERT INTO role_permissions (id_role, id_permission)
SELECT r.id_role, p.id_permission
FROM roles r, permissions p
WHERE r.name = 'ADMIN'
ON CONFLICT DO NOTHING;

INSERT INTO role_permissions (id_role, id_permission)
SELECT r.id_role, p.id_permission
FROM roles r
JOIN permissions p ON p.name IN (
  'READ_USERS', 'READ_EJERCICIOS', 'WRITE_EJERCICIOS',
  'READ_RUTINAS', 'WRITE_RUTINAS', 'READ_PROGRESO',
  'READ_EVENTOS', 'WRITE_RECOMENDACIONES', 'READ_REPORTES'
)
WHERE r.name = 'ENTRENADOR'
ON CONFLICT DO NOTHING;

INSERT INTO role_permissions (id_role, id_permission)
SELECT r.id_role, p.id_permission
FROM roles r
JOIN permissions p ON p.name IN (
  'READ_EJERCICIOS', 'READ_RUTINAS', 'WRITE_RUTINAS',
  'READ_PROGRESO', 'WRITE_PROGRESO', 'READ_EVENTOS', 'READ_REPORTES'
)
WHERE r.name = 'USUARIO'
ON CONFLICT DO NOTHING;

-- Usuarios iniciales (credenciales demo)
-- admin@icesi.edu.co / Admin123!
-- laura.gomez@icesi.edu.co / Entrenador123!
-- pedro.m@icesi.edu.co / Usuario123!
-- ana.torres@icesi.edu.co / Usuario123!
INSERT INTO usuario (nombre, apellido, email, password_hash, fecha_registro, id_role) VALUES
  ('Admin', 'Sistema', 'admin@icesi.edu.co', '$2a$10$I/xqgV63M0rPLdc4UeTk5O20VQpan/s5K7fMgBghImYzkk24jI/Pq', CURRENT_DATE,
   (SELECT id_role FROM roles WHERE name = 'ADMIN')),
  ('Laura', 'Gomez', 'laura.gomez@icesi.edu.co', '$2a$10$DlH2J3tKghAVW894QmZxaejz2wVVW5hNIKYy0QrDiIM4T2Zx3B/LO', CURRENT_DATE,
   (SELECT id_role FROM roles WHERE name = 'ENTRENADOR')),
  ('Pedro', 'Martinez', 'pedro.m@icesi.edu.co', '$2a$10$D6WklKGHTh8Fc1fqkneX5OWIcXliCAKtYd0T8ap6henziln5bIqwO', CURRENT_DATE,
   (SELECT id_role FROM roles WHERE name = 'USUARIO')),
  ('Ana', 'Torres', 'ana.torres@icesi.edu.co', '$2a$10$D6WklKGHTh8Fc1fqkneX5OWIcXliCAKtYd0T8ap6henziln5bIqwO', CURRENT_DATE,
   (SELECT id_role FROM roles WHERE name = 'USUARIO'))
ON CONFLICT (email) DO NOTHING;

-- Ejercicios predefinidos
INSERT INTO ejercicio (nombre, tipo, descripcion, duracion_minutos, dificultad, url_video, es_predefinido)
SELECT 'Sentadilla', 'fuerza', 'Ejercicio compuesto para tren inferior.', 5, 'intermedio', 'https://videos.icesi.edu.co/sentadilla', TRUE
WHERE NOT EXISTS (SELECT 1 FROM ejercicio WHERE nombre = 'Sentadilla');

INSERT INTO ejercicio (nombre, tipo, descripcion, duracion_minutos, dificultad, url_video, es_predefinido)
SELECT 'Plancha', 'fuerza', 'Isometrico para core y estabilidad.', 3, 'basico', 'https://videos.icesi.edu.co/plancha', TRUE
WHERE NOT EXISTS (SELECT 1 FROM ejercicio WHERE nombre = 'Plancha');

INSERT INTO ejercicio (nombre, tipo, descripcion, duracion_minutos, dificultad, url_video, es_predefinido)
SELECT 'Burpees', 'cardio', 'Ejercicio de cuerpo completo de alta intensidad.', 10, 'avanzado', 'https://videos.icesi.edu.co/burpees', TRUE
WHERE NOT EXISTS (SELECT 1 FROM ejercicio WHERE nombre = 'Burpees');

INSERT INTO ejercicio (nombre, tipo, descripcion, duracion_minutos, dificultad, url_video, es_predefinido)
SELECT 'Estiramiento de isquiotibiales', 'movilidad', 'Mejora la flexibilidad posterior.', 5, 'basico', 'https://videos.icesi.edu.co/estiramiento', TRUE
WHERE NOT EXISTS (SELECT 1 FROM ejercicio WHERE nombre = 'Estiramiento de isquiotibiales');

INSERT INTO ejercicio (nombre, tipo, descripcion, duracion_minutos, dificultad, url_video, es_predefinido)
SELECT 'Carrera continua', 'cardio', 'Trote a ritmo moderado.', 30, 'basico', NULL, TRUE
WHERE NOT EXISTS (SELECT 1 FROM ejercicio WHERE nombre = 'Carrera continua');

INSERT INTO ejercicio (nombre, tipo, descripcion, duracion_minutos, dificultad, url_video, es_predefinido)
SELECT 'Press de banca', 'fuerza', 'Ejercicio de empuje para pecho.', 10, 'intermedio', 'https://videos.icesi.edu.co/press-banca', TRUE
WHERE NOT EXISTS (SELECT 1 FROM ejercicio WHERE nombre = 'Press de banca');

-- Asignaciones
INSERT INTO asignacion (id_entrenador, id_usuario, fecha_asignacion)
SELECT e.id_usuario, u.id_usuario, CURRENT_DATE
FROM usuario e, usuario u
WHERE e.email = 'laura.gomez@icesi.edu.co'
  AND u.email IN ('pedro.m@icesi.edu.co', 'ana.torres@icesi.edu.co')
  AND NOT EXISTS (
    SELECT 1
    FROM asignacion a
    WHERE a.id_entrenador = e.id_usuario
      AND a.id_usuario = u.id_usuario
  );

-- Rutina ejemplo
INSERT INTO rutina (id_usuario, id_entrenador, nombre, descripcion, fecha_creacion, es_plantilla)
SELECT u.id_usuario, e.id_usuario,
       'Rutina Iniciacion Fuerza', 'Rutina basica para nuevos usuarios', CURRENT_DATE, TRUE
FROM usuario u, usuario e
WHERE u.email = 'pedro.m@icesi.edu.co'
  AND e.email = 'laura.gomez@icesi.edu.co'
  AND NOT EXISTS (
    SELECT 1
    FROM rutina r
    WHERE r.id_usuario = u.id_usuario
      AND r.nombre = 'Rutina Iniciacion Fuerza'
  );

-- Evento ejemplo
INSERT INTO evento (nombre, descripcion, lugar, fecha_inicio, fecha_fin, capacidad_max, creado_por)
SELECT 'Clase de Yoga - Bienestar Icesi',
       'Clase de yoga abierta para todos los miembros de la comunidad universitaria.',
       'Gimnasio Principal - Bloque D',
       NOW() + INTERVAL '2 days',
       NOW() + INTERVAL '2 days' + INTERVAL '1 hour',
       30,
       u.id_usuario
FROM usuario u
WHERE u.email = 'admin@icesi.edu.co'
  AND NOT EXISTS (
    SELECT 1
    FROM evento ev
    WHERE ev.nombre = 'Clase de Yoga - Bienestar Icesi'
  );
