package com.saucedemo.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Central configuration loader supporting environment-specific properties files
 * and JVM system property (-Dkey=value) overrides.
 */
public final class ConfigManager {

    private static final Logger log = LoggerFactory.getLogger(ConfigManager.class);
    private static final String DEFAULT_ENV = "qa";
    private static final Properties PROPERTIES = new Properties();

    static {
        loadProperties();
    }

    private ConfigManager() {
    }

    private static void loadProperties() {
        String env = System.getProperty("env", DEFAULT_ENV).trim().toLowerCase();
        String resourcePath = String.format("config/%s.properties", env);

        try (InputStream input = ConfigManager.class.getClassLoader().getResourceAsStream(resourcePath)) {
            if (input == null) {
                throw new IllegalStateException("Configuration file not found on classpath: " + resourcePath);
            }
            PROPERTIES.load(input);
            log.info("Loaded configuration from '{}' (env={})", resourcePath, env);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load configuration from: " + resourcePath, e);
        }
    }

    /**
     * Returns a configuration value by checking JVM system properties first,
     * then the loaded environment properties file.
     */
    public static String get(String key) {
        String systemValue = System.getProperty(key);
        if (systemValue != null && !systemValue.isBlank()) {
            return systemValue.trim();
        }
        String fileValue = PROPERTIES.getProperty(key);
        return fileValue != null ? fileValue.trim() : null;
    }

    /**
     * Returns a required configuration value or throws if missing/blank.
     */
    public static String getRequired(String key) {
        String value = get(key);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Missing required configuration property: " + key);
        }
        return value;
    }

    public static int getInt(String key, int defaultValue) {
        String value = get(key);
        if (value == null || value.isBlank()) {
            return defaultValue;
        }
        return Integer.parseInt(value);
    }

    public static boolean getBoolean(String key, boolean defaultValue) {
        String value = get(key);
        if (value == null || value.isBlank()) {
            return defaultValue;
        }
        return Boolean.parseBoolean(value);
    }

    public static String getBaseUrl() {
        return getRequired("base.url");
    }

    public static String getBrowser() {
        return getRequired("browser").toLowerCase();
    }

    public static boolean isHeadless() {
        return getBoolean("headless", false);
    }

    public static int getTimeoutSeconds() {
        return getInt("timeout.seconds", 10);
    }

    public static int getPageLoadTimeoutSeconds() {
        return getInt("page.load.timeout.seconds", 30);
    }

    public static int getTeardownDelaySeconds() {
        return getInt("teardown.delay.seconds", 0);
    }

    public static boolean isAiEnabled() {
        return getBoolean("ai.enabled", false);
    }
}
