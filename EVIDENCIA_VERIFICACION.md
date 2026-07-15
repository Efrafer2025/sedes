# Evidencia de verificacion

Verificado el 14-07-2026 con Java 21 y Maven:

- `mvn clean verify`: exitoso.
- Pruebas registradas en los reportes Surefire: 31.
- Fallos y errores: 0.
- Cobertura lineal JaCoCo: 82,42%.
- Regla automatica minima: 80%.

Cambios principales: Java 21, Swagger compatible con Boot 4, Flyway, H2 para pruebas, perfiles por ambiente, variables de entorno, logs, validaciones, existencia solo para sedes activas, validacion real de coordenadas, reactivacion, configuracion de dias/horarios/boxes activos, endpoint de salud, Docker y documentacion actualizada.

Si existe una base creada con `ddl-auto=update`, respalde los datos y recree `sedes_bd` para que Flyway pueda asumir el control del esquema desde la migracion V1.
