# Diagrama 07 — Despliegue Cloud (alto nivel)

```mermaid
flowchart TB
    Internet((Internet))
    subgraph PROD["AWS - Region us-east-1 (Prod)"]
        subgraph EDGE["Edge"]
            R53[Route53]
            CF[CloudFront]
            WAF[WAF + Shield]
        end
        subgraph VPC["VPC 10.10.0.0/16"]
            subgraph PUB["Public subnets (3 AZ)"]
                ALB[ALB]
                NAT[NAT GW x3]
            end
            subgraph PRIV["Private subnets (3 AZ)"]
                EKS[EKS Cluster<br/>Karpenter]
                MSK[MSK Kafka]
            end
            subgraph DB["DB subnets (3 AZ)"]
                AURORA[(Aurora PG<br/>Multi-AZ)]
                REDIS[(ElastiCache)]
                OS[(OpenSearch)]
            end
        end
        subgraph MGD["AWS Managed"]
            APIGW[API Gateway]
            COG[Cognito]
            DDB[(DynamoDB)]
            S3[(S3 + Glacier)]
            BR[Bedrock]
        end
        TGW[Transit Gateway]
    end
    subgraph DR["AWS - Region us-west-2 (DR Pilot Light)"]
        EKS_DR[EKS DR mínimo]
        AUR_DR[(Aurora Global<br/>secondary)]
        MSK_DR[MSK DR]
        DDB_DR[(DDB Global)]
    end
    subgraph ONP["On-Prem Legacy"]
        OSB[OSB / SOAP]
        ORACLE[(Oracle)]
        DEB[Debezium]
    end
    Internet --> R53 --> CF --> WAF --> APIGW --> ALB --> EKS
    EKS --> AURORA & REDIS & OS & MSK
    EKS --> APIGW
    EKS --> DDB & S3 & BR
    EKS --> TGW --> ONP
    AURORA -. Global Replicate .-> AUR_DR
    DDB -. Global Tables .-> DDB_DR
    MSK -. MirrorMaker .-> MSK_DR
    S3 -. CRR .-> S3
```

## Notas

- Tráfico de canales: Internet → CF → WAF → API GW → ALB → EKS.
- Tráfico interno: mesh con mTLS, sin salir de la VPC.
- Tráfico legacy: TGW → DX (1Gbps) → on-prem.
- Replicación DR continua, failover automatizado por Route53 health checks.
