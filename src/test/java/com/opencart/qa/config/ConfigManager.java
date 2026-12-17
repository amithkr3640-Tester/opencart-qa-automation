package com.opencart.qa.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.Properties;

/**
 * Loads configuration with precedence:
 * 1. JVM System Properties (-Dbase.url=...)
 * 2. Environment Variables (OPENCART_BASE_URL, OPENCART_BROWSER, etc.)
 * 3. Local gitignored override file (config.local.properties)
 * 4. Committed default file (config.properties)
 */
public final class ConfigManager {

    private static final Properties PROPERTIES = new Properties();
    private static final Map<String, String> ENV_MAPPING = Map.of(
            "base.url", "OPENCART_BASE_URL",
            "browser", "OPENCART_BROWSER",
            "headless", "OPENCART_HEADLESS",
            "explicit.wait.seconds", "OPENCART_WAIT_SECONDS",
            "test.user.email", "OPENCART_USER_EMAIL",
            "test.user.password", "OPENCART_USER_PASSWORD",
            "opencart.password.min", "OPENCART_PASSWORD_MIN",
            "opencart.password.max", "OPENCART_PASSWORD_MAX",
            "opencart.name.max", "OPENCART_NAME_MAX"
    );

    static {
        loadFromClasspath("config.properties");
        loadFromClasspath("config.local.properties");
    }

    private ConfigManager() {
    }

    private static void loadFromClasspath(String resourceName) {
        try (InputStream is = ConfigManager.class.getClassLoader().getResourceAsStream(resourceName)) {
            if (is != null) {
                PROPERTIES.load(is);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load configuration resource: " + resourceName, e);
        }
    }

    public static String get(String key) {
        String sysProp = System.getProperty(key);
        if (isUsable(sysProp)) {
            return sysProp.trim();
        }

        String envKey = ENV_MAPPING.get(key);
        if (envKey != null) {
            String envVal = System.getenv(envKey);
            if (isUsable(envVal)) {
                return envVal.trim();
            }
        }

        String propVal = PROPERTIES.getProperty(key);
        return propVal != null ? propVal.trim() : "";
    }

    private static boolean isUsable(String value) {
        return value != null && !value.isBlank() && !value.startsWith("${");
    }

    public static String getBaseUrl() {
        String url = get("base.url");
        return url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
    }

    public static String getBrowser() {
        String browser = get("browser");
        return browser.isEmpty() ? "chrome" : browser.toLowerCase();
    }

    public static boolean isHeadless() {
        return Boolean.parseBoolean(get("headless"));
    }

    public static int getExplicitWaitSeconds() {
        String val = get("explicit.wait.seconds");
        return val.isEmpty() ? 15 : Integer.parseInt(val);
    }

    public static String getTestUserEmail() {
        return get("test.user.email");
    }

    public static String getTestUserPassword() {
        return get("test.user.password");
    }

    public static int getPasswordMinLength() {
        String val = get("opencart.password.min");
        return val.isEmpty() ? 4 : Integer.parseInt(val);
    }

    public static int getPasswordMaxLength() {
        String val = get("opencart.password.max");
        return val.isEmpty() ? 40 : Integer.parseInt(val);
    }

    public static int getNameMaxLength() {
        String val = get("opencart.name.max");
        return val.isEmpty() ? 32 : Integer.parseInt(val);
    }

    public static String getTestProductName() {
        String val = get("test.product.name");
        return val.isEmpty() ? "MacBook" : val;
    }

    public static int getTestProductStock() {
        String val = get("test.product.stock");
        return val.isEmpty() ? 929 : Integer.parseInt(val);
    }

    public static String getCheckoutProductName() {
        String val = get("test.checkout.product.name");
        return val.isEmpty() ? "iPhone" : val;
    }
}
