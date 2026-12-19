package com.mahmodyasser.orangehrm.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.ElementNotInteractableException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;
import java.util.regex.Pattern;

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

    /**
     * Clicks with a real WebDriver click first: re-locate, scroll into view
     * and retry on stale/intercepted/not-interactable, so genuine overlay or
     * visibility problems surface instead of being masked. A JavaScript click
     * is only a last resort after those normal attempts have failed (the
     * OrangeHRM demo occasionally leaves a fading overlay/toast over an
     * otherwise usable control); it is never the first thing tried, and
     * every use of the fallback is logged so it cannot hide silently.
     */
    protected void robustClick(By by) {
        RuntimeException lastFailure = null;
        for (int attempt = 0; attempt < 3; attempt++) {
            try {
                WebElement element = clickable(by);
                scrollTo(element);
                element.click();
                return;
            } catch (StaleElementReferenceException
                     // ElementClickInterceptedException is a subclass of
                     // ElementNotInteractableException, so it is covered here.
                     | ElementNotInteractableException e) {
                // Re-rendered, covered or not yet interactable: re-locate,
                // scroll and try a normal click again.
                lastFailure = e;
            }
        }
        System.err.println("[robustClick] JS click fallback for " + by
                + " after normal clicks failed: " + lastFailure);
        try {
            WebElement element = clickable(by);
            scrollTo(element);
            // Last resort only (see above): normal clicks already failed.
            ((JavascriptExecutor) driver)
                    .executeScript("arguments[0].click();", element);
        } catch (RuntimeException e) {
            if (lastFailure != null) {
                e.addSuppressed(lastFailure);
            }
            throw e;
        }
    }

    /** Clicks a button whose exact visible text is {@code text}. */
    protected void clickButton(String text) {
        robustClick(By.xpath("//button[normalize-space()='" + text + "']"));
    }

    /**
     * Explicit-wait presence check (no implicit wait is used anywhere):
     * polls briefly for a displayed match instead of relying on the element
     * already being rendered at the instant of the call.
     */
    protected boolean waitDisplayed(By by) {
        try {
            return new WebDriverWait(driver, Duration.ofSeconds(3)).until(d -> {
                try {
                    return d.findElements(by).stream()
                            .anyMatch(WebElement::isDisplayed);
                } catch (RuntimeException e) {
                    return false;
                }
            });
        } catch (TimeoutException e) {
            return false;
        }
    }

    public boolean buttonPresent(String text) {
        return waitDisplayed(
                By.xpath("//button[normalize-space()='" + text + "']"));
    }

    /** Label containing {@code label}, scoped inside a &lt;form&gt;. */
    public boolean formLabelPresent(String label) {
        return waitDisplayed(By.xpath("//form//label[contains(normalize-space(),'"
                + label + "')]"));
    }

    /** Button with exact text {@code text}, scoped inside a &lt;form&gt;. */
    public boolean formButtonPresent(String text) {
        return waitDisplayed(By.xpath(
                "//form//button[normalize-space()='" + text + "']"));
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

    /** True when a heading containing {@code text} is visible. */
    public boolean headingPresent(String text) {
        By by = By.xpath(
                "//*[self::h1 or self::h2 or self::h3 or self::h4 or self::h5 or self::h6"
                        + " or contains(@class,'oxd-text--h')][contains(normalize-space(),'" + text + "')]");
        try {
            return wait.until(d -> d.findElements(by).stream()
                    .anyMatch(WebElement::isDisplayed));
        } catch (TimeoutException e) {
            return false;
        }
    }

    /** Waits until a form label is present (page rendered). */
    public boolean waitLabel(String label) {
        try {
            // Instant check inside the poll: labelPresent() itself waits,
            // and nesting the two waits would compound their timeouts.
            return wait.until(d -> labelPresentNow(label));
        } catch (TimeoutException e) {
            return false;
        }
    }

    private boolean labelPresentNow(String label) {
        try {
            return driver.findElements(By.xpath(
                    "//label[contains(normalize-space(),'" + label + "')]"))
                    .stream().anyMatch(WebElement::isDisplayed);
        } catch (RuntimeException e) {
            return false;
        }
    }

    public boolean labelPresent(String label) {
        return waitDisplayed(By.xpath(
                "//label[contains(normalize-space(),'" + label + "')]"));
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
        // Explicit wait before counting options: the placeholder renders
        // first, the real options can follow a beat later.
        wait.until(d -> d.findElements(
                        By.cssSelector(".oxd-select-dropdown .oxd-select-option"))
                .stream().filter(WebElement::isDisplayed).count() > 1);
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

    // "(n) Record(s) Found" with n >= 1. Anchored on purpose: a plain
    // contains("Records Found") also matches "No Records Found", which
    // would let an empty result pass as "records shown".
    private static final Pattern RECORDS_FOUND =
            Pattern.compile("^\\([1-9]\\d*\\) Records? Found$");
    private static final Pattern RECORDS_LINE =
            Pattern.compile("^\\(\\d+\\) Records? Found$");

    /** "(n) Record(s) Found" / "No Records Found" line above a list table. */
    public String recordsText() {
        // Singular "(1) Record Found" when a search matches exactly one row.
        return visible(By.xpath("//span[contains(normalize-space(),'Record')"
                        + " and contains(normalize-space(),'Found')]"))
                .getText().trim();
    }

    /**
     * True only for "(n) Record(s) Found" with n &gt;= 1 -- i.e. the records
     * line is not "No Records Found" (stronger than assertFalse on that
     * text, and immune to the substring false positive).
     */
    public boolean hasRecords() {
        return RECORDS_FOUND.matcher(recordsText()).matches();
    }

    /** True only for the exact "No Records Found" line. */
    public boolean noRecords() {
        return "No Records Found".equals(recordsText());
    }

    /** True for either well-formed records line, "(n) Record(s) Found" or "No Records Found". */
    public boolean recordsLineShown() {
        String text = recordsText();
        return RECORDS_LINE.matcher(text).matches()
                || "No Records Found".equals(text);
    }

    /**
     * Waits until the records line differs from {@code before} (search results
     * load asynchronously; reading immediately returns the unfiltered count).
     */
    protected void waitRecordsChanged(String before) {
      try {
        wait.until(d -> {
            try {
                boolean loading = d.findElements(
                                By.cssSelector(".oxd-loading-spinner"))
                        .stream().anyMatch(WebElement::isDisplayed);
                return !loading && !recordsText().equals(before);
            } catch (RuntimeException e) {
                return false;
            }
        });
      } catch (TimeoutException e) {
        // Shared demo: the count can legitimately stay the same (e.g. an
        // unknown-id search when the list was already empty). Proceed once
        // loading finished; callers assert on the actual records text.
        wait.until(d -> d.findElements(By.cssSelector(".oxd-loading-spinner"))
                .stream().noneMatch(WebElement::isDisplayed));
      }
    }

    /**
     * Cell texts of every visible table row, in column order. Search tests
     * assert on all of these rows, so a filter that leaks non-matching rows
     * fails instead of passing on the presence of one matching value.
     */
    public List<List<String>> visibleTableRows() {
        return wait.until(d -> {
            try {
                List<List<String>> rows = d.findElements(
                                By.cssSelector(".oxd-table-body .oxd-table-card"))
                        .stream()
                        .filter(WebElement::isDisplayed)
                        .map(row -> row.findElements(
                                        By.cssSelector(".oxd-table-cell"))
                                .stream().map(cell -> cell.getText().trim())
                                .toList())
                        .filter(cells -> !cells.isEmpty())
                        .toList();
                return rows.isEmpty() ? null : rows;
            } catch (RuntimeException e) {
                return null; // stale during re-render; keep polling
            }
        });
    }

    /** Trimmed texts of column {@code index} across all visible table rows. */
    public List<String> visibleColumn(int index) {
        return visibleTableRows().stream()
                .filter(cells -> cells.size() > index)
                .map(cells -> cells.get(index))
                .toList();
    }

    /** Number of "Required" field-validation messages currently shown. */
    public int requiredCount() {
        By required = By.xpath("//span[normalize-space()='Required']");
        return wait.until(d -> {
            try {
                int count = (int) d.findElements(required).stream()
                        .filter(WebElement::isDisplayed).count();
                return count > 0 ? count : null;
            } catch (RuntimeException e) {
                return null; // stale during re-render; keep polling
            }
        });
    }

    /** Waits for the success/info toast and returns its text. */
    public String toastText() {
        return visible(By.cssSelector(".oxd-toast-content-text")).getText().trim();
    }
}
