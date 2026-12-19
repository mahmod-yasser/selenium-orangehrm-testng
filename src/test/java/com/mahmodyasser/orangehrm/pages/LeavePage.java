package com.mahmodyasser.orangehrm.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/** Leave module: Leave List filters, Apply Leave and Assign Leave forms. */
public class LeavePage extends BasePage {

    public LeavePage(WebDriver driver) {
        super(driver);
    }

    public LeavePage open() {
        new NavPage(driver).goToModule("Leave");
        headingPresent("Leave List");
        return this;
    }

    /** Apply tab: the employee's own leave request form. */
    public LeavePage openApplyLeave() {
        for (int attempt = 0; attempt < 3
                && !driver.getCurrentUrl().contains("applyLeave"); attempt++) {
            clickTopbarTab("Apply");
            try {
                waitUrlContains("applyLeave");
            } catch (RuntimeException e) {
                // Tab click missed during re-render; retry.
            }
        }
        if (!driver.getCurrentUrl().contains("applyLeave")) {
            driver.get("https://opensource-demo.orangehrmlive.com"
                    + "/web/index.php/leave/applyLeave");
        }
        headingPresent("Apply Leave");
        waitLabel("Leave Type");
        wait.until(d -> d.findElements(
                        org.openqa.selenium.By.cssSelector(".oxd-loading-spinner"))
                .stream().noneMatch(org.openqa.selenium.WebElement::isDisplayed));
        return this;
    }

    /**
     * Shared demo: when the admin employee has no leave balance, the Apply
     * page shows a "No Leave Types ..." message instead of a usable form.
     * Only that specific message, in a leaf element inside the main content
     * area, counts. (The old whole-page search for the words "Leave
     * Balance" also matched ancestors of unrelated elements and the balance
     * hint shown for a selected leave type, so it has been removed; the
     * "No Leave Types" alternative is the only one kept.)
     */
    public boolean noLeaveBalanceMessagePresent() {
        By message = By.xpath(
                "//div[contains(@class,'oxd-layout-context')]"
                        + "//*[self::p or self::span or self::h6"
                        + " or contains(@class,'oxd-alert-content-text')]"
                        + "[contains(normalize-space(),'No Leave Types')]");
        try {
            return driver.findElements(message).stream()
                    .filter(WebElement::isDisplayed)
                    .map(e -> e.getText().trim())
                    // Leaf message only, not a container wrapping the page.
                    .anyMatch(text -> text.length() < 160);
        } catch (RuntimeException e) {
            return false;
        }
    }

    /**
     * Apply Leave fields, scoped inside the form itself: Leave Type / From
     * Date / To Date / Comments labels and the Apply button must all be
     * form controls, not text elsewhere on the page.
     */
    public boolean applyLeaveFormPresent() {
        return formLabelPresent("Leave Type")
                && formLabelPresent("From Date")
                && formLabelPresent("To Date")
                && formLabelPresent("Comments")
                && formButtonPresent("Apply");
    }

    /** Submits the empty Apply form to trigger validation only; no leave is requested. */
    public void submitEmptyApplyLeave() {
        org.openqa.selenium.By by =
                org.openqa.selenium.By.xpath(
                        "//button[contains(normalize-space(),'Apply')]"
                                + " | //button[@type='submit']");
        org.openqa.selenium.WebElement button = wait.until(
                org.openqa.selenium.support.ui.ExpectedConditions
                        .presenceOfElementLocated(by));
        scrollTo(button);
        ((org.openqa.selenium.JavascriptExecutor) driver)
                .executeScript("arguments[0].click();", button);
    }

    /** Assign Leave tab: form for assigning leave to an employee. */
    public LeavePage openAssignLeave() {
        clickTopbarTab("Assign Leave");
        headingPresent("Assign Leave");
        return this;
    }

    public boolean assignLeaveFormPresent() {
        return labelPresent("Employee Name")
                && labelPresent("Leave Type")
                && labelPresent("From Date")
                && labelPresent("To Date")
                && buttonPresent("Assign");
    }

    public boolean filtersPresent() {
        return labelPresent("From Date")
                && labelPresent("To Date")
                && labelPresent("Show Leave with Status")
                && labelPresent("Leave Type")
                && buttonPresent("Search")
                && buttonPresent("Reset");
    }
}
