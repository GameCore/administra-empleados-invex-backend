# Administra Empleados INVEX - Backend

## Descripción del proyecto

Microservicio REST desarrollado para la administración de empleados, implementando las operaciones básicas CRUD (Create, Read, Update, Delete), autenticación y mecanismos de verificación para garantizar la disponibilidad y correcto funcionamiento de los servicios REST expuestos.

Este proyecto forma parte de un portafolio técnico orientado a demostrar conocimientos en desarrollo backend, diseño de servicios REST, seguridad, administración de información y buenas prácticas de desarrollo de software.

## Objetivo

Desarrollar un microservicio que permita gestionar la información de los empleados mediante servicios REST, proporcionando mecanismos de autenticación y validación para proteger el acceso a las operaciones disponibles.

## Funcionalidades principales

- Administración de empleados mediante operaciones CRUD.
- Consulta de información de empleados.
- Registro y actualización de empleados.
- Eliminación de registros.
- Autenticación para el acceso a los servicios.
- Verificación y validación de los servicios REST expuestos.

## Arquitectura del proyecto

El proyecto implementa una **arquitectura hexagonal (Ports and Adapters)**, que permite separar la lógica de negocio de la infraestructura, facilitando el mantenimiento, las pruebas y la integración con servicios externos.

![Documentacion OpenAPI Definition](./images/img.png)


### Estructura y responsabilidades

| Capa / Paquete | Responsabilidad |
|---|---|
| `domain` | Contiene el modelo de negocio (`Employer`) y las excepciones del dominio. |
| `application` | Define los casos de uso, puertos de entrada y salida, DTOs y servicios que coordinan la lógica de aplicación. |
| `infrastructure.adapter.in.web` | Expone los endpoints REST mediante controladores y gestiona las solicitudes y respuestas HTTP. |
| `infrastructure.adapter.out.persistence` | Implementa el acceso y persistencia de datos mediante adaptadores y repositorios. |
| `infrastructure.adapter.out.external` | Implementa la comunicación con servicios externos mediante OpenFeign. |
| `infrastructure.config` | Contiene configuraciones de seguridad, autenticación, documentación y carga inicial de datos. |

### Flujo general de operación

1. El cliente realiza una solicitud HTTP al controlador REST.
2. El controlador invoca el caso de uso definido en `EmployerUseCase`.
3. `EmployerService` coordina la ejecución de la lógica de aplicación.
4. Se utilizan los puertos de salida para acceder a la persistencia o consultar servicios externos.
5. Los adaptadores implementan las integraciones correspondientes.
6. El resultado se devuelve al controlador para generar la respuesta HTTP.

### Principales características

- Separación de responsabilidades entre dominio, aplicación e infraestructura.
- Uso de interfaces para desacoplar los casos de uso de sus implementaciones externas.
- Adaptadores independientes para persistencia y servicios externos.
- Integración con Spring Security y autenticación mediante JWT.
- Comunicación con servicios externos mediante OpenFeign.
- Implementación de mecanismos de resiliencia con Resilience4j.
## Requisitos previos

- **Java JDK 17** o superior, configurado mediante la variable de entorno `JAVA_HOME`.
- No es necesario instalar Maven, ya que el proyecto incluye Maven Wrapper (`mvnw`).

## Ejecutar la aplicación

Clonar el repositorio:

```bash
git clone https://github.com/GameCore/administra-empleados-invex-backend
cd administra-empleados-invex-backend
```

Verificar la versión de Java:

```bash
java -version
```

Iniciar la aplicación:

**Linux / macOS**
```bash
./mvnw spring-boot:run
```

**Windows**
```bash
mvnw.cmd spring-boot:run
```

El primer inicio puede tardar un poco más, ya que Maven Wrapper descargará la versión de Maven configurada en el proyecto y las dependencias necesarias.

## Generar el paquete ejecutable

**Linux / macOS**
```bash
./mvnw clean package
```

**Windows**
```bash
mvnw.cmd clean package
```

El archivo ejecutable se genera en el directorio `target`.

