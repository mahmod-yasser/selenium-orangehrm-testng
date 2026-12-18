package com.mahmodyasser.orangehrm.pages;

import org.openqa.selenium.WebDriver;

/** Leave module: Leave List with its filters. */
public class LeavePage extends BasePage {

    public LeavePage(WebDriver driver) {
        super(driver);
    }

    public LeavePage open() {
        new NavPage(driver).goToModule("Leave");
        headingPresent("Leave List");
        return this;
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
