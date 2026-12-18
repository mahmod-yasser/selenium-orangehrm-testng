package com.mahmodyasser.orangehrm.tests;

import com.mahmodyasser.orangehrm.base.BaseTest;
import com.mahmodyasser.orangehrm.pages.MyInfoPage;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * My Info module: Personal Details. Cases TC-OH-37 and TC-OH-38 in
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

        myInfo.setFirstName(original + "Test");
        String editToast = myInfo.saveAndGetToast();

        // Always revert before asserting, so the shared demo is left unchanged
        // even if the edit assertion below would fail.
        myInfo.setFirstName(original);
        String revertToast = myInfo.saveAndGetToast();

        Assert.assertTrue(editToast.contains("Successfully Updated"),
                "Edit should confirm update, got: " + editToast);
        Assert.assertTrue(revertToast.contains("Successfully Updated"),
                "Revert should confirm update, got: " + revertToast);
        Assert.assertEquals(myInfo.firstName(), original,
                "First name should be back to its original value");
    }
}
