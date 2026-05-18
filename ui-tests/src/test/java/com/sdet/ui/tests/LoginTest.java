package com.sdet.ui.tests;

import com.sdet.ui.pages.LoginPage;
import com.sdet.ui.utils.ConfigReader;
import com.sdet.ui.utils.DriverManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

@Tag("ui")
@Tag("smoke")
class LoginTest {

    private LoginPage loginPage;

    @BeforeEach
    void setUp() {
        DriverManager.getDriver().get(ConfigReader.getProperty("baseUrl"));
        loginPage = new LoginPage(DriverManager.getDriver());
    }

    @Test
    void shouldLoginSuccessfullyWithValidCredentials() {
        loginPage.login("standard_user", "secret_sauce");

        String currentUrl = DriverManager.getDriver().getCurrentUrl();
        assertTrue(currentUrl.contains("inventory.html"),
                "Login failed! Expected URL to contain 'inventory.html' but was: " + currentUrl);
    }

    @AfterEach
    void tearDown() {
        DriverManager.quitDriver();
    }
}
