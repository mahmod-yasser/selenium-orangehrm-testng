package com.mahmodyasser.orangehrm.pages;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;
public class LoginPage {
    private final WebDriver driver; private final WebDriverWait wait;
    public LoginPage(WebDriver d){driver=d;wait=new WebDriverWait(d,java.time.Duration.ofSeconds(25));}
    public LoginPage open(){driver.get("https://opensource-demo.orangehrmlive.com/web/index.php/auth/login");return this;}
    public void login(String u,String p){
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("username"))).sendKeys(u);
        driver.findElement(By.name("password")).sendKeys(p);
        driver.findElement(By.cssSelector("button[type='submit']")).click();
    }
    public String alertText(){return wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".oxd-alert-content-text"))).getText();}
}
