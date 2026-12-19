package com.mahmodyasser.orangehrm.tests;

import com.mahmodyasser.orangehrm.base.BaseTest;
import com.mahmodyasser.orangehrm.pages.DashboardPage;
import com.mahmodyasser.orangehrm.pages.LeavePage;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/**
 * Dashboard widgets (one execution per widget) and the Quick Launch
 * shortcut. Cases TC-OH-11 to TC-OH-16 and TC-OH-50 in TEST_CASES.md
 * (7 executions: 6 data-driven rows + 1 plain test).
 */
public class DashboardTest extends BaseTest {

    @DataProvider(name = "widgets")
    public Object[][] widgets() {
        return new Object[][]{
                {"Time at Work", "TC-OH-11"},
                {"My Actions", "TC-OH-12"},
                {"Quick Launch", "TC-OH-13"},
                {"Buzz Latest Posts", "TC-OH-14"},
                {"Employees on Leave Today", "TC-OH-15"},
                {"Employee Distribution by Sub Unit", "TC-OH-16"},
        };
    }

    @Test(dataProvider = "widgets",
            description = "TC-OH-11..16 Dashboard widget is visible")
    public void dashboardWidgetVisible(String widgetTitle, String caseId) {
        loginAsAdmin();
        Assert.assertTrue(new DashboardPage(driver).widgetVisible(widgetTitle),
                caseId + " widget '" + widgetTitle + "' should be visible");
    }

    @Test(description = "TC-OH-50 Quick Launch 'Apply Leave' opens the Apply Leave form")
    public void quickLaunchApplyLeave() {
        loginAsAdmin();
        DashboardPage dashboard = new DashboardPage(driver);
        Assert.assertTrue(dashboard.widgetVisible("Quick Launch"),
                "Quick Launch widget should be visible before clicking");
        dashboard.clickQuickLaunch("Apply Leave");
        LeavePage leave = new LeavePage(driver);
        leave.waitUrlContains("applyLeave");
        Assert.assertTrue(leave.headingPresent("Apply Leave"),
                "Quick Launch should land on the Apply Leave form");
        // Same alternative as TC-OH-63: on the shared demo the admin may
        // have no leave balance, in which case the No Leave Types message
        // shows instead of a usable form.
        Assert.assertTrue(leave.applyLeaveFormPresent()
                        || leave.noLeaveBalanceMessagePresent(),
                "Apply Leave form fields, or the No Leave Types message on "
                        + "the shared demo, should show");
    }
}
