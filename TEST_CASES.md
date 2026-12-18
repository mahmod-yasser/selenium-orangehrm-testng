# Test Cases — OrangeHRM Demo

48 test executions (29 `@Test` methods; login-invalid, login-empty, dashboard
widgets and module navigation are data-driven). One row per execution below.
The demo is a shared public instance, so cases assert structure, headers and
presence — not exact record counts or other visitors' data (the built-in
`Admin` account is the only name asserted). No case creates demo data: the
Add Employee form is only validated, Maintenance is never unlocked, the
password is never changed, and the My Info edit is reverted immediately.

## Login & forgot password — `LoginTest` (10)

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

## Dashboard widgets — `DashboardTest` (6, data-driven)

| ID | Scenario | Expected |
|---|---|---|
| TC-OH-11 | Widget: Time at Work | Visible on Dashboard |
| TC-OH-12 | Widget: My Actions | Visible on Dashboard |
| TC-OH-13 | Widget: Quick Launch | Visible on Dashboard |
| TC-OH-14 | Widget: Buzz Latest Posts | Visible on Dashboard |
| TC-OH-15 | Widget: Employees on Leave Today | Visible on Dashboard |
| TC-OH-16 | Widget: Employee Distribution by Sub Unit | Visible on Dashboard |

## Side-menu navigation — `NavigationTest` (13; TC-OH-17…27 data-driven)

| ID | Scenario | Expected |
|---|---|---|
| TC-OH-17 | Menu → Admin | `/admin/`, breadcrumb "Admin", "User Management" heading |
| TC-OH-18 | Menu → PIM | `/pim/viewEmployeeList`, breadcrumb "PIM", "Employee Information" |
| TC-OH-19 | Menu → Leave | `/leave/`, breadcrumb "Leave", "Leave List" |
| TC-OH-20 | Menu → Time | `/time/`, breadcrumb "Time", "Select Employee" |
| TC-OH-21 | Menu → Recruitment | `/recruitment/`, breadcrumb "Recruitment", "Candidates" |
| TC-OH-22 | Menu → My Info | `/pim/viewMyDetails`, "Personal Details" heading |
| TC-OH-23 | Menu → Performance | `/performance/`, breadcrumb "Performance" |
| TC-OH-24 | Menu → Dashboard | `/dashboard/`, breadcrumb "Dashboard" |
| TC-OH-25 | Menu → Directory | `/directory/`, breadcrumb "Directory" |
| TC-OH-26 | Menu → Claim | `/claim/`, breadcrumb "Claim" |
| TC-OH-27 | Menu → Buzz | `/buzz/`, breadcrumb "Buzz" |
| TC-OH-28 | Menu → Maintenance | Admin-password prompt appears (password not entered) |
| TC-OH-29 | Side-menu search "PIM" | Menu filters: PIM visible, Admin hidden |

## Admin user management — `AdminTest` (3)

| ID | Scenario | Expected |
|---|---|---|
| TC-OH-30 | Search System Users by username "Admin" | Records found, Admin user in results |
| TC-OH-31 | Search System Users by User Role "Admin" | Records found, Admin role in results |
| TC-OH-32 | Reset user search | Username filter cleared |

## PIM — `PimTest` (4)

| ID | Scenario | Expected |
|---|---|---|
| TC-OH-33 | Employee list | Breadcrumb "PIM", records line, First/Last Name table headers |
| TC-OH-34 | Search by Employee Id (read from first row) | That employee in results |
| TC-OH-35 | Search by Employee Name (read from first row, autocomplete) | That employee in results |
| TC-OH-36 | Add Employee, save empty form | First/Last Name fields present, ≥2× "Required", no record created |

## My Info — `MyInfoTest` (2)

| ID | Scenario | Expected |
|---|---|---|
| TC-OH-37 | Personal Details fields | Full Name / Employee Id labels, first/last name inputs, first name populated |
| TC-OH-38 | Edit first name, save, revert | "Successfully Updated" toast both times, original name restored |

## Module pages — `ModulePagesTest` (6)

| ID | Scenario | Expected |
|---|---|---|
| TC-OH-39 | Leave List filters | From/To Date, Show Leave with Status, Leave Type, Search/Reset |
| TC-OH-40 | Time timesheets | "Select Employee", Employee Name field, View button |
| TC-OH-41 | Recruitment Candidates tab | Breadcrumb "Recruitment", records line |
| TC-OH-42 | Recruitment Vacancies tab | `/recruitment/viewJobVacancy`, Add button |
| TC-OH-43 | Directory search by name (read from first card) | Matching employee card in results |
| TC-OH-44 | Buzz feed | Breadcrumb "Buzz", "What's on your mind?" composer |

## User dropdown — `UserMenuTest` (4)

| ID | Scenario | Expected |
|---|---|---|
| TC-OH-45 | About | Dialog with Company Name and Version, closes cleanly |
| TC-OH-46 | Support | Support page loads (support URL + content) |
| TC-OH-47 | Change Password, save empty | Current/New/Confirm fields, ≥3× "Required", password unchanged |
| TC-OH-48 | Logout | Back to login form, URL contains `/auth/login` |
