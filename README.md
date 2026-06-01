# Aplicacion de Actividad Fisica - Universidad Icesi

Proyecto del curso **Computacion en Internet II**.

## Integrantes

| Nombre | Codigo |
|---|---|
| Samuel Lasso | A00404737 |
| Isaac Chaves | A00404410 |
| Juan David Salazar | A00404072 |


## 1. Prerrequisitos

Antes de ejecutar el proyecto asegurarse de tener instalado:

| Herramienta | Versión mínima | Verificar con |
|-------------|---------------|---------------|
| Java JDK | 17+ | `java -version` |
| Maven | 3.8+ | `mvn -version` |
| PostgreSQL | 14+ | `psql --version` |
| Postman | cualquier versión | (app instalada) |
| Git | 2.x | `git --version` |

---

## 2. Ejecutar el proyecto

### 2.1 Compilar y correr con Maven

```bash
# Desde la raíz del proyecto
mvn clean install -DskipTests
mvn spring-boot:run
```

### 2.2 Verificar que levantó correctamente

| URL | Qué es |
|-----|--------|
| http://localhost:8095/login | Aplicación MVC (Thymeleaf) |
| http://localhost:8095/spa/login | **SPA React** (tras `npm run build` en `frontend/`) |
| http://localhost:5173/spa/login | SPA en modo desarrollo (`npm run dev`) |
| http://localhost:8095/swagger-ui.html | Swagger UI (REST API) |
| http://localhost:8095/v3/api-docs | API docs en JSON |

### 2.3 Usuario administrador por defecto

La base de datos se inicializa automáticamente con `data.sql` al primer arranque.

```
Email:    admin@icesi.edu.co
Password: Admin123!
```

Este usuario tiene el rol `ADMIN` con todos los permisos.

---

## 3. Probar el módulo MVC (Thymeleaf)

El módulo MVC sigue funcionando de forma **independiente** al REST API.

1. Navegar a `http://localhost:8095/login`
2. Ingresar con `admin@icesi.edu.co` / `Admin123!`
3. Explorar el dashboard, gestión de usuarios, roles y permisos

---

## 4. REST API — Referencia de endpoints

Todos los endpoints REST están bajo el prefijo `/api/`. Los endpoints de autenticación son públicos. El resto requieren el header `Authorization: Bearer <token>`.

### 4.1 Autenticación (pública)

| Método | Ruta | Auth | Descripción |
|--------|------|------|-------------|
| `POST` | `/api/auth/login` | No | Iniciar sesión y obtener JWT |
| `POST` | `/api/auth/register` | No | Registrar un nuevo usuario con rol base |

**Body — POST /api/auth/login**

```json
{
  "email": "admin@icesi.edu.co",
  "password": "Admin123!"
}
```

**Respuesta exitosa (200)**

```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "email": "admin@icesi.edu.co",
  "roles": ["MANAGE_ROLES", "READ_USERS", "WRITE_USERS"],
  "issuedAt": "2026-05-09T10:00:00.000+00:00",
  "expiration": "2026-05-10T10:00:00.000+00:00"
}
```

**Body — POST /api/auth/register**

```json
{
  "nombre": "Samuel",
  "apellido": "Prueba",
  "email": "samuel@icesi.edu.co",
  "password": "password123",
  "roleId": 1
}
```

---

### 4.2 Usuarios

| Método | Ruta | Auth | Descripción |
|--------|------|------|-------------|
| `GET` | `/api/usuarios` | Sí | Listar todos los usuarios |
| `GET` | `/api/usuarios/{id}` | Sí | Obtener usuario por ID |
| `POST` | `/api/usuarios` | Sí | Crear usuario |
| `PUT` | `/api/usuarios/{id}` | Sí | Actualizar usuario |
| `DELETE` | `/api/usuarios/{id}` | Sí | Eliminar usuario |

**Body — POST / PUT /api/usuarios**

```json
{
  "nombre": "Juan",
  "apellido": "Pérez",
  "email": "juan@icesi.edu.co",
  "password": "password123",
  "roleId": 1
}
```

