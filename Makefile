.PHONY: up run demo down test cluster

# 1) Create the kind cluster (with audit webhook), apply roles/namespaces, start Postgres
up: cluster
	kubectl apply -f deploy/k8s/
	docker compose up -d
	@echo "Cluster + Postgres ready. Now run the broker:  make run"

cluster:
	kind create cluster --config deploy/kind/kind-cluster.yaml

# 2) Run the broker on the host (uses ~/.kube/config; serves on :8000)
run:
	./gradlew bootRun

# 3) End-to-end demo (broker must be running): grant -> kubectl -> audit -> revoke
demo:
	./scripts/demo.sh

down:
	-kind delete cluster --name kube-access-broker
	-docker compose down

test:
	./gradlew test --console=plain
