# Architecture

A single Spring Boot service (the control plane) talks to the Kubernetes API via
fabric8 and persists grant + audit records in PostgreSQL.

## Components

| Component | Responsibility |
|---|---|
| `AccessService` / `RbacManager` | Create/delete per-user ServiceAccount + RoleBinding |
| `TokenService` | Issue short-lived SA tokens (TokenRequest API) → kubeconfig |
| `AuditService` / `AuditWebhookController` | Receive apiserver audit events, persist them |
| `ExpiryReconciler` | `@Scheduled` revoke of expired grants |
| PostgreSQL | `grants`, `audit_events` |
| kind cluster | apiserver with an audit webhook pointed at the broker |

## Flows

```mermaid
sequenceDiagram
    actor U as User
    participant B as Broker
    participant K as kind apiserver
    participant DB as PostgreSQL
    U->>B: 1 · POST /access (user, ns, role, ttl)
    B->>K: ensure ServiceAccount + RoleBinding
    B->>DB: persist Grant(expiresAt)
    U->>B: 2 · POST /access/{id}/kubeconfig
    B->>K: TokenRequest (TTL-bounded token)
    B-->>U: kubeconfig
    U->>K: 3 · kubectl (token)
    K-->>B: audit events (webhook)
    B->>DB: persist audit_events
    Note over B,K: ExpiryReconciler deletes the RoleBinding on TTL (auto-revoke)
```

**Grant** — `POST /api/v1/access {user, namespace, role, ttlSeconds}`
→ ensure `ServiceAccount(user-<slug>)` → create `RoleBinding` to ClusterRole
(`viewer`/`editor`) → persist a `Grant` with `expiresAt`.

**Use** — `POST /api/v1/access/{id}/kubeconfig` → `TokenRequest` issues a
TTL-bounded token → returned as a kubeconfig the user runs `kubectl` with.

**Audit** — apiserver posts audit `EventList` batches to `POST /audit/webhook`
→ parsed into `audit_events` (user, verb, resource, namespace, allow/forbid)
→ queryable at `GET /api/v1/audit`.

**Revoke** — `DELETE /api/v1/access/{id}` (manual) or `ExpiryReconciler`
(automatic on TTL) deletes the RoleBinding and marks the grant revoked/expired.

## Data model

- **grants**: username, namespace, role, service_account, role_binding_name,
  expires_at, created_at, status (`active`/`revoked`/`expired`).
- **audit_events**: username, verb, resource, namespace, decision, request_time.

## Testing without a cluster

`RbacManager` is exercised against fabric8's in-memory mock API server
(`@EnableKubernetesMockClient(crud=true)`); services use Mockito; parsing/kubeconfig
logic is pure. So the whole suite — and CI — runs with **no real cluster**.
