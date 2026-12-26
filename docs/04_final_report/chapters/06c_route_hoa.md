<!--
Người viết: Phạm Thái Hoà | Rà soát: Nguyễn Xuân Sơn | Hạn: 23/12 17:00 | Đầu vào: Ch4.4, mã nguồn Controller | Đầu ra: Ch6.5 (Pure Web Thymeleaf: liệt kê danh sách route Controller)
Nguồn tái sử dụng trong repo:
  - docs/02_design_and_architecture/architecture.md
  - docs/sprints/sprint-1/DATA_NAMING_CONVENTIONS.md
  - src/main/java/com/bluemoon/bfms/
Hướng dẫn của template:
  - Nếu ứng dụng không có API, ghi lý do trong một câu. Vai trò được phép phải khớp với bảng phân quyền ở mục 4.4.
  - Lưu ý: Dự án theo kiến trúc Pure Web (Spring MVC + Thymeleaf); giữ mục này và trình bày danh sách route Controller tương đương.
Trạng thái: Chờ rà soát
-->

## Thiết kế giao diện lập trình

BlueMoon BFMS dùng Spring MVC và Thymeleaf để phục vụ giao diện Web. Các đường dẫn dưới đây mở trang HTML, nhận biểu mẫu, điều hướng hoặc trả tệp tải về. Phiên bản này dùng các route Web cho trình duyệt và chưa đặc tả một bộ REST API độc lập cho ứng dụng khách.

Các bảng liệt kê đường dẫn sau khi ghép ánh xạ cấp lớp với ánh xạ cấp phương thức. Ký hiệu QT là Quản trị viên, KT là Kế toán và TQ là Thủ quỹ. “Đã xác thực” chỉ tài khoản có phiên đăng nhập hợp lệ theo cấu hình. Cột Use case dùng mã User Story làm căn cứ truy vết trong khi danh sách mã UC chung đang được đồng bộ.

### Xác thực và quản trị tài khoản

