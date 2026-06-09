package com.sdet.ui.steps;

import com.sdet.ui.model.SauceDemoUser;
import com.sdet.ui.pages.LoginPage;
import com.sdet.ui.utils.ConfigReader;
import com.sdet.ui.utils.DriverManager;
import com.sdet.ui.utils.TestDataFactory;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.qameta.allure.Allure;
import io.qameta.allure.Step;
import org.junit.jupiter.api.Assertions;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.ByteArrayInputStream;
import java.time.Duration;

public class LoginSteps {

    private final CommonSteps commonSteps;

    public LoginSteps(CommonSteps commonSteps) {
        this.commonSteps = commonSteps;
    }

    @Step("Log in as role: {role}")
    @When("the user logs in as {string} role")
    public void theUserLogsInAsRole(String role) {
        SauceDemoUser user = TestDataFactory.userForRole(role);
        withScreenshotOnFailure("Screen after failed login", () -> {
            commonSteps.getLoginPage().enterUsername(user.username());
            commonSteps.getLoginPage().enterPassword(user.password());
            commonSteps.getLoginPage().clickLoginButton();
        });
    }

    @Step("Enter valid credentials: username={username}, password={password}")
    @When("the user enters valid username {string} and password {string}")
    public void theUserEntersValidUsernameAndPassword(String username, String password) {
        withScreenshotOnFailure("Screen after failed login", () -> {
            commonSteps.getLoginPage().enterUsername(username);
            commonSteps.getLoginPage().enterPassword(password);
            commonSteps.getLoginPage().clickLoginButton();
        });
    }

    @Step("Verify redirect to inventory page")
    @Then("the user should be redirected to the inventory page")
    public void theUserShouldBeRedirectedToTheInventoryPage() {
        withScreenshotOnFailure("Screen after failed URL check", () -> {
            new WebDriverWait(DriverManager.getDriver(), Duration.ofSeconds(10))
                    .until(ExpectedConditions.urlContains("inventory.html"));
            String expectedUrl = ConfigReader.getProperty("baseUrl") + "inventory.html";
            Assertions.assertEquals(expectedUrl, DriverManager.getDriver().getCurrentUrl());
        });
    }

    @Step("Enter credentials: username={username}, password={password}")
    @When("the user enters username {string} and password {string}")
    public void theUserEntersUsernameAndPassword(String username, String password) {
        withScreenshotOnFailure("Screen after failed login", () -> {
            commonSteps.getLoginPage().enterUsername(username);
            commonSteps.getLoginPage().enterPassword(password);
            commonSteps.getLoginPage().clickLoginButton();
        });
    }

    @Step("Verify error message: {errorMessage}")
    @Then("the user should see error message {string}")
    public void theUserShouldSeeErrorMessage(String errorMessage) {
        withScreenshotOnFailure("Screen after failed error check", () -> {
            String actualErrorMessage = commonSteps.getLoginPage().getErrorMessage();
            Assertions.assertEquals(errorMessage, actualErrorMessage);
        });
    }

    private void withScreenshotOnFailure(String attachmentName, Runnable action) {
        try {
            action.run();
        } catch (Exception e) {
            byte[] screenshot = ((TakesScreenshot) DriverManager.getDriver()).getScreenshotAs(OutputType.BYTES);
            Allure.addAttachment(attachmentName, "image/png", new ByteArrayInputStream(screenshot), "png");
            throw e;
        }
    }
}