package com.example.api;

import io.restassured.response.Response;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static com.example.api.ApiSpecifications.okSpec;
import static com.example.api.ApiSpecifications.requestSpec;
import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;

@Tag("api")
@Tag("smoke")
public class UpdateDeleteTest {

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

        Response response = given(requestSpec())
            .body(requestBody)
            .when().put("/posts/1")
            .then().spec(okSpec())
            .extract().response();

        assertThat(response.jsonPath().getString("title"))
            .as("PUT /posts/1 should return updated title")
            .isEqualTo("Updated title");
    }

    @Test
    void shouldDeletePost() {
        Response response = given(requestSpec())
            .when().delete("/posts/1")
            .then().statusCode(200)
            .extract().response();

        assertThat(response.asString().trim())
            .as("DELETE /posts/1 should return empty object")
            .isEqualTo("{}");
    }
}