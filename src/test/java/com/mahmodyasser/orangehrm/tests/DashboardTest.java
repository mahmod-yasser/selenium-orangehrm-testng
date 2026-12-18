package com.mahmodyasser.orangehrm.tests;

import com.mahmodyasser.orangehrm.base.BaseTest;
import com.mahmodyasser.orangehrm.pages.DashboardPage;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/**
 * Dashboard widgets, one execution per widget. Cases TC-OH-11 to TC-OH-16
 * in TEST_CASES.md (6 executions from one data-driven test).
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
}
