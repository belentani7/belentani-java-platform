# BELENTANI Java Platform — Enterprise Backend & Unified Ecosystem Hub

> **Production-Grade Spring Boot 3 & Java 21 Backend Architecture**
> Developed by **Pedro Belentani (BELENTANI)** · Enterprise Architect & Neural Systems Lead.

---

## 🌌 Overview

`belentani-java-platform` is a robust Spring Boot 3 enterprise service providing secure REST APIs, high-performance caching, content indexing, unified catalog management, and seamless integration with the BELENTANI multi-agent ecosystem.

### Key Architectural Features
- **Spring Boot 3.2+ & Java 21**: Leveraging modern runtime optimizations, Ahead-of-Time readiness, and virtual threads.
- **Strict Security Baseline**: Stateless security filter chain with explicit allowlists, CSRF protection, and CORS policy configured for official BELENTANI domains (`belentani.es`, `belentani.com`).
- **Concurrent Caching**: In-memory concurrent map caching layer (`CacheConfig`) for catalog entries, tracks, albums, and resources.
- **Content Indexing Engine**: High-performance local file indexing service (`ContentIndexingService`) parsing markdown documents, blueprint specs, and ecosystem assets.
- **Containerized Deployment**: Multi-stage Dockerfile (`eclipse-temurin:21-jre`, non-root user `10001`, strict resource binding).

---

## 🛠️ API Endpoints

| Endpoint | Method | Description |
|---|---|---|
| `/api/v1/catalog` | `GET` | Unified product and platform catalog query endpoint with fuzzy filtering. |
| `/api/v1/content/stats` | `GET` | Indexing metrics and repository document counts. |
| `/api/v1/content/search?q=...` | `GET` | Full-text content search across indexed workspace notes and specs. |
| `/api/v1/education` | `GET` | Educational entries and learning path resources (local profile only). |
| `/actuator/health` | `GET` | Spring Boot health check endpoint for container orchestration probes. |

---

## 🚀 Build, Run & Docker

### Local Development
```bash
# Run tests and verify build
mvn clean verify

# Start application locally (profile: local)
mvn spring-boot:run
```

### Docker Containerization
```bash
# Build production Docker image
docker build -t belentani-java-platform:latest .

# Run container with resource limits and port mapping
docker run -p 8080:8080 -e BIND_ADDRESS=0.0.0.0 belentani-java-platform:latest
```

---

## 📄 License
© BELENTANI · Todos los derechos reservados sobre la obra original. [Condiciones](LICENSE).