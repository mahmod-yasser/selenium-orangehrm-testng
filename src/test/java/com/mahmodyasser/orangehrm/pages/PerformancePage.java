package com.mahmodyasser.orangehrm.pages;

import org.openqa.selenium.WebDriver;

/**
 * Performance module: Manage Reviews list and Configure &gt; KPIs.
 * Assertions target headings, filters and presence only; review/KPI records
 * on the shared demo are never created, edited or deleted.
 */
public class PerformancePage extends BasePage {

    public PerformancePage(WebDriver driver) {
        super(driver);
    }

    public PerformancePage open() {
        new NavPage(driver).goToModule("Performance");
        waitBreadcrumb("Performance");
        return this;
    }

    /** Manage Reviews &gt; Manage Reviews: review search with its filters. */
    public PerformancePage openManageReviews() {
        clickTopbarItem("Manage Reviews", "Manage Reviews");
        headingPresent("Manage Reviews");
        recordsText();
        return this;
    }

    public boolean manageReviewsFiltersPresent() {
        return labelPresent("Employee Name")
                && labelPresent("Job Title")
                && buttonPresent("Search")
                && buttonPresent("Reset");
    }

    /** Configure &gt; KPIs: key performance indicators per job title. */
    public PerformancePage openKpis() {
        clickTopbarItem("Configure", "KPIs");
        headingPresent("Key Performance Indicators");
        recordsText();
        return this;
    }
}
