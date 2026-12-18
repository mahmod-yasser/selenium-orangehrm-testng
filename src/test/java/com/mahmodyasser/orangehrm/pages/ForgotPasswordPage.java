package com.mahmodyasser.orangehrm.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** "Forgot your password?" reset-request page. Tests never submit a real reset. */
public class ForgotPasswordPage extends BasePage {

    public ForgotPasswordPage(WebDriver driver) {
        super(driver);
    }

    public boolean isLoaded() {
        return headingPresent("Reset Password")
                && visible(By.name("username")).isDisplayed()
                && buttonPresent("Reset Password")
                && buttonPresent("Cancel");
    }

    /** Submits the form as-is (used with an empty username for validation). */
    public void clickResetPassword() {
        clickButton("Reset Password");
    }

    public LoginPage clickCancel() {
        clickButton("Cancel");
        return new LoginPage(driver);
    }
}
