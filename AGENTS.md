# AGENTS.md

## ¿Qué es este repositorio

`belentani-java-platform` es la plataforma backend Java (Spring Boot 3.x, Maven, Java 21+) del ecosistema BELENTANI / NOIACORE / PVC-U.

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

## Seguridad

- No commitear `.env`, claves ni secretos. Usar variables de entorno de usuario.
- Escaneo de secretos: `.gitleaks.toml` (gitleaks).
- Errores con `ResponseStatusException` y mensajes en español; nunca exponer stack traces.

## Licencia

MIT (código del ecosistema © Pedro Marcos Santos Belentani).

## Idioma de documentación

Português > Español > English + Català

---
Generado automáticamente por NOIACORE forge. Revisar y completar antes de publicar.
