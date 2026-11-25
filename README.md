# CoWorkHub – Sistema de Gestión de Espacios de Coworking

## 1. Descripción del proyecto

**CoWorkHub** es una API REST desarrollada con Java y Spring Boot para administrar una red de espacios de coworking. El sistema permite gestionar sedes, salas, equipos, miembros, planes de membresía, servicios adicionales y reservas.

Su objetivo principal es facilitar la administración de los espacios de trabajo, controlar la disponibilidad de las salas, evitar reservas simultáneas y aplicar las reglas de negocio relacionadas con las reservas y las membresías.

La aplicación cuenta con autenticación mediante JWT y autorización basada en roles, de manera que cada usuario pueda acceder únicamente a las funcionalidades que le corresponden.

## 2. Tecnologías utilizadas

| Tecnología | Uso |
|---|---|
| Java 21 | Lenguaje de programación |
| Spring Boot 4.1.x | Desarrollo de la API REST |
| Spring Web | Creación de controladores y endpoints |
| Spring Data JPA | Persistencia y acceso a datos |
| Hibernate | Mapeo entre objetos Java y tablas de MySQL |
| MySQL 8 | Sistema gestor de base de datos |
| Maven | Gestión de dependencias y construcción |
| Spring Security | Autenticación y autorización |
| JWT | Generación y validación de tokens |
| BCrypt | Cifrado de contraseñas |
| Jakarta Validation | Validación de datos de entrada |
| Swagger / OpenAPI | Documentación y pruebas de la API |
| Docker | Ejecución del entorno de base de datos |

## 3. Arquitectura del proyecto

El proyecto utiliza una arquitectura por capas, separando las responsabilidades para facilitar el mantenimiento, la organización y la escalabilidad del código.

La aplicación se divide principalmente en tres capas:

- **Presentation:** recibe las solicitudes HTTP, valida los datos de entrada y devuelve las respuestas al cliente.
- **Business:** contiene los servicios y las reglas de negocio que controlan el comportamiento de la aplicación.
- **Persistence:** administra las entidades y la comunicación con la base de datos.

También cuenta con paquetes de configuración, seguridad y manejo de excepciones.

## 4. Estructura de paquetes

La estructura principal del proyecto es la siguiente:

```text
src/
└── main/
    ├── java/
    │   └── com/
    │       └── coworkhub/
    │           │
    │           ├── business/
    │           │   ├── service/
    │           │   ├── impl/
    │           │   └── exception/
    │           │
    │           ├── config/
    │           │
    │           ├── persistence/
    │           │   ├── entity/
    │           │   └── repository/
    │           │
    │           ├── presentation/
    │           │   ├── controller/
    │           │   ├── dto/
    │           │   ├── mapper/
    │           │   └── exception/
    │           │
    │           ├── security/
    │           │
    │           └── CoworkhubApplication.java
    │
    └── resources/
        ├── application.properties
        └── import.sql
```

### 4.1. Paquete `business`

Es la capa encargada de implementar la lógica de negocio del sistema. Aquí se definen las operaciones que puede realizar la aplicación y las condiciones que deben cumplirse antes de ejecutarlas.

**`business/service`**

Contiene las interfaces de los servicios. Estas definen las operaciones disponibles para cada módulo, sin incluir directamente su implementación.

Su función es establecer un contrato entre los controladores y la lógica de negocio.

**`business/impl`**

Contiene las clases que implementan las interfaces de los servicios.

Aquí se ejecutan las operaciones principales del sistema, como crear reservas, consultar disponibilidad, administrar miembros y calcular los costos de los servicios.

También se aplican las reglas de negocio antes de guardar o modificar información.

**`business/exception`**

Contiene las excepciones relacionadas con las reglas de negocio.

Permite representar situaciones como recursos inexistentes, registros duplicados o acciones que no están permitidas según las condiciones del sistema.

### 4.2. Paquete `config`

Contiene las clases de configuración general de Spring Boot.

Su responsabilidad es definir componentes y configuraciones necesarias para el funcionamiento de la aplicación, por ejemplo:

- Configuración de beans.
- Configuración de componentes compartidos.
- Configuración del reloj del sistema (`Clock`).
- Configuración del codificador de contraseñas (`PasswordEncoder`).
- Validaciones de configuración durante el inicio de la aplicación.

Este paquete permite centralizar configuraciones y evitar que se repitan en diferentes partes del proyecto.

