# 03 — Infrastructure as Code (Terraform + Helm)

Ver [ADR-016](../../decisiones/ADR-016-iac-tooling.md).

## Stack

- **Terraform 1.7+** para infraestructura AWS (cuentas, VPC, EKS, Aurora, MSK).
- **Helm 3** para apps en Kubernetes (charts versionados en Artifactory).
- **Terragrunt** opcional para DRY de variables por ambiente.

## Estructura

```
infra/
├── modules/                  ← módulos reusables
│   ├── vpc/
│   ├── eks/
│   ├── aurora/
│   ├── msk/
│   └── ...
├── envs/
│   ├── dev/
│   ├── qa/
│   ├── uat/
│   └── prod/
└── global/
    ├── iam-baseline/
    ├── route53/
    └── transit-gateway/
```

## Backend remoto

- S3 (state) + DynamoDB (lock) por ambiente.
- KMS encryption.
- Versioning + Object Lock.

## Pipeline IaC

```
[PR] → terraform fmt → tflint → checkov (security) → terraform plan → review humano → apply (gated)
```

## Helm charts

- Chart genérico `microservice-base` con valores por servicio.
- Componentes incluidos: Deployment, Service, HPA, PDB, ServiceAccount, Ingress, ServiceMonitor.
- Versionados en Artifactory; ArgoCD los consume.

## Módulos clave

| Módulo | Outputs |
|---|---|
| `vpc` | id, subnets por AZ y tipo |
| `eks` | cluster name, OIDC URL para IRSA |
| `aurora` | endpoint writer/reader, ARN |
| `msk` | bootstrap brokers |
| `kms-cmk` | key ARN, alias |
| `s3-bucket` | bucket, ARN, KMS key |
| `iam-irsa` | role para SA |

## Pruebas IaC

- `terraform validate` + `tflint`.
- `checkov` para policy as code (CIS, PCI).
- Terratest para integración (mensual).

## Drift detection

- `terraform plan` programado nightly → si hay diff → alerta.
- AWS Config detecta cambios manuales → revertir.
