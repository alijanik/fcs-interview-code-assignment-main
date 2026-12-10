# Architecture and trade-offs

The application is a Java 17 / Quarkus modular monolith. Locations define limits, warehouses allocate capacity within a location, products and stores represent the catalogue and retail units, and fulfillment associates a warehouse business unit with a product and store.

```mermaid
flowchart TD
  UI[Browser dashboard] --> REST[REST resources]
  REST --> UC[Warehouse use cases and fulfillment service]
  UC --> PORT[Domain ports]
  PORT --> DB[Persistence adapters]
  DB --> PG[(PostgreSQL / H2 in tests)]
  PORT --> LOC[Location gateway]
  REST --> EVT[Store change event]
  EVT -->|After successful commit| LEG[Legacy gateway]
```

Warehouse replacement archives the previous record and creates a new record under the same business unit code within one transaction. Fulfillment constraints count distinct warehouses or products. Store synchronization uses a transactional CDI observer, which avoids notifying the legacy system on rollback. The simulated legacy gateway logs failures; it does not guarantee delivery after commit.

## Production considerations

- Concurrent read/check/write operations can race. Introduce database-backed locking or serializable transactions with retry, plus a unique constraint for active business unit codes and fulfillment associations. Test concurrent creation and replacement against PostgreSQL.
- Use a transactional outbox, idempotent consumers and reconciliation for durable legacy delivery. The current after-commit observer is not a distributed transaction.
- Replace Hibernate schema `update` with reviewed Flyway migrations for production. The supplied working Docker configuration is intentionally preserved; demo credentials are not production secrets. Development schema recreation is destructive.
- Add authentication, authorization, input hardening and sanitized error responses before public deployment. The existing error mapper exposes exception details; this is a demo limitation.
- Expose locations via a backend API rather than duplicating their limits in the frontend. No order, shipment or financial ledger functionality is implemented.
- Health endpoints report runtime and datasource readiness; they do not prove all business invariants hold.

The case study proposes future financial capabilities, not implemented features. See [case-study answers](case-study/CASE_STUDY.md).
