# Sistema de Gestión de Recursos Humanos para PyME

API REST con **Spring Boot + JPA + MySQL** y un frontend en **Angular** para gestionar
**empleados**, **departamentos** y **puestos**. `Empleado` es la entidad principal.

```text
Angular (localhost:4200)  ──HTTP/JSON──▶  Spring Boot (localhost:8080)  ──JPA──▶  MySQL (base "rrhh")
```

## Datos de la entrega

| Campo | Valor |
| --- | --- |
| Alumno | Ulises Mateo Bucchino |
| Curso | Backend Java |
| Comisión | 26224 |
| Docente | Miguel Nefle |
| Tipo de entrega | Final (entrega final del proyecto) |
| Repositorio | `repo-practicas-java-backend` |


## Dominio

```text
Departamento 1 ── N Puesto
Departamento 1 ── N Empleado
Puesto       1 ── N Empleado
```

- Estados de un empleado: `ACTIVO`, `LICENCIA`, `SUSPENDIDO`, `INACTIVO`.
- `DELETE /api/empleados/{id}` es una **baja lógica**: el estado pasa a `INACTIVO` y se registra
  `fechaEgreso`. Un empleado inactivo no puede modificarse ni darse de baja otra vez.
- El DNI y las fechas no se modifican al editar un empleado.
- El puesto de un empleado debe pertenecer al departamento indicado.

## Tecnologías

Java 17+, Spring Boot 4.1, Spring Web MVC, Spring Data JPA (Hibernate), Bean Validation, MySQL 8,
Maven (con wrapper), Angular 22 (componentes standalone, signals, formularios reactivos).

## Estructura

```text
├── pom.xml
├── src/main/java/com/ulises/rrhh/
│   ├── RrhhApplication.java
│   ├── config/        # CorsConfig (permite http://localhost:4200)
│   ├── controller/    # Endpoints REST
│   ├── dto/           # Requests, responses y ErrorResponse
│   ├── exception/     # Excepciones propias + GlobalExceptionHandler (@RestControllerAdvice)
│   ├── model/         # Entidades JPA
│   ├── repository/    # Spring Data JPA
│   ├── service/       # Reglas de negocio
│   └── util/          # Conversión entidad -> DTO
├── src/main/resources/
│   ├── application.properties          # local, ignorado por Git
│   └── application.properties.example  # plantilla
├── src/test/                           # Tests de la API (H2 en memoria)
├── frontend/                           # Angular
│   └── src/app/{core,models,services,shared,empleados,departamentos,puestos}
└── pruebas.http                        # Peticiones para REST Client (VS Code)
```

Flujo del backend: `controller → service → repository → MySQL`.

## Requisitos

- JDK 17 o superior
- Maven (o el wrapper incluido: `mvnw.cmd` / `./mvnw`)
- Node.js 20+ y npm
- MySQL 8 en ejecución en `localhost:3306`

## Cómo ejecutarlo

### 1. Base de datos

```sql
CREATE DATABASE rrhh CHARACTER SET utf8mb4;
```

Las tablas las crea Hibernate al iniciar (`spring.jpa.hibernate.ddl-auto=update`).

### 2. Configuración

Copiar `src/main/resources/application.properties.example` como
`src/main/resources/application.properties` y completar usuario y contraseña de MySQL:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/rrhh
spring.datasource.username=TU_USUARIO
spring.datasource.password=TU_PASSWORD
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
```

Ese archivo está en `.gitignore`: no se sube al repositorio.

### 3. Backend

```powershell
.\mvnw.cmd spring-boot:run      # Windows
./mvnw spring-boot:run          # Linux / macOS
```

La API queda en `http://localhost:8080`.

### 4. Frontend

```powershell
cd frontend
npm install
npm start
```

La aplicación queda en `http://localhost:4200`. La URL de la API está en
`frontend/src/app/core/api.ts`.

### 5. Tests

```powershell
.\mvnw.cmd test
```

Usan H2 en memoria (`src/test/resources/application.properties`), no tocan tu MySQL.

## Endpoints

### Empleados

