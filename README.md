# Fulfilment management — interview assignment

A Java 17 / Quarkus 3 warehouse colocation and fulfillment management application with a browser dashboard, PostgreSQL runtime and H2 automated tests.

## Quick start

```sh
docker compose up -d --build --wait
bash scripts/smoke-test.sh
```

Open http://localhost:8080/ and follow **Explore the business**. The Business Guide explains the domain and constraints. The database starts empty on a fresh production volume; create sample records through the UI. Health: `/q/health`, `/q/health/live`, `/q/health/ready`.

## Tests and coverage

```sh
cd java-assignment
./mvnw clean verify
```

See `target/site/jacoco/index.html` for the combined report. The build enforces an 80% handwritten line coverage target. The measured result must be confirmed by running the build; no coverage percentage is claimed here.



## Application Preview

The application includes an interactive web interface for
exploring the fulfilment domain, managing business entities,
validating business rules, and reviewing future architectural
and business improvements.

### Overview

![Application Overview](docs/overview.png)

## Submission documents

- [Assignment requirements](java-assignment/CODE_ASSIGNMENT.md)
- [Technical answers](java-assignment/QUESTIONS.md)
- [Case study answers](case-study/CASE_STUDY.md)
- [Testing strategy](TESTING.md)
- [Architecture and trade-offs](ARCHITECTURE.md)
- [Local, Docker and IntelliJ instructions](instruction.md)
- [Verification status](VERIFICATION.md)


## Git Pre-commit Hooks

The project provides a Git pre-commit hook to enforce
code quality before committing changes.

Enable it after cloning the repository:

```bash
chmod +x .githooks/pre-commit
git config core.hooksPath .githooks
```

The hook automatically verifies:

- Java formatting using Spotless
- Application compilation
- Automated tests
- JaCoCo coverage requirements

To automatically fix formatting issues:

```bash
cd java-assignment
./mvnw spotless:apply
```

A commit is rejected if any verification step fails.


## Continuous integration

GitHub Actions runs tests, the coverage and formatting gates, and container smoke tests on pushes and pull requests. Review the workflow results before sharing the repository. No cloud deployment is configured.
