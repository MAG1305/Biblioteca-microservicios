# Sistema de Biblioteca - Microservicios

Este proyecto implementa un sistema de gestión de biblioteca basado en microservicios utilizando Spring Boot, Spring Security con OAuth2, y documentación automática con Swagger/OpenAPI.

## 🏗️ Arquitectura del Sistema

El sistema está compuesto por los siguientes microservicios:

- **microservicio-usuarios** (Puerto 8081) - Gestión de usuarios
- **microservicio-catalogo** (Puerto 8082) - Catálogo de libros
- **microservicio-circulacion** (Puerto 8083) - Préstamos y devoluciones
- **microservicio-notificacion** (Puerto 8084) - Sistema de notificaciones
- **biblioteca-common** - Módulo común con configuraciones compartidas

## 🚀 Tecnologías Utilizadas

- **Java 17**
- **Spring Boot 3.3.2**
- **Spring Security 6.x**
- **Spring Data JPA**
- **H2 Database** (Base de datos en memoria)
- **Maven** (Gestión de dependencias)
- **Keycloak** (Autenticación y autorización)
- **SpringDoc OpenAPI** (Documentación Swagger)

## 📋 Prerrequisitos

- Java 17 o superior
- Maven 3.6+
- Keycloak 21+ ejecutándose en `http://localhost:8080`

## 🛠️ Configuración del Proyecto

### Estructura del POM Padre

El proyecto utiliza un POM padre (`biblioteca-parent`) que centraliza la gestión de dependencias y configuraciones comunes:

```xml
<properties>
    <maven.compiler.source>17</maven.compiler.source>
    <maven.compiler.target>17</maven.compiler.target>
    <spring-boot.version>3.3.2</spring-boot.version>
    <java.version>17</java.version>
</properties>
```

### Dependencias Comunes

Todos los microservicios heredan las siguientes dependencias del POM padre:

- `spring-boot-starter-data-jpa` - Persistencia de datos
- `spring-boot-starter-web` - Servicios web REST
- `spring-boot-starter-security` - Seguridad
- `springdoc-openapi-starter-webmvc-ui` - Documentación Swagger
- `h2database` - Base de datos en memoria
- `lombok` - Reducción de código boilerplate

### Configuración del Plugin Spring Boot

Cada microservicio debe configurar correctamente el plugin de Spring Boot:

```xml
<plugin>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-maven-plugin</artifactId>
    <configuration>
        <mainClass>co.analisys.biblioteca.NombreServiceApplication</mainClass>
        <excludes>
            <exclude>
                <groupId>org.projectlombok</groupId>
                <artifactId>lombok</artifactId>
            </exclude>
        </excludes>
    </configuration>
    <executions>
        <execution>
            <goals>
                <goal>repackage</goal>
            </goals>
        </execution>
    </executions>
</plugin>
```

## 🔐 Configuración de Seguridad

### Spring Security con OAuth2

El sistema utiliza Spring Security configurado como servidor de recursos OAuth2 para validar tokens JWT de Keycloak.

#### Configuración de Seguridad (`SecurityConfig.java`)

```java
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(authz -> authz
                .requestMatchers("/actuator/**").permitAll()
                .requestMatchers("/h2-console/**").permitAll()
                .requestMatchers("/swagger-ui/**").permitAll()
                .requestMatchers("/swagger-ui.html").permitAll()
                .requestMatchers("/api-docs/**").permitAll()
                .requestMatchers("/v3/api-docs/**").permitAll()
                .anyRequest().authenticated()
            )
            .oauth2ResourceServer(oauth2 -> oauth2
                .jwt(jwt -> jwt
                    .jwtAuthenticationConverter(jwtAuthenticationConverter())
                )
            );

        return http.build();
    }
}
```

#### Conversor de Roles de Keycloak

El `KeycloakRealmRoleConverter` extrae y normaliza los roles del token JWT:

```java
public class KeycloakRealmRoleConverter implements Converter<Jwt, Collection<GrantedAuthority>> {

    @Override
    public Collection<GrantedAuthority> convert(Jwt jwt) {
        // Extrae roles de realm_access.roles, roles directos, y resource_access
        // Normaliza para evitar duplicar el prefijo ROLE_
    }

    private SimpleGrantedAuthority normalizeRole(String role) {
        String normalizedRole = role.toUpperCase();
        if (normalizedRole.startsWith("ROLE_")) {
            return new SimpleGrantedAuthority(normalizedRole);
        } else {
            return new SimpleGrantedAuthority("ROLE_" + normalizedRole);
        }
    }
}
```

### Configuración de Keycloak

Cada microservicio debe configurar la conexión a Keycloak en `application.properties`:

```properties
# Configuración OAuth2
spring.security.oauth2.resourceserver.jwt.issuer-uri=http://localhost:8080/realms/biblioteca-realm
spring.security.oauth2.resourceserver.jwt.jwk-set-uri=${spring.security.oauth2.resourceserver.jwt.issuer-uri}/protocol/openid-connect/certs

# Configuración Keycloak
keycloak.auth-server-url=http://localhost:8080/auth
keycloak.realm=biblioteca-realm
keycloak.resource=nombre-del-servicio
keycloak.public-client=false
keycloak.credentials.secret=SECRET_DEL_SERVICIO
```

