<!--
Người viết: Nghiêm Đức Anh | Rà soát: Phạm Thái Hoà | Hạn: 24/12 18:00 | Đầu vào: C2 và phiên bản mã nguồn hiện tại | Đầu ra: Ch7.1, mở đầu Ch7.2
Nguồn tái sử dụng trong repo:
  - pom.xml
  - src/
  - docs/03_operations_and_guides/local-development.md
Hướng dẫn của template:
  - Ghi phiên bản cụ thể và công dụng trong dự án của nhóm.
  - Liệt kê các công cụ AI được sử dụng.
  - Nội dung lấy từ phiên bản nộp; không chép mã nguồn dài vào báo cáo.
-->

# XÂY DỰNG PHẦN MỀM {#sec:ch7}

## Công cụ và thư viện

Hệ thống được phát triển theo mô hình web phía máy chủ. Nhóm sử dụng Spring Boot để xây dựng và cấu hình ứng dụng, kết hợp với Thymeleaf để tạo giao diện từ dữ liệu do controller gửi sang. Spring Data JPA hỗ trợ làm việc với cơ sở dữ liệu thông qua entity và repository. PostgreSQL là cơ sở dữ liệu chính của hệ thống. H2 được dùng trong một số bài kiểm thử.

: Công cụ và thư viện sử dụng {#tbl:ch7-cong-cu-va-thu-vien-su-dung}

| Mục đích | Tên | Phiên bản | Địa chỉ hoặc nguồn | Lý do sử dụng |
|---|---|---|---|---|
| Ngôn ngữ và môi trường chạy | Java | 25 | JDK trên môi trường phát triển và CI | Cung cấp môi trường biên dịch và chạy thống nhất cho dự án |
| Nền tảng ứng dụng | Spring Boot | 3.5.16 | Maven Central, khai báo qua `pom.xml` | Khởi động ứng dụng, cấu hình phụ thuộc và tích hợp các starter |
| Giao diện web | Thymeleaf và Thymeleaf Extras Spring Security 6 | Do Spring Boot quản lý | Maven Central | Dựng HTML phía máy chủ và ẩn/hiện thành phần theo quyền |
| Xác thực và phân quyền | Spring Security | Do Spring Boot quản lý | Maven Central | Xử lý đăng nhập, phiên, CSRF và RBAC |
| Truy cập dữ liệu | Spring Data JPA và Hibernate | Do Spring Boot quản lý | Maven Central | Ánh xạ entity, truy vấn repository và quản lý transaction |
| Cơ sở dữ liệu vận hành | PostgreSQL JDBC Driver | Do Spring Boot quản lý | Maven Central | Kết nối ứng dụng với PostgreSQL |
| Xuất bảng tính | Apache POI | 5.5.1 | Maven Central | Tạo tệp Excel cho các chức năng xuất báo cáo |
| Xuất tài liệu PDF | OpenPDF | 2.2.6 | Maven Central | Tạo phiếu thu và báo cáo PDF |
| Kiểm thử ứng dụng | JUnit, Spring Boot Test, Spring Security Test | Do Spring Boot quản lý | Maven Central | Kiểm thử service, controller, MockMvc và hành vi bảo mật |
| Cơ sở dữ liệu kiểm thử | H2 | Do Spring Boot quản lý | Maven Central | Thực hiện một số bài kiểm thử độc lập và kiểm thử nhanh không phụ thuộc PostgreSQL thật |
| Kiểm thử tích hợp cơ sở dữ liệu | Testcontainers PostgreSQL | 1.21.4 | Maven Central | Khởi tạo PostgreSQL cô lập cho kiểm thử tích hợp |
| Đo độ bao phủ | JaCoCo | 0.8.16 | Maven Central | Tạo báo cáo coverage và kiểm tra ngưỡng service/controller |
| Quản lý build | Maven Wrapper | 3.9.9 | Tệp `mvnw` và `mvnw.cmd` trong repository | Đảm bảo nhóm dùng cùng phiên bản Maven khi build và test |
| Quản lý phiên bản | Git và GitHub | Theo repository | Repository của nhóm | Lưu lịch sử thay đổi, review và truy vết sản phẩm |
| Hỗ trợ bằng AI | Copilot/Codex/ChatGPT | Theo phiên sử dụng | Nhật ký AI tại Phụ lục A | Hỗ trợ phân tích, review và hoàn thiện tài liệu, quyết định cuối cùng do thành viên kiểm tra |

Để chạy ứng dụng trên máy cá nhân, nhóm sử dụng Maven Wrapper và Docker Compose để khởi động PostgreSQL. Thông tin kết nối cơ sở dữ liệu được truyền qua biến môi trường thay vì ghi trực tiếp trong mã nguồn. Một số bài kiểm thử chạy với H2. Riêng các kiểm thử cần PostgreSQL thật được chạy qua profile Maven `postgres-it` với Testcontainers.

## Tổ chức mã nguồn

Nhóm chia mã nguồn thành các phần theo nhiệm vụ để dễ theo dõi và bảo trì. Controller nhận request từ giao diện, kiểm tra dữ liệu gửi lên và chuyển yêu cầu đến service. Service xử lý các quy tắc nghiệp vụ và làm việc với repository để đọc, ghi dữ liệu. Repository sử dụng Spring Data JPA. Entity tương ứng với các đối tượng dữ liệu trong cơ sở dữ liệu, còn DTO dùng để nhận dữ liệu từ form hoặc chuyển dữ liệu giữa các lớp. Các trang Thymeleaf hiển thị dữ liệu và cung cấp form để người dùng thao tác. Những việc quan trọng như tính tiền, kiểm tra quyền và xác nhận giao dịch đều được xử lý ở phía máy chủ.

: Ánh xạ giữa thiết kế và mã nguồn {#tbl:ch7-anh-xa-giua-thiet-ke-va-ma-nguon}

| Thành phần thiết kế | Thư mục hoặc gói trong mã nguồn | Nội dung chính | Use case |
|---|---|---|---|
| Xác thực và phân quyền | `controller/AuthController.java`, `config/SecurityConfig.java`, `security/`, `templates/auth/` | Đăng nhập, đổi mật khẩu, phiên đăng nhập, CSRF, RBAC và trang 403 | Đăng nhập và quản lý quyền, `US-SEC-01`, `US-SEC-02` |
| Bố cục giao diện | `templates/fragments/layout.html`, `templates/fragments/flash-messages.html`, `static/css/app.css`, `static/js/app.js` | Thanh điều hướng, thanh đầu trang, thông báo và hành vi dùng chung | NFR-04 và các màn hình nghiệp vụ |
| Quản lý tài khoản | `controller/AdminController.java`, `service/UserService.java`, `templates/admin/users.html`, `templates/admin/user-form.html` | Danh sách, tạo, sửa, kích hoạt, vô hiệu hóa và đặt lại mật khẩu | Quản lý tài khoản BQT, `US-SEC-01` |
| Quản lý căn hộ và chủ hộ | `controller/ApartmentController.java`, `controller/HouseholdHeadController.java`, `service/ApartmentService.java`, `service/HouseholdHeadService.java` | Căn hộ, hồ sơ chủ hộ và lịch sử thay đổi chủ hộ | Quản lý căn hộ và hộ gia đình, `US-001` |
| Quản lý cư dân | `controller/ResidentController.java`, `service/ResidentService.java`, `service/ResidentDocumentService.java`, `templates/admin/residents.html`, `templates/admin/resident-form.html` | Hồ sơ, trạng thái cư trú, bộ lọc, tài liệu và xuất báo cáo cư dân | Quản lý cư dân, `US-002`, `US-003`, `US-004` |
| Cấu hình khoản thu | `controller/FeeTypeController.java`, `service/FeeTypeService.java`, `templates/admin/fees.html`, `templates/admin/fee-form.html` | Danh sách, form và trạng thái khoản phí bắt buộc | Tạo và quản lý biểu phí, `US-005` |
| Tính phí và hóa đơn | `controller/BillingController.java`, `service/BillingService.java`, `templates/admin/invoices.html` | Tạo hóa đơn theo kỳ và hiển thị chi tiết hóa đơn | Tính phí tự động hàng tháng, `US-006` |
| Thu phí tại quầy | `controller/CashierController.java`, `service/PaymentService.java`, `service/ReceiptPdfService.java`, `templates/cashier/payment.html` | Tra cứu hóa đơn, ghi nhận thanh toán, kiểm tra phiên bản và tạo phiếu thu PDF | Thu tiền và in phiếu thu, `US-007` |
| Quỹ tự nguyện | `controller/FundController.java`, `service/CampaignFundService.java`, `service/FundContributionService.java`, `templates/admin/funds.html`, `templates/cashier/fund-contribution.html` | Đợt vận động, ghi nhận đóng góp và phiếu xác nhận riêng | Quản lý và ghi nhận quỹ, `US-008`, `US-009` |
| Báo cáo tài chính | `controller/ReportController.java`, `service/FinancialReportService.java`, `templates/admin/debt-report.html`, `templates/admin/fund-report.html` | Báo cáo công nợ, báo cáo quỹ, bộ lọc, xuất Excel/PDF và chế độ công khai | Báo cáo quỹ, công khai quỹ và công nợ, `US-010`, `US-011` |
| Kiểm thử | `src/test/java/com/bluemoon/bfms/service/`, `src/test/java/com/bluemoon/bfms/controller/`, `src/test/resources/` | Unit test, MockMvc, kiểm thử H2 và kiểm thử PostgreSQL tùy chọn | Kiểm chứng các use case và yêu cầu an toàn |

### Nguyên tắc phối hợp giữa các lớp

Khi người dùng gửi yêu cầu, Controller nhận dữ liệu, kiểm tra lỗi thông qua DTO và BindingResult, sau đó chuẩn bị dữ liệu để trả về trang hoặc chuyển hướng sang trang khác. Các quy tắc nghiệp vụ như tính toán tiền, kiểm tra trạng thái và quyền thao tác được đặt trong service. Service gọi repository để làm việc với cơ sở dữ liệu. Entity và các quan hệ JPA được dùng để biểu diễn dữ liệu cùng các liên kết giữa những bảng.

Ví dụ với chức năng thu phí, người dùng nhập thông tin tại màn hình thu phí và gửi form lên controller. Controller chuyển yêu cầu cho `PaymentService`. Tại đây, hệ thống kiểm tra hóa đơn đã được thanh toán hay chưa và đối chiếu `expectedVersion` trước khi cập nhật. Nếu hợp lệ, hệ thống cập nhật hóa đơn, tạo phiếu thu và ghi audit log trong cùng transaction. Trường `@Version` giúp phát hiện trường hợp hai yêu cầu cùng thao tác trên một phiên bản hóa đơn cũ.

### Quy ước xây dựng giao diện

Các màn hình sử dụng chung layout, css và JavaScript để giao diện thống nhất hơn. Các đường dẫn được đặt theo nhóm chức năng, ví dụ `/admin/fees`, `/admin/invoices`, `/cashier/payments` và `/admin/reports`. Dữ liệu trên form được ánh xạ với DTO. Nếu nhập sai, thông báo lỗi sẽ hiển thị trường tương ứng. Những thao tác làm thay đổi dữ liệu đều có CSRF token và được giới hạn theo quyền của từng vai trò.

Giao diện không tự quyết định kết quả của các phép tính tài chính. Các giá trị diện tích và tiền được gửi lên server và xử lý bằng `BigDecimal`. Sau khi service kiểm tra và tính toán, kết quả mới được trả về để hiển thị. Cách làm này giúp dữ liệu trên giao diện thống nhất với dữ liệu được lưu trong hệ thống.
