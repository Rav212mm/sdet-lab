# sdet-lab

A multi-module Maven automation testing project covering unit, API and UI layers.

[![CI](https://github.com/Rav212mm/sdet-lab/actions/workflows/test.yml/badge.svg)](https://github.com/Rav212mm/sdet-lab/actions)
[![Bitbucket Pipelines](https://img.shields.io/bitbucket/pipelines/sdet-lab/sdet-lab/main)](https://bitbucket.org/sdet-lab/sdet-lab/pipelines)

---

## Architecture

```mermaid
graph TD
    Parent["sdet-lab-parent\n(Maven Aggregator)"]

    Parent --> Core["core\nJUnit 5 unit tests\nJava 21: records, sealed"]
    Parent --> API["api-tests\nRest Assured 5.4\nRequestSpec + ResponseSpec\nJSON Schema validation"]
    Parent --> UI["ui-tests\nSelenium 4 + Cucumber BDD\nPage Object Model"]

    API -->|"GET/POST/PUT/DELETE"| JSONPlaceholder["JSONPlaceholder\n(mock REST API)"]
    UI -->|"headless Chrome"| SauceDemo["SauceDemo\n(test web app)"]

    CI["CI/CD\nGitHub Actions\nBitbucket Pipelines"]
    CI -->|"mvn test -pl core,api-tests"| API
    CI -->|"mvn test -pl ui-tests\nnot @known-bug"| UI
```

> Full architecture details: [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md)

---

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 21 (records, sealed interfaces, pattern matching) |
| Build | Maven 3.9 + Maven Wrapper |
| Unit tests | JUnit 5 + AssertJ |
| API tests | Rest Assured 5.4 + JSON Schema Validator |
| UI tests | Selenium WebDriver 4 + Cucumber 7 (BDD) |
| CI/CD | GitHub Actions + Bitbucket Pipelines |

---

## Project Structure

```
sdet-lab/
├── core/          # Business logic + JUnit 5 unit tests
├── api-tests/     # REST API tests (JSONPlaceholder)
├── ui-tests/      # UI tests: Selenium + Cucumber + Page Object Model
└── docs/          # Architecture documentation
```

---

## How to Run Tests

**Linux/Mac:**
```bash
./mvnw clean test
```

**Windows:**
```bash
mvnw.cmd clean test
```

**Single module:**
```bash
./mvnw test -pl api-tests
./mvnw test -pl ui-tests
./mvnw test -pl core
```
