package com.mahmodyasser.orangehrm.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;

/**
 * Global navigation: side menu (module links + menu search filter) and the
 * top-right user dropdown (About / Support / Change Password / Logout).
 */
public class NavPage extends BasePage {

    public NavPage(WebDriver driver) {
        super(driver);
    }

    /** Clicks a side-menu module by its visible name, e.g. "PIM", "My Info". */
    public void goToModule(String module) {
        WebElement item = visible(By.xpath(
                "//a[contains(@class,'oxd-main-menu-item')]"
                        + "//span[normalize-space()='" + module + "']"));
        scrollTo(item);
        item.click();
    }

    public void waitUrlContains(String part) {
        wait.until(ExpectedConditions.urlContains(part));
    }

    /** Names of the side-menu items currently visible (after menu search filtering). */
    public List<String> visibleMenuNames() {
        return driver.findElements(By.cssSelector(".oxd-main-menu-item--name")).stream()
                .filter(WebElement::isDisplayed)
                .map(e -> e.getText().trim())
                .toList();
    }

    /** Types into the side-menu search box and waits for the filter to apply. */
    public List<String> searchMenu(String text) {
        visible(By.cssSelector(".oxd-main-menu-search input")).sendKeys(text);
        wait.until(d -> {
            List<String> names = visibleMenuNames();
            return names.contains(text) && names.size() < 12;
        });
        return visibleMenuNames();
    }

    /**
     * Maintenance is password-gated: opening it asks for the admin password
     * before showing purge/archive tools. Returns true when that prompt shows.
     * The password is deliberately never entered in tests.
     */
    public boolean maintenancePasswordPromptVisible() {
        goToModule("Maintenance");
        return visible(By.cssSelector("input[type='password']")).isDisplayed();
    }

    public void openUserMenu() {
        clickable(By.cssSelector(".oxd-userdropdown-tab")).click();
    }

    /** Opens the user dropdown and clicks an item, e.g. "About", "Logout". */
    public void clickUserMenuItem(String item) {
        openUserMenu();
        clickable(By.xpath("//a[contains(@class,'oxd-userdropdown-link')]"
                + "[normalize-space()='" + item + "']")).click();
    }
}
