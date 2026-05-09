package com.example.api;

import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;

public class PostTest {

    @BeforeAll
    static void setup() {
        RestAssured.baseURI = "https://jsonplaceholder.typicode.com";
        RestAssured.filters(new AllureRestAssured());
    }

    @Test
    void shouldCreatePost() {
        String requestBody = """
            {
                "title": "My new post",
                "body": "This is a test post",
                "userId": 1
            }
            """;

        Response response = given()
            .header("Content-Type", "application/json")
            .body(requestBody)
            .when().post("/posts")
            .then()
            .statusCode(201)
            .extract().response();

        // Sprawdź, czy ID się wygenerowało
        Integer postId = response.jsonPath().getInt("id");
        assertThat(postId).isGreaterThan(0);
    }

    @Test
    void shouldValidatePostSchema() {
        String requestBody = """
            {
                "title": "Test post",
                "body": "Body",
                "userId": 1
            }
            """;

        Response response = given()
            .header("Content-Type", "application/json")
            .body(requestBody)
            .when().post("/posts")
            .then()
            .statusCode(201)
            .extract().response();

        assertThat(response.jsonPath().getInt("id")).isGreaterThan(0);
        assertThat(response.jsonPath().getString("title")).isNotNull();
    }
}