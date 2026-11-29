package com.jd.calc.base;

import java.nio.file.Path;
import java.nio.file.Paths;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

public class BaseTest {
	protected WebDriver driver;
	
	@BeforeEach
	void setUp() {
		ChromeOptions options = new ChromeOptions();
		if (Boolean.parseBoolean(System.getProperty("headless", "true"))) {
			options.addArguments("--headless=new");
		}
		options.addArguments("--window-size=1280, 900", "--no-sandbox", "--disable-dev-shm-usage");
		driver = new ChromeDriver(options);
		driver.get(appUrl());
	}
	
	@AfterEach
	void tearDown() {
		if (driver != null) driver.quit();
	}
	
	private static String appUrl() {
		Path index = Paths.get("app", "index.html").toAbsolutePath();
		return index.toUri().toString();
	}

}
