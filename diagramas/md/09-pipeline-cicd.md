# Diagrama 09 — Pipeline CI/CD

```mermaid
flowchart LR
    DEV[Developer] -->|git push| GL[GitLab Repo]
    GL --> CI{GitLab CI}
    CI --> B1[Build & Unit Tests]
    B1 --> B2[SAST / Semgrep / SonarQube]
    B2 --> B3[SCA / Snyk / OWASP DC]
    B3 --> B4[Build Container multi-arch]
    B4 --> B5[Trivy + ECR scan]
    B5 --> B6[Cosign sign + KMS]
    B6 --> B7[SBOM Syft]
    B7 --> B8[Push to ECR]
    B8 --> B9[Integration & Contract tests]
    B9 --> GP[GitOps repo PR]
    GP --> ARG[ArgoCD]
    ARG -->|auto-sync| DEVENV[Dev EKS]
    DEVENV --> SMK[Smoke tests]
    SMK --> ARGQA[ArgoCD QA]
    ARGQA --> QAENV[QA EKS]
    QAENV --> E2E[E2E + Perf tests]
    E2E --> APP1{Approval}
    APP1 -->|tech lead| ARGUAT[ArgoCD UAT]
    ARGUAT --> UATENV[UAT EKS]
    UATENV --> BUS[Business UAT]
    BUS --> APP2{Approval segregado}
    APP2 -->|release manager| ARGPROD[ArgoCD Prod]
    ARGPROD --> CAN[Argo Rollouts<br/>Canary 10/30/50/100]
    CAN --> METR[Análisis métricas RED]
    METR -->|OK| PROD[Prod stable]
    METR -.fail.-> RB[Auto-rollback]
```

## Tiempos típicos

| Etapa | Duración |
|---|---|
| CI (build + tests + scan) | 8-12 min |
| Deploy Dev | 2-3 min |
| E2E QA | 15 min |
| UAT business | variable (1-3 días) |
| Canary Prod (full) | 30-45 min |

## Métricas DORA esperadas

- Lead time commit→prod: < 1 día.
- Frecuencia: diaria por servicio.
- CFR: < 5%.
- MTTR: < 30 min (rollback < 5 min).
