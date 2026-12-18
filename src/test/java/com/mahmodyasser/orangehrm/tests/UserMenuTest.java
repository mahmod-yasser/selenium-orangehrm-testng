package com.mahmodyasser.orangehrm.tests;

import com.mahmodyasser.orangehrm.base.BaseTest;
import com.mahmodyasser.orangehrm.pages.LoginPage;
import com.mahmodyasser.orangehrm.pages.NavPage;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Top-right user dropdown: About, Support, Change Password, Logout.
 * Cases TC-OH-45 to TC-OH-48 in TEST_CASES.md.
 */
public class UserMenuTest extends BaseTest {

    @Test(description = "TC-OH-45 About dialog shows company and version info")
    public void aboutDialog() {
        loginAsAdmin();
        new NavPage(driver).clickUserMenuItem("About");
        String dialog = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector(".oxd-dialog-container"))).getText();
        Assert.assertTrue(dialog.contains("About"), "Dialog should be titled About");
        Assert.assertTrue(dialog.contains("Company Name"),
                "Dialog should show Company Name, got: " + dialog);
        Assert.assertTrue(dialog.contains("Version"),
                "Dialog should show Version, got: " + dialog);
        wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector(".oxd-dialog-close-button"))).click();
        Assert.assertTrue(wait.until(ExpectedConditions.invisibilityOfElementLocated(
                By.cssSelector(".oxd-dialog-container"))), "Dialog should close");
    }

    @Test(description = "TC-OH-46 Support opens the OrangeHRM support page")
    public void supportPage() {
        loginAsAdmin();
        NavPage nav = new NavPage(driver);
        nav.clickUserMenuItem("Support");
        nav.waitUrlContains("support");
        Assert.assertTrue(driver.getCurrentUrl().contains("support"),
                "Support URL expected, got: " + driver.getCurrentUrl());
        Assert.assertTrue(wait.until(d -> {
            String body = d.findElement(By.tagName("body")).getText();
            return body.contains("Getting Started") || body.contains("Support");
        }), "Support page content should load");
    }

    @Test(description = "TC-OH-47 Change Password page validates empty fields")
    public void changePasswordValidation() {
        loginAsAdmin();
        NavPage nav = new NavPage(driver);
        nav.clickUserMenuItem("Change Password");
        Assert.assertTrue(nav.headingPresent("Change Password"),
                "Change Password heading should be visible");
        Assert.assertTrue(nav.labelPresent("Current Password")
                        && nav.labelPresent("New Password")
                        && nav.labelPresent("Confirm Password"),
                "Current/New/Confirm password fields should be present");
        // Submit empty: validation only, the demo password is never changed.
        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[normalize-space()='Save']"))).click();
        Assert.assertTrue(nav.requiredCount() >= 3,
                "Empty Change Password form should flag all three fields");
    }

    @Test(description = "TC-OH-48 Logout returns to the login page")
    public void logout() {
        loginAsAdmin();
        new NavPage(driver).clickUserMenuItem("Logout");
        Assert.assertTrue(new LoginPage(driver).isLoaded(),
                "Logout should return to the login form");
        Assert.assertTrue(driver.getCurrentUrl().contains("/auth/login"));
    }
}
