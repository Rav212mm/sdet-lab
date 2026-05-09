package com.sdet.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class CartPage extends BasePage {

    private final By cartItems = By.cssSelector(".cart_item");
    private final By checkoutButton = By.id("checkout");
    private final By continueShoppingButton = By.id("continue-shopping");

    public CartPage(WebDriver driver) {
        super(driver);
    }

    public boolean isCartEmpty() {
        try {
            waitForVisibility(cartItems);
            return driver.findElements(cartItems).isEmpty();
        } catch (Exception e) {
            return true;
        }
    }

    public void goToCheckout() {
        click(checkoutButton);
    }

    public void continueShopping() {
        click(continueShoppingButton);
    }

    public int getCartItemCount() {
        try {
            waitForVisibility(By.className("shopping_cart_badge"));
            return Integer.parseInt(driver.findElement(By.className("shopping_cart_badge")).getText());
        } catch (Exception e) {
            return 0;
        }
    }

    public double getTotalPrice() {
        // Wait for cart items to be present
        waitForVisibility(cartItems);
        
        // Extract all price elements using data-test attribute
        var priceElements = driver.findElements(By.cssSelector("[data-test='inventory-item-price']"));
        
        return priceElements.stream()
                .mapToDouble(el -> Double.parseDouble(el.getText().replace("$", "").trim()))
                .sum();
    }
}