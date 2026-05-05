# ADR-003: Comunicación entre Servicios — REST externa + gRPC interna + Kafka eventos

- **Estado:** Aceptado
- **Fecha:** 2026-05-04
- **Decisores:** Líder Arquitectura
- **Pilares Well-Architected impactados:** Performance Efficiency, Reliability, Operational Excellence

## Contexto

Necesitamos contratos estables hacia canales (REST/JSON), latencia baja entre servicios internos críticos, y desacople temporal para fan-out de eventos.

## Drivers

- p99 < 600 ms E2E.
- Compatibilidad con clientes móviles/web (REST/JSON).
- Schema evolution sin romper consumidores.
- Backpressure manejable.

## Opciones consideradas

1. **Solo REST/JSON** — universal, pero verboso, sin streaming.
2. **Solo gRPC** — eficiente, pero clientes externos no soportan bien.
3. **REST externa + gRPC interna + Kafka async** — el mejor de cada uno por contexto.
4. **GraphQL federado** — bueno para BFF, complejo para core transaccional.

## Decisión

**Elegimos Opción 3**:
- **REST/JSON** en API Gateway hacia canales y partners (OpenAPI 3.1).
- **gRPC + Protobuf** entre microservicios internos (mTLS via mesh).
- **Kafka (Avro + Schema Registry)** para eventos de dominio.
- **GraphQL** opcional en Channel-BFF si se justifica.

## Consecuencias

### Positivas
- Latencia baja entre servicios (gRPC binario, HTTP/2).
- Schema enforcement con Avro/Proto.
- Compatibilidad estándar hacia el exterior.

### Negativas / Trade-offs
- Equipo debe dominar tres protocolos.
- Tooling diferenciado por capa.

### Neutras
- Service mesh (Istio/AppMesh) para observabilidad y mTLS.

## Comparación

| Criterio | REST | gRPC | Híbrido | GraphQL |
|---|---|---|---|---|
| Latencia | Media | Baja | Baja | Media |
| Adopción cliente | Alta | Baja | Alta | Media |
| Schema | OpenAPI | Proto | Mixto | SDL |
| Streaming | Limitado | Nativo | Nativo (gRPC) | Subscriptions |

## Validación

- Latencia inter-servicio gRPC p99 < 30 ms.
- 0 incompatibilidades por evolución de schema en 6 meses.

## Referencias

- gRPC.io best practices.
- Confluent Schema Registry guidelines.
