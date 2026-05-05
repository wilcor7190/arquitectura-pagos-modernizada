# Diagrama 11 — Threat Model STRIDE

```mermaid
flowchart TB
    subgraph Threats["Categorías STRIDE"]
        S[Spoofing<br/>OAuth2+JWT, mTLS, SPIFFE]
        T[Tampering<br/>TLS1.3, signing, WORM logs]
        R[Repudiation<br/>Audit logs inmutables, traceId]
        I[Info Disclosure<br/>KMS, Tokenización PAN, redacción]
        D[DoS<br/>Shield+WAF, rate-limit, bulkheads]
        E[Elevation<br/>PSA restricted, IRSA mínimo, NetPol]
    end

    subgraph Boundaries["Trust Boundaries"]
        B1[Internet → Edge]
        B2[Edge → VPC privada]
        B3[VPC → On-Prem legacy]
    end

    subgraph Assets["Activos"]
        A1[Transacciones]
        A2[Saldos]
        A3[Identidad/JWT]
        A4[Audit logs]
        A5[Modelos ML]
    end

    Threats --- Assets
    Boundaries --- Threats
```

## Mapeo amenaza → mitigación → ADR

| Amenaza | Mitigación | ADR |
|---|---|---|
| Spoofing API | OAuth+JWT | ADR-010 |
| Tampering eventos | Avro + hash chain ledger | ADR-008 |
| Info disclosure logs | Redacción + Object Lock | ADR-019 |
| DoS volumetric | WAF + Shield | ADR-005, ADR-010 |
| Elevation pods | PSA + IRSA | ADR-006 |
| Repudiation transacción | Idempotency + traceId | ADR-002 |

## Riesgos residuales priorizados

1. **Compromiso supply chain (Alto/Baja)** — mitigado SLSA 3 + cosign.
2. **0-day en stack core (Alto/Media)** — patching SLA + virtual patches WAF.
3. **Insider threat (Alto/Baja)** — MFA + segregación + audit.
4. **Legacy comprometido (Alto/Media)** — ACL bulkhead + circuit breaker.
