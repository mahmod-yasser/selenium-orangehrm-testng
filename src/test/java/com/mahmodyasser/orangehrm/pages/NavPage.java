package com.mahmodyasser.orangehrm.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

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
     * The correct password is deliberately never entered in tests, so the
     * module is never unlocked.
     */
    public boolean maintenancePasswordPromptVisible() {
        goToModule("Maintenance");
        return visible(By.cssSelector("input[type='password']")).isDisplayed();
    }

    /**
     * Submits a password on the Maintenance access prompt. Tests only ever
     * submit a wrong password, then verify the prompt is still shown (the
     * purge/archive tools stay locked and untouched).
     */
    public void submitMaintenancePassword(String password) {
        visible(By.cssSelector("input[type='password']")).sendKeys(password);
        clickButton("Confirm");
    }

    /** True while the Administrator Access password prompt is still shown. */
    public boolean maintenancePromptStillShown() {
        return headingPresent("Administrator Access")
                && visible(By.cssSelector("input[type='password']")).isDisplayed();
    }

    /** Clicks the side-menu chevron that collapses/expands the menu. */
    public void toggleSideMenu() {
        clickable(By.cssSelector(".oxd-main-menu-button")).click();
    }

    /** Waits until the collapsed menu hides its item labels. */
    public void waitSideMenuCollapsed() {
        wait.until(d -> visibleMenuNames().isEmpty());
    }

    /** Waits until the expanded menu shows the {@code module} label again. */
    public void waitSideMenuExpanded(String module) {
        wait.until(d -> visibleMenuNames().contains(module));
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
