package com.mahmodyasser.orangehrm.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

/**
 * PIM module: employee list search and the Add Employee form.
 * Searches read a value from the first table row first, because the shared
 * demo data changes as other visitors add/remove employees. The Add form is
 * only validated, never submitted with real data, so no demo records are created.
 */
public class PimPage extends BasePage {

    public PimPage(WebDriver driver) {
        super(driver);
    }

    public PimPage open() {
        new NavPage(driver).goToModule("PIM");
        headingPresent("Employee Information");
        recordsText();
        return this;
    }

    public String tableHeadersText() {
        return visible(By.cssSelector(".oxd-table-header")).getText();
    }

    private List<List<WebElement>> rows() {
        visible(By.cssSelector(".oxd-table-body .oxd-table-card"));
        return driver.findElements(By.cssSelector(".oxd-table-body .oxd-table-card")).stream()
                .map(row -> row.findElements(By.cssSelector(".oxd-table-cell")))
                .toList();
    }

    /** Employee Id of the first listed employee that has one (column index 1). */
    public String firstEmployeeId() {
        for (List<WebElement> cells : rows()) {
            if (cells.size() > 1 && !cells.get(1).getText().isBlank()) {
                return cells.get(1).getText().trim();
            }
        }
        throw new IllegalStateException("No employee with an Id in the PIM list");
    }

    /** First name token of the first listed employee (column index 2). */
    public String firstEmployeeFirstName() {
        for (List<WebElement> cells : rows()) {
            if (cells.size() > 2 && !cells.get(2).getText().isBlank()) {
                return cells.get(2).getText().trim().split("\\s+")[0];
            }
        }
        throw new IllegalStateException("No named employee in the PIM list");
    }

    public void searchById(String employeeId) {
        String before = recordsText();
        for (int attempt = 0; attempt < 3; attempt++) {
            WebElement input = inputByLabel("Employee Id");
            input.click();
            input.clear();
            input.sendKeys(employeeId);
            WebElement search = clickable(
                    org.openqa.selenium.By.xpath("//button[normalize-space()='Search']"));
            scrollTo(search);
            try {
                search.click();
            } catch (RuntimeException e) {
                ((org.openqa.selenium.JavascriptExecutor) driver)
                        .executeScript("arguments[0].click();", search);
            }
            waitRecordsChanged(before);
            if (!recordsText().equals(before)) {
                return;
            }
            before = recordsText();
        }
    }

    /** Employee Id cell (column 1) of every visible employee row. */
    public List<String> visibleEmployeeIds() {
        return visibleColumn(1);
    }

    /** First (& Middle) Name cell (column 2) of every visible employee row. */
    public List<String> visibleFirstNames() {
        return visibleColumn(2);
    }

    public void searchByName(String firstName) {
        String before = recordsText();
        autocompleteByLabel("Employee Name", firstName);
        clickButton("Search");
        waitRecordsChanged(before);
    }

    public PimPage openAddEmployee() {
        clickButton("Add");
        headingPresent("Add Employee");
        return this;
    }

    public boolean addFormFieldsPresent() {
        return visible(By.cssSelector("input[placeholder='First Name']")).isDisplayed()
                && visible(By.cssSelector("input[placeholder='Last Name']")).isDisplayed();
    }

    /** Cancels the Add Employee form and returns to the employee list. */
    public PimPage cancelAddEmployee() {
        clickButton("Cancel");
        headingPresent("Employee Information");
        recordsText();
        return this;
    }

    /**
     * Turns on the "Create Login Details" toggle on the Add Employee form.
     * The revealed credential fields are only inspected, never saved.
     */
    public void enableCreateLoginDetails() {
        // The clickable control is the switch itself, not its text label.
        WebElement toggle = visible(By.cssSelector("span.oxd-switch-input"));
        scrollTo(toggle);
        try {
            toggle.click();
        } catch (RuntimeException e) {
            ((org.openqa.selenium.JavascriptExecutor) driver)
                    .executeScript("arguments[0].click();", toggle);
        }
        inputByLabel("Username"); // credential fields revealed
    }

    public boolean loginDetailsFieldsPresent() {
        return labelPresent("Username")
                && labelPresent("Password")
                && labelPresent("Confirm Password");
    }

    /** Saves the (empty) Add Employee form to trigger required-field validation. */
    public void saveAddForm() {
        clickButton("Save");
    }
}
