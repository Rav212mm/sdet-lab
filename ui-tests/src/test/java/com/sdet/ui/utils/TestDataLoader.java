package com.sdet.ui.utils;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.List;

public class TestDataLoader {
    private static final ObjectMapper mapper = new ObjectMapper();

    public static List<User> loadUsersFromJson() throws Exception {
        try (InputStream is = TestDataLoader.class.getClassLoader().getResourceAsStream("data/users.json")) {
            if (is == null) throw new FileNotFoundException("data/users.json not found on classpath");
            return mapper.readValue(is, mapper.getTypeFactory().constructCollectionType(List.class, User.class));
        }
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