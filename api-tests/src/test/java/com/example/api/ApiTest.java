package com.example.api;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static com.example.api.ApiSpecifications.createdSpec;
import static com.example.api.ApiSpecifications.okSpec;
import static com.example.api.ApiSpecifications.requestSpec;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.assertj.core.api.Assertions.assertThat;

@Tag("api")
@Tag("smoke")
public class ApiTest {

    @Test
    void shouldGetPosts() {
        Response response = RestAssured.given(requestSpec())
                .when().get("/posts")
                .then().spec(okSpec())
                .extract().response();
        assertThat(response.jsonPath().getList("id")).isNotEmpty();
    }

    @Test
    void shouldGetPostById() {
        Response response = RestAssured.given(requestSpec())
                .when().get("/posts/1")
                .then().spec(okSpec())
                .extract().response();
        assertThat(response.jsonPath().getString("title"))
                .contains("sunt aut facere repellat");
    }

    @Test
    void shouldValidatePostSchema() {
        RestAssured.given(requestSpec())
                .when().get("/posts/1")
                .then().spec(okSpec())
                .body(matchesJsonSchemaInClasspath("schemas/post-schema.json"));
    }

    @Test
    void shouldCreateUser() {
        String requestBody = "{ \"name\": \"Jan Kowalski\", \"job\": \"SDET\" }";

        Response response = RestAssured.given(requestSpec())
                .body(requestBody)
                .when().post("/users")
                .then().spec(createdSpec())
                .extract().response();

        assertThat(response.jsonPath().getString("id")).isNotNull();
    }

    @Test
    void shouldUpdateUser() {
        String requestBody = "{ \"name\": \"Jan Nowak\", \"job\": \"Senior SDET\" }";

        Response response = RestAssured.given(requestSpec())
                .body(requestBody)
                .when().put("/users/2")
                .then().spec(okSpec())
                .extract().response();

        assertThat(response.jsonPath().getString("name")).isEqualTo("Jan Nowak");
    }

    @Test
    void shouldDeleteUser() {
        // JSONPlaceholder returns 200 (not 204) for DELETE
        RestAssured.given(requestSpec())
                .when().delete("/users/2")
                .then().spec(okSpec());
    }
}