### 4.3. Paquete `persistence`

Es la capa encargada de la persistencia de los datos. Se comunica con MySQL mediante Spring Data JPA e Hibernate.

**`persistence/entity`**

Contiene las entidades del sistema. Cada entidad representa una estructura de información que se relaciona con una tabla de la base de datos.

Entre las entidades principales del proyecto se encuentran:

- `Location`: representa las sedes del coworking.
- `Room`: representa las salas disponibles.
- `Equipment`: representa los equipos asociados a las salas.
- `MembershipPlan`: representa los planes de membresía.
- `Member`: representa los clientes o miembros del coworking.
- `UserAccount`: representa las cuentas utilizadas para iniciar sesión.
- `Booking`: representa las reservas realizadas.
- `AdditionalService`: representa los servicios adicionales.
- `BookingItem`: representa los servicios asociados a una reserva.

En estas clases se definen los atributos, las relaciones entre entidades y las anotaciones de JPA.

**`persistence/repository`**

Contiene las interfaces encargadas de acceder a la base de datos.

Estas interfaces utilizan Spring Data JPA para realizar operaciones como:

- Consultar registros.
- Buscar información por identificadores.
- Guardar nuevos registros.
- Actualizar información.
- Eliminar registros.
- Consultar información mediante métodos derivados o consultas personalizadas.

Los repositorios permiten separar el acceso a los datos de la lógica de negocio.

### 4.4. Paquete `presentation`

Es la capa que permite la comunicación entre los clientes y la API REST.

Recibe las solicitudes HTTP, coordina las operaciones mediante los servicios y entrega las respuestas correspondientes.

**`presentation/controller`**

Contiene los controladores REST que exponen los endpoints de la aplicación.

Cada controlador se encarga de recibir las solicitudes, interpretar los parámetros, utilizar los servicios correspondientes y devolver las respuestas HTTP.

Los principales módulos de controladores son:

- `LocationController`: administración de sedes.
- `RoomController`: administración de salas.
- `EquipmentController`: administración de equipos.
- `MemberController`: administración de miembros.
- `MembershipPlanController`: administración de planes.
- `AdditionalServiceController`: administración de servicios adicionales.
- `BookingController`: gestión de reservas.
- `AvailabilityController`: consulta de disponibilidad.
- `AuthController`: autenticación y consulta del perfil.
- `UserAccountController`: administración de cuentas de usuario.

**`presentation/dto`**

Contiene los objetos de transferencia de datos (DTO).

Los DTO permiten definir qué información recibe y devuelve la API, evitando exponer directamente las entidades de la base de datos.

Se utilizan para:

- Recibir datos en las solicitudes.
- Devolver información en las respuestas.
- Validar los datos enviados por los usuarios.
- Controlar qué atributos pueden ser consultados o modificados.

**`presentation/mapper`**

Contiene los componentes encargados de convertir entidades en DTO y DTO en entidades cuando corresponde.

Su función es separar la transformación de datos de los controladores y los servicios.

Por ejemplo, permite transformar una entidad `Room` en un objeto de respuesta `RoomResponse` antes de enviarlo al cliente.

**`presentation/exception`**

Contiene el manejo global de excepciones de la API.

Mediante `@RestControllerAdvice`, permite capturar errores generados durante las solicitudes y devolver respuestas HTTP estructuradas.

Esto ayuda a mantener un formato uniforme para errores como:

- Recursos no encontrados.
- Errores de validación.
- Registros duplicados.
- Conflictos con las reglas de negocio.
- Errores de integridad de datos.

### 4.5. Paquete `security`

Contiene los componentes relacionados con la seguridad de la aplicación.

Se encarga de implementar la autenticación mediante JWT y controlar el acceso a los endpoints según los roles de los usuarios.

Entre sus responsabilidades se encuentran:

- Cargar los datos de los usuarios para autenticarlos.
- Generar y validar tokens JWT.
- Interceptar solicitudes HTTP mediante filtros.
- Configurar las reglas de acceso.
- Proteger los endpoints.
- Aplicar restricciones según el rol y la propiedad de los recursos.

Entre los componentes trabajados se encuentran:

- `CustomUserDetailsService`: carga la información del usuario para el proceso de autenticación.
- `JwtService`: genera y valida los tokens JWT.
- `JwtAuthenticationFilter`: verifica el token enviado en las solicitudes protegidas.

