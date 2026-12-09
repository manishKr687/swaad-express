# Swaad Express practice app

The practice app for **Code Verification Academy**, in two languages with the
same features and the same planted mistakes:

- `python/`: FastAPI + SQLite
- `java/`: Spring Boot 4.1 + H2

Each folder has its own README with setup steps. Swaad Express is a fictional
name, and the code contains mistakes on purpose. Do not use it in a real product.

## Automatic checks (Chapter 4)

Every pull request and every push to `main` runs `.github/workflows/checks.yml`:

| Check | Python | Java |
| --- | --- | --- |
| Lint | ruff | PMD quickstart rules (`mvn verify`) |
| Layout | ruff format | google-java-format (`mvn verify`) |
| Empty values | mypy `--check-untyped-defs` | the compiler, with `Optional` |
| Tests and coverage | pytest-cov | JUnit + JaCoCo |
| Team rules | Semgrep `rules/swaad-rules.yml` (new findings fail a pull request) | same |
| Report card and quality gate | SonarQube Cloud | SonarQube Cloud |

Locally, `pre-commit install` runs the same kind of checks on each commit (see `.pre-commit-config.yaml`; Java hooks need `GJF_JAR` and `PMD_BIN`).
