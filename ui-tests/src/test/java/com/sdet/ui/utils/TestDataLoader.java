package com.sdet.ui.utils;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.File;
import java.util.List;

public class TestDataLoader {
    private static final ObjectMapper mapper = new ObjectMapper();

    public static List<User> loadUsersFromJson() throws Exception {
        File file = new File("src/test/resources/data/users.json");
        return mapper.readValue(file, mapper.getTypeFactory().constructCollectionType(List.class, User.class));
    }

    public static User findUserByRole(String role) throws Exception {
        return loadUsersFromJson().stream()
                .filter(u -> role.equals(u.getRole()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No user with role: " + role));
    }

    // Klasa wewnętrzna dla danych
    public static class User {
        private String username;
        private String password;
        private String role;

        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }

        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }

        public String getRole() { return role; }
        public void setRole(String role) { this.role = role; }
    }
}