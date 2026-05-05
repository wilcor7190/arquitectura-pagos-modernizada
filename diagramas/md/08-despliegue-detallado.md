# Diagrama 08 — Despliegue Detallado (3 AZs en Prod)

```mermaid
flowchart TB
    subgraph Region["AWS us-east-1"]
        subgraph VPC["VPC 10.10.0.0/16"]
            subgraph AZ1["AZ-a"]
                PUB1[Public 10.10.0.0/22<br/>NAT-GW + ALB-AZa]
                PRV1[Private 10.10.16.0/20<br/>EKS Nodes]
                DB1[DB 10.10.64.0/24<br/>Aurora Writer]
            end
            subgraph AZ2["AZ-b"]
                PUB2[Public 10.10.4.0/22<br/>NAT-GW + ALB-AZb]
                PRV2[Private 10.10.32.0/20<br/>EKS Nodes]
                DB2[DB 10.10.65.0/24<br/>Aurora Reader 1]
            end
            subgraph AZ3["AZ-c"]
                PUB3[Public 10.10.8.0/22<br/>NAT-GW + ALB-AZc]
                PRV3[Private 10.10.48.0/20<br/>EKS Nodes]
                DB3[DB 10.10.66.0/24<br/>Aurora Reader 2]
            end
        end
        VPCe[VPC Endpoints<br/>S3, KMS, Secrets, ECR, STS]
        TGW[Transit Gateway]
    end
    DX[Direct Connect<br/>1Gbps + VPN backup]
    OP[On-Prem Legacy<br/>OSB + Oracle]
    PRV1 & PRV2 & PRV3 --> VPCe
    PRV1 & PRV2 & PRV3 -- pod-to-pod mTLS --> PRV1
    PRV1 -- write --> DB1
    PRV2 & PRV3 -- read replicas --> DB2 & DB3
    DB1 -. sync replica .-> DB2 & DB3
    PUB1 & PUB2 & PUB3 -- ALB cross-zone --> PRV1 & PRV2 & PRV3
    PRV1 & PRV2 & PRV3 --> TGW --> DX --> OP
```

## Reglas de afinidad

- Pods con `topologySpreadConstraints` por AZ y por hostname.
- PDB mínimo 1 pod por servicio crítico durante drains.
- HPA: 60% CPU + custom metric (e.g. RPS Prom).

## Endpoints PrivateLink (sin egress a Internet)

| Servicio | Beneficio |
|---|---|
| S3 (Gateway endpoint) | Sin NAT cost para storage |
| KMS | Cifrado sin Internet |
| Secrets Manager | Secretos sin egress |
| ECR | Pull imágenes interno |
| STS | IRSA sin Internet |
| Bedrock | IA sin egress |

## Tags obligatorios (FinOps)

- `Environment` (prod/qa/dev)
- `Owner` (squad)
- `CostCenter`
- `App` (nombre microservicio)
- `Compliance` (pci/sox/none)
