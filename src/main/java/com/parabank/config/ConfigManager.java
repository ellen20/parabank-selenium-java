package com.parabank.config;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class ConfigManager {

    private static ConfigManager instance;
    private final Properties properties;
    private static final String CONFIG_PATH = "src/test/resources/config.properties";

    private ConfigManager() {
        properties = new Properties();
        try (FileInputStream fis = new FileInputStream(CONFIG_PATH)) {
            properties.load(fis);
        } catch (IOException e) {
            throw new RuntimeException("Could not load config.properties", e);
        }
    }

    public static ConfigManager getInstance() {
        if (instance == null) {
            synchronized (ConfigManager.class) {
                if (instance == null) {
                    instance = new ConfigManager();
                }
            }
        }
        return instance;
    }

    public String get(String key) {
        return System.getProperty(key, properties.getProperty(key));
    }

    public String getBaseUrl()      { return get("base.url"); }
    public String getApiBaseUrl()   { return get("api.base.url"); }
    public String getBrowser()      { return get("browser"); }
    public boolean isHeadless()     { return Boolean.parseBoolean(get("headless")); }
    public int getImplicitWait()    { return Integer.parseInt(get("implicit.wait")); }
    public int getExplicitWait()    { return Integer.parseInt(get("explicit.wait")); }
    public int getPageLoadTimeout() { return Integer.parseInt(get("page.load.timeout")); }
    public String getDefaultUsername() { return get("default.username"); }
    public String getDefaultPassword() { return get("default.password"); }
    public boolean isScreenshotOnFailure() { return Boolean.parseBoolean(get("screenshot.on.failure")); }
    public String getScreenshotPath()  { return get("screenshot.path"); }
    public String getReportPath()      { return get("report.path"); }
}