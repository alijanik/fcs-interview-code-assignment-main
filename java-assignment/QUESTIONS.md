# Questions

Here we have 3 questions related to the code base for you to answer. It is not about right or wrong, but more about what's the reasoning behind your decisions.

1. In this code base, we have some different implementation strategies when it comes to database access layer and manipulation. If you would maintain this code base, would you refactor any of those? Why?

**Answer:**
```txt
Yes, but gradually and with a clear target, not as a big-bang rewrite.

What the code base does today, three different ways:
- Store uses the Active Record pattern (Store extends PanacheEntity, and the resource calls
  Store.findById / store.persist() directly).
- Product uses the Repository pattern (ProductRepository + a plain entity), but the REST resource
  still talks to the repository directly and holds the logic itself.
- Warehouse uses a hexagonal/ports-and-adapters layout: a domain model with no persistence
  annotations, a WarehouseStore port, and a separate JPA entity (DbWarehouse) behind
  WarehouseRepository that maps to/from the domain model.

What I would do:
1. Pick the repository style as the one convention and move Store to it. Active Record is fine
   for small CRUD apps, but here it makes Store hard to test without a database (static methods
   cannot be replaced by a fake) and it mixes persistence into the entity. Warehouse already
   shows that repositories pay off: I was able to test all the Warehouse business rules with a
   plain in-memory fake and no database. Product and Store logic cannot be tested that way today.
2. Keep the full hexagonal split (domain model + port + adapter) only where there is real
   business logic: Warehouse and the fulfillment rules. Product and Store are essentially CRUD, so
   an extra domain model and mapping layer would be ceremony. For those, "resource -> repository"
   with the entity used directly is a reasonable, cheaper level.
3. Move the transaction boundary and any non-trivial logic out of the REST resources into a small
   service/use-case class. This is also what made the Store task simple to get right: the
   "notify the legacy system only after commit" behaviour is a business-level concern, and it
   lives better outside of the HTTP layer.
4. Small things I noticed on the way: the three ErrorMapper classes are copy-pasted (Product and
   Store both register a mapper for Exception, which is ambiguous) and should be one shared
   mapper; and import.sql with hard-coded ids and "ALTER SEQUENCE ... RESTART" plus
   drop-and-create is fine for a demo but should be replaced by versioned migrations
   (Flyway/Liquibase) before this runs against a real database.

Why not refactor everything to one style immediately? Because the value is in consistency and
testability, not in the pattern itself, and it is cheapest to do this opportunistically: whenever
a feature touches Store or Product, bring that part in line.
```
---
2. When it comes to API spec and endpoints handlers, we have an Open API yaml file for the `Warehouse` API from which we generate code, but for the other endpoints - `Product` and `Store` - we just coded directly everything. What would be your thoughts about what are the pros and cons of each approach and what would be your choice?

**Answer:**
```txt
Spec-first (OpenAPI -> generated code, as for Warehouse)
  Pros:
  - The contract is the single source of truth and exists before the code, so API consumers
    (other teams, the front end, the legacy system) can review it and start building against
    it early, and mocks/clients/docs can be generated from the same file.
  - The generated interface prevents the implementation from drifting from the contract:
    if the spec changes, the build breaks until the implementation catches up.
  - Good for API governance: breaking changes show up as a diff of one file.
  Cons:
  - Extra build step and tooling; generated code can be awkward (for example, the generated
    method returns the bean, so setting a 201 status needs an annotation instead of returning
    a Response) and IDEs sometimes need the generated sources folder added by hand, as the
    README mentions.
  - The spec can describe less than the implementation really does. In this code base the
    Warehouse spec only declares 400 and 404, but real validation failures could also deserve
    409 or 422, so the spec needs care to stay accurate.
  - More friction for small, fast-moving internal endpoints.

Code-first (hand-written resources, as for Product and Store)
  Pros:
  - Fastest to start, no generator, full control over the code and the status codes.
  - Fine for a small CRUD endpoint with one known consumer.
  Cons:
  - The contract is implicit: whoever wants to know it has to read the code. Easy for the API to
    change by accident, with no review artifact.
  - Documentation and client SDKs have to be produced separately (or generated from the code
    with extra tooling, such as quarkus-smallrye-openapi), and can lag behind.
  - Inconsistencies pile up; e.g., Product and Store have duplicated, hand-written error handling.

My choice: spec-first as the default for anything that other teams or systems consume, which is
the case for a fulfillment platform that integrates with a legacy system, and which also fits the
Warehouse API we already have. I would move Product and Store to spec-first as they are touched,
and I would not hand-write a spec for throwaway/internal endpoints. If the team prefers code-first
for speed, then at least generate the OpenAPI document from the code (smallrye-openapi) and
publish/diff it in CI, so the contract is still visible and reviewed.
```
---
3. Given the need to balance thorough testing with time and resource constraints, how would you prioritize and implement tests for this project? Which types of tests would you focus on, and how would you ensure test coverage remains effective over time?

**Answer:**
```txt
Prioritise by risk: test most where a bug costs the most and where logic is the most complex,
and test cheaply where possible.

1. Fast unit tests for the business rules (the base of the pyramid). The Warehouse create /
   replace / archive rules, the location limits and the fulfillment limits are where mistakes
   would cause real operational damage (over-allocating a location, losing stock on replace).
   They are pure Java, so they run in milliseconds with no framework or database; I wrote them
   with in-memory fakes of the ports. I would add boundary cases for every rule (exactly at the
   limit, one above, one below) since off-by-one errors are the most likely bug.
2. A small number of integration tests (@QuarkusTest + RestAssured) per endpoint group covering
   the wiring a unit test cannot see: JSON mapping, HTTP status codes and error bodies,
   transactions and rollback, queries against the real database engine, and the generated
   OpenAPI layer. One happy path and the important failure paths per endpoint is enough; the
   exhaustive rule combinations stay in the unit tests.
3. Targeted tests for the cross-system behaviour that is easy to break silently: the Store task
   ("the legacy system is only notified after a successful commit, and never on rollback") has a
   test that mocks the gateway and asserts it is not called when the commit fails.
4. Few or no end-to-end UI/browser tests here; the cost is not justified for a backend this size.

Keeping it effective over time:
- Run the whole suite in CI on every pull request, and make it fail the build. Keep it fast
  (unit tests separate from the slower integration tests) so people actually run it.
- Use a real database in integration tests (Quarkus Dev Services / Testcontainers with the same
  engine as production), not an in-memory substitute, and make each test independent of the
  others (own data, no ordering assumptions).
- Treat coverage as a signal, not a goal: track it (JaCoCo) and look at the trend and at the
  uncovered branches of business-critical classes, rather than chasing a global percentage.
  Mutation testing (e.g., PIT) on the domain package occasionally is a better check that the
  tests would catch a real bug; I checked a few deliberate bugs by hand while writing these.
- A bug fix starts with a failing test that reproduces it, so every incident leaves a
  regression test behind.
- Review tests like production code and delete or rewrite flaky ones quickly; a flaky suite
  gets ignored.
```
