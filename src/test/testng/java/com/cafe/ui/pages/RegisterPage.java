package com.cafe.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class RegisterPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By name = By.id("hoTen");
    private final By phone = By.id("sdt");
    private final By password = By.id("matKhau");
    private final By confirmPassword = By.id("xacNhanMatKhau");
    private final By submit = By.cssSelector("form.login-form button.btn-register");

    public RegisterPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public RegisterPage open(String baseUrl) {
        driver.get(baseUrl + "/register");
        wait.until(ExpectedConditions.visibilityOfElementLocated(name));
        return this;
    }

    public boolean isFormVisible() {
        return driver.findElement(name).isDisplayed()
                && driver.findElement(phone).isDisplayed()
                && driver.findElement(password).isDisplayed()
                && driver.findElement(confirmPassword).isDisplayed()
                && driver.findElement(submit).isDisplayed();
    }

    public boolean areRequiredFieldsMarked() {
        return isRequired(name)
                && isRequired(phone)
                && isRequired(password)
                && isRequired(confirmPassword);
    }

    public boolean blankNameFailsBrowserValidation() {
        WebElement form = driver.findElement(By.cssSelector("form.login-form"));
        return !Boolean.TRUE.equals(((JavascriptExecutor) driver)
                .executeScript("return arguments[0].checkValidity()", form));
    }

    public void register(String fullName, String phoneNumber, String plainPassword,
                         String repeatedPassword, String email, String address) {
        type(name, fullName);
        type(phone, phoneNumber);
        type(password, plainPassword);
        type(confirmPassword, repeatedPassword);
        type(By.id("email"), email);
        type(By.id("diaChi"), address);
        driver.findElement(submit).click();
    }

    private boolean isRequired(By locator) {
        return "true".equalsIgnoreCase(driver.findElement(locator).getAttribute("required"));
    }

    private void type(By locator, String value) {
        WebElement input = driver.findElement(locator);
        input.clear();
        if (value != null) {
            input.sendKeys(value);
        }
    }
}
