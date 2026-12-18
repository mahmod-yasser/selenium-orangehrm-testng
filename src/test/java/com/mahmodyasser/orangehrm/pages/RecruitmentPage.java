package com.mahmodyasser.orangehrm.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Recruitment module: Candidates and Vacancies tabs. */
public class RecruitmentPage extends BasePage {

    public RecruitmentPage(WebDriver driver) {
        super(driver);
    }

    public RecruitmentPage open() {
        new NavPage(driver).goToModule("Recruitment");
        headingPresent("Candidates");
        return this;
    }

    public RecruitmentPage openVacancies() {
        clickable(By.xpath("//a[contains(@class,'oxd-topbar-body-nav-tab-item')]"
                + "[normalize-space()='Vacancies']")).click();
        headingPresent("Vacancies");
        return this;
    }

    public boolean addButtonPresent() {
        return buttonPresent("Add");
    }
}
