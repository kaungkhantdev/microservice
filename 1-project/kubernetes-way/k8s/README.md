# Run on Kubernetes (OrbStack)

```
Mac ─ localhost:8080 ─▶ gateway ─▶ catalog-service ─▶ review-service (×3)
                                         │        └─▶ user-service (×2)
                                         ▼
                      postgres (ExternalName) ─▶ host.docker.internal:5432
```

All apps listen on 8080 in namespace `catalog`. Postgres runs on your Mac, not in the cluster.

## Prerequisites

- OrbStack with Kubernetes on: `kubectl config use-context orbstack`
- Local Postgres on `localhost:5432` with database `spring_boot`

## 1. Build images

Run from `kubernetes-way/`:

```bash
for s in user review catalog gateway; do docker build -t $s:0.0.1 ./$s; done
docker images | grep 0.0.1        # all 4 must be listed
```

OrbStack's Kubernetes uses local images directly, so there's nothing to push.

## 2. Namespace + DB secret (once)

```bash
kubectl apply -f k8s/00-namespace.yaml
kubectl -n catalog create secret generic postgres-credentials \
  --from-literal=username=postgres --from-literal=password=postgres
```

## 3. Deploy

```bash
kubectl apply -f k8s/
kubectl -n catalog get pods -w     # wait for all 1/1 Running
```

## 4. Test

```bash
curl localhost:8080/api/catalog/product/1
```

If `localhost:8080` doesn't answer: `kubectl -n catalog port-forward svc/gateway 8080:8080`

## Update after a code change

```bash
docker build -t catalog:0.0.1 ./catalog
kubectl -n catalog rollout restart deploy/catalog-service
```

Changed a ConfigMap? `kubectl apply -f k8s/`, then `rollout restart` that Deployment.

## Try it

| What | Command |
|---|---|
| Load balancing | `kubectl -n catalog logs -l app=review-service --prefix -f` |
| Self-healing | `kubectl -n catalog delete pod -l app=user-service` |
| Circuit breaker | `kubectl -n catalog scale deploy/review-service --replicas=0`, then curl |
| Breaker state | `kubectl -n catalog port-forward deploy/catalog-service 8081:8080`, then `curl localhost:8081/actuator/circuitbreakers` |

## Troubleshooting

| Status | Check |
|---|---|
| `ImagePullBackOff` | Image not built: `docker images` |
| `CrashLoopBackOff` | `kubectl -n catalog logs <pod> --previous` |
| `0/1 Running` | `kubectl -n catalog describe pod <pod>` → Events |
| Wrong URL / DB host | `kubectl -n catalog exec deploy/<name> -- env` |

## Clean up

```bash
kubectl delete namespace catalog   # local Postgres is untouched
```
