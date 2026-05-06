package com.sdet.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

public class SearchPage extends BasePage {

    private final By inventoryItems = By.className("inventory_item");

    public SearchPage(WebDriver driver) {
        super(driver);
    }

    public boolean isProductVisible(String productName) {
        waitForVisibility(inventoryItems);
        List<WebElement> items = driver.findElements(inventoryItems);
        return items.stream()
                .anyMatch(item -> item.findElement(By.className("inventory_item_name"))
                        .getText().equals(productName));
    }
}