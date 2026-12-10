# Verification status

## Scope

The submission includes the mandatory and bonus implementation, automated tests, technical and case study answers, Docker Compose, health checks, and an eight-page frontend with shared JavaScript and CSS.

## Reproduce verification

From the repository root:

```sh
cd java-assignment
./mvnw spotless:check
./mvnw clean verify
cd ..
docker compose up -d --build --wait
bash scripts/smoke-test.sh
```

The Maven build enforces an 80% handwritten line coverage threshold. Consult `java-assignment/target/site/jacoco/index.html` for measured coverage and `java-assignment/target/surefire-reports/` for test results. GitHub Actions also publishes test and coverage reports.

The smoke test checks backend endpoints, health endpoints, all eight frontend pages and shared assets. It does not exercise browser interactions. Manually verify location navigation, warehouse creation from a location, CRUD operations, replacement and fulfilment constraints.

## Results

Final Maven, coverage, Docker, browser and GitHub Actions results must be confirmed against the final commit. No unmeasured coverage percentage or successful CI run is claimed here.
