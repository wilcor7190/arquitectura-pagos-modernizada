# 01 — Pipeline CI/CD

Ver [ADR-015](../../decisiones/ADR-015-cicd-tooling.md).

## Stack

- **CI**: GitLab CI (auto-hosted en EKS) — runners EC2 + Kubernetes executor.
- **CD**: ArgoCD (GitOps) sobre EKS Prod/QA/Dev.
- **Registro de artefactos**: ECR (imágenes) + Artifactory (Helm charts, libs).
- **Secrets**: AWS Secrets Manager + External Secrets Operator.

## Etapas (microservicios)

```
[git push]
    │
    ▼
[CI Pipeline]
    ├─ build (Maven/Gradle/npm)
    ├─ unit tests + coverage > 80%
    ├─ SAST (SonarQube + Semgrep)
    ├─ SCA (OWASP DC + Snyk)
    ├─ build container (multi-arch amd64/arm64)
    ├─ container scan (Trivy + ECR scan)
    ├─ sign image (cosign + KMS)
    ├─ generate SBOM (Syft)
    ├─ push to ECR
    ├─ integration tests (testcontainers)
    └─ contract tests (Pact)
    │
    ▼
[GitOps repo update]
    │ commit Helm values con nueva tag
    ▼
[ArgoCD detecta change]
    │
    ▼
[CD: deploy a Dev]
    │ smoke tests
    ▼
[CD: deploy a QA] ──► tests E2E + perf
    │
    ▼
[Approval (manual gate)]
    │
    ▼
[CD: deploy a UAT] ──► UAT business
    │
    ▼
[Approval segregado (productivo)]
    │
    ▼
[CD: canary Prod 10% → 50% → 100%]
    │ Argo Rollouts + métricas RED auto-promote
    ▼
[Stable Prod]
```

## Calidad gates

| Gate | Umbral | Bloqueante |
|---|---|---|
| Coverage unitario | ≥ 80% | sí |
| SAST high/critical | 0 | sí |
| SCA critical | 0 | sí |
| Container scan critical | 0 | sí |
| SBOM presente | sí | sí |
| Image firmada | sí | sí |
| Contract tests | 100% pass | sí |
| Performance regression | p99 < +5% | sí |

## DORA targets

| Métrica | Objetivo |
|---|---|
| Deployment frequency | Diaria por servicio |
| Lead time for changes | < 1 día |
| Change failure rate | < 5% |
| MTTR | < 30 min |

## Roles y segregación

- **Dev**: PR, code review, push a feature.
- **Tech Lead**: aprobación de PR + de release a UAT.
- **Release Manager**: aprobación de Prod (segregación SOX).
- **SRE**: rollback, observabilidad.
- **Security**: revisar findings, gates de seguridad.
