# sdet-lab

A multi-module Maven automation testing project.

## Tech Stack

### Language & Environment
* **Java 21** - utilizing modern language features (e.g., Records, Sealed Classes, Pattern Matching).
* **Maven** - dependency management and build automation tool.
* **Maven Wrapper (`mvnw`)** - ensures consistent Maven versions across all environments.

### Testing & Automation
* **JUnit 5** - testing framework for unit and integration tests.
* **Selenium WebDriver** - UI automation.
* **Rest Assured** - API testing library.
* **Cucumber** - BDD (Behavior Driven Development) support.

### Other Tools
* **Lombok** - reducing boilerplate code.
* **AssertJ** - fluent and readable assertions.

## Project Structure

The project is organized into the following modules:
* `core` - business logic and shared components.
* `ui-tests` - UI automation tests.
* `api-tests` - API automation tests.

## How to Run

Thanks to the Maven Wrapper, you do not need to have Maven pre-installed on your system. Use the following commands:

**Windows:**

**Linux/Mac:**


## How to Run Tests
1. `./mvnw clean test`

## CI/CD Status
[![CI](https://github.com/username/sdet-lab/actions/workflows/test.yml/badge.svg)](https://github.com/username/sdet-lab/actions)
