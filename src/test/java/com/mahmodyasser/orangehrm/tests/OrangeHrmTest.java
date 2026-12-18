package com.mahmodyasser.orangehrm.tests;
import com.mahmodyasser.orangehrm.base.BaseTest;
import com.mahmodyasser.orangehrm.pages.LoginPage;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.Test;
/** OrangeHRM demo practice suite. Cases: TEST_CASES.md. Demo creds: Admin/admin123 */
public class OrangeHrmTest extends BaseTest {
    private void loginAsAdmin() {
        new LoginPage(driver).open().login("Admin","admin123");
        String h=wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".oxd-topbar-header-breadcrumb h6"))).getText();
        Assert.assertEquals(h,"Dashboard");
    }
    @Test(description="TC-OH-01 Valid admin login lands on Dashboard")
    public void validLogin() { loginAsAdmin(); Assert.assertTrue(driver.getCurrentUrl().contains("/dashboard")); }
    @Test(description="TC-OH-02 Invalid credentials show Invalid credentials")
    public void invalidLogin() {
        LoginPage lp=new LoginPage(driver).open(); lp.login("Admin","wrong123");
        Assert.assertEquals(lp.alertText(),"Invalid credentials");
    }
    @Test(description="TC-OH-03 Empty login shows Required validations")
    public void emptyLogin() {
        new LoginPage(driver).open().login("","");
        int required=wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(
            By.xpath("//span[text()='Required']"))).size();
        Assert.assertEquals(required,2);
    }
    @Test(description="TC-OH-04 Dashboard shows Time at Work widget")
    public void dashboardWidgets() {
        loginAsAdmin();
        Assert.assertTrue(wait.until(ExpectedConditions.visibilityOfElementLocated(
            By.xpath("//p[text()='Time at Work']"))).isDisplayed());
    }
    @Test(description="TC-OH-05 PIM employee list loads with records")
    public void pimEmployeeList() {
        loginAsAdmin();
        wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//span[text()='PIM']"))).click();
        String h=wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".oxd-topbar-header-breadcrumb h6"))).getText();
        Assert.assertEquals(h,"PIM");
        Assert.assertTrue(wait.until(ExpectedConditions.visibilityOfElementLocated(
            By.xpath("//span[contains(text(),'Records Found')]"))).isDisplayed());
    }
    @Test(description="TC-OH-06 Logout returns to login page")
    public void logout() {
        loginAsAdmin();
        wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector(".oxd-userdropdown-tab"))).click();
        wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//a[text()='Logout']"))).click();
        Assert.assertTrue(wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("username"))).isDisplayed());
        Assert.assertTrue(driver.getCurrentUrl().contains("/auth/login"));
    }
}
