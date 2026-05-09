# Plan M2 — Czerwiec 2026

> Cel ogólny: przejście od "testy działają" do "testy są maintainable i raportowane".
> Focus na jakości kodu testowego, raportowaniu i zaawansowanych wzorcach SDET.

---

## Tydzień 5 — Allure Reports + Test Data
**Daty:** 12–18 maja 2026

### Krok 1 — Dodaj zależności Allure do `pom.xml`
- W module `ui-tests` dodaj:
  - `allure-cucumber7-jvm` (integracja z Cucumber)
  - `allure-maven` plugin (generowanie raportu przez `mvn allure:report`)
- W module `api-tests` dodaj:
  - `allure-rest-assured`
- Sprawdź kompatybilność wersji z aktualnym Rest Assured 5.4 i Cucumber 7

### Krok 2 — Podłącz Allure do Cucumber (UI)
- W `CucumberRunner` dodaj `AllureCucumber7Jvm` do listy pluginów
- Uruchom testy lokalnie i sprawdź czy katalog `allure-results/` się pojawia
- Upewnij się że nie koliduje z istniejącym HTML reportem Cucumber

### Krok 3 — Dodaj adnotacje do step definitions (UI)
- W każdej klasie `*Steps.java` otaguj metody adnotacją `@Step("opis kroku")`
- W `Hooks.java` dołącz screenshot do raportu przy failu przez `Allure.addAttachment()`
- Przetestuj: celowo zepsuty test powinien mieć screenshot w raporcie Allure

### Krok 4 — Podłącz Allure do Rest Assured (API)
- Dodaj `AllureRestAssured` filter do `RequestSpecBuilder`
- Każde zapytanie i odpowiedź HTTP powinny być widoczne w raporcie jako kroki
- Przetestuj: uruchom `api-tests` i sprawdź `allure-results/`

### Krok 5 — Wydziel dane testowe do pliku JSON
- Utwórz `ui-tests/src/test/resources/testdata/users.json` z danymi logowania
  ```json
  [
    { "username": "standard_user", "password": "secret_sauce", "role": "standard" },
    { "username": "locked_out_user", "password": "secret_sauce", "role": "locked" }
  ]
  ```
- Utwórz klasę `TestDataLoader` wczytującą plik przez Jackson lub Gson
- Zastąp hardkodowane dane w `LoginSteps` wywołaniem `TestDataLoader`

### Krok 6 — Parametryzacja scenariuszy (Cucumber Scenario Outline)
- Przepisz scenariusz logowania na `Scenario Outline` z `Examples:` table
- Dodaj przypadki: poprawne dane, złe hasło, zablokowany user
- Sprawdź że Allure raport pokazuje każdy przykład jako osobny test

### Krok 7 — Weryfikacja i retrospektywa tygodnia
- Wygeneruj raport: `./mvnw allure:report` i otwórz `target/site/allure-maven-plugin/index.html`
- Sprawdź czy: kroki są opisane, screenshoty przy failach, historia buildów widoczna
- Zaktualizuj `RETRO_M1.md` — odhaczyć tydzień 5
- (Opcjonalnie) Post na LinkedIn z screenshotem raportu

---

## Tydzień 6 — Docker + Selenium Grid
**Daty:** 19–25 maja 2026

### Krok 1 — Zainstaluj Docker i docker-compose
- Sprawdź: `docker --version` i `docker compose version`
- Jeśli brak: zainstaluj Docker Desktop (Linux: `docker-compose` plugin)
- Przetestuj: `docker run hello-world`

### Krok 2 — Utwórz `docker-compose.yml` z Selenium Grid
- W katalogu głównym projektu utwórz `docker-compose.yml`:
  ```yaml
  services:
    selenium-hub:
      image: selenium/hub:4.20
      ports:
        - "4442:4442"
        - "4443:4443"
        - "4444:4444"
    chrome:
      image: selenium/node-chrome:4.20
      depends_on: [selenium-hub]
      environment:
        - SE_EVENT_BUS_HOST=selenium-hub
        - SE_EVENT_BUS_SUBSCRIBE_PORT=4443
        - SE_EVENT_BUS_PUBLISH_PORT=4442
  ```
