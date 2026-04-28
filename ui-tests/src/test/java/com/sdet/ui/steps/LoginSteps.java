package com.sdet.steps;

import com.sdet.ui.pages.LoginPage; // Import Twojego Page Objecta
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.junit.jupiter.api.Assertions;

public class LoginSteps {

    // W prawdziwym frameworku Driver byłby zarządzany przez Dependency Injection,
    // ale na tym etapie nauki, zainicjalizuj go prosto, by zobaczyć efekt.
    private WebDriver driver;
    private LoginPage loginPage;

    @Given("the user is on the SauceDemo login page")
    public void theUserIsOnTheSauceDemoLoginPage() {
        // 1. Setup Drivera (użyj swojej metody z Tygodnia 2)
        driver = new ChromeDriver();
        driver.manage().window().maximize();

        // 2. Przejdź na stronę
        driver.get("https://www.saucedemo.com/");

        // 3. Zainicjalizuj Page Object
        loginPage = new LoginPage(driver);
    }

    @When("the user enters valid username {string} and password {string}")
    public void theUserEntersValidUsernameAndPassword(String username, String password) {
        // Wywołujemy metody z Twojego Page Objecta!
        // To jest ten "most".
        loginPage.enterUsername(username);
        loginPage.enterPassword(password);
        loginPage.clickLoginButton();
    }

    @Then("the user should be redirected to the inventory page")
    public void theUserShouldBeRedirectedToTheInventoryPage() {
        // Sprawdzamy, czy URL się zmienił lub czy widoczny jest element strony Inventory
        String expectedUrl = "https://www.saucedemo.com/inventory.html";
        Assertions.assertEquals(expectedUrl, driver.getCurrentUrl());

        // Opcjonalnie: zamknij drivera po teście
        driver.quit();
    }

    @When("the user enters username {string} and password {string}")
    public void theUserEntersUsernameAndPassword(String username, String password) {
        loginPage.enterUsername(username);
        loginPage.enterPassword(password);
        loginPage.clickLoginButton();
    }

    @Then("the user should see error message {string}")
    public void theUserShouldSeeErrorMessage(String errorMessage) {
        String actualErrorMessage = loginPage.getErrorMessage();
        Assertions.assertEquals(errorMessage, actualErrorMessage);
    }
}
