package com.sdet.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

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
                item.findElement(By.tagName("button")).click();
                return;
            }
        }
        throw new RuntimeException("Product not found: " + productName);
    }

    public int getCartItemCount() {
        List<WebElement> badges = driver.findElements(cartBadge);
        if (badges.isEmpty()) {
            return 0;
        }
        waitForVisibility(cartBadge);
        return Integer.parseInt(driver.findElement(cartBadge).getText());
    }

    public void goToCart() {
        click(By.className("shopping_cart_link"));
    }

    public List<WebElement> getCartItems() {
        waitForVisibility(By.className("cart_item"));
        return driver.findElements(By.className("cart_item"));
    }

    public double getTotalPrice() {
        String[] parts = getText(By.className("summary_subtotal_label")).split("\\$");
        if (parts.length < 2) throw new RuntimeException("Unexpected price format in summary_subtotal_label");
        return Double.parseDouble(parts[1]);
    }
}