## Instalación y configuración

   1. **Clonar el repositorio:**

      ```bash
      git clone [https://github.com/GameCore/administra-empleados-invex-backend](https://github.com/GameCore/administra-empleados-invex-backend)
      cd administra-empleados-invex-backend
      ```
       **Generar clave privada RSA (2048 bits) y clave pública:**
      ```bash
       openssl genpkey -algorithm RSA -out private_key.pem -pkeyopt rsa_keygen_bits:2048
       openssl rsa -pubout -in private_key.pem -out public_key.pem
       ```
      **En Windows (PowerShell con OpenSSL o Git Bash)**
       ```bash
       openssl genpkey -algorithm RSA -out private_key.pem -pkeyopt rsa_keygen_bits:2048
       openssl rsa -pubout -in private_key.pem -out public_key.pem

       [Convert]::ToBase64String([IO.File]::ReadAllBytes("private_key.pem")) | Set-Content -NoNewline private_key.b64
       [Convert]::ToBase64String([IO.File]::ReadAllBytes("public_key.pem")) | Set-Content -NoNewline public_key.b64

       Get-Content private_key.b64
       Get-Content public_key.b64
      ```

      **Configurar variables de entorno**:
     Crea un archivo .env en la raíz del proyecto (asegúrate de incluir .env en .gitignore) con las variables requeridas por mysql y employer-api (DB_HOST, DB_NAME, DB_USERNAME, DB_PASSWORD, JWT_PRIVATE_KEY_BASE64, JWT_PUBLIC_KEY_BASE64, JWT_EXPIRATION_SECONDS, PORT)



2.  **Levantar los servicios con Docker Compose:**

    ```bash
    docker compose up -d --build 
    ```
### Construcción de la imagen Docker (`Dockerfile`)

El proyecto incluye un `Dockerfile` con compilación multi-etapa para mantener ligera la imagen final de producción:

Construir la imagen desde la raíz del proyecto (donde está el Dockerfile):
```bash
docker build -t employer-api:latest .
```
Verificación: Ejecuta docker images y confirma que employer-api aparece en la lista.

Ejecutar el contenedor pasándole el archivo .env y mapeando el puerto 8080:

```bash
docker run -d --name employer-api --env-file .env -p 8080:8080 employer-api:latest
```
Verificación: Ejecuta docker logs -f employer-api y confirma que Spring Boot inicia sin errores de conexión a la base de datos.



## Configuración de variables de entorno

La aplicación utiliza variables de entorno para gestionar la configuración de conexión a la base de datos, los parámetros de ejecución del servicio y los mecanismos de seguridad relacionados con la autenticación JWT.

Esta estrategia permite separar la configuración del código fuente, facilitando la ejecución del microservicio en diferentes entornos (desarrollo, pruebas y producción), sin necesidad de modificar la aplicación.

### 1. Archivo de configuración `.env`

En la raíz del proyecto se debe crear un archivo denominado `.env`, que contendrá las variables necesarias para ejecutar los servicios mediante Docker Compose.

**Ejemplo de configuración:**

```properties
# ==========================================
# CONFIGURACIÓN DE BASE DE DATOS MYSQL
# ==========================================

DB_HOST=mysql
DB_NAME=employer_db
DB_USERNAME=root
DB_PASSWORD=tu_password

# ==========================================
# CONFIGURACIÓN DE AUTENTICACIÓN JWT
# ==========================================

JWT_PRIVATE_KEY_BASE64=BASE64_DE_LA_CLAVE_PRIVADA
JWT_PUBLIC_KEY_BASE64=BASE64_DE_LA_CLAVE_PUBLICA
JWT_EXPIRATION_SECONDS=3600

# ==========================================
# CONFIGURACIÓN DEL SERVICIO
# ==========================================

PORT=8080
```

Los valores mostrados son ejemplos y deben sustituirse por los correspondientes al entorno de ejecución.

### 2. Descripción de las variables

| Variable | Descripción |
|---|---|
| `DB_HOST` | Nombre del host del servicio MySQL. Cuando se utiliza Docker Compose, corresponde al nombre del servicio de base de datos. |
| `DB_NAME` | Nombre de la base de datos utilizada por la aplicación. |
| `DB_USERNAME` | Usuario para establecer la conexión con MySQL. |
| `DB_PASSWORD` | Contraseña del usuario de la base de datos. |
| `JWT_PRIVATE_KEY_BASE64` | Clave privada RSA codificada en Base64, utilizada para firmar los tokens JWT. |
| `JWT_PUBLIC_KEY_BASE64` | Clave pública RSA codificada en Base64, utilizada para validar las firmas de los tokens JWT. |
| `JWT_EXPIRATION_SECONDS` | Tiempo de expiración de los tokens JWT expresado en segundos. |
| `PORT` | Puerto en el que se ejecuta el microservicio. |

