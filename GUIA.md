# Guia: como replicar este patron de microservicios en Java

Esta guia documenta el patron usado en `historia-clinica-electronica` para que lo
repliques en cualquier otro proyecto de microservicios con Spring Boot. Cubre:
como arrancar un proyecto nuevo, como instalar/gestionar dependencias, y como
agregar un microservicio nuevo siguiendo la misma estructura.

## 1. Arquitectura del patron

```
mi-proyecto/
├── pom.xml                     <- parent POM (packaging=pom), fija versiones para todos los modulos
├── docker-compose.yml          <- un contenedor Postgres por microservicio + Keycloak
├── keycloak/import/            <- realm de Keycloak (roles, usuarios, cliente) auto-importado
├── eureka-server/              <- service registry (discovery), puerto 8761
├── api-gateway/                <- unico punto de entrada, valida JWT + RBAC, enruta por Path, puerto 8080
├── servicio-a/                 <- microservicio de negocio #1
└── servicio-b/                 <- microservicio de negocio #2
```

Reglas del patron:
- **Un microservicio, una base de datos.** Nunca dos servicios comparten esquema. Si un
  servicio necesita datos de otro, los pide por HTTP (via Eureka + Gateway), no por SQL directo.
- **Cada servicio se registra en Eureka** (`spring-cloud-starter-netflix-eureka-client`) y el
  Gateway enruta por nombre logico (`lb://nombre-servicio`), nunca por host:puerto fijo.
- **El esquema de base de datos vive en el codigo** via Flyway (`src/main/resources/db/migration`),
  nunca se crea a mano. `ddl-auto` de Hibernate siempre en `validate`, jamas en `update`.
- **DTOs de entrada/salida, nunca se expone la entidad JPA** directamente en el controller.
- **Tests de integracion con Testcontainers**, no con una base de datos mockeada ni con
  la Postgres de docker-compose (los tests levantan su propio contenedor efimero).

## 2. Como arrancar un proyecto nuevo desde cero

Requisitos: JDK 21, Maven, Docker Desktop.

