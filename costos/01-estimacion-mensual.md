# 01 — Estimación Mensual (USD)

Basado en [00-supuestos.md](./00-supuestos.md). Precios públicos AWS us-east-1 (referencia 2026).

## Desglose por servicio (Prod)

| Servicio | Configuración | USD/mes |
|---|---|---|
| EKS Control Plane | 1 cluster | $73 |
| EC2 EKS workers (system+general OD) | 11× m6g/m7g.xlarge SP 1y | $2,400 |
| EC2 EKS workers (spot) | ~10× mix Spot | $750 |
| EC2 EKS workers (memory) | 2× r6g.xlarge | $390 |
| Aurora PostgreSQL | r6g.2xlarge writer + 2× r6g.xlarge readers (RI 3y) | $3,100 |
| Aurora storage + I/O | 4 TB | $850 |
| Aurora Global DB (DR) | secondary | $1,400 |
| Amazon MSK | 3× kafka.m5.large + 1 TB storage | $720 |
| MSK MirrorMaker → DR | cross-region | $200 |
| DynamoDB | On-Demand 200M req, 200 GB | $380 |
| DynamoDB Global Tables | replicación | $280 |
| ElastiCache Redis | 3 shards × 2 réplicas r6g.large | $720 |
| OpenSearch | 3 master + 6 data + 2 warm | $2,100 |
| S3 Standard | 5 TB | $115 |
| S3 IA / Glacier IR | 20 TB | $130 |
| S3 Glacier Deep Archive | 50 TB | $50 |
| API Gateway HTTP | 210M req | $210 |
| CloudFront | 8 TB egress + req | $720 |
| WAF + Shield Advanced | reglas + protect | $3,200 |
| ALB | 3 ALBs + LCU | $260 |
| NAT Gateway | 3 AZs + tráfico | $280 |
| VPC Endpoints | 8 endpoints | $120 |
| Transit Gateway + DX | DX 1Gbps + TGW | $1,400 |
| Route53 | 2 hosted zones + queries | $40 |
| Cognito | 100k MAU | $275 |
| Secrets Manager | 80 secrets | $35 |
| KMS | 60 keys + ops | $90 |
| CloudTrail | logs + insights | $120 |
| GuardDuty | tráfico monitoreo | $300 |
| Security Hub + Inspector | findings | $250 |
| Config + Macie | reglas + scan PII | $200 |
| CloudWatch logs/metrics | 600 GB ingest + custom metrics | $620 |
| AWS X-Ray | 100M traces | $150 |
| AMP (Prometheus) + AMG (Grafana) | managed | $250 |
| Bedrock (Claude Sonnet) | 50M tokens in / 10M out | $450 |
| Lambda (proyecciones, automatizaciones) | 5M invocations | $40 |
| EFS / EBS gp3 | shared 200 GB + node disks | $180 |
| **SUBTOTAL Prod (us-east-1)** | | **~$22,800** |

## Ambientes Dev/QA/UAT

| Ambiente | % de Prod | USD/mes |
|---|---|---|
| Dev | 10% | $2,300 |
| QA | 20% | $4,600 |
| UAT (preprod) | 35% | $8,000 |

## DR (us-west-2 pilot light)

| Concepto | USD/mes |
|---|---|
| EKS DR (mínimo + Karpenter idle) | $1,200 |
| Aurora secondary | (incluida arriba) |
| MSK DR | (incluido arriba) |
| Otros (S3 CRR, ECR replication) | $400 |
| **Subtotal DR adicional** | **~$1,600** |

## Compartido (Shared Services + Network + Logs Archive)

| Concepto | USD/mes |
|---|---|
| ECR storage + replication | $80 |
| Artifactory / GitLab runners EC2 | $850 |
| Centralized logs (S3 Object Lock 7y) | $400 |
| Audit account (Security Hub agreg.) | $300 |
| **Subtotal Shared** | **~$1,630** |

## TOTAL MENSUAL

| Bloque | USD/mes |
|---|---|
| Prod | $22,800 |
| Dev | $2,300 |
| QA | $4,600 |
| UAT | $8,000 |
| DR adicional | $1,600 |
| Shared | $1,630 |
| Buffer (10%) | $4,100 |
| **TOTAL** | **~$45,000/mes** (escenario base) |

## Escenario alto (1500 TPS pico, +50% data)

| Bloque | USD/mes |
|---|---|
| **TOTAL escalado** | **~$78,000–$95,000/mes** |

## Costo por transacción

- 210M tx/mes ÷ $45,000 = **$0.00021/tx** (base)
- 210M tx/mes ÷ $78,000 = **$0.00037/tx** (alto)
- Objetivo: < $0.0008 ✓
