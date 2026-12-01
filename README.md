# PixelVault API — Videogame Store

API REST desarrollada con **Spring Boot** para la gestión integral de una tienda de videojuegos: control de inventario, estudios desarrolladores, clientes, registro de ventas y autenticación/autorización *stateless* mediante **JWT**.

---

## Tabla de Contenidos

- [Características Principales](#-características-principales)
- [Stack Tecnológico](#-stack-tecnológico)
- [Arquitectura y Estructura del Proyecto](#-arquitectura-y-estructura-del-proyecto)
- [Modelo de Dominio](#-modelo-de-dominio)
- [Puesta en Marcha](#-puesta-en-marcha)
- [Seguridad y Roles](#-seguridad-y-roles)
- [Referencia de Endpoints](#-referencia-de-endpoints)
- [Ejemplos de Uso](#-ejemplos-de-uso)
- [Configuración](#-configuración)

---

## Características Principales

- **Autenticación y Autorización con JWT:** Seguridad *stateless* basada en tokens firmados (`jjwt`) y control de acceso por roles (`ADMIN`, `EMPLOYEE`, `CUSTOMER`).
- **Registro Seguro y Gestión de Personal:** El registro público (`/api/auth/register`) asigna automáticamente el rol base `CUSTOMER`, mientras que la creación de cuentas con roles privilegiados queda restringida al administrador (`/api/admin/register`).
- **Catálogo e Inventario:** CRUD completo de videojuegos y desarrolladoras con filtros por plataforma, rango de precios y juegos sin stock.
- **Paginación Estandarizada:** Todos los endpoints de listado utilizan `Pageable` con serialización DTO (`via-dto`), tamaño por defecto de 50 elementos y máximo de 100.
- **Gestión Transaccional de Ventas:** Registro de ventas (`@Transactional`) con verificación de stock disponible, decremento atómico en base de datos y cálculo automático del importe total.
- **Manejo Global de Errores:** Respuestas estructuradas mediante `ProblemDetail` (`GlobalExceptionHandler`) y validaciones declarativas con Jakarta Validation.
- **Documentación OpenAPI / Swagger UI:** Exploración y pruebas interactivas con soporte integrado para autenticación Bearer JWT.
- **Datos Iniciales Automáticos:** Carga de catálogo base (`data.sql`) y creación automática de un usuario administrador al arrancar (`DataInitializer`).

---

## Stack Tecnológico

| Tecnología | Versión / Detalle |
| --- | --- |
| **Lenguaje** | Java 21 |
| **Framework** | Spring Boot 4.1.3 |
| **Web & REST** | Spring Boot Starter WebMVC |
| **Persistencia** | Spring Data JPA / Hibernate (`default_batch_fetch_size=20`) |
| **Base de Datos** | H2 Database (en memoria) |
| **Seguridad** | Spring Security + JJWT `0.12.6` (`jjwt-api`, `jjwt-impl`, `jjwt-jackson`) |
| **Validación** | Spring Boot Starter Validation (Jakarta Validation) |
| **Documentación API** | Springdoc OpenAPI Starter WebMVC UI `3.2.0` |
| **Build & Tests** | Gradle (`./gradlew`) + JUnit 5 |

---

## Arquitectura y Estructura del Proyecto

El proyecto sigue una arquitectura en capas clásica:

```text
src/main/java/com/gon/store/
├── StoreApplication.java              # Punto de entrada de la aplicación
├── config/
│   ├── ApplicationConfig.java         # Beans de autenticación y PasswordEncoder (BCrypt)
│   ├── DataInitializer.java           # Seeder del usuario administrador inicial
│   ├── JwtAuthenticationFilter.java   # Filtro de validación JWT por petición
│   ├── OpenApiConfig.java             # Definición OpenAPI y esquema bearerAuth
│   └── SecurityConfig.java            # Reglas HTTP, sesión stateless y CORS
├── controller/                        # Controladores REST (/api/...)
├── dto/                               # Records DTO de entrada y salida
├── entity/                            # Entidades JPA y enum Rol
├── exception/                         # Excepciones de negocio y GlobalExceptionHandler
├── repository/                        # Interfaces JpaRepository
└── service/                           # Lógica de negocio y transacciones
```

Recursos adicionales en `src/main/resources/`:
- `application.properties`: Configuración de la aplicación, paginación, Hibernate y JWT.
- `data.sql`: Datos semilla iniciales de videojuegos.

---

## Modelo de Dominio

- **`User`** (`USERS`): Usuarios autenticables (`UserDetails`) con `username`, `password` (BCrypt) y `rol` (`ADMIN`, `EMPLOYEE`, `CUSTOMER`).
- **`Developer`** (`DEVELOPER`): Estudios desarrolladores con `name`, `country`, `website` y relación `1:N` con `VideoGame`.
- **`VideoGame`** (`VIDEOGAME`): Catálogo con `title`, `platform`, `category`, `price`, `stock`, `releaseDate` y relación `N:1` con `Developer`.
- **`Customer`** (`CUSTOMER`): Clientes registrados con `name`, `email` (único), `phoneNumber` y `registrationDate` autogenerada.
- **`Sale`** (`SALE`): Ventas asociadas a un `Customer` (`N:1`) y una lista de `VideoGame` (`N:M` en tabla `SALES_VIDEOGAME`), con `saleDate` y `total` calculados automáticamente en `@PrePersist`.

---

## Puesta en Marcha

### Requisitos previos

- **JDK 21** instalado y configurado.
- No es necesario instalar Gradle manualmente (el proyecto incluye **Gradle Wrapper**).

### 1. Clonar el repositorio

```bash
git clone <url-del-repositorio>
cd store
```

### 2. Ejecutar la aplicación

En Linux / macOS:
```bash
./gradlew bootRun
```

En Windows:
```powershell
gradlew.bat bootRun
```

La API quedará disponible por defecto en `http://localhost:8080`.

### 3. Ejecutar los tests

```bash
./gradlew test
```

### 4. Accesos útiles en desarrollo

- **Swagger UI:** [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
- **OpenAPI JSON:** [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs)
- **Consola H2:** [http://localhost:8080/h2-console](http://localhost:8080/h2-console)

> **Usuario administrador inicial:** Al arrancar por primera vez, `DataInitializer` crea automáticamente el usuario `admin` con contraseña `admin123` y rol `ADMIN` si no existe en la base de datos.

---

## Seguridad y Roles

La API funciona en modo **stateless** (`SessionCreationPolicy.STATELESS`). Para acceder a rutas protegidas debes enviar el token obtenido al autenticarte en la cabecera:

```http
Authorization: Bearer <tu_token_jwt>
```

### Reglas de acceso principales (`SecurityConfig`)

| Recurso / Regla | Acceso permitido |
| --- | --- |
| `/swagger-ui/**`, `/swagger-ui.html`, `/v3/api-docs/**` | Público |
| `/h2-console/**` | Público |
| `POST /api/auth/**` | Público |
| `GET /api/videogames/**` | Público |
| `/api/admin/**` | Solo `ROLE_ADMIN` |
| `DELETE /api/**` | Solo `ROLE_ADMIN` |
| `/api/videogames/**` (escritura) | `ROLE_EMPLOYEE` o `ROLE_ADMIN` |
| Resto de endpoints autentificados (`/api/auth/me`, `/api/customer/**`, `/api/developer/**`, `/api/sale/**`) | Cualquier usuario autenticado |

### CORS

Configurado en `SecurityConfig` para permitir peticiones desde frontends locales:
- Orígenes: `http://localhost:4200`, `http://127.0.0.1:4200`
- Métodos: `GET`, `POST`, `PUT`, `DELETE`, `OPTIONS`
- Cabeceras: `Authorization`, `Content-Type`

---

## Referencia de Endpoints

### Autenticación (`/api/auth`)

| Método | Ruta | Descripción | Acceso |
| --- | --- | --- | --- |
| `POST` | `/api/auth/register` | Registra un usuario con rol `CUSTOMER` y devuelve JWT | Público |
| `POST` | `/api/auth/login` | Autentica credenciales y devuelve JWT, `username` y `role` | Público |
| `GET` | `/api/auth/me` | Devuelve el perfil del usuario autenticado | Autenticado |

### Administración (`/api/admin`)

| Método | Ruta | Descripción | Acceso |
| --- | --- | --- | --- |
| `POST` | `/api/admin/register` | Crea un usuario asignando su `Rol` (`ADMIN`, `EMPLOYEE`, `CUSTOMER`) | `ADMIN` |

### Videojuegos (`/api/videogames`)

| Método | Ruta | Descripción | Acceso |
| --- | --- | --- | --- |
| `GET` | `/api/videogames` | Lista paginada de todos los videojuegos | Público |
| `GET` | `/api/videogames/{id}` | Obtiene un videojuego por ID | Público |
| `GET` | `/api/videogames/platform/{platform}` | Lista paginada filtrada por plataforma | Público |
| `GET` | `/api/videogames/price?minPrice=...&maxPrice=...` | Lista paginada filtrada por rango de precios | Público |
| `GET` | `/api/videogames/out-of-stock` | Lista paginada de videojuegos con `stock = 0` | Público |
| `POST` | `/api/videogames` | Crea un nuevo videojuego (`201 Created` + `Location`) | `EMPLOYEE` / `ADMIN` |
| `PUT` | `/api/videogames/{id}` | Actualiza un videojuego existente (`204 No Content`) | `EMPLOYEE` / `ADMIN` |
| `DELETE` | `/api/videogames/{id}` | Elimina un videojuego por ID (`204 No Content`) | `ADMIN` |

### Desarrolladoras (`/api/developer`)

| Método | Ruta | Descripción | Acceso |
| --- | --- | --- | --- |
| `GET` | `/api/developer` | Lista paginada de desarrolladoras | Autenticado |
| `GET` | `/api/developer/{id}` | Obtiene una desarrolladora por ID | Autenticado |
| `POST` | `/api/developer` | Registra una nueva desarrolladora (`201 Created` + `Location`) | Autenticado |
| `PUT` | `/api/developer/{id}` | Actualiza una desarrolladora por ID (`204 No Content`) | Autenticado |

### Clientes (`/api/customer`)

| Método | Ruta | Descripción | Acceso |
| --- | --- | --- | --- |
| `POST` | `/api/customer` | Registra un cliente (`201 Created` + `Location`) | Autenticado |
| `GET` | `/api/customer/{id}` | Obtiene un cliente por ID | Autenticado |
| `GET` | `/api/customer/{id}/ventas` | Lista paginada de ventas de un cliente | Autenticado |
| `PUT` | `/api/customer/{id}` | Actualiza los datos de un cliente (`204 No Content`) | Autenticado |
| `DELETE` | `/api/customer/{id}` | Elimina un cliente por ID (`204 No Content`) | `ADMIN` |

### Ventas (`/api/sale`)

| Método | Ruta | Descripción | Acceso |
| --- | --- | --- | --- |
| `POST` | `/api/sale` | Registra una venta, valida stock y lo decrementa (`201 Created` + `Location`) | Autenticado |

> **Parámetros de paginación soportados:** `?page=0&size=50&sort=campo,asc`

---

## Ejemplos de Uso

### Iniciar sesión como administrador

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'
```

### Registrar un usuario público

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"player1","password":"password123"}'
```

### Crear un empleado (requiere token de `ADMIN`)

```bash
curl -X POST http://localhost:8080/api/admin/register \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <ADMIN_TOKEN>" \
  -d '{"username":"employee1","password":"password123","rol":"EMPLOYEE"}'
```

### Consultar catálogo paginado de videojuegos

```bash
curl "http://localhost:8080/api/videogames?page=0&size=10&sort=title,asc"
```

### Registrar una venta

```bash
curl -X POST http://localhost:8080/api/sale \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <TOKEN>" \
  -d '{"customerId":1,"videogamesId":[99,100]}'
```

---

## Configuración

Principales propiedades definidas en `src/main/resources/application.properties`:

```properties
spring.application.name=store

spring.data.web.pageable.default-page-size=50
spring.data.web.pageable.max-page-size=100
spring.data.web.pageable.serialization-mode=via-dto
spring.jpa.defer-datasource-initialization=true
spring.jpa.properties.hibernate.default_batch_fetch_size=20

jwt.secret=...
jwt.expiration=86400000
```

> [!IMPORTANT]
> Para un entorno de producción, externaliza `jwt.secret` mediante variables de entorno, cambia las credenciales del administrador inicial y sustituye H2 en memoria por una base de datos persistente (como PostgreSQL o MySQL).
