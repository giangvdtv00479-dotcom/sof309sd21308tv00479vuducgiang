package com.cafe.ui.tests;

import com.cafe.ui.pages.CrudPage;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.AfterClass;
import org.testng.annotations.Test;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.time.Duration;
import java.util.UUID;

public class CrudTest extends UiTestBase {

    private final String originalProductName = "UI_TEST_" + UUID.randomUUID().toString().substring(0, 8);
    private final String updatedProductName = originalProductName + "_EDITED";
    private String productNameForCleanup = originalProductName;

    @Test(groups = {"smoke", "regression"})
    public void testCreateProductSuccess() {
        if (!writesAreAllowed()) {
            throw new SkipException("Bật CAFE_TEST_ALLOW_WRITES=true chỉ khi đang dùng database kiểm thử.");
        }
        requiredTestUser();
        loginAsTestManager();

        CrudPage page = new CrudPage(driver).openAddForm(baseUrl());
        page.createSimpleProduct(originalProductName);
        Assert.assertTrue(page.containsProduct(originalProductName),
                "Sản phẩm mới phải xuất hiện trong danh sách.");
    }

    @Test(groups = "regression", dependsOnMethods = "testCreateProductSuccess")
    public void testUpdateProductSuccess() {
        loginAsTestManager();
        CrudPage page = new CrudPage(driver);
        page.updateProductName(originalProductName, updatedProductName);
        productNameForCleanup = updatedProductName;

        Assert.assertTrue(page.isProductListed(updatedProductName),
                "Tên sản phẩm mới phải xuất hiện sau khi cập nhật.");
    }

    @Test(groups = "regression", dependsOnMethods = "testUpdateProductSuccess")
    public void testDeleteProductSuccess() {
        loginAsTestManager();
        CrudPage page = new CrudPage(driver);
        page.deleteProductIfPresent(updatedProductName);
        productNameForCleanup = null;

        Assert.assertFalse(page.isProductListed(updatedProductName),
                "Sản phẩm đã xóa không còn trong danh sách.");
    }

    @Test(groups = "regression")
    public void productNameIsRequiredBeforeSubmittingTheForm() {
        loginAsTestManager();
        CrudPage page = new CrudPage(driver).openAddForm(baseUrl());

        Assert.assertTrue(page.isAddFormVisible(), "Form thêm sản phẩm phải mở được.");
        Assert.assertTrue(page.isNameRequired(), "Tên sản phẩm phải có thuộc tính bắt buộc.");
        Assert.assertTrue(page.blankNameFailsBrowserValidation(),
                "Trình duyệt phải chặn form khi tên sản phẩm để trống.");
    }

    @AfterClass(alwaysRun = true)
    public void cleanupTestProductIfNeeded() {
        if (productNameForCleanup == null || !writesAreAllowed()) {
            return;
        }
        String username = System.getenv("CAFE_TEST_USER");
        String password = System.getenv("CAFE_TEST_PASSWORD");
        if (username == null || username.trim().isEmpty() || password == null || password.isEmpty()) {
            return;
        }

        ChromeOptions options = new ChromeOptions();
        if (Boolean.parseBoolean(System.getProperty("headless", "false"))) {
            options.addArguments("--headless=new");
        }
        if (Boolean.parseBoolean(System.getenv().getOrDefault("CI", "false"))) {
            options.addArguments("--no-sandbox", "--disable-dev-shm-usage");
        }

        driver = new ChromeDriver(options);
        driver.manage().timeouts().implicitlyWait(Duration.ZERO);
        try {
            loginAsTestManager();
            CrudPage productPage = new CrudPage(driver);
            productPage.deleteProductIfPresent(originalProductName);
            productPage.deleteProductIfPresent(updatedProductName);
        } catch (RuntimeException cleanupFailure) {
            System.err.println("Không tự dọn được sản phẩm kiểm thử: " + cleanupFailure.getMessage());
        } finally {
            if (driver != null) {
                driver.quit();
                driver = null;
            }
        }
    }
}
