# TEST_PLAN — Kế hoạch kiểm thử theo 6 tuần

## Mục tiêu và phạm vi

Theo đề bài trong ảnh, công việc kiểm thử được chia thành 6 tuần. Bộ 40 test case chi tiết nằm riêng trong docs/TEST_CASES.md:

| Phân hệ | Số case | Trọng tâm |
|---|---:|---|
| Auth | 12 | Đăng nhập, phiên, phân quyền |
| Reg | 10 | Đăng ký khách hàng |
| CRUD | 18 | CRUD sản phẩm |
| **Tổng** | **40** | |

Phạm vi bắt buộc bám vào ba luồng của bài: Auth, Reg và CRUD sản phẩm. Test case mô tả mục tiêu, chưa đồng nghĩa đã được tự động hóa hoặc chạy Pass.

## Kế hoạch theo tuần

### Tuần 1 — Repo, ứng dụng và thiết kế kiểm thử
**Thời gian:** 02/11–08/11/2026. **Hạn nộp:** Chủ Nhật 08/11.

**Theo đề:** tạo repo từ template; đưa ứng dụng vào src/main và chạy local tại localhost:8080; hoàn thiện đặc tả; tạo Test Plan và Test Cases bằng AI RAG.

**Đã có:** ứng dụng Java Servlet/JSP; docs/SPECIFICATIONS.md; TEST_PLAN này; bộ 40 case tại docs/TEST_CASES.md.

**Còn phải xác nhận:** tên repo theo mẫu SOF309_<LỚP>_<MSSV>_<TÊN>; điền họ tên/MSSV trong đặc tả; chạy ứng dụng trên máy và chụp/ghi nhận bằng chứng localhost:8080; nộp link repo.

### Tuần 2 — JUnit 5 cho Auth và Reg
**Thời gian:** 09/11–15/11/2026. **Hạn nộp:** Chủ Nhật 15/11.

**Theo đề:** viết unit test controller; dùng ParameterizedTest/CsvSource và assertThrows; mục tiêu toàn bộ test Pass.

**Đã có:** servlet hiện tại thay vai trò controller; JUnit/Mockito trong pom.xml; LoginServletTest, RegisterServletTest, SanPhamServletTest và CafeUnitTest; có test tham số, CsvSource và assertThrows. Lần chạy mvn test mới nhất ngày 08/12/2026: 46 test, 0 failures, 0 errors, 0 skipped; BUILD SUCCESS. Nhật ký: docs/ai-logs/01_test_design_ai.md và 02_junit_script_ai.md.

**Còn phải làm:** các case tích hợp/UI trong TEST_CASES.md chưa tự động hóa hết; nộp link commit. Kết quả 46/0/0 là toàn bộ test code hiện có, không phải đã chạy đủ 40 case trong tài liệu.

**Lưu ý cấu trúc:** đề ghi thư mục controllers, nhưng ứng dụng này dùng Servlet nên test đặt ở src/test/java/servlet.

### Tuần 3 — Selenium Page Object Model
**Thời gian:** 16/11–22/11/2026. **Hạn nộp:** Chủ Nhật 22/11.

**Theo đề:** tạo LoginPage, RegisterPage và CrudPage; dùng WebDriverWait, không dùng Thread.sleep; mở Chrome chạy local.

**Đã có:** LoginPage, RegisterPage, CrudPage và các test LoginTest/RegisterTest/CrudTest; đã dùng WebDriverWait; không tìm thấy Thread.sleep trong src/test. Ngày 08/12, profile ui-tests biên dịch thành công bằng `mvn -Pui-tests -DskipTests test`.

**Còn phải xác nhận:** chạy Tomcat và Chrome local; chạy smoke cho trang login, đăng ký và form sản phẩm; ghi URL/app dùng; nộp link commit Selenium POM. Trong repo, mã giao diện đặt tại src/test/testng/java/com/cafe/ui, do profile UI tách riêng khỏi JUnit.

### Tuần 4 — TestNG, DataProvider, nhóm test và ảnh lỗi
**Thời gian:** 23/11–29/11/2026. **Hạn nộp:** Chủ Nhật 29/11.

