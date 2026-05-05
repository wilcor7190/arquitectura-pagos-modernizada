# Diagrama 02 — C4 Contenedores (Nivel 2)

```mermaid
flowchart TB
    subgraph Edge["Edge Layer"]
        CF[CloudFront CDN]
        WAF[AWS WAF + Shield]
    end

    subgraph API["API Layer"]
        APIGW[API Gateway]
        MESH[Service Mesh<br/>Istio/AppMesh]
    end

    subgraph BFF["BFF Layer"]
        BFFM[BFF Mobile<br/>NestJS]
        BFFW[BFF Web<br/>NestJS]
        BFFB[BFF B2B<br/>Spring Boot]
    end

    subgraph Core["Microservicios EKS"]
        PAY[payments-service<br/>Spring Boot]
        REC[recaudos-service<br/>Spring Boot]
        FRAUD[anti-fraud-service<br/>FastAPI]
        ACL[accounts-acl<br/>Spring Boot]
        LEDGER[ledger-service<br/>Spring Boot]
        NOTIF[notifications-service<br/>NestJS]
        AUTH[auth-service<br/>Spring Boot]
        CAT[catalog-service<br/>Spring Boot]
        SETTLE[settlement-service<br/>Spring Boot]
        RECON[reconciliation-service<br/>Spring Boot]
        COMP[compliance-service<br/>FastAPI]
        C360[customer360-service<br/>NestJS]
    end

    subgraph Async["Plataforma Asíncrona"]
        MSK[(Amazon MSK<br/>Kafka)]
        EB[EventBridge]
        SQS[(SQS + DLQ)]
        SNS[SNS Fan-out]
    end

    subgraph Data["Persistencia"]
        AURORA[(Aurora PostgreSQL<br/>Multi-AZ)]
        DDB[(DynamoDB Global)]
        REDIS[(ElastiCache Redis)]
        OS[(OpenSearch)]
        S3[(S3 + Glacier)]
    end

    subgraph Legacy["Legacy On-Prem"]
        OSB[OSB / SOAP]
        ORACLE[(Oracle 12c)]
        DEB[Debezium CDC]
    end

    CF --> WAF --> APIGW
    APIGW --> BFFM & BFFW & BFFB
    BFFM & BFFW & BFFB --> MESH
    MESH --> PAY & REC & AUTH & CAT & C360
    PAY --> FRAUD
    PAY --> ACL
    REC --> ACL
    PAY --> AURORA
    REC --> AURORA
    LEDGER --> AURORA
    FRAUD --> DDB & REDIS
    NOTIF --> DDB
    C360 --> OS & REDIS
    PAY --> MSK
    REC --> MSK
    MSK --> LEDGER & NOTIF & RECON & FRAUD
    NOTIF --> SNS --> SQS
    ACL --> OSB --> ORACLE
    DEB --> ORACLE
    DEB --> MSK
    LEDGER --> S3
    RECON --> S3
```

## Notas

- Comunicación sync interna por gRPC sobre service mesh (mTLS).
- Eventos de dominio en MSK; fan-out simple con SNS+SQS.
- CDC Debezium captura cambios de Oracle y los publica como eventos para mantener Customer360 / Fraud actualizados sin tocar al legacy.
