package com.cafe.ui.pages;

import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.NoAlertPresentException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class CrudPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By nameInput = By.id("tenSP");
    private final By submit = By.cssSelector("button.btn-save");

    public CrudPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public CrudPage openAddForm(String baseUrl) {
        driver.get(baseUrl + "/sanpham?action=add");
        wait.until(ExpectedConditions.visibilityOfElementLocated(nameInput));
        return this;
    }

    public boolean isAddFormVisible() {
        return driver.findElement(nameInput).isDisplayed()
                && driver.findElement(submit).isDisplayed();
    }

    public boolean isNameRequired() {
        return "true".equalsIgnoreCase(driver.findElement(nameInput).getAttribute("required"));
    }

    public boolean blankNameFailsBrowserValidation() {
        WebElement input = driver.findElement(nameInput);
        return !Boolean.TRUE.equals(((JavascriptExecutor) driver)
                .executeScript("return arguments[0].checkValidity()", input));
    }

    public void createSimpleProduct(String name) {
        driver.findElement(nameInput).sendKeys(name);
        driver.findElement(By.id("loaiSP")).sendKeys("Đồ uống kiểm thử");
        driver.findElement(By.id("sizeSP")).sendKeys("M");
        driver.findElement(By.id("donGia")).sendKeys("10000");
        driver.findElement(By.id("soLuongTon")).sendKeys("1");
        driver.findElement(submit).click();
        wait.until(ExpectedConditions.not(ExpectedConditions.urlContains("action=add")));
    }

    public boolean containsProduct(String name) {
        By productRow = rowFor(name);
        return wait.until(ExpectedConditions.visibilityOfElementLocated(productRow)).isDisplayed();
    }

    public boolean isProductListed(String name) {
        return !driver.findElements(rowFor(name)).isEmpty();
    }

    public void updateProductName(String currentName, String updatedName) {
        WebElement row = wait.until(ExpectedConditions.visibilityOfElementLocated(rowFor(currentName)));
        row.findElement(By.cssSelector("a.btn-edit")).click();
        WebElement input = wait.until(ExpectedConditions.visibilityOfElementLocated(nameInput));
        input.clear();
        input.sendKeys(updatedName);
        driver.findElement(submit).click();
        wait.until(ExpectedConditions.not(ExpectedConditions.urlContains("action=edit")));
        wait.until(ExpectedConditions.visibilityOfElementLocated(rowFor(updatedName)));
    }

    public void deleteProductIfPresent(String name) {
        driver.get(currentBaseUrl() + "/sanpham");
        List<WebElement> rows = driver.findElements(rowFor(name));
        if (rows.isEmpty()) {
            return;
        }

        rows.get(0).findElement(By.cssSelector("a.btn-delete")).click();
        try {
            Alert confirmation = driver.switchTo().alert();
            confirmation.accept();
        } catch (NoAlertPresentException ignored) {
            // Browser may suppress the confirmation in headless mode.
        }
        wait.until(ExpectedConditions.stalenessOf(rows.get(0)));
    }

    private String currentBaseUrl() {
        String current = driver.getCurrentUrl();
        int slash = current.indexOf('/', current.indexOf("//") + 2);
        if (slash < 0) {
            return current;
        }
        int contextEnd = current.indexOf('/', slash + 1);
        return contextEnd < 0 ? current : current.substring(0, contextEnd);
    }

    private By rowFor(String name) {
        String safeName = name.replace("'", "&apos;");
        return By.xpath("//tr[td[normalize-space() = '" + safeName + "']]");
    }
}
