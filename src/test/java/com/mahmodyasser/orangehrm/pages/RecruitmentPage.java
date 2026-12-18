package com.mahmodyasser.orangehrm.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Recruitment module: Candidates/Vacancies tabs, candidate filters and Add Candidate form. */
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

    public boolean candidateFiltersPresent() {
        return labelPresent("Job Title")
                && labelPresent("Vacancy")
                && labelPresent("Status")
                && labelPresent("Candidate Name")
                && labelPresent("Keywords")
                && labelPresent("Method of Application");
    }

    /** Add Candidate form; only validated empty, no candidate is created. */
    public RecruitmentPage openAddCandidate() {
        clickButton("Add");
        headingPresent("Add Candidate");
        return this;
    }

    public boolean addCandidateFormPresent() {
        return visible(By.cssSelector("input[placeholder='First Name']")).isDisplayed()
                && visible(By.cssSelector("input[placeholder='Last Name']")).isDisplayed()
                && labelPresent("Email")
                && labelPresent("Contact Number");
    }

    /** Saves the empty Add Candidate form to trigger required-field validation. */
    public void saveAddCandidate() {
        clickButton("Save");
    }

    public boolean addButtonPresent() {
        return buttonPresent("Add");
    }
}
