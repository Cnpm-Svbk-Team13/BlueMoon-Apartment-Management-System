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
| Tính phí tháng | Tạo bảng kê và xem hóa đơn theo kỳ | Hoà và Đức Anh | `BillingController`, `BillingService`, template invoice |
| Thu phí tại quầy | Tra cứu nợ, gạch nợ, phiếu thu PDF | Hoà và Đức Anh | `CashierController`, `PaymentService`, `ReceiptPdfService` |
| Quản lý quỹ tự nguyện | Đợt vận động, đóng góp tại quầy, receipt riêng | Hoà và Đức Anh | `FundController`, `CampaignFundService`, `FundContributionService` |
| Báo cáo công nợ và quỹ | Lọc, xem, xuất Excel/PDF và chế độ công khai | Sơn và Đức Anh | `ReportController`, `FinancialReportService`, template report |

### Cấu hình khoản thu bắt buộc

![Màn hình cấu hình khoản thu mẫu](../figures/ch09/ch09-02-quan-ly-khoan-thu.png){#fig:ch7-cau-hinh-khoan-thu width=80%}

![Màn hình chỉnh sửa biểu phí](../figures/ch07/ch07-chinh-sua-bieu-phi.png){#fig:ch7-chinh-sua-bieu-phi width=80%}

- **Use case, người dùng:** `US-005`, quản trị viên hoặc kế toán cấu hình khoản thu bắt buộc.
- **Tình huống minh họa:** Người dùng mở `/admin/fees`, xem `FEE-SVC` và `FEE-MGT`, sau đó tạo hoặc chỉnh sửa khoản thu với mã, tên, loại phí, đơn giá, đơn vị tính và trạng thái áp dụng. Kết quả là danh sách cập nhật đúng và khoản phí bắt buộc vẫn được trình bày tách khỏi quỹ tự nguyện. UAT Sprint 3 đạt 4/4 kịch bản.
- **Cách xử lý trường hợp ngoại lệ:** Khi mã đã tồn tại hoặc đơn giá nằm ngoài giới hạn của loại phí, hệ thống từ chối lưu và hiển thị lỗi trên biểu mẫu. Khi chỉnh sửa, mã khoản thu không được thay đổi.
- **Điểm kỹ thuật đáng chú ý:** `FeeTypeController` chỉ tiếp nhận form và điều phối; `FeeTypeService` kiểm tra biên đơn giá, tính duy nhất và ghi audit log. Việc tách khoản phí bắt buộc khỏi quỹ tự nguyện bảo đảm không trộn hai loại nghĩa vụ.

### Tính phí tháng và quản lý hóa đơn

![Màn hình lập hóa đơn theo kỳ](../figures/ch09/ch09-03-lap-hoa-don.png){#fig:ch7-lap-hoa-don width=80%}

- **Use case, người dùng:** `US-006`, kế toán lập bảng kê phí tháng và tra cứu hóa đơn.
- **Tình huống minh họa:** Người dùng mở `/admin/invoices`, chọn kỳ `12/2026` và thực hiện lập bảng kê. `BillingService` tính tiền theo diện tích thông thủy và đơn giá đang áp dụng bằng `BigDecimal`. Bảy căn hộ mẫu được lập hóa đơn, kết quả chạy lại cùng kỳ không sinh thêm hóa đơn trùng.
- **Cách xử lý trường hợp ngoại lệ:** Nếu kỳ thu không hợp lệ hoặc hóa đơn của căn hộ đã tồn tại, hệ thống từ chối dữ liệu không hợp lệ hoặc bỏ qua hóa đơn đã có. Đơn giá thay đổi ở kỳ sau không làm thay đổi số tiền snapshot của hóa đơn cũ.
- **Điểm kỹ thuật đáng chú ý:** `BillingService` chứa phép tính thay vì template; cơ sở dữ liệu có ràng buộc duy nhất theo căn hộ và kỳ thu. Cách này bảo đảm việc lập bảng kê có thể chạy lại mà không nhân đôi công nợ. UAT đạt 4/4 kịch bản cho tính phí và lập bảng kê.

### Thu phí tại quầy và kiểm soát thanh toán trùng

![Màn hình thu phí căn hộ P.602](../figures/ch09/ch09-04-thu-phi-p602.png){#fig:ch7-thu-phi-p602 width=80%}

![Màn hình thanh toán trùng](../figures/ch07/ch07-hoa-don-da-thanh-toan.png){#fig:ch7-thanh-toan-trung width=80%}

- **Use case, người dùng:** `US-007`, thu ngân tra cứu công nợ, gạch nợ và in phiếu thu.
- **Tình huống minh họa:** Người dùng mở `/cashier/payments`, tìm `P.602`, chọn hóa đơn kỳ `11/2026`, nhập người nộp, chọn Tiền mặt hoặc Chuyển khoản và xác nhận. Hệ thống chuyển hóa đơn sang đã thanh toán, tạo receipt `MANDATORY_FEE` và cung cấp phiếu thu PDF.
- **Cách xử lý trường hợp ngoại lệ:** Nếu hai request cùng dùng một `expectedVersion`, request đầu tiên cập nhật thành công; request sau bị chặn bằng `409 Conflict`. Với request HTML, hệ thống redirect về màn hình quầy kèm flash tiếng Việt; với request API, hệ thống giữ phản hồi JSON.
- **Điểm kỹ thuật đáng chú ý:** `PaymentService` thực hiện cập nhật hóa đơn, tạo receipt và audit log trong một transaction. `@Version` ngăn thanh toán trùng. PR `#187` sửa múi giờ GMT+7; PR `#191` sửa flash HTML, định dạng tiền và chữ ký PDF. Final UAT xác nhận `BUG-S3-01` đến `BUG-S3-03` đều **Verified Pass**.

### Quản lý quỹ tự nguyện và chế độ công khai

![Màn hình ghi nhận đóng góp tự nguyện](../figures/ch09/ch09-06-dong-gop-tu-nguyen.png){#fig:ch7-quy-tu-nguyen width=80%}

![Màn hình quản lý quỹ tự nguyện](../figures/ch07/ch07-quan-ly-quy-tn.png){#fig:ch7-quan-ly-quy-tu-nguyen width=80%}

![Màn hình báo cáo quỹ tự nguyện](../figures/ch07/ch07-bao-cao-qtnck.png){#fig:ch7-bao-cao-quy-tu-nguyen width=80%}

- **Use case, người dùng:** `US-008`, `US-009`, `US-010`; quản trị viên hoặc kế toán quản lý đợt vận động, thu ngân ghi nhận đóng góp và kế toán xem báo cáo.
- **Tình huống minh họa:** Người dùng tạo hoặc mở đợt `FUND-NGHEO-2026`, ghi nhận một khoản đóng góp tại `/cashier/funds`, sau đó lọc báo cáo theo đợt vận động, căn hộ và thời gian. Hệ thống tạo receipt `VOLUNTARY_FUND` riêng và cho phép tải phiếu xác nhận.
- **Cách xử lý trường hợp ngoại lệ:** Khoản đóng góp bằng 0 vẫn được ghi nhận theo tính chất tự nguyện nhưng không được tạo công nợ bắt buộc. Đợt đã đóng không xuất hiện trong danh sách nhận đóng góp. Khi bật chế độ công khai, CCCD và số điện thoại được che trước khi hiển thị hoặc xuất tệp.
- **Điểm kỹ thuật đáng chú ý:** `FundContributionService` xử lý riêng với `PaymentService`; đóng góp không đi vào bảng `invoices`. Lớp báo cáo tạo dữ liệu công khai đã che thông tin, còn bản ghi gốc quản trị không bị thay đổi.

### Quản lý cư dân và báo cáo

![Báo cáo công nợ theo bộ lọc](../figures/ch09/ch09-07-bao-cao-cong-no.png){#fig:ch7-cu-dan-bao-cao width=80%}

![Quản lý cư dân](../figures/ch07/ch07-quan-ly-nhan-khau.png){#fig:ch7-quan-ly-cu-dan width=80%}

- **Use case, người dùng:** `US-002`, `US-003`, `US-004`, `US-011`; quản trị viên hoặc kế toán quản lý cư dân, tra cứu công nợ và xuất báo cáo.
- **Tình huống minh họa:** Người dùng lọc danh sách cư dân theo căn hộ, tầng, trạng thái hoặc từ khóa; khi chọn Tạm trú hoặc Tạm vắng, nhập đủ khoảng ngày. Người dùng có thể xuất danh sách cư dân, báo cáo công nợ hoặc báo cáo quỹ theo bộ lọc hiện tại.
- **Cách xử lý trường hợp ngoại lệ:** CCCD trùng, khoảng ngày không hợp lệ hoặc tệp đính kèm sai định dạng bị từ chối. Khi người dùng không có quyền xuất báo cáo, hệ thống trả về trang 403 thay vì thực hiện tải tệp.
- **Điểm kỹ thuật đáng chú ý:** `ResidentService` và `FinancialReportService` xử lý nghiệp vụ và tạo Excel/PDF; template chỉ hiển thị dữ liệu. Phân quyền được kiểm tra ở controller và lớp bảo mật, còn dữ liệu công khai được che trước khi xuất.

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
