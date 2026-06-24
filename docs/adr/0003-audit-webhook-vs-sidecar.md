# ADR 0003 — Audit via apiserver webhook, not a kubectl proxy/sidecar

**Context.** We need "who ran which verb on which resource, and was it allowed?"
One option is to route all access through a proxy that logs commands; another is
to consume what the apiserver already knows.

**Decision.** Use the Kubernetes **audit webhook** backend. The apiserver already
authenticates the user, authorizes the request, and emits a structured event with
the authorization decision; the broker just receives and stores it.

**Consequences.** No proxy to run or bypass — every API call is covered, including
ones that don't go through the broker. Coupling is to a stable audit schema. The
trade-off is the apiserver→broker networking wiring (see demo-guide), which an
in-cluster deployment removes.
