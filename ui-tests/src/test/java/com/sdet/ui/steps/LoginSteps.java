package com.sdet.ui.steps;

import com.sdet.ui.pages.LoginPage;
import com.sdet.ui.utils.ConfigReader;
import com.sdet.ui.utils.DriverManager;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.qameta.allure.Step;
import org.junit.jupiter.api.Assertions;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.ByteArrayInputStream;
import java.time.Duration;
import io.qameta.allure.Allure;

public class LoginSteps {

    private final CommonSteps commonSteps;

    public LoginSteps(CommonSteps commonSteps) {
        this.commonSteps = commonSteps;
    }

    @Step("Enter valid credentials: username={username}, password={password}")
    @When("the user enters valid username {string} and password {string}")
    public void theUserEntersValidUsernameAndPassword(String username, String password) {
        try {
        commonSteps.getLoginPage().enterUsername(username);
        commonSteps.getLoginPage().enterPassword(password);
        commonSteps.getLoginPage().clickLoginButton();
        } catch (Exception e) {
            // Zrób screenshot i dodaj do Allure
            byte[] screenshot = ((TakesScreenshot) DriverManager.getDriver()).getScreenshotAs(OutputType.BYTES);
            Allure.addAttachment("Screen after failed login", "image/png", new ByteArrayInputStream(screenshot), "png");
            throw e;
    }
    }

    @Step("Verify redirect to inventory page")
    @Then("the user should be redirected to the inventory page")
    public void theUserShouldBeRedirectedToTheInventoryPage() {
        try {
        new WebDriverWait(DriverManager.getDriver(), Duration.ofSeconds(10))
                .until(ExpectedConditions.urlContains("inventory.html"));
        String expectedUrl = ConfigReader.getProperty("baseUrl") + "inventory.html";
        Assertions.assertEquals(expectedUrl, DriverManager.getDriver().getCurrentUrl());
        } catch (Exception e) {
            byte[] screenshot = ((TakesScreenshot) DriverManager.getDriver()).getScreenshotAs(OutputType.BYTES);
            Allure.addAttachment("Screen after failed URL check", "image/png", new ByteArrayInputStream(screenshot), "png");
            throw e;
    }
    }

    @Step("Enter credentials: username={username}, password={password}")
    @When("the user enters username {string} and password {string}")
    public void theUserEntersUsernameAndPassword(String username, String password) {
        try {
        commonSteps.getLoginPage().enterUsername(username);
        commonSteps.getLoginPage().enterPassword(password);
        commonSteps.getLoginPage().clickLoginButton();
        } catch (Exception e) {
            byte[] screenshot = ((TakesScreenshot) DriverManager.getDriver()).getScreenshotAs(OutputType.BYTES);
            Allure.addAttachment("Screen after failed login", "image/png", new ByteArrayInputStream(screenshot), "png");
            throw e;
    }
    }

    @Step("Verify error message: {errorMessage}")
    @Then("the user should see error message {string}")
    public void theUserShouldSeeErrorMessage(String errorMessage) {
        try {
        String actualErrorMessage = commonSteps.getLoginPage().getErrorMessage();
        Assertions.assertEquals(errorMessage, actualErrorMessage);
        } catch (Exception e) {
            byte[] screenshot = ((TakesScreenshot) DriverManager.getDriver()).getScreenshotAs(OutputType.BYTES);
            Allure.addAttachment("Screen after failed error check", "image/png", new ByteArrayInputStream(screenshot), "png");
            throw e;
    }
}
}
