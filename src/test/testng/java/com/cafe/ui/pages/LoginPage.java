package com.cafe.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class LoginPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By loginId = By.id("loginId");
    private final By password = By.id("password");
    private final By submit = By.cssSelector("button.btn-login");
    private final By errorMessage = By.cssSelector(".error-message");

    public LoginPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public LoginPage open(String baseUrl) {
        driver.get(baseUrl + "/login");
        wait.until(ExpectedConditions.visibilityOfElementLocated(loginId));
        return this;
    }

    public void login(String usernameOrPhone, String plainPassword) {
        WebElement usernameInput = wait.until(ExpectedConditions.visibilityOfElementLocated(loginId));
        usernameInput.clear();
        usernameInput.sendKeys(usernameOrPhone);

        WebElement passwordInput = driver.findElement(password);
        passwordInput.clear();
        passwordInput.sendKeys(plainPassword);
        driver.findElement(submit).click();
    }

    public boolean isFormVisible() {
        return driver.findElement(loginId).isDisplayed()
                && driver.findElement(password).isDisplayed()
                && driver.findElement(submit).isDisplayed();
    }

    public boolean areCredentialsRequired() {
        return "true".equalsIgnoreCase(driver.findElement(loginId).getAttribute("required"))
                && "true".equalsIgnoreCase(driver.findElement(password).getAttribute("required"));
    }

    public boolean blankPasswordFailsBrowserValidation() {
        WebElement usernameInput = driver.findElement(loginId);
        usernameInput.clear();
        usernameInput.sendKeys("test-user");
        WebElement passwordInput = driver.findElement(password);
        passwordInput.clear();
        WebElement form = driver.findElement(By.cssSelector("form.login-form"));
        return !Boolean.TRUE.equals(((JavascriptExecutor) driver)
                .executeScript("return arguments[0].checkValidity()", form));
    }

    public String errorText() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(errorMessage)).getText();
    }
}
