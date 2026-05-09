# Architektura Projektu SDET Lab

## 1. Przegląd

Projekt **SDET Lab** to kompleksowe środowisko do automatyzacji testów (Software Development Engineering in Testing), zbudowane jako wielomodułowy projekt **Maven**. Celem projektu jest dostarczenie zestawu narzędzi i wzorców do testowania aplikacji na trzech poziomach: UI, API oraz logiki biznesowej.

| Parametr | Wartość |
|---|---|
| **Grupa** | `com.sdetlab` |
| **Wersja** | `1.0-SNAPSHOT` |
| **JDK** | 21 |
| **Kodowanie** | UTF-8 |
| **Struktura** | Multi-module Maven |

---

## 2. Struktura Modułów

```
sdet-lab/
├── pom.xml                          # Parent POM (agregator modułów)
├── core/                            # Moduł jądrowy – logika biznesowa
│   ├── pom.xml
│   ├── Calculator.java              # Prosta kalkulatora z sealed interfaces
│   └── CalculatorTest.java          # Testy jednostkowe Calulatora
├── api-tests/                       # Testy API REST
│   ├── pom.xml
│   └── src/test/java/com/example/api/ApiTest.java
├── ui-tests/                        # Testy UI (Selenium + Cucumber)
│   ├── pom.xml
│   └── src/test/
│       ├── java/com/sdet/ui/
│       │   ├── pages/               # Page Objects
│       │   │   ├── BasePage.java
│       │   │   ├── LoginPage.java
│       │   │   ├── InventoryPage.java
│       │   │   └── CartPage.java
│       │   ├── steps/               # Step Definitions (Cucumber)
│       │   │   ├── CommonSteps.java
│       │   │   ├── LoginSteps.java
│       │   │   ├── ShoppingSteps.java
│       │   │   └── Hooks.java
│       │   ├── runners/             # Runnery testów
│       │   │   └── CucumberTestRunner.java
│       │   ├── tests/               # Testy standalone (TestNG/JUnit)
│       │   │   └── LoginTest.java
│       │   └── utils/               # Narzędzia pomocnicze
│       │       ├── DriverManager.java
│       │       └── ConfigReader.java
│       └── resources/
│           ├── features/            # Pliki .feature (Gherkin)
│           │   ├── login.feature
│           │   └── shopping.feature
│           ├── config.properties    # Konfiguracja aplikacji
│           ├── cucumber.properties  # Konfiguracja Cucumber
│           └── junit-platform.properties
└── docs/
    └── ARCHITECTURE.md              # Ten dokument
```

---

## 3. Hierarchia Modułów Maven

```
sdet-lab-parent (pom)                    groupId: com.sdetlab
├── core (jar)                           artifactId: core
├── ui-tests (jar)                       artifactId: ui-tests
└── api-tests (jar)                      artifactId: api-tests
```

| Moduł | Packaging | Opis |
|---|---|---|
| `sdet-lab-parent` | `pom` | Rodzic – agregator modułów, zarządzanie wersjami bibliotek |
| `core` | `jar` | Logika biznesowa + testy jednostkowe (JUnit 5) |
| `ui-tests` | `jar` | Testy UI: Selenium WebDriver + Cucumber BDD |
| `api-tests` | `jar` | Testy API REST: Rest Assured + JUnit 5 |

---

## 4. Architektura Modułu `ui-tests`

### 4.1 Wzorzec Page Object Model (POM)

Moduł UI stosuje klasyczny wzorzec **Page Object Model**, który oddziela warstwę interakcji z UI od logiki testów.

```
┌─────────────────────────────────────────────────────┐
│                   Test Scenarios                    │
│              (.feature – Gherkin BDD)                │
├─────────────────────────────────────────────────────┤
│               Step Definitions                      │
│         (CommonSteps, LoginSteps,                  │
│          ShoppingSteps, Hooks)                      │
├─────────────────────────────────────────────────────┤
│                 Page Objects                        │
│        (LoginPage, InventoryPage,                  │
│           CartPage, BasePage)                       │
├─────────────────────────────────────────────────────┤
│                   Utilities                         │
│         (DriverManager, ConfigReader)               │
└─────────────────────────────────────────────────────┘
```

### 4.2 Warstwy modułu UI

