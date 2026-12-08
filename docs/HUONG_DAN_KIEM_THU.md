# Tờ hướng dẫn bảo vệ kiểm thử — Quản lý cà phê

Tài liệu này gom vào một chỗ: **đã kiểm thử ở đâu, kiểm thử những gì, cách chạy và cách giải thích kết quả**.

## Câu trả lời ngắn để trình bày

> Em dùng JUnit 5 để viết unit test cho các hàm quy tắc độc lập của ứng dụng. Em kiểm tra trạng thái và luồng đơn hàng, phân quyền, băm/so khớp mật khẩu, định dạng OTP và xử lý ảnh banner. Các bài test nằm trong `src/test/java/utils`. Em chạy chúng bằng `mvn test`; Maven Surefire tìm các lớp có tên `*Test` và báo số bài đạt, lỗi và thất bại. Bộ này chưa kiểm thử database hay giao diện.

Chỉ nói “em đã chạy, tất cả đều Pass” **sau khi tự chạy lệnh và thấy `BUILD SUCCESS`**.

## Mở các bài kiểm thử ở đâu?

Trong cửa sổ **Project** của IntelliJ, mở lần lượt:

```text
src
└── test
    └── java
        └── utils
```

Tất cả bài kiểm thử nằm trong **một file duy nhất**:

```text
src/test/java/utils/CafeUnitTest.java
```

Trong file đó có các nhóm:

| Nhóm trong file | Nội dung |
|---|---|
| Trạng thái đơn hàng | Chuẩn hóa trạng thái; nhận diện trạng thái; cho phép hoặc chặn chuyển trạng thái |
| Vai trò | Nhận diện vai trò; chọn trang chính; tên vai trò hiển thị |
| Mật khẩu | Băm mật khẩu; kiểm tra mật khẩu đúng/sai; hỗ trợ mật khẩu cũ dạng văn bản |
| OTP | Kiểm tra mã OTP có đúng 6 chữ số |
| Banner | Nhận diện phần mở rộng ảnh và tạo danh sách ảnh carousel |

Thư viện JUnit 5 và Maven Surefire được khai báo trong `pom.xml`.

## Chạy kiểm thử như thế nào?

### Cách 1: Terminal

Mở Terminal tại thư mục dự án (thư mục có `pom.xml`) và chạy:

```powershell
mvn test
```

Để chạy riêng một lớp:

```powershell
mvn -Dtest=CafeUnitTest test
```

Cần JDK 17 và Maven. Kiểm tra Maven có dùng được không bằng:

```powershell
mvn -version
```

Nếu PowerShell báo không nhận ra `mvn`, Maven chưa được cài hoặc chưa có trong `PATH` của Terminal đó. `pom.xml` không tự cài Maven. Bạn vẫn có thể chạy qua Maven tích hợp trong IntelliJ theo cách dưới đây.

### Cách 2: VS Code

1. Mở đúng thư mục dự án trong VS Code — thư mục có file `pom.xml`.
2. Chọn **Terminal → New Terminal**.
3. Kiểm tra Java và Maven đã dùng được:

   ```powershell
   java -version
   mvn -version
   ```

4. Tại Terminal đó, chạy:

   ```powershell
   mvn test
   ```

   Nếu Terminal báo không nhận ra `mvn`, hãy thêm thư mục `bin` của Maven vào `Path` theo phần cài đặt bên dưới, rồi đóng và mở lại VS Code. Sau đó bạn có thể dùng các lệnh ngắn ở mục **Lệnh kiểm thử nhanh**.

5. Xem kết quả trong Terminal. Khi thành công sẽ có `BUILD SUCCESS` và dòng tổng kết số bài test.

Lệnh `mvn test` chỉ biên dịch và chạy unit test; nó không chạy ứng dụng web và không cần Tomcat hay SQL Server. Đừng bấm **Run on Server** hoặc nút chạy cấu hình Tomcat khi mục tiêu là chạy test.

Nếu đã cài extension **Maven for Java**, bạn cũng có thể mở phần Maven trong VS Code, chọn dự án → **Lifecycle** → `test`. Nếu Terminal báo không nhận ra `mvn`, máy cần cài Maven và thêm Maven vào `PATH`; dự án hiện chưa có `mvnw.cmd` để thay thế.

### Lệnh kiểm thử nhanh

Chạy các lệnh này trong VS Code Terminal tại thư mục có `pom.xml`, sau khi Maven đã được thêm vào `Path`:

```powershell
# Chạy toàn bộ 24 lượt kiểm thử hiện có
mvn test

# Chạy riêng một lớp kiểm thử
mvn -Dtest=CafeUnitTest test

# Xóa kết quả build cũ rồi chạy lại toàn bộ
mvn clean test
```

`mvn test` là lệnh chạy kiểm thử. Nếu `mvn` đã nằm trong `Path`, không cần gõ đường dẫn đầy đủ tới file `mvn.cmd`.

#### Nếu báo `mvn is not recognized`

Đây là lỗi máy chưa tìm thấy lệnh Maven, chưa phải lỗi của các bài test.

1. Thử xem máy đã có Chocolatey chưa:

   ```powershell
   choco -v
   ```

2. Nếu lệnh hiện số phiên bản, mở PowerShell với quyền quản trị và cài Maven:

   ```powershell
   choco install maven -y
   ```

3. Đóng rồi mở lại VS Code. Trong Terminal mới, chạy `mvn -version`.
4. Khi đã thấy phiên bản Maven, chạy `mvn test`.

