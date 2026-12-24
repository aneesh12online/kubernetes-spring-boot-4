#!/usr/bin/env bash
# Creates the kind cluster and deploys ShopKube. Run "mvn verify" first.
set -euo pipefail
cd "$(dirname "$0")/.."

kind get clusters | grep -qx shopkube || kind create cluster --config infra/kind.yaml

for app in catalog orders report lab ops; do
  docker build -q --build-arg APP="shopkube-$app" -t "shopkube-$app:1.0.0" .
  kind load docker-image "shopkube-$app:1.0.0" --name shopkube
done

kubectl apply -f k8s/00-namespace.yaml
kubectl apply -f k8s/10-postgres.yaml -f k8s/20-catalog.yaml
kubectl -n shopkube rollout status statefulset/postgres --timeout=3m
kubectl apply -f k8s/30-orders-migrate.yaml
kubectl -n shopkube wait --for=condition=complete job/orders-migrate-1-0-0 --timeout=3m
kubectl apply -f k8s/40-orders.yaml
kubectl -n shopkube rollout status deployment/orders --timeout=3m
kubectl -n shopkube get pods
