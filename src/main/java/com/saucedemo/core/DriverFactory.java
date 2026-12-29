package com.saucedemo.core;

import com.saucedemo.config.ConfigManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;

/**
 * Thread-safe WebDriver lifecycle manager using ThreadLocal for parallel execution.
 */
public final class DriverFactory {

    private static final Logger log = LoggerFactory.getLogger(DriverFactory.class);
    private static final ThreadLocal<WebDriver> DRIVER_THREAD_LOCAL = new ThreadLocal<>();

    private DriverFactory() {
    }

    /**
     * Initializes a WebDriver instance for the current thread based on ConfigManager settings.
     */
    public static WebDriver initDriver() {
        if (DRIVER_THREAD_LOCAL.get() != null) {
            log.warn("WebDriver already initialized for thread '{}'; reusing existing instance",
                    Thread.currentThread().getName());
            return DRIVER_THREAD_LOCAL.get();
        }

        String browser = ConfigManager.getBrowser();
        boolean headless = ConfigManager.isHeadless();
        log.info("Initializing {} driver (headless={}) on thread '{}'",
                browser, headless, Thread.currentThread().getName());

        WebDriver driver = createDriver(browser, headless);
        configureTimeouts(driver);
        if (!headless) {
            driver.manage().window().maximize();
        }

        DRIVER_THREAD_LOCAL.set(driver);
        return driver;
    }

    /**
     * Returns the WebDriver bound to the current thread.
     */
    public static WebDriver getDriver() {
        WebDriver driver = DRIVER_THREAD_LOCAL.get();
        if (driver == null) {
            throw new IllegalStateException(
                    "WebDriver is not initialized for thread: " + Thread.currentThread().getName());
        }
        return driver;
    }

    /**
     * Quits the current thread's WebDriver and clears the ThreadLocal reference.
     */
    public static void quitDriver() {
        WebDriver driver = DRIVER_THREAD_LOCAL.get();
        if (driver == null) {
            return;
        }
        try {
            log.info("Quitting WebDriver on thread '{}'", Thread.currentThread().getName());
            driver.quit();
        } catch (Exception e) {
            log.error("Error while quitting WebDriver on thread '{}'", Thread.currentThread().getName(), e);
        } finally {
            DRIVER_THREAD_LOCAL.remove();
        }
    }

    private static WebDriver createDriver(String browser, boolean headless) {
        return switch (browser) {
            case "chrome" -> new ChromeDriver(buildChromeOptions(headless));
            case "firefox" -> new FirefoxDriver(buildFirefoxOptions(headless));
            case "edge" -> new EdgeDriver(buildEdgeOptions(headless));
            default -> throw new IllegalArgumentException("Unsupported browser: " + browser);
        };
    }

    private static ChromeOptions buildChromeOptions(boolean headless) {
        ChromeOptions options = new ChromeOptions();
        if (headless) {
            options.addArguments("--headless=new", "--no-sandbox", "--disable-dev-shm-usage", "--window-size=1920,1080");
        }
        return options;
    }

    private static FirefoxOptions buildFirefoxOptions(boolean headless) {
        FirefoxOptions options = new FirefoxOptions();
        if (headless) {
            options.addArguments("-headless", "--width=1920", "--height=1080");
        }
        return options;
    }

    private static EdgeOptions buildEdgeOptions(boolean headless) {
        EdgeOptions options = new EdgeOptions();
        if (headless) {
            options.addArguments("--headless=new", "--no-sandbox", "--disable-dev-shm-usage", "--window-size=1920,1080");
        }
        return options;
    }

    private static void configureTimeouts(WebDriver driver) {
        driver.manage().timeouts().implicitlyWait(Duration.ZERO);
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(ConfigManager.getPageLoadTimeoutSeconds()));
    }
}
