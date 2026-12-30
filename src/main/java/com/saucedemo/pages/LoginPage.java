package com.saucedemo.pages;

import com.saucedemo.config.ConfigManager;
import com.saucedemo.core.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;

/**
 * Page Object representing the SauceDemo login page.
 */
public class LoginPage extends BasePage {

    private final By usernameInput = By.id("user-name");
    private final By passwordInput = By.id("password");
    private final By loginButton = By.id("login-button");
    private final By errorContainer = By.cssSelector("[data-test='error']");

    public LoginPage open() {
        String baseUrl = ConfigManager.getBaseUrl();
        log.info("Navigating to SauceDemo login page: {}", baseUrl);
        driver.get(baseUrl);
        wait.waitForPageLoad();
        return this;
    }

    public LoginPage enterUsername(String username) {
        type(usernameInput, username == null ? "" : username);
        return this;
    }

    public LoginPage enterPassword(String password) {
        type(passwordInput, password == null ? "" : password);
        return this;
    }

    public LoginPage clickLogin() {
        click(loginButton);
        return this;
    }

    public LoginPage loginAs(String username, String password) {
        log.info("Attempting login with username: '{}'", username);
        enterUsername(username);
        enterPassword(password);
        clickLogin();
        return this;
    }

    public String getErrorMessage() {
        return getText(errorContainer);
    }

    public boolean isErrorDisplayed() {
        return isDisplayed(errorContainer);
    }

    public boolean isLoaded() {
        wait.waitForPageLoad();
        return isDisplayed(usernameInput)
                && isDisplayed(passwordInput)
                && isDisplayed(loginButton);
    }

    public boolean waitForUrlToContain(String urlFraction) {
        try {
            return wait.waitForUrlContains(urlFraction);
        } catch (TimeoutException e) {
            return false;
        }
    }
}