### 3. Configuración de claves RSA para JWT

El mecanismo de autenticación utiliza criptografía asimétrica RSA con el algoritmo RS256 para la generación y validación de tokens JWT.

Para configurar este mecanismo es necesario generar un par de claves RSA.

**Generar clave privada:**

```bash
openssl genpkey -algorithm RSA -out private_key.pem -pkeyopt rsa_keygen_bits:2048
```

**Generar clave pública:**

```bash
openssl rsa -pubout -in private_key.pem -out public_key.pem
```

Posteriormente, ambas claves deben codificarse en Base64 para configurarlas como variables de entorno.

**Linux / macOS:**

```bash
base64 -w 0 private_key.pem > private_key.b64
base64 -w 0 public_key.pem > public_key.b64
```

**Windows (PowerShell):**

```powershell
[Convert]::ToBase64String([IO.File]::ReadAllBytes("private_key.pem")) | Set-Content -NoNewline private_key.b64

[Convert]::ToBase64String([IO.File]::ReadAllBytes("public_key.pem")) | Set-Content -NoNewline public_key.b64
```

Los valores generados deben copiarse en las variables correspondientes del archivo `.env`:

- `JWT_PRIVATE_KEY_BASE64`
- `JWT_PUBLIC_KEY_BASE64`

### 4. Consideraciones de seguridad

Para proteger la información sensible de la aplicación, se deben considerar las siguientes recomendaciones:

- No incluir el archivo `.env` en el repositorio Git.
- Agregar `.env` al archivo `.gitignore`.
- No compartir ni publicar las claves privadas RSA.
- Utilizar credenciales seguras para la conexión a MySQL.
- Generar un par de claves RSA independiente para cada entorno cuando corresponda.
- En ambientes productivos, utilizar mecanismos seguros de gestión de secretos para almacenar las credenciales y claves criptográficas.

**Importante:** La clave privada RSA debe mantenerse protegida, ya que es utilizada para firmar los tokens JWT. La clave pública se utiliza para validar las firmas sin exponer la clave privada.

## Documentación de endpoints

### EmployerController – Administración de empleados

Controlador REST encargado de exponer los servicios para la administración de empleados, permitiendo realizar operaciones CRUD y búsquedas por nombre.

**Endpoint base:** `/employees`

**Operaciones disponibles:**

| Método HTTP | Endpoint | Descripción |
|---|---|---|
| GET | `/employees` | Consulta todos los empleados. |
| GET | `/employees/{id}` | Consulta un empleado por ID. |
| POST | `/employees` | Registra uno o varios empleados. |
| PUT | `/employees/{id}` | Actualiza la información de un empleado. |
| DELETE | `/employees/{id}` | Elimina un empleado por ID. |
| GET | `/employees/search?name={name}` | Busca empleados por nombre. |

**Características principales:**
- Utiliza `EmployerUseCase` para ejecutar las operaciones del negocio.
- Implementa DTOs (`EmployerRequest` y `EmployerResponse`) para recibir y devolver información.
- Utiliza validaciones mediante `@Valid` en el registro de empleados.
- Restringe la eliminación de empleados a usuarios con rol `ADMIN`.
- Implementa control de concurrencia mediante Resilience4j Bulkhead.
- Implementa limitación de solicitudes mediante Resilience4j RateLimiter.

### JsonPlaceholderClient – Cliente de servicio externo

Interfaz de integración con la API pública **JSONPlaceholder**, utilizando Spring Cloud OpenFeign para realizar consultas HTTP.

**Endpoint consumido:**

| Método HTTP | Endpoint | Descripción |
|---|---|---|
| GET | `/posts/{id}` | Consulta un post por ID. |

**Características principales:**
- Utiliza OpenFeign para realizar llamadas al servicio externo.
- Configura la URL base mediante `external.jsonplaceholder.base-url`.
- Define `PlaceholderUserDto` como estructura de respuesta.

### JsonPlaceholderUserAdapter – Adaptador de servicio externo

