# AGENTS.md — belentani-java-platform

> **Template:** `../../../belentani-forge/templates/AGENTS.md.template`
> **Project overrides:** See below.

## Stack
- Java 21+, Spring Boot 3.x, Maven, Docker
- Despliegue: Docker, Railway

## Cómo ejecutar
1. Clonar o abrir la carpeta en el editor.
2. `mvn -B package` (compila + tests)
3. `java -jar target/*.jar`

## Despliegue
- `Dockerfile` en la raíz del repositorio.
- Endpoints REST con autenticación JWT, roles.
- Health endpoint `/actuator/health` retornando 200.

## Licencia
MIT (código del ecosistema © Pedro Marcos Santos Belentani).