package com.sdetlab.api;

import io.restassured.response.Response;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static com.sdetlab.api.ApiSpecifications.createdSpec;
import static com.sdetlab.api.ApiSpecifications.requestSpec;
import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;

@Tag("api")
@Tag("smoke")
public class PostTest {

    @Test
    void shouldCreatePost() {
        String requestBody = """
            {
                "title": "My new post",
                "body": "This is a test post",
                "userId": 1
            }
            """;

        Response response = given(requestSpec())
            .body(requestBody)
            .when().post("/posts")
            .then().spec(createdSpec())
            .extract().response();

        assertThat(response.jsonPath().getInt("id")).isGreaterThan(0);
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

        Response response = given(requestSpec())
            .body(requestBody)
            .when().post("/posts")
            .then().spec(createdSpec())
            .extract().response();

        assertThat(response.jsonPath().getInt("id")).isGreaterThan(0);
        assertThat(response.jsonPath().getString("title")).isNotNull();
    }
}
