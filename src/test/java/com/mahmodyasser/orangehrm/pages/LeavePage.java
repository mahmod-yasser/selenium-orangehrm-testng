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
        clickTopbarTab("Apply");
        headingPresent("Apply Leave");
        return this;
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
        clickButton("Apply");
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
