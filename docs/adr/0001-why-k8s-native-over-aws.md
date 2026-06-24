# ADR 0001 — K8s-native mechanisms instead of real AWS

**Context.** The pattern being demonstrated is per-user cloud access control with
central auditing (e.g. EKS via IAM AssumeRole / Roles Anywhere). Requiring a real
AWS account makes the project impossible to run or review for free.

**Decision.** Reproduce the same guarantees with pure Kubernetes mechanisms:
per-user `RoleBinding` (instead of IAM Trust Policy entries), `TokenRequest`
short-lived tokens (instead of STS), and an audit webhook (instead of cloud audit
logs). The README maps each cloud concept to its K8s-native equivalent.

**Consequences.** Runs locally on kind with zero cost and is fully testable via the
fabric8 mock server. The IAM/STS specifics are out of scope; the *mechanics*
(individual identity, short-lived creds, central audit, auto-revocation) are
identical and transfer back to the cloud design.
