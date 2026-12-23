<!--
Người viết: Nguyễn Xuân Sơn | Rà soát: Phạm Thái Hoà | Hạn: 23/12 17:00 (C5) | Đầu vào: Ch5.4 | Đầu ra: C5, Ch6.4
Nguồn tái sử dụng trong repo:
  - docs/02_design_and_architecture/erd.md
  - database/schema.sql
  - database/migrations/002_sprint2_3_4_schema.sql
  - database/permissions.sql
Hướng dẫn của template:
  - Đặc tả hai đến ba bảng quan trọng, còn lại đặt ở Phụ lục B. Số tiền không dùng kiểu số thực dấu phẩy động. CSDL phi quan hệ: mô tả cấu trúc document hoặc collection.
Trạng thái: Chờ rà soát
-->

## Thiết kế cơ sở dữ liệu

Cơ sở dữ liệu của BlueMoon BFMS được triển khai trên **PostgreSQL 16/17** gồm **14 bảng chuẩn hóa** (Hình \ref{fig:ch6-luoc-do-co-so-du-lieu}), đồng bộ 100% giữa tệp khởi tạo mới `database/schema.sql` và tệp nâng cấp từ Sprint 1 `database/migrations/002_sprint2_3_4_schema.sql`. Nhằm đảm bảo độ chính xác tài chính và an toàn dữ liệu, thiết kế vật lý tuân thủ bốn nguyên tắc xuyên suốt:

1. **Không sử dụng kiểu số thực dấu phẩy động (`FLOAT`/`DOUBLE`):** Toàn bộ cột tiền tệ (`unit_price`, `amount`, `total_amount`, `target_amount`) và diện tích (`area_sqm`, `area_sqm_snapshot`, `quantity`) đều dùng kiểu `DECIMAL(12, 2)`.
2. **Mọi khóa ngoại áp dụng `ON DELETE RESTRICT`:** Ngăn chặn xóa cứng bản ghi cha khi đã phát sinh dữ liệu lịch sử hoặc chứng từ phụ thuộc.
3. **Nguyên tắc đặc quyền tối thiểu (`database/permissions.sql`):** Tài khoản ứng dụng `bluemoon_app` chỉ được cấp quyền `SELECT, INSERT, UPDATE` trên 8 bảng nghiệp vụ có vòng đời chỉnh sửa (`persons`, `users`, `apartments`, `households`, `residents`, `fee_types`, `invoices`, `campaign_funds`) và chỉ `SELECT, INSERT` trên 6 bảng nhật ký/chứng từ/chi tiết (`household_head_history`, `audit_logs`, `resident_documents`, `invoice_items`, `fund_contributions`, `receipts`); **tuyệt đối không cấp quyền `DELETE`** trên bất kỳ bảng nào.
4. **Hỗ trợ truy vấn hiệu quả:** Các chỉ mục (`CREATE INDEX`) chỉ được bổ sung trên các cột khóa ngoại và cột lọc báo cáo (như `idx_invoices_period_status`, `idx_fund_contributions_fund_time`, `idx_receipts_type_time`) mà chưa được khóa chính hoặc ràng buộc `UNIQUE` bao phủ.

