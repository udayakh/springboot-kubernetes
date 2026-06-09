# Part 23 — Services

Pod IPs are unstable — they change on every restart or reschedule. A **Service** gives a stable name and virtual IP in front of a set of Pods, with built-in load balancing and DNS.

## How a Service finds its Pods

A Service selects Pods by label, then load-balances across them. The Postgres Service in [k8s/02-postgres-db.yml](../../k8s/02-postgres-db.yml):

```yaml
apiVersion: v1
kind: Service
metadata:
  name: postgres-svc
spec:
  type: ClusterIP
  selector:
    app: postgres-pod        # matches the Deployment's Pod label
  ports:
    - port: 5432
      targetPort: 5432
```

Because the Service is named `postgres-svc`, any Pod can reach the database at `postgres-svc:5432` via cluster DNS — which is exactly the value stored in the ConfigMap (`postgres_host: postgres-svc`, [Part 21](Part-21-ConfigMaps-and-Secrets.md)) and consumed by the API's `k8s` profile.

## Service types used here

| Type | Visibility | Used for |
|---|---|---|
| `ClusterIP` | in-cluster only | `postgres-svc` (DB is internal) |
| `NodePort` | exposes a port on every node | API & UI services |

### ClusterIP — internal only

`postgres-svc` is `ClusterIP`: the database must never be reachable from outside the cluster. Only the API Pod talks to it.

### NodePort — reachable from the host

The API and UI Services use `NodePort`, exposing a high port on the node that Kind maps to a host port (from [kind/kind-config.yml](../../kind/kind-config.yml)):

```yaml
# k8s/03-bookmarker-api.yml
apiVersion: v1
kind: Service
metadata:
  name: bookmarker-api-svc
spec:
  type: NodePort
  selector: { app: bookmarker-api-pod }
  ports:
    - port: 8181
      targetPort: 8181
      nodePort: 30181        # -> hostPort 18181 via kind-config
```

```yaml
# k8s/04-bookmarker-ui.yml -> nodePort 30301 -> hostPort 13001
```

The port mapping chain:

```
browser localhost:18181 ─▶ Kind hostPort 18181 ─▶ nodePort 30181 ─▶ Service 8181 ─▶ Pod 8181
```

## DNS recap

Two service names tie the whole stack together:

- `postgres-svc` → used by the API to reach the DB.
- `bookmarker-api-svc` → used by the UI's **server-side** fetch (`SERVER_SIDE_API_BASE_URL=http://bookmarker-api-svc:8181`, [Part 17](Part-17-Host-Container-Communication.md)).

## Verify

```bash
kubectl get svc
kubectl run tmp --rm -it --image=busybox -- nslookup postgres-svc
curl http://localhost:18181/api/bookmarks   # via NodePort
```

In **Lens**, the **Network → Services** view lists each Service with its type, ClusterIP, ports, and the Pods it selects — a fast way to confirm a Service is actually matching the Pods you expect.

Next: [Part 24 — Ingress](Part-24-Ingress.md).
