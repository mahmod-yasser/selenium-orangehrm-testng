package com.mahmodyasser.orangehrm.tests;

import com.mahmodyasser.orangehrm.base.BaseTest;
import com.mahmodyasser.orangehrm.pages.BuzzPage;
import com.mahmodyasser.orangehrm.pages.DirectoryPage;
import com.mahmodyasser.orangehrm.pages.LeavePage;
import com.mahmodyasser.orangehrm.pages.RecruitmentPage;
import com.mahmodyasser.orangehrm.pages.TimePage;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;

/**
 * Deeper checks inside Leave, Time, Recruitment, Directory and Buzz.
 * Cases TC-OH-39 to TC-OH-44 in TEST_CASES.md. Structure/presence only:
 * record counts and names on the shared demo are not assumed.
 */
public class ModulePagesTest extends BaseTest {

    @Test(description = "TC-OH-39 Leave List shows date/status/type filters")
    public void leaveListFilters() {
        loginAsAdmin();
        LeavePage leave = new LeavePage(driver).open();
        Assert.assertEquals(leave.breadcrumb(), "Leave");
        Assert.assertTrue(leave.filtersPresent(),
                "From/To Date, status and leave-type filters should be present");
    }

    @Test(description = "TC-OH-40 Time opens employee timesheet search")
    public void timeTimesheetsPage() {
        loginAsAdmin();
        TimePage time = new TimePage(driver).open();
        Assert.assertEquals(time.breadcrumb(), "Time");
        Assert.assertTrue(time.timesheetSearchPresent(),
                "Employee Name field and View button should be present");
    }

    @Test(description = "TC-OH-41 Recruitment Candidates tab loads with records line")
    public void recruitmentCandidates() {
        loginAsAdmin();
        RecruitmentPage recruitment = new RecruitmentPage(driver).open();
        Assert.assertEquals(recruitment.breadcrumb(), "Recruitment");
        Assert.assertTrue(recruitment.recordsText().contains("Records Found")
                        || recruitment.recordsText().contains("Record Found"),
                "Candidates records line should be shown");
    }

    @Test(description = "TC-OH-42 Recruitment Vacancies tab loads")
    public void recruitmentVacancies() {
        loginAsAdmin();
        RecruitmentPage recruitment = new RecruitmentPage(driver).open().openVacancies();
        Assert.assertTrue(driver.getCurrentUrl().contains("/recruitment/viewJobVacancy"),
                "Vacancies tab URL expected, got: " + driver.getCurrentUrl());
        Assert.assertTrue(recruitment.addButtonPresent(),
                "Vacancies page should offer an Add button");
    }

    @Test(description = "TC-OH-43 Directory search by name finds the employee card")
    public void directorySearchByName() {
        loginAsAdmin();
        DirectoryPage directory = new DirectoryPage(driver).open();
        String firstName = directory.firstCardFirstName();
        directory.searchByName(firstName);
        List<String> cards = directory.cardNames();
        Assert.assertTrue(cards.stream().anyMatch(name -> name.contains(firstName)),
                "Directory results should include " + firstName + ", got " + cards);
    }

    @Test(description = "TC-OH-44 Buzz feed loads with post composer")
    public void buzzFeedLoads() {
        loginAsAdmin();
        BuzzPage buzz = new BuzzPage(driver).open();
        Assert.assertEquals(buzz.breadcrumb(), "Buzz");
        Assert.assertTrue(buzz.composerPresent(),
                "Buzz post composer should be present");
    }
}
