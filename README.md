# Quản lý Cà phê - bộ kiểm thử

Dự án Java 17 dùng Servlet/JSP, Hibernate/JPA và SQL Server. Các Servlet xử lý request của ứng dụng.

## Tài liệu kiểm thử

- [Kế hoạch 6 tuần](docs/TEST_PLAN.md)
- [40 test case](docs/TEST_CASES.md)
- [Đặc tả](docs/SPECIFICATIONS.md)
- [Hướng dẫn chạy và xem kết quả](docs/TEST_RUN_GUIDE.md)
- Sáu nhật ký AI ở `docs/ai-logs/`
- Slide thuyết trình đang tạm hoãn theo yêu cầu mới.
- ZIP source sạch: `output/QuanLyCafe_Test_Submission.zip`

## Chạy unit test

Trong PowerShell tại thư mục dự án, dùng:

```powershell
.\run-tests.cmd
```

File này dùng Maven trong Downloads và in kết quả test ngay trong Terminal.

Lệnh tương đương:

```powershell
$Maven = "$env:USERPROFILE\Downloads\apache-maven-3.10.2-bin\apache-maven-3.10.2\bin\mvn.cmd"
& $Maven -B -ntp clean test '-Dsurefire.useFile=false'
```

Báo cáo nằm tại `target/surefire-reports/`.

Selenium/TestNG cần Tomcat, Chrome và tài khoản dành riêng cho database test. Xem `docs/TEST_RUN_GUIDE.md` trước khi chạy test có ghi dữ liệu.

## Trạng thái

Lượt unit test gần nhất: 46 test, 0 failures, 0 errors, 0 skipped. Bộ 40 test case tài liệu vẫn chỉ được tự động hóa một phần; Selenium và GitHub Actions chưa có kết quả chạy thực tế đính kèm.
