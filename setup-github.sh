#!/usr/bin/env bash
# ============================================================
# setup-github.sh
# Inicializa el repositorio Git, crea el primer commit y deja
# instrucciones manuales para publicar en github.com/wilcor7190.
# ============================================================
set -euo pipefail

REPO_NAME="arquitectura-pagos-modernizada"
GH_USER="wilcor7190"
DEFAULT_BRANCH="main"
AUTHOR_NAME="William Fernando Corredor Avendano"
AUTHOR_EMAIL="wilcor7190@gmail.com"

green() { printf "\033[1;32m%s\033[0m\n" "$1"; }
blue()  { printf "\033[1;34m%s\033[0m\n" "$1"; }
red()   { printf "\033[1;31m%s\033[0m\n" "$1"; }

# ------------------------------------------------------------
# 0. Pre-checks
# ------------------------------------------------------------
command -v git >/dev/null 2>&1 || { red "Falta 'git'. Instalalo y reintenta."; exit 1; }

if [ -d ".git" ]; then
  blue "Repositorio Git ya inicializado. Saltando 'git init'."
else
  green "[1/4] Inicializando Git..."
  git init -b "$DEFAULT_BRANCH"
fi

# ------------------------------------------------------------
# 1. Configuracion local de autor (no global)
# ------------------------------------------------------------
git config user.name  "$AUTHOR_NAME"
git config user.email "$AUTHOR_EMAIL"

# ------------------------------------------------------------
# 2. Stage + commit
# ------------------------------------------------------------
green "[2/4] Agregando archivos al stage..."
git add .

if git diff --cached --quiet; then
  blue "Nada para commitear (working tree limpio)."
else
  green "[3/4] Creando primer commit..."
  git commit -m "$(cat <<'EOF'
feat: arquitectura completa de modernizacion plataforma de pagos + POC funcional

Diseno completo (Fase A):
- 20 ADRs en formato MADR (incluye ADR-020 hexagonal pragmatica)
- 13 diagramas duales (Mermaid + draw.io editable): C4, secuencia, estados,
  despliegue, pipeline, observabilidad, STRIDE, Strangler Fig, radar WA
- 35 hallazgos de seguridad clasificados (4 criticos, 14 altos, 13 medios, 4 bajos)
  en 7 dominios + threat model STRIDE
- Scorecard AWS Well-Architected 4.0/5 sobre los 6 pilares
- Estimacion de costos con supuestos explicitos: $45-78k/mes, TCO 3 anios -67%
- Roadmap Strangler Fig 24 meses en 3 olas (8% -> 25-40% -> 100% TPS)

POC payments-service (Fase B):
- Spring Boot 3.3 + Java 17 LTS + PostgreSQL 16 + Kafka + Redis
- Hexagonal pragmatica (ADR-020): dominio puro verificado (0 imports framework)
- Patrones: Outbox, Idempotencia SHA-256, RFC 7807 Problem Details
- 84/84 tests passing: 75 unitarios + 9 integracion con Testcontainers reales
- 3 bugs reales corregidos durante validacion (Docker pipe Windows, JPQL nullable
  Hibernate 6, configuracion Testcontainers)
- Swagger UI ejecutable, Docker Compose listo, pipeline CI/CD GitHub Actions

Documentacion comercial:
- README.md narrativo con scorecard, costos, roadmap y POC
- ARQUITECTURA.md como showroom tecnico con 18 secciones y diagramas embebidos
- 5 audiencias documentadas (CTO, arquitecto, tech lead, SRE, CISO)

Autor: William Fernando Corredor Avendano <wilcor7190@gmail.com>
EOF
)"
fi

# ------------------------------------------------------------
# 3. Instrucciones manuales para publicar
# ------------------------------------------------------------
green "[4/4] Repositorio local listo."
echo ""
blue "============================================================"
blue " Pasos manuales para publicar en GitHub"
blue "============================================================"
cat <<EOF

1) Crear el repositorio en GitHub (privado o publico, tu eliges):

   Via gh CLI (rapido):
     gh repo create $GH_USER/$REPO_NAME --public --source=. --remote=origin --push

   O manualmente en: https://github.com/new
     - Owner: $GH_USER
     - Repository name: $REPO_NAME
     - Description: "Modernizacion plataforma de pagos: 20 ADRs + 13 diagramas + POC 84 tests"
     - NO inicializar con README/.gitignore/LICENSE (ya estan en este repo)
     - Crear

2) Si creaste manualmente, conectar y empujar:

     git remote add origin https://github.com/$GH_USER/$REPO_NAME.git
     git push -u origin $DEFAULT_BRANCH

3) Configurar topics (recomendado, mejora discoverability):

     gh repo edit $GH_USER/$REPO_NAME --add-topic architecture
     gh repo edit $GH_USER/$REPO_NAME --add-topic aws
     gh repo edit $GH_USER/$REPO_NAME --add-topic microservices
     gh repo edit $GH_USER/$REPO_NAME --add-topic well-architected
     gh repo edit $GH_USER/$REPO_NAME --add-topic fintech
     gh repo edit $GH_USER/$REPO_NAME --add-topic payments
     gh repo edit $GH_USER/$REPO_NAME --add-topic cloud-native
     gh repo edit $GH_USER/$REPO_NAME --add-topic kubernetes
     gh repo edit $GH_USER/$REPO_NAME --add-topic event-driven
     gh repo edit $GH_USER/$REPO_NAME --add-topic tech-lead
     gh repo edit $GH_USER/$REPO_NAME --add-topic hexagonal
     gh repo edit $GH_USER/$REPO_NAME --add-topic spring-boot
     gh repo edit $GH_USER/$REPO_NAME --add-topic java

   O en la UI: Settings -> General -> Topics

4) Verificar que GitHub renderiza Mermaid correctamente:
     https://github.com/$GH_USER/$REPO_NAME (los diagramas en README y
     ARQUITECTURA.md deben verse como SVG, no como bloque de codigo).

5) Opcional: habilitar Pages para servir docs:
     Settings -> Pages -> Deploy from branch -> $DEFAULT_BRANCH / docs

EOF

green "Listo."
