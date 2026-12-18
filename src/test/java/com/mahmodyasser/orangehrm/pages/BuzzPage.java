package com.mahmodyasser.orangehrm.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Buzz module: company social feed with its post composer. */
public class BuzzPage extends BasePage {

    public BuzzPage(WebDriver driver) {
        super(driver);
    }

    public BuzzPage open() {
        new NavPage(driver).goToModule("Buzz");
        waitBreadcrumb("Buzz");
        return this;
    }

    public boolean composerPresent() {
        return visible(By.cssSelector("textarea[placeholder=\"What's on your mind?\"]"))
                .isDisplayed();
    }
}
