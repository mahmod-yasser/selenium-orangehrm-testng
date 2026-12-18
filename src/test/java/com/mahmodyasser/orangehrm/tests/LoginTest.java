package com.mahmodyasser.orangehrm.tests;

import com.mahmodyasser.orangehrm.base.BaseTest;
import com.mahmodyasser.orangehrm.pages.DashboardPage;
import com.mahmodyasser.orangehrm.pages.ForgotPasswordPage;
import com.mahmodyasser.orangehrm.pages.LoginPage;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/**
 * Login matrix and forgot-password flow. Cases TC-OH-01 to TC-OH-10 and
 * TC-OH-49 in TEST_CASES.md (11 executions: 5 plain tests + 2 data-driven
 * tests x 3 rows).
 */
public class LoginTest extends BaseTest {

    @Test(description = "TC-OH-01 Valid admin login lands on Dashboard")
    public void validLogin() {
        LoginPage login = new LoginPage(driver).open();
        Assert.assertTrue(login.isLoaded(), "Login form should be shown");
        login.login("Admin", "admin123");
        Assert.assertTrue(new DashboardPage(driver).isLoaded());
        Assert.assertTrue(driver.getCurrentUrl().contains("/dashboard"));
    }

    @DataProvider(name = "invalidCredentials")
    public Object[][] invalidCredentials() {
        return new Object[][]{
                {"Admin", "wrong123", "TC-OH-02 wrong password"},
                {"NoSuchUser123", "admin123", "TC-OH-03 wrong username"},
                {"Admin", "ADMIN123", "TC-OH-04 password is case-sensitive"},
        };
    }

    @Test(dataProvider = "invalidCredentials",
            description = "TC-OH-02..04 Invalid login shows 'Invalid credentials'")
    public void invalidLogin(String username, String password, String caseId) {
        LoginPage login = new LoginPage(driver).open();
        login.login(username, password);
        Assert.assertEquals(login.alertText(), "Invalid credentials", caseId);
        Assert.assertTrue(driver.getCurrentUrl().contains("/auth/login"), caseId);
    }

    @DataProvider(name = "emptyFields")
    public Object[][] emptyFields() {
        return new Object[][]{
                {"", "", 2, "TC-OH-05 both fields empty"},
                {"", "admin123", 1, "TC-OH-06 username empty only"},
                {"Admin", "", 1, "TC-OH-07 password empty only"},
        };
    }

    @Test(dataProvider = "emptyFields",
            description = "TC-OH-05..07 Empty login fields show 'Required' validation")
    public void emptyLogin(String username, String password, int expectedRequired, String caseId) {
        LoginPage login = new LoginPage(driver).open();
        login.login(username, password);
        Assert.assertEquals(login.requiredCount(), expectedRequired, caseId);
        Assert.assertTrue(driver.getCurrentUrl().contains("/auth/login"), caseId);
    }

    @Test(description = "TC-OH-08 Forgot password opens the Reset Password page")
    public void forgotPasswordPageLoads() {
        ForgotPasswordPage forgot = new LoginPage(driver).open().clickForgotPassword();
        Assert.assertTrue(forgot.isLoaded(),
                "Reset Password heading, username field and buttons should show");
        Assert.assertTrue(driver.getCurrentUrl().contains("requestPasswordResetCode"));
    }

    @Test(description = "TC-OH-09 Reset with empty username shows 'Required' validation")
    public void forgotPasswordEmptyValidation() {
        ForgotPasswordPage forgot = new LoginPage(driver).open().clickForgotPassword();
        forgot.clickResetPassword();
        Assert.assertEquals(forgot.requiredCount(), 1);
    }

    @Test(description = "TC-OH-10 Cancel on Reset Password returns to login")
    public void forgotPasswordCancel() {
        ForgotPasswordPage forgot = new LoginPage(driver).open().clickForgotPassword();
        LoginPage login = forgot.clickCancel();
        Assert.assertTrue(login.isLoaded(), "Cancel should return to the login form");
        Assert.assertTrue(driver.getCurrentUrl().contains("/auth/login"));
    }

    @Test(description = "TC-OH-49 Password with surrounding spaces is rejected")
    public void passwordWithWhitespaceRejected() {
        LoginPage login = new LoginPage(driver).open();
        // Passwords are not trimmed: padded admin123 is a different password.
        login.login("Admin", " admin123 ");
        Assert.assertEquals(login.alertText(), "Invalid credentials");
        Assert.assertTrue(driver.getCurrentUrl().contains("/auth/login"),
                "Padded password should stay on the login page");
    }
}
