package com.sdet.ui.model;

public record SauceDemoUser(String username, String password, String role) {

    public enum Role {
        STANDARD("standard_user"),
        LOCKED("locked_out_user"),
        PROBLEM("problem_user"),
        PERFORMANCE_GLITCH("performance_glitch_user"),
        ERROR("error_user"),
        VISUAL("visual_user");

        private final String username;

        Role(String username) {
            this.username = username;
        }

        public String username() {
            return username;
        }
    }
}
