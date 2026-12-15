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
