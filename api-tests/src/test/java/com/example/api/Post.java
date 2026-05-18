package com.example.api;

import com.fasterxml.jackson.annotation.JsonProperty;

public record Post(
        @JsonProperty("id")     int id,
        @JsonProperty("title")  String title,
        @JsonProperty("body")   String body,
        @JsonProperty("userId") int userId
) {}