package com.sdet.ui.steps;

import com.sdet.ui.pages.LoginPage;
import com.sdet.ui.utils.ConfigReader;
import com.sdet.ui.utils.DriverManager;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.junit.jupiter.api.Assertions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class LoginSteps {

    private LoginPage loginPage;

    @Given("the user is on the SauceDemo login page")
    public void theUserIsOnTheSauceDemoLoginPage() {
        DriverManager.getDriver().manage().window().maximize();
        DriverManager.getDriver().get(ConfigReader.getProperty("baseUrl"));
        loginPage = new LoginPage(DriverManager.getDriver());
    }

    @When("the user enters valid username {string} and password {string}")
    public void theUserEntersValidUsernameAndPassword(String username, String password) {
        loginPage.enterUsername(username);
        loginPage.enterPassword(password);
        loginPage.clickLoginButton();
    }

    @Then("the user should be redirected to the inventory page")
    public void theUserShouldBeRedirectedToTheInventoryPage() {
        new WebDriverWait(DriverManager.getDriver(), Duration.ofSeconds(10))
                .until(ExpectedConditions.urlContains("inventory.html"));
        String expectedUrl = ConfigReader.getProperty("baseUrl") + "inventory.html";
        Assertions.assertEquals(expectedUrl, DriverManager.getDriver().getCurrentUrl());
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