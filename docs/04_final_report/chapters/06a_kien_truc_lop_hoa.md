<!--
Người viết: Phạm Thái Hoà | Rà soát: Nguyễn Xuân Sơn | Hạn: 23/12 17:00 | Đầu vào: C5 | Đầu ra: Ch6.1–6.3
Nguồn tái sử dụng trong repo:
  - docs/02_design_and_architecture/architecture.md
  - docs/02_design_and_architecture/DE_BAI_GOC.md
  - Mô hình phân tích Chương 5 và bàn giao C5
  - docs/sprints/sprint-1/DATA_NAMING_CONVENTIONS.md
  - src/main/java/com/bluemoon/bfms/
Hướng dẫn của template:
  - Dung lượng gợi ý: 10-14 trang. Nêu lý do của từng quyết định. Tên thành phần, lớp, bảng phải tìm được trong mã nguồn ở phiên bản nộp.
Trạng thái: Chờ rà soát
-->

# THIẾT KẾ PHẦN MỀM {#sec:ch6}

## Lựa chọn công nghệ và kiến trúc

### So sánh và lựa chọn

Đề bài gốc đề xuất ứng dụng Java Desktop dùng MySQL tập trung và cho phép nhóm chọn kiến trúc khác. Bảng \ref{tbl:ch6-so-sanh-phuong-an-cong-nghe-va-kien-truc} đối chiếu phương án đề bài với phương án Web nhóm chọn theo tài liệu kiến trúc.

