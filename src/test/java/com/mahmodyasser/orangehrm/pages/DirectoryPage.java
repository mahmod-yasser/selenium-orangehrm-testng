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
        // Wait for the search to finish, not just for a (possibly stale,
        // pre-search) card to be on screen.
        // The spinner may not have appeared yet, so spinner-gone alone can
        // read stale pre-search cards. Wait until every visible card matches.
        String needle = firstName.toLowerCase();
        wait.until(d -> {
          try {
            var names = d.findElements(By.cssSelector(".orangehrm-directory-card-header"))
                    .stream().filter(WebElement::isDisplayed)
                    .map(e -> e.getText().trim().toLowerCase())
                    .filter(n -> !n.isEmpty()).toList();
            return !names.isEmpty() && names.stream().allMatch(n -> n.contains(needle));
          } catch (org.openqa.selenium.StaleElementReferenceException e) {
            return false; // cards re-rendered mid-read; keep waiting
          }
        });
    }

    /** Options of the Job Title filter dropdown, read from the live demo. */
    public List<String> jobTitleOptions() {
        return dropdownOptions("Job Title");
    }

    /** Names on every visible Directory card. */
    public List<String> cardNames() {
        // Explicit wait before counting cards (no implicit wait to lean on).
        visible(By.cssSelector(".orangehrm-directory-card-header"));
        return driver.findElements(By.cssSelector(".orangehrm-directory-card-header"))
                .stream().filter(WebElement::isDisplayed)
                .map(WebElement::getText).map(String::trim)
                .filter(name -> !name.isEmpty()).toList();
    }
}
