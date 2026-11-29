package com.jd.calc.pages;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class CalculatorPage {
	
	private static final By DISPLAY = By.id("display");
	private static final By EXPRESSION = By.id("expression");
	
	private final WebDriver driver;
    private final WebDriverWait wait;
    
    public CalculatorPage(WebDriver driver) {
    	this.driver = driver;
    	this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }
    
    // ---- actions ----
    public CalculatorPage press(String key) {
    	wait.until(ExpectedConditions.elementToBeClickable(By.id("btn-" + key))).click();
    	return this;
    }
    
    /** Presses each character of "123.5" as digit / decimal buttons. */
    public CalculatorPage enter(String number) {
    	for (char c : number.toCharArray()) {
    		if (c == '-') throw new IllegalArgumentException("Use operators for sign; no +/- key");
    		press(c == '.' ? "decimal" : String.valueOf(c));
    	}
    	return this;
    }
    
    public CalculatorPage add() { return press("add"); }
    public CalculatorPage subtract() { return press("subtract"); }
    public CalculatorPage multiply() { return press("multiply"); }
    public CalculatorPage divide() { return press("divide"); }
    public CalculatorPage equals() { return press("equals"); }
    public CalculatorPage clear() { return press("clear"); }
    public CalculatorPage delete() { return press("delete"); }
    
    public CalculatorPage type(CharSequence keys) {
    	driver.findElement(By.tagName("body")).sendKeys(keys);
    	return this;
    }
    
    public CalculatorPage typeEnter() { return type(Keys.ENTER); };
    public CalculatorPage typeBackspace() { return type(Keys.BACK_SPACE); };
    public CalculatorPage typeEscape() { return type(Keys.ESCAPE); };
    
    /** a op b = */
    public String calculate(String a, String operation, String b) {
    	enter(a);
    	press(operation);
    	enter(b);
    	equals();
    	return display();
    }
    
    // ---- reads ----
    public String display() {
    	return driver.findElement(DISPLAY).getText();
    }
    
    public String expression() {
    	return driver.findElement(EXPRESSION).getText();
    }
    
    public void waitForDisplay(String expected) {
    	wait.until(ExpectedConditions.textToBe(DISPLAY, expected));
    }
    
    
    public WebElement displayElement() {
    	return driver.findElement(DISPLAY);
    }
    
	

}
