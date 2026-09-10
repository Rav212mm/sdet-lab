package com.sdetlab.api;

import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Step;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.sdetlab.api.ApiSpecifications.okSpec;
import static com.sdetlab.api.ApiSpecifications.requestSpec;
import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.assertj.core.api.Assertions.assertThat;

@Feature("Rest Assured — zaawansowane techniki")
@org.junit.jupiter.api.Tag("api")
@org.junit.jupiter.api.Tag("regression")
class PostsAdvancedTest {

    @Test
    @Description("Deserializacja odpowiedzi do POJO — type-safe assertions bez jsonPath")
    void shouldDeserializePostToPojo() {
        Post post = fetchPost(1);

        assertThat(post.id()).isEqualTo(1);
        assertThat(post.userId()).isPositive();
        assertThat(post.title()).isNotBlank();
        assertThat(post.body()).isNotBlank();
    }

    @Test
    @Description("Query param _userId filtruje posty tylko jednego autora")
    void shouldFilterPostsByUserId() {
        List<Post> posts = given(requestSpec())
                .queryParam("userId", 1)
                .when().get("/posts")
                .then().spec(okSpec())
                .extract().jsonPath().getList("", Post.class);

        assertThat(posts).isNotEmpty();
        assertThat(posts).allMatch(p -> p.userId() == 1);
    }

    @Test
    @Description("Query param _limit ogranicza liczbę zwróconych postów")
    void shouldLimitResults() {
        List<Post> posts = given(requestSpec())
                .queryParam("_limit", 5)
                .when().get("/posts")
                .then().spec(okSpec())
                .extract().jsonPath().getList("", Post.class);

        assertThat(posts).hasSize(5);
    }

    @Test
    @Description("Chained request — id usera z /users użyte do filtrowania jego postów w /posts")
    void shouldChainUserToHisPosts() {
        // krok 1: pobierz pierwszego usera i wyciągnij jego id
        int userId = given(requestSpec())
                .when().get("/users")
                .then().spec(okSpec())
                .extract().jsonPath().getInt("[0].id");

        // krok 2: pobierz posty tego usera i sprawdź, że wszystkie do niego należą
        List<Post> posts = given(requestSpec())
                .queryParam("userId", userId)
                .when().get("/posts")
                .then().spec(okSpec())
                .extract().jsonPath().getList("", Post.class);

        assertThat(posts).isNotEmpty();
        assertThat(posts).allMatch(p -> p.userId() == userId);
    }

    @Test
    @Description("Strict JSON Schema — additionalProperties: false dla pojedynczego posta")
    void shouldMatchStrictPostSchema() {
        given(requestSpec())
                .when().get("/posts/1")
                .then().spec(okSpec())
                .body(matchesJsonSchemaInClasspath("schemas/post-schema.json"));
    }

    @Test
    @Description("Strict JSON Schema — walidacja tablicy postów ze strukturą każdego elementu")
    void shouldMatchPostsArraySchema() {
        given(requestSpec())
                .queryParam("_limit", 3)
                .when().get("/posts")
                .then().spec(okSpec())
                .body(matchesJsonSchemaInClasspath("schemas/posts-array-schema.json"));
    }

    @Step("Pobierz post o id={id}")
    private Post fetchPost(int id) {
        return given(requestSpec())
                .when().get("/posts/{id}", id)
                .then().spec(okSpec())
                .extract().as(Post.class);
    }

}
