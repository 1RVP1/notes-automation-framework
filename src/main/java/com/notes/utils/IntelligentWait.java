package com.notes.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class IntelligentWait {

    private static final Logger log = LogManager.getLogger(IntelligentWait.class);
    private final WebDriver driver;
    private final JavascriptExecutor js;

    public IntelligentWait() {
        this.driver = DriverManager.getDriver();
        this.js     = (JavascriptExecutor) driver;
    }

    public void waitForPageReady(int timeoutSeconds) {
        new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds))
                .until((ExpectedCondition<Boolean>) d ->
                        js.executeScript("return document.readyState").equals("complete"));
        log.info("[IntelligentWait] Page ready (readyState=complete).");
    }

    public WebElement waitForStableElement(By locator, int timeoutSeconds) {

        // Step 1 — visible hone tak ruko
        new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds))
                .until(ExpectedConditions.visibilityOfElementLocated(locator));

        // Step 2 — position stable hone tak ruko (har baar fresh element lo)
        new FluentWait<>(driver)
                .withTimeout(Duration.ofSeconds(timeoutSeconds))
                .pollingEvery(Duration.ofMillis(300))
                .ignoring(StaleElementReferenceException.class)
                .until(d -> {
                    try {
                        WebElement fresh1 = d.findElement(locator);
                        Point before = fresh1.getLocation();
                        try { Thread.sleep(300); } catch (InterruptedException ie) {
                            Thread.currentThread().interrupt();
                        }
                        WebElement fresh2 = d.findElement(locator);
                        Point after = fresh2.getLocation();
                        boolean stable = before.equals(after);
                        if (!stable) log.debug("[IntelligentWait] Element still moving: {}", locator);
                        return stable;
                    } catch (StaleElementReferenceException e) {
                        log.debug("[IntelligentWait] Stale element, retrying: {}", locator);
                        return false;
                    }
                });

        log.info("[IntelligentWait] Element stable and ready: {}", locator);
        return driver.findElement(locator);
    }

    public void waitForTextDisappear(String text, int timeoutSeconds) {
        By locator = By.xpath("//*[contains(text(),'" + text + "')]");
        new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds))
                .until(ExpectedConditions.invisibilityOfElementLocated(locator));
        log.info("[IntelligentWait] Text disappeared from DOM: '{}'", text);
    }

    public void waitForTextAppear(String text, int timeoutSeconds) {
        By locator = By.xpath("//*[contains(text(),'" + text + "')]");
        new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds))
                .until(ExpectedConditions.presenceOfElementLocated(locator));
        log.info("[IntelligentWait] Text appeared in DOM: '{}'", text);
    }
}