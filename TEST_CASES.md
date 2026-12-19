# Test Cases — OrangeHRM Demo

74 test executions (55 `@Test` methods; login-invalid, login-empty, dashboard
widgets and module navigation are data-driven). One row per execution below.
The demo is a shared public instance, so cases assert structure, headers and
presence — not exact record counts or other visitors' data (the built-in
`Admin` account is the only name asserted). No case creates demo data: the
Add Employee / Add Candidate / Apply Leave / Submit Claim forms are only
validated empty, cancelled or abandoned, Maintenance is never unlocked (only
a wrong password is tried), the punch button and Buzz Post are never
clicked, the password is never changed, and the My Info edit is reverted
immediately.

## Login & forgot password — `LoginTest` (11)

| ID | Scenario | Expected |
|---|---|---|
| TC-OH-01 | Valid login Admin/admin123 | Dashboard loads, URL contains `/dashboard` |
| TC-OH-02 | Wrong password | "Invalid credentials", stays on login |
| TC-OH-03 | Wrong username | "Invalid credentials", stays on login |
| TC-OH-04 | Password case-sensitivity (ADMIN123) | "Invalid credentials", stays on login |
| TC-OH-05 | Both login fields empty | 2× "Required" |
| TC-OH-06 | Username empty only | 1× "Required" |
| TC-OH-07 | Password empty only | 1× "Required" |
| TC-OH-08 | "Forgot your password?" link | Reset Password page: heading, username field, Cancel/Reset buttons |
| TC-OH-09 | Reset with empty username | 1× "Required" |
| TC-OH-10 | Cancel on Reset Password | Back to login form |
| TC-OH-49 | Password padded with spaces (" admin123 ") | "Invalid credentials" (password not trimmed), stays on login |

## Dashboard widgets & Quick Launch — `DashboardTest` (7; TC-OH-11…16 data-driven)

| ID | Scenario | Expected |
|---|---|---|
| TC-OH-11 | Widget: Time at Work | Visible on Dashboard |
| TC-OH-12 | Widget: My Actions | Visible on Dashboard |
| TC-OH-13 | Widget: Quick Launch | Visible on Dashboard |
| TC-OH-14 | Widget: Buzz Latest Posts | Visible on Dashboard |
| TC-OH-15 | Widget: Employees on Leave Today | Visible on Dashboard |
| TC-OH-16 | Widget: Employee Distribution by Sub Unit | Visible on Dashboard |
| TC-OH-50 | Quick Launch → Apply Leave | Apply Leave form opens (Leave Type / From / To / Comments) |

## Side-menu navigation — `NavigationTest` (15; TC-OH-17…27 data-driven)

| ID | Scenario | Expected |
|---|---|---|
| TC-OH-17 | Menu → Admin | `/admin/`, breadcrumb "Admin", "User Management" heading |
| TC-OH-18 | Menu → PIM | `/pim/viewEmployeeList`, breadcrumb "PIM", "Employee Information" |
| TC-OH-19 | Menu → Leave | `/leave/`, breadcrumb "Leave", "Leave List" |
| TC-OH-20 | Menu → Time | `/time/`, breadcrumb "Time", "Select Employee" |
| TC-OH-21 | Menu → Recruitment | `/recruitment/`, breadcrumb "Recruitment", "Candidates" |
| TC-OH-22 | Menu → My Info | `/pim/viewPersonalDetails`, "Personal Details" heading |
| TC-OH-23 | Menu → Performance | `/performance/`, breadcrumb "Performance" |
| TC-OH-24 | Menu → Dashboard | `/dashboard/`, breadcrumb "Dashboard" |
| TC-OH-25 | Menu → Directory | `/directory/`, breadcrumb "Directory" |
| TC-OH-26 | Menu → Claim | `/claim/`, breadcrumb "Claim" |
| TC-OH-27 | Menu → Buzz | `/buzz/`, breadcrumb "Buzz" |
| TC-OH-28 | Menu → Maintenance | Admin-password prompt appears (correct password not entered) |
| TC-OH-29 | Side-menu search "PIM" | Menu filters: PIM visible, Admin hidden |
| TC-OH-51 | Side-menu collapse, then expand | Labels hidden when collapsed, shown again when expanded |
| TC-OH-52 | Maintenance, wrong admin password | Administrator Access prompt stays (module never unlocked) |

## Admin — `AdminTest` (8)

