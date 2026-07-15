# VetNova - Microservicio Sedes

Microservicio responsable del CRUD de sedes. Aplica baja logica, solo expone sedes activas a las integraciones y valida coordenadas en formato `latitud,longitud`.

## Tecnologias

- Java 21 LTS y Spring Boot 4.1
- Spring MVC, JPA/Hibernate y MySQL
- Bean Validation y manejo centralizado de errores
- OpenAPI/Swagger 3
- Flyway, JUnit, Mockito, H2, JaCoCo y Docker

## Configuracion

| Variable | Valor local | Descripcion |
|---|---|---|
| `SERVER_PORT` | `8083` | Puerto HTTP |
| `DB_URL` | `jdbc:mysql://localhost:3306/sedes_bd?...` | Conexion MySQL |
| `DB_USER` | `root` | Usuario de base de datos |
| `DB_PASSWORD` | vacio | Clave de base de datos |
| `SPRING_PROFILES_ACTIVE` | `dev` | Perfil activo |

Flyway crea el esquema con `src/main/resources/db/migration/V1__crear_sede.sql`.

## Endpoints principales

| Metodo | Ruta | Resultado |
|---|---|---|
| GET | `/api/sedes?soloActivas=true` | Lista sedes |
| GET | `/api/sedes/{id}` | Obtiene una sede activa |
| GET | `/api/sedes/{id}/existe` | Informa si existe y esta activa |
| GET | `/api/sedes/{id}/verificar-ubicacion` | Valida rango de latitud/longitud |
| POST | `/api/sedes` | Crea una sede |
| PUT | `/api/sedes/{id}` | Actualiza una sede |
| PUT | `/api/sedes/{id}/configuracion-atencion` | Configura dias, apertura, cierre y boxes activos |
| PATCH | `/api/sedes/{id}/desactivar` | Desactiva logicamente |
| PATCH | `/api/sedes/{id}/reactivar` | Reactiva una sede |

Swagger: `http://localhost:8083/doc/swagger-ui.html`.

Salud del servicio: `http://localhost:8083/actuator/health`.

## Ejecucion, pruebas y Docker

```bash
./mvnw verify
./mvnw spring-boot:run
./mvnw clean package
docker compose up --build
```

En Windows use `mvnw.cmd`. Las pruebas usan H2 y no requieren MySQL; JaCoCo exige al menos 80% de cobertura lineal. `compose.yaml` levanta Sedes junto a su base MySQL.
