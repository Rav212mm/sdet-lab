package com.example.api;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * REST API tests using Rest Assured against JSONPlaceholder (<a href="https://jsonplaceholder.typicode.com">jsonplaceholder.typicode.com</a>).
 * Covers: status code validation, response body content, and JSON schema field presence.
 */
public class ApiTest {

    @BeforeAll
    static void setup() {
        RestAssured.baseURI = "https://jsonplaceholder.typicode.com";
    }

    // Verifies that GET /posts returns HTTP 200 and a non-empty list of post IDs
    @Test
    void shouldGetPosts() {
        Response response = RestAssured.get("/posts");
        assertThat(response.getStatusCode()).isEqualTo(200);
        assertThat(response.jsonPath().getList("id")).isNotEmpty();
    }

    // Verifies that GET /posts/1 returns HTTP 200 and the expected post title
    @Test
    void shouldGetPostById() {
        Response response = RestAssured.get("/posts/1");
        assertThat(response.getStatusCode()).isEqualTo(200);
        assertThat(response.jsonPath().getString("title"))
                .contains("sunt aut facere repellat");
    }

    // Verifies that GET /posts/1 response contains required fields: id and title
    @Test
    void shouldValidatePostSchema() {
        RestAssured.given()
                .when().get("/posts/1")
                .then()
                .body("$", org.hamcrest.Matchers.hasKey("id"))
                .body("title", org.hamcrest.Matchers.notNullValue())
                .statusCode(200);
    }

}
