# Backend e integración (Level-Up Gamer)

## Estado actual

- **Backend implementado** en `backend/` (Spring Boot 4.1.2, Java 21, Maven).
- **Autenticación JWT implementada** para el equipo ("Nuestro team"): solo el equipo entra al panel de administración; los clientes compran sin iniciar sesión.
- **Frontend integrado** con la API mediante `fetch` (ver `src/services/api.js`, `src/services/productoServices.js`, `src/services/compraServices.js`, `src/services/authServices.js`, `src/services/usuarioTeamServices.js`).
- En desarrollo, Vite usa un **proxy** `/api -> http://localhost:8080` (`vite.config.js`). También se puede definir `VITE_API_URL` para apuntar a otra URL base.

## Cómo ejecutar

### Backend
Desde `React-Level-Up-Gamer/backend`:

```bash
./mvnw spring-boot:run
```

En Windows también puede usarse `mvnw.cmd spring-boot:run`.

- API: `http://localhost:8080`
- Consola H2: `http://localhost:8080/h2-console`
  - JDBC URL: `jdbc:h2:mem:levelup`
  - Usuario: `sa`
  - Contraseña: *(vacía)*

### Frontend
Desde `React-Level-Up-Gamer`:

```bash
npm install
npm run dev
```

- App: `http://localhost:5173`

## Configuración relevante del backend

- Base de datos H2 en memoria (`spring.datasource.url=jdbc:h2:mem:levelup`).
- Hibernate crea el esquema (`spring.jpa.hibernate.ddl-auto=create-drop`).
- `data.sql` se ejecuta después de crear tablas y precarga los productos iniciales.
- CORS habilitado para `http://localhost:5173` en `/api/**` (`config/CorsConfig.java`), incluida la cabecera `Authorization` y el preflight `OPTIONS`.
- JWT HS256 firmado con `jwt.secret` (mínimo 32 caracteres) y vigencia `jwt.expiracion-minutos=120`.
- Usuario raíz: `admin` / `admin123`, rol `ADMIN`, creado al arrancar por `config/InicializadorUsuarios`. Los usuarios creados desde la API siempre son `TEAM`.

### Variables de entorno

| Variable | Propiedad | Valor por defecto |
|---|---|---|
| `ADMIN_USUARIO` | `app.admin.usuario` | `admin` |
| `ADMIN_CONTRASENA` | `app.admin.contrasena` | `admin123` |
| `JWT_SECRET` | `jwt.secret` | clave de desarrollo de 32+ caracteres (definida en `application.properties`) |

Ejemplo en PowerShell:

```powershell
$env:ADMIN_USUARIO='miadmin'
$env:ADMIN_CONTRASENA='clave-segura'
$env:JWT_SECRET='una-clave-de-al-menos-32-caracteres'
.\mvnw.cmd spring-boot:run
```

> Los valores por defecto son **solo para desarrollo universitario**. En un despliegue real, cambiar contraseña y `JWT_SECRET` (y no subir secretos al repositorio).

## Endpoints disponibles

### Autenticación

| Método | Ruta | Descripción | Acceso |
|---|---|---|---|
| POST | `/api/auth/login` | Devuelve token JWT del equipo | Público |

Request y respuesta:

Request: `POST /api/auth/login`

```json
{ "usuario": "admin", "contrasena": "admin123" }
```

Respuesta 200:

```json
{ "token": "<jwt>", "usuario": "admin", "rol": "ADMIN", "expiraEnSegundos": 7200 }
```

Error 401:

```json
{ "mensaje": "Usuario o contraseña incorrectos" }
```

### Usuarios del equipo

| Método | Ruta | Descripción | Acceso |
|---|---|---|---|
| POST | `/api/team/usuarios` | Crea usuario (siempre rol `TEAM`) | Solo `ADMIN` |
| GET | `/api/team/usuarios` | Lista usuarios (`id`, `usuario`, `rol`) | Solo `ADMIN` |

Request `POST /api/team/usuarios`:

```json
{ "usuario": "pedro", "contrasena": "clave123" }
```

Respuesta 201:

```json
{ "id": 2, "usuario": "pedro", "rol": "TEAM" }
```

Validaciones: usuario de 3 a 50 caracteres, contraseña de 6 a 72. El usuario se guarda en minúsculas. Errores: 400 validación, 401 sin token o expirado, 403 si no es `ADMIN`, 409 si ya existe. Ninguna respuesta incluye el hash de la contraseña.

### Matriz de acceso

| Ruta | Sin token | ADMIN | TEAM |
|---|---|---|---|
| `GET /api/productos`, `GET /api/productos/{codigo}` | Sí | Sí | Sí |
| `POST /api/compras` | Sí | Sí | Sí |
| `GET /swagger-ui/**`, `/v3/api-docs/**`, `/h2-console/**` | Sí | Sí | Sí |
| `POST /api/auth/login` | Sí | Sí | Sí |
| `POST/PUT/DELETE /api/productos` | No (401) | Sí | Sí |
| `GET /api/compras`, `GET /api/compras/{id}` | No (401) | Sí | Sí |
| `/api/team/**` | No (401) | Sí | No (403) |

Los errores 401/403 de Spring Security también usan `{ "mensaje": "..." }`.

### Productos