: So sánh phương án công nghệ và kiến trúc {#tbl:ch6-so-sanh-phuong-an-cong-nghe-va-kien-truc}

| Tiêu chí | Căn cứ | Java Desktop và MySQL | Spring MVC, Thymeleaf và PostgreSQL |
|---|---|---|---|
| Cài đặt và cập nhật | Nhiều vị trí làm việc trong Ban Quản trị | Cần phân phối và cập nhật ứng dụng trên các máy trạm. | Máy trạm dùng trình duyệt. Nhóm cập nhật ứng dụng tại máy chủ. |
| Phân quyền và dữ liệu riêng tư | NFR-02 | Ứng dụng desktop cần thiết kế thêm lớp kiểm soát truy cập tập trung. | Spring Security kiểm tra phiên và vai trò ở máy chủ. Service kiểm tra quyền theo nghiệp vụ. |
| Giao dịch và ràng buộc | NFR-03 | MySQL hỗ trợ giao dịch và các ràng buộc quan hệ phù hợp với thiết kế. | PostgreSQL thực thi các ràng buộc đã thiết kế trong lược đồ. JPA hỗ trợ ánh xạ và khóa lạc quan. |
| Phụ thuộc vận hành | NFR-05 | Cần duy trì tương thích và phiên bản ứng dụng giữa các máy trạm. | Cần duy trì máy chủ ứng dụng và kết nối mạng. Gián đoạn máy chủ ảnh hưởng đến các quầy đang sử dụng. |
| Tương tác giao diện | NFR-04 | Có thể xử lý nhiều thao tác ngay ở máy trạm. | Giao diện kết xuất phía máy chủ đơn giản hóa việc triển khai. Nhiều thao tác cần gửi yêu cầu và nhận trang mới. |

Nhóm chọn Java 25 và Spring Boot 3.5.16 để xây dựng ứng dụng Web tập trung. Spring MVC tiếp nhận yêu cầu HTTP, Thymeleaf kết xuất biểu mẫu và danh sách, còn Spring Data JPA và Hibernate ánh xạ lớp nghiệp vụ sang PostgreSQL. Cách tổ chức này phù hợp với phạm vi các tác vụ quản trị và thu phí tại quầy. Nhóm cần duy trì kết nối giữa trình duyệt, máy chủ ứng dụng và cơ sở dữ liệu để các tác vụ hoạt động ổn định.

### Kiến trúc tổng thể

BlueMoon BFMS có ba phần trong mô hình triển khai: trình duyệt, ứng dụng và cơ sở dữ liệu. Bên trong ứng dụng, Spring Security lọc yêu cầu trước khi chuyển vào Spring MVC. Controller và Thymeleaf phụ trách giao tiếp với người dùng. Service xử lý quy tắc nghiệp vụ và giao dịch. Repository đọc và ghi dữ liệu qua JPA. Hình \ref{fig:ch6-bieu-do-thanh-phan} mô tả các thành phần trong kiến trúc.

![Biểu đồ thành phần BlueMoon BFMS](../figures/ch06/thanh_phan_bfms.png){#fig:ch6-bieu-do-thanh-phan width=64%}

Hình \ref{fig:ch6-bieu-do-goi} lược tả các quan hệ phụ thuộc chính giữa các gói. Mũi tên chỉ từ gói sử dụng sang gói được sử dụng. Các lớp truyền dữ liệu giúp biểu mẫu và dữ liệu hiển thị có cấu trúc riêng. Cấu hình khởi tạo và các phụ thuộc kỹ thuật phụ được lược khỏi hình.

![Biểu đồ gói BlueMoon BFMS](../figures/ch06/goi_bfms.png){#fig:ch6-bieu-do-goi width=82%}

: Trách nhiệm và phụ thuộc chính giữa các gói {#tbl:ch6-trach-nhiem-goi}

| Tầng hoặc gói | Trách nhiệm | Phụ thuộc chính |
|---|---|---|
| Cấu hình và bảo mật | Lắp ghép các thành phần, xác thực phiên và áp dụng phân quyền của yêu cầu HTTP. | Spring Security và dịch vụ xác thực. |
| Controller và giao diện | Nhận yêu cầu, kiểm tra biểu mẫu, chuyển dữ liệu sang Service và trả trang hoặc tệp. | Service, biểu mẫu và thông tin người dùng đã xác thực. |
| Service | Kiểm tra điều kiện nghiệp vụ, tính phí, ghi nhận khoản thu và xác định ranh giới giao dịch. | Repository, lớp nghiệp vụ và đối tượng truyền dữ liệu. |
| Repository | Mô tả thao tác đọc, ghi và truy vấn. | JPA và lớp ánh xạ dữ liệu. |
| Lớp nghiệp vụ và đối tượng truyền dữ liệu | Biểu diễn dữ liệu lưu trữ, giá trị miền, thông tin nhập và kết quả hiển thị. | Kiểu dữ liệu Java và các thư viện ánh xạ hoặc kiểm tra đầu vào tương ứng. |

## Mẫu thiết kế

Bảng \ref{tbl:ch6-mau-thiet-ke-trong-du-an} phân biệt các mẫu được dùng qua Spring với mẫu nhóm áp dụng trực tiếp trong mã dự án.

: Mẫu thiết kế trong dự án {#tbl:ch6-mau-thiet-ke-trong-du-an}

| Mẫu thiết kế | Áp dụng | Vị trí trong mã nguồn | Vấn đề được giải quyết hoặc lý do không áp dụng |
|---|---|---|---|
| Singleton | Có, phạm vi bean mặc định của Spring | `BillingService` | Spring dùng một thể hiện cho mỗi định nghĩa bean trong một container. Vòng đời đối tượng do Spring quản lý. |
| MVC | Có, qua Spring MVC và Thymeleaf | `BillingController` và giao diện hóa đơn | Controller nhận kỳ thu và đưa kết quả vào `Model`. Thymeleaf hiển thị trang. Service xử lý nghiệp vụ. |
| Repository | Có, qua Spring Data JPA | `InvoiceRepository`, `FundContributionRepository` | Tách truy vấn và lưu trữ khỏi lớp xử lý nghiệp vụ. |
| Strategy | Không ở tầng nghiệp vụ | — | Quy tắc đơn giá được kiểm tra theo điều kiện trong `FeeTypeService`. Luồng hiện tại chưa cần các thuật toán có thể thay thế qua một giao diện chung. |
| Observer | Không ở tầng nghiệp vụ | — | Các bước ghi dữ liệu và nhật ký do Service gọi trực tiếp trong giao dịch. Luồng hiện tại chưa cần cơ chế đăng ký nhận sự kiện. |
| Adapter | Có, nhóm triển khai | `SecurityConfig.authenticationProvider`, `AuthService.authenticate` | Chuyển đổi giữa giao diện xác thực của Spring Security và dịch vụ xác thực của dự án. |

### Mẫu Adapter trong xác thực

Spring Security nhận yêu cầu đăng nhập theo giao diện `AuthenticationProvider`, còn `AuthService` xử lý bằng tên đăng nhập, mật khẩu và địa chỉ IP rồi trả trạng thái xác thực của dự án. Nhóm cài đặt một provider để gọi `AuthService.authenticate`, chuyển kết quả thành đối tượng xác thực hoặc báo lỗi tương ứng cho Spring Security.

Cách làm này giữ bộ đếm đăng nhập sai và quy tắc khóa tài khoản trong một dịch vụ có thể kiểm thử riêng. Chi phí là phải duy trì phần chuyển đổi khi kiểu kết quả hoặc cấu hình bảo mật thay đổi. Ca kiểm thử ở lớp tích hợp cần kiểm tra trạng thái trả về từ Service được ánh xạ đúng sang kết quả đăng nhập trên Web.

## Thiết kế lớp chi tiết

### Từ lớp phân tích đến lớp thiết kế

Bảng \ref{tbl:ch6-anh-xa-lop-phan-tich} ánh xạ các vai trò lớp trong luồng phân tích sang lớp thiết kế. Một lớp điều khiển ở mức phân tích có thể tương ứng với Controller và nhiều Service. Các tên lớp dưới đây đã được đối chiếu với mã nguồn hiện có. Tên vai trò lớp phân tích sẽ được đồng bộ khi bảng lớp chung của Chương 5 được chốt.

: Ánh xạ vai trò lớp phân tích sang lớp thiết kế {#tbl:ch6-anh-xa-lop-phan-tich}

| Lớp phân tích | Lớp thiết kế | Ghi chú |
|---|---|---|
| Biên quản lý tài khoản và xác thực | `AdminController`, `AuthController` | Nhận yêu cầu từ giao diện tài khoản và giao diện đổi mật khẩu. |
| Điều khiển tài khoản và xác thực | `UserService`, `AuthService` | Tách tác vụ quản trị tài khoản khỏi xác thực cá nhân. US-SEC-01 và US-SEC-02. |
| Tài khoản và hồ sơ cá nhân | `User`, `Person` | Tài khoản liên kết với hồ sơ qua khóa ngoại duy nhất. |
| Biên xuất báo cáo cư dân | `ResidentController` | Nhận bộ lọc và trả tệp tải về. |
| Điều khiển xuất báo cáo cư dân | `ResidentReportService` | Tạo Excel hoặc PDF từ dữ liệu cư dân đã lọc. US-004. |
| Hồ sơ cư dân | `Resident`, `Person` | `ResidentSummaryView` mang dữ liệu đọc phục vụ báo cáo. |
| Biên cấu hình biểu phí và lập kỳ thu | `FeeTypeController`, `BillingController` | Nhận biểu mẫu cấu hình và yêu cầu lập kỳ. |
| Điều khiển biểu phí và lập hóa đơn | `FeeTypeService`, `BillingService` | Kiểm tra biên đơn giá và lập bảng kê phí bắt buộc. US-005 và US-006. |
| Biểu phí, căn hộ và hóa đơn | `FeeType`, `Apartment`, `Invoice`, `InvoiceItem` | Chi tiết hóa đơn lưu đơn giá đã áp dụng. |
| Biên quản lý quỹ và thu quỹ | `FundController` | Nhận biểu mẫu đợt vận động và khoản đóng góp. |
| Điều khiển đợt vận động và ghi nhận đóng góp | `CampaignFundService`, `FundContributionService`, `ReceiptPdfService` | Tách quản lý đợt, ghi khoản đóng và kết xuất chứng từ. US-008 và US-009. |
| Đợt vận động, khoản đóng góp và chứng từ | `CampaignFund`, `FundContribution`, `Receipt` | Khoản tự nguyện lưu riêng với hóa đơn bắt buộc. |

### Tài khoản và xác thực

Hình \ref{fig:ch6-lop-tai-khoan} thể hiện `AdminController` gọi `UserService` để quản trị tài khoản. Khi người dùng đăng nhập, provider của Spring Security gọi `AuthService`. Khi người dùng đổi mật khẩu, `AuthController` gọi cùng dịch vụ qua thao tác đổi mật khẩu. Đặt quy tắc khóa tài khoản ở `AuthService` giúp áp dụng nhất quán mỗi khi xác thực. Một `User` liên kết với một `Person` qua khóa ngoại duy nhất để thông tin hồ sơ có một nguồn quản lý.

![Biểu đồ lớp thiết kế tài khoản và xác thực](../figures/ch06/lop_tai_khoan.png){#fig:ch6-lop-tai-khoan width=88%}

: Thẻ CRC của lớp UserService {#tbl:ch6-crc-user}

| Trách nhiệm | Lớp cộng tác |
|---|---|
| Tạo, cập nhật tài khoản và kiểm tra trùng thông tin định danh. | `UserRepository`, `PersonRepository` |
| Băm mật khẩu khởi tạo hoặc cấp lại. | `PasswordEncoder`, `UserRepository` |
| Đổi trạng thái tài khoản và ghi vết thao tác quản trị. | `UserRepository`, `AuditLogRepository` |

: Thẻ CRC của lớp AuthService {#tbl:ch6-crc-auth}

| Trách nhiệm | Lớp cộng tác |
|---|---|
| Đối chiếu thông tin đăng nhập và trạng thái hoạt động của tài khoản. | `UserRepository`, `PasswordEncoder` |
| Theo dõi lần sai, khóa tạm thời và đặt lại bộ đếm. | `User`, `Clock`, `UserRepository` |
| Đổi mật khẩu cá nhân và ghi nhật ký xác thực. | `PasswordEncoder`, `AuditLogRepository` |

### Xuất báo cáo cư dân

Dịch vụ xuất báo cáo dùng chung nguồn dữ liệu đã lọc từ dịch vụ cư dân. Dịch vụ xuất chịu trách nhiệm định dạng tệp, giúp kết quả Excel và PDF bám theo cùng tiêu chí lọc.

: Thẻ CRC của lớp ResidentReportService {#tbl:ch6-crc-resident}

| Trách nhiệm | Lớp cộng tác |
|---|---|
| Lấy danh sách cư dân phù hợp với bộ lọc báo cáo. | `ResidentService`, `ResidentFilterForm` |
| Kết xuất dữ liệu đã lọc thành Excel hoặc PDF. | `ResidentSummaryView`, Apache POI, OpenPDF |

### Biểu phí và lập hóa đơn

`FeeTypeService` kiểm tra giới hạn đơn giá. `BillingService` dùng diện tích thông thủy hợp lệ và đơn giá áp dụng để tạo các chi tiết hóa đơn, sau đó ghi cả hóa đơn và chi tiết trong một giao dịch. Phép nhân và tổng tiền dùng `BigDecimal`. Hóa đơn lưu diện tích tại thời điểm lập và chi tiết lưu đơn giá đã áp dụng để số liệu lịch sử giữ nguyên khi biểu phí thay đổi. Hình \ref{fig:ch6-lop-hoa-don} tập trung vào đường ghi hóa đơn và các liên kết dữ liệu chính.

![Biểu đồ lớp thiết kế lập hóa đơn](../figures/ch06/lop_hoa_don.png){#fig:ch6-lop-hoa-don width=78%}

Khóa ngoại từ `InvoiceItem` đến `Invoice` xác định chi tiết thuộc hóa đơn nào. Ràng buộc duy nhất theo căn và kỳ ngăn tạo hai hóa đơn bắt buộc cho cùng căn trong cùng kỳ. Trường `version` trên `Invoice` hỗ trợ khóa lạc quan khi ghi nhận thanh toán. Nếu giao dịch khác đã đổi phiên bản bản ghi, thao tác cập nhật cũ bị từ chối.

: Thẻ CRC của lớp FeeTypeService {#tbl:ch6-crc-fee}

| Trách nhiệm | Lớp cộng tác |
|---|---|
| Kiểm tra đơn giá theo loại phí và lưu biểu phí. | `FeeTypeForm`, `FeeType`, `FeeTypeRepository` |
| Ghi tài khoản thực hiện và thời điểm thay đổi biểu phí. | `UserRepository`, `AuditLogRepository` |

: Thẻ CRC của lớp BillingService {#tbl:ch6-the-crc-dich-vu-tai-chinh}

| Trách nhiệm | Lớp cộng tác |
|---|---|
| Lấy diện tích thông thủy và đơn giá để tính các khoản phí. | `ApartmentRepository`, `FeeTypeRepository` |
| Đối chiếu hóa đơn đã lập theo căn và kỳ. | `InvoiceRepository` |
| Lưu hóa đơn, chi tiết và dấu vết lập kỳ trong một giao dịch. | `InvoiceRepository`, `InvoiceItemRepository`, `AuditLogRepository` |

### Đợt vận động và đóng góp tự nguyện

Hình \ref{fig:ch6-lop-quy-tu-nguyen} mô tả các lớp quản lý đợt vận động, ghi nhận đóng góp và tạo phiếu xác nhận. Hình lược các Repository để làm rõ đường gọi từ Controller và quan hệ giữa đợt, khoản đóng góp và chứng từ. `CampaignFundService` kiểm tra khoảng ngày và trạng thái đợt. `FundContributionService` nhận số tiền từ 0 VNĐ và lưu khoản đóng góp theo đợt. `ReceiptPdfService` kết xuất chứng từ thành PDF.

![Biểu đồ lớp thiết kế quỹ tự nguyện](../figures/ch06/lop_quy_tu_nguyen.png){#fig:ch6-lop-quy-tu-nguyen width=88%}

Khoản tự nguyện được lưu trong thực thể riêng và giữ nguyên công nợ phí bắt buộc. Với chứng từ, lớp `Receipt` có hai liên kết tùy chọn, đến hóa đơn hoặc đến khoản đóng góp. Ràng buộc loại trừ tại cơ sở dữ liệu buộc mỗi chứng từ có đúng một nguồn phù hợp với loại phiếu. Thiết kế lược đồ và khóa ngoại được trình bày tại mục Thiết kế cơ sở dữ liệu.

: Thẻ CRC của lớp CampaignFundService {#tbl:ch6-crc-campaign}

| Trách nhiệm | Lớp cộng tác |
|---|---|
| Kiểm tra quyền quản lý đợt vận động. | `ApartmentAccessService`, `UserRepository` |
| Kiểm tra biểu mẫu và khoảng ngày, lưu hoặc chuyển trạng thái đợt. | `Validator`, `CampaignFundForm`, `CampaignFundRepository` |
| Ghi vết thao tác quản lý đợt. | `AuditLogRepository` |

: Thẻ CRC của lớp FundContributionService {#tbl:ch6-crc-fund}

| Trách nhiệm | Lớp cộng tác |
|---|---|
| Kiểm tra quyền thu, căn hộ và đợt đang mở. | `PaymentService`, `ApartmentRepository`, `CampaignFundRepository` |
| Kiểm tra mức đóng và lưu khoản tự nguyện riêng. | `Validator`, `FundContributionForm`, `FundContributionRepository` |
| Tạo phiếu xác nhận tự nguyện và ghi nhật ký trong giao dịch ghi nhận. | `Receipt`, `ReceiptRepository`, `AuditLogRepository` |

: Thẻ CRC của lớp ReceiptPdfService {#tbl:ch6-crc-receipt}

| Trách nhiệm | Lớp cộng tác |
|---|---|
| Kiểm tra quyền tại quầy và tra cứu chứng từ cần xuất. | `PaymentService`, `ReceiptRepository` |
| Lấy thông tin chi tiết cho phiếu thu bắt buộc. | `InvoiceItemRepository`, `HouseholdRepository` |
| Trình bày phiếu thu bắt buộc hoặc phiếu xác nhận tự nguyện thành PDF. | `Receipt`, OpenPDF |
