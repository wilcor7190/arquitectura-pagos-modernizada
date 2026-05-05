# 00 — Supuestos de Costeo

Toda estimación se basa en estos supuestos. Cualquier cambio invalida el cálculo.

## Carga

| Variable | Valor |
|---|---|
| Región primaria | us-east-1 (precios base; aplicar +10-20% para región local) |
| TPS promedio | 80 |
| TPS pico | 500 (crecimiento a 1500 en 24 meses) |
| Transacciones/día | 7M (promedio) → 11M pico |
| Transacciones/mes | ~210M |
| Tamaño promedio request | 2 KB |
| Tamaño promedio respuesta | 1.5 KB |
| Eventos Kafka/transacción | 4 |
| Eventos/mes | ~840M |

## Almacenamiento

| Tipo | Volumen |
|---|---|
| Aurora PG activo | 4 TB (post-purge) |
| DynamoDB | 200 GB activo |
| Redis | 50 GB |
| OpenSearch | 500 GB hot, 2 TB warm |
| S3 Standard (logs caliente) | 5 TB |
| S3 IA / Glacier IR | 20 TB |
| Glacier Deep Archive | 50 TB (7 años retención) |

## Tráfico

| Flujo | Volumen mensual |
|---|---|
| Internet → CloudFront | 8 TB egress |
| Inter-AZ (intra-VPC) | 30 TB |
| Cross-region DR | 4 TB |
| On-prem ↔ AWS (DX) | 2 TB |

## Cómputo EKS

| Tipo nodo | Cantidad inicial |
|---|---|
| system (m6g.large) | 3 (On-Demand) |
| general (m7g.xlarge) | 8 (60% Savings Plans, 40% On-Demand) |
| general spot (mixto) | 6-12 (Karpenter) |
| memory (r6g.xlarge) | 2 |

## Otros supuestos

- **Savings Plans Compute 1y** aplicado (-25%).
- **RI Aurora 3y** todo upfront (-45%).
- **70% spot** en pool general no crítico.
- **50% workloads en ARM Graviton** (Sustainability + costo).
- **S3 Intelligent-Tiering** activado.
- **Tagging** 100% para FinOps reports.
- **Région DR**: 15% del costo prod (pilot light).