![Lược đồ cơ sở dữ liệu mức vật lý (14 bảng PostgreSQL)](../figures/ch06/erd_vat_ly.png){#fig:ch6-luoc-do-co-so-du-lieu width=98%}

Dưới đây là đặc tả chi tiết **ba bảng trọng yếu nhất** về nghiệp vụ tài chính và pháp lý (`invoices`, `fund_contributions`, `receipts`); đặc tả chi tiết 11 bảng còn lại được trình bày tại Phụ lục B.

### Đặc tả bảng `invoices` (Hóa đơn phí bắt buộc hàng tháng)

Bảng `invoices` lưu bảng kê công nợ hàng tháng của các khoản phí bắt buộc theo Thông tư 02/2016/TT-BXD, tích hợp cột `version` phục vụ khóa lạc quan (`@Version`) chống thanh toán trùng (Bảng \ref{tbl:ch6-dac-ta-bang-invoices}).

: Đặc tả bảng `invoices` {#tbl:ch6-dac-ta-bang-invoices}

| Tên trường | Kiểu dữ liệu | Bắt buộc | Khóa, ràng buộc | Mô tả | Ví dụ |
|---|---|---|---|---|---|
| `id` | `BIGSERIAL` | Có | `PK` | Khóa chính tự tăng | `101` |
| `invoice_code` | `VARCHAR(50)` | Có | `UNIQUE`, `CHECK` viết hoa, không rỗng | Mã hóa đơn duy nhất (`BILL-YYYYMM-<apartmentId>`) | `BILL-202612-12` |
| `apartment_id` | `BIGINT` | Có | `FK -> apartments(id)` `RESTRICT`, `UQ(apartment_id, period_month, period_year)` | Căn hộ phát sinh hóa đơn | `12` |
| `period_month` | `INTEGER` | Có | `CHECK (1..12)` | Tháng của kỳ thu | `12` |
| `period_year` | `INTEGER` | Có | `CHECK (2020..2100)` | Năm của kỳ thu | `2026` |
| `area_sqm_snapshot` | `DECIMAL(12, 2)` | Có | `CHECK (> 0)` | Diện tích thông thủy chụp tại thời điểm lập hóa đơn | `75.50` |
| `total_amount` | `DECIMAL(12, 2)` | Có | `CHECK (>= 0)` | Tổng số tiền phí bắt buộc phải thu (VNĐ) | `981500.00` |
| `payment_status` | `VARCHAR(20)` | Có | `DEFAULT 'UNPAID'`, `CHECK IN ('UNPAID', 'PAID')` | Trạng thái thanh toán | `PAID` |
| `due_date` | `DATE` | Có | `NOT NULL` | Hạn thanh toán của kỳ thu | `2026-12-25` |
| `paid_at` | `TIMESTAMPTZ` | Không | Đồng bộ với `payment_status` (`chk_invoices_payment_consistency`) | Thời điểm gạch nợ | `2026-12-15 09:30:00+07` |
| `paid_by_user_id` | `BIGINT` | Không | `FK -> users(id)` `RESTRICT`, đồng bộ trạng thái | Tài khoản thủ quỹ thực hiện gạch nợ | `3` |
| `version` | `BIGINT` | Có | `DEFAULT 0`, `CHECK (>= 0)` | Số phiên bản dùng cho `@Version` (Optimistic Locking) | `1` |
| `created_at` / `updated_at` | `TIMESTAMPTZ` | Có | `DEFAULT CURRENT_TIMESTAMP`, trigger `trg_invoices_updated_at` | Dấu thời gian tạo và cập nhật cuối | `2026-12-01 08:00:00+07` |

### Đặc tả bảng `fund_contributions` (Đóng góp quỹ tự nguyện)

Bảng `fund_contributions` tách biệt hoàn toàn dòng tiền ủng hộ tự nguyện (Nghị định 93/2021/NĐ-CP) khỏi bảng `invoices`, cho phép ghi nhận số tiền tùy tâm $\ge 0$ VNĐ và chỉ cấp quyền `SELECT, INSERT` cho tài khoản ứng dụng (Bảng \ref{tbl:ch6-dac-ta-bang-fund-contributions}).

: Đặc tả bảng `fund_contributions` {#tbl:ch6-dac-ta-bang-fund-contributions}

| Tên trường | Kiểu dữ liệu | Bắt buộc | Khóa, ràng buộc | Mô tả | Ví dụ |
|---|---|---|---|---|---|
| `id` | `BIGSERIAL` | Có | `PK` | Khóa chính tự tăng | `205` |
| `fund_id` | `BIGINT` | Có | `FK -> campaign_funds(id)` `RESTRICT` | Đợt vận động quyên góp được ủng hộ | `4` |
| `apartment_id` | `BIGINT` | Có | `FK -> apartments(id)` `RESTRICT` | Căn hộ tham gia đóng góp | `12` |
| `contributor_name` | `VARCHAR(100)` | Có | `CHECK` cắt khoảng trắng, không rỗng | Họ tên người đại diện ủng hộ | `Nguyen Van An` |
| `amount` | `DECIMAL(12, 2)` | Có | `CHECK (>= 0)` | Số tiền ủng hộ tùy tâm (cho phép `0.00` VNĐ) | `100000.00` |
| `payment_method` | `VARCHAR(20)` | Có | `CHECK IN ('CASH', 'BANK_TRANSFER')` | Phương thức nộp tiền | `CASH` |
| `notes` | `TEXT` | Không | — | Ghi chú bổ sung (nếu có) | `Ung ho Quy Khuyen hoc` |
| `recorded_by_user_id` | `BIGINT` | Có | `FK -> users(id)` `RESTRICT` | Tài khoản thủ quỹ ghi nhận | `3` |
| `contributed_at` / `created_at` | `TIMESTAMPTZ` | Có | `DEFAULT CURRENT_TIMESTAMP` | Thời điểm ủng hộ và tạo bản ghi | `2026-12-15 09:35:00+07` |

### Đặc tả bảng `receipts` (Chứng từ thu tiền bất biến có ràng buộc XOR)

Bảng `receipts` là chốt chặn cuối cùng bảo đảm tính tách bạch pháp lý giữa biên lai phí bắt buộc và phiếu xác nhận đóng góp tự nguyện nhờ ràng buộc `chk_receipts_xor_source` kết hợp trigger chống sửa/xóa `trg_receipts_append_only` (Bảng \ref{tbl:ch6-dac-ta-bang-receipts}).

: Đặc tả bảng `receipts` {#tbl:ch6-dac-ta-bang-receipts}

| Tên trường | Kiểu dữ liệu | Bắt buộc | Khóa, ràng buộc | Mô tả | Ví dụ |
|---|---|---|---|---|---|
| `id` | `BIGSERIAL` | Có | `PK` | Khóa chính tự tăng | `301` |
| `receipt_code` | `VARCHAR(50)` | Có | `UNIQUE`, `CHECK` viết hoa, không rỗng | Mã chứng từ duy nhất (`REC-INV-<id>` / `REC-FUND-<id>`) | `REC-INV-101` |
| `receipt_type` | `VARCHAR(20)` | Có | `CHECK IN ('MANDATORY_FEE', 'VOLUNTARY_FUND')` | Phân loại biên lai bắt buộc hay phiếu xác nhận quỹ | `MANDATORY_FEE` |
| `invoice_id` | `BIGINT` | Có điều kiện | `UNIQUE`, `FK -> invoices(id)` `RESTRICT`, `CHECK XOR` | Chỉ có giá trị khi `receipt_type = 'MANDATORY_FEE'` | `101` |
| `fund_contribution_id` | `BIGINT` | Có điều kiện | `UNIQUE`, `FK -> fund_contributions(id)` `RESTRICT`, `CHECK XOR` | Chỉ có giá trị khi `receipt_type = 'VOLUNTARY_FUND'` | `NULL` |
| `payer_name` | `VARCHAR(100)` | Có | `CHECK` cắt khoảng trắng, không rỗng | Họ tên người nộp tiền thực tế | `Nguyen Van An` |
| `total_amount` | `DECIMAL(12, 2)` | Có | `CHECK (>= 0)` | Số tiền thực thu ghi trên chứng từ | `981500.00` |
| `payment_method` | `VARCHAR(20)` | Có | `CHECK IN ('CASH', 'BANK_TRANSFER')` | Phương thức thanh toán | `CASH` |
| `issued_by_user_id` | `BIGINT` | Có | `FK -> users(id)` `RESTRICT` | Tài khoản thủ quỹ phát hành chứng từ | `3` |
| `issued_at` / `created_at` | `TIMESTAMPTZ` | Có | `DEFAULT CURRENT_TIMESTAMP`, trigger `trg_receipts_append_only` | Thời điểm phát hành (chặn `UPDATE/DELETE/TRUNCATE`) | `2026-12-15 09:30:02+07` |

### Phân bổ cơ chế bảo đảm toàn vẹn dữ liệu

Nhóm áp dụng chiến lược **phòng thủ theo chiều sâu (Defense-in-Depth)**: các bất biến dữ liệu tĩnh và ràng buộc pháp lý quan trọng được khóa cứng ngay tại PostgreSQL, còn quy trình đa bước và ngữ cảnh nghiệp vụ được kiểm soát tại tầng Service của Spring Boot (Bảng \ref{tbl:ch6-co-che-bao-dam-toan-ven}).

: Phân bổ cơ chế bảo đảm toàn vẹn giữa CSDL và mã nguồn {#tbl:ch6-co-che-bao-dam-toan-ven}

| Quy tắc | Bảo đảm bởi cơ sở dữ liệu | Bảo đảm bởi mã nguồn |
|---|---|---|
| **Định mức phí bắt buộc (TT 02/2016/TT-BXD) & chính xác tiền tệ** | Kiểu `DECIMAL(12,2)`; `chk_fee_types_unit_price_bounds` (`SERVICE_MANDATORY`: $2.500$–$16.500$, `MANAGEMENT_MANDATORY`: $\ge 7.000$); `amount = ROUND(quantity * unit_price, 2)` trên `invoice_items`. | Toàn bộ phép tính dùng `BigDecimal` (`RoundingMode.HALF_UP`); `@Valid` kiểm tra DTO; `BillingService` bảo đảm mỗi hóa đơn phát hành có $\ge 1$ dòng `invoice_items` trong `@Transactional`. |
| **Chống thanh toán trùng (Double-payment)** | `UNIQUE (invoice_id)` trên `receipts`; cột `version BIGINT`; `chk_invoices_payment_consistency` đồng bộ `PAID` với `paid_at`/`paid_by_user_id`. | Annotation `@Version` trên entity `Invoice` kết hợp `@Transactional(rollbackFor = Exception.class)` trong `PaymentService.payInvoice` (kiểm tra `expectedVersion`, gọi `invoices.flush()`); bắt `ObjectOptimisticLockingFailureException` tại `CashierController` để trả thông báo xung đột. |
| **Tách biệt quỹ tự nguyện (NĐ 93/2021/NĐ-CP)** | Hai bảng độc lập `campaign_funds` / `fund_contributions` (`amount >= 0`); `chk_receipts_xor_source` cấm một biên lai gắn đồng thời cả `invoice_id` và `fund_contribution_id`. | Tách riêng service thu phí bắt buộc và service ghi nhận ủng hộ; báo cáo nợ phí tuyệt đối không truy vấn `fund_contributions`; xuất hai mẫu PDF chứng từ riêng biệt. |
| **Tuân thủ Luật Cư trú 2020 & định danh CCCD** | `UNIQUE (national_id)` kèm regex `^[0-9]{12}$`; `chk_residents_dates` bắt buộc `TAM_TRU`/`TAM_VANG` có `end_date >= start_date`; partial unique index `uq_active_household_per_apt`; deferred trigger `trg_residents_head`. | Validate định dạng CCCD/SĐT và khoảng ngày ở tầng DTO/Service; ghi vết biến động cư trú và ảnh chụp chủ hộ (`JSONB`) trong cùng giao dịch. |
| **Tính bất biến chứng từ & nhật ký (`append-only`)** | Trigger `trg_receipts_append_only`, `trg_audit_logs_append_only`, `trg_head_history_append_only` chặn `UPDATE/DELETE/TRUNCATE`; `permissions.sql` thu hồi hoàn toàn quyền `DELETE` của `bluemoon_app`. | Repository của các bảng bất biến không cung cấp hàm xóa/sửa; tài khoản nghỉ việc chỉ đánh dấu `is_active = FALSE` thay vì xóa bản ghi. |
| **Bảo vệ dữ liệu cá nhân công khai (NĐ 13/2023/NĐ-CP)** | Tách định danh cá nhân vào bảng `persons` và kiểm soát truy cập ở mức ứng dụng (không lưu mật khẩu dạng rõ). | Chế độ `Public Mode` trong `FinancialReportService.getFundReport` gán `null` (ẩn hoàn toàn) CCCD, SĐT chủ hộ, phương thức nộp, mã phiếu xác nhận, lọc ẩn dòng đóng góp $0$ VNĐ và chỉ xuất 5 cột công khai trên Excel/PDF; không trả mật khẩu băm ra view. |