Implementación del puerto `ExternalUserPort`, encargada de consultar el servicio JSONPlaceholder y adaptar su respuesta al modelo `ExternalUser`.

**Características principales:**
- Implementa `ExternalUserPort` para desacoplar la aplicación del cliente externo.
- Utiliza `JsonPlaceholderClient` para realizar las consultas.
- Convierte la respuesta `PlaceholderUserDto` en `ExternalUser`.
- Implementa **Circuit Breaker** mediante Resilience4j para manejar fallos del servicio externo.
- Implementa **Retry** para reintentar solicitudes fallidas.
- Incluye un método de fallback que registra el error y devuelve `Optional.empty()`.

### Integración en la consulta de empleados

En el caso de uso `getEmployerById`, se realiza una consulta al servicio externo utilizando el ID recibido y, si existe una respuesta, se registra en el log. Posteriormente, se consulta el repositorio local para obtener el empleado activo.

La información externa es complementaria: la respuesta principal del caso de uso depende del empleado almacenado en el repositorio local.



## Seguridad y autenticación

El microservicio implementa un mecanismo de autenticación y autorización basado en **Spring Security y JSON Web Token (JWT)**, permitiendo proteger los servicios REST y controlar el acceso a las operaciones disponibles.

La implementación utiliza un esquema de autenticación sin estado (*Stateless*), por lo que no requiere mantener sesiones de usuario en el servidor. Cada solicitud a un endpoint protegido debe incluir un token JWT válido en la cabecera HTTP `Authorization`.

### 1.1. Componentes de seguridad

La implementación de seguridad está distribuida en los siguientes componentes:

| Componente | Responsabilidad |
|---|---|
| `AuthController` | Gestiona las solicitudes de autenticación y generación de tokens JWT. |
| `JwtAuthenticationFilter` | Intercepta las solicitudes HTTP y valida los tokens recibidos. |
| `SecurityConfig` | Define las reglas de autenticación, autorización, CORS y configuración de Spring Security. |
| `JwtService` | Encargado de las operaciones relacionadas con la generación y validación de tokens JWT. |

### 1.2. Autenticación de usuarios

El proceso de autenticación se realiza mediante el endpoint:

`POST /auth/login`

El cliente debe enviar las credenciales del usuario mediante un objeto JSON:

**Solicitud:**

```json
{
  "username": "admin",
  "password": "1234"
}
```

El controlador utiliza `AuthenticationManager` de Spring Security para validar las credenciales proporcionadas.

Si la autenticación es exitosa, obtiene la información del usuario autenticado y utiliza `JwtService` para generar un token JWT.

**Respuesta:**

```json
{
  "token": "eyJhbGciOi..."
}
```

El token generado debe utilizarse posteriormente para acceder a los endpoints protegidos.

### 1.3. Validación del token JWT

La validación de los tokens se realiza mediante `JwtAuthenticationFilter`, un filtro que extiende de `OncePerRequestFilter`.

Este componente intercepta las solicitudes HTTP y realiza las siguientes operaciones:

1. Obtiene la cabecera HTTP `Authorization`.
2. Verifica que la cabecera contenga el esquema de autenticación `Bearer`.
3. Extrae el token JWT.
4. Obtiene el nombre de usuario asociado al token.
5. Recupera la información del usuario mediante `UserDetailsService`.
6. Valida el token utilizando `JwtService`.
7. Si el token es válido, establece la autenticación en `SecurityContextHolder`.
8. Continúa con la ejecución de la cadena de filtros.

Las solicitudes que no contienen un token se procesan conforme a las reglas de autorización definidas en `SecurityConfig`.

### 1.4. Configuración de autorización

El proyecto implementa reglas de acceso mediante Spring Security.

Las políticas configuradas son:

| Recurso | Acceso |
|---|---|
| `/` | Público |
| `/auth/**` | Público |
| `/swagger-ui.html` | Público |
| `/swagger-ui/**` | Público |
| `/v3/api-docs/**` | Público |
| Operaciones HTTP `DELETE` | Exclusivas para usuarios con rol `ADMIN` |
| Demás endpoints | Requieren autenticación |

Adicionalmente, se habilita `@EnableMethodSecurity` para permitir aplicar controles de autorización a nivel de métodos mediante anotaciones de Spring Security.

