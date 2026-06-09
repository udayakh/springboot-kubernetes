# Part 22 — Persistent Volumes

Pods are ephemeral — when a Pod is deleted or rescheduled, its container filesystem is gone. A database needs storage that **outlives the Pod**. Kubernetes provides this through PersistentVolumes and Claims.

## The two halves

- **PersistentVolume (PV)** — a piece of storage in the cluster, provisioned by an admin (or dynamically).
- **PersistentVolumeClaim (PVC)** — a Pod's *request* for storage. Kubernetes binds the claim to a matching volume.

This decoupling means the Pod spec asks for "1Gi of ReadWriteOnce storage" without caring where it physically lives.

## The manifests

From [k8s/02-postgres-db.yml](../../k8s/02-postgres-db.yml):

```yaml
apiVersion: v1
kind: PersistentVolume
metadata:
  name: postgres-pv
spec:
  storageClassName: standard
  accessModes: [ReadWriteOnce]
  capacity:
    storage: 2Gi
  hostPath:
    path: /data/postgres
---
apiVersion: v1
kind: PersistentVolumeClaim
metadata:
  name: postgres-pvc
spec:
  storageClassName: standard
  accessModes: [ReadWriteOnce]
  resources:
    requests:
      storage: 1Gi
```

- `accessModes: [ReadWriteOnce]` — mountable read-write by a single node (fine for one Postgres Pod).
- `hostPath` — stores data on the node's filesystem. Good for Kind/local; in the cloud you'd use a CSI-backed StorageClass (EBS, PD, etc.) instead.
- The PVC requests `1Gi`; it binds to the `2Gi` PV because the PV satisfies the request.

## Mounting into the Pod

The Postgres container mounts the claim, and `PGDATA` points to a subdirectory so Postgres initializes cleanly on the volume:

```yaml
env:
  - name: PGDATA
    value: /var/lib/postgresql/data/pgdata
volumeMounts:
  - name: postgres-storage
    mountPath: /var/lib/postgresql/data
volumes:
  - name: postgres-storage
    persistentVolumeClaim:
      claimName: postgres-pvc
```

Now if the Postgres Pod is deleted and recreated, it re-attaches the same PVC and the bookmark data survives.

## Verify persistence

```bash
kubectl apply -f k8s/02-postgres-db.yml
kubectl get pv,pvc

# delete the pod and watch the Deployment recreate it
kubectl delete pod -l app=postgres-pod
kubectl get pods -w
# data is still there because the PVC re-binds
```

In **Lens**, open **Storage → Persistent Volume Claims**: a healthy claim shows status **Bound** (an unbound claim shows **Available** waiting for a matching volume), along with which Pod it's attached to.

> For production stateful workloads, prefer a **StatefulSet** over a plain Deployment for the database — it gives stable network identities and ordered, per-replica storage. We use a Deployment here purely to keep the learning path simple.

Next: [Part 23 — Services](Part-23-Services.md).
