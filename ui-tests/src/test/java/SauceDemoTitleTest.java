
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
        options.addArguments("--remote-allow-origins=*");
        options.addArguments("--headless=new");

        // Inicjalizacja sterownika (Selenium 4 używa Selenium Manager)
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