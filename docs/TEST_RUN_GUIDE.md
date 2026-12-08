# Hướng dẫn chạy và nộp bộ kiểm thử

## 1. Điều kiện cần

- JDK 17.
- Maven 3.10.2 cho lệnh Terminal và Maven Projects. Nếu `mvn` chưa có trong PATH, cấu hình đường dẫn `mvn.cmd` trong VS Code như ghi chú bên dưới.
- Tomcat 10.1 và Chrome chỉ cần khi chạy Selenium.
- Selenium cần ứng dụng đã chạy tại `http://localhost:8080/QuanLyCafe` hoặc URL bạn cấu hình.
- Bản ZIP nộp đã thay thông tin database/email cục bộ bằng cấu hình an toàn; khi chạy bản giải nén, đặt `DB_HOST`, `DB_USERNAME`, `DB_PASSWORD` hoặc `DB_JDBC_URL` cho database phù hợp.

## 2. Chạy JUnit và xem kết quả trực tiếp

### Bấm chạy trong VS Code theo tuần

1. Cài **Extension Pack for Java** trong mục Extensions của VS Code. Extension này cung cấp Test Runner cho JUnit và TestNG; workspace cũng gợi ý cài riêng `Test Runner for Java` nếu máy chưa có.
2. Mở đúng thư mục gốc dự án có `pom.xml`. Đợi VS Code nạp Java project và các thư viện; nếu chưa thấy test, nhấn `Ctrl+Shift+P` → **Java: Reload Projects**.
3. Chọn biểu tượng **Testing** (hình cái cốc) ở thanh bên trái, mở cây test rồi bấm nút tam giác xanh cạnh một test hoặc cả class.

Nếu Maven Projects báo không tìm thấy Maven, mở `Ctrl+Shift+P` → **Preferences: Open User Settings (JSON)** rồi đặt `maven.executable.path` tới file `bin/mvn.cmd` trên máy. Đây là thiết lập cấp máy; không đặt đường dẫn riêng của một máy vào `.vscode/settings.json` của repo. Thiết lập này giúp Maven trong VS Code tìm được Maven, còn gõ `mvn` ở PowerShell vẫn cần thêm thư mục `bin` vào `PATH` của Windows.

| Tuần | Test trong dự án | Cách chạy bằng nút |
|---|---|---|
| 1 | Đặc tả và tài liệu kiểm thử | Tuần này là thiết kế, chưa có test code để bấm chạy. |
| 2 | JUnit 5: `LoginServletTest`, `RegisterServletTest`, `SanPhamServletTest`, `CafeUnitTest` trong `src/test/java` | Mở test trong cây **Testing** và bấm từng ca. `LoginServletTest` và các test có `@ParameterizedTest` hiện từng dòng dữ liệu thành lượt riêng, tương tự ảnh. |
| 3–4 | Selenium/TestNG: `LoginTest`, `RegisterTest`, `CrudTest` trong `src/test/testng/java` | Trong **Maven Projects**, mở `Profiles`, chọn `ui-tests`, rồi chạy **Java: Reload Projects**. Sau đó chạy từng test từ cây **Testing**. Cần khởi động ứng dụng trên Tomcat và Chrome; test cần tài khoản thì đặt `CAFE_TEST_BASE_URL`, `CAFE_TEST_USER`, `CAFE_TEST_PASSWORD`. |
| 5 | GitHub Actions | Đây là workflow CI; xem kết quả trong tab **Actions** sau khi push repo. |
| 6 | Review, log AI và đóng gói | Đây là phần hoàn thiện hồ sơ, không phải nhóm test chạy trong Test Explorer. |

Trong `LoginServletTest`, dữ liệu dùng tên `test-*` và mật khẩu giả; test mock DAO nên không đăng nhập vào database hay tài khoản thật. Các test UI có thể cần ứng dụng và database kiểm thử đang chạy.

### Chạy từ Terminal bằng Maven

Mở PowerShell tại thư mục gốc repo:

```powershell
$Maven = "$env:USERPROFILE\Downloads\apache-maven-3.10.2-bin\apache-maven-3.10.2\bin\mvn.cmd"
& $Maven -B -ntp clean test '-Dsurefire.useFile=false'
```

