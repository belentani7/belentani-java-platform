# belentani-java-platform

Esqueleto de backend Java: entidades JPA, capas de configuración y plano de microservicios.

## Qué es

Un plano de arquitectura para construir encima. Incluye un modelo de datos JPA y una propuesta
de capas; no contiene todavía controladores ni un servicio listo para producción.

## Arranque

Requiere Java 17 y Maven.

```bash
mvn clean verify
mvn spring-boot:run
```

`mvn clean verify` compila el proyecto y ejecuta las pruebas.

## Licencia

MIT — consulta [LICENSE](LICENSE).
