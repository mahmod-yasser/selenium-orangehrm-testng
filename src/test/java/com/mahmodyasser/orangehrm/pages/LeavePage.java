package com.mahmodyasser.orangehrm.pages;

import org.openqa.selenium.WebDriver;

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

    /** Shared demo: when the admin employee has no leave balance, the
     *  Apply page shows this message instead of the form. */
    public boolean noLeaveBalanceMessagePresent() {
        return !driver.findElements(org.openqa.selenium.By.xpath(
                "//*[contains(normalize-space(),'No Leave Types')"
                        + " or contains(normalize-space(),'Leave Balance')]"))
                .isEmpty();
    }

    public boolean applyLeaveFormPresent() {
        return labelPresent("Leave Type")
                && labelPresent("From Date")
                && labelPresent("To Date")
                && labelPresent("Comments")
                && buttonPresent("Apply");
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
