# 05 — Alta Disponibilidad y DR

Ver [ADR-009](../../decisiones/ADR-009-dr-bcp.md).

## SLOs

| Métrica | Valor |
|---|---|
| Disponibilidad | 99.95% (4.4h/año) |
| RTO regional | 30 min |
| RPO regional | 5 min |
| RTO zonal | 5 min |
| RPO zonal | 0 (síncrono) |

## Estrategia: Pilot Light multi-región

### Activos (warm) en región DR
- VPC + subnets configuradas (Terraform mantenido).
- Aurora Global Database secundario (RPO < 1 s).
- DynamoDB Global Tables (RPO < 1 s).
- S3 cross-region replication.
- ECR replication.
- Route53 health checks + failover policy.

### Stand-by (cold) en región DR
- EKS cluster pequeño (mínimo viable).
- MSK cluster (réplica via MirrorMaker 2).
- Helm releases listos (sin warm-up automático).

### Procedimiento de failover

1. Detección: alertas + RTO clock arranca.
2. Aurora Global → promote secundario a writer (~1 min).
3. DynamoDB ya escribe en ambas regiones.
4. Escalar EKS DR (Karpenter, 5-10 min).
5. ArgoCD aplica releases pendientes.
6. Route53 cambia a IPs región DR.
7. Validar synthetic checks en p99/disponibilidad.

## Multi-AZ por servicio

| Servicio | Estrategia |
|---|---|
| EKS nodes | spread en 3 AZs, podAntiAffinity |
| Aurora | writer AZ-a, readers AZ-b/c, failover automático |
| MSK | brokers en 3 AZs, RF=3, min.insync.replicas=2 |
| Redis | 3 shards × 2 réplicas en AZs distintas |
| ALB | cross-zone load balancing on |

## Pruebas DR

- Game day trimestral (failover real region DR).
- Chaos engineering mensual (AWS FIS): kill pods, AZ outage simulada.
- Restore-from-backup test mensual (Aurora PITR).

## Backups

| Recurso | Frecuencia | Retención | Verificación |
|---|---|---|---|
| Aurora | Continuous PITR | 35 días | mensual restore |
| DynamoDB | PITR continuous + on-demand semanal | 35 días + 1 año | mensual |
| S3 audit/ledger | Versionado + Object Lock | 7 años | trimestral |
| Configuración EKS | GitOps (sin "backup" — repo es la verdad) | siempre | continuo |
| Secrets Manager | versionado nativo | 1 año | trimestral |
