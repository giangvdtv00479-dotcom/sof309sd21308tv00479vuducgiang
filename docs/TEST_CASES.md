# TEST_CASES — 40 test case theo phân hệ

Các case được viết theo hành vi trong mã nguồn hiện tại và chia theo ba phân hệ bắt buộc. Tuần trong cột cuối là tuần dự kiến thực hiện/hoàn thiện. Trạng thái ban đầu là Chưa chạy; một case trong kế hoạch chưa chắc đã có test code tương ứng.

## Auth — 12 case

| ID | Kịch bản / dữ liệu | Kết quả mong đợi | Tuần / loại | Trạng thái |
|---|---|---|---|---|
| AUTH-01 | Mở GET /login | Có ô tài khoản, mật khẩu và nút gửi; hai ô bắt buộc. | Tuần 3 / UI | Chưa chạy |
| AUTH-02 | Đăng nhập ADMIN hợp lệ | Session lưu user/role; chuyển tới /dashboard. | Tuần 2 / Unit | Pass — Unit |
| AUTH-03 | Đăng nhập nhân viên hợp lệ | Session lưu role phù hợp; chuyển tới /nhanvien-home. | Tuần 2 / Unit-Integration | Chưa chạy |
| AUTH-04 | Đăng nhập nhân viên giao hàng hợp lệ | Session lưu role phù hợp; chuyển tới /giaohang-home. | Tuần 2 / Unit-Integration | Chưa chạy |
| AUTH-05 | Đăng nhập khách hàng hợp lệ | Chuyển tới /customer-shop; session khách có timeout 600 giây. | Tuần 2 / Unit | Chưa chạy |
| AUTH-06 | Tài khoản không tồn tại hoặc mật khẩu sai | Hiện thông báo đăng nhập sai; không tạo session đăng nhập. | Tuần 2–3 / Unit-UI | Pass — Unit |
| AUTH-07 | Gửi số điện thoại qua tham số sdt hoặc username khi loginId trống | Servlet dùng tham số thay thế để xác thực đúng tài khoản. | Tuần 2 / Unit | Chưa chạy |
| AUTH-08 | Khách đăng nhập với returnUrl nội bộ bắt đầu bằng một dấu / | Chuyển tới đường dẫn trong ứng dụng theo returnUrl. | Tuần 2 / Unit | Chưa chạy |
| AUTH-09 | returnUrl là URL ngoài hoặc bắt đầu bằng // | Bỏ qua returnUrl không an toàn; chuyển tới trang chính theo role. | Tuần 2 / Unit | Chưa chạy |
| AUTH-10 | Người chưa đăng nhập mở /dashboard; nhân viên mở /dashboard rồi /sanpham | Người chưa đăng nhập bị chuyển tới login; nhân viên bị chặn dashboard và được xem danh sách sản phẩm. | Tuần 2 / Integration | Chưa chạy |
| AUTH-11 | Đăng xuất khi có session | Session bị invalidate; chuyển về /login. | Tuần 2 / Unit-Integration | Chưa chạy |
| AUTH-12 | Session khách có customerLastActivityAt cũ hơn 600 giây | Session hết hạn; chuyển về login với returnUrl customer-shop và sessionExpired=1. | Tuần 2 / Integration | Chưa chạy |

## Reg — 10 case

| ID | Kịch bản / dữ liệu | Kết quả mong đợi | Tuần / loại | Trạng thái |
|---|---|---|---|---|
| REG-01 | Mở GET /register | Form đăng ký hiện đủ trường và đánh dấu trường bắt buộc. | Tuần 3 / UI | Chưa chạy |
| REG-02 | Bỏ trống họ tên | Báo trường bắt buộc; không gọi DAO lưu. | Tuần 2 / Unit | Pass — Unit |
| REG-03 | Bỏ trống số điện thoại | Báo trường bắt buộc; không gọi DAO lưu. | Tuần 2 / Unit | Pass — Unit |
| REG-04 | Bỏ trống mật khẩu hoặc xác nhận | Báo trường bắt buộc; không gọi DAO lưu. | Tuần 2 / Unit | Chưa chạy |
| REG-05 | Trường bắt buộc chỉ chứa khoảng trắng | Sau khi trim, dữ liệu được coi là trống và bị từ chối. | Tuần 2 / Parameterized | Chưa chạy |
| REG-06 | Mật khẩu xác nhận khác mật khẩu | Báo không khớp; không tạo khách hàng/tài khoản. | Tuần 2 / Unit | Pass — Unit |
| REG-07 | Mật khẩu ngắn hơn 6 ký tự | Báo độ dài tối thiểu; không lưu dữ liệu. | Tuần 2 / Parameterized | Pass — Unit |
| REG-08 | Số điện thoại mới, thông tin hợp lệ, mật khẩu từ 6 ký tự | Tạo khách hàng và tài khoản KHACHHANG; hash mật khẩu; tạo session; chuyển tới /customer-shop. | Tuần 2 / Unit | Pass — Unit |
| REG-09 | Số điện thoại đã có tài khoản | Hiện thông báo tài khoản đã tồn tại; không tạo bản ghi trùng. | Tuần 2 / Unit | Chưa chạy |
| REG-10 | Hồ sơ khách đã có nhưng chưa có tài khoản; thử lỗi DB và lỗi AuthStore | Tái dùng mã khách hàng và thông tin liên hệ cũ khi không nhập mới; lỗi DB không tạo session; lỗi AuthStore không làm hỏng đăng ký đã lưu DB. | Tuần 2 / Unit | Chưa chạy |

