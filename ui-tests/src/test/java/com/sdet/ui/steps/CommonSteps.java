package com.sdet.ui.steps;

import com.sdet.ui.pages.InventoryPage;
import com.sdet.ui.pages.LoginPage;
import com.sdet.ui.utils.ConfigReader;
import com.sdet.ui.utils.DriverManager;
import io.cucumber.java.en.Given;
import io.qameta.allure.Step;
import org.openqa.selenium.WebDriver;

public class CommonSteps {

    private LoginPage loginPage;

    @Step("Navigate to SauceDemo login page")
    @Given("the user is on the SauceDemo login page")
    public void theUserIsOnTheSauceDemoLoginPage() {
        DriverManager.getDriver().manage().window().maximize();
        DriverManager.getDriver().get(ConfigReader.getProperty("baseUrl"));
        loginPage = new LoginPage(DriverManager.getDriver());
    }

    public LoginPage getLoginPage() {
        return loginPage;
    }

    private InventoryPage inventoryPage;

    public InventoryPage getInventoryPage() {
        if (inventoryPage == null) {
            inventoryPage = new InventoryPage(DriverManager.getDriver());
        }
        return inventoryPage;
    }
}