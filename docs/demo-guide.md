# Demo guide

Prerequisites: Docker, kind, kubectl, JDK 21.

```bash
make up      # kind cluster (audit webhook) + ClusterRoles/namespaces + Postgres
make run     # broker on the host at :8000 (uses ~/.kube/config)  [separate shell]
make demo    # grant -> kubeconfig -> kubectl allow/deny -> audit -> revoke
make down
```

Expected `make demo` output: `get pods` succeeds; `delete pod` and the other
namespace are **Forbidden**; the audit query lists those attempts (allow + forbid);
after revoke, access is gone.

## Networking note (the one fiddly bit)

The apiserver runs inside the kind container and must reach the broker on the host.
`deploy/kind/audit/webhook.yaml` uses `http://host.docker.internal:8000/audit/webhook`,
which works on Docker Desktop (macOS/Windows). On Linux, either run kind with
`--add-host=host.docker.internal:host-gateway` semantics or deploy the broker
**in-cluster** (a Deployment + Service) and point the webhook at the Service DNS —
that path removes the host dependency entirely and is the recommended production shape.

## Why TLS is skipped here

The generated kubeconfig sets `insecure-skip-tls-verify: true` and the audit
webhook uses `http` for local-demo simplicity. A real deployment would use the
cluster CA and HTTPS for both. See `docs/adr/0002`.
