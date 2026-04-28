package com.sdet.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;

public class BasePage {
    protected WebDriver driver;
    protected WebDriverWait wait;

    // Konstruktor: każda strona będzie potrzebowała drivera i czasu oczekiwania
    public BasePage(WebDriver driver) {
        this.driver = driver;
        // Ustawiamy standardowy czas oczekiwania na 10 sekund
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    // Metoda pomocnicza: Czekanie aż element będzie widoczny
    protected void waitForVisibility(By locator) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    // Metoda pomocnicza: Klikanie (z bezpiecznym czekaniem)
    protected void click(By locator) {
        wait.until(ExpectedConditions.elementToBeClickable(locator));
        driver.findElement(locator).click();
    }

    // Metoda pomocnicza: Wpisywanie tekstu
    protected void type(By locator, String text) {
        waitForVisibility(locator);
        driver.findElement(locator).clear();
        driver.findElement(locator).sendKeys(text);
    }

    // Metoda pomocnicza: Pobieranie tekstu
    protected String getText(By locator) {
        waitForVisibility(locator);
        return driver.findElement(locator).getText();
    }


    // Metoda pomocnicza: Pobieranie tytułu strony
    protected String getTitle() {
        return driver.getTitle();
    }
}
