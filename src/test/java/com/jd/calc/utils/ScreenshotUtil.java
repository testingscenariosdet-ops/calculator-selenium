
package com.jd.calc.utils;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.Date;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

public class ScreenshotUtil {

    private static final String SCREENSHOT_DIR =
            "target/screenshots";

    public static String captureScreenshot(
            WebDriver driver, String testName) {

        if (driver == null) {
            return null;
        }

        try {
            Path directory = Paths.get(SCREENSHOT_DIR);

            Files.createDirectories(directory);

            String timestamp = new SimpleDateFormat(
                    "yyyyMMdd_HHmmss_SSS").format(new Date());

            String fileName = testName + "_" + timestamp + ".png";

            File source = ((TakesScreenshot) driver)
                    .getScreenshotAs(OutputType.FILE);

            Path destination = directory.resolve(fileName);

            Files.copy(source.toPath(), destination);

            return destination.toAbsolutePath().toString();

        } catch (IOException | RuntimeException e) {
            System.err.println(
                    "Screenshot capture failed: " + e.getMessage());
            return null;
        }
    }
}
