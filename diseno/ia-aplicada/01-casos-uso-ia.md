# 01 — Casos de Uso de IA

## Predictiva

### IA-01 — Anti-Fraude (sub-segundo)
- Modelo: XGBoost servido en SageMaker endpoint.
- Input: 50+ features (cliente, comercio, hora, geo, dispositivo, histórico).
- Latencia: < 50ms p99 (fuera del path crítico cuando es asíncrono).
- Reentrenamiento: semanal con datos etiquetados.
- KPI: precision > 95%, recall > 90%, falsos positivos < 0.5%.

### IA-02 — Anomaly Detection en transacciones
- Modelo: Isolation Forest sobre features estadísticas.
- Trigger: Kafka streams.
- Output: alertas a `compliance-service`.

### IA-03 — Forecasting de carga
- Modelo: Prophet / temporal forecasting.
- Uso: pre-warm de Karpenter en horas pico predichas.
- KPI: error MAPE < 8%.

## Generativa

### IA-04 — Asistente para soporte interno (RAG)
- LLM: Amazon Bedrock + Claude Sonnet.
- Conocimiento: runbooks, ADRs, post-mortems, docs.
- Patrón: RAG con OpenSearch vector.
- KPI: precisión respuestas validadas > 85%.

### IA-05 — Generación de reports y resúmenes
- LLM: Claude Haiku (cost-optim).
- Caso: resúmenes de incidentes, tendencias para gerencia.

### IA-06 — Asistente de desarrollador (interno)
- Caso: generación de boilerplate, revisión de PRs (asistido).
- Stack: Bedrock + agente MCP con acceso a repos.

### IA-07 — Asistente para clientes (chatbot)
- Out of scope inicial; evaluación T6.
- Requiere modelo entrenado con guard rails fuertes (compliance).

## Tabla de uso por modelo

| Caso | Modelo | Frecuencia | Costo aprox./mes |
|---|---|---|---|
| IA-01 fraude | XGBoost SageMaker | 210M inferencias | $1,200 |
| IA-02 anomaly | Isolation Forest | streaming | $400 |
| IA-03 forecast | Prophet | diario | $50 |
| IA-04 asistente RAG | Claude Sonnet | 100k req/mes | $450 |
| IA-05 resúmenes | Claude Haiku | 50k req/mes | $80 |
| IA-06 dev | Claude Sonnet | 30k req/mes | $200 |
| **Total** | | | **~$2,380** |
