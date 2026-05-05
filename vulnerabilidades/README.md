# Análisis de Vulnerabilidades

Hallazgos clasificados por dominio. Cada hallazgo incluye CVSS (cuando aplique), descripción, impacto, mitigación y esfuerzo (S/M/L).

## Dominios

| Dominio | Hallazgos |
|---|---|
| [Red](./red/README.md) | 5 |
| [Identidad](./identidad/README.md) | 5 |
| [Datos](./datos/README.md) | 5 |
| [API](./api/README.md) | 5 |
| [Runtime](./runtime/README.md) | 5 |
| [Supply Chain](./supply-chain/README.md) | 5 |
| [Aplicación](./aplicacion/README.md) | 5 |
| **Total** | **35** |

Adicionalmente:
- [Threat Model STRIDE](./threat-model-stride.md)

## Severidad (resumen)

| Severidad | Cantidad |
|---|---|
| Crítica | 4 |
| Alta | 12 |
| Media | 14 |
| Baja | 5 |

## Convención

- **CVSS**: 3.1 base score cuando aplique CVE público.
- **Esfuerzo**: S (≤1 sprint), M (1-2 meses), L (>2 meses).
- **Estado**: Identificada / En remediación / Mitigada / Aceptada.
