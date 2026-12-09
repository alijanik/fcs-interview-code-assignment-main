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

## Submission documents

- [Assignment requirements](java-assignment/CODE_ASSIGNMENT.md)
- [Technical answers](java-assignment/QUESTIONS.md)
- [Case study answers](case-study/CASE_STUDY.md)
- [Testing strategy](TESTING.md)
- [Architecture and trade-offs](ARCHITECTURE.md)
- [Local, Docker and IntelliJ instructions](instruction.md)
- [Verification status](VERIFICATION.md)

## GitHub

Create a repository you are authorized to share, then from this extracted root run `git init`, `git add .`, `git commit -m "Complete fulfillment assignment"`, `git branch -M main`, `git remote add origin <your-repository-url>` and `git push -u origin main`. GitHub Actions runs tests, coverage gate and container smoke tests on pushes and pull requests. Share the repository link only after reviewing the CI results. No deployment to a cloud environment is configured.