> En `PUT`, si `password` se envía vacío (`""`), la contraseña no se actualiza.

---

### 4.3 Roles

| Método | Ruta | Auth | Descripción |
|--------|------|------|-------------|
| `GET` | `/api/roles` | Sí | Listar todos los roles |
| `GET` | `/api/roles/{id}` | Sí | Obtener rol por ID |
| `POST` | `/api/roles` | Sí | Crear rol |
| `PUT` | `/api/roles/{id}` | Sí | Actualizar rol |
| `DELETE` | `/api/roles/{id}` | Sí | Eliminar rol |

**Body — POST / PUT /api/roles**

```json
{
  "name": "COORDINADOR",
  "description": "Coordinador de actividad física",
  "permissionIds": [1, 3, 5]
}
```

---

### 4.4 Permisos

| Método | Ruta | Auth | Descripción |
|--------|------|------|-------------|
| `GET` | `/api/permisos` | Sí | Listar todos los permisos |
| `GET` | `/api/permisos/{id}` | Sí | Obtener permiso por ID |
| `POST` | `/api/permisos` | Sí | Crear permiso |
| `PUT` | `/api/permisos/{id}` | Sí | Actualizar permiso |
| `DELETE` | `/api/permisos/{id}` | Sí | Eliminar permiso |

**Body — POST / PUT /api/permisos**

```json
{
  "name": "READ_REPORTES",
  "description": "Ver reportes de progreso"
}
```

---

### 4.5 Códigos de respuesta HTTP

| Código | Significado |
|--------|-------------|
| `200 OK` | Consulta o actualización exitosa |
| `201 Created` | Recurso creado exitosamente |
| `204 No Content` | Eliminación exitosa |
| `400 Bad Request` | Error de validación en el body |
| `401 Unauthorized` | Token ausente, inválido o expirado |
| `403 Forbidden` | El usuario no tiene el permiso requerido |
| `404 Not Found` | El recurso no existe |
| `409 Conflict` | El recurso ya existe (email o nombre duplicado) |

---

## 5. Cómo usar el token JWT

Después de hacer login, copiar el campo `token` de la respuesta e incluirlo en el header de cada request protegido:

```
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

La colección de Postman incluida tiene un script `post-response` en el request **Login** que guarda el token automáticamente en la variable `{{token}}` e inyecta el header en todos los demás requests — no es necesario copiarlo manualmente.

El token tiene una validez de **24 horas** (`jwt.expiration-ms=86400000`). Después de ese tiempo hay que hacer login nuevamente.

---

## 6. Pruebas con Postman

### 6.1 Importar la colección

1. Abrir Postman
2. Click en **Import** (botón superior izquierdo)
3. Seleccionar el archivo `FitnessApp.postman_collection.json` de la raíz del proyecto
4. Confirmar la importación

### 6.2 Variables de la colección

La colección usa variables propias (collection variables), no requiere crear un environment adicional.

| Variable | Valor inicial | Descripción |
|----------|--------------|-------------|
| `baseUrl` | `http://localhost:8095` | URL base de la app |
| `token` | *(vacío)* | Se llena automáticamente al hacer Login |
| `permisoId` | *(vacío)* | Se llena al crear un permiso |
| `roleId` | *(vacío)* | Se llena al crear un rol |
| `usuarioId` | *(vacío)* | Se llena al crear un usuario |


El orden de ejecución es:

```
1.  Register User          → crea un usuario de prueba
2.  Login                  → obtiene JWT y lo guarda en {{token}}
3.  GET All Permisos
4.  POST Crear Permiso     → guarda {{permisoId}}
5.  GET Permiso by ID
6.  PUT Update Permiso
7.  DELETE Permiso
8.  GET All Roles
9.  POST Crear Role        → guarda {{roleId}}
10. GET Role by ID
11. PUT Update Role
12. DELETE Role
13. GET All Usuarios
14. POST Crear Usuario     → guarda {{usuarioId}}
15. GET Usuario by ID
16. PUT Update Usuario
17. DELETE Usuario
```

