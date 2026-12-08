# Nhật ký AI — Thiết kế kiểm thử tuần 1

## Mục tiêu

Thiết kế đặc tả, kế hoạch và bộ test case cho chức năng thật trong ứng dụng Quản lý cà phê.

## Prompt đã dùng

> Bạn là QA cho ứng dụng Java Servlet/JSP Quản lý cà phê. Dựa trên mã nguồn thật, ghi lại các URL và validation của đăng nhập, đăng ký và CRUD sản phẩm; tạo Test Plan và test case positive/negative theo tuần. Không giả định Spring Boot, endpoint `/products`, database test đã có hoặc test đã Pass. Đánh dấu trạng thái chưa chạy nếu không có bằng chứng chạy.

## Kết quả được dùng

- Đặc tả: `docs/SPECIFICATIONS.md`.
- Kế hoạch theo 6 tuần: `docs/TEST_PLAN.md`.
- Bộ 40 case hiện hành: `docs/TEST_CASES.md`, chia Auth (12), Reg (10), CRUD sản phẩm (18).

## Kiểm tra của người thực hiện

Đối chiếu `LoginServlet`, `RegisterServlet`, `SanPhamServlet` và các JSP form. Mẫu assignment nói chung về login/CRUD nên URL và trường nhập được sửa theo ứng dụng thật. Chưa đánh dấu Pass vì chưa có kết quả thực thi.
