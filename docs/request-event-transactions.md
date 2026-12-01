# Request-Driven, Event-Driven and Distributed Transactions

> **Call and wait. Publish and move on. Undo instead of lock.**

How the three ideas show up in the five projects.

## Request-driven (synchronous)

Service A calls service B over HTTP and **waits** for the answer.

```
client  →  A  ──HTTP──▶  B
              ◀──reply──
```

- **Good:** the answer is immediate and consistent.
- **Bad:** if B is slow or down, A is slow or down too (a cascading failure). You need **timeouts** and **circuit breakers**.

> 🧠 **Remember:** *A call is a promise to wait, so never wait forever.*

## Event-driven (asynchronous)

Service A publishes a **fact** (`OrderCreated`) to Kafka and moves on. Whoever cares reacts later.

```
A  ──OrderCreated──▶  Kafka  ──▶  B, C, D … (whenever they're ready)
```

- **Good:** services are decoupled. If a consumer is down, events wait in Kafka.
- **Bad:** data is only **eventually consistent**, and consumers can see duplicates or out-of-order events, so they must be **idempotent**.

> 🧠 **Remember:** *The producer doesn't know the consumer. The consumer doesn't trust delivery.*

## Distributed transaction

One business action changes data owned by **several services**, each with its own database, and you want it to be **all or nothing**.

- **The classic tool:** 2PC / XA. It locks every database until all of them commit. It's slow and fragile, and Kafka doesn't support it, so microservices mostly **avoid it**.
- **What microservices use instead:**

| Pattern | What it solves |
|---------|----------------|
| **Saga** | A chain of local transactions. Each step has a **compensating** "undo" step. |
| **Transactional outbox** | Saves the data **and** the event in one local DB transaction. This fixes "saved to the DB, but the event was lost" (the dual-write problem). |
| **Idempotent consumer** | A duplicate event changes nothing. |

> 🧠 **Remember:** *Outbox in. Idempotent out. Compensate on failure.*

## How it maps to the five projects

| # | Project | Style | Distributed transaction? |
|---|---------|-------|--------------------------|
| 1 | [Product Catalog](01-product-catalog.md) | **Request-driven.** gateway → catalog → review/user over HTTP. Eureka, Gateway, Resilience4j. | **None.** Reads only, so it isn't needed. |
| 2 | [URL Shortener](02-url-shortener.md) | **Hybrid.** The redirect is sync (Redis → `302`); each click is an async `LinkClicked` event. | **None.** One local detail: for exact counts, store the Kafka offsets and the counts in the same DB transaction. |
| 3 | [Notification Hub](03-notification-hub.md) | **Event-driven.** Event notification + fan-out: event → router → email/SMS/push workers. | **None.** Each worker acts alone. Duplicates are handled with idempotency, failures with a DLQ. |
| 4 | [Order Saga](04-order-saga.md) | **Event-driven.** Choreographed saga. | **Yes. This is the main lesson.** order → payment → inventory → shipping, with no distributed transaction, only events. A failure triggers compensations (out of stock → refund). Built with the outbox + polling relay and idempotent consumers. |
| 5 | [Banking Ledger](05-banking-ledger.md) | **Event-driven.** Event sourcing + CQRS. | **Yes**, in two ways: a **transfer saga** (debit → credit → complete, or reverse), and **Kafka transactions** (`exactly_once_v2`) that write `MoneyWithdrawn` and `ACCEPTED` together. |

## Two things that are easy to mix up

1. **A Kafka transaction is not a distributed transaction across services.** In Project 5 it only makes several writes *inside Kafka* atomic (the event plus the command result). Moving money from account A to account B still needs the saga.
2. **The outbox is a local transaction.** In Project 4 it makes "save to the DB + publish to Kafka" reliable. The **saga** on top of it gives you the cross-service "all or nothing" behaviour, using compensations rather than locks.

## One-line summary per project

| # | Step | In one line |
|---|------|-------------|
| 1 | **Call** | Call and wait. |
| 2 | **Mix** | Call for reads, send events for side effects. |
| 3 | **React** | Publish and forget. |
| 4 | **Coordinate** | Coordinate with events. Every step has an undo. |
| 5 | **Remember** | The event log is the database. |

> 🧠 **Call → Mix → React → Coordinate → Remember.**
> Real systems use both: **synchronous at the edges, event-driven inside.**
