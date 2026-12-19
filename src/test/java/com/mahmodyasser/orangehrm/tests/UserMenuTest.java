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
        By dialogBy = By.xpath("//div[contains(@class,'oxd-dialog-container')"
                + " or contains(@class,'oxd-dialog-sheet')]");
        wait.until(ExpectedConditions.visibilityOfElementLocated(dialogBy));
        // Dialog content loads asynchronously; wait for its text, not just the shell.
        String dialog = wait.until(d -> {
            try {
                String text = d.findElement(dialogBy).getText();
                return text.contains("Company Name") ? text : null;
            } catch (RuntimeException e) {
                return null;
            }
        });
        Assert.assertTrue(dialog.contains("About"), "Dialog should be titled About");
        Assert.assertTrue(dialog.contains("Company Name"),
                "Dialog should show Company Name, got: " + dialog);
        Assert.assertTrue(dialog.contains("Version"),
                "Dialog should show Version, got: " + dialog);
        wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector(".oxd-dialog-close-button"))).click();
        Assert.assertTrue(wait.until(ExpectedConditions.invisibilityOfElementLocated(
                By.xpath("//div[contains(@class,'oxd-dialog-container')"
                        + " or contains(@class,'oxd-dialog-sheet')]"))),
                "Dialog should close");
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
        nav.waitUrlContains("updatePassword");
        Assert.assertTrue(nav.waitLabel("Current Password"),
                "Change Password form should be visible");
        // Explicit wait before counting the password fields.
        wait.until(d -> d.findElements(
                By.cssSelector("input[type='password']")).size() >= 3);
        Assert.assertTrue(driver.findElements(
                        By.cssSelector("input[type='password']")).size() >= 3,
                "Current/New/Confirm password fields should be present");
        // Submit empty: validation only, the demo password is never changed.
        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[normalize-space()='Save']"))).click();
        Assert.assertTrue(nav.requiredCount() >= 1
                        && driver.getCurrentUrl().contains("updatePassword"),
                "Empty Change Password form should flag required fields and stay on page");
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