La configuración de seguridad también permite trabajar con contraseñas protegidas mediante BCrypt y autenticación sin estado (*stateless*).

### 4.6. Clase principal `CoworkhubApplication`

Es el punto de entrada de la aplicación Spring Boot.

Contiene la anotación `@SpringBootApplication` y permite iniciar el contexto de Spring, detectar los componentes y poner en funcionamiento la API.

## 5. Funcionamiento de la arquitectura

Cuando un cliente realiza una solicitud a la API, el flujo general es el siguiente:

1. El cliente envía una solicitud HTTP a un endpoint.
2. Spring Security verifica la autenticación y los permisos del usuario cuando corresponde.
3. El controlador recibe la solicitud y procesa los datos de entrada.
4. El controlador utiliza el servicio correspondiente.
5. El servicio ejecuta las reglas de negocio.
6. El repositorio realiza las operaciones necesarias en MySQL.
7. Los datos se transforman en DTO para construir la respuesta.
8. El controlador devuelve la respuesta HTTP al cliente.

Este flujo permite mantener separadas las responsabilidades y facilita las modificaciones futuras.

## 6. Funcionalidades principales

### Gestión de sedes
- Registrar sedes.
- Consultar sedes.
- Actualizar información.
- Eliminar sedes cuando las reglas del sistema lo permiten.

### Gestión de salas
- Registrar y administrar salas.
- Asociar equipos a las salas.
- Consultar capacidad, tarifa y estado.
- Identificar salas activas e inactivas.

### Gestión de equipos
- Registrar equipos disponibles.
- Consultar y administrar el inventario.
- Asociar equipos con las salas correspondientes.

### Gestión de miembros
- Registrar miembros.
- Consultar y actualizar información.
- Suspender y reactivar miembros.
- Administrar las cuentas relacionadas.

### Gestión de membresías
- Administrar planes.
- Definir horas incluidas.
- Configurar descuentos por horas adicionales.
- Establecer límites de reservas activas.

### Gestión de reservas
- Crear reservas.
- Consultar reservas.
- Confirmar reservas.
- Completar reservas.
- Cancelar reservas.
- Agregar o eliminar servicios adicionales.
- Consultar la disponibilidad de las salas.

### Gestión de servicios adicionales
- Registrar servicios.
- Consultar precios.
- Asociar servicios a las reservas.

### Autenticación y autorización
- Iniciar sesión.
- Generar tokens JWT.
- Consultar el perfil del usuario autenticado.
- Restringir funcionalidades según el rol.

## 7. Roles del sistema

El sistema maneja tres roles principales:

| Rol | Responsabilidades |
|---|---|
| ADMIN | Tiene acceso administrativo y puede gestionar los catálogos del sistema. |
| RECEPTIONIST | Administra miembros y gestiona las reservas. |
| MEMBER | Consulta catálogos y disponibilidad, y administra sus propias reservas según los permisos establecidos. |

La seguridad se implementa mediante Spring Security, JWT y controles de autorización.

## 8. Reglas de negocio

CoWorkHub implementa reglas para mantener la integridad de las reservas y la información del sistema.

Entre las principales se encuentran:

- Evitar reservas simultáneas para una misma sala.
- Controlar la duración permitida de las reservas.
- Validar los horarios de apertura y cierre de cada sede.
- Exigir que las reservas se realicen con anticipación.
- Verificar que la sala esté activa y tenga capacidad suficiente.
- Permitir reservas únicamente a miembros activos.
- Controlar el límite de reservas activas según el plan.
- Calcular el costo de las salas y los servicios adicionales.
- Aplicar tarifas de cancelación según el tiempo restante.
- Controlar las transiciones de estado de las reservas.
- Evitar modificaciones de servicios cuando la reserva ya no está pendiente.
- Evitar la eliminación de registros que estén siendo utilizados por otras entidades.

## 9. Configuración de la base de datos

El proyecto utiliza MySQL 8 como sistema gestor de base de datos.

Crear la base de datos:

```sql
CREATE DATABASE coworkhub;
```

La configuración de conexión se realiza desde:

`src/main/resources/application.properties`

