# Testing and coverage

The supplied baseline has 54 regular JUnit test methods in nine classes. The candidate reports these pass locally before the engineering additions. This delivery does not claim a fresh successful run.
Four additional test methods cover product validation, update and health, bringing the regular source count to 58.

## Run

From `java-assignment`, with JDK 17 and Maven Central access:

```sh
./mvnw clean test
./mvnw clean verify
```

The first command runs tests without enforcing the coverage threshold. The second packages the application, generates a combined JaCoCo report and enforces 80% line coverage across handwritten application classes. Always use `clean` to avoid stale execution data. H2 is used for the test profile; PostgreSQL and Docker are not required for these tests.

| Requirement | Test class | Focus |
|---|---|---|
| Location lookup | LocationGatewayTest | Known and unknown identifiers |
| Warehouse creation | CreateWarehouseUseCaseTest | Valid creation, duplicate code, capacity, stock, location |
| Replacement | ReplaceWarehouseUseCaseTest | Stock preservation, capacity, invalid requests |
| Archive | ArchiveWarehouseUseCaseTest | Archive and missing/already archived records |
| Warehouse HTTP | WarehouseEndpointTest | REST status and lifecycle |
| Store integration | StoreEndpointTest | Commit and rollback behavior |
| Product HTTP | ProductEndpointTest | Create, retrieve, delete and cleanup |
| Fulfillment constraints | FulfillmentServiceTest | Association limits |
| Fulfillment HTTP | FulfillmentEndpointTest | Association API |

Plain JUnit tests exercise domain logic with in-memory collaborators. `@QuarkusTest` exercises HTTP, CDI, persistence and transactions. `WarehouseEndpointIT` is separate and is not included in the default Surefire suite. The native profile retains its original integration-test configuration.

## Coverage

- `target/site/jacoco/index.html`: combined Maven report.
- `target/site/jacoco/jacoco.xml`: machine-readable results.
- `target/surefire-reports/`: JUnit results.
- Quarkus and the standard JaCoCo agent share `target/jacoco-quarkus.exec`; the agent excludes Quarkus class loaders to avoid double instrumentation. Generated `com.warehouse.api` classes are outside the handwritten coverage scope.
- The gate measures line coverage; inspect branch coverage as well. If the gate fails, add meaningful tests for uncovered behavior rather than excluding business code. Actual coverage is not yet measured in this delivery environment.

## Container smoke test

From repository root: `docker compose up -d --build --wait` then `bash scripts/smoke-test.sh`. This checks the actual PostgreSQL-backed app, health endpoints, read APIs and frontend HTTP availability. It does not replace browser interaction testing or PostgreSQL concurrency testing.

## Coding standards

Run `./mvnw spotless:apply` from `java-assignment` to automatically format Java source files. The Git pre-commit hook and GitHub Actions both enforce formatting using `./mvnw spotless:check`.

Keep domain validation in use cases, HTTP mapping in resources and persistence in adapters. Expected validation failures should be distinguished from unexpected server errors. Avoid logging credentials or request bodies. step. Keep domain validation in use cases, HTTP mapping in resources and persistence in adapters. Expected validation failures should be distinguished from unexpected server errors. Avoid logging credentials or request bodies.
