package com.cafe.ui.tests;

import com.cafe.ui.pages.LoginPage;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

public class LoginTest extends UiTestBase {

    @Test(groups = "smoke")
    public void loginPageShowsRequiredUsernameAndPasswordFields() {
        LoginPage page = new LoginPage(driver).open(baseUrl());

        Assert.assertTrue(page.isFormVisible(), "Form đăng nhập phải hiển thị đủ trường và nút.");
        Assert.assertTrue(page.areCredentialsRequired(), "Tên đăng nhập và mật khẩu phải bắt buộc.");
    }

    @Test(groups = "regression")
    public void blankPasswordIsBlockedBeforeSubmitting() {
        LoginPage page = new LoginPage(driver).open(baseUrl());

        Assert.assertTrue(page.blankPasswordFailsBrowserValidation(),
                "Trình duyệt phải chặn đăng nhập khi mật khẩu để trống.");
    }

    @DataProvider(name = "validLoginAccounts")
    public Object[][] validLoginAccounts() {
        return new Object[][]{{System.getenv("CAFE_TEST_USER"), System.getenv("CAFE_TEST_PASSWORD")}};
    }

    @Test(dataProvider = "validLoginAccounts", groups = "smoke")
    public void validAccountCanOpenItsHomePage(String username, String password) {
        if (username == null || username.trim().isEmpty() || password == null || password.isEmpty()) {
            throw new SkipException("Cần cấu hình CAFE_TEST_USER và CAFE_TEST_PASSWORD.");
        }

        new LoginPage(driver).open(baseUrl()).login(username, password);
        new org.openqa.selenium.support.ui.WebDriverWait(driver, java.time.Duration.ofSeconds(10))
                .until(browser -> !browser.getCurrentUrl().contains("/login"));
        Assert.assertFalse(driver.getCurrentUrl().contains("/login"),
                "Đăng nhập thành công phải chuyển khỏi trang đăng nhập.");
    }

    @DataProvider(name = "invalidLoginAccounts")
    public Object[][] invalidLoginAccounts() {
        return new Object[][]{
                {"not-a-real-user", "wrong-password"},
                {"invalid-phone", "wrong-password"}
        };
    }

    @Test(dataProvider = "invalidLoginAccounts", groups = "regression")
    public void invalidAccountShowsAnError(String username, String password) {
        LoginPage page = new LoginPage(driver).open(baseUrl());
        page.login(username, password);

        String error = page.errorText();
        Assert.assertTrue(error.contains("đăng nhập") || error.contains("mật khẩu"),
                "Trang cần hiển thị lỗi đăng nhập cho tài khoản không hợp lệ.");
    }
}
