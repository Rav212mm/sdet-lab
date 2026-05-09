package com.sdetlab.uitests;

import com.sdet.ui.utils.ConfigReader;
import com.sdet.ui.utils.DriverManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class SauceDemoTitleTest {

    @Test
    void testPageTitleContainsSwagLabs() {
        DriverManager.getDriver().get(ConfigReader.getProperty("baseUrl"));

        var pageTitle = DriverManager.getDriver().getTitle();

        assertTrue(pageTitle.contains("Swag Labs"),
                () -> "Oczekiwano, że tytuł będzie zawierał 'Swag Labs', ale otrzymano: " + pageTitle);
    }

    @AfterEach
    void tearDown() {
        DriverManager.quitDriver();
    }
}
