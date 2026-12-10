# Fulfilment assignment — instructions

This repository contains a Quarkus 3 / Java 17 REST application, a PostgreSQL database for container runs, an in-memory H2 database for automated tests, and a small browser UI.

## Prerequisites

- JDK 17 or newer
- Docker Desktop with Docker Compose v2 (only needed for the full container setup)
- Internet access the first time Maven or Docker downloads dependencies/base images

## 1. Run automated tests (no Docker required)

From the repository root:

```bash
cd java-assignment
./mvnw clean test
```

The `test` Quarkus profile uses H2 in-memory, so tests do not need PostgreSQL or Docker. The test database is recreated for each Quarkus test application and loads `src/main/resources/import.sql`.

On Windows PowerShell use:

```powershell
cd java-assignment
.\mvnw.cmd clean test
```

## 2. Run the full application with Docker Compose (recommended)

From the repository root (the directory containing `docker-compose.yml`):

```bash
docker compose up --build
```

The Dockerfile is multi-stage. It builds the Quarkus application with Maven inside the build stage, then copies the generated `target/quarkus-app` fast-jar files into the runtime image. You do not need to run Maven on the host first.

Open the UI at <http://localhost:8080/>. The API is served from the same origin. PostgreSQL is exposed on `localhost:15432` for local database tools.

Useful commands:

```bash
# Follow application logs
docker compose logs -f app

# Stop containers but keep database data
docker compose down

# Stop containers AND delete the database volume (destructive reset)
docker compose down -v
```

The production profile uses `update` schema generation and does not reload the sample SQL on each restart. This avoids dropping user data every time the application container restarts. A fresh Compose database starts empty; create stores, products and warehouses through the UI/API before creating fulfilment associations.

## 3. Run locally with Java (without running the application in Docker)

You still need a PostgreSQL server. The easiest option is to run only the database with Docker:

```bash
docker compose up -d db
```

Then build and run the app from `java-assignment`:

```bash
cd java-assignment
./mvnw clean package -DskipTests
QUARKUS_PROFILE=prod \
QUARKUS_DATASOURCE_JDBC_URL=jdbc:postgresql://localhost:15432/quarkus_test \
QUARKUS_DATASOURCE_USERNAME=quarkus_test \
QUARKUS_DATASOURCE_PASSWORD=quarkus_test \
java -jar target/quarkus-app/quarkus-run.jar
```

On Windows PowerShell, set the environment variables first:

```powershell
$env:QUARKUS_PROFILE = "prod"
$env:QUARKUS_DATASOURCE_JDBC_URL = "jdbc:postgresql://localhost:15432/quarkus_test"
$env:QUARKUS_DATASOURCE_USERNAME = "quarkus_test"
$env:QUARKUS_DATASOURCE_PASSWORD = "quarkus_test"
java -jar target/quarkus-app/quarkus-run.jar
```

## 4. Run in IntelliJ IDEA

1. Open the `java-assignment` directory (the directory containing `pom.xml`).
2. Set Project SDK and Maven Runner JRE to JDK 17+.
3. Open the Maven tool window and click **Reload All Maven Projects**.
4. Run the Maven lifecycle goal `clean test` to execute tests.
5. Run the Maven goal `quarkus:dev` to start Quarkus in development mode.
6. Open <http://localhost:8080/>.

Development mode uses PostgreSQL at `localhost:15432`; start the Compose database first with `docker compose up -d db`. The test profile uses H2 and does not need the database container.

## 5. Main API endpoints

| Area | Method | Endpoint | Purpose |
|---|---|---|---|
| Products | GET | `/product` | List products |
| Products | POST | `/product` | Create a product |
| Stores | GET | `/store` | List stores |
| Stores | POST | `/store` | Create a store |
| Warehouses | GET | `/warehouse` | List active warehouses |
| Warehouses | POST | `/warehouse` | Create a warehouse |
| Warehouses | GET | `/warehouse/{id}` | Get a warehouse by technical ID |
| Warehouses | DELETE | `/warehouse/{id}` | Archive a warehouse |
| Warehouses | POST | `/warehouse/{businessUnitCode}/replacement` | Replace an active warehouse |
| Fulfilment | GET | `/fulfillment?storeId={id}` | List a store's fulfilment associations |
| Fulfilment | POST | `/fulfillment` | Associate a warehouse, product and store |
| Fulfilment | DELETE | `/fulfillment/{id}` | Delete an association |

## Troubleshooting

- **Docker cannot find `target/quarkus-app`:** use `docker compose up --build` with the multi-stage Dockerfile in this version. Make sure the Compose build context is the `java-assignment` directory as configured in `docker-compose.yml`.
- **Port 8080 or 15432 is already in use:** stop the process/container using the port, or change the host-side port mapping in `docker-compose.yml`.
- **Old PostgreSQL schema causes errors:** run `docker compose down -v` and then `docker compose up --build`. This deletes the local Compose database volume and all data in it.
- **Maven cannot resolve dependencies:** check internet/proxy settings and retry `./mvnw clean test`.
- **IntelliJ reports generated API classes missing:** reload Maven and run `generate-sources` (or `clean test`) so the OpenAPI generator creates the server API interfaces under `target`.

## Verification note

The project changes are statically reviewed, but this delivery environment cannot resolve Maven Central and does not have Docker installed. Therefore a full Maven test run and Docker image build could not be executed here. Run the commands above on your machine and share the first complete failure output if any step fails; do not treat a successful ZIP creation as proof of a successful application build.

## Engineering additions

See [TESTING.md](TESTING.md) for coverage, formatting and smoke tests. The application health endpoints are `/q/health`, `/q/health/live` and `/q/health/ready`.
