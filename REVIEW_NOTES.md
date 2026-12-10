# Review notes for this delivery

This update is based on the latest uploaded `fcs-interview-code-assignment-main(1).zip`.

## Changes made

- Added `instruction.md` at the repository root and a pointer under `java-assignment/`.
- Replaced the Dockerfile with a multi-stage Maven/JVM build. `docker compose up --build` no longer expects a host-side `target/quarkus-app` directory.
- Corrected the Compose datasource environment variable to `QUARKUS_DATASOURCE_JDBC_URL` (the previous `DB_URL` variable was not consumed by Quarkus).
- Added explicit dev, test, and production datasource/schema profiles.
- Added H2 as a test-scoped JDBC driver so `./mvnw clean test` can run without Docker/PostgreSQL.
- Aligned compiler configuration with Java 17 (`maven.compiler.release`).
- Aligned seed SQL column names with the explicit snake_case database column mappings.
- Corrected the sample `MWH.001` capacity to comply with the `ZWOLLE-001` location's 40-unit maximum.
- Cleared Mockito interaction history between store endpoint tests.
- Made the Product endpoint test create/delete its own record rather than deleting the shared seed product.
- Made fulfilment endpoint tests remove the associations they create.
- Added cleanup of warehouses created by endpoint tests.

## Validation performed here

- `pom.xml` parsed successfully as XML.
- `docker-compose.yml` parsed successfully as YAML.
- Reviewed Docker build context and multi-stage artifact paths.
- Reviewed the test source tree; it contains unit and REST endpoint tests rather than empty placeholders.
- Checked for TODO markers and `UnsupportedOperationException` stubs in main/test source; none were found by the simple text scan.

## Validation not possible here

This execution environment cannot resolve `repo.maven.apache.org` (`UnknownHostException`) and has no Docker executable. Therefore I could not run Maven compilation/tests or build/start the Docker containers. The archive is not represented as having passed those commands. Run the exact commands in `instruction.md` on a machine with Maven Central access and Docker; share the first failing stack trace if anything remains.