Ejemplo de configuración:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/coworkhub
spring.datasource.username=root
spring.datasource.password=TU_PASSWORD

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
```

**Importante:** reemplazar `TU_PASSWORD` por la contraseña correspondiente a la instalación local de MySQL.

La propiedad `ddl-auto=update` permite actualizar el esquema sin solicitar la recreación completa de las tablas. Se debe tener precaución al cambiar esta configuración para no perder información existente.

## 10. Ejecución del proyecto

### Requisitos previos

- Java JDK 21.
- Maven o Maven Wrapper.
- MySQL 8.
- IDE como Visual Studio Code o IntelliJ IDEA.

### Clonar el repositorio

```bash
git clone URL_DEL_REPOSITORIO
```

Ingresar a la carpeta del proyecto:

```bash
cd coworkhub
```

### Compilar el proyecto

En Windows:

```powershell
.\mvnw.cmd clean install
```

### Ejecutar la aplicación

```powershell
.\mvnw.cmd spring-boot:run
```

Si la aplicación inicia correctamente, estará disponible en:

```text
http://localhost:8080
```

## 11. Documentación de la API con Swagger

El proyecto utiliza Swagger/OpenAPI para documentar los endpoints y facilitar las pruebas de la API.

**Interfaz Swagger UI:**

```text
http://localhost:8080/swagger-ui/index.html
```

**Documento OpenAPI:**

```text
http://localhost:8080/v3/api-docs
```

El archivo exportado de la documentación se encuentra en:

```text
docs/openapi.json
```

Desde Swagger UI es posible consultar los endpoints, revisar parámetros, visualizar respuestas y probar las operaciones disponibles.

Para los endpoints protegidos se utiliza el botón **Authorize**, enviando el token JWT con el formato:

```text
Bearer TU_TOKEN
```

## 12. Autenticación

El sistema utiliza autenticación basada en JWT.

El proceso general es:

1. El usuario envía sus credenciales al endpoint de inicio de sesión.
2. La aplicación valida las credenciales.
3. Si son correctas, genera un token JWT.
4. El cliente utiliza el token para acceder a los endpoints protegidos.
5. Spring Security valida el token y los permisos del usuario.

Endpoint de inicio de sesión:

```http
POST /api/auth/login
```

Consulta del perfil autenticado:

```http
GET /api/auth/perfil
```

El token tiene una duración de 60 minutos, según la configuración del proyecto.

## 13. Respuestas HTTP

La API utiliza códigos de estado HTTP para indicar el resultado de las operaciones.

| Código | Descripción |
|---|---|
| 200 | Solicitud procesada correctamente. |
| 201 | Recurso creado correctamente. |
| 204 | Operación realizada sin contenido de respuesta. |
| 400 | Datos de entrada inválidos. |
| 401 | Usuario no autenticado o token inválido. |
| 403 | Usuario sin permisos para realizar la operación. |
| 404 | Recurso no encontrado. |
| 409 | Conflicto con las reglas de negocio o los datos existentes. |
| 500 | Error interno inesperado del servidor. |

## 14. Pruebas de la API

Los endpoints pueden probarse mediante Swagger UI o herramientas como Postman.

Se deben verificar escenarios relacionados con:

- Creación de reservas.
- Prevención de reservas simultáneas.
- Validación de horarios y duración.
- Cálculo de costos.
- Cancelaciones y tarifas.
- Cambios de estado.
- Restricciones de acceso por rol.
- Protección de endpoints mediante JWT.
- Validación de datos obligatorios.
- Eliminación de recursos relacionados con reservas.

## 15. Base de datos y datos iniciales

Los datos iniciales del proyecto se gestionan mediante los recursos de la aplicación, incluyendo el archivo `import.sql` cuando está configurado para ejecutarse durante la inicialización del esquema.

Este archivo permite cargar registros de prueba para facilitar la validación de las funcionalidades del sistema.

## 16. Objetivo de la arquitectura

La organización de CoWorkHub busca aplicar principios de separación de responsabilidades y facilitar el mantenimiento del código.

Cada capa tiene una función específica:

- `presentation`: comunicación con el cliente.
- `business`: ejecución de las reglas de negocio.
- `persistence`: acceso y almacenamiento de información.
- `security`: autenticación y autorización.
- `config`: configuración general de la aplicación.

Esta separación permite que los cambios en una parte del sistema tengan un impacto controlado sobre las demás.

## 17. Autoría

**Proyecto:** CoWorkHub – Sistema de Gestión de Espacios de Coworking.

**Tecnologías principales:** Java 21, Spring Boot, Spring Data JPA, Hibernate, MySQL y Spring Security.

**Tipo de proyecto:** API REST.


