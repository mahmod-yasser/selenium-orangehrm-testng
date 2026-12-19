package com.mahmodyasser.orangehrm.tests;

import com.mahmodyasser.orangehrm.base.BaseTest;
import com.mahmodyasser.orangehrm.pages.AdminPage;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;

/**
 * Admin module: System Users search and filter dropdowns, Job Titles and
 * Work Shifts. Cases TC-OH-30 to TC-OH-32 and TC-OH-53 to TC-OH-57 in
 * TEST_CASES.md. Only the built-in Admin account is asserted by name; the
 * rest of the shared demo data is not assumed.
 */
public class AdminTest extends BaseTest {

    @Test(description = "TC-OH-30 Admin search by username 'Admin' finds the account")
    public void searchByUsername() {
        loginAsAdmin();
        AdminPage admin = new AdminPage(driver).open();
        admin.searchByUsername("Admin");
        Assert.assertFalse(admin.recordsText().contains("No Records Found"),
                "Searching username Admin should return records");
        List<String> usernames = admin.visibleUsernames();
        Assert.assertFalse(usernames.isEmpty(),
                "Search should show at least one user row");
        Assert.assertTrue(usernames.stream().allMatch(
                        name -> name.toLowerCase().contains("admin")),
                "Every visible username should match the Admin filter, got "
                        + usernames);
    }

    @Test(description = "TC-OH-31 Admin search by User Role 'Admin' returns records")
    public void searchByRole() {
        loginAsAdmin();
        AdminPage admin = new AdminPage(driver).open();
        admin.searchByRole("Admin");
        Assert.assertFalse(admin.recordsText().contains("No Records Found"),
                "Searching role Admin should return records");
        List<String> roles = admin.visibleUserRoles();
        Assert.assertFalse(roles.isEmpty(),
                "Search should show at least one user row");
        Assert.assertTrue(roles.stream().allMatch("Admin"::equals),
                "Every visible row should have the Admin role, got " + roles);
    }

    @Test(description = "TC-OH-32 Admin search Reset clears the username filter")
    public void resetSearch() {
        loginAsAdmin();
        AdminPage admin = new AdminPage(driver).open();
        admin.typeUsername("Admin");
        Assert.assertEquals(admin.usernameValue(), "Admin");
        admin.clickReset();
        Assert.assertEquals(admin.usernameValue(), "",
                "Reset should clear the username field");
    }

    @Test(description = "TC-OH-53 User Role filter offers Admin and ESS")
    public void userRoleDropdownOptions() {
        loginAsAdmin();
        AdminPage admin = new AdminPage(driver).open();
        List<String> options = admin.userRoleOptions();
        Assert.assertTrue(options.contains("Admin") && options.contains("ESS"),
                "User Role options should include Admin and ESS, got " + options);
    }

    @Test(description = "TC-OH-54 Status filter offers Enabled and Disabled")
    public void statusDropdownOptions() {
        loginAsAdmin();
        AdminPage admin = new AdminPage(driver).open();
        List<String> options = admin.statusOptions();
        Assert.assertTrue(options.contains("Enabled") && options.contains("Disabled"),
                "Status options should include Enabled and Disabled, got " + options);
    }

    @Test(description = "TC-OH-55 Search by unknown username shows No Records Found")
    public void searchByUnknownUsername() {
        loginAsAdmin();
        AdminPage admin = new AdminPage(driver).open();
        admin.searchByUsername("NoSuchUser123XYZ");
        Assert.assertTrue(admin.recordsText().contains("No Records Found"),
                "Unknown username should return no records, got: " + admin.recordsText());
    }

    @Test(description = "TC-OH-56 Job Titles page loads with records and Add")
    public void jobTitlesPage() {
        loginAsAdmin();
        AdminPage admin = new AdminPage(driver).open().openJobTitles();
        Assert.assertTrue(driver.getCurrentUrl().contains("/admin/viewJobTitleList"),
                "Job Titles URL expected, got: " + driver.getCurrentUrl());
        Assert.assertTrue(admin.recordsText().contains("Records Found")
                        || admin.recordsText().contains("Record Found"),
                "Job Titles records line should be shown");
        Assert.assertTrue(admin.buttonPresent("Add"),
                "Job Titles page should offer an Add button");
    }

    @Test(description = "TC-OH-57 Work Shifts page loads with records and Add")
    public void workShiftsPage() {
        loginAsAdmin();
        AdminPage admin = new AdminPage(driver).open().openWorkShifts();
        Assert.assertTrue(driver.getCurrentUrl().contains("/admin/workShift"),
                "Work Shifts URL expected, got: " + driver.getCurrentUrl());
        Assert.assertTrue(admin.recordsText().contains("Records Found")
                        || admin.recordsText().contains("Record Found"),
                "Work Shifts records line should be shown");
        Assert.assertTrue(admin.buttonPresent("Add"),
                "Work Shifts page should offer an Add button");
    }
}
