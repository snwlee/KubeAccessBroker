# ADR 0002 — Short-lived TokenRequest tokens, not long-lived secrets

**Context.** A user needs credentials to run `kubectl`. The legacy approach mounts
a non-expiring ServiceAccount token Secret; if leaked, it is valid forever and is
hard to attribute.

**Decision.** Issue tokens on demand through the `TokenRequest` API with an
`expirationSeconds` TTL and an audience. The broker hands back a kubeconfig
embedding that token; nothing long-lived is stored or distributed.

**Consequences.** Leaked tokens expire on their own; access naturally aligns with
the grant's TTL. Users re-request a kubeconfig when it expires (cheap). The token
is bound to a specific ServiceAccount, so audit attribution is unambiguous.
