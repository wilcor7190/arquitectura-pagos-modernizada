# Threat Model — STRIDE

Aplicado al flujo de pago E2E (CU-01).

## Activos protegidos

- Datos de transacción (monto, cuentas, PAN si aplica).
- Saldos del cliente.
- Identidad del cliente (JWT).
- Audit logs (integridad).
- Modelos ML (anti-fraude).

## Diagrama STRIDE

```mermaid
flowchart LR
    subgraph TZ1["Trust Boundary: Internet"]
        C[Cliente]
    end
    subgraph TZ2["Trust Boundary: AWS Edge"]
        CF[CloudFront/WAF]
        GW[API Gateway]
    end
    subgraph TZ3["Trust Boundary: VPC Privada"]
        BFF[BFF]
        PAY[Payments]
        FRAUD[Anti-Fraud]
        ACL[Accounts-ACL]
    end
    subgraph TZ4["Trust Boundary: On-Prem"]
        OSB[OSB]
        ORACLE[Oracle]
    end
    C -- "TLS 1.3 + JWT" --> CF
    CF --> GW --> BFF --> PAY
    PAY -- "gRPC + mTLS" --> FRAUD
    PAY -- "gRPC + mTLS" --> ACL
    ACL -- "SOAP + IPsec" --> OSB --> ORACLE

    classDef threat fill:#fde2e0,stroke:#b85450
```

## Análisis por categoría

### S — Spoofing
| Amenaza | Control |
|---|---|
| Cliente impersonando otro | OAuth 2.0 + JWT firmado RS256 + audience binding |
| Servicio impersonando otro | mTLS mesh + SPIFFE IDs |
| Partner suplantado | mTLS + API Key rotativa + IP allowlist |

### T — Tampering
| Amenaza | Control |
|---|---|
| Modificación de monto en tránsito | TLS 1.3 + body signing en B2B critical |
| Tampering en BD | Append-only ledger + hash chain |
| Tampering en imagen contenedor | cosign + admission verify |
| Tampering en logs auditoría | S3 Object Lock WORM 7 años |

### R — Repudiation
| Amenaza | Control |
|---|---|
| Cliente niega pago | Audit log inmutable + JWT + idempotency key + traceId |
| Operador niega cambio | CloudTrail + segregación SOX |

### I — Information Disclosure
| Amenaza | Control |
|---|---|
| Leak PAN en logs | Redacción regex + tokenización |
| Snooping interno | mTLS + KMS at rest |
| Error responses con stack | RFC 7807 sanitizado |
| Side-channel timing | tokens comparison time-constant |

### D — Denial of Service
| Amenaza | Control |
|---|---|
| Volumetric externo | Shield Advanced + WAF rate-limit |
| Application layer DoS | rate-limit por IP/JWT/cuenta |
| Resource exhaustion | bulkheads + timeouts + HPA |
| DLQ saturation | Alertas + backpressure |

### E — Elevation of Privilege
| Amenaza | Control |
|---|---|
| Pod escapa contenedor | PSA restricted, runAsNonRoot, ROFS |
| IRSA over-privileged | least-privilege policies + Access Analyzer |
| Lateral movement | NetworkPolicy default-deny |
| Privilege escalation legacy | ACL aislado + bulkhead |

## Riesgos residuales

| Riesgo | Probabilidad | Impacto | Estrategia |
|---|---|---|---|
| 0-day en librería core | Media | Alto | Patch SLA + WAF virtual patch |
| Insider threat | Baja | Alto | Segregación + audit + DLP |
| Compromiso supply chain | Baja | Alto | SLSA 3 + cosign + SBOM |
| Compromiso legacy | Media | Alto | ACL aislado + monitoring + circuit breaker |
