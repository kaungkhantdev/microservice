# Interview Coverage

> **Build it, then explain why each piece exists.**

What the five projects prepare you for in microservices and system design interviews, and what to study on the side.

## What the projects cover

| Common interview question | Where you practise it |
|---------------------------|-----------------------|
| How do services find each other? How do you stop cascading failures? | [Project 1](01-product-catalog.md): Eureka, gateway, circuit breaker, timeouts |
| How does caching work? What is a cache stampede? | [Project 2](02-url-shortener.md): cache-aside, TTL, hot keys |
| Kafka partitions, keys, ordering, consumer groups, duplicates, DLQ | [Project 3](03-notification-hub.md) |
| "How do you do a transaction across services?" The dual-write problem. Saga vs 2PC. | [Project 4](04-order-saga.md). **The most-asked one.** |
| Event sourcing, CQRS, exactly-once, schema evolution | [Project 5](05-banking-ledger.md) |
| Request-driven vs event-driven, and distributed transactions | [Request-Driven, Event-Driven and Distributed Transactions](request-event-transactions.md) |

> 🧠 **Remember:** if you can answer every project's **"what breaks without me?"** table out loud, you're in good shape.

## Gaps to study on the side

These come up in interviews but the projects cover them only lightly, or not at all.

| Topic | What to be able to explain |
|-------|----------------------------|
| **Saga: choreography vs orchestration** | Project 4 uses choreography; orchestration (e.g. Temporal) is out of scope. Know both, and when to pick each. |
| **Consistency theory** | CAP, strong vs eventual consistency, read-your-writes. |
| **API design** | Versioning, pagination, rate limiting, idempotency keys (partly covered in Projects 4 and 5). |
| **Security** | OAuth2 / JWT validated at the gateway, service-to-service auth. Out of scope in the projects. |
| **Database scaling** | Read replicas, sharding, indexing. |

## A good story to tell

Project 1 builds the same system twice:

1. **Phase A:** classic Spring Cloud on docker-compose, using Eureka for discovery.
2. **Phase B:** the same images on Kubernetes, **with Eureka deleted**.

> *"Kubernetes already gives you service discovery through Services and DNS, so Eureka isn't needed there."*

This shows you know what each tool is for, not only how to use it.
