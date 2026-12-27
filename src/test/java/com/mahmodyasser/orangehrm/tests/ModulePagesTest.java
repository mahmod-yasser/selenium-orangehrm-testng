package com.mahmodyasser.orangehrm.tests;

import com.mahmodyasser.orangehrm.base.BaseTest;
import com.mahmodyasser.orangehrm.pages.BuzzPage;
import com.mahmodyasser.orangehrm.pages.ClaimPage;
import com.mahmodyasser.orangehrm.pages.DirectoryPage;
import com.mahmodyasser.orangehrm.pages.LeavePage;
import com.mahmodyasser.orangehrm.pages.PerformancePage;
import com.mahmodyasser.orangehrm.pages.RecruitmentPage;
import com.mahmodyasser.orangehrm.pages.TimePage;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.Test;

import java.util.List;

/**
 * Deeper checks inside Leave, Time, Recruitment, Performance, Claim,
 * Directory and Buzz. Cases TC-OH-39 to TC-OH-44 and TC-OH-63 to TC-OH-74
 * in TEST_CASES.md. Structure/presence and empty-form validation only:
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
        Assert.assertTrue(driver.getCurrentUrl().contains("/recruitment/viewCandidates"),
                "Candidates tab URL expected, got: " + driver.getCurrentUrl());
        // Visitors can delete every candidate on the shared demo, so an empty
        // list is legitimate; the records line itself must be well formed.
        Assert.assertTrue(recruitment.recordsLineShown(),
                "Candidates records line should be shown, got: "
                        + recruitment.recordsText());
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
        Assert.assertFalse(cards.isEmpty(),
                "Directory search should show at least one card");
        Assert.assertTrue(cards.stream().allMatch(name -> name.toLowerCase()
                        .contains(firstName.toLowerCase())),
                "Every visible Directory card should match " + firstName
                        + ", got " + cards);
    }

    @Test(description = "TC-OH-44 Buzz feed loads with post composer")
    public void buzzFeedLoads() {
        loginAsAdmin();
        BuzzPage buzz = new BuzzPage(driver).open();
        Assert.assertEquals(buzz.breadcrumb(), "Buzz");
        Assert.assertTrue(buzz.composerPresent(),
                "Buzz post composer should be present");
    }

    @Test(description = "TC-OH-63 Apply Leave form shows type/date/comment fields")
    public void applyLeaveForm() {
        loginAsAdmin();
        LeavePage leave = new LeavePage(driver).open().openApplyLeave();
        Assert.assertTrue(driver.getCurrentUrl().contains("applyLeave"),
                "Apply Leave URL expected, got: " + driver.getCurrentUrl());
        Assert.assertTrue(leave.applyLeaveFormPresent()
                        || leave.noLeaveBalanceMessagePresent(),
                "Leave Type / From Date / To Date / Comments, or the "
                        + "no-leave-balance message on the shared demo, should show");
    }

    @Test(description = "TC-OH-64 Apply Leave with empty form shows 'Required' validation")
    public void applyLeaveEmptyValidation() {
        loginAsAdmin();
        LeavePage leave = new LeavePage(driver).open().openApplyLeave();
        if (leave.noLeaveBalanceMessagePresent()
                && !leave.applyLeaveFormPresent()) {
            // Shared demo state: no form to submit when there is no balance.
            // Skip honestly instead of passing on a tautology.
            throw new SkipException(
                    "No leave types/balance on the shared demo: "
                            + "Apply Leave form not available to validate");
        } else {
            // Empty submit only: validation fires, no leave request is created.
            leave.submitEmptyApplyLeave();
            Assert.assertTrue(leave.requiredCount() >= 1,
                    "Empty Apply Leave form should flag required fields");
        }
        Assert.assertTrue(driver.getCurrentUrl().contains("applyLeave"),
                "Invalid form should stay on the Apply Leave page");
    }

    @Test(description = "TC-OH-65 Assign Leave form shows employee/type/date fields")
    public void assignLeaveForm() {
        loginAsAdmin();
        LeavePage leave = new LeavePage(driver).open().openAssignLeave();
        Assert.assertTrue(driver.getCurrentUrl().contains("assignLeave"),
                "Assign Leave URL expected, got: " + driver.getCurrentUrl());
        Assert.assertTrue(leave.assignLeaveFormPresent(),
                "Employee Name / Leave Type / From Date / To Date should be present");
    }

    @Test(description = "TC-OH-66 Punch In/Out page shows date/time/note fields")
    public void punchInOutPage() {
        loginAsAdmin();
        TimePage time = new TimePage(driver).open().openPunchInOut();
        Assert.assertTrue(driver.getCurrentUrl().contains("/attendance/punchIn")
                        || driver.getCurrentUrl().contains("/attendance/punchOut"),
                "Punch page should open the attendance punch screen, got: "
                        + driver.getCurrentUrl());
        Assert.assertTrue(time.punchFormPresent(),
                "Date / Time / Note fields and the In/Out button should be present");
        // The punch button is deliberately never clicked.
    }

    @Test(description = "TC-OH-67 Recruitment Candidates filters are present")
    public void recruitmentCandidateFilters() {
        loginAsAdmin();
        RecruitmentPage recruitment = new RecruitmentPage(driver).open();
        Assert.assertTrue(recruitment.candidateFiltersPresent(),
                "Job Title / Vacancy / Status / Candidate Name / Keywords / "
                        + "Method of Application filters should be present");
    }

    @Test(description = "TC-OH-68 Add Candidate with empty form shows 'Required' validation")
    public void addCandidateEmptyValidation() {
        loginAsAdmin();
        RecruitmentPage recruitment =
                new RecruitmentPage(driver).open().openAddCandidate();
        Assert.assertTrue(recruitment.addCandidateFormPresent(),
                "First/Last Name, Email and Contact Number should be present");
        // Empty save only: validation fires, no candidate is created.
        recruitment.saveAddCandidate();
        Assert.assertTrue(recruitment.requiredCount() >= 3,
                "Empty Add Candidate form should flag First Name, Last Name and Email");
        Assert.assertTrue(driver.getCurrentUrl().contains("addCandidate"),
                "Invalid form should stay on the Add Candidate page");
    }

    @Test(description = "TC-OH-69 Performance Manage Reviews loads with filters and records")
    public void performanceManageReviews() {
        loginAsAdmin();
        PerformancePage performance =
                new PerformancePage(driver).open().openManageReviews();
        Assert.assertEquals(performance.breadcrumb(), "Performance");
        Assert.assertTrue(performance.manageReviewsFiltersPresent(),
                "Employee Name / Job Title filters and Search/Reset should be present");
        // Either state is legitimate here, but the line must be one of the
        // two well-formed forms (anchored match, not a substring check).
        Assert.assertTrue(performance.recordsLineShown(),
                "Manage Reviews records line should be shown, got: "
                        + performance.recordsText());
    }

    @Test(description = "TC-OH-70 Performance KPIs page loads with records and Add")
    public void performanceKpis() {
        loginAsAdmin();
        PerformancePage performance = new PerformancePage(driver).open().openKpis();
        Assert.assertTrue(driver.getCurrentUrl().contains("/performance/"),
                "KPIs page should stay in Performance, got: " + driver.getCurrentUrl());
        Assert.assertTrue(performance.headingPresent("Key Performance Indicators"),
                "KPIs heading should be visible");
        Assert.assertTrue(performance.buttonPresent("Add"),
                "KPIs page should offer an Add button");
    }

    @Test(description = "TC-OH-71 Submit Claim form shows event/currency/remarks fields")
    public void submitClaimForm() {
        loginAsAdmin();
        ClaimPage claim = new ClaimPage(driver).open().openSubmitClaim();
        Assert.assertTrue(driver.getCurrentUrl().contains("submitClaim"),
                "Submit Claim URL expected, got: " + driver.getCurrentUrl());
        Assert.assertTrue(claim.submitClaimFormPresent(),
                "Event / Currency / Remarks fields and Create button should be present");
    }

    @Test(description = "TC-OH-72 Submit Claim with empty form shows 'Required' validation")
    public void submitClaimEmptyValidation() {
        loginAsAdmin();
        ClaimPage claim = new ClaimPage(driver).open().openSubmitClaim();
        // Empty submit only: validation fires, no claim is created.
        claim.submitEmptyClaim();
        Assert.assertTrue(claim.requiredCount() >= 2,
                "Empty Submit Claim form should flag Event and Currency");
        Assert.assertTrue(driver.getCurrentUrl().contains("submitClaim"),
                "Invalid form should stay on the Submit Claim page");
    }

    @Test(description = "TC-OH-73 Directory Job Title filter offers real job titles")
    public void directoryJobTitleOptions() {
        loginAsAdmin();
        DirectoryPage directory = new DirectoryPage(driver).open();
        List<String> options = directory.jobTitleOptions();
        Assert.assertTrue(options.size() > 1,
                "Job Title dropdown should list options, got " + options);
        Assert.assertTrue(options.stream()
                        .anyMatch(option -> !option.contains("Select")),
                "Job Title dropdown should offer at least one real job title, got "
                        + options);
    }

    @Test(description = "TC-OH-74 Buzz composer holds typed text and Post stays enabled (demo enables Post before typing)")
    public void buzzComposerTyping() {
        loginAsAdmin();
        BuzzPage buzz = new BuzzPage(driver).open();
        Assert.assertTrue(buzz.composerPresent(),
                "Buzz post composer should be present");
        // Verified on the live demo: Post is enabled even before typing,
        // so only the typed-text behaviour is asserted here.
        String typed = buzz.typeInComposer("Hello from a practice test");
        Assert.assertEquals(typed, "Hello from a practice test",
                "Composer should hold the typed text");
        Assert.assertTrue(buzz.buttonEnabled("Post"),
                "Post button should be enabled once the composer has text");
        // The post is deliberately never published to the shared feed.
    }
}
