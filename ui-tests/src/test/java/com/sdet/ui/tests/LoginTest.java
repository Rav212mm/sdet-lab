package com.sdet.ui.tests;

import com.sdet.ui.pages.LoginPage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import static org.junit.jupiter.api.Assertions.assertTrue;

class LoginTest {

    private WebDriver driver;
    private LoginPage loginPage; // To jest nasza nowa klasa Page Object

    @BeforeEach
    void setUp() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless=new");
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--disable-gpu");
        options.addArguments("--window-size=1920,1080");
        driver = new ChromeDriver(options);

        // TA LINIA JEST KLUCZOWA - musi tu być!
        loginPage = new LoginPage(driver);
    }

    @Test
    void shouldLoginSuccessfullyWithValidCredentials() {
        // 1. Otwarcie strony (możesz to też przenieść do BasePage w przyszłości)
        driver.get(com.sdet.ui.utils.ConfigReader.getProperty("baseUrl"));

        // 2. Wykonanie akcji biznesowej za pomocą Page Object
        // Zauważ: Test nie wie o istnieniu ID przycisków ani pól tekstowych!
        loginPage.login("standard_user", "secret_sauce");

        // 3. Weryfikacja (Assertion)
        // Sprawdzamy, czy po zalogowaniu URL zawiera 'inventory.html'
        String currentUrl = driver.getCurrentUrl();
        assertTrue(currentUrl.contains("inventory.html"),
                "Login failed! Expected URL to contain 'inventory.html' but was: " + currentUrl);
    }

    @AfterEach
    void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
