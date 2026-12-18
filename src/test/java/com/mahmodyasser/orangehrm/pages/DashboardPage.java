package com.mahmodyasser.orangehrm.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/** Dashboard landing page and its widgets. */
public class DashboardPage extends BasePage {

    public DashboardPage(WebDriver driver) {
        super(driver);
    }

    public boolean isLoaded() {
        waitBreadcrumb("Dashboard");
        return driver.getCurrentUrl().contains("/dashboard");
    }

    /** Clicks a Quick Launch shortcut by its title, e.g. "Apply Leave". */
    public void clickQuickLaunch(String title) {
        WebElement shortcut = clickable(
                By.xpath("//button[@title='" + title + "']"));
        scrollTo(shortcut);
        shortcut.click();
    }

    /** True when the widget titled {@code title} is rendered (scrolled into view). */
    public boolean widgetVisible(String title) {
        WebElement widget = visible(By.xpath("//p[normalize-space()='" + title + "']"));
        scrollTo(widget);
        return widget.isDisplayed();
    }
}
