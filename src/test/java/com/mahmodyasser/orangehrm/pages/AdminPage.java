package com.mahmodyasser.orangehrm.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

/** Admin module: System Users search, filter dropdowns, Job Titles / Work Shifts. */
public class AdminPage extends BasePage {

    public AdminPage(WebDriver driver) {
        super(driver);
    }

    public AdminPage open() {
        new NavPage(driver).goToModule("Admin");
        headingPresent("User Management");
        return this;
    }

    public void searchByUsername(String username) {
        String before = recordsText();
        WebElement input = inputByLabel("Username");
        input.clear();
        input.sendKeys(username);
        clickButton("Search");
        waitRecordsChanged(before);
    }

    public void searchByRole(String role) {
        String before = recordsText();
        selectByLabel("User Role", role);
        clickButton("Search");
        waitRecordsChanged(before);
    }

    public void typeUsername(String username) {
        WebElement input = inputByLabel("Username");
        input.clear();
        input.sendKeys(username);
    }

    public void clickReset() {
        clickButton("Reset");
        wait.until(d -> usernameValue().isEmpty());
    }

    /** Options of the User Role filter dropdown (Admin / ESS). */
    public List<String> userRoleOptions() {
        return dropdownOptions("User Role");
    }

    /** Options of the Status filter dropdown (Enabled / Disabled). */
    public List<String> statusOptions() {
        return dropdownOptions("Status");
    }

    /** Job &gt; Job Titles list page. */
    public AdminPage openJobTitles() {
        clickTopbarItem("Job", "Job Titles");
        headingPresent("Job Titles");
        recordsText();
        return this;
    }

    /** Job &gt; Work Shifts list page. */
    public AdminPage openWorkShifts() {
        clickTopbarItem("Job", "Work Shifts");
        headingPresent("Work Shifts");
        recordsText();
        return this;
    }

    /** Username cell (column 1) of every visible System Users row. */
    public List<String> visibleUsernames() {
        return visibleColumn(1);
    }

    /** User Role cell (column 2) of every visible System Users row. */
    public List<String> visibleUserRoles() {
        return visibleColumn(2);
    }

    public String usernameValue() {
        return inputByLabel("Username").getAttribute("value");
    }
}
