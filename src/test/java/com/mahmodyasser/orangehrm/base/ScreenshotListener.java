package com.mahmodyasser.orangehrm.base;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ITestListener;
import org.testng.ITestResult;
import org.testng.Reporter;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Saves a screenshot to {@code target/screenshots/} whenever a test fails,
 * so a CI failure can be diagnosed without re-running locally. Registered
 * in testng.xml; it runs before {@code @AfterMethod} teardown quits the
 * driver. Screenshot problems are logged, never allowed to mask the
 * original test failure.
 */
public class ScreenshotListener implements ITestListener {

    private static final Path SCREENSHOT_DIR = Path.of("target", "screenshots");
    private static final DateTimeFormatter TIMESTAMP =
            DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss-SSS");

    @Override
    public void onTestFailure(ITestResult result) {
        Object instance = result.getInstance();
        if (!(instance instanceof BaseTest baseTest)) {
            return;
        }
        WebDriver driver = baseTest.driver();
        if (!(driver instanceof TakesScreenshot camera)) {
            return;
        }
        try {
            Files.createDirectories(SCREENSHOT_DIR);
            String fileName = (result.getTestClass().getRealClass().getSimpleName()
                    + "_" + result.getMethod().getMethodName()
                    + "_" + LocalDateTime.now().format(TIMESTAMP) + ".png")
                    .replaceAll("[^A-Za-z0-9._-]", "_");
            Path file = SCREENSHOT_DIR.resolve(fileName);
            Files.write(file, camera.getScreenshotAs(OutputType.BYTES));
            Reporter.log("Failure screenshot: " + file.toAbsolutePath(), true);
        } catch (IOException | RuntimeException e) {
            System.err.println("Could not save failure screenshot for "
                    + result.getMethod().getMethodName() + ": " + e);
        }
    }
}
