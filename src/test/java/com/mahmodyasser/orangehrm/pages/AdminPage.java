package com.mahmodyasser.orangehrm.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/** Admin module: System Users search (username / user role / reset). */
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
        WebElement input = inputByLabel("Username");
        input.clear();
        input.sendKeys(username);
        clickButton("Search");
        recordsText();
    }

    public void searchByRole(String role) {
        selectByLabel("User Role", role);
        clickButton("Search");
        recordsText();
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

    public String usernameValue() {
        return inputByLabel("Username").getAttribute("value");
    }
}
