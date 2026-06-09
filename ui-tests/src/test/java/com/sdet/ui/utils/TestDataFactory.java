package com.sdet.ui.utils;

import com.github.javafaker.Faker;
import com.sdet.ui.model.CheckoutData;
import com.sdet.ui.model.SauceDemoUser;

import java.util.Arrays;
import java.util.Locale;

public class TestDataFactory {

    private static final String SHARED_PASSWORD = "secret_sauce";
    private static final Faker faker = new Faker(Locale.ENGLISH);

    public static SauceDemoUser userForRole(String role) {
        SauceDemoUser.Role matched = Arrays.stream(SauceDemoUser.Role.values())
                .filter(r -> r.name().equalsIgnoreCase(role)
                        || r.username().equalsIgnoreCase(role))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown SauceDemo role: " + role));

        return new SauceDemoUser(matched.username(), SHARED_PASSWORD, matched.name().toLowerCase());
    }

    public static SauceDemoUser userForRole(SauceDemoUser.Role role) {
        return new SauceDemoUser(role.username(), SHARED_PASSWORD, role.name().toLowerCase());
    }

    public static CheckoutData randomCheckoutData() {
        return new CheckoutData(
                faker.name().firstName(),
                faker.name().lastName(),
                faker.address().zipCode()
        );
    }
}