| Warstwa | Klasy | Odpowiedzialność |
|---|---|---|
| **Test Scenario** | `login.feature`, `shopping.feature` | Opis testów w języku biznesowym (Gherkin) |
| **Step Definitions** | [`CommonSteps`](ui-tests/src/test/java/com/sdet/ui/steps/CommonSteps.java), [`LoginSteps`](ui-tests/src/test/java/com/sdet/ui/steps/LoginSteps.java), [`ShoppingSteps`](ui-tests/src/test/java/com/sdet/ui/steps/ShoppingSteps.java), [`Hooks`](ui-tests/src/test/java/com/sdet/ui/steps/Hooks.java) | Mapowanie kroków Gherkin na kod Java |
| **Page Objects** | [`BasePage`](ui-tests/src/test/java/com/sdet/ui/pages/BasePage.java), [`LoginPage`](ui-tests/src/test/java/com/sdet/ui/pages/LoginPage.java), [`InventoryPage`](ui-tests/src/test/java/com/sdet/ui/pages/InventoryPage.java), [`CartPage`](ui-tests/src/test/java/com/sdet/ui/pages/CartPage.java) | Abstrakcja elementów UI i operacji na nich |
| **Utilities** | [`DriverManager`](ui-tests/src/test/java/com/sdet/ui/utils/DriverManager.java), [`ConfigReader`](ui-tests/src/test/java/com/sdet/ui/utils/ConfigReader.java) | Zarządzanie WebDriver, konfiguracja |

### 4.3 DriverManager – Zarządzanie sesją przeglądarki

[`DriverManager`](ui-tests/src/test/java/com/sdet/ui/utils/DriverManager.java:1) implementuje wzorzec **Singleton z ThreadLocal**:

```java
private static final ThreadLocal<WebDriver> driver = new ThreadLocal<>();
```

- Każdy wątek otrzymuje własną instancję `WebDriver`
- Domyślnie uruchamiany w trybie **headless** (Chrome)
- Opcje: `--no-sandbox`, `--disable-dev-shm-usage` (przyjazne dla kontenerów CI/CD)

### 4.4 ConfigReader – Zarządzanie konfiguracją

[`ConfigReader`](ui-tests/src/test/java/com/sdet/ui/utils/ConfigReader.java:1) ładuje właściwości z `config.properties` przy użyciu `Properties`:

```properties
# Przykładowa zawartość config.properties
baseUrl=https://www.saucedemo.com/
```

---

## 5. Architektura Modułu `api-tests`

Moduł API testuje REST API against **JSONPlaceholder** (publiczny mock API):

| Test | Metoda | Endpoint | Opis |
|---|---|---|---|
| `shouldGetPosts` | GET | `/posts` | Pobranie listy postów (status 200) |
| `shouldGetPostById` | GET | `/posts/1` | Pobranie pojedynczego posta |
| `shouldValidatePostSchema` | GET | `/posts/1` | Walidacja obecności pól JSON |
| `shouldCreateUser` | POST | `/users` | Tworzenie użytkownika (status 201) |
| `shouldUpdateUser` | PUT | `/users/2` | Aktualizacja użytkownika (status 200) |
| `shouldDeleteUser` | DELETE | `/users/2` | Usuwanie użytkownika |

**Stack technologiczny:** Rest Assured 5.4.0 + JUnit 5 + AssertJ

---

## 6. Architektura Modułu `core`

Moduł jądrowy zawiera przykładową logikę biznesową – kalkulator z wykorzystaniem nowości Java 21:

### Sealed Interface Pattern

```java
public sealed interface OperationResult permits Calculator.Success, Calculator.Error {
    String message();
}
```

- [`OperationResult`](core/Calculator.java:4) – sealed interface kontrolująca implementacje
- [`Success`](core/Calculator.java:11) – record z wynikiem operacji
- [`Error`](core/Calculator.java:19) – record z przyczyną błędu

### Pattern Matching for switch (Java 21)

Testy używają pattern matching do obsługi sum types:

```java
switch (result) {
    case Calculator.Success s -> assertThat(s.result()).isEqualTo(8.0);
    case Calculator.Error e -> throw new AssertionError(...);
}
```

---

## 7. Zależności Projektu

### Zarządzanie wersjami w Parent POM

| Biblioteka | Wersja | Moduł |
|---|---|---|
| Selenium | 4.20.0 | ui-tests |
| JUnit Jupiter | 5.10.2 | core, api-tests, ui-tests |
| Rest Assured | 5.4.0 | api-tests |
| Cucumber | 7.18.0 | ui-tests |
| AssertJ | 3.25.3 | api-tests |
| Logback | 1.4.11 | ui-tests |
| Lombok | 1.18.30 | parent (dostępne) |

