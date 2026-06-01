# Fitness App — Frontend (React + Vite + TypeScript)

SPA del proyecto **Aplicación de Actividad Física** (Universidad Icesi).

## Requisitos cubiertos

| Criterio | Implementación |
|----------|----------------|
| Componentes reutilizables | `src/components/ui`, `layout`, `auth`, `activity` |
| Páginas | `src/pages/*` |
| Hooks | `useState`, `useEffect`, `useCallback`, `useWebSocket`, Redux hooks |
| Estilos | Material UI v6 |
| Rutas | `react-router-dom` v7 |
| ESLint | Reglas estrictas en `eslint.config.js` |
| Husky | Pre-commit (lint) y pre-push (build) en `.husky/` (raíz del repo) |
| API + JWT | Axios + interceptor en `src/api/axiosClient.ts` |
| Roles | `RoleWrapper` + `PrivateRoute` |
| Redux + persistencia | `@reduxjs/toolkit` + `redux-persist` |
| TypeScript | Proyecto Vite React-TS |
| WebSockets | `useWebSocket` autenticado → `/ws/activity?token=<jwt>` |

## Estructura

```
frontend/src/
├── api/           # Servicios Axios (auth, usuarios, roles, permisos, fitness)
├── components/    # UI reutilizable, layout, auth, activity feed
├── hooks/         # useAppDispatch, useWebSocket
├── pages/         # Vistas (Login, Dashboard, CRUD…)
├── store/         # Redux + persistencia
├── theme/         # Tema MUI
├── types/         # Tipos TypeScript
└── utils/         # auth helpers, errores API
```

## Desarrollo local

1. Levantar el backend Spring Boot en el puerto **8095**.
2. En esta carpeta:

```bash
npm install
npm run dev
```

3. Abrir: **http://localhost:5173/spa/login**

El proxy de Vite redirige `/api` y `/ws` al backend en `8095`.

## Credenciales de prueba

| Rol | Email | Contraseña |
|-----|-------|------------|
| ADMIN | admin@icesi.edu.co | Admin123! |
| ENTRENADOR | laura.gomez@icesi.edu.co | Entrenador123! |
| USUARIO | pedro.m@icesi.edu.co | Usuario123! |

## Producción / Tomcat

```bash
npm run build
```

El build genera archivos en `src/main/resources/static/`. La app se sirve en:

**http://localhost:8095/spa/login**

Luego empaquetar el WAR:

```bash
mvn clean package -DskipTests
```

Desplegar `target/fitness-app-0.0.1-SNAPSHOT.war` en Tomcat.

## Scripts

| Comando | Descripción |
|---------|-------------|
| `npm run dev` | Servidor de desarrollo |
| `npm run build` | Compila TS y genera estáticos |
| `npm run lint` | ESLint sin warnings |
| `npm run lint:fix` | Corrige automáticamente |
