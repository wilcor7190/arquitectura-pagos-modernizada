# ADR-001: Estilo Arquitectónico — Microservicios Cloud-Native Event-Driven

- **Estado:** Aceptado
- **Fecha:** 2026-05-04
- **Decisores:** Tech Lead Cloud, CTO, Líder Arquitectura, Líder Plataforma
- **Pilares Well-Architected impactados:** Operational Excellence, Reliability, Performance Efficiency, Cost Optimization

## Contexto

El monolito Java + Oracle + OSB sostiene 7M tx/día pero impide escalar horizontalmente, deployar por dominio y bajar TTM por debajo de 6 semanas. Necesitamos un estilo que habilite escalabilidad, despliegues independientes y resiliencia bancaria.

## Drivers

- TTM canales nuevos < 6 semanas (DN-01)
- Escalar a 1500-2000 TPS pico (DN-02, DT-05)
- Disponibilidad ≥ 99.95% (DN-03)
- Despliegues independientes 0 downtime (DT-01)

## Opciones consideradas

1. **Mantener monolito modularizado** — bajo riesgo, alto costo a futuro.
2. **Microservicios sync-only (REST)** — simple, pero acoplamiento temporal.
3. **Microservicios cloud-native event-driven** — async events + sync para queries, CQRS donde aplique.
4. **Serverless puro (Lambda)** — escala automática pero cold-start, vendor lock-in.

## Decisión

**Elegimos Opción 3** — microservicios event-driven en EKS + MSK, comunicación híbrida (sync para flujos críticos, async para fan-out), porque combina autonomía de equipos, resiliencia (desacople temporal) y performance, manteniendo flexibilidad de portabilidad.

## Consecuencias

### Positivas
- Despliegues independientes por dominio.
- Resiliencia ante fallos parciales (eventos persisten en Kafka).
- Escalabilidad horizontal por servicio.
- Observabilidad por flujo end-to-end con OTel.

### Negativas / Trade-offs
- Mayor complejidad operativa: requiere observabilidad robusta, plataforma DevX.
- Eventual consistency en algunos flujos.
- Curva de aprendizaje del equipo (capacitación 6-12 meses).

### Neutras
- Necesidad de plataforma común (mesh, OTel, GitOps).

## Comparación

| Criterio | Opción 1 | Opción 2 | Opción 3 | Opción 4 |
|---|---|---|---|---|
| TTM | Bajo | Medio | Alto | Alto |
| Costo operativo | Bajo | Medio | Medio-Alto | Variable |
| Escalabilidad | Limitada | Media | Alta | Muy Alta |
| Vendor lock-in | Bajo | Bajo | Bajo | Alto |
| Complejidad | Baja | Media | Alta | Media |

## Validación

- Deployment frequency ≥ diaria a 12 meses.
- p99 < 600 ms en CU-01 sostenido por 30 días.
- Disponibilidad 99.95% medida por canary synthetics.

## Referencias

- Newman, "Building Microservices" 2nd ed.
- AWS Well-Architected Microservices Lens.
