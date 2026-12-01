# Local Setup: docker compose, kind and Testcontainers

> **Compose to code. kind to learn Kubernetes. Testcontainers to test.**

Everything runs on one laptop. No cloud account needed.

## Which tool, when

| Tool | Use it for |
|------|------------|
| **docker compose** | Day-to-day coding, and [Project 1](01-product-catalog.md) Phase A (Eureka, gateway, config server). Fast to start and easy to debug. |
| **kind** (Kubernetes in Docker) | Project 1 Phase B onward, when you practise Kubernetes itself: Services/DNS instead of Eureka, Ingress, ConfigMaps, probes, HPA, Strimzi for Kafka, Helm. |
| **Testcontainers** | Integration tests in JUnit. It starts real Postgres and Kafka for each test run, so you don't need compose or kind running. |

> 🧠 **Remember:** use all three. They answer different questions.

## What you need

| Item | Notes |
|------|-------|
| Docker | Docker Desktop, OrbStack or Colima |
| `kubectl` | `brew install kubectl` |
| `kind` | `brew install kind` |
| RAM | ≥ 16 GB on the laptop. Give Docker **10–12 GB**: Kafka with 3 brokers, Postgres and the services need about 8 GB. |

## docker compose

Use it for Phase A of Project 1 (`1-project/spring-cloud-way`): discovery-server, api-gateway, product-service, order-service.

```bash
docker compose up -d       # start everything
docker compose logs -f     # follow logs
docker compose down        # stop and remove
```

## kind

Create a cluster:

```bash
kind create cluster --name micro
kubectl get nodes          # should show one Ready node
```

Load your own images into the cluster. No registry is needed.

```bash
mvn spring-boot:build-image
kind load docker-image <image>:<tag> --name micro
```

Delete the cluster when you're done:

```bash
kind delete cluster --name micro
```

## Suggested path for Project 1

1. Write a `docker-compose.yml` for the `spring-cloud-way` services and get them talking through Eureka and the gateway.
2. Move the **same images** to kind.
3. Delete Eureka and the Config Server, and use Kubernetes Services/DNS and ConfigMaps instead.

See [Interview Coverage](interview-coverage.md) for why step 3 is a good interview story.
