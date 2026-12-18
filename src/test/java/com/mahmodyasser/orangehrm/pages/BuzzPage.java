package com.mahmodyasser.orangehrm.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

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

    /**
     * Types into the post composer without posting, and returns the composer
     * text. Nothing is published to the shared demo feed.
     */
    public String typeInComposer(String text) {
        WebElement composer = visible(
                By.cssSelector("textarea[placeholder=\"What's on your mind?\"]"));
        composer.click();
        composer.sendKeys(text);
        return composer.getAttribute("value");
    }

    public boolean composerPresent() {
        return visible(By.cssSelector("textarea[placeholder=\"What's on your mind?\"]"))
                .isDisplayed();
    }
}
