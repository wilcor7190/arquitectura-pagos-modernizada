# 01 — Cloud Provider: AWS

## Decisión

**AWS** como cloud primario, con estrategia evitando lock-in en la capa de aplicación. Ver [ADR-005](../../decisiones/ADR-005-cloud-provider.md).

## Razones

| Criterio | AWS | OCI | Azure |
|---|---|---|---|
| Madurez Kubernetes | EKS GA + Karpenter | OKE | AKS |
| Servicios financieros | Amplio | Bueno (DB) | Amplio |
| Presencia región local | Sí | Sí | Sí |
| Costos | Competitivo + Savings Plans | Más barato compute | Competitivo |
| Ecosistema partners | Mayor | Menor | Grande |
| Soporte ARM (Graviton) | Sí (50%+ ahorro energía) | Limitado | Sí |
| IA generativa | Bedrock (Claude, etc.) | OCI Gen AI | OpenAI |
| Equipo skill actual | Medio-Alto | Bajo | Medio |

## Estrategia anti lock-in

- Aplicaciones empaquetadas en contenedores (portables).
- IaC con Terraform (multi-cloud syntax).
- Bases de datos PostgreSQL/Redis (open standards).
- Mensajería Kafka (open).
- Observabilidad OpenTelemetry (vendor-neutral).
- Servicios "lock-in tolerable": IAM, KMS, S3 (alto valor, costo de migrar bajo).

## Cuentas AWS (multi-account landing zone)

| Cuenta | Propósito |
|---|---|
| Management | Organizations + SSO + Control Tower |
| Log Archive | CloudTrail + audit centralizados |
| Audit | Security Hub + GuardDuty agregados |
| Network | TGW + DirectConnect compartido |
| Shared Services | ECR, Artifactory, CI/CD |
| Dev | Workloads dev |
| QA / UAT | Workloads QA |
| Prod-Pagos | Carga productiva |
| Prod-Datos | Data lake, analytics |
| DR | Región secundaria (pilot light) |