- Uruchom: `docker compose up -d` i sprawdź Grid Console: `http://localhost:4444`

### Krok 3 — Rozszerz `DriverManager` o tryb zdalny
- Dodaj obsługę zmiennej środowiskowej `GRID_URL` w `DriverManager.java`:
  - Jeśli `GRID_URL` ustawiony → utwórz `RemoteWebDriver` z `ChromeOptions`
  - Jeśli brak → uruchom lokalny ChromeDriver (istniejące zachowanie)
- Nie duplikuj opcji — jeden punkt konfiguracji ChromeOptions

### Krok 4 — Przetestuj testy przez Grid lokalnie
- Ustaw `export GRID_URL=http://localhost:4444` i uruchom `./mvnw test -pl ui-tests`
- Sprawdź Grid Console — powinieneś widzieć aktywne sesje podczas testu
- Porównaj czas wykonania z trybem lokalnym

### Krok 5 — Zaktualizuj Bitbucket Pipelines
- W `bitbucket-pipelines.yml` dla etapu UI:
  - Dodaj serwis `selenium-hub` i `chrome` jako `services:`
  - Ustaw zmienną `GRID_URL` wskazującą na hub
  - Usuń instalację Chrome z apt-get (Grid ma własny Chrome)
- Wykonaj push i sprawdź czy build przechodzi zielony

### Krok 6 — Zaktualizuj GitHub Actions (opcjonalnie)
- Dodaj analogiczną konfigurację dla GitHub Actions (`services:` w workflow YAML)
- Sprawdź różnicę w składni między Bitbucket a GitHub Actions services

### Krok 7 — Weryfikacja i retrospektywa tygodnia
- Testy UI przechodzą przez Grid zarówno lokalnie jak i w CI
- Zaktualizuj `RETRO_M1.md` — odhaczyć tydzień 6
- (Opcjonalnie) Post na LinkedIn z architekturą Grid

---

## Tydzień 7 — Contract Testing (Pact)
**Daty:** 26 maja – 1 czerwca 2026

### Krok 1 — Zrozum concept przed kodowaniem
- Przeczytaj: czym różni się schema validation (format danych) od contract testing (zachowanie API)
- Consumer-Driven Contract: frontend definiuje co oczekuje, backend musi spełnić kontrakt
- Pact flow: Consumer test → pact file → Provider verification

### Krok 2 — Dodaj Pact do `api-tests/pom.xml`
- Dodaj zależność `pact-jvm-consumer-junit5` (Pact 4.x)
- Dodaj plugin `pact-jvm-provider-maven` do weryfikacji po stronie providera

### Krok 3 — Napisz Consumer test
- Utwórz `PostsConsumerTest.java` w `api-tests`:
  - Zdefiniuj oczekiwany kontrakt dla `GET /posts/1` (pola: `id`, `title`, `body`, `userId`)
  - Użyj `PactDslWithProvider` do opisania interakcji
  - Test stawi fake server Pact zamiast prawdziwego JSONPlaceholder
- Uruchom test — plik `target/pacts/Consumer-JSONPlaceholder.json` powinien się pojawić

### Krok 4 — Napisz Provider verification test
- Utwórz `JSONPlaceholderProviderTest.java`:
  - Wskaż na plik pact z poprzedniego kroku
  - Uruchom weryfikację przeciwko prawdziwemu `jsonplaceholder.typicode.com`
- Sprawdź czy provider spełnia kontrakt z consumer

### Krok 5 — Dodaj kontrakt dla POST `/posts`
- Rozszerz consumer test o interakcję `POST /posts` (request body + response)
- Zaktualizuj provider verification
- Sprawdź co się dzieje gdy provider zwróci inny status kod niż w kontrakcie

### Krok 6 — Integracja z CI (opcjonalna)
- Dodaj etap `contract-tests` do Bitbucket Pipelines po etapie `api-tests`
- Pact file może być artefaktem przesyłanym między etapami

