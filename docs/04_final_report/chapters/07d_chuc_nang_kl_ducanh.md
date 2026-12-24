<!--
Người viết: Nghiêm Đức Anh | Rà soát: Phạm Thái Hoà | Hạn: 24/12 18:00 | Đầu vào: C2, Ch7.2a/b | Đầu ra: Ch7.2, Ch7.3–7.5
Nguồn tái sử dụng trong repo:
  - pom.xml
  - src/
  - docs/03_operations_and_guides/local-development.md
  - docs/sprints/sprint-2-3-4/UAT_REPORT_SPRINT_3.md
Hướng dẫn của template:
  - Bảng tổng hợp liệt kê mọi chức năng đã chạy được. Trình bày chi tiết các chức năng chính.
  - Ảnh chụp có dữ liệu giả lập được trình bày trong Chương 9 cùng kịch bản demo.
  - Nêu cách đếm và đếm tại cùng một phiên bản. Số liệu cho biết quy mô sản phẩm, không dùng để so sánh đóng góp.
  - Ghi theo module, tách phần xử lý và giao diện nếu do hai người làm. Không tính tỷ lệ phần trăm mã do AI viết.
-->

: Quy ước triển khai và kiểm chứng {#tbl:ch7-quy-uoc-trien-khai}

| Nội dung | Quy ước của nhóm | Cách bảo đảm thực hiện |
|---|---|---|
| Phân lớp | Controller tiếp nhận request, service xử lý nghiệp vụ và repository làm việc với dữ liệu | Kiểm tra cấu trúc package và review chéo trước khi hợp nhất mã nguồn |
| Dữ liệu tài chính | Tiền và diện tích sử dụng `BigDecimal`, cơ sở dữ liệu lưu bằng kiểu `DECIMAL(12,2)` | Đối chiếu DTO, entity, schema và các test tính phí |
| An toàn thanh toán | Thanh toán được xử lý trong transaction, hóa đơn sử dụng `@Version` để kiểm soát cập nhật đồng thời | Kiểm tra `PaymentService`, `CashierController`, test service, controller và kiểm thử PostgreSQL |
| Tách quỹ | Đóng góp tự nguyện có receipt riêng, không gộp vào hóa đơn phí bắt buộc | Kiểm tra `FundContributionService`, `ReceiptType`, các test về tính độc lập của quỹ và kết quả UAT |
| Giao diện | Các trang sử dụng layout Thymeleaf chung, nhãn tiếng Việt và thông báo lỗi ngay tại form | Kiểm tra template, CSS, JavaScript dùng chung và chạy thử trên trình duyệt |
| Truy vết | Chức năng được liên kết với `US`, `NFR` và mã nhật ký AI | Đối chiếu ma trận truy vết, backlog và bảng đóng góp trong Chương 7 |

## Các chức năng đã xây dựng

Bảng dưới đây liệt kê các chức năng đã được triển khai, kèm theo màn hình sử dụng và vị trí mã nguồn chính. Với những chức năng có cả phần giao diện và xử lý phía máy chủ, nhóm ghi nhận người phụ trách ở từng phần. Danh sách này nhằm mô tả phạm vi sản phẩm, không dùng để đánh giá mức đóng góp của từng thành viên.

: Danh mục chức năng đã xây dựng {#tbl:ch7-danh-muc-chuc-nang}

| Use case | Màn hình hoặc điểm truy cập | Người phụ trách | Vị trí mã nguồn chính |
|---|---|---|---|
| Đăng nhập và phân quyền | `/login`, trang 403, trang chủ theo vai trò | Hoà và Đức Anh | `AuthController`, `SecurityConfig`, template auth và error |
| Quản lý tài khoản BQT | Danh sách, form tài khoản, đổi mật khẩu | Hoà và Đức Anh | `AdminController`, `UserService`, template admin |
| Quản lý căn hộ | Danh sách, tạo mới, chỉnh sửa | Sơn và Đức Anh | `ApartmentController`, `ApartmentService`, template apartment |
| Quản lý chủ hộ và lịch sử | Hồ sơ chủ hộ và lịch sử thay đổi | Sơn và Đức Anh | `HouseholdHeadController`, `HouseholdHeadService` |
| Quản lý cư dân | Danh sách, lọc, form, tài liệu, xuất báo cáo | Sơn và Đức Anh | `ResidentController`, `ResidentService`, template resident |
| Cấu hình khoản thu | Danh sách, form, bật hoặc tắt khoản thu | Hoà và Đức Anh | `FeeTypeController`, `FeeTypeService`, template fee |
| Tính phí tháng | Tạo bảng kê và xem hóa đơn theo kỳ | Hòa và Đức Anh | `BillingController`, `BillingService`, template invoice |
| Thu phí tại quầy | Tra cứu nợ, gạch nợ, phiếu thu PDF | Sơn và Đức Anh | `CashierController`, `PaymentService`, `ReceiptPdfService` |
| Quản lý quỹ tự nguyện | Đợt vận động, đóng góp tại quầy, receipt riêng | Hòa và Đức Anh | `FundController`, `CampaignFundService`, `FundContributionService` |
| Báo cáo công nợ và quỹ | Lọc, xem, xuất Excel/PDF và chế độ công khai | Sơn và Đức Anh | `ReportController`, `FinancialReportService`, template report |

### Cấu hình khoản thu bắt buộc

Ở phần cấu hình khoản thu, người dùng có thể xem danh sách, thêm khoản thu mới hoặc chỉnh sửa thông tin đã có. Form gồm các trường mã, tên, loại khoản thu, đơn giá, đơn vị tính và trạng thái áp dụng.

Khi lưu dữ liệu, phía máy chủ kiểm tra đơn giá có nằm trong giới hạn của từng loại phí hay không. Hệ thống cũng từ chối mã đã tồn tại và không cho thay đổi mã khi chỉnh sửa khoản thu. Các thay đổi được ghi lại trong audit log để phục vụ việc theo dõi.

Nhóm bố trí khoản phí bắt buộc riêng với phần quỹ tự nguyện. Nhờ vậy, người dùng có thể phân biệt khoản tiền cần đóng theo quy định với những khoản đóng góp không bắt buộc.

Trong đợt UAT Sprint 3, nhóm đã thử tạo khoản thu mới, nhập mã bị trùng, nhập đơn giá ngoài giới hạn của phí dịch vụ và phí quản lý, cập nhật đơn giá và thay đổi trạng thái khoản thu. Cả 4/4 kịch bản kiểm thử biểu phí đều đạt yêu cầu, tương ứng 100% pass trong phiên UAT ngày 22/12/2026.

### Tính phí tháng và quản lý hóa đơn

Tại màn hình hóa đơn, người dùng chọn kỳ thu rồi thực hiện lập bảng kê. Sau đó, `BillingService` lấy danh sách căn hộ hợp lệ, đọc diện tích sử dụng và đơn giá đang áp dụng để tính số tiền cần thu bằng `BigDecimal`.

Để tránh tạo nhiều hóa đơn cho cùng một căn hộ trong một kỳ, nhóm sử dụng ràng buộc duy nhất trong cơ sở dữ liệu và kiểm tra các hóa đơn đã tồn tại trước khi tạo mới. Vì vậy, khi người dùng chạy lại việc lập bảng kê, những hóa đơn đã có sẽ được bỏ qua. Số tiền của hóa đơn cũng được lưu tại thời điểm lập. Nếu đơn giá thay đổi ở kỳ tiếp theo thì số tiền của hóa đơn cũ không bị thay đổi theo.

Trong UAT Sprint 3, nhóm đã tra cứu kỳ `11/2026` và lập bảng kê cho kỳ `12/2026`. Việc tính phí được kiểm tra trên bảy căn hộ mẫu. Nhóm cũng chạy lại cùng một kỳ để kiểm tra hóa đơn trùng và thử nhập dữ liệu kỳ không hợp lệ. Kết quả, cả nhóm tính phí và nhóm lập bảng kê đều đạt 4/4 kịch bản.

### Thu phí tại quầy và kiểm soát thanh toán trùng

Nhân viên thu ngân có thể tìm căn hộ, xem các hóa đơn chưa thanh toán rồi chọn hóa đơn cần thu. Sau đó, nhân viên nhập thông tin người nộp, chọn phương thức thanh toán và xác nhận gạch nợ. Khi thanh toán thành công, `PaymentService` cập nhật trạng thái hóa đơn, tạo receipt loại `MANDATORY_FEE` và ghi audit log trong cùng một transaction. Phiếu thu PDF được tạo từ receipt này.

Một vấn đề cần xử lý ở chức năng thu phí là trường hợp hai request cùng thanh toán một hóa đơn. Để tránh việc này, form gửi kèm trường `expectedVersion` đến service. Request đầu tiên cập nhật thành công sẽ làm tăng phiên bản của hóa đơn. Nếu request tiếp theo vẫn gửi phiên bản cũ, hệ thống từ chối cập nhật và trả về lỗi `409 Conflict`. Cơ chế này giúp ngăn một hóa đơn tạo ra nhiều receipt do các request sử dụng dữ liệu cũ. Khi gặp lỗi, giao diện cần thông báo cho nhân viên và yêu cầu tải lại dữ liệu trước khi tiếp tục.

Trong UAT, nhóm đã kiểm tra việc tra cứu công nợ, thanh toán bằng tiền mặt, thanh toán bằng chuyển khoản, gửi lại request với phiên bản cũ và tải phiếu thu PDF. Cả 4/4 kịch bản của nhóm quầy thu ngân đều đạt yêu cầu.

Ba vấn đề Minor được ghi nhận trong UAT Sprint 3 đã được xử lý. `BUG-S3-01` đã sửa cách hiển thị thời gian theo múi giờ GMT+7 trong PR `#187`. `BUG-S3-02` đã sửa phản hồi lỗi `409` cho request HTML thành redirect kèm thông báo flash tiếng Việt, đồng thời vẫn giữ phản hồi JSON cho request API trong PR `#191`. `BUG-S3-03` đã sửa định dạng số tiền và bổ sung ô chữ ký Người nộp tiền, Thủ quỹ trong phiếu thu PDF. Báo cáo `FINAL_UAT_REPORT.md` xác nhận cả ba lỗi đóng sạch với trạng thái **Verified Pass**.

### Quản lý quỹ tự nguyện và chế độ công khai

Phần quản lý quỹ gồm các chức năng tạo đợt vận động, chỉnh sửa thông tin, thay đổi trạng thái và ghi nhận đóng góp tại quầy. Sau khi ghi nhận khoản đóng góp, người dùng có thể tải phiếu xác nhận.

Khác với phí bắt buộc, các khoản đóng góp tự nguyện được lưu qua một luồng xử lý riêng và tạo receipt loại `VOLUNTARY_FUND`. Khoản tiền này không được cộng vào công nợ trên hóa đơn phí bắt buộc. Việc tách riêng giúp tránh nhầm lẫn giữa tiền phí phải thu và tiền đóng góp vào quỹ.

Ở phần báo cáo quỹ, người dùng có thể lọc theo đợt vận động, căn hộ và khoảng thời gian. Khi sử dụng chế độ công khai, các thông tin định danh nhạy cảm sẽ được ẩn trước khi dữ liệu được hiển thị hoặc xuất ra tệp. Việc ẩn thông tin chỉ áp dụng cho dữ liệu công khai, không làm thay đổi bản ghi gốc dùng trong quản trị nội bộ.

### Quản lý cư dân và báo cáo

Phần quản lý cư dân có các chức năng tìm kiếm và lọc theo căn hộ, tầng, trạng thái hoặc từ khóa. Khi thêm hoặc chỉnh sửa hồ sơ, người dùng có thể nhập thông tin cư dân, trạng thái cư trú, khoảng ngày và tài liệu đính kèm. Nếu chọn Tạm trú hoặc Tạm vắng, form sẽ hiển thị thêm hai trường ngày bắt đầu và ngày kết thúc.

Với chức năng xuất báo cáo, nhóm tách phần xử lý sang service riêng để tạo tệp Excel hoặc PDF. Template chỉ dùng để hiển thị dữ liệu, không trực tiếp xử lý việc tạo tệp.

Báo cáo công nợ hiển thị các hóa đơn chưa thanh toán theo điều kiện lọc. Báo cáo quỹ tổng hợp thông tin về các đợt vận động và danh sách đóng góp. Mỗi loại báo cáo có chức năng xuất dữ liệu riêng. Việc xem và xuất báo cáo vẫn tuân theo quyền truy cập đã thiết lập trong lớp bảo mật.

## Tổng hợp khối lượng kỹ thuật

Nhóm thống kê số lượng tệp trên cùng một phiên bản mã nguồn bằng cách đếm theo thư mục và phần mở rộng của từng loại tệp. Kết quả được trình bày trong bảng dưới đây để cho thấy quy mô phần mã nguồn và kiểm thử của sản phẩm. Các số liệu này không dùng để so sánh đóng góp giữa các thành viên.

: Khối lượng kỹ thuật {#tbl:ch7-khoi-luong-ky-thuat}

| Hạng mục | Số lượng | Cách đếm | Ghi chú |
|---|---:|---|---|
| Controller Java | 12 | Đếm tệp `*.java` trong package controller | Bao gồm route web và model advice |
| Service Java | 17 | Đếm tệp `*.java` trong package service | Chứa quy tắc nghiệp vụ và tính toán |
| Repository Java | 17 | Đếm tệp `*.java` trong package repository | Bao gồm truy cập dữ liệu và lock hỗ trợ |
| Model Java | 29 | Đếm tệp `*.java` trong package model | Entity và enum miền |
| DTO Java | 29 | Đếm tệp `*.java` trong package dto | Form và view model |
| Template Thymeleaf | 23 | Đếm tệp `.html` trong `templates/` | Layout, admin, cashier, auth và error |
| Tài nguyên tĩnh | 2 | Đếm tệp `.css` và `.js` trong static resources | Stylesheet và hành vi dùng chung |
| Tệp kiểm thử Java | 58 | Đếm tệp `*.java` trong `src/test/java/` | Unit, MockMvc, H2 và PostgreSQL tùy chọn |

### Cách kiểm chứng và giới hạn

Nhóm sử dụng ba hình thức kiểm thử chính. Unit test dùng để kiểm tra các quy tắc nghiệp vụ trong service và những trường hợp dữ liệu ở giới hạn. MockMvc được dùng để kiểm tra route, form, quyền truy cập và nội dung HTML. Ngoài ra, nhóm chạy thử các luồng nghiệp vụ trên Chrome thông qua UAT, bao gồm thao tác của người dùng, tạo PDF và đối soát dữ liệu với PostgreSQL.

Với Smoke test sử dụng H2, kết quả chỉ cho thấy ứng dụng có thể khởi động trong môi trường kiểm thử cô lập. Bài kiểm tra này chưa đủ để kết luận ứng dụng tương thích đầy đủ với PostgreSQL.

Các kết quả trong chương này được cập nhật theo `FINAL_UAT_REPORT.md`. Final UAT xác nhận 13/13 lỗi của các Sprint đã đóng sạch, không còn lỗi Blocker, Critical, Major hoặc Minor phát sinh trong phiên bản `v1.0`. Nhóm vẫn cần hoàn tất build cuối và review chéo theo quy trình bàn giao, nhưng ba lỗi Minor Sprint 3 không còn là giới hạn chức năng của phiên bản báo cáo.

## Đóng góp và sử dụng AI trong chương

: Đóng góp và sử dụng AI trong Chương 7 {#tbl:ch7-dong-gop-va-su-dung-ai-trong-chuong-7}

| Module hoặc chức năng | Người thực hiện | Người rà soát | Mức AI | Mã nhật ký | Minh chứng |
|---|---|---|---:|---|---|
| Giao diện đăng nhập và bố cục chung | Đức Anh | Hoà | 2 | `AI-001`, `AI-002` | Commit `45a5e63`, `149d7fe`, template auth và layout |
| Giao diện quản lý tài khoản BQT | Đức Anh | Hoà | 2 | `AI-003` | Commit `149d7fe`; danh sách, form tài khoản và đổi mật khẩu |
| Giao diện căn hộ, chủ hộ | Giao diện: Đức Anh / Phía máy chủ: Sơn | Hoà | 2 | `AI-004`, `AI-005` | Commit `a4eeffa`, `dbddd3e`, test web liên quan |
| Giao diện quản lý cư dân | Đức Anh | Hoà | 2 | `AI-006` | Commit `d604e3e`, `f1dc0b3`; danh sách, bộ lọc, form cư trú và tệp đính kèm |
| Giao diện cấu hình biểu phí | Đức Anh | Hoà | 2 | `AI-007` | Commit `610c750`; form, trạng thái và kiểm tra dữ liệu biểu phí |
| Giao diện lập bảng kê và danh sách hóa đơn | Đức Anh | Hoà | 2 | `AI-008` | Commit `471b18e`; lập bảng kê theo kỳ và xem hóa đơn |
| Giao diện quầy thu phí và phiếu thu PDF | Đức Anh | Hoà | 3 | `AI-009` | Commit `d1da004`; `CashierPaymentViewTest` đạt 1/1 |
| Topbar hiển thị tài khoản, vai trò và avatar | Đức Anh | Hoà | 2 | `AI-010` | Commit `221a827`; kiểm tra thông tin người dùng đăng nhập dùng chung |
| Giao diện quỹ tự nguyện và báo cáo | Đức Anh | Hoà | 2 | `AI-011` | Commit `f015018`, `3621b69`; public mode, báo cáo quỹ và công nợ |

Mức AI trong bảng thể hiện mức độ AI hỗ trợ nhóm trong quá trình xây dựng bản nháp hoặc đề xuất giải pháp. Đây không phải là tỷ lệ mã nguồn do AI tạo ra. Các thành viên vẫn phải tự đọc, chỉnh sửa, tích hợp và kiểm tra kết quả trước khi đưa vào phiên bản cuối cùng.
