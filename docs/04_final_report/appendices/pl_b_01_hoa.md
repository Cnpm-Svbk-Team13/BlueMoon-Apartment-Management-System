<!--
Người viết: Phạm Thái Hoà | Rà soát: Phạm Nam Khánh | Hạn: 24/12 18:00 | Đầu vào: Ch4.3b, Ch6 | Đầu ra: PL B (phân hệ Hoà)
Nguồn tái sử dụng trong repo:
  - docs/01_requirements_and_planning/05_chi_tiet_us_va_acceptance_criteria.md
  - docs/PROJECT_CONVENTIONS.md
Hướng dẫn của template:
  - Dùng cùng mẫu với bảng được dẫn. Nội dung chưa thực hiện ghi rõ "Chưa có".
Trạng thái: Chờ rà soát
-->

# Đặc tả bổ sung {#sec:pl-b}

<!-- Hướng dẫn mục: Dùng cùng mẫu với bảng được dẫn. Nội dung chưa thực hiện ghi rõ "Chưa có". -->

: Danh mục đặc tả bổ sung {#tbl:pl-b-danh-muc-dac-ta-bo-sung}

| Nhóm nội dung | Mẫu áp dụng | Danh sách | Người thực hiện | Vị trí |
|---|---|---|---|---|
| Xác thực | Đặc tả use case | UC-13 Đăng nhập và đổi mật khẩu | Hoà | Bảng \ref{tbl:ch4-uc-xac-thuc-doi-mat-khau} |

## Đặc tả use case hỗ trợ xác thực

UC-13 dùng mã và tên đã thống nhất trong danh mục use case của Chương 4. Đăng nhập là tiền điều kiện của các nghiệp vụ cần phân quyền. Các nhánh xác thực dưới đây là căn cứ thiết kế ca kiểm thử.

### UC-13 Đăng nhập và đổi mật khẩu

: Đặc tả use case đăng nhập và đổi mật khẩu {#tbl:ch4-uc-xac-thuc-doi-mat-khau}

| Mục | Nội dung |
|---|---|
| Truy vết | US-SEC-02 / NFR-02 |
| Tác nhân chính | Người dùng có tài khoản được cấp |
| Tiền điều kiện | Có tài khoản được cấp. Đổi mật khẩu yêu cầu phiên đăng nhập hợp lệ. |
| Hậu điều kiện | Đăng nhập đúng tạo phiên và mở trang tổng quan theo vai trò. Đổi mật khẩu hợp lệ cập nhật mật khẩu cá nhân. |

| Bước | Hành động |
|---|---|
| 1 | Gửi thông tin đăng nhập. |
| 2 | Kiểm tra trạng thái tài khoản, thời hạn khóa và thông tin xác thực. |
| 3 | Khi xác thực thành công, đặt lại bộ đếm, ghi nhật ký và mở trang tổng quan theo vai trò. |
| 4 | Khi cần đổi mật khẩu, gửi mật khẩu hiện tại, mật khẩu mới và xác nhận. |
| 5 | Kiểm tra các trường và lưu mật khẩu mới nếu hợp lệ. |

| Mã nhánh | Điều kiện kiểm thử | Xử lý mong đợi | Tiếp tục tại |
|---|---|---|---|
| 2a | Sai mật khẩu từ lần thứ nhất đến lần thứ tư hoặc tên đăng nhập không tồn tại. | Ghi nhật ký thất bại và trả thông báo chung. Tăng bộ đếm khi tài khoản đang hoạt động và có lần nhập sai hợp lệ để đếm. | Bước 1 |
| 2b | Sai mật khẩu lần thứ năm liên tiếp. | Khóa 15 phút, ghi nhật ký thất bại và trả thông báo chung. | Kết thúc |
| 2c | Còn trong hạn khóa hoặc tài khoản bị vô hiệu hóa. | Chặn cả mật khẩu đúng. Ghi nhật ký thất bại và giữ nguyên hạn khóa. | Kết thúc |
| 2d | Tài khoản đang hoạt động và đã tới hoặc qua hạn khóa. | Xóa khóa và đặt bộ đếm về 0 trước khi xét lần thử hiện tại. | Tiếp tục bước 2 |
| 5a | Sai mật khẩu hiện tại, mật khẩu mới dưới 8 ký tự hoặc xác nhận không khớp. | Báo lỗi và giữ nguyên mật khẩu hiện tại. | Bước 4 |

Các trường dữ liệu đầu vào và điều kiện hợp lệ tương ứng được tổng hợp bên dưới.

: Dữ liệu đầu vào của use case đăng nhập và đổi mật khẩu {#tbl:ch4-dau-vao-xac-thuc-doi-mat-khau}

| Nhóm dữ liệu | Trường và điều kiện |
|---|---|
| Dữ liệu tác nghiệp | Tên đăng nhập, mật khẩu. Khi đổi mật khẩu, nhập mật khẩu hiện tại, mật khẩu mới và xác nhận mật khẩu mới. |