### Krok 7 — Weryfikacja i retrospektywa tygodnia
- Napisz w komentarzu do `PostsConsumerTest`: jednozdaniowe wyjaśnienie różnicy schema vs contract
- Zaktualizuj `RETRO_M1.md` — odhaczyć tydzień 7
- (Opcjonalnie) Post na LinkedIn

---

## Tydzień 8 — Performance Testing (Gatling)
**Daty:** 2–8 czerwca 2026

### Krok 1 — Utwórz nowy moduł Maven `perf-tests`
- Dodaj `perf-tests/pom.xml` z Gatling 3.x i pluginem `gatling-maven-plugin`
- Zarejestruj moduł w głównym `pom.xml` (`<modules>`)
- Sprawdź: `./mvnw test -pl perf-tests` — powinno się zbudować (brak testów to OK)

### Krok 2 — Napisz pierwszy scenariusz Gatling
- Utwórz `src/gatling/scala/simulations/PostsSimulation.scala` (lub Java jeśli wolisz)
- Scenariusz: `GET /posts` z JSONPlaceholder
  - 1 użytkownik, 5 requestów — na start, żeby zobaczyć że działa
- Uruchom: `./mvnw gatling:test -pl perf-tests` i otwórz raport HTML

### Krok 3 — Rozszerz scenariusz do docelowego obciążenia
- Zmień konfigurację na:
  - 50 użytkowników, ramp-up 10 sekund, czas trwania 1 minuta
- Dodaj `GET /posts/{id}` z losowym id (1–100) jako drugi request w scenariuszu

### Krok 4 — Dodaj assertions wydajnościowe
- W scenariuszu zdefiniuj:
  - 95. percentyl czasu odpowiedzi < 1000 ms
  - Error rate < 1%
- Sprawdź: test powinien PASSować (JSONPlaceholder jest szybki)
- Sprawdź: co się dzieje gdy obniżysz próg np. do 50ms — test powinien FAILować

### Krok 5 — Artefakt raportu w Bitbucket Pipelines
- Dodaj etap `perf-tests` do pipeline (uruchamiaj po API tests)
- Skonfiguruj `artifacts:` żeby raport HTML z `target/gatling/` był dostępny po buildzie
- Wykonaj push i pobierz raport z artefaktów Bitbucket

### Krok 6 — (Opcjonalnie) Scenariusz CRUD
- Dodaj sekwencję: `POST /posts` → `PUT /posts/{id}` → `DELETE /posts/{id}`
- Użyj `feeder` lub `session` do przekazania `id` między requestami

### Krok 7 — Retrospektywa miesiąca M2 + Plan M3
- Utwórz `docs/RETRO_M2.md` z podsumowaniem miesiąca (wzoruj się na `RETRO_M1.md`)
- Wypełnij tabelę metryk: liczba testów, nowe narzędzia, liczba buildów
- Wstępny zarys M3: Kubernetes, Test Architecture, Tech Blog
- (Opcjonalnie) Post na LinkedIn podsumowujący M2

---

## Priorytety i zależności

```
Tydzień 5 (Allure)
    ↓
Tydzień 6 (Docker/Grid) ← wymaga Tygodnia 5 (Allure już musi działać w CI)
    ↓
Tydzień 7 (Pact)        ← niezależny od Grida, można robić równolegle z T6
    ↓
Tydzień 8 (Gatling)     ← niezależny, ale moduł Maven łatwiej dodać gdy reszta stabilna
```

## Umiejętności do zdobycia w M2

```
M1 (zrobione):   JUnit 5 · Selenium · Cucumber · Rest Assured · CI/CD (GH + BB)
                          ↓
M2 (cel):        Allure · Docker · Selenium Grid · Pact · Gatling
                          ↓
M3 (kierunek):   Kubernetes · Test Architecture · Mentoring · Tech Blog
```

---

*Data: 2026-05-09 | Autor: Rafal.Sabak*