: Xác thực và quản trị tài khoản {#tbl:ch6-danh-sach-api}

| Phương thức | Đường dẫn | Mục đích | Vai trò được phép | Use case |
|---|---|---|---|---|
| GET | `/login` | Hiển thị biểu mẫu đăng nhập. | Khách | US-SEC-02 |
| POST | `/login` | Xác thực và điều hướng theo vai trò. | Khách | US-SEC-02 |
| POST | `/logout` | Kết thúc phiên làm việc. | Đã xác thực | US-SEC-02 |
| GET / POST | `/change-password`, `/admin/users/change-password` | Mở biểu mẫu hoặc đổi mật khẩu của chính mình. | Đã xác thực | US-SEC-02 |
| GET | `/`, `/portal` | Điều hướng theo vai trò hoặc hiển thị trang chào. | Đã xác thực | US-SEC-02 |
| GET | `/admin`, `/admin/dashboard` | Mở trang tổng quan quản trị. | QT | US-SEC-02 |
| GET | `/admin/users` | Xem danh sách tài khoản. | QT | US-SEC-01 |
| GET | `/admin/users/new`, `/admin/users/{id}/edit` | Mở biểu mẫu thêm hoặc sửa tài khoản. | QT | US-SEC-01 |
| POST | `/admin/users`, `/admin/users/{id}` | Tạo hoặc cập nhật tài khoản. | QT | US-SEC-01 |
| POST | `/admin/users/{id}/status`, `/admin/users/{id}/activate`, `/admin/users/{id}/deactivate` | Cập nhật trạng thái hoạt động. | QT | US-SEC-01 |
| GET / POST | `/admin/users/{id}/reset-password` | Mở biểu mẫu hoặc cấp lại mật khẩu. | QT | US-SEC-01 |

### Căn hộ, chủ hộ và cư dân

: Căn hộ, chủ hộ và cư dân {#tbl:ch6-route-can-ho-cu-dan}

| Phương thức | Đường dẫn | Mục đích | Vai trò được phép | Use case |
|---|---|---|---|---|
| GET | `/admin/apartments` | Xem danh mục căn hộ. | QT, KT | US-001 |
| GET | `/admin/apartments/new`, `/admin/apartments/{id}/edit` | Mở biểu mẫu thêm hoặc sửa căn hộ. | QT, KT | US-001 |
| POST | `/admin/apartments`, `/admin/apartments/{id}` | Lưu căn hộ mới hoặc cập nhật. | QT, KT | US-001 |
| GET | `/admin/apartments/{id}/household` | Xem hồ sơ hộ, chủ hộ và lịch sử. | QT, KT | US-001 |
| POST | `/admin/apartments/{id}/household/lookup` | Tra cứu người để gán làm chủ hộ. | QT, KT | US-001 |
| POST | `/admin/apartments/{id}/household`, `/admin/apartments/{id}/household/profile` | Gán hoặc thay chủ hộ, hoặc cập nhật hồ sơ chủ hộ. | QT, KT | US-001 |
| GET | `/admin/residents` | Xem và lọc danh sách cư dân. | QT, KT | US-002, US-004 |
| GET | `/admin/residents/new`, `/admin/residents/{id}/edit` | Mở biểu mẫu thêm hoặc sửa nhân khẩu. | QT, KT | US-002 |
| POST | `/admin/residents`, `/admin/residents/{id}` | Tạo hoặc cập nhật hồ sơ nhân khẩu. | QT, KT | US-002 |
| POST | `/admin/residents/{id}/status` | Ghi nhận thay đổi trạng thái cư trú. | QT, KT | US-003 |
| POST | `/admin/residents/{id}/documents` | Tải lên giấy tờ đính kèm. | QT, KT | US-002 |
| GET | `/admin/residents/{id}/documents/{documentId}`, `/admin/residents/{id}/documents/{documentId}/download`, `/admin/residents/{id}/documents/{documentId}/preview` | Tải xuống hoặc xem trước giấy tờ. | QT, KT | US-002 |
| GET | `/admin/residents/export/excel`, `/admin/residents/export/pdf` | Xuất báo cáo cư dân theo bộ lọc. | QT, KT | US-004 |

### Biểu phí, hóa đơn và thu phí bắt buộc

: Biểu phí, hóa đơn và thu phí bắt buộc {#tbl:ch6-route-thu-phi}

| Phương thức | Đường dẫn | Mục đích | Vai trò được phép | Use case |
|---|---|---|---|---|
| GET | `/admin/fees` | Xem danh mục biểu phí. | QT, KT | US-005 |
| GET | `/admin/fees/new`, `/admin/fees/{id}/edit` | Mở biểu mẫu thêm hoặc sửa biểu phí. | QT, KT | US-005 |
| POST | `/admin/fees`, `/admin/fees/{id}` | Lưu biểu phí mới hoặc cập nhật. | QT, KT | US-005 |
| POST | `/admin/fees/{id}/status` | Đổi trạng thái áp dụng biểu phí. | QT, KT | US-005 |
| GET | `/admin/invoices` | Xem hóa đơn theo kỳ thu. | QT, KT | US-006 |
| POST | `/admin/invoices/generate` | Lập hóa đơn phí bắt buộc theo tháng. | QT, KT | US-006 |
| GET | `/cashier/payments` | Tra cứu căn hộ và hóa đơn tại quầy. | QT, KT, TQ | US-007 |
| POST | `/cashier/payments/{invoiceId}/pay` | Ghi nhận thanh toán hóa đơn. | QT, KT, TQ | US-007 |
| GET | `/cashier/payments/receipts/{receiptCode}/pdf` | Tải phiếu thu phí bắt buộc. | QT, KT, TQ | US-007 |

### Quỹ tự nguyện và báo cáo tài chính

: Quỹ tự nguyện và báo cáo tài chính {#tbl:ch6-route-quy-bao-cao}

| Phương thức | Đường dẫn | Mục đích | Vai trò được phép | Use case |
|---|---|---|---|---|
| GET | `/admin/funds` | Xem danh sách đợt vận động. | QT, KT | US-008 |
| GET | `/admin/funds/new`, `/admin/funds/{id}/edit` | Mở biểu mẫu thêm hoặc sửa đợt vận động. | QT, KT | US-008 |
| POST | `/admin/funds`, `/admin/funds/{id}` | Lưu đợt mới hoặc cập nhật thông tin. | QT, KT | US-008 |
| POST | `/admin/funds/{id}/status` | Đổi trạng thái đợt vận động. | QT, KT | US-008 |
| GET | `/cashier/funds` | Tra cứu căn hộ và chọn đợt đang mở. | QT, KT, TQ | US-009 |
| POST | `/cashier/funds/contributions` | Ghi nhận khoản đóng góp tự nguyện. | QT, KT, TQ | US-009 |
| GET | `/cashier/funds/receipts/{receiptCode}/pdf` | Tải phiếu xác nhận đóng góp. | QT, KT, TQ | US-009 |
| GET | `/admin/reports`, `/admin/reports/debt` | Vào báo cáo công nợ và tra cứu lịch sử thanh toán. | QT, KT | US-011 |
| GET | `/admin/reports/debt/export/excel`, `/admin/reports/debt/export/pdf` | Xuất danh sách công nợ phí bắt buộc. | QT, KT | US-011 |
| GET | `/admin/reports/funds` | Xem báo cáo theo đợt vận động. | QT, KT | US-010 |
| GET | `/admin/reports/funds/export/excel`, `/admin/reports/funds/export/pdf` | Xuất báo cáo đóng góp theo bộ lọc. | QT, KT | US-010 |

### Kiểm soát truy cập

Spring Security kiểm tra phiên và vai trò trước khi chuyển yêu cầu vào Controller. Các nghiệp vụ nhạy cảm còn kiểm tra tài khoản thực hiện tại Controller hoặc Service. Biểu mẫu gửi bằng POST kèm mã chống giả mạo yêu cầu. Yêu cầu xác thực tại `POST /login` và kết thúc phiên tại `POST /logout` do Spring Security xử lý.

Route `/admin/users/change-password` là bí danh của `/change-password`. Cả hai dùng cho người đã xác thực đổi mật khẩu của mình. Thao tác cấp lại mật khẩu cho tài khoản khác dùng route quản trị riêng và yêu cầu vai trò Quản trị viên.

Chế độ công khai của báo cáo quỹ là tùy chọn trên dữ liệu trả về. Xem và xuất báo cáo vẫn yêu cầu quyền Quản trị viên hoặc Kế toán. Trang `/portal` là trang chào sau đăng nhập, nằm ngoài các luồng tự phục vụ cư dân trong phạm vi phiên bản này.
