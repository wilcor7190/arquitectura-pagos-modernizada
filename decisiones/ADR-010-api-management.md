# ADR-010: API Management — Amazon API Gateway + Service Mesh interno

- **Estado:** Aceptado
- **Fecha:** 2026-05-04
- **Decisores:** Tech Lead Plataforma, Líder Seguridad
- **Pilares Well-Architected impactados:** Security, Performance Efficiency, Operational Excellence

## Contexto

Necesitamos un API Gateway externo para clientes, partners y open banking, con auth, rate-limiting, transformaciones; e internamente mTLS y observabilidad entre microservicios.

## Drivers

- Rate-limit + WAF + auth en el edge.
- mTLS interno (zero-trust).
- Observabilidad de tráfico inter-servicio.
- Versionado y portales developer.

## Opciones consideradas

1. **API Gateway (REST/HTTP) + AppMesh (interno)** — managed, bajo overhead.
2. **Kong Gateway en EKS + Istio (interno)** — más flexible, mayor operación.
3. **API Gateway + Istio** — mejor de ambos, complejidad.
4. **AWS App Runner / ALB only** — insuficiente para auth/rate limit avanzado.

## Decisión

**Elegimos Opción 1**: API Gateway (HTTP API + REST API según necesidad) en el edge + **AWS App Mesh** o **Istio managed** para mesh interno (mTLS, retries, circuit, observabilidad).

Para portales developer y open banking complejo, evaluar Kong en EKS como capa adicional.

## Consecuencias

### Positivas
- Managed = bajo costo operativo.
- WAF + Cognito + IAM listos.
- Observabilidad nativa via X-Ray + CloudWatch.

### Negativas / Trade-offs
- API Gateway tiene límites (10k req/s default por región — manejable).
- Menos plugins que Kong; algunas transformaciones requieren Lambda.

## Comparación

| Criterio | API GW | Kong | Hybrid |
|---|---|---|---|
| Operación | Baja | Media-Alta | Media |
| Costo | Pago/req | Infra fija | Mixto |
| Flexibilidad | Media | Alta | Alta |
| Lock-in | Medio | Bajo | Medio |

## Validación

- p99 overhead < 50 ms.
- 0 fallos de auth por config.

## Referencias
- AWS API Gateway Best Practices.
- Istio docs.
