package com.saucedemo.core;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * Base class for all Page Objects and Page Components.
 * Provides synchronized Selenium actions without any assertions or Thread.sleep calls.
 */
public abstract class BasePage {

    protected final Logger log = LoggerFactory.getLogger(getClass());
    protected final WebDriver driver;
    protected final WaitHelper wait;

    protected BasePage() {
        this(DriverFactory.getDriver());
    }

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WaitHelper(driver);
    }

    protected void click(By locator) {
        log.debug("Clicking element located by: {}", locator);
        wait.waitForClickability(locator).click();
    }

    protected void type(By locator, String text) {
        log.debug("Typing into element located by: {}", locator);
        WebElement element = wait.waitForVisibility(locator);
        element.clear();
        element.sendKeys(text);
    }

    protected String getText(By locator) {
        return wait.waitForVisibility(locator).getText();
    }

    protected String getDomAttribute(By locator, String attributeName) {
        return wait.waitForPresence(locator).getDomAttribute(attributeName);
    }

    protected String getDomProperty(By locator, String propertyName) {
        return wait.waitForPresence(locator).getDomProperty(propertyName);
    }

    protected boolean isDisplayed(By locator) {
        try {
            return wait.waitForVisibility(locator).isDisplayed();
        } catch (TimeoutException | NoSuchElementException e) {
            return false;
        }
    }

    protected List<WebElement> findElements(By locator) {
        return wait.waitForAllVisible(locator);
    }

    protected void scrollIntoView(By locator) {
        WebElement element = wait.waitForPresence(locator);
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", element);
    }

    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    public String getPageTitle() {
        return driver.getTitle();
    }
}
