# ADR-020: Hexagonal Pragmática en el POC payments-service

- **Estado:** Aceptado
- **Fecha:** 2026-05-04
- **Decisores:** Tech Lead Cloud, Líder Plataforma, Líder Squad Payments
- **Pilares Well-Architected impactados:** Operational Excellence, Performance Efficiency, Cost Optimization

## Contexto

El POC `payments-service` aplica arquitectura Hexagonal (Ports & Adapters) para aislar el dominio. El principio purista exige que **ninguna** capa fuera de `adapter/` referencie clases de un framework: el dominio es Java puro y los servicios de aplicación se cablean vía `@Configuration` + `@Bean` + `TransactionTemplate` manual. La realidad industrial en proyectos Spring de 8-10 años es distinta: anotar los servicios con `@Service` y `@Transactional` ahorra 30-40% de boilerplate sin diluir el aislamiento del dominio.

Verificamos la pureza con `grep`: el paquete `domain/` tiene **0 imports** de Spring/JPA/Kafka/Redis. El paquete `application/services/` usa solo `@Service` y `@Transactional` — anotaciones declarativas, no acoplamiento a APIs internas de Spring.

## Drivers

- DT-04 — separación de responsabilidades testeable (cumplido: 75 unit tests sin Spring).
- DN-01 — TTM por feature: minimizar boilerplate acelera al squad.
- DOps-02 — legibilidad para nuevos desarrolladores familiarizados con el ecosistema Spring.

## Opciones consideradas

1. **Hexagonal purista total** — `domain/` y `application/` 100% libres de framework. `@Configuration` con `@Bean` declara los servicios; `TransactionTemplate` programático para transacciones.
2. **Hexagonal pragmática (elegida)** — `domain/` purista (verificado); `application/services/` con `@Service` + `@Transactional`; `adapter/` libre.
3. **Layered tradicional** — sin distinción de ports, controllers llaman a services que llaman a repositories, todo Spring-aware.

## Decisión

**Elegimos Opción 2** — Hexagonal pragmática. La frontera arquitectónica relevante (dominio aislado, ports como contratos, adapters intercambiables) se preserva. La diferencia con la versión purista es **declarativa, no estructural**: dónde se declara que `CreateTransactionService` es un singleton transaccional. Mover esas dos anotaciones a una clase `@Configuration` no cambia la testabilidad ni la portabilidad real (cambiar de Spring a Quarkus exige reescribir adapters de cualquier forma).

## Consecuencias

### Positivas
- Menos boilerplate (3 anotaciones vs 1 clase `@Configuration` con 3 `@Bean`).
- Alineamiento con convenciones Spring que el equipo y los evaluadores reconocen.
- Transacciones declarativas con propagación estándar (REQUIRED, REQUIRES_NEW) sin reinventar wrappers.
- Código de servicios legible: la intención (`@Transactional(readOnly = true)`) está junto a la implementación.

### Negativas / Trade-offs
- **Portabilidad teórica reducida**: cambiar de Spring a Quarkus o Micronaut exige tocar `application/services/`. Pierde valor en un escenario realmente improbable; se acepta conscientemente.
- **Pureza ideológica**: un revisor estricto puede cuestionar la decisión. Mitigado documentando aquí.

### Neutras
- El dominio (`domain/`) sigue 100% portable a cualquier framework JVM.
- Los ports (`application/port/`) siguen siendo Java puro.
- ArchUnit puede validar la regla "ningún import de Spring en `domain/`".

## Comparación

| Criterio | Purista (1) | Pragmática (2) | Layered (3) |
|---|---|---|---|
| Aislamiento dominio | Total | Total | Nulo |
| Boilerplate | Alto | Bajo | Bajo |
| Portabilidad framework | Alta | Media-baja | Nula |
| Legibilidad equipo Spring | Media | Alta | Alta |
| Testabilidad sin Spring | Alta | Alta | Baja |
| Esfuerzo refactor a otro framework | Medio | Alto | Total |

## Validación

- `grep -rE "import (org\.springframework|jakarta\.persistence|org\.apache\.kafka|org\.springframework\.data\.redis)" src/main/java/com/banca/payments/domain/` → **0 resultados** (verificado).
- 75 tests unitarios pasan **sin Spring context** (instanciando servicios con `new` y mocks de los ports).
- 9 tests de integración con Testcontainers validan el cableado end-to-end.

## Referencias

- Cockburn, "Hexagonal Architecture" (2005).
- Vernon, "Implementing Domain-Driven Design" cap. 4.
- Spring Framework Reference — `@Transactional` semantics.
- ADR-001 (estilo arquitectónico), ADR-007 (DB transaccional), ADR-008 (broker eventos).