### 6.4 Ejecutar requests individuales

Para probar un endpoint específico sin correr toda la colección:

1. Expandir la colección en el panel izquierdo
2. Si es la primera prueba de la sesión, ejecutar primero el request **2. Login** para obtener el token
3. Click en el request deseado y luego en **Send**

---

## 7. Documentación con Swagger

Swagger UI permite explorar y probar todos los endpoints desde el navegador.

1. Con la aplicación corriendo, navegar a `http://localhost:8095/swagger-ui.html`
2. Se mostrarán todos los controladores REST agrupados por tag:
   - **Autenticación REST** — login y register
   - **Usuarios REST** — CRUD de usuarios
   - **Roles REST** — CRUD de roles
   - **Permisos REST** — CRUD de permisos
3. Para probar endpoints protegidos, hacer primero `POST /api/auth/login` desde Swagger mismo
4. Copiar el `token` de la respuesta
5. Click en el botón **Authorize** (candado, arriba a la derecha)
6. Ingresar el token con el formato: `Bearer <token>`
7. Click en **Authorize** y luego en **Close**
8. Ahora todos los endpoints protegidos funcionarán con ese token

---

## 8. SPA React (proyecto final frontend)

El frontend vive en la carpeta `frontend/`. Documentación detallada: [frontend/README.md](frontend/README.md).

### 8.1 Desarrollo

```bash
# Terminal 1 — Backend
mvn spring-boot:run

# Terminal 2 — Frontend
cd frontend
npm install
npm run dev
```

Abrir **http://localhost:5173/spa/login**

### 8.2 Usuarios demo por rol

| Rol | Email | Contraseña |
|-----|-------|------------|
| ADMIN | admin@icesi.edu.co | Admin123! |
| ENTRENADOR | laura.gomez@icesi.edu.co | Entrenador123! |
| USUARIO | pedro.m@icesi.edu.co | Usuario123! |

### 8.3 Rutas protegidas por rol

| Ruta SPA | Roles permitidos |
|----------|------------------|
| `/spa/` (Dashboard) | Todos autenticados |
| `/spa/ejercicios` | ADMIN, ENTRENADOR, USUARIO según permisos |
| `/spa/rutinas` | ADMIN, ENTRENADOR, USUARIO según permisos |
| `/spa/progreso` | USUARIO |
| `/spa/mensajes` | USUARIO |
| `/spa/eventos` | Todos los roles con lectura de eventos |
| `/spa/entrenador` | ADMIN, ENTRENADOR |
| `/spa/usuarios` | ADMIN, ENTRENADOR |
| `/spa/admin` | ADMIN |
| `/spa/roles` | ADMIN |
| `/spa/permisos` | ADMIN |

El componente `RoleWrapper` redirige a `/spa/unauthorized` si el rol no coincide.

### 8.4 Calidad de código (Husky)

Desde la raíz del repositorio (tras `npm install`):

- **pre-commit**: ejecuta ESLint sobre archivos staged en `frontend/`
- **pre-push**: ejecuta `npm run build` del frontend

### 8.5 WebSockets

La SPA se conecta a `ws://localhost:8095/ws/activity` enviando el JWT como parámetro de conexión. Los eventos públicos se emiten por broadcast y las recomendaciones/asignaciones se entregan únicamente al usuario destino.

### 8.6 Despliegue en Tomcat

```bash
cd frontend && npm install && npm run build
cd .. && mvn clean package -DskipTests
```

Copiar `target/fitness-app-0.0.1-SNAPSHOT.war` al directorio `webapps` de Tomcat. Acceder a:

`http://<servidor>:8095/fitness-app-0.0.1-SNAPSHOT/spa/login`

(ajustar el context path según el nombre del WAR).

### 8.7 Video de sustentación (sugerencia)

Grabar en este orden:

1. Login como ADMIN → CRUD usuarios/roles/permisos + feed WebSocket
2. Login como ENTRENADOR → solo usuarios
3. Login como USUARIO → solo dashboard
4. Mostrar rechazo de ESLint (commit con error) y build en pre-push


