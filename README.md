# Selenium + Java + TestNG — OrangeHRM

[![Tests](https://github.com/mahmod-yasser/selenium-orangehrm-testng/actions/workflows/tests.yml/badge.svg)](https://github.com/mahmod-yasser/selenium-orangehrm-testng/actions/workflows/tests.yml)


UI automation practice project against the public
[OrangeHRM demo](https://opensource-demo.orangehrmlive.com/) (Admin / admin123).

## What it covers — 74 test executions

55 `@Test` methods, 4 of them data-driven (74 executions total). Every case is
listed in [TEST_CASES.md](TEST_CASES.md) as TC-OH-01…TC-OH-74.

- **Login & forgot password (11)** — valid login; invalid matrix (wrong
  password, wrong username, password case-sensitivity, password padded with
  spaces); empty-field validation (both / username only / password only);
  Reset Password page, its empty-form validation, and Cancel.
- **Dashboard (7)** — widgets: Time at Work, My Actions, Quick Launch, Buzz
  Latest Posts, Employees on Leave Today, Employee Distribution by Sub Unit;
  plus the Quick Launch "Apply Leave" shortcut opening the Apply Leave form.
- **Side-menu navigation (15)** — data-driven to Admin, PIM, Leave, Time,
  Recruitment, My Info, Performance, Dashboard, Directory, Claim and Buzz
  (URL + breadcrumb/heading asserted), the password-gated Maintenance prompt
  (including a wrong-password attempt that stays locked), the side-menu
  search filter, and menu collapse/expand.
- **Admin (8)** — System Users search by username and by User Role, Reset,
  unknown-username search, User Role (Admin/ESS) and Status
  (Enabled/Disabled) dropdown options, Job Titles and Work Shifts pages.
- **PIM (7)** — employee list structure, search by Employee Id and by name
  (search terms read from the list itself), unknown-Id search, Add Employee
  required-field validation, Cancel, and the Create Login Details toggle
  (no record is created).
- **My Info (4)** — Personal Details fields; edit first name, save, revert;
  Contact Details tab; clearing the first name flags "Required" (value
  restored, stored name unchanged).
- **Module pages (18)** — Leave List filters, Apply/Assign Leave forms and
  empty-Apply validation, Time timesheet search and Punch In/Out page
  (never punched), Recruitment Candidates/Vacancies tabs, candidate filters
  and Add Candidate validation, Performance Manage Reviews and KPIs, Claim
  Submit form and its empty-form validation, Directory name search and Job
  Title dropdown options, Buzz feed and composer typing (never posted).
- **User dropdown (4)** — About dialog, Support page, Change Password
  validation (password never changed), Logout.

The demo is a shared public instance whose data changes as other visitors use
it, so assertions target structure, headers and presence rather than exact
record counts or names (only the built-in `Admin` account is asserted by
name). Tests avoid mutating shared data: Maintenance is never unlocked (only
a wrong password is tried), no employee/candidate/leave/claim record is
created (forms are only validated empty, cancelled or abandoned), the punch
button and Buzz Post are never clicked, and the one edit (My Info first
name) is reverted in the same test.

## Structure

Page Object Model under `src/test/java/com/mahmodyasser/orangehrm/`:

- `base/BaseTest` — fresh headless Chrome per method (`@BeforeMethod`),
  explicit `WebDriverWait` only (no implicit wait), `loginAsAdmin()` helper.
- `base/ScreenshotListener` — TestNG listener (registered in `testng.xml`)
  that saves a screenshot to `target/screenshots/` on every test failure.
- `pages/` — `BasePage` (shared waits/locators), `LoginPage`,
  `ForgotPasswordPage`, `DashboardPage`, `NavPage` (side menu + user
  dropdown), `AdminPage`, `PimPage`, `MyInfoPage`, `LeavePage`, `TimePage`,
  `RecruitmentPage`, `PerformancePage`, `ClaimPage`, `DirectoryPage`,
  `BuzzPage`.
- `tests/` — one class per area: `LoginTest`, `DashboardTest`,
  `NavigationTest`, `AdminTest`, `PimTest`, `MyInfoTest`, `ModulePagesTest`,
  `UserMenuTest` (wired in `testng.xml`).

## Tech

Java 17 · Selenium WebDriver 4.55 · TestNG 7.10 · Maven · Page Object Model.
Selenium Manager resolves ChromeDriver automatically.

## Run

```bash
mvn test                      # headless Chrome, all 74 executions
mvn test -Dheadless=false     # watch it run
```

Search tests assert that every visible row matches the filter (not just
that a matching value appears somewhere), and records-line checks use an
anchored `(n) Record(s) Found` match so `No Records Found` cannot pass as
"records shown". CI (`.github/workflows/tests.yml`) runs the suite on
Java 17 with headless Chrome on every push/PR and uploads failure
screenshots plus Surefire reports as artifacts when a run fails.

## About

Practice project by Mahmod Yasser Agamy — Manual/API QA Engineer (3+ years,
ISTQB Foundation) transitioning into test automation. Built against a public
demo site for learning; not production work.