Nếu `choco` cũng không được nhận diện, cài Maven bằng ZIP theo các bước sau (không cần quyền quản trị):

1. Kiểm tra `java -version`. Nếu lệnh này cũng không chạy, cần cài JDK trước.
2. Mở [trang tải Maven chính thức](https://maven.apache.org/download.cgi) và tải file **Binary zip archive** (không tải Source archive).
3. Giải nén ZIP, ví dụ vào `C:\Users\ADMIN\Tools`. Bên trong sẽ có thư mục dạng `apache-maven-3.10.x` và thư mục `bin` của Maven.
4. Từ Start của Windows, tìm **Edit environment variables for your account** (Chỉnh sửa biến môi trường cho tài khoản của bạn).
5. Trong **User variables**, chọn `Path` → **Edit** → **New**. Thêm đường dẫn tới thư mục `bin` vừa giải nén, ví dụ `C:\Users\ADMIN\Tools\apache-maven-3.10.2\bin`. Nếu số phiên bản khác, dùng đúng tên thư mục trên máy bạn.
6. Nhấn OK để đóng các cửa sổ, thoát hẳn rồi mở lại VS Code. Trong Terminal mới, chạy `mvn -version`.
7. Khi Terminal hiện thông tin phiên bản Maven, chạy `mvn test` tại thư mục dự án.

Maven xác nhận quy trình ZIP và việc thêm thư mục `bin` vào `Path` trong [hướng dẫn cài đặt chính thức](https://maven.apache.org/install.html).

### Xem báo cáo chi tiết

Sau khi Maven chạy xong, xem thư mục:

```text
target/surefire-reports/
```

`Tests` là số lượt kiểm thử, `Failures` là kết quả khác mong đợi, `Errors` là lỗi xảy ra khi bài test đang chạy, và `Skipped` là lượt bị bỏ qua. Với các dữ liệu đầu vào hiện có, dự kiến có **24 lượt**; hãy dùng số Maven thực tế khi trình bày.

## Nếu thầy hỏi “một bài test hoạt động ra sao?”

Mỗi bài làm ba bước:

1. **Chuẩn bị đầu vào:** ví dụ trạng thái đơn hàng `"Đang giao"`.
2. **Gọi hàm thật:** ví dụ `OrderStatusUtils.isDelivering("Đang giao")`.
3. **So sánh kết quả:** khẳng định kết quả phải là `true`.

Nếu kết quả khác mong đợi, JUnit báo **Fail**. Nếu khớp, bài đó **Pass**. Một ví dụ thực tế nằm trong nhóm trạng thái ở `CafeUnitTest.java`: đơn đã `Hoàn thành` thì không được chuyển ngược về `Đang giao`.

## Câu hỏi thầy có thể hỏi

### “Em đã kiểm thử những chức năng nào?”

> Em kiểm thử các quy tắc độc lập trong nhóm `utils`: chuẩn hóa và chuyển trạng thái đơn hàng, nhận diện vai trò và đường dẫn trang, băm/so khớp mật khẩu, định dạng OTP, và kiểm tra loại ảnh cũng như danh sách ảnh banner.

### “Em dùng công cụ gì?”

> Em dùng JUnit 5 để viết assertion và Maven Surefire để Maven tìm, chạy các lớp `*Test`. Dự án dùng Maven nên cấu hình thư viện kiểm thử ở `pom.xml`.

### “Em chạy bằng lệnh nào?”

> Em mở Terminal VS Code tại thư mục có `pom.xml` và chạy ``. Maven Surefire chạy các lớp `*Test`; em xác nhận kết quả trong Terminal và xem báo cáo ở `target/surefire-reports`.

### “Các test có cần database không?”

> Không. Đây là unit test cho hàm độc lập nên không khởi động Tomcat và không kết nối SQL Server. Nhờ vậy chúng chạy nhanh và không sửa dữ liệu trong database.

### “Em chưa kiểm thử phần nào?”

> Bộ hiện tại chưa kiểm thử Servlet/JSP, DAO/Hibernate và SQL Server, Selenium trên trình duyệt, gửi email OTP hoặc callback thanh toán. Những phần đó cần kiểm thử tích hợp/giao diện và môi trường test riêng.

### “Pass có nghĩa là độ bao phủ mã nguồn 100% không?”

> Không. Pass nghĩa là các lượt test đã chạy có kết quả đúng với mong đợi. Bộ này chưa đo độ bao phủ mã nguồn.

### “Em phát hiện và sửa lỗi gì?”

> Khi viết test cho trạng thái `"Đang giao"`, em nhận ra chuẩn hóa chuỗi chưa đổi chữ `Đ` thành `D`, nên trạng thái không khớp mã `DANGGIAO`. Em đã cập nhật `OrderStatusUtils.normalize` và thêm test để giữ hành vi đúng này.

## Kết quả chạy thực tế

Bạn đã tự chạy bộ test trong VS Code ngày **04/12/2026** bằng Maven 3.10.2 và Java 17.0.12. Terminal hiển thị:

```text
Tests run: 24, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

Vì vậy, câu trả lời khi thầy hỏi kết quả là: **“Em chạy 24 lượt kiểm thử; 0 thất bại, 0 lỗi, 0 lượt bỏ qua; Maven báo BUILD SUCCESS.”**

## Giới hạn và an toàn dữ liệu

Các unit test hiện tại không cần dữ liệu mẫu và không ghi vào database. Nếu sau này bổ sung kiểm thử đặt hàng, thanh toán hoặc CRUD, hãy dùng database test riêng và cổng thanh toán thử nghiệm, không dùng dữ liệu thật.