| Método | Ruta | Descripción | Respuesta |
|---|---|---|---|
| GET | `/api/productos` | Lista productos | 200 + arreglo de productos |
| GET | `/api/productos/{codigo}` | Obtiene un producto | 200 + producto / 404 |
| POST | `/api/productos` | Crea producto (equipo autenticado) | 201 + producto creado / 401 |
| PUT | `/api/productos/{codigo}` | Actualiza producto (equipo autenticado) | 200 + producto actualizado / 401 |
| DELETE | `/api/productos/{codigo}` | Elimina producto (equipo autenticado) | 204 / 401 |

### Compras

| Método | Ruta | Descripción | Respuesta |
|---|---|---|---|
| POST | `/api/compras` | Registra una compra (pública) | 201 + compra |
| GET | `/api/compras` | Lista compras (equipo autenticado) | 200 + arreglo / 401 |
| GET | `/api/compras/{id}` | Obtiene una compra por id (equipo autenticado) | 200 + compra / 404 / 401 |

## Contratos (JSON)

### Producto
```json
{
  "codigo": "JM001",
  "nombre": "Catan",
  "descripcion": "Un clásico juego de estrategia...",
  "precio": 29990,
  "stock": 10
}
```

### Crear/editar producto (`POST/PUT`)
```json
{
  "codigo": "JM003",         
  "nombre": "Nombre",
  "descripcion": "Descripción",
  "precio": 19990,
  "stock": 5
}
```
- `codigo` se usa al crear; en edición el identificador va en la URL (el backend no cambia el código).

### Crear compra (`POST /api/compras`)
Request:
```json
{
  "items": [
    { "codigo": "JM001", "cantidad": 2 }
  ]
}
```

Response 201:
```json
{
  "id": 1,
  "fecha": "2026-11-12T19:30:00Z",
  "items": [
    { "codigo": "JM001", "cantidad": 2, "precioUnitario": 29990, "subtotal": 59980 }
  ],
  "total": 59980
}
```

## Cómo probar con Swagger

1. Abrir `http://localhost:8080/swagger-ui.html`.
2. Ejecutar `POST /api/auth/login` con `admin` / `admin123` y copiar el valor de `token`.
3. Clic en **Authorize**, pegar solo el token (sin la palabra `Bearer`) y confirmar.
4. Ejecutar los endpoints protegidos: la cabecera `Authorization: Bearer <token>` se envía automáticamente.
5. Con el token de un usuario `TEAM`, `/api/team/**` responde 403.

## Errores
Las respuestas de error del backend usan el formato:

```json
{ "mensaje": "Texto legible para el usuario" }
```

Casos principales:
- **400**: datos inválidos (validaciones, JSON/tipos inválidos, parámetros inválidos).
- **401**: sin token, token inválido/expirado o credenciales incorrectas en el login.
- **403**: el token es válido pero el rol no tiene permiso (por ejemplo, `TEAM` en `/api/team/**`).
- **404**: recurso no encontrado (producto/compra).
- **409**: conflicto (usuario/código duplicado, stock insuficiente).

## Reglas de negocio implementadas en backend
- El servidor **calcula precios, subtotales y total** desde la base de datos (no confía en el cliente).
- Se validan todos los ítems antes de descontar stock.
- El descuento de stock y la creación de la compra se realizan en **transacción**.
- Control de concurrencia al descontar stock con actualización condicional (`stock >= cantidad`).
- Se guarda el **precio unitario** en el detalle de compra para preservar historial.

## Integración frontend (implementada)

- `src/services/api.js`: helper de `fetch` con manejo de JSON, errores `{ mensaje }` y soporte de `VITE_API_URL`.
- `src/services/productoServices.js`: CRUD de productos contra `/api/productos`.
- `src/services/compraServices.js`: `POST /api/compras` (público) y `GET /api/compras` (protegido).
- `src/services/authServices.js` y `src/services/usuarioTeamServices.js`: login y alta/listado del equipo.
- `src/utils/sesionTeam.js`: guarda token/usuario/rol en `sessionStorage` y detecta expiración del JWT.
- `src/components/RutaTeam.jsx` y `src/components/RutaAdmin.jsx`: protegen `/admin/*` y exigen `ADMIN` en `/admin/usuarios`.
- `src/pages/AdminUsuarios.jsx`: formulario y tabla de usuarios del equipo.
- `src/pages/Productos.jsx` y `src/pages/AdminProductos.jsx`: cargan datos desde la API y manejan errores.
- `src/pages/Carrito.jsx`: compra contra backend, muestra confirmación con datos reales y sincroniza el carrito local con catálogo/stock actual al cargar.

## Notas y pendientes futuros
- Asociar compras al usuario autenticado (el equipo ya tiene login JWT; las compras se mantienen públicas por decisión del proyecto).
- Aplicar descuentos (p. ej. correos `@duocuc.cl`) en el cálculo del servidor.
- Historial de compras en UI (el backend ya expone `GET /api/compras`).
- Mejorar política UX cuando cambia precio/stock de ítems guardados en `localStorage` (actualmente se ajustan/quitan según stock disponible al cargar el carrito).
- Si se despliega fuera de desarrollo, configurar `VITE_API_URL` y CORS/origen según el entorno.
