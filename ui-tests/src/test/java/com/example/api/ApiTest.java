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
}
