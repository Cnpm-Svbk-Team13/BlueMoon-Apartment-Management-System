<!--
Người viết: Nguyễn Xuân Sơn | Rà soát: Phạm Nam Khánh | Hạn: 23/12 17:00 | Đầu vào: C1 | Đầu ra: Ch2.3
Nguồn tái sử dụng trong repo:
  - docs/02_design_and_architecture/workflows.md
  - docs/01_requirements_and_planning/05_chi_tiet_us_va_acceptance_criteria.md
Hướng dẫn của template:
  - Vẽ một biểu đồ cho mỗi quy trình chính, có phân làn và ít nhất một nhánh ngoại lệ. Bảng IPO dùng cho công việc có tính toán, nêu rõ quy tắc xử lý.
Trạng thái: Chờ rà soát
-->

## Quy trình nghiệp vụ

Từ bốn luồng nghiệp vụ cốt lõi trong `workflows.md`, nhóm mô hình hóa hai quy trình trung tâm có ràng buộc pháp lý và tính toán phức tạp nhất bằng biểu đồ hoạt động có phân làn (swimlane), thể hiện rõ ranh giới trách nhiệm giữa các vai trò và các nhánh ngoại lệ cần xử lý.

### Quy trình thu phí bắt buộc và gạch nợ tại quầy

Hình \ref{fig:ch2-act-thu-phi-bat-buoc} mô tả quy trình thu các khoản phí định kỳ bắt buộc (phí dịch vụ và phí quản lý chung cư theo Thông tư 02/2016/TT-BXD). Quy trình xử lý hai nhánh ngoại lệ trọng yếu: (1) căn hộ không còn hóa đơn `UNPAID` để tránh lập giao dịch thừa, và (2) xung đột ghi đồng thời khi hai thủ quỹ cùng bấm gạch nợ một hóa đơn — cơ chế khóa lạc quan (`@Version`) sẽ hủy giao dịch (`ROLLBACK`) của phiên đến sau, bảo đảm mỗi hóa đơn chỉ được gạch nợ và xuất biên lai duy nhất một lần.

