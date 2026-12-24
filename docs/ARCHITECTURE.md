# Architecture & Integration Guide — belentani-java-platform

## 1. Enterprise Architecture
- **Layered Design**: Clean separation between Web Controllers (CatalogController, EducationController, ContentController), Business Services (ContentIndexingService), and JPA Entities (Album, Track, Analytics, Resource, Role, User, Document).
- **Resilient Caching**: Spring Cache abstraction backed by high-performance concurrent map cache managers (CacheConfig) targeting frequent read queries.
- **Security Posture**: Spring Security filter chain enforcing explicit GET permit-lists for public endpoints and denying all unauthorized paths by default.

## 2. Ecosystem Integration
Acts as the backend API bridge for the BELENTANI multi-agent platform, providing unified catalog search and local workspace document indexing.