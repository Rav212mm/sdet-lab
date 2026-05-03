package com.sdet.ui.steps;

import com.sdet.ui.pages.InventoryPage;
import com.sdet.ui.pages.LoginPage;
import com.sdet.ui.utils.DriverManager;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.junit.jupiter.api.Assertions;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

import java.util.List;
import java.util.Map;

public class ShoppingSteps {

    private LoginPage loginPage;
    private InventoryPage inventoryPage;

    private LoginPage getLoginPage() {
        if (loginPage == null) loginPage = new LoginPage(DriverManager.getDriver());
        return loginPage;
    }

    private InventoryPage getInventoryPage() {
        if (inventoryPage == null) inventoryPage = new InventoryPage(DriverManager.getDriver());
        return inventoryPage;
    }

    @When("the user logs in with username {string} and password {string}")
    public void userLogsIn(String username, String password) {
        getLoginPage().enterUsername(username);
        getLoginPage().enterPassword(password);
        getLoginPage().clickLoginButton();
    }

    @And("the user adds following products to cart:")
    public void addProductsToCart(io.cucumber.datatable.DataTable products) {
        List<Map<String, String>> productRows = products.asMaps();

        for (Map<String, String> row : productRows) {
            String productName = row.get("product_name");
            getInventoryPage().addProductToCart(productName);
        }
    }

    @Then("the cart should contain {int} items")
    public void verifyCartItemCount(int expectedCount) {
        int actualCount = getInventoryPage().getCartItemCount();
        Assertions.assertEquals(expectedCount, actualCount,
                "Expected cart item count: " + expectedCount + ", but was: " + actualCount);
    }

    @Then("the total price of items in cart should be {string}")
    public void verifyTotalPriceInCart(String expectedTotalPrice) {
        getInventoryPage().goToCart();
        double actualPrice = getInventoryPage().getTotalPrice();
        double expectedPrice = Double.parseDouble(expectedTotalPrice);
        Assertions.assertEquals(expectedPrice, actualPrice, 0.01,
                "Expected total price: " + expectedPrice + ", but was: " + actualPrice);
    }

    @Then("the product {string} should be visible in the cart")
    public void verifyProductInCart(String productName) {
        getInventoryPage().goToCart();
        List<WebElement> items = getInventoryPage().getCartItems();
        boolean isVisible = items.stream()
                .anyMatch(item -> item.findElement(By.className("inventory_item_name")).getText().equals(productName));
        
        Assertions.assertTrue(isVisible, "Product '" + productName + "' was not found in the cart");
    }
}