| ID | Scenario | Expected |
|---|---|---|
| TC-OH-30 | Search System Users by username "Admin" | Records found, Admin user in results |
| TC-OH-31 | Search System Users by User Role "Admin" | Records found, Admin role in results |
| TC-OH-32 | Reset user search | Username filter cleared |
| TC-OH-53 | User Role filter dropdown | Options include Admin and ESS |
| TC-OH-54 | Status filter dropdown | Options include Enabled and Disabled |
| TC-OH-55 | Search by unknown username | "No Records Found" |
| TC-OH-56 | Job → Job Titles | `/admin/viewJobTitleList`, records line, Add button |
| TC-OH-57 | Job → Work Shifts | `/admin/workShift`, records line, Add button |

## PIM — `PimTest` (7)

| ID | Scenario | Expected |
|---|---|---|
| TC-OH-33 | Employee list | Breadcrumb "PIM", records line, First/Last Name table headers |
| TC-OH-34 | Search by Employee Id (read from first row) | That employee in results |
| TC-OH-35 | Search by Employee Name (read from first row, autocomplete) | That employee in results |
| TC-OH-36 | Add Employee, save empty form | First/Last Name fields present, ≥2× "Required", no record created |
| TC-OH-58 | Add Employee, Cancel | Back to Employee Information list |
| TC-OH-59 | Search by unknown Employee Id | "No Records Found" |
| TC-OH-60 | Add Employee, Create Login Details toggle on | Username / Password / Confirm Password fields appear (form abandoned unsaved) |

## My Info — `MyInfoTest` (4)

| ID | Scenario | Expected |
|---|---|---|
| TC-OH-37 | Personal Details fields | Full Name / Employee Id labels, first/last name inputs, first name populated |
| TC-OH-38 | Edit first name, save, revert | "Successfully Updated" toast both times, original name restored |
| TC-OH-61 | Contact Details tab | Heading plus Street 1 / City / Country / Work Email fields |
| TC-OH-62 | Clear first name, save | ≥1× "Required", original value restored in the field, stored name unchanged |

## Module pages — `ModulePagesTest` (18)

| ID | Scenario | Expected |
|---|---|---|
| TC-OH-39 | Leave List filters | From/To Date, Show Leave with Status, Leave Type, Search/Reset |
| TC-OH-40 | Time timesheets | "Select Employee", Employee Name field, View button |
| TC-OH-41 | Recruitment Candidates tab | Breadcrumb "Recruitment", records line |
| TC-OH-42 | Recruitment Vacancies tab | `/recruitment/viewJobVacancy`, Add button |
| TC-OH-43 | Directory search by name (read from first card) | Matching employee card in results |
| TC-OH-44 | Buzz feed | Breadcrumb "Buzz", "What's on your mind?" composer |
| TC-OH-63 | Apply Leave form | Leave Type / From Date / To Date / Comments, Apply button |
| TC-OH-64 | Apply Leave, submit empty form | ≥1× "Required", stays on Apply Leave, no request created |
| TC-OH-65 | Assign Leave form | Employee Name / Leave Type / From Date / To Date, Assign button |
| TC-OH-66 | Time → Attendance → Punch In/Out | Date / Time / Note fields, In or Out button (never punched) |
| TC-OH-67 | Recruitment Candidates filters | Job Title / Vacancy / Status / Candidate Name / Keywords / Method of Application |
| TC-OH-68 | Add Candidate, save empty form | First/Last Name, Email, Contact Number present, ≥3× "Required", no candidate created |
| TC-OH-69 | Performance → Manage Reviews | Breadcrumb "Performance", Employee Name / Job Title filters, records line |
| TC-OH-70 | Performance → Configure → KPIs | "Key Performance Indicators" heading, records line, Add button |
| TC-OH-71 | Claim → Submit Claim form | Event / Currency / Remarks fields, Create button |
| TC-OH-72 | Submit Claim, submit empty form | ≥2× "Required" (Event, Currency), stays on form, no claim created |
| TC-OH-73 | Directory Job Title dropdown | More than the placeholder: at least one real job title option |
| TC-OH-74 | Type in Buzz composer | Composer holds the text, Post button enabled (never posted) |

## User dropdown — `UserMenuTest` (4)

| ID | Scenario | Expected |
|---|---|---|
| TC-OH-45 | About | Dialog with Company Name and Version, closes cleanly |
| TC-OH-46 | Support | Support page loads (support URL + content) |
| TC-OH-47 | Change Password, save empty | Current/New/Confirm fields, ≥3× "Required", password unchanged |
| TC-OH-48 | Logout | Back to login form, URL contains `/auth/login` |
