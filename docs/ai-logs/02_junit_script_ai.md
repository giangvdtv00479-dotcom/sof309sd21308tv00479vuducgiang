# Nhật ký AI — Unit test tuần 2

## Prompt đã dùng

> Với ứng dụng Java 17 Jakarta Servlet hiện có, bổ sung JUnit 5 cho luồng login/register. Dùng DAO mock để test không cần SQL Server; giữ constructor rỗng để Tomcat tạo Servlet; thêm dữ liệu biên, kiểm tra exception và timeout. Không ghi thông tin đăng nhập thật hoặc khẳng định test đã chạy.

## Thay đổi được tạo

- Constructor nhận DAO cho `LoginServlet` và `RegisterServlet`, constructor rỗng vẫn dùng DAO mặc định.
- `LoginServletTest` kiểm tra login đúng/sai.
- `RegisterServletTest` dùng `@ParameterizedTest` cho dữ liệu thiếu/sai và kiểm tra đăng ký hợp lệ với DAO mock.
- `CafeUnitTest` bổ sung `assertThrows` và `assertTimeoutPreemptively`.
- JUnit 5 và Mockito khai báo trong profile mặc định `unit-tests` của `pom.xml`.

## Kết quả chạy thực tế (08/12/2026)

```powershell
mvn test
```

Maven chạy toàn bộ unit suite: 46 test, 0 failures, 0 errors, 0 skipped; BUILD SUCCESS. Kết quả chỉ áp dụng cho các test code hiện có, không xác nhận đủ 40 case trong docs/TEST_CASES.md.
