# Nhật ký AI — Code review tuần 6

## Phạm vi đã xem

- pom.xml và cách Maven chọn JUnit/TestNG.
- OrderStatusUtils.java cùng các assertion trạng thái trong CafeUnitTest.
- Các test Auth/Reg và Selenium trong src/test.
- TEST_PLAN.md và TEST_CASES.md sau khi thu gọn phạm vi theo đề.

## Phát hiện và xử lý

1. Cấu hình testSourceDirectory nằm ở vị trí Maven không cho phép trong profile UI. Đã chuyển sang thuộc tính project-level và để mỗi profile chọn thư mục test riêng.
2. OrderStatusUtils.normalize không quy đổi chữ Đ/đ. Surefire đã báo bốn assertion liên quan trạng thái đơn hàng thất bại; đã sửa hàm chuẩn hóa.
3. CrudTest có thể ghi dữ liệu, nên đã xác nhận test bị chặn nếu CAFE_TEST_ALLOW_WRITES chưa bật và có bước dọn sản phẩm.
4. Bộ 40 case chi tiết phải khớp phạm vi bài. Đã giữ Auth, Reg, CRUD sản phẩm; CRUD khách hàng/nhân viên/khuyến mãi/hóa đơn cùng thanh toán và workflow được đưa sang ngoài phạm vi.

## Kết quả review

Các sửa đổi 1–2 đã được áp dụng. Hai profile qua Maven validate; sau đó mvn test chạy 46 test với 0 failures, 0 errors, 0 skipped. Chạy Chrome local và GitHub Actions vẫn cần xác nhận riêng.
