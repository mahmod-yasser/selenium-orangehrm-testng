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
        By by = By.xpath("//a[contains(@class,'oxd-main-menu-item')]"
                + "//span[normalize-space()='" + module + "']");
        for (int attempt = 0; attempt < 3; attempt++) {
            try {
                WebElement item = visible(by);
                scrollTo(item);
                item.click();
                return;
            } catch (org.openqa.selenium.StaleElementReferenceException e) {
                // Menu re-rendered; re-locate.
            }
        }
        visible(by).click();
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
        return wait.until(d -> {
            try {
                return d.findElements(By.cssSelector("input[type='password']"))
                        .stream().anyMatch(WebElement::isDisplayed);
            } catch (RuntimeException e) {
                return false;
            }
        });
    }

    /**
     * Submits a password on the Maintenance access prompt. Tests only ever
     * submit a wrong password, then verify the prompt is still shown (the
     * purge/archive tools stay locked and untouched).
     */
    public void submitMaintenancePassword(String password) {
        wait.until(d -> {
            try {
                WebElement input = d.findElement(
                        By.cssSelector("input[type='password']"));
                input.clear();
                input.sendKeys(password);
                return true;
            } catch (RuntimeException e) {
                return false;
            }
        });
        clickButton("Confirm");
    }

    /**
     * Waits for the error shown after a wrong Maintenance password (alert /
     * toast / field error) and returns its text. Callers assert on this
     * before checking the prompt remains, so the test cannot pass merely
     * because the prompt had not reacted yet.
     */
    public String waitMaintenanceErrorText() {
        By errors = By.cssSelector(".oxd-alert-content-text,"
                + " .oxd-toast-content-text,"
                + " .oxd-input-field-error-message");
        return wait.until(d -> {
            try {
                return d.findElements(errors).stream()
                        .filter(WebElement::isDisplayed)
                        .map(e -> e.getText().trim())
                        .filter(text -> !text.isEmpty())
                        .findFirst().orElse(null);
            } catch (RuntimeException e) {
                return null;
            }
        });
    }

    /** True while the Administrator Access password prompt is still shown. */
    public boolean maintenancePromptStillShown() {
        return headingPresent("Administrator Access")
                && wait.until(d -> {
                    try {
                        return d.findElements(
                                        By.cssSelector("input[type='password']"))
                                .stream().anyMatch(WebElement::isDisplayed);
                    } catch (RuntimeException e) {
                        return false;
                    }
                });
    }

    /**
     * Clicks the side-menu chevron that collapses/expands the menu. The
     * chevron slides with the menu, and a click during that animation can be
     * lost, so wait until its position is the same in two polls in a row.
     */
    public void toggleSideMenu() {
        By chevron = By.cssSelector(".oxd-main-menu-button");
        org.openqa.selenium.Rectangle[] previous = new org.openqa.selenium.Rectangle[1];
        wait.until(d -> {
            try {
                org.openqa.selenium.Rectangle current = d.findElement(chevron).getRect();
                boolean still = current.equals(previous[0]);
                previous[0] = current;
                return still;
            } catch (org.openqa.selenium.StaleElementReferenceException e) {
                return false;
            }
        });
        clickable(chevron).click();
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
        robustClick(By.xpath(
                "//a[contains(@class,'oxd-userdropdown-link')]"
                        + "[normalize-space()='" + item + "']"));
    }
}
