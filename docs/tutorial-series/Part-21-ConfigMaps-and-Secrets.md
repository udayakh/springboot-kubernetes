# Part 21 — ConfigMaps and Secrets

Configuration shouldn't be baked into images. Kubernetes separates it into **ConfigMaps** (non-sensitive) and **Secrets** (sensitive), both in [k8s/01-config.yml](../../k8s/01-config.yml).

## ConfigMap

Non-secret values like DB host, port, and name:

```yaml
apiVersion: v1
kind: ConfigMap
metadata:
  name: bookmarker-config
data:
  postgres_host: postgres-svc
  postgres_port: "5432"
  postgres_db: appdb
```

Note `postgres_host: postgres-svc` — that's the **Service** name from [Part 23](Part-23-Services.md), which Kubernetes DNS resolves cluster-wide.

## Secret

Credentials, base64-encoded:

```yaml
apiVersion: v1
kind: Secret
metadata:
  name: bookmarker-secrets
type: Opaque
data:
  postgres_username: cG9zdGdyZXM=   # postgres
  postgres_password: cG9zdGdyZXM=   # postgres
```

> **base64 is encoding, not encryption.** Anyone with read access to the Secret can decode it. For real workloads use sealed-secrets, external secret stores (Vault, AWS/GCP secret managers), or encryption-at-rest. base64 just keeps binary-safe values in YAML.

Encode / decode:

```bash
echo -n "postgres" | base64          # -> cG9zdGdyZXM=
echo "cG9zdGdyZXM=" | base64 --decode # -> postgres
```

## Consuming them in Pods

Both the Postgres and API Deployments inject these values as environment variables via `configMapKeyRef` / `secretKeyRef`. From [k8s/02-postgres-db.yml](../../k8s/02-postgres-db.yml):

```yaml
env:
  - name: POSTGRES_USER
    valueFrom:
      secretKeyRef: { name: bookmarker-secrets, key: postgres_username }
  - name: POSTGRES_PASSWORD
    valueFrom:
      secretKeyRef: { name: bookmarker-secrets, key: postgres_password }
  - name: POSTGRES_DB
    valueFrom:
      configMapKeyRef: { name: bookmarker-config, key: postgres_db }
```

The API consumes the same objects as `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USERNAME`, `DB_PASSWORD` ([Part 20](Part-20-Pods-and-Deployments.md)), which its `k8s` profile reads in [application-k8s.properties](../../bookmarker-api/src/main/resources/application-k8s.properties).

## Why this matters

- The **same image** runs in any environment; only the ConfigMap/Secret changes.
- Rotating a password is a Secret update + Pod restart — no rebuild.
- Secrets can be RBAC-restricted separately from less-sensitive config.

## Apply

```bash
kubectl apply -f k8s/01-config.yml
kubectl get configmap bookmarker-config -o yaml
kubectl get secret bookmarker-secrets -o yaml
```

In **Lens**, ConfigMaps and Secrets live under the **Config** section. Secret values are masked by default — click the eye icon to reveal the decoded value, a quick reminder that base64 is not encryption.

Next: [Part 22 — Persistent Volumes](Part-22-Persistent-Volumes.md).
