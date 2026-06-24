# kube-access-broker

> A Spring Boot control plane that issues **per-user Kubernetes RBAC**, brokers
> **short-lived ServiceAccount tokens** (TokenRequest API), and tracks every
> `kubectl` action via an **audit webhook** — runs locally on `kind`, no cloud.

Shared kubeconfigs and long-lived tokens make "who did what" unanswerable.
`kube-access-broker` gives each user their own ServiceAccount with a least-privilege
RoleBinding, hands out a token that **expires**, and records their `kubectl`
activity for audit — then revokes access automatically when the grant expires.

## From a cloud (EKS) pattern to a K8s-native one

This generalizes a real pattern — per-user cloud access control with central
auditing — into pure Kubernetes mechanisms, so it runs anywhere with **no cloud
account**:

| Cloud (EKS) mechanism | This project (K8s-native) |
|---|---|
| Register/remove a user's IAM ARN in a Trust Policy | Create/delete a per-user `RoleBinding` |
| IAM Roles Anywhere (X.509 → STS short-lived creds) | `TokenRequest` API short-lived SA token (TTL + audience) |
| AssumeRole session = individual identity | ServiceAccount + user-scoped RoleBinding |
| Log `kubectl` per user | Kubernetes **Audit webhook** backend |
| Collect cloud accounts/permissions | List/reconcile RBAC via fabric8 |

## Highlights

- **Per-user least privilege** — no shared accounts; each user gets a dedicated
  ServiceAccount + RoleBinding to a predefined ClusterRole (`viewer`/`editor`).
- **Short-lived credentials** — TTL-bounded tokens via the TokenRequest API,
  returned as a ready-to-use kubeconfig (the K8s equivalent of STS).
- **Full auditability** — an audit webhook backend records who ran which verb on
  which resource, queryable per user.
- **Auto-revocation** — a scheduler removes the RoleBinding when the grant expires.

## Architecture

```mermaid
flowchart LR
    U["User"] -->|"1 · grant (REST)"| B["kube-access-broker<br/>(Spring Boot + fabric8)"]
    B -->|"SA + RoleBinding"| K["kind apiserver"]
    B -->|"2 · TokenRequest"| K
    B -->|"kubeconfig (short-lived token)"| U
    U -->|"3 · kubectl (token)"| K
    K -->|"audit events (webhook)"| B
    B --> DB[("PostgreSQL<br/>grants · audit_events")]
    B -->|"4 · revoke / auto-expire"| K
```

**Key design decisions** (ADRs in [`docs/adr/`](docs/adr)):

- **K8s-native instead of real AWS** — runs locally with zero cost; the mechanics
  (individual identity, short-lived creds, central audit) are identical ([0001](docs/adr/0001-why-k8s-native-over-aws.md)).
- **Short-lived TokenRequest tokens, not long-lived Secrets** — leaked tokens
  expire on their own; audit attribution is unambiguous ([0002](docs/adr/0002-tokenrequest-vs-long-lived-token.md)).
- **Audit via apiserver webhook, not a proxy/sidecar** — every API call is
  covered, nothing to bypass ([0003](docs/adr/0003-audit-webhook-vs-sidecar.md)).
- **fabric8 client** — fluent builders + a mock API server so RBAC logic is
  unit-tested with no real cluster ([0004](docs/adr/0004-fabric8-vs-official-client.md)).

More: [`docs/architecture.md`](docs/architecture.md).

## Quick start (local, no cloud)

Requires Docker, kind, kubectl, JDK 21.

```bash
make up      # kind cluster (audit webhook) + postgres + broker
make demo    # grant -> kubectl (allow/deny) -> audit -> revoke
make down
```

## Out of scope

Real AWS (IAM/STS/Roles Anywhere) — see `docs/adr/0001`; real OIDC IdP;
multi-cluster / HA; production secret management; a SPA frontend. This is a
focused, local demo of the access-control mechanics.

## License

MIT — see [LICENSE](LICENSE).
