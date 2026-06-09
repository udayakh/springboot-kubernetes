# Part 19 — Intro to Docker, Kubernetes & Kind

The final arc deploys the whole stack to Kubernetes. This part sets up a local cluster.

## Why Kubernetes

Docker Compose is great for local dev, but production needs self-healing, scaling, rolling updates, secret management, and service discovery. Kubernetes (k8s) provides these. We'll model the stack with its core objects:

| Object | Purpose | Part |
|---|---|---|
| ConfigMap / Secret | configuration & credentials | [21](Part-21-ConfigMaps-and-Secrets.md) |
| PersistentVolume / Claim | durable DB storage | [22](Part-22-Persistent-Volumes.md) |
| Deployment | run & manage Pods | [20](Part-20-Pods-and-Deployments.md) |
| Service | stable in-cluster networking | [23](Part-23-Services.md) |
| Ingress | external HTTP routing | [24](Part-24-Ingress.md) |

## Kind — Kubernetes in Docker

[Kind](https://kind.sigs.k8s.io/) runs a real Kubernetes cluster inside Docker containers — perfect for local development and CI. No cloud account required.

## Cluster configuration

[kind/kind-config.yml](../../kind/kind-config.yml) defines a single control-plane node, labels it `ingress-ready=true` (so the Nginx Ingress can schedule there), and maps host ports into the cluster:

```yaml
nodes:
  - role: control-plane
    kubeadmConfigPatches:
      - |
        kind: InitConfiguration
        nodeRegistration:
          kubeletExtraArgs:
            node-labels: "ingress-ready=true"
    extraPortMappings:
      - { containerPort: 80,    hostPort: 80,    protocol: TCP }  # Ingress HTTP
      - { containerPort: 443,   hostPort: 443,   protocol: TCP }  # Ingress HTTPS
      - { containerPort: 30181, hostPort: 18181, protocol: TCP }  # API NodePort
      - { containerPort: 30301, hostPort: 13001, protocol: TCP }  # UI NodePort
```

These mappings are what let you reach cluster services from your browser at `localhost`.

## Create the cluster

[kind/create-cluster.sh](../../kind/create-cluster.sh) creates a cluster named `sb-k8s-series`, installs the Nginx Ingress Controller, and waits for it to be ready:

```bash
kind create cluster --name "sb-k8s-series" --config kind-config.yml
kubectl apply -f https://raw.githubusercontent.com/kubernetes/ingress-nginx/main/deploy/static/provider/kind/deploy.yaml
kubectl wait --namespace ingress-nginx \
  --for=condition=ready pod \
  --selector=app.kubernetes.io/component=controller --timeout=180s
```

Run it:

```bash
cd kind
bash create-cluster.sh
```

## Load images into the cluster

Kind nodes can't see your local Docker images automatically — load them in:

```bash
kind load docker-image udaykumar/bookmarker-api:latest --name sb-k8s-series
kind load docker-image udaykumar/bookmarker-ui-nextjs:latest --name sb-k8s-series
```

Confirm the cluster is up:

```bash
kubectl cluster-info --context kind-sb-k8s-series
kubectl get pods   # "No resources found in default namespace" — expected, nothing deployed yet
```

## Lens — a GUI for Kubernetes

Everything in this series can be done from `kubectl`, but [Lens](https://k8slens.dev/) (free) makes local development far easier. Point it at the Kind cluster and you get a live view of Pods, Deployments, ReplicaSets, Services, ConfigMaps, Secrets, and Ingresses. You can tail a Pod's logs, open a shell into a container, and inspect events — all from the UI. We'll reference Lens throughout the Kubernetes parts; install it now if you'd like to follow along visually.

## A note on Docker fundamentals

Two concepts underpin the deployment work ahead:

- **Image vs. container** — an *image* is the blueprint (like a class); a *container* is a running instance (like an object). One image → many containers.
- **Volumes** — a container's filesystem is ephemeral; delete the container and its data is gone. Docker **volumes** (and Kubernetes **PersistentVolumes**, [Part 22](Part-22-Persistent-Volumes.md)) persist data across restarts. This is why the database always uses a volume.

## Tear down

[kind/destroy-cluster.sh](../../kind/destroy-cluster.sh):

```bash
kind delete cluster --name sb-k8s-series
```

Next: [Part 20 — Pods and Deployments](Part-20-Pods-and-Deployments.md).
