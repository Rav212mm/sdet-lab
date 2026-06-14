package com.sdet.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;
import java.util.stream.Collectors;

public class InventoryPage extends BasePage {

    private final By cartBadge = By.className("shopping_cart_badge");
    private final By inventoryItems = By.className("inventory_item");

    public InventoryPage(WebDriver driver) {
        super(driver);
    }

    public void addProductToCart(String productName) {
        waitForVisibility(inventoryItems);
        List<WebElement> items = driver.findElements(inventoryItems);
        for (WebElement item : items) {
            String name = item.findElement(By.className("inventory_item_name")).getText();
            if (name.equals(productName)) {
                WebElement button = item.findElement(By.tagName("button"));
                ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].click();", button);
                // Re-locate via XPath to avoid stale element reference after DOM update
                By removeBtn = By.xpath(
                    "//div[contains(@class,'inventory_item')]" +
                    "[.//div[contains(@class,'inventory_item_name') and text()='" + productName + "']]" +
                    "//button[text()='Remove']"
                );
                try {
                    wait.until(ExpectedConditions.presenceOfElementLocated(removeBtn));
                } catch (TimeoutException ignored) {
                    // known-bug: some users (e.g. problem_user) cannot add items to cart
                }
                return;
            }
        }
        throw new RuntimeException("Product not found: " + productName);
    }

    public int getCartItemCount() {
        try {
            waitForVisibility(cartBadge);
            return Integer.parseInt(driver.findElement(cartBadge).getText());
        } catch (TimeoutException e) {
            return 0;
        }
    }

    public void goToCart() {
        // Already on the cart page — avoid a redundant click that could land us back here mid-render
        if (driver.getCurrentUrl().contains("cart.html")) {
            return;
        }
        click(By.className("shopping_cart_link"));
        // Wait for the actual navigation before callers query .cart_item, otherwise a slow
        // SPA transition leaves us on the inventory page and the element wait times out (flaky)
        wait.until(ExpectedConditions.urlContains("cart.html"));
    }

    public List<WebElement> getCartItems() {
        waitForVisibility(By.cssSelector(".cart_item"));
        return driver.findElements(By.cssSelector(".cart_item"));
    }

    public double getTotalPrice() {
        // Wait for cart items to be present
        waitForVisibility(By.cssSelector(".cart_item"));
        
        // Extract all price elements using data-test attribute
        List<WebElement> priceElements = driver.findElements(By.cssSelector("[data-test='inventory-item-price']"));
        
        return priceElements.stream()
                .mapToDouble(el -> Double.parseDouble(el.getText().replace("$", "").trim()))
                .sum();
    }
}