package com.example.api;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

// @JsonCreator potrzebne, bo Jackson nie wie jak użyć konstruktora rekordu bez adnotacji
public record Post(
        @JsonProperty("id")     int id,
        @JsonProperty("title")  String title,
        @JsonProperty("body")   String body,
        @JsonProperty("userId") int userId
) {
    @JsonCreator
    public Post {}
}