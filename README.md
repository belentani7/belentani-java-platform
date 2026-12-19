# Belentani Java Platform

Java 21 / Spring Boot backend recovered from Git history. It includes the existing JPA entities and repositories, a read-only product catalog API, a browser interface and a container build. User and content management are not exposed. No production database is configured by default.

## Run
`mvn clean verify` then `mvn spring-boot:run`. Open http://localhost:8080. API: `/api/v1/catalog?q=school`; health: `/actuator/health`. Default H2 database is ephemeral and binds only to localhost. Persistent deployment requires the prod profile, explicit database credentials and an externally migrated schema; schema validation never drops persistent tables. Docker build verifies tests.

## License
MIT.


## 🌌 Módulo Integrado BELENTANI MAX+ (Tutor IA, Voz Humana y Terminal Win)
- **Tutor IA Adaptativo**: Asistencia pedagógica y técnica integrada.
- **Voz Humana de Artista**: Síntesis de voz con perfil Belentani (andrógino sutil, close-mic, -14 LUFS).
- **Terminal Windows 11 Simulada**: Interfaz de comandos interactiva integrada.

## Local educational archive (optional, Java 21)

Set `BELENTANI_EDU_DIR` to an absolute, trusted local archive directory, then run
`mvn spring-boot:run`. Open the catalog at http://127.0.0.1:8080/ and scroll
to Biblioteca abierta. Do not mount the archive in static resources or commit it.

The local profile reads the archive once at startup. The root must contain
`index.html` with `a.topic` links to `portals/<slug>/index.html#<section>`,
the referenced sections, and `fuentes.html` with source groups in details/summary
and table rows marked data-search. No remote URLs are fetched. Restart to refresh.

GET /api/v1/education accepts q (up to 160 characters), type (all, topic, source),
offset (zero-based) and limit (1–100, default 20). Results include total, offset
and items with type, group, title and detail. Source information is historical.

Keep the default loopback binding. Local processes can read this endpoint without
authentication. Do not forward this port. Without an archive the search returns
404 and the panel stays hidden. The production profile excludes the controller.
