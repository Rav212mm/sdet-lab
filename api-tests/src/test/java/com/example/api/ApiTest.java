package com.example.api;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

public class ApiTest {

    @BeforeAll
    static void setup() {
        RestAssured.baseURI = "https://jsonplaceholder.typicode.com";
    }

    @Test
    void shouldGetPosts() {
        Response response = RestAssured.get("/posts");
        assertThat(response.getStatusCode()).isEqualTo(200);
        assertThat(response.jsonPath().getList("id")).isNotEmpty();
    }

    @Test
    void shouldGetPostById() {
        Response response = RestAssured.get("/posts/1");
        assertThat(response.getStatusCode()).isEqualTo(200);
        assertThat(response.jsonPath().getString("title"))
                .contains("sunt aut facere repellat");
    }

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
