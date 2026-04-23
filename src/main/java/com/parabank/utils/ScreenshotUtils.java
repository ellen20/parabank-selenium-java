package com.parabank.utils;

import com.parabank.config.ConfigManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ScreenshotUtils {

    private static final Logger log =
            LogManager.getLogger(ScreenshotUtils.class);
    private static final ConfigManager config =
            ConfigManager.getInstance();

    private ScreenshotUtils() {}

    public static String captureScreenshot(WebDriver driver,
                                            String testName) {
        try {
            String timestamp = LocalDateTime.now()
                    .format(DateTimeFormatter
                            .ofPattern("yyyyMMdd_HHmmss"));
            String fileName = testName + "_" + timestamp + ".png";
            String screenshotDir = config.getScreenshotPath();

            Path dirPath = Paths.get(screenshotDir);
            if (!Files.exists(dirPath)) {
                Files.createDirectories(dirPath);
            }

            File srcFile = ((TakesScreenshot) driver)
                    .getScreenshotAs(OutputType.FILE);
            Path destPath = dirPath.resolve(fileName);
            Files.copy(srcFile.toPath(), destPath);

            log.info("[SCREENSHOT] Saved: {}",
                    destPath.toAbsolutePath());
            return destPath.toAbsolutePath().toString();

        } catch (IOException e) {
            log.error("[SCREENSHOT] Failed to capture: {}",
                    e.getMessage());
            return null;
        }
    }
}