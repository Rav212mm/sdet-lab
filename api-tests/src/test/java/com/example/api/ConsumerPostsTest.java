package com.example.api;

import au.com.dius.pact.consumer.MockServer;
import au.com.dius.pact.consumer.dsl.PactDslJsonBody;
import au.com.dius.pact.consumer.dsl.PactDslWithProvider;
import au.com.dius.pact.consumer.junit5.PactConsumerTestExt;
import au.com.dius.pact.consumer.junit5.PactTestFor;
import au.com.dius.pact.core.model.PactSpecVersion;
import au.com.dius.pact.core.model.RequestResponsePact;
import au.com.dius.pact.core.model.annotations.Pact;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(PactConsumerTestExt.class)
@PactTestFor(providerName = "JSONPlaceholder", pactVersion = PactSpecVersion.V3)
public class ConsumerPostsTest {

    // Kontrakt 1: GET /posts/1 zwraca obiekt z 4 polami
    @Pact(consumer = "Consumer")
    public RequestResponsePact getPostById(PactDslWithProvider builder) {
        return builder
                .given("post with id 1 exists")
                .uponReceiving("GET /posts/1")
                .path("/posts/1")
                .method("GET")
                .willRespondWith()
                .status(200)
                .body(new PactDslJsonBody()
                        .integerType("id", 1)
                        .stringType("title", "sunt aut facere repellat")
                        .stringType("body", "quia et suscipit")
                        .integerType("userId", 1))
                .toPact();
    }

    @Test
    @PactTestFor(pactMethod = "getPostById")
    void shouldGetPostById(MockServer mockServer) {
        Response response = RestAssured.given()
                .baseUri(mockServer.getUrl())
                .when().get("/posts/1")
                .then().statusCode(200)
                .extract().response();

        assertThat(response.jsonPath().getInt("id")).isEqualTo(1);
        assertThat(response.jsonPath().getString("title")).isNotEmpty();
        assertThat(response.jsonPath().getString("body")).isNotEmpty();
        assertThat(response.jsonPath().getInt("userId")).isPositive();
    }

    // Kontrakt 2: POST /posts tworzy nowy post i zwraca 201 z id
    @Pact(consumer = "Consumer")
    public RequestResponsePact createPost(PactDslWithProvider builder) {
        return builder
                .uponReceiving("POST /posts")
                .path("/posts")
                .method("POST")
                .matchHeader("Content-Type", "application/json.*", "application/json; charset=UTF-8")
                .body(new PactDslJsonBody()
                        .stringType("title", "My new post")
                        .stringType("body", "This is a test post")
                        .integerType("userId", 1))
                .willRespondWith()
                .status(201)
                .body(new PactDslJsonBody()
                        .integerType("id", 101)
                        .stringType("title", "My new post"))
                .toPact();
    }

    @Test
    @PactTestFor(pactMethod = "createPost")
    void shouldCreatePost(MockServer mockServer) {
        String requestBody = """
                {"title":"My new post","body":"This is a test post","userId":1}
                """;

        Response response = RestAssured.given()
                .baseUri(mockServer.getUrl())
                .header("Content-Type", "application/json; charset=UTF-8")
                .body(requestBody)
                .when().post("/posts")
                .then().statusCode(201)
                .extract().response();

        assertThat(response.jsonPath().getInt("id")).isPositive();
        assertThat(response.jsonPath().getString("title")).isNotEmpty();
    }
}
