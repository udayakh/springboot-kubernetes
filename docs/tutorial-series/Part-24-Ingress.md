# Part 24 — Ingress

NodePort works but is clunky — every service needs its own host port, and there's no clean path-based routing. **Ingress** provides a single HTTP entry point (port 80/443) that routes by host and path to backend Services.

## The Ingress Controller

An Ingress *resource* is just rules; an Ingress *controller* enforces them. We installed the **Nginx Ingress Controller** in [kind/create-cluster.sh](../../kind/create-cluster.sh), and Kind maps host ports 80/443 to it via [kind-config.yml](../../kind/kind-config.yml).

## The rules

[k8s/05-ingress.yml](../../k8s/05-ingress.yml) defines two Ingresses.

### API — path-prefixed with rewrite

```yaml
apiVersion: networking.k8s.io/v1
kind: Ingress
metadata:
  name: bookmarker-api-ingress
  annotations:
    nginx.ingress.kubernetes.io/rewrite-target: /$2
spec:
  ingressClassName: nginx
  rules:
    - http:
        paths:
          - path: /bookmarker-api(/|$)(.*)
            pathType: ImplementationSpecific
            backend:
              service:
                name: bookmarker-api-svc
                port:
                  number: 8181
```

The capture-group path `/bookmarker-api(/|$)(.*)` plus `rewrite-target: /$2` strips the `/bookmarker-api` prefix before forwarding. So:

```
http://localhost/bookmarker-api/api/bookmarks  ─▶  bookmarker-api-svc:8181/api/bookmarks
```

This is why the UI's browser-facing `NEXT_PUBLIC_API_BASE_URL` is `http://localhost/bookmarker-api` ([Part 17](Part-17-Host-Container-Communication.md)).

### UI — root path

```yaml
apiVersion: networking.k8s.io/v1
kind: Ingress
metadata:
  name: bookmarker-ui-ingress
spec:
  ingressClassName: nginx
  rules:
    - http:
        paths:
          - path: /
            pathType: Prefix
            backend:
              service:
                name: bookmarker-ui-svc
                port:
                  number: 3001
```

Everything not matching `/bookmarker-api` falls through to the UI at the root.

## Resulting routes

| URL | Goes to |
|---|---|
| `http://localhost/` | Next.js UI |
| `http://localhost/bookmarker-api/api/bookmarks` | API list/search |
| `http://localhost/bookmarker-api/swagger-ui.html` | Swagger UI |

## Apply & verify

```bash
kubectl apply -f k8s/05-ingress.yml
kubectl get ingress
curl http://localhost/bookmarker-api/api/bookmarks
# open http://localhost/ in a browser
```

In **Lens**, **Network → Ingresses** shows both rules and the Services they route to — useful for confirming the path-prefix and rewrite are wired correctly.

> With Ingress in place you can keep the API and UI as `ClusterIP` Services and expose them through the Ingress alone, rather than `NodePort`. We kept NodePort here so both access paths are demonstrable.

Next: [Part 25 — Wrap-Up](Part-25-Wrap-Up.md).
