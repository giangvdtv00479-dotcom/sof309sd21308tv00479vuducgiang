# Đặc tả kiểm thử — Quản lý cà phê

## Thông tin dự án

- **Dự án:** Ứng dụng web Quản lý cà phê.
- **Sinh viên:** [Họ và tên - MSSV].
- **Công nghệ hiện có:** Java 17, Maven, Jakarta Servlet/JSP, Hibernate/JPA và SQL Server.
- **Đường dẫn chính:** đăng nhập `/login`, đăng ký `/register`, quản lý sản phẩm `/sanpham`.

Đây là ứng dụng Servlet/JSP, không phải Spring Boot. Các Servlet đang đảm nhiệm vai trò xử lý request tương tự controller trong bài tập.

## Chức năng trong phạm vi

### Đăng nhập

Trang `/login` có trường `loginId` (nhãn hiển thị “Số điện thoại”), trường `password` và nút “Đăng nhập”. Cả hai trường được đánh dấu bắt buộc ở trình duyệt. Servlet chấp nhận ID tài khoản, số điện thoại hoặc tên đăng nhập; tài khoản hợp lệ được đưa tới trang chính theo vai trò. Tài khoản sai hiển thị thông báo lỗi.

### Đăng ký khách hàng

Trang `/register` yêu cầu họ tên, số điện thoại, mật khẩu và xác nhận mật khẩu. Máy chủ từ chối trường bắt buộc bị bỏ trống, mật khẩu xác nhận không khớp, mật khẩu ngắn hơn 6 ký tự và tài khoản đã tồn tại. Thành công thì tạo tài khoản khách hàng và chuyển tới `/customer-shop`.

### Quản lý sản phẩm

Trang danh sách là `/sanpham`; form thêm mở bằng `/sanpham?action=add`. Form có tên, loại, size, giá, số lượng, ảnh, thành phần và mô tả. Mã sản phẩm do ứng dụng tự sinh. Máy chủ yêu cầu tên sản phẩm, từ chối giá âm, số lượng âm và số lượng không phải số nguyên. Tạo sản phẩm cần vai trò quản lý; xóa sản phẩm có lịch sử bán có thể bị từ chối.

## Môi trường và dữ liệu

- Unit test dùng mock cho DAO, không kết nối database thật.
- Kiểm thử Selenium cần ứng dụng đang chạy và một tài khoản dành riêng cho môi trường test.
- Test tạo sản phẩm chỉ chạy khi đặt `CAFE_TEST_ALLOW_WRITES=true`; hãy dùng database có thể xóa/reset riêng.
- Không lưu mật khẩu hoặc thông tin đăng nhập thật trong mã nguồn hay GitHub. Cấu hình GitHub Secrets cho CI.
- Ví dụ `admin/123456` trong bảng mẫu chỉ hợp lệ nếu kho tài khoản cục bộ chưa bị thay đổi; không xem đó là tài khoản chung cho mọi môi trường.

## Ngoài phạm vi hiện tại

Kiểm thử trong bài tập này tập trung vào Auth, Reg và CRUD sản phẩm. CRUD khách hàng/nhân viên/khuyến mãi/hóa đơn, giỏ hàng, đặt hàng, giao hàng, dashboard, reset mật khẩu/OTP, thanh toán SePay thật và gửi email/SMS thật được để ngoài phạm vi bắt buộc. Kiểm thử hiệu năng, bảo mật chuyên sâu, nhiều trình duyệt và SQL Server production cũng để ngoài. Các mục ngoài phạm vi chỉ làm nếu còn thời gian sau 40 case bắt buộc.
