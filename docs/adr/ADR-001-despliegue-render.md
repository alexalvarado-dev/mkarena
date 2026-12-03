# ADR-001 — Despliegue en Render con Docker y PostgreSQL administrado

- **Estado:** Aceptado y validado en Render el 2026-12-02 (`/salud` 200, login y Flyway OK)
- **Fecha:** 2026-12-02
- **Decisores:** Equipo MKArena (Developers) / Aprobación PO pendiente
- **IDs relacionados:** PRO-MKA-001..004, NFR/infra (a detallar en spec), RSK-MKA-003

## Contexto
MKArena debe publicarse en GitHub y desplegarse en Render. El curso exige: Java + Spring Boot MVC + Thymeleaf + Bootstrap + JPA/Hibernate + PostgreSQL; sin Service, sin REST, sin MongoDB/H2, sin servlets manuales. Render inyecta `PORT` y provee PostgreSQL administrado con credenciales/host por propiedades de base de datos.

## Decisión
1. **Runtime de despliegue:** Web Service en Render usando **Docker** (`runtime: docker`) con `Dockerfile` multietapa.
   - Etapa build: `maven:3.9.9-eclipse-temurin-21`, `mvn -B -DskipTests clean package`.
   - Etapa runtime: `eclipse-temurin:21-jre-alpine`, usuario no root, `EXPOSE 8080`, `ENTRYPOINT ["java","-jar","/app/app.jar"]`.
2. **Base de datos:** PostgreSQL administrado por Render (`databases` en `render.yaml`), mismo motor que local.
3. **Configuración por variables de entorno:** perfil `prod` con `SPRING_PROFILES_ACTIVE=prod`.
   - `server.port=${PORT:8080}`.
   - `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD` separados; JDBC armado como `jdbc:postgresql://${DB_HOST}:${DB_PORT}/${DB_NAME}` (no usar `postgres://` directo).
   - `server.forward-headers-strategy=framework` (TLS termina en proxy Render).
4. **Esquema:** Flyway ejecuta migraciones versionadas; `spring.jpa.hibernate.ddl-auto=validate` en prod. No `create` ni `update` en producción.
5. **Semilla demo:** `APP_SEED=true|false` activa `DatosIniciales` (datos ficticios). Contraseñas semilla por variables `sync:false` en Render.
6. **Health check:** ruta MVC pública `GET /salud` (Thymeleaf, sin `@ResponseBody`/REST), configurada como `healthCheckPath`.
7. **Blueprint:** `render.yaml` declara web service + database; `fromDatabase` enlaza credenciales.

## Alternativas consideradas
- **Render Native Runtime (Maven/Java):** más simple, pero Docker da paridad local/prod y control de imagen; se eligió Docker por requisito explícito del prompt.
- **`postgres://` URL directa:** incompatible con JDBC; se rechazó. Se usan variables separadas.
- **`ddl-auto=update` en prod:** riesgoso para esquema; se rechazó. Flyway + validate.
- **H2 para pruebas/CI:** prohibido por restricción del curso; se rechazó. CI usa servicio PostgreSQL.

## Consecuencias
### Positivas
- Paridad PostgreSQL local/prod.
- Despliegue reproducible con Blueprint.
- Secretos fuera del repositorio.

### Negativas / riesgos
- Plan gratuito Render: el servicio puede dormir por inactividad y la BD gratuita tiene límites/vencimiento según políticas vigentes de Render; verificar documentación actual antes de prometer disponibilidad.
- La semilla demo en prod debe usarse solo con datos ficticios y contraseñas fuertes por `sync:false`.
- El primer arranque depende de migraciones Flyway correctas; errores de esquema bloquean el arranque (deseable en prod).

## Verificación
- `docker build -t mkarena .` local.
- `docker run --env-file ... mkarena` contra PostgreSQL.
- `mvn -B verify` pasa.
- En Render: `/salud` responde 200, login funciona para los 5 roles, se pueden cargar/consultar datos.
- No hay `Service`, REST, MongoDB, H2 ni servlets manuales.
