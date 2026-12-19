package com.mahmodyasser.orangehrm.tests;

import com.mahmodyasser.orangehrm.base.BaseTest;
import com.mahmodyasser.orangehrm.pages.NavPage;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.List;

/**
 * Side-menu navigation to every module, the password-gated Maintenance
 * prompt (including a wrong-password attempt), the side-menu search filter
 * and menu collapse/expand. Cases TC-OH-17 to TC-OH-29 and TC-OH-51 to
 * TC-OH-52 in TEST_CASES.md (15 executions: 11 data-driven rows + 4 plain).
 * Assertions check URL/header structure only; demo data itself is shared.
 */
public class NavigationTest extends BaseTest {

    @DataProvider(name = "modules")
    public Object[][] modules() {
        // menu item, expected URL part, expected breadcrumb ("" = skip),
        // expected body heading ("" = skip), case id
        return new Object[][]{
                {"Admin", "/admin/", "Admin", "User Management", "TC-OH-17"},
                {"PIM", "/pim/viewEmployeeList", "PIM", "Employee Information", "TC-OH-18"},
                {"Leave", "/leave/", "Leave", "Leave List", "TC-OH-19"},
                {"Time", "/time/", "Time", "Select Employee", "TC-OH-20"},
                {"Recruitment", "/recruitment/", "Recruitment", "Candidates", "TC-OH-21"},
                {"My Info", "/pim/viewPersonalDetails", "", "Personal Details", "TC-OH-22"},
                {"Performance", "/performance/", "Performance", "", "TC-OH-23"},
                {"Dashboard", "/dashboard/", "Dashboard", "", "TC-OH-24"},
                {"Directory", "/directory/", "Directory", "", "TC-OH-25"},
                {"Claim", "/claim/", "Claim", "", "TC-OH-26"},
                {"Buzz", "/buzz/", "Buzz", "", "TC-OH-27"},
        };
    }

    @Test(dataProvider = "modules",
            description = "TC-OH-17..27 Side menu opens module with expected URL/header")
    public void navigateToModule(String module, String urlPart, String breadcrumb,
                                 String heading, String caseId) {
        loginAsAdmin();
        NavPage nav = new NavPage(driver);
        nav.goToModule(module);
        nav.waitUrlContains(urlPart);
        Assert.assertTrue(driver.getCurrentUrl().contains(urlPart),
                caseId + " URL should contain " + urlPart);
        if (!breadcrumb.isEmpty()) {
            nav.waitBreadcrumb(breadcrumb);
            Assert.assertEquals(nav.breadcrumb(), breadcrumb, caseId);
        }
        if (!heading.isEmpty()) {
            Assert.assertTrue(nav.headingPresent(heading),
                    caseId + " heading '" + heading + "' should be visible");
        }
    }

    @Test(description = "TC-OH-28 Maintenance asks for the admin password first")
    public void maintenancePasswordPrompt() {
        loginAsAdmin();
        NavPage nav = new NavPage(driver);
        Assert.assertTrue(nav.maintenancePasswordPromptVisible(),
                "Maintenance should prompt for the admin password");
        // Password is intentionally not entered: purge tools stay untouched.
    }

    @Test(description = "TC-OH-29 Side-menu search filters modules by name")
    public void sideMenuSearchFilter() {
        loginAsAdmin();
        NavPage nav = new NavPage(driver);
        List<String> visible = nav.searchMenu("PIM");
        Assert.assertTrue(visible.contains("PIM"),
                "Filtered menu should still show PIM, got " + visible);
        Assert.assertFalse(visible.contains("Admin"),
                "Filtered menu should hide Admin, got " + visible);
    }

    @Test(description = "TC-OH-51 Side menu collapses and expands again")
    public void sideMenuCollapseExpand() {
        loginAsAdmin();
        NavPage nav = new NavPage(driver);
        nav.waitSideMenuExpanded("Admin");
        Assert.assertTrue(nav.visibleMenuNames().contains("Admin"),
                "Expanded menu should show module labels");
        nav.toggleSideMenu();
        nav.waitSideMenuCollapsed();
        Assert.assertTrue(nav.visibleMenuNames().isEmpty(),
                "Collapsed menu should hide module labels");
        nav.toggleSideMenu();
        nav.waitSideMenuExpanded("Admin");
        Assert.assertTrue(nav.visibleMenuNames().contains("Admin"),
                "Re-expanded menu should show module labels again");
    }

    @Test(description = "TC-OH-52 Maintenance rejects a wrong admin password")
    public void maintenanceWrongPassword() {
        loginAsAdmin();
        NavPage nav = new NavPage(driver);
        Assert.assertTrue(nav.maintenancePasswordPromptVisible(),
                "Maintenance should prompt for the admin password");
        // Wrong password only: the module is never unlocked and its
        // purge/archive tools are never reached.
        nav.submitMaintenancePassword("wrong-password-123");
        // Wait for the rejection itself first: asserting only that the prompt
        // is still there could pass before the page has even reacted.
        String error = nav.waitMaintenanceErrorText();
        String lower = error.toLowerCase();
        Assert.assertTrue(lower.contains("invalid")
                        || lower.contains("incorrect")
                        || lower.contains("wrong"),
                "Wrong password should show an invalid-credentials error, got: "
                        + error);
        Assert.assertTrue(nav.maintenancePromptStillShown(),
                "Wrong password should keep the Administrator Access prompt");
    }
}
