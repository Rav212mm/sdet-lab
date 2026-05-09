
package com.sdetlab.uitests;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import com.sdet.ui.utils.ConfigReader;

import static org.junit.jupiter.api.Assertions.assertTrue;

class SauceDemoTitleTest {

    private WebDriver driver;

    @BeforeEach
    void setUp() {
        // Konfiguracja opcji Chrome
        var options = new ChromeOptions();
        options.addArguments("--headless=new");
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--disable-gpu");
        options.addArguments("--window-size=1920,1080");
        driver = new ChromeDriver(options);
    }

    @Test
    void testPageTitleContainsSwagLabs() {
        // Nawigacja do strony
        driver.get(ConfigReader.getProperty("baseUrl"));

        // Pobranie tytułu strony
        var pageTitle = driver.getTitle();

        // Asercja - sprawdzenie czy tytuł zawiera 'Swag Labs'
        assertTrue(pageTitle.contains("Swag Labs"),
                () -> "Oczekiwano, że tytuł będzie zawierał 'Swag Labs', ale otrzymano: " + pageTitle);
    }

    @AfterEach
    void tearDown() {
        // Zamknięcie przeglądarki
        if (driver != null) {
            driver.quit();
        }
    }
}