package com.mahmodyasser.orangehrm.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** OrangeHRM demo login page (public demo credentials: Admin / admin123). */
public class LoginPage extends BasePage {
    public static final String URL =
            "https://opensource-demo.orangehrmlive.com/web/index.php/auth/login";

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public LoginPage open() {
        driver.get(URL);
        visible(By.name("username"));
        return this;
    }

    public void login(String username, String password) {
        visible(By.name("username")).sendKeys(username);
        visible(By.name("password")).sendKeys(password);
        org.openqa.selenium.WebElement submit =
                clickable(By.cssSelector("button[type='submit']"));
        scrollTo(submit);
        try {
            submit.click();
        } catch (RuntimeException e) {
            ((org.openqa.selenium.JavascriptExecutor) driver)
                    .executeScript("arguments[0].click();", submit);
        }
    }

    /** Error banner text, e.g. "Invalid credentials". */
    public String alertText() {
        return visible(By.cssSelector(".oxd-alert-content-text")).getText().trim();
    }

    public boolean isLoaded() {
        return visible(By.name("username")).isDisplayed()
                && driver.findElement(By.name("password")).isDisplayed();
    }

    public ForgotPasswordPage clickForgotPassword() {
        clickable(By.cssSelector(".orangehrm-login-forgot-header")).click();
        return new ForgotPasswordPage(driver);
    }
}
