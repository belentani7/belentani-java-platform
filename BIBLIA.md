# BIBLIA.md — belentani-java-platform

Doctrina del producto: visión, misión, reglas de desarrollo, arquitectura, stack, decisiones de diseño y convenciones del ecosistema belentani7.

---

## 1. Visión

Ser el plano de arquitectura backend empresarial del ecosistema belentani7, definiendo cómo se organiza un servicio Java completo: modelo de datos con JPA, capas de seguridad, caché, validación, documentación OpenAPI y división en microservicios.

## 2. Misión

Ofrecer `belentani-java-platform`, un esqueleto Spring Boot (Java 17) que:
- Modele entidades de dominio con JPA y auditoría (createdAt, updatedAt, createdBy, updatedBy).
- Separe responsabilidades en capas: entidades, repositorios, servicios, controladores, configuración.
- Proporcione autenticación/autorización (Spring Security) con JWT y roles.
- Exponga endpoints REST documentados con OpenAPI/Swagger.
- Use caché, programación asíncrona y tareas programadas.
- Incluya pruebas de integración y unitarias.

## 3. Reglas de desarrollo

- Protocolo spec-first: PRD → SRS → Design Doc → ADR → Plan → Tests GWT.
- Microsoft/.NET principios aplicados por analogía a Spring: inyección de dependencias, async/await (`@EnableAsync`, `CompletableFuture`), consultas tipo LINQ (JPQL / Spring Data), pruebas unitarias y de integración.
- Cambios reversibles, uno a uno. No romper nada.
- No commitear secretos. Ejecutar gitleaks antes de cada push.
- CODEOWNERS: `@belentani7` revisión requerida.
- Commits: `type(scope): summary`.
- Java 17, UTF-8, Lombok + MapStruct para DTOs/entidades.

## 4. Arquitectura

```
Cliente (HTTP/REST) → Spring Boot (DispatcherServlet)
                      ↓
              Controladores → Servicios → Repositorios JPA → Base de datos (H2/PostgreSQL)
                      ↓
              Spring Security (JWT, roles) + Caché (ConcurrentMapCache)
                      ↓
              OpenAPI / Swagger UI (documentación)
```

Paquetes:
- `com.belentani.platform` — `BelentaniPlatformApplication` (@SpringBootApplication, @EnableCaching, @EnableAsync, @EnableScheduling, @EnableJpaAuditing).
- `config` — `CacheConfig`, `CorsConfig`, `JpaAuditingConfig`.
- `entity` — `User`, `Role`, `Album`, `Analytics`, `Document`, `Resource`, `Track`, `UserPreference`.
- `repository` — `*Repository` (JpaRepository con queries JPQL derivadas y `@Query`).

## 5. Stack tecnológico

- Lenguaje: Java 17.
- Framework: Spring Boot 3.2.0 (`spring-boot-starter-parent`).
- Web: `spring-boot-starter-web`.
- Datos: `spring-boot-starter-data-jpa`, H2 (runtime), PostgreSQL (runtime).
- Seguridad: `spring-boot-starter-security`, `jjwt` 0.12.3.
- Validación: `spring-boot-starter-validation`.
- Actuator/Cache/Mail: starters correspondientes.
- DTO/Mapper: Lombok, MapStruct 1.5.5.Final.
- Documentación: springdoc-openapi-starter-webmvc-ui 2.3.0.
- Pruebas: `spring-boot-starter-test`, `spring-security-test`.
- Build: Apache Maven (pom.xml), `mvn clean install`, `mvn spring-boot:run`.
- CI: GitHub Actions (Java Temurin 21, `mvn -B -q -DskipTests package`).

## 6. Decisiones de diseño

- `pom.xml` gestiona versiones mediante `spring-boot-starter-parent` (no fijar versiones de starters por separado).
- Lombok excluso del JAR final (`spring-boot-maven-plugin` excludes).
- Procesadores de anotaciones: Lombok + MapStruct.
- Auditoría de entidades vía `AuditingEntityListener` y `auditorAware` bean.
- Caché con `ConcurrentMapCacheManager` para usuarios, pistas, álbumes, recursos, documentos.

## 7. Convenciones de commit

`type(scope): summary` donde `type ∈ {feat, fix, docs, chore, refactor, test, perf, style}`.

Ejemplo: `feat(platform): añadir entidad Track con repositorio JPA`.

## 8. Seguridad

- Secret scanning mediante gitleaks (`.gitleaks.toml` con reglas propias del ecosistema Belentani).
- Nunca commitear claves, tokens ni `.env` con valores reales.
- Spring Security + JWT para autenticación y autorización por roles.
- Firma de commits requerida; mínimo 2 revisores (`@belentani7`).
