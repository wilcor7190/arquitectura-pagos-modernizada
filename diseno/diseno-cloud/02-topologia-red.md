# 02 — Topología de Red

## Estructura

- **Region primaria**: us-east-1 (o región local equivalente)
- **Region DR**: us-west-2 (pilot light)
- **VPCs**: 1 por cuenta-ambiente, CIDR /16
- **AZs**: 3 por región
- **Transit Gateway** central para inter-VPC y on-prem

## Subnetting (VPC Prod-Pagos 10.10.0.0/16)

| Subnet | CIDR | AZ | Uso |
|---|---|---|---|
| public-a | 10.10.0.0/22 | a | ALB, NAT GW |
| public-b | 10.10.4.0/22 | b | ALB, NAT GW |
| public-c | 10.10.8.0/22 | c | ALB, NAT GW |
| private-a | 10.10.16.0/20 | a | EKS nodes |
| private-b | 10.10.32.0/20 | b | EKS nodes |
| private-c | 10.10.48.0/20 | c | EKS nodes |
| db-a | 10.10.64.0/24 | a | Aurora |
| db-b | 10.10.65.0/24 | b | Aurora |
| db-c | 10.10.66.0/24 | c | Aurora |
| tgw-a/b/c | 10.10.80.0/28 | abc | TGW attachment |

## Flujos

```
Internet → Route53 → CloudFront → WAF → ALB → EKS (private)
EKS → VPC Endpoints (S3, KMS, Secrets, ECR) → no NAT egress
EKS → Aurora/MSK/Redis (DB subnets, Security Group)
EKS ↔ on-prem Legacy → TGW → Direct Connect (1Gbps + VPN backup)
DR replication: cross-region MSK MirrorMaker + Aurora Global Database
```

## Seguridad de red

| Control | Detalle |
|---|---|
| WAF | OWASP top 10 + rate limit + geo block |
| Shield Standard | Default; Advanced en prod |
| Security Groups | least-privilege, deny all outbound default |
| NACLs | Stateless en subnets sensibles |
| VPC Flow Logs | a S3 + GuardDuty |
| PrivateLink | para servicios SaaS (Datadog, etc.) |
| TLS 1.3 mínimo | en ALB y mesh interno |

## Conectividad on-prem

- **Direct Connect** 1 Gbps (primario) + VPN IPsec (failover).
- BGP para failover automático.
- ASN privado.
- Tráfico legacy SOAP cifrado en VPN aunque vaya por DX.
