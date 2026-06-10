package demo.wrappers;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class Wrappers {

    public static void navigateTo(WebDriver driver, String url) {
        driver.get(url);
    }

    public static WebElement waitForElement(WebDriver driver, By locator) {
        return new WebDriverWait(driver, Duration.ofSeconds(15))
                .until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    public static WebElement waitForClickable(WebDriver driver, By locator) {
        return new WebDriverWait(driver, Duration.ofSeconds(15))
                .until(ExpectedConditions.elementToBeClickable(locator));
    }

    public static List<WebElement> waitForElements(WebDriver driver, By locator) {
        new WebDriverWait(driver, Duration.ofSeconds(15))
                .until(ExpectedConditions.presenceOfElementLocated(locator));
        return driver.findElements(locator);
    }

    public static void click(WebDriver driver, By locator) {
        waitForClickable(driver, locator).click();
    }

    public static void jsClick(WebDriver driver, WebElement element) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
    }

    public static void scrollToElement(WebDriver driver, WebElement element) {
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({behavior:'smooth', block:'center'});", element);
        waitMillis(500);
    }

    public static void scrollRight(WebDriver driver, WebElement container) {
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollLeft += 600;", container);
        waitMillis(600);
    }

    public static void scrollDown(WebDriver driver, int pixels) {
        ((JavascriptExecutor) driver).executeScript("window.scrollBy(0," + pixels + ");");
        waitMillis(500);
    }

    public static String getText(WebDriver driver, By locator) {
        return waitForElement(driver, locator).getText().trim();
    }

    public static String getText(WebElement element) {
        return element.getText().trim();
    }

    public static void sendKeys(WebDriver driver, By locator, String text, Keys key) {
        WebElement el = waitForElement(driver, locator);
        el.clear();
        el.sendKeys(text, key);
    }

    public static boolean isElementPresent(WebDriver driver, By locator) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(3))
                    .until(ExpectedConditions.visibilityOfElementLocated(locator));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    public static void waitMillis(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public static long parseViewCount(String raw) {
        if (raw == null || raw.isBlank()) {
            return 0L;
        }
        raw = raw.trim().replace(",", "");
        try {
            if (raw.contains("Cr")) {
                return Math.round(Double.parseDouble(raw.replace("Cr", "").trim()) * 10000000L);
            } else if (raw.contains("L")) {
                return Math.round(Double.parseDouble(raw.replace("L", "").trim()) * 100000L);
            } else if (raw.contains("K")) {
                return Math.round(Double.parseDouble(raw.replace("K", "").trim()) * 1000L);
            } else if (raw.contains("M")) {
                return Math.round(Double.parseDouble(raw.replace("M", "").trim()) * 1000000L);
            } else if (raw.contains("B")) {
                return Math.round(Double.parseDouble(raw.replace("B", "").trim()) * 1000000000L);
            } else {
                return Long.parseLong(raw.replaceAll("[^0-9]", ""));
            }
        } catch (NumberFormatException e) {
            return 0L;
        }
    }
}
