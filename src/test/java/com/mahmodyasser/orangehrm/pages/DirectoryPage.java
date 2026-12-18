package com.mahmodyasser.orangehrm.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

/**
 * Directory module: employee cards and name search. The search term is read
 * from the first card because shared demo data changes over time.
 */
public class DirectoryPage extends BasePage {

    public DirectoryPage(WebDriver driver) {
        super(driver);
    }

    public DirectoryPage open() {
        new NavPage(driver).goToModule("Directory");
        waitBreadcrumb("Directory");
        visible(By.cssSelector(".orangehrm-directory-card"));
        return this;
    }

    public String firstCardFirstName() {
        String name = visible(By.cssSelector(".orangehrm-directory-card-header"))
                .getText().trim();
        return name.split("\\s+")[0];
    }

    public void searchByName(String firstName) {
        autocompleteByLabel("Employee Name", firstName);
        clickButton("Search");
        visible(By.cssSelector(".orangehrm-directory-card"));
    }

    /** Options of the Job Title filter dropdown, read from the live demo. */
    public List<String> jobTitleOptions() {
        return dropdownOptions("Job Title");
    }

    public List<String> cardNames() {
        return driver.findElements(By.cssSelector(".orangehrm-directory-card-header"))
                .stream().map(WebElement::getText).map(String::trim).toList();
    }
}
