# Nhật ký AI — Selenium POM tuần 3–4

## Prompt đã dùng

> Tạo Page Object Model cho login, register và CRUD sản phẩm trong JSP hiện có, với các lớp LoginPage, RegisterPage và CrudPage. Dùng locator theo id/class thật, tách Page khỏi Test, chạy bằng Chrome/Selenium và TestNG. Dùng DataProvider/groups, chụp ảnh lúc fail. Không chạy ghi database trừ khi người dùng bật cờ rõ ràng và chỉ dẫn tới môi trường kiểm thử.

## Thay đổi được tạo

- `src/test/testng/java/com/cafe/ui/pages/LoginPage.java`
- `src/test/testng/java/com/cafe/ui/pages/RegisterPage.java`
- `src/test/testng/java/com/cafe/ui/pages/CrudPage.java`
- `src/test/testng/java/com/cafe/ui/tests/LoginTest.java`
- `src/test/testng/java/com/cafe/ui/tests/RegisterTest.java`
- `src/test/testng/java/com/cafe/ui/tests/CrudTest.java`
- `src/test/testng/java/com/cafe/ui/listeners/UiTestListener.java`
- `testng.xml` và Maven profile `ui-tests`.

## Kết quả xác nhận

- Maven biên dịch profile ui-tests thành công bằng `mvn -Pui-tests -DskipTests test` ngày 08/12/2026.
- Đây chỉ là kiểm tra biên dịch; chưa khởi chạy Chrome, chưa kiểm tra trang trên Tomcat và chưa tạo ảnh lỗi.

## Điều kiện chạy

Ứng dụng phải đang chạy; cung cấp `CAFE_TEST_BASE_URL`, `CAFE_TEST_USER` và `CAFE_TEST_PASSWORD`. Test tạo sản phẩm cần thêm `CAFE_TEST_ALLOW_WRITES=true` và database test riêng. Chưa có kết quả Selenium thực tế trong nhật ký này.