**Theo đề:** cấu hình testng.xml; nhóm smoke/regression; dependsOnMethods; DataProvider; ITestListener chụp ảnh khi fail.

**Đã có:** testng.xml; LoginTest có DataProvider và groups; CrudTest có dependsOnMethods; UiTestListener lưu ảnh vào target/screenshots; docs/ai-logs/03_selenium_pom_ai.md.

**Còn phải xác nhận:** chạy riêng smoke và regression; tạo một lần fail có kiểm soát để xác nhận PNG xuất hiện; lưu kết quả và nộp link commit. Hiện chưa có target/screenshots để chứng minh listener đã chạy.

### Tuần 5 — GitHub Actions và debug
**Thời gian:** 30/11–06/12/2026. **Hạn nộp:** Chủ Nhật 06/12.

**Theo đề:** chạy unit test/package trên GitHub Actions; Selenium headless trên Ubuntu khi có môi trường; tải report và ảnh lỗi thành artifact; ghi lại quá trình debug.

**Đã có:** .github/workflows/test.yml chạy JDK 17, mvn clean package và upload report; job UI smoke dùng Chrome headless khi có cấu hình; docs/ai-logs/04_debug_logs_ai.md.

**Còn phải xác nhận:** push repo; kiểm tra tab Actions xanh; nếu chạy UI CI thì cấu hình CAFE_TEST_BASE_URL, CAFE_TEST_USER, CAFE_TEST_PASSWORD và chỉ bật ghi dữ liệu trên DB test; tải artifact ZIP; lưu link workflow và kết quả.

### Tuần 6 — AI code review, tối ưu và bảo vệ
**Thời gian:** bắt đầu 07/12/2026. **Hạn nộp theo ảnh:** 09/12.

**Theo đề:** nhờ AI review và tối ưu test; đủ 6 file trong docs/ai-logs; tạo ZIP lưu trữ; chuẩn bị PowerPoint/PDF. Theo yêu cầu mới, slide PowerPoint/PDF tạm hoãn.

**Đã có:** 4 log cũ; sau lần cập nhật này có thêm log review và tối ưu số 05, 06. Nội dung phản ánh các sửa đổi và giới hạn xác nhận thực tế, không ghi Pass khi chưa chạy.

**Đã có:** đủ 6 log AI; code review ghi các lỗi đã sửa và kết quả Maven 46/0/0; có hướng dẫn chạy tại docs/TEST_RUN_GUIDE.md; ZIP source đã tạo tại output/QuanLyCafe_Test_Submission.zip. ZIP bỏ build output, IDE files và thông tin email/database cục bộ.

**Còn phải làm:** điền họ tên/MSSV; chạy Selenium trên Tomcat/Chrome; push repo và kiểm tra Actions/artifact. Slide tạm hoãn. Các mục cần thông tin/môi trường bên ngoài vẫn để Chưa xác nhận.

## Đưa ra ngoài phạm vi bắt buộc

Các mục này có trong ứng dụng hoặc có thể kiểm thử thêm, nhưng không cần để hoàn thành ba phân hệ Auth, Reg, CRUD sản phẩm của bài:

- Reset mật khẩu, OTP, email/SMS thật.
- Giỏ hàng, đặt hàng, quy trình giao hàng, hóa đơn và thanh toán SePay.
- CRUD khách hàng/nhân viên/khuyến mãi và dashboard/báo cáo.
- Kiểm thử hiệu năng, tải lớn, bảo mật chuyên sâu, nhiều trình duyệt và database production.

Chỉ nhận các mục này nếu còn thời gian sau khi hoàn tất 40 case bắt buộc.

## Điều kiện nghiệm thu

- Chỉ ghi Pass/Fail sau khi chạy; docs/TEST_CASES.md phân biệt test unit đã Pass với các case Selenium/tích hợp còn Chưa chạy.
- Test ghi/xóa chỉ chạy trên database kiểm thử riêng, dùng dữ liệu TEST_ có thể dọn.
- Báo cáo Maven ở target/surefire-reports; ảnh UI lỗi ở target/screenshots; kết quả CI ở GitHub Actions artifacts.
