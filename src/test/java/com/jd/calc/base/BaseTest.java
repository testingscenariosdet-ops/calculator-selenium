
package com.jd.calc.base;

import java.nio.file.Path;
import java.nio.file.Paths;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

public class BaseTest {

    protected WebDriver driver;

    @BeforeMethod
    public void setUp() {

        ChromeOptions options = new ChromeOptions();

        // Headless mode is enabled by default.
        boolean headless = Boolean.parseBoolean(
                System.getProperty("headless", "true"));

        if (headless) {
            options.addArguments("--headless=new");
        }

        options.addArguments(
                "--window-size=1280,900",
                "--no-sandbox",
                "--disable-dev-shm-usage"
        );

        driver = new ChromeDriver(options);

        driver.get(appUrl());
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {

        if (driver != null) {
            driver.quit();
            driver = null;
        }
    }

    // Exposed for TestNG Listener / Extent Reports screenshot capture.
    public WebDriver getDriver() {
        return driver;
    }

    private static String appUrl() {

        Path index = Paths.get("app", "index.html")
                          .toAbsolutePath();

        return index.toUri().toString();
    }
}
