package com.mahmodyasser.orangehrm.base;

import com.mahmodyasser.orangehrm.pages.DashboardPage;
import com.mahmodyasser.orangehrm.pages.LoginPage;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import java.time.Duration;

/**
 * Fresh headless Chrome per test method. Run headed with -Dheadless=false.
 * CHROME_BIN / CHROME_PROXY env vars are honoured for restricted networks.
 */
public class BaseTest {
    protected WebDriver driver;
    protected WebDriverWait wait;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        ChromeOptions options = new ChromeOptions();
        if (!"false".equalsIgnoreCase(System.getProperty("headless", "true"))) {
            options.addArguments("--headless=new");
        }
        options.addArguments("--no-sandbox", "--disable-dev-shm-usage",
                "--window-size=1920,1080", "--disable-notifications");
        String proxy = System.getenv("CHROME_PROXY");
        if (proxy != null && !proxy.isBlank()) {
            options.addArguments("--proxy-server=" + proxy, "--ignore-certificate-errors");
        }
        String bin = System.getenv("CHROME_BIN");
        if (bin != null && !bin.isBlank()) {
            options.setBinary(bin);
        }
        driver = new ChromeDriver(options); // Selenium Manager resolves the driver
        // Explicit WebDriverWait only. Mixing an implicit wait with explicit
        // waits makes timeouts unpredictable (Selenium docs warn against it),
        // so no implicitlyWait is set here or anywhere else; helpers that
        // count/inspect findElements results wait explicitly first.
        wait = new WebDriverWait(driver, Duration.ofSeconds(25));
    }

    /** Current driver, for the screenshot-on-failure listener. */
    public WebDriver driver() {
        return driver;
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    /** Logs in with the public demo admin account and asserts the Dashboard. */
    protected void loginAsAdmin() {
        // Shared public demo can be slow to land on the Dashboard: up to three
        // attempts, and every failed one is logged so the retry never hides it.
        for (int attempt = 0; attempt < 3; attempt++) {
            try {
                new LoginPage(driver).open().login("Admin", "admin123");
                Assert.assertTrue(new DashboardPage(driver).isLoaded(),
                        "Admin login should land on the Dashboard");
                return;
            } catch (RuntimeException | AssertionError e) {
                if (attempt == 2) {
                    throw e;
                }
                System.err.println("[loginAsAdmin] attempt " + (attempt + 1) + " failed: " + e);
            }
        }
    }
}
