package com.mahmodyasser.orangehrm.pages;

import org.openqa.selenium.WebDriver;

/**
 * Claim module: the Submit Claim form. The form is only inspected and
 * submitted empty for validation, so no claim is ever created on the demo.
 */
public class ClaimPage extends BasePage {

    public ClaimPage(WebDriver driver) {
        super(driver);
    }

    public ClaimPage open() {
        new NavPage(driver).goToModule("Claim");
        waitBreadcrumb("Claim");
        return this;
    }

    public ClaimPage openSubmitClaim() {
        clickTopbarTab("Submit Claim");
        labelPresent("Event");
        return this;
    }

    public boolean submitClaimFormPresent() {
        return labelPresent("Event")
                && labelPresent("Currency")
                && labelPresent("Remarks")
                && buttonPresent("Create");
    }

    /** Submits the empty form to trigger required-field validation only. */
    public void submitEmptyClaim() {
        clickButton("Create");
    }
}
