# ADR-012: Versionado de APIs — URL para REST públicas, Schema evolution para gRPC/eventos

- **Estado:** Aceptado
- **Fecha:** 2026-05-04
- **Decisores:** Líder Arquitectura, Líder Plataforma APIs
- **Pilares Well-Architected impactados:** Operational Excellence, Reliability

## Contexto

Múltiples consumidores (canales propios, partners, fintechs). Necesitamos evolucionar sin romper.

## Drivers

- Backward compatibility por al menos 12 meses.
- Detección automática de breaking changes.
- Comunicación de deprecation transparente.

## Opciones consideradas

1. **URL versioning (`/v1`)** — explícito, simple para partners.
2. **Header versioning (`Accept: vnd.x.v1+json`)** — limpio pero menos visible.
3. **Sin versionar (solo backward compat)** — riesgo, fricción cuando hay breaking.

## Decisión

- **REST públicas**: URL versioning + header `Sunset:` para deprecation.
- **gRPC interno**: Proto evolution backward compatible.
- **Eventos**: Avro + Schema Registry con compatibility mode `BACKWARD`.

## Consecuencias

### Positivas
- Visibilidad clara de versiones para partners.
- Schema registry fuerza compatibilidad.
- Deprecation programada.

### Negativas / Trade-offs
- Overhead de mantener 2 versiones simultáneas hasta 12 meses.

## Validación
- 0 partners impactados sin previo aviso de deprecation.
- 100% PRs con openapi-diff.

## Referencias
- API Versioning Best Practices.
