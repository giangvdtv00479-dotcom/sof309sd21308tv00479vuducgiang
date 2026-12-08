package com.cafe.ui.listeners;

import com.cafe.ui.tests.ScreenshotSource;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ITestListener;
import org.testng.IInvokedMethod;
import org.testng.IInvokedMethodListener;
import org.testng.ITestResult;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class UiTestListener implements ITestListener, IInvokedMethodListener {

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss-SSS");
    private static final String SCREENSHOT_SAVED = UiTestListener.class.getName() + ".screenshotSaved";

    @Override
    public void onTestFailure(ITestResult result) {
        saveFailureScreenshot(result);
    }

    @Override
    public void afterInvocation(IInvokedMethod method, ITestResult result) {
        if (method.isTestMethod() && result.getStatus() == ITestResult.FAILURE) {
            saveFailureScreenshot(result);
        }
    }

    private void saveFailureScreenshot(ITestResult result) {
        if (Boolean.TRUE.equals(result.getAttribute(SCREENSHOT_SAVED))) {
            return;
        }
        if (!(result.getInstance() instanceof ScreenshotSource)) {
            return;
        }

        WebDriver driver = ((ScreenshotSource) result.getInstance()).getWebDriver();
        if (!(driver instanceof TakesScreenshot)) {
            return;
        }

        String safeName = result.getName().replaceAll("[^A-Za-z0-9._-]", "_");
        Path screenshotDirectory = Path.of("target", "screenshots");
        Path screenshotFile = screenshotDirectory.resolve(
                safeName + "-" + LocalDateTime.now().format(TIME_FORMAT) + ".png");
        try {
            Files.createDirectories(screenshotDirectory);
            Files.copy(((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE).toPath(),
                    screenshotFile, StandardCopyOption.REPLACE_EXISTING);
            result.setAttribute(SCREENSHOT_SAVED, true);
            System.err.println("Ảnh lỗi kiểm thử: " + screenshotFile.toAbsolutePath());
        } catch (IOException | RuntimeException ex) {
            System.err.println("Không lưu được ảnh lỗi kiểm thử: " + ex.getMessage());
        }
    }
}
