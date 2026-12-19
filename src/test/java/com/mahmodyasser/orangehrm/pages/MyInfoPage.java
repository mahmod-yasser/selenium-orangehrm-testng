package com.mahmodyasser.orangehrm.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/** My Info module: Personal Details of the logged-in (Admin) employee. */
public class MyInfoPage extends BasePage {

    public MyInfoPage(WebDriver driver) {
        super(driver);
    }

    public MyInfoPage open() {
        new NavPage(driver).goToModule("My Info");
        headingPresent("Personal Details");
        visible(By.name("firstName"));
        // Form renders empty, then the employee data loads asynchronously.
        wait.until(d -> {
            String value = d.findElement(By.name("firstName")).getAttribute("value");
            return value != null && !value.isBlank();
        });
        return this;
    }

    /**
     * Reloads the page and waits for Personal Details to repopulate, so a
     * value can be verified as stored (not just still in the form field).
     */
    public MyInfoPage refresh() {
        driver.navigate().refresh();
        headingPresent("Personal Details");
        visible(By.name("firstName"));
        wait.until(d -> {
            String value = d.findElement(By.name("firstName"))
                    .getAttribute("value");
            return value != null && !value.isBlank();
        });
        return this;
    }

    public boolean personalDetailsFieldsPresent() {
        return labelPresent("Employee Full Name")
                && labelPresent("Employee Id")
                && visible(By.name("firstName")).isDisplayed()
                && visible(By.name("lastName")).isDisplayed();
    }

    /** Contact Details tab of My Info (address / phone / email fields). */
    public MyInfoPage openContactDetails() {
        clickable(By.xpath("//a[normalize-space()='Contact Details']")).click();
        headingPresent("Contact Details");
        return this;
    }

    public boolean contactDetailsFieldsPresent() {
        return labelPresent("Street 1")
                && labelPresent("City")
                && labelPresent("Country")
                && labelPresent("Work Email");
    }

    public String firstName() {
        return visible(By.name("firstName")).getAttribute("value");
    }

    public void setFirstName(String value) {
        WebElement input = visible(By.name("firstName"));
        scrollTo(input);
        input.click();
        // Select-all + delete so the Vue model registers the change
        // (a plain clear() does not always trigger validation).
        input.sendKeys(org.openqa.selenium.Keys.chord(
                org.openqa.selenium.Keys.CONTROL, "a"));
        input.sendKeys(org.openqa.selenium.Keys.BACK_SPACE);
        if (!value.isEmpty()) {
            input.sendKeys(value);
        }
    }

    /**
     * Saves Personal Details (the first Save button on the page) and returns
     * the toast text, waiting for the toast to clear so a second save can be
     * observed independently.
     */
    /** Clicks the first Save button (Personal Details) without waiting for a toast. */
    public void savePersonalDetails() {
        WebElement save = clickable(By.xpath("(//button[normalize-space()='Save'])[1]"));
        scrollTo(save);
        save.click();
    }

    public String saveAndGetToast() {
        savePersonalDetails();
        String toast = toastText();
        try {
            new WebDriverWait(driver, Duration.ofSeconds(8)).until(
                    ExpectedConditions.invisibilityOfElementLocated(
                            By.cssSelector(".oxd-toast-content-text")));
        } catch (TimeoutException ignored) {
            // Toast still visible; its text is the same success message either way.
        }
        return toast;
    }
}