### 1.5. Seguridad sin estado (Stateless)

La configuración utiliza:

`SessionCreationPolicy.STATELESS`

Esto significa que el servidor no mantiene sesiones HTTP para gestionar la autenticación de los usuarios.

El cliente debe enviar el token JWT en cada solicitud que requiera autenticación.

**Ejemplo de cabecera HTTP:**

```http
Authorization: Bearer eyJhbGciOi...
```

### 1.6. Protección de contraseñas

Se utiliza `BCryptPasswordEncoder` como mecanismo de codificación de contraseñas.

BCrypt permite almacenar representaciones hash de las contraseñas, evitando conservarlas directamente en texto plano.

### 1.7. Configuración CORS

Se configura el mecanismo CORS (*Cross-Origin Resource Sharing*) para permitir solicitudes desde los siguientes orígenes:

- `http://localhost:4200`
- `http://localhost:3000`

Métodos HTTP permitidos:

- GET
- POST
- PUT
- DELETE
- OPTIONS

Cabeceras permitidas:

- Authorization
- Content-Type

También se habilita el envío de credenciales mediante `setAllowCredentials(true)`.

### 1.8. Registro de solicitudes HTTP

El filtro `JwtAuthenticationFilter` implementa registros de diagnóstico mediante SLF4J.

Se registra el método HTTP, la ruta solicitada y las cabeceras recibidas.

Para evitar exponer información sensible, se aplica un mecanismo de enmascaramiento sobre las siguientes cabeceras:

- Authorization
- Cookie
- Set-Cookie
- X-API-Key

Esto permite facilitar el diagnóstico de solicitudes sin registrar directamente los valores sensibles de dichas cabeceras.

### JwtService – Gestión de tokens JWT

Servicio encargado de generar y validar tokens JWT mediante criptografía asimétrica RSA (RS256).

**Responsabilidades principales:**
- Generación de tokens JWT utilizando la clave privada RSA.
- Validación de firmas mediante la clave pública RSA.
- Extracción del nombre de usuario y roles del token.
- Control de expiración de los tokens.
- Configuración del tiempo de vida del token.

**Configuración:**

| Propiedad | Descripción |
|---|---|
| `app.jwt.private-key-base64` | Clave privada RSA codificada en Base64. |
| `app.jwt.public-key-base64` | Clave pública RSA codificada en Base64. |
| `app.jwt.expiration-seconds` | Tiempo de expiración en segundos (por defecto, 3600). |



## Pruebas

El proyecto implementa pruebas unitarias y pruebas de integración mediante solicitudes HTTP para verificar el correcto funcionamiento de las operaciones del microservicio, la lógica de negocio y los mecanismos de autenticación.

### 1. Pruebas unitarias

Se utiliza **JUnit 5 y Mockito** para realizar pruebas unitarias sobre la capa de aplicación, específicamente sobre `EmployerService`.

La clase de pruebas implementada es:

`EmployerServiceTest`

Se utiliza Mockito para simular las dependencias externas mediante objetos mock, evitando realizar operaciones reales sobre la base de datos o servicios externos.

**Dependencias simuladas:**

| Componente | Responsabilidad |
|---|---|
| `EmployerRepositoryPort` | Simula las operaciones de persistencia de empleados. |
| `ExternalUserPort` | Simula las consultas realizadas al servicio externo. |

**Casos de prueba implementados:**

| Método de prueba | Descripción |
|---|---|
| `shouldCreateEmployer` | Verifica el registro de un empleado. |
| `shouldGetAllActiveEmployers` | Comprueba la recuperación de todos los empleados activos. |
| `shouldCreateAllEmployers` | Verifica el registro de múltiples empleados. |
| `shouldUpdateOnlyNonNullFieldsAndPreserveIdAndRegistrationDate` | Comprueba que la actualización modifique únicamente los campos recibidos, conservando el identificador y la fecha de registro. |
| `shouldSoftDeleteBySettingStateFalse` | Verifica la eliminación lógica de un empleado mediante el cambio de su estado. |
| `shouldThrowExceptionWhenSearchByNameIsEmpty` | Comprueba que se genere una excepción cuando no existen resultados en la búsqueda por nombre. |
| `shouldThrowExceptionWhenIdDoesNotExist` | Verifica el comportamiento cuando se consulta un empleado inexistente. |
| `shouldSearchByNameWhenResultsExist` | Comprueba la búsqueda de empleados por nombre cuando existen coincidencias. |
| `shouldReturnEmployerWhenIdExists` | Verifica la recuperación de un empleado mediante su identificador. |

