package com.example.api;

import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;
import io.restassured.http.ContentType;
import org.hamcrest.Matchers;
import io.restassured.response.Response;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;

/**
 * REST API tests using Rest Assured against JSONPlaceholder (<a href="https://jsonplaceholder.typicode.com">jsonplaceholder.typicode.com</a>).
 * Covers: status code validation, response body content, and JSON schema field presence.
 */
public class ApiTest {

    private static RequestSpecification requestSpec;
    private static ResponseSpecification responseSpec;

    @BeforeAll
    static void setup() {
        requestSpec = new RequestSpecBuilder()
                .setBaseUri("https://jsonplaceholder.typicode.com")
                .setContentType(ContentType.JSON)
                .addFilter(new AllureRestAssured())
                .build();

        responseSpec = new ResponseSpecBuilder()
                .expectStatusCode(200)
                .expectResponseTime(Matchers.lessThan(3000L))
                .build();
    }

    @Test
    void shouldGetPosts() {
        Response response = RestAssured.given(requestSpec)
                .when().get("/posts")
                .then().spec(responseSpec)
                .extract().response();
        assertThat(response.jsonPath().getList("id")).isNotEmpty();
    }

    @Test
    void shouldGetPostById() {
        Response response = RestAssured.given(requestSpec)
                .when().get("/posts/1")
                .then().spec(responseSpec)
                .extract().response();
        assertThat(response.jsonPath().getString("title"))
                .contains("sunt aut facere repellat");
    }

    @Test
    void shouldValidatePostSchema() {
        RestAssured.given(requestSpec)
                .when().get("/posts/1")
                .then().spec(responseSpec)
                .body(matchesJsonSchemaInClasspath("schema/post-schema.json"));
    }

    @Test
    void shouldCreateUser() {
        String requestBody = "{ \"name\": \"Jan Kowalski\", \"job\": \"SDET\" }";

        Response response = RestAssured.given(requestSpec)
                .body(requestBody)
                .when().post("/users")
                .then()
                .statusCode(201)
                .extract().response();

        assertThat(response.jsonPath().getString("id")).isNotNull();
    }

    @Test
    void shouldUpdateUser() {
        String requestBody = "{ \"name\": \"Jan Nowak\", \"job\": \"Senior SDET\" }";

        Response response = RestAssured.given(requestSpec)
                .body(requestBody)
                .when().put("/users/2")
                .then().spec(responseSpec)
                .extract().response();

        assertThat(response.jsonPath().getString("name")).isEqualTo("Jan Nowak");
    }

    @Test
    void shouldDeleteUser() {
        // JSONPlaceholder returns 200 (not 204) for DELETE
        RestAssured.given(requestSpec)
                .when().delete("/users/2")
                .then().spec(responseSpec);
    }

}