### Pluginy Maven

| Plugin | Wersja | Moduł | Cel |
|---|---|---|---|
| maven-surefire-plugin | 3.2.5 | ui-tests | Uruchamianie testów |
| maven-surefire-plugin | 3.1.2 | api-tests | Uruchamianie testów |
| maven-resources-plugin | 3.3.0 | ui-tests | Kopiowanie zasobów testowych |

---

## 8. Integracja z Cucumber + JUnit Platform

Moduł UI wykorzystuje **Cucumber JVM** z integracją przez `cucumber-junit-platform-engine`:

```
┌──────────────────────────────────────┐
│     JUnit Platform Launcher          │
├──────────────────────────────────────┤
│  CucumberTestRunner (@Cucumber)      │
├──────────────────────────────────────┤
│  Cucumber Engine                     │
├──────────────────────────────────────┤
│  Feature Files (.feature)            │
│       ↓                              │
│  Step Definitions                    │
│       ↓                              │
│  Page Objects                        │
│       ↓                              │
│  Selenium WebDriver                  │
└──────────────────────────────────────┘
```

**Dependency Injection:** Projekt używa **PicoContainer** (`cucumber-picocontainer`) do wstrzykiwania zależności między step definitions.

---

## 9. Diagram Architektury Całości

```
                    ┌─────────────────────────┐
                    │   sdet-lab-parent       │
                    │   (Maven Aggregator)    │
                    └──────┬────────┬─────────┘
                           │        │
              ┌────────────┴┐  ┌───┴──────────────┐
              │   core      │  │    ui-tests       │
              │  (JUnit 5)  │  │  (Selenium +      │
              │             │  │   Cucumber +      │
              │ Calculator  │  │   PicoContainer)  │
              └─────────────┘  └───┬──────────────┘
                                   │
                    ┌──────────────┴──────────────┐
                    │  Page Object Model          │
                    │  ┌────────┐ ┌────────────┐  │
                    │  │ Login  │ │  Shopping  │  │
                    │  │ Feature│ │  Feature   │  │
                    │  └────────┘ └────────────┘  │
                    └─────────────────────────────┘

                           ┌─────────────────┐
                           │   api-tests     │
                           │  (Rest Assured  │
                           │   + JUnit 5)    │
                           │                 │
                           │  JSONPlaceholder│
                           │  (Mock API)     │
                           └─────────────────┘
```

---

## 10. Uwagi i Rekomendacje

### Mocne strony
- **Czysta modularność** – każdy poziom testów w osobnym module Maven
- **Nowoczesna Java** – wykorzystanie sealed interfaces, records, pattern matching (Java 21)
- **BDD** – Cucumber z Gherkin umożliwia współpracę z biznesem
- **Thread-safe WebDriver** – ThreadLocal w DriverManager

### Obszary do poprawy
1. **Page Objects są puste** – pliki [`BasePage`](ui-tests/src/test/java/com/sdet/ui/pages/BasePage.java), [`LoginPage`](ui-tests/src/test/java/com/sdet/ui/pages/LoginPage.java), [`InventoryPage`](ui-tests/src/test/java/com/sdet/ui/pages/InventoryPage.java), [`CartPage`](ui-tests/src/test/java/com/sdet/ui/pages/CartPage.java) zawierają tylko deklarację pakietu – wymagają implementacji
2. **Brak modułu integration-tests** – brak testów end-to-end łączących UI z API
3. **Hardcoded ChromeDriver** – warto rozważyć użycie Selenium Manager lub WebDriverManager
4. **Brak raportów** – nie skonfigurowano Cucumber report plugin ani Allure
5. **Brak CI/CD** – `.bitbucket-pipelines.yml` istnieje, ale wymaga walidacji konfiguracji

---

## 11. Uruchamianie Testów

```bash
# Budowanie całego projektu
mvn clean install

# Testy jednostkowe (core)
mvn test -pl core

# Testy API
mvn test -pl api-tests

# Testy UI – JUnit standalone
mvn test -pl ui-tests -Dtest=LoginTest

# Testy UI – Cucumber
mvn test -pl ui-tests -Dcucumber.filter.tags="@smoke"

# Wszystkie testy z reportem
mvn verify -pl core,api-tests,ui-tests
```

---

*Dokument wygenerowany: 2026-05-05*
