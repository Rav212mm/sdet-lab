# sdet-lab

A multi-module Maven test automation project covering unit, API, UI, and performance layers.

[![CI](https://github.com/Rav212mm/sdet-lab/actions/workflows/ci.yml/badge.svg)](https://github.com/Rav212mm/sdet-lab/actions/workflows/ci.yml)
[![Bitbucket Pipelines](https://img.shields.io/bitbucket/pipelines/sdet-lab/sdet-lab/main)](https://bitbucket.org/sdet-lab/sdet-lab/pipelines)

---

## Architecture

```mermaid
graph TD
    Parent["sdet-lab-parent\n(Maven Aggregator)"]

    Parent --> Core["core\nJUnit 5 unit tests\nJava 21"]
    Parent --> API["api-tests\nRest Assured 5.5.6\nApiSpecifications · POJO deserialization\nStrict JSON Schema · Pact contracts\nAllure reporting"]
    Parent --> UI["ui-tests\nSelenium 4.43.0 + Cucumber 7.18\nPage Object Model\nAllure reporting"]
    Parent --> Perf["perf-tests\nGatling 3.11.5\nSmoke & Load scenarios"]
    Parent --> DB["db-tests\nTestcontainers 1.21.0\nPostgreSQL JDBC 42.7.3\nAllure @Step"]

    API -->|"GET/POST/PUT/DELETE\nquery params · chained requests"| JSONPlaceholder["JSONPlaceholder\n(mock REST API)"]
    UI -->|"Chrome / Selenium Grid"| SauceDemo["SauceDemo\n(test web app)"]
    Perf -->|"HTTP load"| JSONPlaceholder
    DB -->|"JDBC · Testcontainers"| Postgres["PostgreSQL 16\n(Docker container)"]

    CI["GitHub Actions CI\n3 parallel jobs · Maven cache"]
    CI -->|"Unit Tests"| Core
    CI -->|"API Tests"| API
    CI -->|"DB Integration Tests"| DB
```

---

## Tech Stack

| Layer | Technology | Version |
|---|---|---|
| Language | Java | 21 LTS |
| Build | Maven + Maven Wrapper | 3.9 |
| Unit tests | JUnit 5 + AssertJ | 5.12.2 / 3.25.3 |
| API tests | REST Assured + JSON Schema Validator | 5.5.6 |
| Contract testing | Pact (consumer + provider) | 4.6.16 |
| UI tests | Selenium WebDriver + Cucumber BDD | 4.43.0 / 7.18.0 |
| Test data | JavaFaker (Data Factory) | 1.0.2 |
| DB integration | Testcontainers + PostgreSQL JDBC | 1.21.0 / 42.7.3 |
| Reporting | Allure | 2.27.0 |
| Performance tests | Gatling | 3.11.5 |
| CI/CD | GitHub Actions (matrix) + Bitbucket Pipelines | — |

---

## Project Structure

```
sdet-lab/
├── core/                        # Business logic + JUnit 5 unit tests
├── api-tests/                   # REST API tests (JSONPlaceholder)
│   ├── ApiSpecifications.java   #   shared RequestSpec + ResponseSpec (ok/created)
│   ├── Post.java                #   POJO record for type-safe JSON deserialization
│   ├── PostsAdvancedTest.java   #   query params, chained requests, strict JSON Schema
│   ├── ApiTest.java             #   GET/POST/PUT/DELETE + schema validation
│   ├── PostTest.java            #   /posts resource tests
│   ├── UpdateDeleteTest.java    #   PUT/DELETE
│   ├── ConsumerPostsTest.java   #   Pact consumer contract
│   ├── ProviderJSONPlaceholderTest.java  # Pact provider verification
│   └── schemas/                 #   post-schema.json, posts-array-schema.json
├── db-tests/                    # DB integration tests (Testcontainers + PostgreSQL)
│   ├── User.java                #   Java record (id, name, email)
│   ├── UserRepository.java      #   JDBC operations with Allure @Step
│   └── UserRepositoryTest.java  #   3 integration tests with real PostgreSQL container
├── ui-tests/                    # UI tests: Selenium + Cucumber + Page Object Model
│   ├── pages/                   #   BasePage, LoginPage, InventoryPage, CartPage, SearchPage
│   ├── steps/                   #   step definitions + Hooks
│   ├── runners/                 #   CucumberTestRunner
│   ├── model/                   #   SauceDemoUser (record + Role enum), CheckoutData
│   ├── utils/                   #   DriverManager, ConfigReader, TestDataFactory
│   └── features/                #   login.feature, search.feature, shopping.feature
└── perf-tests/                  # Gatling performance tests
    └── PostsSimulation.java     #   smoke (1 user) + load (ramp 50 users / 10s)
```

---

## Prerequisites

| Tool | Required for |
|---|---|
| Java 21 | all modules |
| Docker Desktop | `db-tests` (Testcontainers PostgreSQL) |
| Chrome browser | `ui-tests` (Selenium WebDriver) |

> **Windows note:** Docker Desktop must expose the daemon on `tcp://localhost:2375`. This is enabled by default in Docker Desktop ≥ 4.x with Linux containers mode. If `db-tests` cannot connect, check: Settings → General → "Expose daemon on tcp://localhost:2375 without TLS".

---

## How to Run Tests

### Quick reference

| Command | Scope | Tests |
|---|---|---|
| `./mvnw clean test` | All modules | 46 |
| `./mvnw clean test -pl core` | Unit (Calculator) | 10 |
| `./mvnw clean test -pl ui-tests` | Selenium + Cucumber | 13 |
| `./mvnw clean test -pl api-tests` | REST Assured + Pact | 20 |
| `./mvnw clean test -pl db-tests` | Testcontainers (needs Docker) | 3 |
| `./mvnw clean test -pl perf-tests` | Gatling smoke | — |

> On Windows use `.\mvnw.cmd` in place of `./mvnw`.

**All modules:**
```bash
# Linux/Mac
./mvnw clean test

# Windows (PowerShell)
.\mvnw.cmd clean test
```

**Single module:**
```bash
# Linux/Mac
./mvnw clean test -pl api-tests
./mvnw clean test -pl ui-tests
./mvnw clean test -pl core
./mvnw clean test -pl perf-tests

# DB integration tests — requires Docker Desktop running
./mvnw clean test -pl db-tests
```

**Performance tests — scenarios:**
```bash
# Smoke (default): 1 user, 5 requests
./mvnw clean test -pl perf-tests

# Load: ramp 50 users / 10s, duration 1 min
./mvnw clean test -pl perf-tests -Dscenario=load
```

**UI tests with Cucumber tag filter:**
```bash
./mvnw clean test -pl ui-tests -Dcucumber.filter.tags="@smoke"
./mvnw clean test -pl ui-tests -Dcucumber.filter.tags="not @known-bug"
```

**JUnit 5 tag filter (API + DB tests):**

All test classes carry `@Tag` annotations for selective execution:

| Tag | Classes |
|---|---|
| `smoke` | `ApiTest`, `PostTest`, `UpdateDeleteTest`, `LoginTest` |
| `regression` | `PostsAdvancedTest` |
| `api` | all api-tests classes |
| `db` | `UserRepositoryTest` |
| `integration` | `UserRepositoryTest` |
| `ui` | `LoginTest` |

```bash
# Run only smoke tests across all modules
./mvnw clean test -Dgroups=smoke

# Run only API tests
./mvnw clean test -pl api-tests -Dgroups=api

# Exclude slow integration tests
./mvnw clean test -DexcludedGroups=integration
```

---

## Viewing Reports

### Open reports only (after a test run)

Once tests have produced results, open the reports without re-running anything:

| Report | Command (Linux/Mac) | Command (Windows PowerShell) |
|---|---|---|
| Allure — API | `allure serve api-tests/target/allure-results` | `allure serve api-tests/target/allure-results` |
| Allure — UI | `allure serve ui-tests/target/allure-results` | `allure serve ui-tests/target/allure-results` |
| Cucumber HTML | `open ui-tests/target/cucumber-reports/report.html` | `Start-Process ui-tests/target/cucumber-reports/report.html` |
| Gatling | `open perf-tests/target/gatling/*/index.html` | `Start-Process (Get-ChildItem perf-tests/target/gatling/*/index.html \| Select-Object -Last 1).FullName` |
| Surefire (plain text) | `cat <module>/target/surefire-reports/*.txt` | `Get-Content <module>/target/surefire-reports/*.txt` |

The subsections below show how to generate the results in the first place.

### Allure (API tests + UI tests)

Allure reports require a one-time CLI installation: [allure.qameta.io/allure2](https://allure.qameta.io/allure2/docs/latest/gettingstarted/installation/).

```bash
# Generate and open report for API tests
./mvnw clean test -pl api-tests
allure serve api-tests/target/allure-results

# Generate and open report for UI tests
./mvnw clean test -pl ui-tests
allure serve ui-tests/target/allure-results
```

The `allure serve` command generates the report and opens it automatically in the browser.

To generate a static report without opening it:
```bash
allure generate api-tests/target/allure-results -o api-tests/target/allure-report --clean
# then open: api-tests/target/allure-report/index.html
```

**No standalone CLI?** The `ui-tests` module bundles the `allure-maven` plugin, which
downloads its own Allure tooling — no separate install needed:
```bash
# Generate a static report from existing results
./mvnw -pl ui-tests io.qameta.allure:allure-maven:report
# then open: ui-tests/target/site/allure-maven-plugin/index.html

# Or generate and serve it in one step
./mvnw -pl ui-tests io.qameta.allure:allure-maven:serve
```

---

### Cucumber HTML report (UI tests)

Generated automatically after each `ui-tests` run:

```
ui-tests/target/cucumber-reports/report.html
```

Open the file directly in a browser — no additional tools needed.

---

### Gatling report (performance tests)

Generated automatically after each `perf-tests` run:

```
perf-tests/target/gatling/<simulation-timestamp>/index.html
```

```bash
# Run tests, then open the report (PowerShell)
.\mvnw.cmd clean test -pl perf-tests
Start-Process (Get-ChildItem perf-tests/target/gatling/*/index.html | Select-Object -Last 1).FullName

# Linux/Mac
./mvnw clean test -pl perf-tests
open perf-tests/target/gatling/*/index.html
```

---

### Surefire plain-text reports

Available for all modules after any test run:

```
<module>/target/surefire-reports/
```

---

## CI/CD

### Bitbucket Pipelines (3 sequential steps)

| Step | Command | Artifacts |
|---|---|---|
| Unit & API Tests | `mvn test -pl core,api-tests` | surefire-reports |
| UI Tests (Selenium Grid) | `mvn test -pl ui-tests` (not @known-bug) | surefire-reports, cucumber-reports, allure-results |
| Performance Tests | `mvn gatling:test -pl perf-tests` | gatling/ |

UI tests run against Selenium Grid (`selenium/standalone-chrome:4.20`).

### GitHub Actions (3 parallel jobs)

| Job | Module | What runs |
|---|---|---|
| Unit Tests | `core` | JUnit 5 |
| API Tests | `api-tests` | Rest Assured + Pact |
| DB Integration Tests | `db-tests` | Testcontainers + PostgreSQL |

- Maven dependencies cached with `actions/cache@v5` (key: `hashFiles('**/pom.xml')`)
- `fail-fast: false` — all modules run even if one fails
- `CI Summary` job gates the overall result via `needs: test`

---

## Gatling Performance Assertions

| Scenario | Assertion |
|---|---|
| Smoke | p95 < 2000 ms, errors < 1% |
| Load | p95 < 1000 ms, mean < 500 ms, errors < 1%, throughput > 10 req/s |

---

## Test Data Factory

UI tests use a **Data Factory** pattern instead of static JSON files, eliminating data collisions in parallel test runs.

### SauceDemoUser — type-safe user lookup

```java
// by role string (from Cucumber step)
SauceDemoUser user = TestDataFactory.userForRole("standard");

// by enum constant
SauceDemoUser user = TestDataFactory.userForRole(SauceDemoUser.Role.LOCKED);
```

Available roles:

| Role enum | Username |
|---|---|
| `STANDARD` | `standard_user` |
| `LOCKED` | `locked_out_user` |
| `PROBLEM` | `problem_user` |
| `PERFORMANCE_GLITCH` | `performance_glitch_user` |
| `ERROR` | `error_user` |
| `VISUAL` | `visual_user` |

### CheckoutData — dynamic data with JavaFaker

Each call generates a unique set — safe for parallel execution:

```java
CheckoutData data = TestDataFactory.randomCheckoutData();
// data.firstName()  → e.g. "Emily"
// data.lastName()   → e.g. "Hartmann"
// data.postalCode() → e.g. "94102"
```

### Cucumber integration

Steps reference roles by name, not hardcoded credentials:

```gherkin
When the user logs in as "standard" role
```

The step resolves `"standard"` → `TestDataFactory.userForRole("standard")` at runtime.
