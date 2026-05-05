# Diagrama 01 — C4 Contexto (Nivel 1)

```mermaid
C4Context
    title Plataforma de Pagos y Recaudos - Contexto del Sistema
    Person(cliente, "Cliente Final", "Usuario banca digital")
    Person(comercio, "Comercio", "Recibe pagos P2B")
    Person(operador, "Operador Banco", "Soporte y monitoreo")
    Person(auditor, "Auditor", "Compliance y SOX")

    System(plataforma, "Plataforma de Pagos Cloud", "Procesa pagos y recaudos en tiempo real")

    System_Ext(legacy, "Core Bancario Legacy", "Java + Oracle + OSB on-prem")
    System_Ext(redes, "Redes de Pago", "Visa, Mastercard, ACH local")
    System_Ext(emisores, "Emisores Servicios Públicos", "Convenios de recaudo")
    System_Ext(idp, "IdP Corporativo", "OAuth/OIDC")
    System_Ext(fraude_ext, "Birós Fraude", "Score externo")
    System_Ext(noti, "Proveedores Notificación", "SMS, Push, Email")

    Rel(cliente, plataforma, "Pagos / consultas", "HTTPS")
    Rel(comercio, plataforma, "Cobros / settlement", "HTTPS / Webhook")
    Rel(operador, plataforma, "Monitorea, gestiona", "HTTPS")
    Rel(auditor, plataforma, "Audita logs", "HTTPS")

    Rel(plataforma, legacy, "Consulta saldos, debita cuentas", "SOAP/REST via ACL")
    Rel(plataforma, redes, "Liquida transacciones", "ISO 20022 / 8583")
    Rel(plataforma, emisores, "Notifica recaudo", "REST/SOAP")
    Rel(plataforma, idp, "Autentica usuarios", "OIDC")
    Rel(plataforma, fraude_ext, "Enriquece score", "REST")
    Rel(plataforma, noti, "Envía notificaciones", "REST/SMTP")
```

## Leyenda

- Person: actores humanos.
- System: sistema bajo diseño (azul).
- System_Ext: sistemas externos (gris).
- Flechas: dirección del flujo de información, protocolo en etiqueta.

## Notas

- La plataforma NO reemplaza el core bancario; lo orquesta vía Anti-Corruption Layer.
- Toda integración externa pasa por API Gateway con WAF/Shield.