Hoặc dùng file chạy sẵn để tránh PowerShell tách tham số có dấu chấm:

```powershell
.\run-tests.cmd
```

Kiểm tra Maven đã được cài đúng đường dẫn:

```powershell
& $Maven -v
```

`-Dsurefire.useFile=false` cho Surefire in kết quả test vào Terminal. Cuối lượt chạy, Maven in tổng số test, failures, errors và BUILD SUCCESS/BUILD FAILURE.

Báo cáo chi tiết được ghi ở `target/surefire-reports/`:

```powershell
Get-ChildItem target\surefire-reports
Get-Content target\surefire-reports\*.txt
```

Kết quả gần nhất trong repo: **46 test, 0 failures, 0 errors, 0 skipped**. Báo cáo cũ có thể bị `clean` xóa rồi được tạo lại sau lần chạy tiếp theo.

## 3. Chạy Selenium/TestNG trên máy

1. Khởi động SQL Server/database test và triển khai ứng dụng lên Tomcat.
2. Mở PowerShell thứ hai tại repo, đặt URL và tài khoản dành riêng cho kiểm thử:

```powershell
$Maven = "$env:USERPROFILE\Downloads\apache-maven-3.10.2-bin\apache-maven-3.10.2\bin\mvn.cmd"
$env:CAFE_TEST_BASE_URL = "http://localhost:8080/QuanLyCafe"
$env:CAFE_TEST_USER = "<tai-khoan-quan-ly-test>"
$env:CAFE_TEST_PASSWORD = "<mat-khau-test>"
$env:CAFE_TEST_ALLOW_WRITES = "false"
& $Maven '-Pui-tests' '-Dgroups=smoke' '-Dheadless=false' test '-Dsurefire.useFile=false'
```

Thay hai giá trị trong ngoặc nhọn bằng tài khoản test của môi trường của bạn; không đưa mật khẩu thật vào mã nguồn hay Git. Dùng `'-Dgroups=regression'` để chạy nhóm regression. Dùng `'-Dheadless=true'` thay cho `false` khi muốn chạy Chrome ẩn.

Test tạo, sửa và xóa sản phẩm chỉ hoạt động khi đặt `CAFE_TEST_ALLOW_WRITES=true`. Chỉ bật trên database kiểm thử riêng có thể reset. Test listener ghi ảnh khi test UI thất bại vào `target/screenshots/`.

## 4. GitHub Actions

Workflow nằm ở `.github/workflows/test.yml`. Job JUnit chạy `mvn clean package`, lưu Surefire reports và WAR thành artifact. Job UI chỉ chạy khi repo có Actions Variable `CAFE_TEST_BASE_URL`; tài khoản đặt bằng Secrets `CAFE_TEST_USER`, `CAFE_TEST_PASSWORD`. Muốn test CRUD ghi dữ liệu, cần database test được cấp quyền và bật `CAFE_TEST_ALLOW_WRITES` một cách có chủ đích.

Sau khi push, vào tab **Actions**, mở lượt chạy mới nhất, kiểm tra trạng thái job rồi tải artifact ở cuối trang. Hiện repo chưa có bằng chứng của một lượt Actions thực tế.

## 5. Đầu ra và việc còn thiếu

- Test Plan: `docs/TEST_PLAN.md`.
- 40 test case: `docs/TEST_CASES.md`.
- Đặc tả: `docs/SPECIFICATIONS.md`.
- Sáu nhật ký AI: `docs/ai-logs/`.
- Test JUnit: `src/test/java/servlet/` và `src/test/java/utils/`.
- Selenium POM/TestNG: `src/test/testng/java/com/cafe/ui/`.
- Tạo lại ZIP source sạch:

```powershell
powershell.exe -NoProfile -ExecutionPolicy Bypass -File ".\scripts\package-test-submission.ps1"
```

ZIP nằm tại `output/QuanLyCafe_Test_Submission.zip`. Script bỏ build output, IDE files và thông tin email/database cục bộ. Khi giải nén để chạy, cấu hình database test qua biến môi trường như mục 1.

- Còn cần điền họ tên/MSSV, xác nhận Tomcat/Chrome, push repo và lưu link/artifact GitHub Actions. Slide thuyết trình tạm hoãn theo yêu cầu mới.
