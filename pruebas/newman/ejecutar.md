# Ejecutar la colección headless con Newman

[Newman](https://www.npmjs.com/package/newman) es el runner CLI oficial de Postman. Permite correr la colección sin abrir Postman — útil para CI/CD, smoke tests post-deploy o demos automatizadas.

## Pre-requisito

Node.js 18+ instalado. Verifica:

```powershell
node --version
npm --version
```

## Forma 1 — Correr sin instalar (npx)

Desde la raíz del repo (`arquitectura-pagos-modernizada/`):

```powershell
npx newman run pruebas/postman/payments-service.postman_collection.json `
                -e pruebas/postman/payments-service.postman_environment.json
```

Salida esperada (resumen al final):

```
┌─────────────────────────┬────────────────────┬───────────────────┐
│                         │           executed │            failed │
├─────────────────────────┼────────────────────┼───────────────────┤
│              iterations │                  1 │                 0 │
├─────────────────────────┼────────────────────┼───────────────────┤
│                requests │                 33 │                 0 │
├─────────────────────────┼────────────────────┼───────────────────┤
│            test-scripts │                 33 │                 0 │
├─────────────────────────┼────────────────────┼───────────────────┤
│              assertions │                 75 │                 0 │
├─────────────────────────┼────────────────────┼───────────────────┤
```

Tiempo total: ~15 segundos.

## Forma 2 — Instalar Newman global (más rápido en re-ejecuciones)

```powershell
npm install -g newman newman-reporter-htmlextra
```

Luego desde la raíz del repo:

```powershell
newman run pruebas/postman/payments-service.postman_collection.json `
           -e pruebas/postman/payments-service.postman_environment.json
```

## Generar reporte HTML

```powershell
newman run pruebas/postman/payments-service.postman_collection.json `
           -e pruebas/postman/payments-service.postman_environment.json `
           -r cli,htmlextra `
           --reporter-htmlextra-export pruebas/reporte.html `
           --reporter-htmlextra-title "Payments Service — Reporte de Pruebas"
```

Abre `pruebas/reporte.html` en el navegador. Vista bonita con request/response de cada caso, ideal para anexar a la entrega.

## Correr solo una carpeta

```powershell
newman run pruebas/postman/payments-service.postman_collection.json `
           -e pruebas/postman/payments-service.postman_environment.json `
           --folder "7. Demo Flow — Sustentacion (encadenado)"
```

## Correr contra un entorno distinto (dev/staging)

Usa `--env-var` para sobrescribir el `baseUrl` sin tocar el archivo de environment:

```powershell
newman run pruebas/postman/payments-service.postman_collection.json `
           -e pruebas/postman/payments-service.postman_environment.json `
           --env-var "baseUrl=https://payments-staging.banca.com"
```

## Integrar en CI (GitHub Actions)

En el pipeline `.github/workflows/ci.yml`:

```yaml
- name: API contract tests with Newman
  run: |
    npm install -g newman
    newman run pruebas/postman/payments-service.postman_collection.json \
               -e pruebas/postman/payments-service.postman_environment.json \
               --bail
```

El flag `--bail` detiene la ejecución al primer fallo (útil en CI). Newman retorna exit code != 0 si algún assertion falla, así el job de CI se marca rojo automáticamente.

## Ejemplos comunes

| Caso | Comando |
|---|---|
| Smoke test post-deploy (solo carpeta 0) | `newman run ... --folder "0. Salud y Documentacion"` |
| Demo en vivo | `newman run ... --folder "7. Demo Flow — Sustentacion (encadenado)"` |
| Sin tests, solo ver responses | `newman run ... --reporters cli --verbose` |
| Con timeout más permisivo (red lenta) | `newman run ... --timeout-request 30000` |

## Si algo falla

| Síntoma | Causa | Fix |
|---|---|---|
| `ECONNREFUSED 127.0.0.1:8080` | Servicio no está arriba | `docker compose up -d` en `caso-practico/` |
| Carpeta 4 falla en el paso 2 | Redis perdió la entrada | Corre la carpeta 4 completa (no individual) |
| Carpeta 7 paso 5 falla | El filtro `status=CREATED&size=50` no incluye la creada por timing | Aumenta `size=200` en el request del paso 5, o filtra por fecha actual |
| `Error: getaddrinfo ENOTFOUND` | DNS / VPN | Usa `127.0.0.1` en vez de `localhost` en el environment |
