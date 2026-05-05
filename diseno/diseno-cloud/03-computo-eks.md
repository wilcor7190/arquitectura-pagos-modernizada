# 03 — Cómputo: Amazon EKS + Karpenter

Ver [ADR-006](../../decisiones/ADR-006-estrategia-computo.md).

## Cluster

| Atributo | Valor |
|---|---|
| Versión Kubernetes | 1.30+ (n-1) |
| Modo control plane | Managed EKS (Multi-AZ) |
| Networking | VPC CNI (IRSA) + AWS Network Policy |
| Service Mesh | AWS App Mesh o Istio (mTLS, retries, circuit) |
| Ingress | ALB Ingress Controller |
| DNS | external-dns + Route53 |
| Storage | EBS gp3 + EFS para shared |

## Node groups

| Pool | Instancia | Estrategia | Uso |
|---|---|---|---|
| system | m6g.large (Graviton) | On-Demand | kube-system, addons |
| general | m6i.xlarge / m7g.xlarge | Karpenter mixed | microservicios stateless |
| memory | r6g.xlarge | Karpenter | Redis sidecars, batch |
| spot | mixto (m6i, c6i, c7g) | Karpenter Spot 70% | workloads tolerantes |
| gpu | g5.xlarge | On-Demand | inferencia ML opcional |

## Karpenter

- Provisioning sub-60s (vs Cluster Autoscaler 3-5 min).
- Selecciona la instancia más barata que cumpla `requirements`.
- Consolidación automática (right-sizing).
- 70% spot en workloads no críticos → -65% costo.

## Estrategia Graviton

Objetivo: 50%+ workloads en ARM Graviton.

- Beneficio: -20% costo, -60% energía (Sustainability).
- Imágenes multi-arch (`linux/amd64,linux/arm64`) en CI.

## Patrones de despliegue

- **Blue-Green** en payments-service (zero-downtime crítico).
- **Canary** con Argo Rollouts (10% → 50% → 100% con métricas RED).
- **Rolling** estándar para servicios soporte.

## Seguridad de pods

| Control | Implementación |
|---|---|
| IRSA | IAM por ServiceAccount |
| PodSecurity | Restricted profile |
| Secrets | External Secrets Operator → Secrets Manager |
| Image scanning | ECR scan-on-push + Trivy en CI |
| Runtime | Falco (detección anomalías) |
| NetworkPolicy | Cilium / AWS VPC Network Policy |

## Capacidad inicial

- 18 worker nodes (mixto): 6 system + 8 general + 4 spot.
- Headroom 30% para picos sin esperar Karpenter.
- HPA por servicio: CPU 60%, custom metric (RPS, queue depth).
