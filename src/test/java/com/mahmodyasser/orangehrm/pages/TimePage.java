package com.mahmodyasser.orangehrm.pages;

import org.openqa.selenium.WebDriver;

/** Time module: employee timesheets and the Attendance punch page. */
public class TimePage extends BasePage {

    public TimePage(WebDriver driver) {
        super(driver);
    }

    public TimePage open() {
        new NavPage(driver).goToModule("Time");
        headingPresent("Select Employee");
        return this;
    }

    /**
     * Attendance &gt; Punch In/Out page. The punch button is never clicked,
     * so the demo attendance record is not changed.
     */
    public TimePage openPunchInOut() {
        clickTopbarItem("Attendance", "Punch In/Out");
        headingPresent("Punch");
        return this;
    }

    public boolean punchFormPresent() {
        return labelPresent("Date")
                && labelPresent("Time")
                && labelPresent("Note")
                && (buttonPresent("In") || buttonPresent("Out"));
    }

    public boolean timesheetSearchPresent() {
        return labelPresent("Employee Name") && buttonPresent("View");
    }
}
