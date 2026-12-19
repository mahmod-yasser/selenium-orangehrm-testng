package com.mahmodyasser.orangehrm.tests;

import com.mahmodyasser.orangehrm.base.BaseTest;
import com.mahmodyasser.orangehrm.pages.MyInfoPage;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * My Info module: Personal Details, Contact Details tab and required-field
 * validation. Cases TC-OH-37, TC-OH-38, TC-OH-61 and TC-OH-62 in
 * TEST_CASES.md. The edit test changes the first name and immediately
 * reverts it, leaving the shared demo data as it was found.
 */
public class MyInfoTest extends BaseTest {

    @Test(description = "TC-OH-37 My Info shows Personal Details fields")
    public void personalDetailsFieldsPresent() {
        loginAsAdmin();
        MyInfoPage myInfo = new MyInfoPage(driver).open();
        Assert.assertTrue(myInfo.personalDetailsFieldsPresent(),
                "Employee Full Name / Employee Id fields should be present");
        Assert.assertFalse(myInfo.firstName().isBlank(),
                "Admin employee first name should be populated");
    }

    @Test(description = "TC-OH-38 Edit first name in My Info, save, then revert")
    public void editFirstNameAndRevert() {
        loginAsAdmin();
        MyInfoPage myInfo = new MyInfoPage(driver).open();
        String original = myInfo.firstName();
        Assert.assertFalse(original.isBlank(), "Original first name should exist");

        String revertToast;
        try {
            myInfo.setFirstName(original + "Test");
            String editToast = myInfo.saveAndGetToast();
            Assert.assertTrue(editToast.contains("Success"),
                    "Edit should confirm update, got: " + editToast);
        } finally {
            // Revert in finally: the shared demo name is restored even if
            // saving, waiting for the toast, or the assertion above fails.
            myInfo.setFirstName(original);
            revertToast = myInfo.saveAndGetToast();
        }

        Assert.assertTrue(revertToast.contains("Success"),
                "Revert should confirm update, got: " + revertToast);
        // Refresh so the check reads the stored value, not the form field.
        myInfo.refresh();
        Assert.assertEquals(myInfo.firstName(), original,
                "First name should be back to its original value after refresh");
    }

    @Test(description = "TC-OH-61 Contact Details tab shows address and email fields")
    public void contactDetailsTab() {
        loginAsAdmin();
        MyInfoPage myInfo = new MyInfoPage(driver).open().openContactDetails();
        Assert.assertTrue(myInfo.headingPresent("Contact Details"),
                "Contact Details heading should be visible");
        Assert.assertTrue(myInfo.contactDetailsFieldsPresent(),
                "Street 1 / City / Country / Work Email fields should be present");
    }

    @Test(description = "TC-OH-62 Clearing first name and saving shows 'Required'")
    public void clearFirstNameValidation() {
        loginAsAdmin();
        MyInfoPage myInfo = new MyInfoPage(driver).open();
        String original = myInfo.firstName();
        Assert.assertFalse(original.isBlank(), "Original first name should exist");

        myInfo.setFirstName("");
        myInfo.savePersonalDetails();
        int required = myInfo.requiredCount();

        // Restore the field value before asserting. The invalid save was
        // rejected by validation, so the stored name was never changed.
        myInfo.setFirstName(original);

        Assert.assertTrue(required >= 1,
                "Empty first name should be flagged Required");
        Assert.assertEquals(myInfo.firstName(), original,
                "First name field should hold its original value again");
    }
}