## CRUD sản phẩm — 18 case

Chỉ dùng sản phẩm kiểm thử riêng. Các case ghi/xóa không chạy trên database thật.

| ID | Kịch bản / dữ liệu | Kết quả mong đợi | Tuần / loại | Trạng thái |
|---|---|---|---|---|
| CRUD-01 | Mở danh sách sản phẩm | Trang danh sách tải được và hiển thị dữ liệu. | Tuần 4 / Integration-UI | Pass — Unit mock |
| CRUD-02 | Tìm bằng từ khóa có sản phẩm khớp | Danh sách chỉ hiển thị kết quả phù hợp; từ khóa được giữ lại ở form. | Tuần 4 / Integration | Pass — Unit mock |
| CRUD-03 | Tìm bằng từ khóa không khớp dữ liệu | Danh sách rỗng, trang vẫn hoạt động bình thường. | Tuần 4 / Integration | Chưa chạy |
| CRUD-04 | Bật lọc chỉ sản phẩm tồn thấp | Chỉ các sản phẩm dưới ngưỡng LOW_STOCK_THRESHOLD được trả về. | Tuần 4 / Integration | Pass — Unit mock |
| CRUD-05 | Nhân viên mở form thêm; quản lý mở cùng form | Nhân viên không được quản lý và nhận thông báo; quản lý mở được form. | Tuần 3–4 / Integration-UI | Chưa chạy |
| CRUD-06 | Quản lý tạo sản phẩm với tên, giá và tồn hợp lệ | Sản phẩm được lưu, hiện trong danh sách và khởi đầu ở trạng thái mở bán. | Tuần 4 / Integration-UI | Pass — Unit mock |
| CRUD-07 | Tạo sản phẩm với mã đã tồn tại | Hệ thống cấp mã sản phẩm kế tiếp; không ghi đè sản phẩm cũ. | Tuần 4 / Integration | Chưa chạy |
| CRUD-08 | Tạo sản phẩm với tên trống | Từ chối lưu và hiện lỗi tên sản phẩm bắt buộc. | Tuần 4 / Unit-UI | Pass — Unit mock |
| CRUD-09 | Tạo sản phẩm với giá âm | Từ chối lưu và hiện lỗi giá không hợp lệ. | Tuần 4 / Unit-Integration | Pass — Unit mock |
| CRUD-10 | Tạo sản phẩm với giá không phải số | Từ chối lưu; form hiển thị lỗi và không tạo bản ghi. | Tuần 4 / Unit-Integration | Pass — Unit mock |
| CRUD-11 | Tạo sản phẩm với tồn kho âm | Từ chối lưu và hiện lỗi số lượng tồn. | Tuần 4 / Unit-Integration | Pass — Unit mock |
| CRUD-12 | Tạo sản phẩm với tồn kho thập phân/chữ | Từ chối lưu; không tạo bản ghi. | Tuần 4 / Unit-Integration | Pass — Unit mock |
| CRUD-13 | Sửa tên/loại/size/tồn kho nhưng giữ nguyên giá | Dữ liệu mới được lưu; không tạo lịch sử giá mới. | Tuần 4 / Integration | Pass — Unit mock |
| CRUD-14 | Sửa với tên trống hoặc mã sản phẩm không tồn tại | Tên trống bị từ chối; mã không tồn tại quay về danh sách; dữ liệu cũ không bị ghi đè. | Tuần 4 / Unit-Integration | Chưa chạy |
| CRUD-15 | Sửa giá sản phẩm sang giá mới | Giá được cập nhật và lịch sử ghi đủ giá cũ, giá mới, ngày áp dụng, lý do. | Tuần 4 / Integration | Pass — Unit mock |
| CRUD-16 | Xóa sản phẩm thử chưa có lịch sử/liên kết | Xóa thành công; sản phẩm không còn trong danh sách. | Tuần 4 / Integration | Pass — Unit mock |
| CRUD-17 | Xóa sản phẩm có lịch sử bán, chi tiết đơn hoặc lịch sử giá | Chặn xóa và hiển thị thông báo lý do. | Tuần 4 / Integration | Pass — Unit mock |
| CRUD-18 | ADMIN bật/tắt mở bán; nhân viên thường thử cùng thao tác | ADMIN đổi trạng thái được; nhân viên không được đổi và nhận thông báo lỗi quyền. | Tuần 4 / Integration | Một nhánh Pass — Unit mock; nhánh ADMIN chưa chạy |

## Ghi chú triển khai

- Unit test dùng JUnit/Mockito; UI dùng Selenium/TestNG; CRUD có ghi dữ liệu cần database kiểm thử.
- Không nhập tài khoản/mật khẩu thật vào test code hoặc tài liệu.
- Các chức năng khách hàng/nhân viên/khuyến mãi/hóa đơn và các luồng mở rộng được để ngoài phạm vi bắt buộc trong docs/TEST_PLAN.md.
- Cập nhật Pass/Fail theo kết quả chạy thực tế; không đánh dấu chỉ vì đã viết case.
