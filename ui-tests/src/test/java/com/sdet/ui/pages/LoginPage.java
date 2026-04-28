package com.sdet.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginPage extends BasePage {

    // Definiujemy lokalizatory (Locators) - to jest serce POM!
    private final By usernameField = By.id("user-name");
    private final By passwordField = By.id("password");
    private final By loginButton = By.id("login-button");

    public LoginPage(WebDriver driver) {
        super(driver); // Przekazuje driver do klasy BasePage
    }

    // Metody pomocnicze dla kroków testowych
    public void enterUsername(String username) {
        type(usernameField, username);
    }

    public void enterPassword(String password) {
        type(passwordField, password);
    }

    public void clickLoginButton() {
        click(loginButton);
    }

    // Akcja biznesowa: Logowanie
    public void login(String user, String pass) {
        type(usernameField, user);
        type(passwordField, pass);
        click(loginButton);




    }

    public String getErrorMessage() {
        By errorMessageLocator = By.cssSelector("h3[data-test='error']");
        return getText(errorMessageLocator);
    }
}

