#!/usr/bin/env bash
# End-to-end demo: grant -> short-lived kubeconfig -> kubectl (allow/deny) ->
# audit trail -> revoke. Requires: kind cluster up (make up) and broker running
# (make run). kubectl + python3 on PATH.
set -euo pipefail
BASE="${BROKER_URL:-http://localhost:8000}"

json() { python -c 'import sys,json;print(json.load(sys.stdin)["'"$1"'"])'; }

echo "1) grant alice 'viewer' in demo-team-a (TTL 300s)"
GID=$(curl -fsS -X POST "$BASE/api/v1/access" -H 'Content-Type: application/json' \
  -d '{"user":"alice","namespace":"demo-team-a","role":"viewer","ttlSeconds":300}' | json id)
echo "   grant id=$GID"

echo "2) issue short-lived kubeconfig"
curl -fsS -X POST "$BASE/api/v1/access/$GID/kubeconfig" \
  | python -c 'import sys,json;open("alice.kubeconfig","w").write(json.load(sys.stdin)["kubeconfig"])'

echo "3) ALLOWED: get pods in demo-team-a"
KUBECONFIG=alice.kubeconfig kubectl get pods -n demo-team-a || true
echo "4) DENIED: delete a pod (viewer is read-only)"
KUBECONFIG=alice.kubeconfig kubectl delete pod dummy -n demo-team-a || true
echo "5) DENIED: get pods in another namespace"
KUBECONFIG=alice.kubeconfig kubectl get pods -n demo-team-b || true

echo "6) audit trail (allow + forbid recorded per user)"
sleep 6   # let the apiserver flush the audit webhook batch
curl -fsS "$BASE/api/v1/audit?limit=20" | python -m json.tool

echo "7) revoke the grant"
curl -fsS -X DELETE "$BASE/api/v1/access/$GID"
echo "   revoked — the binding is gone; the token now resolves to no access:"
KUBECONFIG=alice.kubeconfig kubectl get pods -n demo-team-a || true

rm -f alice.kubeconfig
