# Nhật ký AI — Tối ưu kiểm thử tuần 6

## Các điểm tối ưu đã có hoặc vừa được chỉnh

- Tách nguồn test JUnit và TestNG theo profile Maven để không trộn hai test engine.
- Dùng WebDriverWait trong LoginPage, RegisterPage, CrudPage và test đăng nhập; rà soát src/test không thấy Thread.sleep.
- Tạo tên sản phẩm UI có UUID để tránh trùng dữ liệu; cập nhật/xóa phụ thuộc vào bước tạo; chỉ bật ghi DB khi có CAFE_TEST_ALLOW_WRITES.
- Chuẩn hóa Đ/đ trước khi bỏ dấu trong trạng thái đơn hàng, sửa các nhánh nhận diện giao hàng/hủy đơn.
- Tách kế hoạch 40 case khỏi TEST_PLAN theo tuần để có thể theo dõi thiết kế test và lịch thực hiện riêng.

## Phần chưa xác nhận

- Unit suite hiện có đã chạy: 46 test, 0 failures, 0 errors, 0 skipped.
- Chưa chạy nhóm UI smoke/regression trên Tomcat và Chrome của môi trường kiểm thử.
- Chưa xác nhận GitHub Actions xanh hoặc tải artifact.
- 40 test case mới là kế hoạch; mã tự động hiện có chỉ bao phủ một phần.

## Bước tiếp theo

Chạy Selenium và CI khi đã chuẩn bị URL, tài khoản và database test; tự động hóa các case còn lại trong TEST_CASES.md. Chỉ ghi Pass sau khi có output hoặc artifact tương ứng.
