package com.saucedemo.hooks;

import com.saucedemo.config.ConfigManager;
import com.saucedemo.core.DriverFactory;
import com.saucedemo.core.WaitHelper;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import io.qameta.allure.Allure;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.ByteArrayInputStream;
import java.time.Duration;

/**
 * Cucumber scenario lifecycle hooks for WebDriver initialization,
 * failure screenshot capture, and thread-safe teardown.
 */
public class Hooks {

    private static final Logger log = LoggerFactory.getLogger(Hooks.class);

    @Before
    public void setUp(Scenario scenario) {
        log.info("Starting scenario: '{}' [tags={}]", scenario.getName(), scenario.getSourceTagNames());
        DriverFactory.initDriver();
    }

    @After
    public void tearDown(Scenario scenario) {
        try {
            if (scenario.isFailed()) {
                log.error("Scenario failed: '{}'. Capturing screenshot.", scenario.getName());
                attachFailureScreenshot(scenario);
            } else {
                log.info("Scenario passed: '{}'", scenario.getName());
            }
            pauseBeforeQuitIfConfigured();
        } finally {
            DriverFactory.quitDriver();
        }
    }

    private void pauseBeforeQuitIfConfigured() {
        int delaySeconds = ConfigManager.getTeardownDelaySeconds();
        if (ConfigManager.isHeadless() || delaySeconds <= 0) {
            return;
        }
        try {
            WebDriver driver = DriverFactory.getDriver();
            log.info("Pausing {} second(s) before closing browser", delaySeconds);
            new WaitHelper(driver).pauseForObservation(Duration.ofSeconds(delaySeconds));
        } catch (IllegalStateException e) {
            // Driver failed to initialize during @Before; nothing to pause on.
        }
    }

    private void attachFailureScreenshot(Scenario scenario) {
        try {
            WebDriver driver = DriverFactory.getDriver();
            if (driver instanceof TakesScreenshot screenshotTaker) {
                byte[] screenshot = screenshotTaker.getScreenshotAs(OutputType.BYTES);
                scenario.attach(screenshot, "image/png", scenario.getName());
                Allure.addAttachment(
                        "Failure Screenshot - " + scenario.getName(),
                        "image/png",
                        new ByteArrayInputStream(screenshot),
                        ".png"
                );
            }
        } catch (Exception e) {
            log.warn("Failed to capture failure screenshot for scenario: '{}'", scenario.getName(), e);
        }
    }
}