1. Crear la carpeta del proyecto y el `pom.xml` padre (packaging `pom`, sin codigo).
   En el `<dependencyManagement>` importa el BOM de Spring Boot y el de Spring Cloud
   (deben ser versiones compatibles entre si, revisa la tabla de compatibilidad en
   https://spring.io/projects/spring-cloud#overview antes de fijar versiones nuevas).
2. Crear `eureka-server` (ver seccion 4, "servicio de infraestructura").
3. Crear `api-gateway` (ver seccion 4).
4. Por cada dominio de negocio, crear un microservicio nuevo (seccion 3).
5. Crear el `docker-compose.yml` con un servicio Postgres por cada microservicio de negocio.
6. `mvn -q -DskipTests clean install` desde la raiz para compilar todo el multi-modulo.

## 3. Como instalar/gestionar dependencias

No se instalan dependencias "sueltas": todo pasa por el `pom.xml`.

- **Version del framework**: se fija UNA sola vez en el `pom.xml` padre
  (`spring-boot.version`, `spring-cloud.version` como propiedades) y cada modulo hijo
  hereda de el con `<parent>`. Nunca pongas una version de Spring en un pom hijo.
- **Agregar una libreria nueva a un servicio**: edita el `pom.xml` de ESE modulo y
  agrega el `<dependency>`. Si la libreria tiene su propio BOM (ej. Testcontainers),
  Spring Boot ya lo gestiona via `spring-boot-dependencies`; en la mayoria de casos
  NO necesitas fijar version manualmente, solo `groupId` + `artifactId`.
- **Descargar dependencias**: `mvn dependency:resolve` o simplemente `mvn compile`
  (Maven descarga a `~/.m2/repository` automaticamente la primera vez).
- **Ver arbol de dependencias** (util para detectar conflictos de version):
  `mvn dependency:tree`

Dependencias base que casi todo microservicio de negocio va a necesitar:

```xml
<dependency><groupId>org.springframework.boot</groupId><artifactId>spring-boot-starter-web</artifactId></dependency>
<dependency><groupId>org.springframework.boot</groupId><artifactId>spring-boot-starter-data-jpa</artifactId></dependency>
<dependency><groupId>org.springframework.boot</groupId><artifactId>spring-boot-starter-validation</artifactId></dependency>
<dependency><groupId>org.springframework.boot</groupId><artifactId>spring-boot-starter-actuator</artifactId></dependency>
<dependency><groupId>org.springframework.cloud</groupId><artifactId>spring-cloud-starter-netflix-eureka-client</artifactId></dependency>
<dependency><groupId>org.postgresql</groupId><artifactId>postgresql</artifactId><scope>runtime</scope></dependency>
<dependency><groupId>org.flywaydb</groupId><artifactId>flyway-core</artifactId></dependency>
<dependency><groupId>org.flywaydb</groupId><artifactId>flyway-database-postgresql</artifactId></dependency>
<dependency><groupId>org.projectlombok</groupId><artifactId>lombok</artifactId><optional>true</optional></dependency>
```

Para tests de integracion (Testcontainers), agrega ademas:

```xml
<dependency><groupId>org.springframework.boot</groupId><artifactId>spring-boot-starter-test</artifactId><scope>test</scope></dependency>
<dependency><groupId>org.springframework.boot</groupId><artifactId>spring-boot-testcontainers</artifactId><scope>test</scope></dependency>
<dependency><groupId>org.testcontainers</groupId><artifactId>junit-jupiter</artifactId><scope>test</scope></dependency>
<dependency><groupId>org.testcontainers</groupId><artifactId>postgresql</artifactId><scope>test</scope></dependency>
```

## 4. Como crear un microservicio nuevo, paso a paso

Usaremos como ejemplo un servicio hipotetico `citas-service` (gestion de citas medicas).

### Paso 1 — Carpetas
```
citas-service/
├── pom.xml
└── src/
    ├── main/
    │   ├── java/com/hce/citas/
    │   │   ├── CitasServiceApplication.java
    │   │   ├── controller/
    │   │   ├── service/
    │   │   ├── repository/
    │   │   ├── model/
    │   │   ├── dto/
    │   │   └── exception/
    │   └── resources/
    │       ├── application.yml
    │       └── db/migration/
    │           └── V1__create_citas_table.sql
    └── test/
        ├── java/com/hce/citas/
        └── resources/application.yml   <- eureka.client.enabled: false en tests
```

### Paso 2 — pom.xml del modulo
Copia el `pom.xml` de `pacientes-service`, cambia solo `<artifactId>` y `<description>`.
Agrega el modulo nuevo en el `<modules>` del `pom.xml` padre.

### Paso 3 — Clase principal
```java
@SpringBootApplication
@EnableDiscoveryClient
public class CitasServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(CitasServiceApplication.class, args);
    }
}
```

### Paso 4 — Entidad + migracion Flyway
Define la entidad JPA en `model/`, y su tabla correspondiente en
`V1__create_<tabla>.sql`. El orden es: primero escribes el SQL de la migracion,
luego mapeas la entidad para que coincida (no al reves) — asi el esquema siempre
esta bajo control de version.

### Paso 5 — Repository, DTOs, Service, Controller
Sigue exactamente la misma division de capas que `pacientes-service`:
`repository` (Spring Data JPA), `dto` (request/response, nunca la entidad cruda),
`service` (interfaz + impl con `@Transactional`), `controller` (`@RestController`
delgado, solo delega al service).

### Paso 6 — application.yml
Copia el de `pacientes-service` y cambia: `server.port` (usa uno libre, ej. 8083),
`spring.application.name`, y los datos de `spring.datasource` (host/puerto/db/user/pass
del Postgres que le corresponde a este servicio).

### Paso 7 — Registrar la ruta en el Gateway
En `api-gateway/src/main/resources/application.yml`, agrega:
```yaml
        - id: citas-service
          uri: lb://citas-service
          predicates:
            - Path=/api/citas/**
```

### Paso 8 — Postgres en docker-compose.yml
Agrega un servicio nuevo siguiendo el mismo patron que `postgres-pacientes`, con
su propio puerto de host (ej. 5435) y su propio volumen.

### Paso 9 — Test de integracion
Copia `PacienteControllerIT` como plantilla: un `@Testcontainers` con
`PostgreSQLContainer` + `@ServiceConnection`, sin necesidad de tocar la config
de datasource manualmente (Spring Boot la inyecta solo).

## 5. Comandos del dia a dia

```bash
# Levantar solo las bases de datos (Postgres) en Docker
docker compose up -d

# Apagar las bases de datos (sin borrar los datos, el volumen persiste)
docker compose down

# Apagar y borrar tambien los datos
docker compose down -v

# Compilar todo el multi-modulo sin correr tests
mvn -q -DskipTests clean install

# Correr los tests de integracion (Testcontainers levanta su propia Postgres efimera,
# no necesitas tener docker compose corriendo para esto)
mvn test

# Levantar un servicio individual (requiere haber hecho `mvn install` del padre antes)
cd eureka-server && mvn spring-boot:run       # primero: puerto 8761
cd api-gateway && mvn spring-boot:run          # segundo: puerto 8080
cd pacientes-service && mvn spring-boot:run    # puerto 8081
cd expedientes-service && mvn spring-boot:run  # puerto 8082
cd citas-service && mvn spring-boot:run        # puerto 8083
cd recetas-service && mvn spring-boot:run      # puerto 8084
cd auditoria-service && mvn spring-boot:run    # puerto 8085
```

Orden de arranque en local: **Postgres (docker) → Eureka → Gateway → microservicios de negocio**.
Cada microservicio tarda unos segundos en registrarse en Eureka; puedes verificarlo
en http://localhost:8761.

## 6. Probando el flujo completo

```bash
# Crear un paciente (via el Gateway, puerto 8080)
curl -X POST http://localhost:8080/api/pacientes \
  -H "Content-Type: application/json" \
  -d '{"nombres":"Ana","apellidos":"Torres","tipoDocumento":"DNI","numeroDocumento":"12345678","fechaNacimiento":"1990-05-20","genero":"FEMENINO","telefono":"999888777","email":"ana@example.com","direccion":"Av. Siempre Viva 123"}'

# Agregar una entrada al expediente de ese paciente (reemplaza <pacienteId>)
curl -X POST http://localhost:8080/api/expedientes \
  -H "Content-Type: application/json" \
  -d '{"pacienteId":"<pacienteId>","tipo":"DIAGNOSTICO","contenido":"Hipertension leve","profesionalId":"11111111-1111-1111-1111-111111111111"}'

# Ver el historial clinico completo del paciente
curl http://localhost:8080/api/expedientes/paciente/<pacienteId>
```

## 7. Seguridad con Keycloak (OAuth2/OIDC + RBAC)

El patron de seguridad es: **Keycloak emite el JWT, el `api-gateway` lo valida** (es el
unico OAuth2 Resource Server). Los microservicios de negocio confian en que solo el
gateway les llega trafico. En un entorno productivo real conviene ademas validar el JWT
en cada microservicio (defensa en profundidad), pero para el alcance de este portafolio
se centraliza en el gateway.

### Como esta armado
- `docker-compose.yml` levanta un contenedor `keycloak` (imagen `quay.io/keycloak/keycloak`)
  en modo `start-dev --import-realm`, que auto-importa el realm desde
  `keycloak/import/hce-realm-realm.json` al arrancar — nada de clickear en la consola admin.
- Ese realm (`hce-realm`) ya trae: 4 roles (`ADMIN`, `MEDICO`, `ENFERMERO`, `PACIENTE`),
  un cliente publico `hce-gateway` con `directAccessGrantsEnabled` (permite pedir tokens
  por password grant, util para probar con `curl` sin construir un frontend), y 4 usuarios
  de prueba (uno por rol).
- El `api-gateway` agrega `spring-boot-starter-security` +
  `spring-boot-starter-oauth2-resource-server`, con `spring.security.oauth2.resourceserver.jwt.issuer-uri`
  apuntando al realm. La clase `SecurityConfig` (en `api-gateway/.../config/`) define:
  - Cualquier request a `/api/**` requiere un JWT valido (`anyExchange().authenticated()`).
  - Reglas de RBAC especificas por metodo+ruta (ej. solo `MEDICO`/`ADMIN` pueden hacer
    `POST /api/expedientes/**`).
  - Un converter custom que lee `realm_access.roles` del JWT de Keycloak (Spring Security
    por defecto solo mira el claim `scope`, que Keycloak no usa para roles de realm) y los
    mapea a authorities `ROLE_*`.

### Como replicar esto en un proyecto nuevo
1. Copia `keycloak/import/hce-realm-realm.json`, cambia `realm`, `roles` y `users` a los
   de tu dominio.
2. Copia el bloque `keycloak:` del `docker-compose.yml` y ajusta el volumen al nuevo path
   del realm JSON.
3. Copia las dos dependencias (`spring-boot-starter-security`,
   `spring-boot-starter-oauth2-resource-server`) y la clase `SecurityConfig` al `api-gateway`
   de tu proyecto nuevo, ajustando las reglas de `pathMatchers` a tus rutas y roles.
4. Ajusta `issuer-uri` en el `application.yml` del gateway al nombre de tu realm.

### Como probar
```bash
# 1. Sin token: 401
curl -i http://localhost:8080/api/pacientes

# 2. Pedir un token (password grant, solo para pruebas locales via curl)
TOKEN=$(curl -s -X POST http://localhost:8180/realms/hce-realm/protocol/openid-connect/token \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "grant_type=password&client_id=hce-gateway&username=dr.garcia&password=medico123" \
  | grep -oE '"access_token":"[^"]+"' | cut -d'"' -f4)

# 3. Con token: 200
curl -H "Authorization: Bearer $TOKEN" http://localhost:8080/api/pacientes

# 4. RBAC: paciente.torres (rol PACIENTE) intentando escribir en expedientes -> 403
```

Usuarios de prueba (usuario / password / rol): `dr.garcia` / `medico123` / `MEDICO`,
`enf.lopez` / `enfermero123` / `ENFERMERO`, `admin.sistema` / `admin123` / `ADMIN`,
`paciente.torres` / `paciente123` / `PACIENTE`.

### Reglas de RBAC configuradas (en `SecurityConfig` del gateway)

| Ruta | Metodo | Roles permitidos |
|---|---|---|
| `/api/expedientes/**` | POST | MEDICO, ADMIN |
| `/api/citas/**` | POST, PATCH | MEDICO, ENFERMERO, ADMIN |
| `/api/recetas/**` | POST, PATCH | MEDICO, ADMIN |
| `/api/auditoria/**` | cualquiera | ADMIN (unico rol con acceso al recurso completo) |
| Cualquier otra ruta bajo `/api/**` | cualquiera | cualquier usuario autenticado |

Consola admin de Keycloak: http://localhost:8180 (usuario `admin` / password `admin`,
solo validos para desarrollo local — nunca uses estas credenciales en un entorno real).

## 8. Que agregar despues (siguientes pasos sugeridos)

Los 5 microservicios de negocio ya estan completos (`pacientes`, `expedientes`, `citas`,
`recetas`, `auditoria`), cada uno replicando el mismo patron de la seccion 4. Siguientes
pasos razonables desde aqui:

- Validar el JWT tambien en cada microservicio de negocio (defensa en profundidad), no
  solo en el gateway.
- Un `config-server` (Spring Cloud Config) si el numero de `application.yml` crece
  demasiado para mantenerlos a mano.
- Observabilidad: OpenTelemetry + Grafana/Prometheus para trazas distribuidas entre
  servicios (fundamental cuando hay mas de 3-4 microservicios llamandose entre si).
- Circuit breaker (Resilience4j) en el Gateway o en los clientes HTTP entre servicios,
  para que la caida de un microservicio no tumbe a los demas.