![Biểu đồ hoạt động quy trình thu phí bắt buộc và gạch nợ tại quầy](../figures/ch02/act_thu_phi_bat_buoc.png){#fig:ch2-act-thu-phi-bat-buoc width=92%}

### Quy trình ghi nhận đóng góp tự nguyện và công khai quỹ

Hình \ref{fig:ch2-act-dong-gop-tu-nguyen} mô tả quy trình vận động, ghi nhận ủng hộ tự nguyện và tổng hợp báo cáo công khai theo Nghị định 93/2021/NĐ-CP và Nghị định 13/2023/NĐ-CP. Nhánh ngoại lệ kiểm soát trường hợp đợt vận động đã đóng (`CLOSED`) hoặc số tiền nhập nhỏ hơn $0$ sau khi khóa bản ghi chiến dịch (`lockFund`). Toàn bộ bản ghi ủng hộ được lưu độc lập tại bảng `fund_contributions`, không gộp vào bảng công nợ `invoices`, và xuất phiếu xác nhận riêng (`VOLUNTARY_FUND`, mã `REC-FUND-<id>`). Khi Kế toán hoặc BQT xuất báo cáo niêm yết tại sảnh tòa nhà, chế độ công khai (`Public Mode`) tự động **ẩn hoàn toàn** CCCD chủ hộ, SĐT chủ hộ, phương thức nộp, mã phiếu xác nhận (`null` trong DTO và lược bỏ cột trong Excel/PDF), đồng thời ẩn các dòng đóng góp $0$ VNĐ để tránh gây áp lực xã hội.

![Biểu đồ hoạt động quy trình ghi nhận đóng góp tự nguyện và công khai quỹ](../figures/ch02/act_dong_gop_tu_nguyen.png){#fig:ch2-act-dong-gop-tu-nguyen width=92%}

### Phân tích đầu vào – xử lý – đầu ra (IPO)

Đối với các công việc có công thức tính toán hoặc quy tắc kiểm tra nghiêm ngặt về tài chính và pháp lý, Bảng \ref{tbl:ch2-phan-tich-dau-vao-xu-ly-dau-ra-ipo} đặc tả chi tiết đầu vào, quy tắc xử lý và đầu ra tương ứng.

: Phân tích đầu vào - xử lý - đầu ra (IPO) {#tbl:ch2-phan-tich-dau-vao-xu-ly-dau-ra-ipo}

| Công việc | Đầu vào (Input) | Xử lý (Process) | Đầu ra (Output) |
|---|---|---|---|
| **Lập bảng kê phí bắt buộc hàng tháng** (`US-005`, `US-006`) | Kỳ thu (`period_month`, `period_year`), ngày đến hạn (`due_date`), toàn bộ danh sách căn hộ (khóa `SELECT FOR UPDATE` theo thứ tự ID) có diện tích `area_sqm > 0`, các biểu phí `is_active = TRUE` (`SERVICE_MANDATORY`: $2.500$–$16.500$ VNĐ/$\text{m}^2$; `MANAGEMENT_MANDATORY`: $\ge 7.000$ VNĐ/$\text{m}^2$). | 1. Kiểm tra chưa tồn tại hóa đơn cho cặp `(apartment_id, period_month, period_year)`; bỏ qua căn đã có hóa đơn hoặc diện tích không hợp lệ.<br>2. Chụp diện tích thông thủy vào `area_sqm_snapshot`, sinh mã `BILL-YYYYMM-<apartmentId>`.<br>3. Với mỗi biểu phí đang hiệu lực, tính `amount = ROUND(area_sqm_snapshot * unit_price, 2)` bằng `BigDecimal` (`RoundingMode.HALF_UP`).<br>4. Tính `total_amount` bằng tổng các dòng `invoice_items` ($\ge 1$ dòng, không vượt `9.999.999.999,99`); toàn bộ lô chạy trong một `@Transactional` (`READ_COMMITTED`). | Bản ghi `invoices` trạng thái `UNPAID`, danh sách `invoice_items` tương ứng và tổng hợp số hóa đơn đã tạo, bỏ qua và cảnh báo. |
| **Gạch nợ hóa đơn & phát hành biên lai bắt buộc** (`US-007`) | Mã hóa đơn `invoice_id`, `expectedVersion` hiện tại trên phiên làm việc, tên người nộp (`payer_name`), phương thức thanh toán (`CASH` / `BANK_TRANSFER`), `actorId` của thủ quỹ. | 1. Mở giao dịch `@Transactional(rollbackFor = Exception.class)` trong `PaymentService.payInvoice`.<br>2. Xác minh hóa đơn ở trạng thái `UNPAID` và khớp `expectedVersion`; gọi `flush()` để Hibernate kiểm tra `WHERE id = ? AND version = ?`, nếu xung đột ném `ObjectOptimisticLockingFailureException` và `ROLLBACK`.<br>3. Cập nhật `payment_status = PAID`, `paid_at`, `paid_by_user_id`, tăng `version`.<br>4. Chèn biên lai `receipts` loại `MANDATORY_FEE` (mã `REC-INV-<invoiceId>`, `invoice_id` khác NULL, `fund_contribution_id` là NULL) và ghi `audit_logs`. | Hóa đơn trạng thái `PAID`, bản ghi `receipts` bất biến (append-only) và tệp biên lai PDF giao cư dân. |
| **Ghi nhận đóng góp tự nguyện** (`US-008`, `US-009`) | Mã đợt quỹ `fund_id`, mã căn hộ `apartment_id`, tên người ủng hộ (`contributor_name`), số tiền tùy tâm `amount` (`BigDecimal`), phương thức thanh toán, `actorId` người ghi nhận. | 1. Mở `@Transactional(rollbackFor = Exception.class)` và khóa chiến dịch (`lockFund`), kiểm tra `campaign_funds` có `status = ACTIVE`.<br>2. Kiểm tra `amount >= 0.00` (cho phép ghi nhận $0$ VNĐ hoặc mức tùy tâm, tuyệt đối không áp định mức theo $\text{m}^2$ và không ghi vào `invoices`).<br>3. Lưu `fund_contributions`, tạo phiếu xác nhận `receipts` loại `VOLUNTARY_FUND` (mã `REC-FUND-<contributionId>`, `fund_contribution_id` khác NULL, `invoice_id` là NULL) và ghi `audit_logs`. | Bản ghi `fund_contributions`, phiếu xác nhận ủng hộ `receipts` độc lập và tệp PDF xác nhận ủng hộ. |
| **Thống kê nợ phí & xuất danh sách công khai quỹ** (`US-010`, `US-011`) | Bộ lọc (tháng/năm hoặc `fund_id`, khoảng ngày, khoảng tầng), cờ chế độ công khai `publicMode` (`true`/`false`), tài khoản có quyền `ROLE_ADMIN` hoặc `ROLE_ACCOUNTANT`. | 1. Đối với phí bắt buộc: tổng hợp số hộ phải nộp, số hộ `PAID`/`UNPAID`, tổng phải thu, tổng thực thu, tổng còn nợ, tỷ lệ thu (%) chỉ từ bảng `invoices` (không tính quỹ tự nguyện).<br>2. Đối với quỹ tự nguyện: tính tổng lũy kế và tỷ lệ hộ tham gia (`amount > 0`) từ `fund_contributions`.<br>3. Nếu `publicMode = true`: gán `null` (ẩn hoàn toàn) cho CCCD, SĐT chủ hộ, phương thức nộp, mã phiếu và lọc ẩn các dòng đóng góp $0$ VNĐ (sheet Excel công khai chỉ gồm 5 cột: STT, Mã căn, Họ và tên, Đợt vận động, Số tiền). | Bảng thống kê doanh thu/công nợ, danh sách ủng hộ quỹ đã ẩn thông tin nhạy cảm (khi công khai) và tệp xuất Excel/PDF. |
