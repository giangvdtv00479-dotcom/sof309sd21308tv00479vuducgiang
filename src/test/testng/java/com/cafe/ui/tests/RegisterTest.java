package com.cafe.ui.tests;

import com.cafe.ui.pages.RegisterPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class RegisterTest extends UiTestBase {

    @Test(groups = "smoke")
    public void registrationFormShowsAllRequiredFields() {
        RegisterPage page = new RegisterPage(driver).open(baseUrl());

        Assert.assertTrue(page.isFormVisible(), "Form đăng ký phải hiển thị các trường bắt buộc.");
        Assert.assertTrue(page.areRequiredFieldsMarked(), "Các trường đăng ký bắt buộc phải được đánh dấu.");
    }

    @Test(groups = "regression")
    public void blankNameIsBlockedByBrowserValidation() {
        RegisterPage page = new RegisterPage(driver).open(baseUrl());

        Assert.assertTrue(page.blankNameFailsBrowserValidation(),
                "Trình duyệt phải chặn đăng ký khi họ tên còn trống.");
    }
}
