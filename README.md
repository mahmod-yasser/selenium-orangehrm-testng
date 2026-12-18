# Selenium + Java + TestNG — OrangeHRM

UI automation practice project against the public
[OrangeHRM demo](https://opensource-demo.orangehrmlive.com/) (Admin / admin123).

## What it covers — 48 test executions

29 `@Test` methods, 4 of them data-driven (48 executions total). Every case is
listed in [TEST_CASES.md](TEST_CASES.md) as TC-OH-01…TC-OH-48.

- **Login & forgot password (10)** — valid login; invalid matrix (wrong
  password, wrong username, password case-sensitivity); empty-field validation
  (both / username only / password only); Reset Password page, its empty-form
  validation, and Cancel.
- **Dashboard widgets (6)** — Time at Work, My Actions, Quick Launch, Buzz
  Latest Posts, Employees on Leave Today, Employee Distribution by Sub Unit.
- **Side-menu navigation (13)** — data-driven to Admin, PIM, Leave, Time,
  Recruitment, My Info, Performance, Dashboard, Directory, Claim and Buzz
  (URL + breadcrumb/heading asserted), the password-gated Maintenance prompt,
  and the side-menu search filter.
- **Admin (3)** — System Users search by username and by User Role, Reset.
- **PIM (4)** — employee list structure, search by Employee Id and by name
  (search terms read from the list itself), Add Employee required-field
  validation (no record is created).
- **My Info (2)** — Personal Details fields; edit first name, save, revert.
- **Module pages (6)** — Leave List filters, Time timesheet search,
  Recruitment Candidates/Vacancies tabs, Directory name search, Buzz feed.
- **User dropdown (4)** — About dialog, Support page, Change Password
  validation (password never changed), Logout.

The demo is a shared public instance whose data changes as other visitors use
it, so assertions target structure, headers and presence rather than exact
record counts or names (only the built-in `Admin` account is asserted by
name). Tests avoid mutating shared data: Maintenance is never unlocked, no
employee is created, and the one edit (My Info first name) is reverted in the
same test.

## Structure

Page Object Model under `src/test/java/com/mahmodyasser/orangehrm/`:

- `base/BaseTest` — fresh headless Chrome per method (`@BeforeMethod`),
  `loginAsAdmin()` helper.
- `pages/` — `BasePage` (shared waits/locators), `LoginPage`,
  `ForgotPasswordPage`, `DashboardPage`, `NavPage` (side menu + user
  dropdown), `AdminPage`, `PimPage`, `MyInfoPage`, `LeavePage`, `TimePage`,
  `RecruitmentPage`, `DirectoryPage`, `BuzzPage`.
- `tests/` — one class per area: `LoginTest`, `DashboardTest`,
  `NavigationTest`, `AdminTest`, `PimTest`, `MyInfoTest`, `ModulePagesTest`,
  `UserMenuTest` (wired in `testng.xml`).

## Tech

Java 17 · Selenium WebDriver 4.21 · TestNG 7.10 · Maven · Page Object Model.
Selenium Manager resolves ChromeDriver automatically.

## Run

```bash
mvn test                      # headless Chrome, all 48 executions
mvn test -Dheadless=false     # watch it run
```

## About

Practice project by Mahmod Yasser Agamy — Manual/API QA Engineer (3+ years,
ISTQB Foundation) transitioning into test automation. Built against a public
demo site for learning; not production work.
