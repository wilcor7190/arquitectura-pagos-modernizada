# 04 — Gobernanza IA

## Principios

| # | Principio |
|---|---|
| 1 | Privacy by design (no PII a LLM externo si se evita) |
| 2 | Human-in-the-loop para decisiones con impacto financiero |
| 3 | Auditoría inmutable de prompts y respuestas |
| 4 | Bias monitoring en modelos predictivos |
| 5 | Explicabilidad (SHAP en fraude, fuentes citadas en RAG) |
| 6 | Reproducibilidad (versionado modelo + datos + prompts) |
| 7 | Cost control (budgets por tenant/equipo) |

## Comité de IA

- Frecuencia: mensual.
- Compone: arquitecto IA, riesgo, compliance, legal, líder producto.
- Mandato: aprobar nuevos casos de uso, revisar drift, vetar usos inseguros.

## Catálogo de modelos

| Modelo | Versión | Owner | Última eval | Drift status |
|---|---|---|---|---|
| fraud-xgb | v3.2 | Squad Fraude | 2026-04-15 | OK |
| anomaly-iforest | v1.5 | Squad Datos | 2026-04-01 | OK |
| forecast-prophet | v2.0 | Plataforma | 2026-03-20 | OK |

## MLOps

| Stage | Herramienta |
|---|---|
| Tracking experimentos | MLflow |
| Feature store | Feast (sobre Redis + S3) |
| Training pipeline | SageMaker Pipelines |
| Model registry | SageMaker Model Registry |
| Serving | SageMaker endpoints (online) + Batch Transform |
| Monitoring | SageMaker Model Monitor + custom Prom |

## Compliance específico IA

- **Sesgo**: testing por categorías protegidas (edad, género, geo) en modelos de decisión.
- **Trazabilidad**: cada decisión automatizada (fraude reject) almacena features y versión modelo.
- **Derecho a explicación**: SHAP values disponibles si cliente lo solicita.
- **Right to be forgotten**: features se purgan respetando regulación.

## Prevención de prompt injection

| Capa | Control |
|---|---|
| Input | sanitización + bloqueo patrones conocidos |
| Modelo | system prompt robusto + Bedrock Guardrails |
| Tools (MCP) | allowlist + permisos mínimos |
| Output | filtrado PII/PCI antes de retornar |
| Auditoría | log completo en S3 Object Lock |
