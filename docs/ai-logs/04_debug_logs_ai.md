# Nhật ký debug AI — Tuần 5 (cập nhật 08/12/2026)

## Lỗi Maven trong terminal

Maven đã có trên máy nhưng PowerShell ban đầu không tìm thấy lệnh vì PATH trỏ tới một đường dẫn nằm trong file ZIP thay vì thư mục bin đã giải nén. Đã xác định được Maven 3.10.2 trong Downloads; sau khi PATH đúng, lệnh Maven chạy được.

## Lỗi cấu hình POM

Maven báo Invalid POM do testSourceDirectory được đặt bên trong build của profile ui-tests. Đã chuyển cấu hình sang thuộc tính test.sourceDirectory ở project build; profile mặc định dùng src/test/java và profile UI đổi sang src/test/testng/java. Kiểm tra mvn validate cho cả profile mặc định và ui-tests đã qua.

## Bốn test trạng thái đơn hàng thất bại

Báo cáo Surefire trước khi sửa ghi CafeUnitTest: 26 test, 4 failures. Nguyên nhân là OrderStatusUtils.normalize bỏ dấu tổ hợp nhưng chưa đổi Đ/đ, nên Đang giao và Đã hủy không được nhận diện đúng. Đã đổi Đ/đ thành D/d trước khi chuẩn hóa. Bốn kiểm tra trực tiếp cho normalize, nhận diện đang giao, trạng thái hủy và chuyển giao hàng sang hoàn thành đều qua.

## Kết quả chạy lại

Ngày 08/12/2026, chạy mvn test sau khi sửa chuẩn hóa: Tests run: 46, Failures: 0, Errors: 0, Skipped: 0; BUILD SUCCESS. Báo cáo Surefire được lưu tại target/surefire-reports.

## CI

.github/workflows/test.yml đã có. Chưa có bằng chứng trong repository về lần chạy GitHub Actions xanh hoặc artifact đã tải; cần bổ sung link workflow và kết quả thật sau khi push.
