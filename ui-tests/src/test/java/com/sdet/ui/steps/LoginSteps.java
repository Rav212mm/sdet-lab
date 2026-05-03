package com.sdet.ui.steps;

import com.sdet.ui.pages.LoginPage;
import com.sdet.ui.utils.ConfigReader;
import com.sdet.ui.utils.DriverManager;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.junit.jupiter.api.Assertions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class LoginSteps {

    private final CommonSteps commonSteps;

    public LoginSteps(CommonSteps commonSteps) {
        this.commonSteps = commonSteps;
    }

    @When("the user enters valid username {string} and password {string}")
    public void theUserEntersValidUsernameAndPassword(String username, String password) {
        commonSteps.getLoginPage().enterUsername(username);
        commonSteps.getLoginPage().enterPassword(password);
        commonSteps.getLoginPage().clickLoginButton();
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
        commonSteps.getLoginPage().enterUsername(username);
        commonSteps.getLoginPage().enterPassword(password);
        commonSteps.getLoginPage().clickLoginButton();
    }

    @Then("the user should see error message {string}")
    public void theUserShouldSeeErrorMessage(String errorMessage) {
        String actualErrorMessage = commonSteps.getLoginPage().getErrorMessage();
        Assertions.assertEquals(errorMessage, actualErrorMessage);
    }
}