package com.sdet.ui.steps;

import com.sdet.ui.pages.SearchPage;
import com.sdet.ui.utils.DriverManager;
import io.cucumber.java.en.Then;
import io.qameta.allure.Step;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class SearchSteps {

    @Step("Verify product '{productName}' is visible in inventory")
    @Then("the product {string} should be visible in the inventory")
    public void productShouldBeVisibleInInventory(String productName) {
        SearchPage searchPage = new SearchPage(DriverManager.getDriver());
        assertTrue(searchPage.isProductVisible(productName),
                "Product '" + productName + "' was not found in the inventory");
    }
}