| Método | Endpoint | Resultado |
| --- | --- | --- |
| GET | `/api/empleados` | `200` lista |
| GET | `/api/empleados/{id}` | `200` / `404` |
| POST | `/api/empleados` | `201` / `400` / `404` / `409` |
| PUT | `/api/empleados/{id}` | `200` / `400` / `404` / `409` |
| DELETE | `/api/empleados/{id}` | `204` / `400` / `404` |

Alta (`POST`):

```json
{
  "nombre": "Ana",
  "apellido": "Pérez",
  "dni": "40123456",
  "email": "ana.perez@example.com",
  "telefono": "1122334455",
  "fechaNacimiento": "1998-06-15",
  "fechaIngreso": "2024-03-01",
  "departamentoId": 1,
  "puestoId": 1
}
```

Modificación (`PUT`):

```json
{
  "nombre": "Ana",
  "apellido": "Pérez",
  "email": "ana.perez@example.com",
  "telefono": "1199887766",
  "departamentoId": 1,
  "puestoId": 2
}
```

### Departamentos

| Método | Endpoint | Resultado |
| --- | --- | --- |
| GET | `/api/departamentos` | `200` |
| GET | `/api/departamentos/{id}` | `200` / `404` |
| POST | `/api/departamentos` | `201` / `400` / `409` |

```json
{ "nombre": "Sistemas", "descripcion": "Desarrollo y soporte" }
```

### Puestos

| Método | Endpoint | Resultado |
| --- | --- | --- |
| GET | `/api/puestos` | `200` |
| GET | `/api/puestos?departamentoId={id}` | `200` / `404` |
| GET | `/api/puestos/{id}` | `200` / `404` |
| POST | `/api/puestos` | `201` / `400` / `404` / `409` |

```json
{ "nombre": "Desarrollador Backend", "descripcion": "APIs Java", "nivel": "Junior", "departamentoId": 1 }
```

## Validaciones

| Campo | Regla |
| --- | --- |
| nombre, apellido | Obligatorios, máximo 100 caracteres |
| dni | 7 u 8 dígitos, único |
| email | Formato válido, máximo 150 caracteres, único |
| telefono | Obligatorio, máximo 30 caracteres |
| fechaNacimiento | Obligatoria y anterior a hoy |
| fechaIngreso | Obligatoria, no futura y no anterior al nacimiento |
| departamentoId, puestoId | Obligatorios y existentes; el puesto debe pertenecer al departamento |

## Códigos HTTP y errores

| Código | Cuándo |
| --- | --- |
| `200` | Lectura o actualización correcta |
| `201` | Recurso creado |
| `204` | Baja lógica realizada |
| `400` | Validación, JSON inválido o regla de negocio (p. ej. empleado inactivo) |
| `404` | Recurso inexistente |
| `409` | DNI, email o nombre duplicado |

`GlobalExceptionHandler` (`@RestControllerAdvice`) devuelve siempre el mismo formato:

```json
{
  "fecha": "2026-11-30T22:30:00",
  "estado": 400,
  "error": "Bad Request",
  "mensaje": "La solicitud contiene datos invalidos.",
  "ruta": "/api/empleados",
  "detalles": ["dni: El DNI debe contener 7 u 8 digitos."]
}
```

Excepciones propias: `RecursoNoEncontradoException` (y sus hijas `EmpleadoNoEncontradoException`,
`DepartamentoNoEncontradoException`, `PuestoNoEncontradoException`), `RecursoDuplicadoException`,
`ReglaNegocioException` y `EmpleadoInactivoException`.

## Frontend

| Ruta | Pantalla |
| --- | --- |
| `/empleados` | Listado con búsqueda por texto, filtro por estado, edición y baja con confirmación |
| `/empleados/nuevo` | Alta (el selector de puesto depende del departamento elegido) |
| `/empleados/:id/editar` | Edición (DNI y fechas bloqueados) |
| `/departamentos` | Listado y alta |
| `/puestos` | Listado con filtro por departamento y alta |

Los errores devueltos por la API (`mensaje` y `detalles`) se muestran en pantalla.

## Pruebas manuales

`pruebas.http` contiene peticiones para la extensión **REST Client** de VS Code. Ejecutarlas en
orden: departamento, puesto y empleado (los ids `1` asumen una base vacía).