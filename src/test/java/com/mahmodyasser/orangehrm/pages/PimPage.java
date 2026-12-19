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

    /**
     * Full name (First & Middle + Last, columns 2 and 3) of the first listed
     * employee. Searching by first name alone lets the autocomplete pick a
     * different employee who merely shares that token (e.g. as a surname),
     * so TC-OH-35 searches by the full name.
     */
    public String firstEmployeeFullName() {
        for (List<WebElement> cells : rows()) {
            if (cells.size() > 3 && !cells.get(2).getText().isBlank()
                    && !cells.get(3).getText().isBlank()) {
                // First token + last name only: typing the middle name too
                // can make the autocomplete search return no suggestions.
                return cells.get(2).getText().trim().split("\\s+")[0] + " "
                        + cells.get(3).getText().trim();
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
            robustClick(By.xpath("//button[normalize-space()='Search']"));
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

    /** Last Name cell (column 3) of every visible employee row. */
    public List<String> visibleLastNames() {
        return visibleColumn(3);
    }

    public void searchByName(String fullName) {
        String before = recordsText();
        // Type the full name, but match the suggestion on first+last tokens:
        // the dropdown may render the name without the middle name, so an
        // exact full-string contains() can time out even though the right
        // employee is suggested.
        String[] tokens = fullName.trim().split("\\s+");
        String first = tokens[0].toLowerCase();
        String last = tokens[tokens.length - 1].toLowerCase();
        WebElement input = inputByLabel("Employee Name");
        input.click();
        input.sendKeys(fullName);
        By options = By.xpath("//div[contains(@class,'oxd-autocomplete-dropdown')]"
                + "//div[contains(@class,'oxd-autocomplete-option')]");
        wait.until(d -> {
            try {
                for (WebElement option : d.findElements(options)) {
                    String text = option.getText().toLowerCase();
                    if (text.contains(first) && text.contains(last)) {
                        option.click();
                        return true;
                    }
                }
            } catch (org.openqa.selenium.StaleElementReferenceException e) {
                return false;
            }
            return false;
        });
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
        robustClick(By.cssSelector("span.oxd-switch-input"));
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
