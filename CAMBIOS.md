# Cambios implementados

**Tema:** autenticación JWT para el equipo y panel de administración de usuarios.

**Fecha:** noviembre de 2026.

## Resumen

Se reemplazó el acceso simulado al panel del equipo por autenticación real con JWT. El equipo inicia sesión y obtiene un token; los clientes pueden seguir comprando sin autenticarse. Se agregó un panel exclusivo para `ADMIN` que permite crear y listar usuarios del equipo.

## Backend (`backend/`)

- **Spring Security + JWT HS256**: cadena de filtros stateless; firma y validación del token con `NimbusJwtEncoder`/`NimbusJwtDecoder` y clave configurada en `jwt.secret`.
- **Login**: `POST /api/auth/login` público. Devuelve `{ token, usuario, rol, expiraEnSegundos }`. Credenciales incorrectas responden `401` con `{ "mensaje": "Usuario o contraseña incorrectos" }`.
- **Usuarios del equipo**: entidad `UsuarioTeam` (contraseña guardada con BCrypt), repositorio, DTOs, servicio y controlador.
  - `POST /api/team/usuarios`: crea usuarios siempre con rol `TEAM`; valida longitud de usuario y contraseña, normaliza a minúsculas, rechaza duplicados con `409` y nunca devuelve el hash.
  - `GET /api/team/usuarios`: lista `id`, `usuario` y `rol`, solo para `ADMIN`.
- **Usuario raíz**: `InicializadorUsuarios` crea al arrancar `admin` / `admin123` con rol `ADMIN`, configurable por `ADMIN_USUARIO` y `ADMIN_CONTRASENA`.
- **Reglas de acceso** (`SeguridadConfig.java`):
  - Público: `POST /api/auth/login`, `GET /api/productos/**`, `POST /api/compras`, Swagger, H2 y preflight `OPTIONS`.
  - Autenticado: escrituras de productos y `GET /api/compras`.
  - Solo `ADMIN`: `/api/team/**`.
  - Errores `401`/`403` en formato JSON con `{ "mensaje": ... }`.
- **CORS**: se habilitó la cabecera `Authorization` y `OPTIONS` para `http://localhost:5173`.
- **OpenAPI**: esquema de seguridad `bearerAuth` para probar endpoints protegidos desde Swagger.
- **Dependencias**: `spring-boot-starter-security`, `spring-security-oauth2-resource-server`, `spring-security-test`.
- **Pruebas**: `SeguridadTest.java` cubre login, acceso público, control por rol, expiración y alta de usuarios.

## Frontend (`src/`)

- `src/utils/sesionTeam.js`: guarda token, usuario y rol en `sessionStorage` (nunca `localStorage`); calcula la expiración desde el claim `exp` del JWT con `atob` dentro de `try/catch`.
- `src/services/api.js`: fusiona correctamente los headers, envía `Authorization: Bearer <token>` solo con token vigente, mantiene el manejo de `204`, respuestas no JSON y `{ "mensaje": ... }`. En `401` distinto de login cierra la sesión y redirige a `/team` sin recargar, mediante el evento `levelup:sesion-expirada`.
- `src/services/authServices.js` y `src/services/usuarioTeamServices.js`: login y alta/listado del equipo.
- `src/pages/LoginTeam.jsx`: formulario que usa la API real y muestra errores del servidor.
- `src/components/RutaAdmin.jsx`: protege `/admin/usuarios` y exige rol `ADMIN`.
- `src/pages/AdminUsuarios.jsx`: formulario y tabla para crear/listar usuarios del equipo.
- `src/App.jsx`: escucha la expiración de sesión y registra la ruta `/admin/usuarios`.
- `src/components/AdminNav.jsx` y `src/index.css`: enlace al panel y estilos del formulario/tabla.

## Documentación

- `BACKEND.md`: endpoints nuevos, matriz de acceso, variables de entorno, uso de Swagger con `Authorize`, contratos JSON y notas de integración. Los valores de desarrollo (`admin123`, `JWT_SECRET`) quedan marcados explícitamente como solo para desarrollo; no se subieron secretos reales.

## Verificación

- `.\backend\mvnw.cmd -B clean verify`: **BUILD SUCCESS**, 7 pruebas.
- `npm run build` y `npm run lint`: correctos.
- Pruebas manuales con curl/Swagger: login `admin` y `TEAM`; `401` en escrituras sin token; `201` con token; `403` de `TEAM` en `/api/team/**`; duplicados `409`; descuento de stock; CORS preflight; Swagger con `bearerAuth`.
- Reinicio verificado: `admin` se recrea y los usuarios creados en la prueba desaparecen (H2 en memoria).

## Commit relacionado

- `2fb4f8f` — `feat: autenticación JWT para el equipo y panel de usuarios admin`.
