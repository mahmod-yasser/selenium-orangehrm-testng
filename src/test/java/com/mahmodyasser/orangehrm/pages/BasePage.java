package com.mahmodyasser.orangehrm.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * Shared helpers for all Page Objects. The OrangeHRM demo is a shared public
 * instance, so helpers assert structure/presence (headers, labels, widgets),
 * never exact record counts or other users' data.
 */
public abstract class BasePage {
    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(25));
    }

    protected WebElement visible(By by) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(by));
    }

    protected WebElement clickable(By by) {
        return wait.until(ExpectedConditions.elementToBeClickable(by));
    }

    protected void scrollTo(WebElement element) {
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block:'center'});", element);
    }

    /** Clicks a button/link whose exact visible text is {@code text}. */
    protected void clickButton(String text) {
        WebElement button = clickable(By.xpath("//button[normalize-space()='" + text + "']"));
        scrollTo(button);
        button.click();
    }

    public boolean buttonPresent(String text) {
        return !driver.findElements(By.xpath("//button[normalize-space()='" + text + "']")).isEmpty();
    }

    /** Waits until the current URL contains {@code part}. */
    public void waitUrlContains(String part) {
        wait.until(ExpectedConditions.urlContains(part));
    }

    /** Topbar breadcrumb heading, e.g. "Dashboard", "PIM", "Admin". */
    public String breadcrumb() {
        return visible(By.cssSelector(".oxd-topbar-header-breadcrumb h6")).getText().trim();
    }

    /** Waits until the breadcrumb shows {@code expected} (avoids reading the previous page). */
    public void waitBreadcrumb(String expected) {
        wait.until(d -> {
            try {
                return expected.equals(breadcrumb());
            } catch (RuntimeException e) {
                return false;
            }
        });
    }

    /** True when an h5/h6 heading containing {@code text} is visible. */
    public boolean headingPresent(String text) {
        try {
            return visible(By.xpath(
                    "//*[self::h5 or self::h6][contains(normalize-space(),'" + text + "')]"))
                    .isDisplayed();
        } catch (TimeoutException e) {
            return false;
        }
    }

    public boolean labelPresent(String label) {
        return !driver.findElements(By.xpath("//label[normalize-space()='" + label + "']")).isEmpty();
    }

    /** Input inside the form group labelled {@code label}. */
    protected WebElement inputByLabel(String label) {
        return visible(By.xpath("//label[normalize-space()='" + label + "']"
                + "/ancestor::div[contains(@class,'oxd-input-group')]//input"));
    }

    /** Picks {@code option} from the OrangeHRM dropdown labelled {@code label}. */
    protected void selectByLabel(String label, String option) {
        clickable(By.xpath("//label[normalize-space()='" + label + "']"
                + "/ancestor::div[contains(@class,'oxd-input-group')]"
                + "//div[contains(@class,'oxd-select-text')]")).click();
        clickable(By.xpath("//div[contains(@class,'oxd-select-dropdown')]"
                + "//span[normalize-space()='" + option + "']")).click();
    }

    /**
     * Opens the OrangeHRM dropdown labelled {@code label} and returns its
     * option texts (including the "-- Select --" placeholder). The dropdown
     * is left open; callers assert on the options only.
     */
    public List<String> dropdownOptions(String label) {
        clickable(By.xpath("//label[normalize-space()='" + label + "']"
                + "/ancestor::div[contains(@class,'oxd-input-group')]"
                + "//div[contains(@class,'oxd-select-text')]")).click();
        visible(By.cssSelector(".oxd-select-dropdown .oxd-select-option"));
        return driver.findElements(
                        By.cssSelector(".oxd-select-dropdown .oxd-select-option"))
                .stream().map(e -> e.getText().trim()).filter(t -> !t.isEmpty())
                .toList();
    }

    /** Clicks a module topbar tab by its exact text, e.g. "Apply", "Submit Claim". */
    protected void clickTopbarTab(String tab) {
        WebElement item = clickable(By.xpath(
                "//*[contains(@class,'oxd-topbar-body-nav-tab-item')]"
                        + "[normalize-space()='" + tab + "']"));
        scrollTo(item);
        item.click();
    }

    /**
     * Opens a module topbar dropdown tab (e.g. "Job", "Configure") and clicks
     * one of its items (e.g. "Job Titles", "KPIs").
     */
    protected void clickTopbarItem(String tab, String item) {
        clickTopbarTab(tab);
        clickable(By.xpath("//a[contains(@class,'oxd-topbar-body-nav-tab-link')]"
                + "[normalize-space()='" + item + "']")).click();
    }

    /** True when the button with exact text {@code text} exists and is enabled. */
    public boolean buttonEnabled(String text) {
        return visible(By.xpath("//button[normalize-space()='" + text + "']"))
                .isEnabled();
    }

    /** Types into an autocomplete field and picks the first hint containing {@code text}. */
    protected void autocompleteByLabel(String label, String text) {
        WebElement input = inputByLabel(label);
        input.click();
        input.sendKeys(text);
        clickable(By.xpath("//div[contains(@class,'oxd-autocomplete-dropdown')]"
                + "//div[contains(@class,'oxd-autocomplete-option')]"
                + "[contains(normalize-space(),'" + text + "')]")).click();
    }

    /** "(n) Records Found" / "No Records Found" line above a list table. */
    public String recordsText() {
        return visible(By.xpath("//span[contains(normalize-space(),'Records Found')]"))
                .getText().trim();
    }

    public String tableText() {
        return visible(By.cssSelector(".oxd-table-body")).getText();
    }

    /** Number of "Required" field-validation messages currently shown. */
    public int requiredCount() {
        visible(By.xpath("//span[normalize-space()='Required']"));
        return driver.findElements(By.xpath("//span[normalize-space()='Required']")).size();
    }

    /** Waits for the success/info toast and returns its text. */
    public String toastText() {
        return visible(By.cssSelector(".oxd-toast-content-text")).getText().trim();
    }
}
