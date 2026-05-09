package com.example.api;

import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;

public class UpdateDeleteTest {

    @BeforeAll
    static void setup() {
        RestAssured.baseURI = "https://jsonplaceholder.typicode.com";
        RestAssured.filters(new AllureRestAssured());
    }

    @Test
    void shouldUpdatePost() {
        String requestBody = """
            {
                "id": 1,
                "title": "Updated title",
                "body": "Updated body",
                "userId": 1
            }
            """;

        Response response = given()
            .header("Content-Type", "application/json")
            .body(requestBody)
            .when().put("/posts/1")
            .then()
            .statusCode(200)
            .extract().response();

        assertThat(response.jsonPath().getString("title")).isEqualTo("Updated title");
    }

    @Test
    void shouldDeletePost() {
        Response response = given()
            .when().delete("/posts/1")
            .then()
            .statusCode(200)
            .extract().response();

        // Sprawdź, czy odpowiedź jest pusta
        assertThat(response.asString().trim()).isEqualTo("{}");
    }
}