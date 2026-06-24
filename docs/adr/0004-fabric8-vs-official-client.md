# ADR 0004 — fabric8 Kubernetes client

**Context.** Two mature Java clients exist: the official `kubernetes-client/java`
and fabric8 `kubernetes-client`.

**Decision.** Use fabric8 for its fluent builders (`new RoleBindingBuilder()...`),
first-class `TokenRequest` support, and — decisively — `KubernetesMockServer`
(`@EnableKubernetesMockClient(crud=true)`), which lets RBAC logic be unit-tested
with no real cluster.

**Consequences.** Tests and CI run anywhere without kind. The official client
tracks new Kubernetes APIs slightly faster, but nothing here needs bleeding-edge
resources, so the testing ergonomics win.
