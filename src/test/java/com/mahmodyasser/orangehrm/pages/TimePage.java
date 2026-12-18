package com.mahmodyasser.orangehrm.pages;

import org.openqa.selenium.WebDriver;

/** Time module: employee timesheets landing page. */
public class TimePage extends BasePage {

    public TimePage(WebDriver driver) {
        super(driver);
    }

    public TimePage open() {
        new NavPage(driver).goToModule("Time");
        headingPresent("Select Employee");
        return this;
    }

    public boolean timesheetSearchPresent() {
        return labelPresent("Employee Name") && buttonPresent("View");
    }
}