Las pruebas utilizan métodos de JUnit como `assertEquals`, `assertNotNull`, `assertTrue`, `assertFalse` y `assertThrows` para validar los resultados esperados.

Asimismo, Mockito permite verificar las interacciones con las dependencias mediante `verify`, `when` y `never`.

**Ejecutar pruebas unitarias:**

Linux / macOS:

```bash
./mvnw test
```

Windows:

```bash
mvnw.cmd test
```

### 2. Pruebas de endpoints con Postman

Se utiliza **Postman** para realizar pruebas funcionales de los endpoints REST expuestos por el microservicio.

El proyecto cuenta con una colección de solicitudes que permite validar las operaciones CRUD de empleados, las búsquedas y el proceso de autenticación.

**Variables configuradas en Postman:**

| Variable | Descripción |
|---|---|
| `server` | Dirección del servidor donde se encuentra ejecutándose la aplicación. |
| `port` | Puerto de ejecución del microservicio. |
| `json_web_token_0ysg` | Variable utilizada para almacenar el token JWT de autenticación. |

**Solicitudes disponibles en la colección:**

| Método HTTP | Endpoint | Descripción |
|---|---|---|
| POST | `/auth/login` | Realiza la autenticación del usuario y obtiene un token JWT. |
| GET | `/employees` | Consulta todos los empleados. |
| GET | `/employees/{id}` | Consulta un empleado por identificador. |
| POST | `/employees` | Registra uno o varios empleados. |
| PUT | `/employees/{id}` | Actualiza la información de un empleado. |
| DELETE | `/employees/{id}` | Realiza la eliminación lógica de un empleado. |
| GET | `/employees/search?name={name}` | Busca empleados por nombre. |

![Testing Postman](./images/img_1.png)
### 3. Pruebas de autenticación y autorización

Se realizan solicitudes para verificar el mecanismo de seguridad implementado mediante Spring Security y JWT.

El flujo de autenticación consiste en:

1. Enviar las credenciales del usuario mediante `POST /auth/login`.
2. Obtener el token JWT generado por el servicio.
3. Configurar el token en Postman mediante el esquema de autenticación **Bearer Token**.
4. Utilizar el token para realizar solicitudes a los endpoints protegidos.
5. Verificar el control de acceso según los permisos y roles definidos.

También se contempla la restricción de las operaciones `DELETE`, las cuales requieren un usuario con el rol `ADMIN`.

### 4. Ejecución de todas las pruebas

Para ejecutar las pruebas automatizadas del proyecto se utiliza Maven Wrapper:

**Linux / macOS:**

```bash
./mvnw clean test
```

**Windows:**

```bash
mvnw.cmd clean test
```

Maven ejecutará las pruebas disponibles y generará los resultados en el siguiente directorio:

```text
target/surefire-reports/
```

En este directorio se pueden consultar los reportes de ejecución, incluyendo las pruebas exitosas, fallidas y los errores encontrados.

### 5. Documentación interactiva con Swagger UI

El proyecto cuenta con integración de **Springdoc OpenAPI**, que permite visualizar y probar los endpoints REST mediante una interfaz gráfica interactiva.

La documentación de los servicios se encuentra disponible en la siguiente dirección:

**URL de Swagger UI:**

[http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)

Desde esta interfaz es posible:

- Consultar los endpoints disponibles y sus descripciones.
- Visualizar los métodos HTTP y parámetros requeridos.
- Consultar los modelos de solicitud y respuesta (DTOs).
- Ejecutar solicitudes HTTP directamente desde el navegador.
- Probar los mecanismos de autenticación mediante JWT utilizando el esquema Bearer Token.

Para probar los endpoints protegidos, primero se debe obtener un token JWT mediante el endpoint `/auth/login` y posteriormente utilizarlo en la opción **Authorize** de Swagger UI.

## Autor
Pablo Avila Balderas, 
Proyecto desarrollado como parte de un portafolio técnico para INVEX.