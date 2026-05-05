# ADR-006: Estrategia de Cómputo — Amazon EKS + Karpenter

- **Estado:** Aceptado
- **Fecha:** 2026-05-04
- **Decisores:** Tech Lead Plataforma
- **Pilares Well-Architected impactados:** Performance Efficiency, Cost Optimization, Reliability, Sustainability

## Contexto

Necesitamos orquestación de microservicios con autoscaling agresivo, soporte spot, y portabilidad.

## Drivers

- Escalado < 60s ante picos.
- Ahorro 50%+ con spot/Graviton.
- Portabilidad on-prem si fuera necesario.
- Rollouts seguros (canary, blue-green).

## Opciones consideradas

1. **EKS + Cluster Autoscaler** — estándar pero scale-up 3-5 min.
2. **EKS + Karpenter** — provisioning sub-60s, consolidation.
3. **ECS Fargate** — sin nodos, simple, pero menos flexibilidad multi-cloud.
4. **EC2 + ASG manual** — control fino pero alta carga operativa.
5. **Lambda** — serverless, pero cold-start y stateful problems.

## Decisión

**Elegimos EKS + Karpenter** con node groups mixtos (system on-demand, general mixed, spot 70%, ARM Graviton 50%+).

## Consecuencias

### Positivas
- Provisioning ~30-60s.
- Selección automática de instancia más barata.
- Consolidación reduce costo continuo.
- Multi-arch (Graviton) habilitado.

### Negativas / Trade-offs
- Karpenter es más nuevo que Cluster Autoscaler (operación a aprender).
- Spot interruptions requieren PDBs, graceful shutdown.

## Comparación

| Criterio | EKS+CA | EKS+Karpenter | Fargate | EC2 ASG |
|---|---|---|---|---|
| Scale-up | 3-5 min | 30-60s | 1-2 min | min |
| Costo | Alto | Optimizado | Alto | Variable |
| Operación | Media | Media | Baja | Alta |
| Spot/Graviton | Sí | Sí | No | Sí |

## Validación

- Time-to-scale p95 < 90s en evento de carga.
- 70% capacidad en Spot con < 0.5% disrupción de SLO.

## Referencias
- karpenter.sh docs.
