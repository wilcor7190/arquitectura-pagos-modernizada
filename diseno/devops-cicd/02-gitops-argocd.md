# 02 — GitOps con ArgoCD

## Estructura de repos

```
org/
├── microservices/
│   ├── payments-service/        ← código aplicación
│   ├── recaudos-service/
│   └── ...
├── platform-config/             ← Helm charts compartidos
└── gitops-config/               ← fuente de verdad cluster state
    ├── apps/
    │   ├── dev/
    │   ├── qa/
    │   ├── uat/
    │   └── prod/
    └── argocd/
```

## Flujo

1. Pipeline CI sube imagen a ECR.
2. CI hace PR a `gitops-config` con nuevo tag.
3. PR auto-aprobado para Dev, manual para QA/UAT/Prod.
4. ArgoCD detecta merge → sync.
5. ArgoCD reporta estado (healthy/degraded) → Slack + Grafana.

## Patrones

- **App-of-Apps**: ArgoCD apps que crean apps (escalable).
- **ApplicationSet**: generar apps por entorno.
- **Sync waves**: orden de despliegue (CRDs primero, luego workloads).
- **Auto-sync** en Dev/QA, manual en UAT/Prod.

## Beneficios

- Estado del cluster declarativo en Git (auditable).
- Drift detection y auto-correction (opcional).
- Rollback = git revert.
- Compliance: SOX, segregación de funciones.

## Multi-tenancy / Seguridad

- ArgoCD por equipo opcional, o RBAC por proyecto.
- Notification controller → Slack/PagerDuty.
- Image updater desactivado en Prod (sólo Dev).