## 📚 Documentación con Swagger/OpenAPI

### Configuración de SpringDoc

El sistema utiliza SpringDoc OpenAPI para generar automáticamente la documentación de las APIs.

#### Configuración Global (`OpenApiConfig.java`)

```java
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("API de Biblioteca")
                        .description("API REST para gestión de una biblioteca digital con microservicios")
                        .version("1.0.0"))
                .servers(List.of(
                        new Server().url("http://localhost:8081").description("Servidor de Usuarios"),
                        new Server().url("http://localhost:8082").description("Servidor de Catálogo"),
                        new Server().url("http://localhost:8083").description("Servidor de Circulación"),
                        new Server().url("http://localhost:8084").description("Servidor de Notificaciones")
                ));
    }
}
```

#### Configuración por Microservicio

Cada microservicio debe incluir en su `application.properties`:

```properties
# Configuración de Swagger/OpenAPI
springdoc.api-docs.path=/api-docs
springdoc.swagger-ui.path=/swagger-ui.html
springdoc.swagger-ui.operationsSorter=method
springdoc.swagger-ui.tagsSorter=alpha
```

### Documentación de Controladores

Los controladores están documentados usando anotaciones de OpenAPI:

```java
@RestController
@RequestMapping("/libros")
@Tag(name = "Catálogo de Libros", description = "API para gestión del catálogo de libros")
public class CatalogoController {

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ROLE_LIBRARIAN')")
    @Operation(summary = "Obtener libro por ID",
              description = "Recupera un libro específico de la biblioteca")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Libro encontrado exitosamente"),
        @ApiResponse(responseCode = "404", description = "Libro no encontrado"),
        @ApiResponse(responseCode = "403", description = "Acceso denegado")
    })
    public Libro obtenerLibro(@Parameter(description = "ID único del libro")
                              @PathVariable String id) {
        // Implementación
    }
}
```

## 🚀 Ejecución del Sistema

### 1. Compilar el Proyecto

```bash
# Desde el directorio raíz
mvn clean install

# O compilar cada microservicio individualmente
cd microservicio-usuarios
mvn clean package

cd ../microservicio-catalogo
mvn clean package

cd ../microservicio-circulacion
mvn clean package

cd ../microservicio-notificacion
mvn clean package
```

### 2. Ejecutar los Microservicios

```bash
# Microservicio de Usuarios
cd microservicio-usuarios/target
java -jar usuarioservice-1.0.0.jar

# Microservicio de Catálogo
cd microservicio-catalogo/target
java -jar catalogoservice-1.0.0.jar

# Microservicio de Circulación
cd microservicio-circulacion/target
java -jar circulacionservice-1.0.0.jar

# Microservicio de Notificaciones
cd microservicio-notificacion/target
java -jar notificacionservice-1.0.0.jar
```

### 3. Acceder a la Documentación Swagger

Una vez ejecutados los microservicios, puedes acceder a la documentación Swagger en:

- **Usuarios**: http://localhost:8081/swagger-ui.html
- **Catálogo**: http://localhost:8082/swagger-ui.html
- **Circulación**: http://localhost:8083/swagger-ui.html
- **Notificaciones**: http://localhost:8084/swagger-ui.html

## 🔑 Autenticación y Autorización

### Roles del Sistema

- **ROLE_ADMIN**: Acceso completo a todas las funcionalidades
- **ROLE_LIBRARIAN**: Gestión de catálogo y préstamos
- **ROLE_USER**: Consultas básicas y devoluciones

### Ejemplo de Uso con Token JWT

```bash
# Obtener token de Keycloak
curl -X POST "http://localhost:8080/realms/biblioteca-realm/protocol/openid-connect/token" \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "grant_type=password&client_id=nombre-del-cliente&username=usuario&password=password"

# Usar el token en las APIs
curl -H "Authorization: Bearer <TOKEN_JWT>" \
     http://localhost:8082/libros/1
```

## 🗄️ Base de Datos

### Configuración H2

Cada microservicio utiliza una base de datos H2 en memoria:

```properties
spring.datasource.url=jdbc:h2:mem:nombredb
spring.datasource.driverClassName=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=
spring.jpa.database-platform=org.hibernate.dialect.H2Dialect
spring.h2.console.enabled=true
```

### Acceso a H2 Console

- **Usuarios**: http://localhost:8081/h2-console
- **Catálogo**: http://localhost:8082/h2-console
- **Circulación**: http://localhost:8083/h2-console
- **Notificaciones**: http://localhost:8084/h2-console

## 📁 Estructura del Proyecto

```
Taller Biblio/
├── biblioteca-parent/           # POM padre con dependencias comunes
├── biblioteca-common/           # Módulo común con configuraciones
│   └── src/main/java/co/analisys/biblioteca/config/
│       ├── SecurityConfig.java
│       ├── OpenApiConfig.java
│       └── KeycloakRealmRoleConverter.java
├── microservicio-usuarios/      # Gestión de usuarios
├── microservicio-catalogo/      # Catálogo de libros
├── microservicio-circulacion/   # Préstamos y devoluciones
└── microservicio-notificacion/  # Sistema de notificaciones
```
