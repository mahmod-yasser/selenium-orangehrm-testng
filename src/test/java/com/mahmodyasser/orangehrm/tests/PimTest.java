package com.mahmodyasser.orangehrm.tests;

import com.mahmodyasser.orangehrm.base.BaseTest;
import com.mahmodyasser.orangehrm.pages.PimPage;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;

/**
 * PIM module: employee list, search by Id/name (including an unknown Id),
 * Add Employee validation/cancel and its Create Login Details toggle.
 * Cases TC-OH-33 to TC-OH-36 and TC-OH-58 to TC-OH-60 in TEST_CASES.md.
 * Search terms are read from
 * the list itself (shared demo data), and no employee is ever created.
 */
public class PimTest extends BaseTest {

    @Test(description = "TC-OH-33 PIM employee list loads with table and records")
    public void employeeListLoads() {
        loginAsAdmin();
        PimPage pim = new PimPage(driver).open();
        Assert.assertEquals(pim.breadcrumb(), "PIM");
        Assert.assertTrue(pim.recordsText().contains("Records Found")
                        || pim.recordsText().contains("Record Found"),
                "Records line should be shown, got: " + pim.recordsText());
        String headers = pim.tableHeadersText();
        Assert.assertTrue(headers.contains("First") && headers.contains("Last Name"),
                "Employee table headers should be present, got: " + headers);
    }

    @Test(description = "TC-OH-34 PIM search by Employee Id finds that employee")
    public void searchByEmployeeId() {
        loginAsAdmin();
        PimPage pim = new PimPage(driver).open();
        String employeeId = pim.firstEmployeeId();
        pim.searchById(employeeId);
        Assert.assertFalse(pim.recordsText().contains("No Records Found"),
                "Searching an existing Id should return a record");
        List<String> ids = pim.visibleEmployeeIds();
        Assert.assertFalse(ids.isEmpty(),
                "Search should show at least one employee row");
        Assert.assertTrue(ids.stream().allMatch(id -> id.contains(employeeId)),
                "Every visible Employee Id should match " + employeeId
                        + ", got " + ids);
    }

    @Test(description = "TC-OH-35 PIM search by Employee Name finds that employee")
    public void searchByEmployeeName() {
        loginAsAdmin();
        PimPage pim = new PimPage(driver).open();
        String firstName = pim.firstEmployeeFirstName();
        pim.searchByName(firstName);
        Assert.assertFalse(pim.recordsText().contains("No Records Found"),
                "Searching an existing name should return a record");
        List<String> names = pim.visibleFirstNames();
        Assert.assertFalse(names.isEmpty(),
                "Search should show at least one employee row");
        Assert.assertTrue(names.stream().allMatch(name -> name.toLowerCase()
                        .contains(firstName.toLowerCase())),
                "Every visible first name should match " + firstName
                        + ", got " + names);
    }

    @Test(description = "TC-OH-36 Add Employee with empty form shows 'Required' validation")
    public void addEmployeeRequiredValidation() {
        loginAsAdmin();
        PimPage pim = new PimPage(driver).open().openAddEmployee();
        Assert.assertTrue(pim.addFormFieldsPresent(),
                "First Name and Last Name fields should be present");
        pim.saveAddForm();
        Assert.assertTrue(pim.requiredCount() >= 2,
                "Empty Add Employee form should flag First and Last Name as Required");
        Assert.assertTrue(driver.getCurrentUrl().contains("/pim/addEmployee"),
                "Invalid form should stay on the Add Employee page");
    }

    @Test(description = "TC-OH-58 Cancel on Add Employee returns to the employee list")
    public void addEmployeeCancel() {
        loginAsAdmin();
        PimPage pim = new PimPage(driver).open().openAddEmployee();
        Assert.assertTrue(driver.getCurrentUrl().contains("/pim/addEmployee"),
                "Add Employee URL expected, got: " + driver.getCurrentUrl());
        pim.cancelAddEmployee();
        Assert.assertTrue(driver.getCurrentUrl().contains("/pim/viewEmployeeList"),
                "Cancel should return to the employee list");
        Assert.assertTrue(pim.headingPresent("Employee Information"),
                "Employee Information heading should be shown again");
    }

    @Test(description = "TC-OH-59 Search by unknown Employee Id shows No Records Found")
    public void searchByUnknownEmployeeId() {
        loginAsAdmin();
        PimPage pim = new PimPage(driver).open();
        pim.searchById("999999999");
        Assert.assertTrue(pim.recordsText().contains("No Records Found"),
                "Unknown Employee Id should return no records, got: " + pim.recordsText());
    }

    @Test(description = "TC-OH-60 Create Login Details toggle reveals credential fields")
    public void createLoginDetailsToggle() {
        loginAsAdmin();
        PimPage pim = new PimPage(driver).open().openAddEmployee();
        pim.enableCreateLoginDetails();
        Assert.assertTrue(pim.loginDetailsFieldsPresent(),
                "Username / Password / Confirm Password should appear");
        // Form is abandoned unsaved: no employee or login is created.
    }
}
