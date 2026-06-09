#!/usr/bin/env bash
set -euo pipefail

CLUSTER_NAME="sb-k8s-series"

echo "Creating Kind cluster: $CLUSTER_NAME"
kind create cluster --name "$CLUSTER_NAME" --config kind-config.yml

echo "Installing Nginx Ingress Controller..."
kubectl apply -f https://raw.githubusercontent.com/kubernetes/ingress-nginx/main/deploy/static/provider/kind/deploy.yaml

echo "Waiting for Nginx Ingress to be ready..."
sleep 5
kubectl wait --namespace ingress-nginx \
  --for=condition=ready pod \
  --selector=app.kubernetes.io/component=controller \
  --timeout=180s

echo "Cluster '$CLUSTER_NAME' is ready!"
kubectl cluster-info --context "kind-$CLUSTER_NAME"
