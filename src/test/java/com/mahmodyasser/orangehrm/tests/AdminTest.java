package com.mahmodyasser.orangehrm.tests;

import com.mahmodyasser.orangehrm.base.BaseTest;
import com.mahmodyasser.orangehrm.pages.AdminPage;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Admin module: System Users search. Cases TC-OH-30 to TC-OH-32 in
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
        Assert.assertTrue(admin.tableText().contains("Admin"),
                "Results should include the Admin user");
    }

    @Test(description = "TC-OH-31 Admin search by User Role 'Admin' returns records")
    public void searchByRole() {
        loginAsAdmin();
        AdminPage admin = new AdminPage(driver).open();
        admin.searchByRole("Admin");
        Assert.assertFalse(admin.recordsText().contains("No Records Found"),
                "Searching role Admin should return records");
        Assert.assertTrue(admin.tableText().contains("Admin"),
                "Results should show the Admin role");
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
}
