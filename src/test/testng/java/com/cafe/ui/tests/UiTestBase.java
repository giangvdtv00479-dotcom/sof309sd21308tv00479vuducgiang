package com.cafe.ui.tests;

import com.cafe.ui.pages.LoginPage;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.SkipException;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import java.time.Duration;

public abstract class UiTestBase implements ScreenshotSource {

    protected WebDriver driver;

    @BeforeMethod(alwaysRun = true)
    public void startBrowser() {
        ChromeOptions options = new ChromeOptions();
        boolean headless = Boolean.parseBoolean(System.getProperty("headless", "false"));
        if (headless) {
            options.addArguments("--headless=new");
        }
        if (Boolean.parseBoolean(System.getenv().getOrDefault("CI", "false"))) {
            options.addArguments("--no-sandbox", "--disable-dev-shm-usage");
        }

        driver = new ChromeDriver(options);
        driver.manage().timeouts().implicitlyWait(Duration.ZERO);
    }

    @AfterMethod(alwaysRun = true)
    public void stopBrowser() {
        if (driver != null) {
            driver.quit();
            driver = null;
        }
    }

    @Override
    public WebDriver getWebDriver() {
        return driver;
    }

    protected String baseUrl() {
        String configured = firstNonBlank(
                System.getProperty("cafe.ui.baseUrl"),
                System.getenv("CAFE_TEST_BASE_URL"),
                "http://localhost:8080/QuanLyCafe");
        return configured.replaceAll("/+$", "");
    }

    protected void loginAsTestManager() {
        String username = firstNonBlank(System.getenv("CAFE_TEST_USER"));
        String password = firstNonBlank(System.getenv("CAFE_TEST_PASSWORD"));
        if (username == null || password == null) {
            throw new SkipException("Thiếu CAFE_TEST_USER hoặc CAFE_TEST_PASSWORD.");
        }

        LoginPage loginPage = new LoginPage(driver).open(baseUrl());
        loginPage.login(username, password);
        new org.openqa.selenium.support.ui.WebDriverWait(driver, Duration.ofSeconds(10))
                .until(browser -> !browser.getCurrentUrl().contains("/login"));
    }

    protected String requiredTestUser() {
        String username = firstNonBlank(System.getenv("CAFE_TEST_USER"));
        String password = firstNonBlank(System.getenv("CAFE_TEST_PASSWORD"));
        if (username == null || password == null) {
            throw new SkipException("Thiếu CAFE_TEST_USER hoặc CAFE_TEST_PASSWORD.");
        }
        return username;
    }

    protected boolean writesAreAllowed() {
        return Boolean.parseBoolean(System.getenv().getOrDefault("CAFE_TEST_ALLOW_WRITES", "false"));
    }

    private String firstNonBlank(String... values) {
        for (String value : values) {
            if (value != null && !value.trim().isEmpty()) {
                return value.trim();
            }
        }
        return null;
    }
}
