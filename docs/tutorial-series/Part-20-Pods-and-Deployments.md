# Part 20 — Pods and Deployments

A **Pod** is the smallest deployable unit — one or more containers sharing a network and storage. You rarely create Pods directly; instead a **Deployment** manages them, handling replicas, rolling updates, and self-healing.

## From imperative commands to manifests

You can create resources two ways. **Imperatively**, from the command line — handy for exploring:

```bash
# run a one-off Pod
kubectl run bookmarker-api --image=udaykumar/bookmarker-api --port=8181

kubectl get pods                       # list pods
kubectl get all                        # pods + deployments + replicasets + services
kubectl logs -f bookmarker-api         # tail logs
kubectl exec -it bookmarker-api -- sh  # shell into the container
kubectl describe pod bookmarker-api    # full details/events
kubectl delete pod bookmarker-api
```

In practice you commit **declarative** YAML manifests instead. A useful trick is to let `kubectl` generate the starting YAML for you with a client-side dry run:

```bash
kubectl create deployment bookmarker-api --image=udaykumar/bookmarker-api \
  --dry-run=client -o yaml > deployment.yml
```

Then trim the generated noise (status, timestamps, nulls), tweak labels, and apply it:

```bash
kubectl apply -f deployment.yml    # create/update
kubectl delete -f deployment.yml   # remove everything in the file
```

> You rarely manage bare Pods directly. A **Deployment** owns a **ReplicaSet**, which keeps the desired number of Pods alive (self-healing) and tracks rollout history so you can roll back. That's the layer the manifests below define.

## The Postgres Deployment

[k8s/02-postgres-db.yml](../../k8s/02-postgres-db.yml) contains the database Deployment (storage and Service are covered in Parts [22](Part-22-Persistent-Volumes.md) and [23](Part-23-Services.md)). The core:

```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: postgres-deployment
spec:
  replicas: 1
  selector:
    matchLabels:
      app: postgres-pod
  template:
    metadata:
      labels:
        app: postgres-pod
    spec:
      containers:
        - name: postgres
          image: postgres:16-alpine
          ports:
            - containerPort: 5432
          env:
            - name: POSTGRES_USER
              valueFrom:
                secretKeyRef: { name: bookmarker-secrets, key: postgres_username }
            # POSTGRES_PASSWORD from Secret, POSTGRES_DB from ConfigMap...
```

The `selector.matchLabels` must match the Pod template's `labels` — that's how the Deployment knows which Pods it owns.

## The API Deployment

The API Deployment (`k8s/03-bookmarker-api.yml`) runs the image from [Part 07](Part-07-Dockerizing-SpringBoot.md) with the `k8s` profile, drawing DB config from the ConfigMap/Secret:

```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: bookmarker-api-deployment
spec:
  replicas: 1
  selector:
    matchLabels: { app: bookmarker-api-pod }
  template:
    metadata:
      labels: { app: bookmarker-api-pod }
    spec:
      containers:
        - name: bookmarker-api
          image: udaykumar/bookmarker-api:latest
          imagePullPolicy: IfNotPresent
          ports:
            - containerPort: 8181
          env:
            - name: SPRING_PROFILES_ACTIVE
              value: k8s
            - name: DB_HOST
              valueFrom: { configMapKeyRef: { name: bookmarker-config, key: postgres_host } }
            - name: DB_PORT
              valueFrom: { configMapKeyRef: { name: bookmarker-config, key: postgres_port } }
            - name: DB_NAME
              valueFrom: { configMapKeyRef: { name: bookmarker-config, key: postgres_db } }
            - name: DB_USERNAME
              valueFrom: { secretKeyRef: { name: bookmarker-secrets, key: postgres_username } }
            - name: DB_PASSWORD
              valueFrom: { secretKeyRef: { name: bookmarker-secrets, key: postgres_password } }
          readinessProbe:
            httpGet: { path: /actuator/health, port: 8181 }
            initialDelaySeconds: 20
          livenessProbe:
            httpGet: { path: /actuator/health, port: 8181 }
            initialDelaySeconds: 30
```

The `k8s` profile in [application-k8s.properties](../../bookmarker-api/src/main/resources/application-k8s.properties) reads exactly those `DB_*` env vars:

```properties
spring.datasource.url=jdbc:postgresql://${DB_HOST:postgres-svc}:${DB_PORT:5432}/${DB_NAME:appdb}
spring.datasource.username=${DB_USERNAME:postgres}
spring.datasource.password=${DB_PASSWORD:postgres}
```

The Actuator health endpoint (exposed in [application.properties](../../bookmarker-api/src/main/resources/application.properties)) powers the readiness/liveness probes so Kubernetes only routes traffic to healthy Pods and restarts stuck ones.

## The UI Deployment

The UI Deployment (`k8s/04-bookmarker-ui.yml`) runs the Next.js image with the host/container API URLs from [Part 17](Part-17-Host-Container-Communication.md):

```yaml
          env:
            - name: SERVER_SIDE_API_BASE_URL
              value: http://bookmarker-api-svc:8181
            - name: NEXT_PUBLIC_API_BASE_URL
              value: http://localhost/bookmarker-api
            - name: PORT
              value: "3001"
```

## Useful commands

```bash
kubectl apply -f k8s/02-postgres-db.yml
kubectl get pods
kubectl describe pod <pod-name>
kubectl logs -f deploy/bookmarker-api-deployment
kubectl scale deploy/bookmarker-api-deployment --replicas=2   # scale up/down
kubectl rollout history deploy/bookmarker-api-deployment      # revisions
kubectl rollout undo deploy/bookmarker-api-deployment         # roll back
```

Scaling is also just an edit: change `replicas:` in the manifest and re-`apply` — Kubernetes reconciles the running count to match. In **Lens** ([Part 19](Part-19-Intro-Docker-Kubernetes-Kind.md)) you can watch the Pods appear/disappear, read their logs, and shell in without typing any of these commands.

Next: [Part 21 — ConfigMaps and Secrets](Part-21-ConfigMaps-and-Secrets.md).
