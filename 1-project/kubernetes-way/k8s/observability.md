# Observability (Prometheus + Grafana)

> 🧠 Expose metrics → install the chart → PodMonitor → Grafana.

## 1. App: expose metrics

Add to all 4 `pom.xml`:

```xml
<dependency>
    <groupId>io.micrometer</groupId>
    <artifactId>micrometer-registry-prometheus</artifactId>
</dependency>
```

Add to each ConfigMap in `k8s/*.yaml`:

```yaml
  MANAGEMENT_ENDPOINTS_WEB_EXPOSURE_INCLUDE: health,prometheus
```

Name the port in each Deployment:

```yaml
          ports:
            - name: http
              containerPort: 8080
```

Rebuild and redeploy (from `kubernetes-way/`):

```bash
for s in user review catalog gateway; do docker build -t $s:0.0.1 ./$s; done
kubectl apply -f k8s/ && kubectl -n catalog rollout restart deploy
```

## 2. Install Prometheus + Grafana

```bash
helm repo add prometheus-community https://prometheus-community.github.io/helm-charts
helm install monitoring prometheus-community/kube-prometheus-stack \
  -n monitoring --create-namespace \
  --set alertmanager.enabled=false \
  --set prometheus.prometheusSpec.podMonitorSelectorNilUsesHelmValues=false
```

## 3. Tell Prometheus what to scrape

`k8s/60-podmonitor.yaml`:

```yaml
apiVersion: monitoring.coreos.com/v1
kind: PodMonitor
metadata:
  name: catalog-apps
  namespace: catalog
spec:
  selector: {}                  # every pod in namespace "catalog"
  podMetricsEndpoints:
    - port: http
      path: /actuator/prometheus
```

```bash
kubectl apply -f k8s/60-podmonitor.yaml
```

## 4. Open Grafana

```bash
kubectl -n monitoring port-forward svc/monitoring-grafana 3000:80
kubectl -n monitoring get secret monitoring-grafana -o jsonpath='{.data.admin-password}' | base64 -d; echo
```

Go to http://localhost:3000 and log in as `admin` with that password. In **Explore**:

| Question | Query |
|---|---|
| Traffic | `sum by (container) (rate(http_server_requests_seconds_count{namespace="catalog"}[1m]))` |
| Errors | `sum by (container) (rate(http_server_requests_seconds_count{namespace="catalog", status=~"5.."}[1m]))` |
| Circuit breaker | `resilience4j_circuitbreaker_state{namespace="catalog"} == 1` |

For CPU and memory per pod, use the dashboard **Kubernetes / Compute Resources / Namespace (Pods)** and pick `catalog`.

## Clean up

```bash
helm uninstall monitoring -n monitoring
kubectl delete namespace monitoring
```
