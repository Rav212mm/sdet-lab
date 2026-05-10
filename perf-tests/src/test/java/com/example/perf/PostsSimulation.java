package com.example.perf;

import io.gatling.javaapi.core.*;
import io.gatling.javaapi.http.*;

import java.time.Duration;
import java.util.List;

import static io.gatling.javaapi.core.CoreDsl.*;
import static io.gatling.javaapi.http.HttpDsl.*;

public class PostsSimulation extends Simulation {

    private static final String SCENARIO = System.getProperty("scenario", "smoke");

    HttpProtocolBuilder httpProtocol = http
            .baseUrl("https://jsonplaceholder.typicode.com")
            .acceptHeader("application/json")
            .disableCaching();

    // Smoke: 1 user, 5 requests
    ScenarioBuilder smokeScenario = scenario("Posts Smoke")
            .repeat(5).on(
                    exec(http("GET /posts")
                            .get("/posts")
                            .check(status().is(200)))
            );

    // Load: users keep looping with 1s pause between requests
    ScenarioBuilder loadScenario = scenario("Posts Load")
            .forever().on(
                    exec(http("GET /posts")
                            .get("/posts")
                            .check(status().is(200)))
                    .pause(1)
            );

    List<Assertion> smokeAssertions = List.of(
            // każdy request z osobna: p95 < 2000ms (1 user, luz)
            forAll().responseTime().percentile(95).lt(2000),
            global().failedRequests().percent().lt(1.0)
    );

    List<Assertion> loadAssertions = List.of(
            // globalnie: p95 < 1000ms, błędy < 1%
            global().responseTime().percentile(95).lt(1000),
            global().failedRequests().percent().lt(1.0),
            // średni czas odpowiedzi < 500ms
            global().responseTime().mean().lt(500),
            // każdy endpoint z osobna: p95 < 1000ms
            forAll().responseTime().percentile(95).lt(1000),
            // minimalna przepustowość: co najmniej 10 req/s
            global().requestsPerSec().gt(10.0)
    );

    {
        PopulationBuilder injection = SCENARIO.equals("load")
                ? loadScenario.injectOpen(rampUsers(50).during(Duration.ofSeconds(10)))
                : smokeScenario.injectOpen(atOnceUsers(1));

        setUp(injection)
                .protocols(httpProtocol)
                .maxDuration(SCENARIO.equals("load") ? Duration.ofMinutes(1) : Duration.ofSeconds(30))
                .assertions(SCENARIO.equals("load") ? loadAssertions : smokeAssertions);
    }
}
