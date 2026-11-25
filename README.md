# CoWorkHub – Sistema de gestión de reservas

## Descripción del proyecto

CoWorkHub es una API REST desarrollada con Spring Boot para administrar una red de espacios de coworking. Permite gestionar sedes, salas, equipamientos, miembros, planes de membresía, servicios adicionales y reservas.

El sistema permite controlar la disponibilidad de las salas, calcular los costos de las reservas, gestionar cancelaciones y controlar el acceso según el rol de cada usuario.

## Tecnologías utilizadas

- Java 21
- Spring Boot
- Spring Data JPA
- Hibernate
- MySQL 8
- Maven
- Spring Security
- JWT (JSON Web Token)
- BCrypt
- Swagger / OpenAPI
- Docker (para ejecutar MySQL, si se utiliza)

## Arquitectura del proyecto

El proyecto está organizado por capas para separar responsabilidades:

```text
src/main/java/com/coworkhub/
│
├── business/
│   ├── service/
│   ├── impl/
│   └── exception/
│
├── config/
│
├── persistence/
│   ├── entity/
│   └── repository/
│
├── presentation/
│   ├── controller/
│   ├── dto/
│   ├── mapper/
│   ├── exception/
│   └── documentation/
│
└── security/
```

## Funcionalidades principales

- Gestión de sedes.
- Gestión de salas y equipamientos.
- Gestión de planes de membresía.
- Gestión de miembros y cuentas de usuario.
- Gestión de servicios adicionales.
- Consulta de disponibilidad de salas.
- Creación y administración de reservas.
- Confirmación, cancelación y finalización de reservas.
- Cálculo de costos y consumo de horas.
- Autenticación mediante JWT.
- Autorización mediante roles.
- Documentación interactiva con Swagger.

## Roles y permisos

| Rol | Permisos |
|---|---|
| ADMIN | Administración completa del sistema y los catálogos. |
| RECEPTIONIST | Gestión de miembros y reservas. |
| MEMBER | Consulta de catálogos, disponibilidad y gestión de sus propias reservas y consumo. |

## Requisitos previos

Antes de ejecutar el proyecto necesitas:

- Java JDK 21.
- Maven (el proyecto puede ejecutarse con Maven Wrapper).
- MySQL 8.
- Git (para clonar el repositorio).

## Configuración de la base de datos

Crea una base de datos MySQL llamada `coworkhub`.

```sql
CREATE DATABASE coworkhub;
```

Configura las credenciales de conexión en:

`src/main/resources/application.properties`

Ejemplo:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/coworkhub
spring.datasource.username=TU_USUARIO
spring.datasource.password=TU_PASSWORD

spring.jpa.hibernate.ddl-auto=update
```

Reemplaza las credenciales por las configuradas en tu entorno.

**Importante:** conserva la configuración de Hibernate que utiliza tu proyecto para no eliminar datos existentes.

## Ejecutar el proyecto

Desde la raíz del proyecto, abre una terminal y ejecuta:

En Windows:

```bash
.\mvnw.cmd clean install
```

Después inicia la aplicación:

```bash
.\mvnw.cmd spring-boot:run
```

También puedes ejecutarla desde tu IDE.

La API estará disponible en:

`http://localhost:8080`

## Documentación Swagger

CoWorkHub utiliza Swagger UI para documentar y probar los endpoints.

Dirección:

http://localhost:8080/swagger-ui/index.html

Documentación OpenAPI en formato JSON:

http://localhost:8080/v3/api-docs

El archivo de documentación exportado se encuentra en:

`docs/openapi.json`

Para probar los endpoints protegidos, inicia sesión y utiliza el token JWT mediante el botón **Authorize** de Swagger.

## Autenticación

El inicio de sesión se realiza mediante:

`POST /api/auth/login`

El sistema valida las credenciales y devuelve un token JWT.

El perfil del usuario autenticado se consulta mediante:

`GET /api/auth/perfil`

El token debe enviarse en las solicitudes protegidas utilizando el encabezado:

```text
Authorization: Bearer <token>
```

La duración del token configurada para el proyecto es de 60 minutos.

## Manejo de errores

La API contempla los siguientes códigos HTTP:

| Código | Descripción |
|---|---|
| 200 | Solicitud procesada correctamente. |
| 201 | Recurso creado correctamente. |
| 400 | Datos inválidos o errores de validación. |
| 401 | Usuario no autenticado o token inválido. |
| 403 | Acceso denegado por permisos. |
| 404 | Recurso no encontrado. |
| 409 | Conflicto con una regla de negocio. |

## Reglas de negocio

El sistema implementa reglas para:

- Evitar reservas simultáneas de una misma sala.
- Validar duración y horarios de las reservas.
- Verificar la disponibilidad y capacidad de las salas.
- Impedir reservas de miembros suspendidos.
- Controlar los límites de reservas y horas de membresía.
- Calcular los costos de las reservas y servicios.
- Aplicar las reglas de cancelación.
- Controlar las transiciones de estado.
- Evitar eliminar recursos que estén en uso.

## Estructura de entregables

```text
CoWorkHub/
│
├── src/
│   └── main/
│       ├── java/
│       └── resources/
│           ├── application.properties
│           └── import.sql
│
├── docs/
│   └── openapi.json
│
├── README.md
├── pom.xml
└── mvnw
```

## Autor
 Jessica Urrego
Proyecto académico desarrollado como integración de los módulos de Spring Boot, Java, persistencia de datos, API REST, seguridad y documentación de servicios web.
