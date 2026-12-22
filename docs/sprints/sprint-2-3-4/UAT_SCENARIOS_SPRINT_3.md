# KẾ HOẠCH VÀ BỘ KỊCH BẢN KIỂM THỬ CHẤP NHẬN NGƯỜI DÙNG (UAT) — SPRINT 3 (CHẶNG 2)
## Dự án: BlueMoon BFMS — Phần mềm Quản lý Chung cư BlueMoon
### Học phần: Nhập môn Công nghệ Phần mềm (IT3180) — Nhóm 13, SoICT / HUST

- **Mã phần việc:** `#P29` (`BA-S3-01`)
- **Người biên soạn:** Phạm Nam Khánh (TV1 — Điều phối Sprint / BA & UAT)
- **Người phê duyệt PR (Review chéo):** Nguyễn Xuân Sơn (TV2) hoặc Phạm Thái Hoà (TV3)
- **Ngày biên soạn:** `22/12/2026`
- **Trạng thái tài liệu:** **Đã hoàn tất thực thi ngày 22/12/2026** (`16/16 Pass`, `100% P0/P1/P2`, `0 Blocker/Critical/Major`, `3` ghi chú `Minor` `BUG-S3-01..03`). Chi tiết kết quả, ảnh đối chiếu Phiếu thu PDF, bằng chứng PostgreSQL 17 và khung nghiệm thu chốt mốc **`v0.3.0`** được tổng hợp tại [UAT_REPORT_SPRINT_3.md](UAT_REPORT_SPRINT_3.md).
- **Tài liệu quy chiếu chuẩn:**
  - [Quy chuẩn hiện hành](../../PROJECT_CONVENTIONS.md)
  - [Chi tiết User Stories & Acceptance Criteria](../../01_requirements_and_planning/05_chi_tiet_us_va_acceptance_criteria.md)
  - [Client's Wish List & NFR](../../01_requirements_and_planning/06_client_wishlist_as_is_to_be_nfr.md)
  - [Ma trận truy vết](../../01_requirements_and_planning/07_traceability_matrix_va_quan_ly_rui_ro.md)
  - [Quy ước dữ liệu & hướng dẫn CSDL](../../../database/README.md)

---

## TỔNG QUAN QUY TRÌNH UAT 6 BƯỚC ÁP DỤNG CHO CHẶNG 2 (SPRINT 3)

Tài liệu tuân thủ quy trình UAT 6 bước tiêu chuẩn (SoICT / IT3180), kiểm chứng khép kín luồng **Biểu phí bắt buộc → Lập bảng kê tháng → Gạch nợ tại quầy (`@Version`) & In Phiếu thu PDF** (`v0.3.0`):

| Bước | Tên bước trong quy trình chuẩn | Nội dung thực hiện trong `#P29` | Hồ sơ lưu trữ |
|:---:|---|---|---|
| **1** | **Xác định tiêu chí chấp nhận** *(Define acceptance criteria)* | Chốt AC chức năng `US-005`, `US-006`, `US-007` (`RAW-011..017, 020`), ràng buộc Thông tư `02/2016/TT-BXD`, khóa lạc quan `@Version`, và ngưỡng đạt `v0.3.0`. | Mục 1 tài liệu này |
| **2** | **Lập kế hoạch kiểm thử chấp nhận** *(Plan acceptance testing)* | Chạy thực tế bằng cả `ketoan` và `thuquy` trên Chrome + PostgreSQL 17 sạch (`14` bảng), ưu tiên `P0 → P2`, kèm hồi quy nhanh các lỗi đã vá ở `#P42`–`#P45b`. | Mục 2 tài liệu này |
| **3** | **Xây dựng các ca kiểm thử chấp nhận** *(Derive acceptance tests)* | Thiết kế **16 kịch bản** (`13` chức năng `UAT-S3-01..13` + `3` phi chức năng/hồi quy `UAT-S3-NFR-01..03`) kết hợp Hộp đen và Kịch bản nghiệp vụ thực tế. | Mục 3 & Mục 4 tài liệu này |
| **4** | **Thực thi kiểm thử chấp nhận** *(Run acceptance tests)* | Chạy trực tiếp 16 kịch bản trên Chrome + PostgreSQL 17 thật, mở kiểm tra ảnh render Phiếu thu PDF (`REC-INV-*.pdf`) và truy vấn đối soát DB. | `UAT_REPORT_SPRINT_3.md` *(sẽ lập sau khi chạy)* |
| **5** | **Thương lượng kết quả kiểm thử** *(Negotiate test results)* | Ghi nhận Bug Log theo thang `Blocker / Critical / Major / Minor`, tách biệt lỗi Chặng 2 với điểm UX cần chốt trước `v1.0`. | `UAT_REPORT_SPRINT_3.md` |
| **6** | **Chấp nhận hoặc từ chối hệ thống** *(Accept or reject system)* | Đề xuất quyết định nghiệm thu (*Chấp nhận chính thức / Chấp nhận có điều kiện / Từ chối*) trình Trưởng nhóm xác nhận để cắt mốc **`v0.3.0`**. | `UAT_REPORT_SPRINT_3.md` |

---

## 1. BƯỚC 1: XÁC ĐỊNH TIÊU CHÍ CHẤP NHẬN (DEFINE ACCEPTANCE CRITERIA)

### 1.1. Phạm vi yêu cầu & tiêu chí chức năng Sprint 3 (Chặng 2)
Trích xuất trực tiếp từ [05_chi_tiet_us_va_acceptance_criteria.md](../../01_requirements_and_planning/05_chi_tiet_us_va_acceptance_criteria.md), `AGENTS.md` và Thông tư `02/2016/TT-BXD`:

| Mã US / NFR | Truy vết gốc | Tiêu chí chấp nhận cốt lõi cần xác minh qua UAT |
|---|---|---|
| **`US-005`** *(AC 1–3)* | `RAW-011`, `RAW-013`, `RAW-014`, Thông tư `02/2016/TT-BXD` | 1. Thêm/sửa thành công đơn giá **Phí dịch vụ (`SERVICE_MANDATORY`)** trong khoảng **`2.500 – 16.500 VNĐ/m²/tháng`** và lưu bền vững vào PostgreSQL (`fee_types`, `BigDecimal`).<br>2. Ràng buộc đơn giá **Phí quản lý (`MANAGEMENT_MANDATORY`)** tối thiểu **`>= 7.000 VNĐ/m²/tháng`** (chặn và báo lỗi rõ nếu `< 7.000`, `<= 0` hoặc quá 2 chữ số thập phân); chặn trùng mã biểu phí (`fee_code`), khóa không cho đổi `fee_code` khi sửa; hỗ trợ bật/tắt trạng thái áp dụng.<br>3. Lưu vết thời điểm và tài khoản BQT thực hiện thay đổi đơn giá vào `audit_logs`. |
| **`US-006`** *(AC 1–3)* | `RAW-012`, `RAW-015` | 1. Tự động lấy diện tích thông thủy (`m²`) của từng căn hộ nhân chính xác (`BigDecimal`, làm tròn `HALF_UP` 2 chữ số thập phân) với các biểu phí bắt buộc đang hoạt động để tạo `invoices` và `invoice_items`.<br>2. Lập bảng kê theo kỳ `(periodMonth, periodYear, dueDate)` với trạng thái mặc định **`Chưa nộp` (`UNPAID`)**, chống tạo hóa đơn trùng cùng căn hộ trong cùng kỳ (`skippedExistingCount`), lưu vết `GENERATE_MONTHLY` vào `audit_logs`.<br>3. Đảm bảo tính bất biến đơn giá lịch sử (`invoice_items` giữ nguyên giá tại thời điểm lập hóa đơn khi `fee_types` đổi giá về sau); chặn lập bảng kê nếu không có biểu phí nào đang áp dụng. |
| **`US-007`** *(AC 1–3)* | `RAW-016`, `RAW-017`, `RAW-020` | 1. Thủ quỹ (`thuquy`), Kế toán (`ketoan`) và Admin tra cứu nhanh căn hộ tại `/cashier/payments?q=...`, hiển thị tách biệt hóa đơn `Chưa nộp` (kèm chi tiết `invoice_items` và tổng nợ căn hộ) và hóa đơn `Đã nộp`.<br>2. Xác nhận gạch nợ (`POST /cashier/payments/{id}/pay`) với tên người nộp, hình thức (`Tiền mặt` / `Chuyển khoản`) và `expectedVersion`: chuyển trạng thái sang **`Đã nộp` (`PAID`)**, lưu `paid_at`, `paid_by_user_id`, tạo biên lai bất biến `REC-INV-{id}` (`MANDATORY_FEE`), ghi `PAY_INVOICE` vào `audit_logs`.<br>3. **Chống thu tiền trùng (`@Version`):** Khi gửi lại yêu cầu gạch nợ với `expectedVersion` cũ hoặc hóa đơn đã `PAID`, hệ thống từ chối **HTTP `409 Conflict`**, không tạo phiếu thu thứ 2.<br>4. Tải/in **Phiếu thu PDF** (`/cashier/payments/receipts/{receiptCode}/pdf`) hiển thị tiếng Việt sắc nét (`NotoSans-Regular.ttf`), khớp 100% mã phiếu, mã căn, chủ hộ hiện tại, kỳ thu, người nộp, người thu, hình thức, bảng chi tiết khoản phí và tổng tiền. |
| **`NFR-01` – `NFR-04`** | Phi chức năng & Hồi quy S1–S2 | - `NFR-01`: Tải trang biểu phí, lập bảng kê, tra cứu quầy thu và tải Phiếu thu PDF `<= 3 giây`.<br>- `NFR-02`: RBAC đúng vai trò (`thuquy` vào được `/cashier/payments`, bị chặn `403` tại `/admin/fees`, `/admin/invoices`, `/admin/users`); mọi form `POST` có đúng 1 `_csrf`.<br>- `NFR-03`: Đối soát đủ `fee_types`, `invoices`, `invoice_items`, `receipts`, `audit_logs` trên PostgreSQL 17.<br>- `NFR-04`: Tiếng Việt đầy đủ, Desktop/Tablet không vỡ khung, xác minh lại các bản vá `#P42`–`#P45b`. |

### 1.2. Ngưỡng chấp nhận Chặng 2 (Exit Criteria cho `v0.3.0`)
Chặng 2 đủ điều kiện **Chấp nhận** để cắt mốc `v0.3.0` khi:
1. **0 lỗi Blocker** và **0 lỗi Critical** còn mở (tính tiền `BigDecimal` chính xác tuyệt đối, không thu trùng `@Version`, không gãy RBAC).
2. **100% kịch bản `P0` và `P1`** đạt (`Pass`) trên Chrome + PostgreSQL 17 thật bằng cả `ketoan` và `thuquy`.
3. Đã tải và kiểm tra trực quan file **Phiếu thu PDF** (`REC-INV-*.pdf`) khớp 100% số tiền, tên chủ hộ, tên người nộp và không vỡ dấu tiếng Việt.

---

## 2. BƯỚC 2: LẬP KẾ HOẠCH KIỂM THỬ CHẤP NHẬN (PLAN ACCEPTANCE TESTING)

### 2.1. Nguồn lực, vai trò & điều kiện tiên quyết
- **Điều kiện tiên quyết đã hoàn tất trên `main` (`9bbd08b`):** `#P19`–`#P23` (BE Biểu phí, Bảng kê, Gạch nợ `@Version`, Receipt PDF), `#P24`–`#P26` (UI Biểu phí, Bảng kê, Quầy thu tiền), `#P27`–`#P28` (QA Unit/MockMvc/Concurrency PostgreSQL), `#P42`–`#P45b` (Bản vá UAT S1–S2).
- **Người biên soạn & thực thi UAT:** Phạm Nam Khánh (TV1 — đóng vai Kế toán `ketoan` cho `US-005`/`US-006` và Thủ quỹ `thuquy` cho `US-007`).
- **Đội hỗ trợ kỹ thuật:** Nguyễn Xuân Sơn (TV2 — `PaymentService`, `ReceiptPdfService`, `CashierController`), Phạm Thái Hoà (TV3 — `FeeType`, `Billing`, `SecurityConfig`), Nghiêm Đức Anh (TV4 — `fees.html`, `fee-form.html`, `invoices.html`, `cashier/payment.html`, `layout.html`), Nguyễn Hợp Huy (TV5 — QA `#P27`/`#P28`).
- **Xác nhận nghiệm thu nội bộ (`PM-03`):** Nguyễn Xuân Sơn (TV2).

### 2.2. Môi trường kiểm thử UAT mô phỏng sát thực tế
- **Mã nguồn:** Nhánh `docs/p29-uat-sprint-3` tách từ `main` (`9bbd08b`).
- **Ứng dụng:** Java `25` LTS, Spring Boot `3.5.16` tại `http://127.0.0.1:8080`, bật `JPA_DDL_AUTO=validate`.
- **Cơ sở dữ liệu:** PostgreSQL `17.12` (Docker container `bluemoon-postgres`), reset nạp mới sạch 14 bảng từ [schema.sql](../../../database/schema.sql), [permissions.sql](../../../database/permissions.sql), [seed_data.sql](../../../database/seed_data.sql); ứng dụng kết nối qua role `bluemoon_app`.
- **Trình duyệt & kiểm tra tệp:** Google Chrome (`1440x900` và `768x1024`, Chrome DevTools Performance Trace/Console/Network) + tải và render ảnh PNG trực quan cho file Phiếu thu PDF (`REC-INV-*.pdf`).

### 2.3. Thứ tự ưu tiên & giảm thiểu rủi ro
- **Thứ tự thực thi:** `P0` (`UAT-S3-01`, `03`, `07`, `11`, `12`) → `P1` (`UAT-S3-02`, `04`–`06`, `08`–`10`, `13`) → `P2` (`UAT-S3-NFR-01`–`03`).
- **Thứ tự dữ liệu an toàn:** Chạy **Lập bảng kê `12/2026` (`UAT-S3-07`, `08`)** bằng đúng 2 biểu phí mẫu gốc (`8.000` + `7.500` = `15.500 đ/m²`) **trước** khi sửa đơn giá biểu phí ở `UAT-S3-04` / `UAT-S3-09` để dễ đối chiếu chính xác từng đồng `BigDecimal` và kiểm chứng hóa đơn cũ không bị đổi giá khi sửa `fee_types`.

---

## 3. BƯỚC 3: DỮ LIỆU MẪU GỐC & MA TRẬN TRUY VẾT

### 3.1. Bộ dữ liệu mẫu thu phí ban đầu (`seed_data.sql`)
- **Tài khoản thử (mật khẩu chung `Password@123`):** `ketoan` (`ROLE_ACCOUNTANT`), `thuquy` (`ROLE_CASHIER`), `admin` (`ROLE_ADMIN`).
- **2 biểu phí mẫu (`active = true`):**
  - `FEE-SVC`: *Phí dịch vụ chung cư (mẫu)* — `SERVICE_MANDATORY` — **`8.000,00 VNĐ/m²/tháng`**
  - `FEE-MGT`: *Phí quản lý vận hành (mẫu)* — `MANAGEMENT_MANDATORY` — **`7.500,00 VNĐ/m²/tháng`**
  - Tổng đơn giá mẫu: **`15.500,00 VNĐ/m²/tháng`**.
- **3 hóa đơn mẫu kỳ `11/2026` (hạn `15/11/2026`):**
  - `P.601` (`75.50 m²`, chủ hộ `Trần Lan Mẫu`): **`1.170.250 đ`** — `PAID` (đã có phiếu thu `REC-INV-...`).
  - `P.602` (`85.00 m²`, chủ hộ `Lê Bình Mẫu`): **`1.317.500 đ`** — `UNPAID`.
  - `P.1204` (`92.00 m²`, chủ hộ `Hoàng Cường Mẫu`): **`1.426.000 đ`** — `UNPAID`.
- **7 căn hộ mẫu sẽ được lập hóa đơn cho kỳ mới `12/2026`** (theo `ApartmentRepository.findAllForBilling()`):
  - `K.101` (`120.00 m²` → `1.860.000 đ`), `TM.201` (`100.00 m²` → `1.550.000 đ`), `P.601` (`75.50 m²` → `1.170.250 đ`), `P.602` (`85.00 m²` → `1.317.500 đ`), `P.701` (`75.50 m²` → `1.170.250 đ`), `P.1204` (`92.00 m²` → `1.426.000 đ`), `PH.3001` (`220.00 m²` → `3.410.000 đ`).

### 3.2. Ma trận truy vết nhanh (16 kịch bản)

| Nhóm | Mã kịch bản | Truy vết | Ưu tiên | Route / Tính năng kiểm thử |
|---|---|---|:---:|---|
| **Nhóm A: RBAC & Điều hướng** | `UAT-S3-01` | `US-SEC-01/02`, `NFR-02` | `P0` | `/admin/fees`, `/admin/invoices`, `/cashier/payments`, `/portal` |
| **Nhóm B: Biểu phí bắt buộc** | `UAT-S3-02` → `05` | `US-005` (AC 1–3), TT `02/2016` | `P0`/`P1` | `/admin/fees`, `/new`, `/{id}/edit`, `/{id}/status` |
| **Nhóm C: Tính phí & Bảng kê** | `UAT-S3-06` → `09` | `US-006` (AC 1–3) | `P0`/`P1` | `/admin/invoices`, `/admin/invoices/generate` |
| **Nhóm D: Quầy thu & PDF** | `UAT-S3-10` → `13` | `US-007` (AC 1–3) | `P0`/`P1` | `/cashier/payments`, `/{id}/pay`, `/receipts/{code}/pdf` |
| **Nhóm E: NFR, DB & Hồi quy** | `UAT-S3-NFR-01` → `03` | `NFR-01..04`, `#P42`–`#P45b` | `P2` | Hiệu năng, Responsive 768px, PostgreSQL & re-test lỗi cũ |

---

## 4. CHI TIẾT 16 KỊCH BẢN KIỂM THỬ CHẤP NHẬN SPRINT 3 (CHẶNG 2)

### Nhóm A — Phân quyền & Điều hướng (`UAT-S3-01`)

| Mã | Mục tiêu & Truy vết | Thao tác kiểm thử | Kết quả kỳ vọng |
|:---:|---|---|---|
| **`UAT-S3-01`** | Xác minh RBAC giữa `ketoan`, `thuquy` và khách chưa đăng nhập<br>*(`P0` · `US-SEC-01/02`, `NFR-02`)* | 1. Truy cập `/admin/fees`, `/admin/invoices`, `/cashier/payments` khi chưa đăng nhập.<br>2. Đăng nhập `thuquy` / `Password@123`: quan sát trang đích sau login và menu sidebar; mở `/cashier/payments`; thử truy cập trực tiếp `/admin/fees`, `/admin/invoices`, `/admin/users`.<br>3. Đăng nhập `ketoan` / `Password@123`: mở `/admin/fees`, `/admin/invoices`, `/cashier/payments` từ sidebar. | 1. Chưa đăng nhập đều chuyển hướng `/login`.<br>2. `thuquy` mở `/cashier/payments` HTTP `200`; bị chặn HTTP `403` hiển thị trang lỗi tiếng Việt `error/403.html` tại `/admin/fees`, `/admin/invoices`, `/admin/users`. *(Ghi nhận vào Bug Log nếu trang sau login của `thuquy` chưa tự dẫn tới `/cashier/payments` hoặc sidebar còn hiện link `/admin/**`.)*<br>3. `ketoan` truy cập HTTP `200` cả 3 màn hình. |

### Nhóm B — Cấu hình & Quản lý Biểu phí (`UAT-S3-02` → `05`)

| Mã | Mục tiêu & Truy vết | Thao tác kiểm thử | Kết quả kỳ vọng |
|:---:|---|---|---|
| **`UAT-S3-02`** | Danh mục biểu phí mẫu & Tạo biểu phí hợp lệ + Chặn trùng mã<br>*(`P1` · `US-005` AC 1)* | 1. Đăng nhập `ketoan`, mở `/admin/fees`.<br>2. Mở `/admin/fees/new`, tạo biểu phí `fee-svc-uat` (thử nhập chữ thường), tên `Phí dịch vụ vệ sinh UAT`, loại `Phí dịch vụ`, đơn giá `2500`, `Đang áp dụng = false` (để không làm thay đổi công thức kỳ `12/2026` ở bước sau), bấm **Tạo biểu phí**.<br>3. Thử tạo lại mã `FEE-SVC` hoặc `fee-svc-uat`. | 1. Hiển thị đủ `2` biểu phí mẫu `FEE-SVC` (`8,000.00 đ`) và `FEE-MGT` (`7,500.00 đ`).<br>2. Chuẩn hóa `FEE-SVC-UAT`, flash `"Đã tạo biểu phí."`, lưu bền vững trong DB.<br>3. Chặn tạo trùng mã biểu phí bằng thông báo tiếng Việt. |
| **`UAT-S3-03`** | **Chặn biên đơn giá theo Thông tư `02/2016/TT-BXD`**<br>*(`P0` · `US-005` AC 1–2)* | Trên `/admin/fees/new`:<br>1. Chọn `Phí dịch vụ` (`SERVICE_MANDATORY`), thử nhập `2499`, `16501`, `0`, `-1000`, `5000.123`.<br>2. Đổi sang `Phí quản lý` (`MANAGEMENT_MANDATORY`), thử nhập `6999`, `6999.99`, và kiểm tra biên hợp lệ `7000` (hoặc tạo tạm `active = false`).<br>3. Kiểm tra cả kiểm chứng phía client JS lẫn phía server. | 1. Chặn mọi đơn giá Phí dịch vụ ngoài `2.500 – 16.500 VNĐ/m²/tháng` hoặc quá 2 chữ số thập phân kèm thông báo tiếng Việt rõ ràng.<br>2. Chặn Phí quản lý `< 7.000 VNĐ/m²/tháng`, chấp nhận biên `7.000`. Không lưu dữ liệu sai vào PostgreSQL. |
| **`UAT-S3-04`** | Cập nhật đơn giá biểu phí & khóa `feeCode`<br>*(`P1` · `US-005` AC 1, 3)* | *(Chạy sau khi hoàn tất `UAT-S3-07`/`08`)*<br>1. Bấm **Sửa** trên `FEE-SVC-UAT`: kiểm tra ô `Mã biểu phí`, đổi đơn giá từ `2500` → `16500` (biên trên hợp lệ), cập nhật mô tả, bấm **Lưu thay đổi**.<br>2. Thử sửa `FEE-SVC` từ `8000` → `9000` để đối chiếu bất biến hóa đơn ở `UAT-S3-09`. | 1. Ô `Mã biểu phí` ở trạng thái `readonly`, lưu thành công với flash `"Đã cập nhật biểu phí."`.<br>2. Bảng `audit_logs` ghi đủ hành động cập nhật biểu phí kèm `user_id = ketoan`. |
| **`UAT-S3-05`** | Bật/tắt trạng thái áp dụng biểu phí & chặn lập bảng kê khi tắt hết<br>*(`P1` · `US-005` AC 1, 3)* | 1. Trên `/admin/fees`, bấm **Kích hoạt** rồi **Ngừng áp dụng** trên `FEE-SVC-UAT`.<br>2. Quan sát bộ đếm `Đang áp dụng` và nút đổi màu/nhãn. | 1. Flash `"Đã bật biểu phí."` / `"Đã tắt biểu phí."`, badge trạng thái và thẻ đếm `Đang áp dụng` cập nhật khớp 100%.<br>2. Ghi nhận vào `audit_logs`. |

### Nhóm C — Tính phí Tự động & Bảng kê Hàng tháng (`UAT-S3-06` → `09`)

| Mã | Mục tiêu & Truy vết | Thao tác kiểm thử | Kết quả kỳ vọng |
|:---:|---|---|---|
| **`UAT-S3-06`** | Tra cứu bảng kê kỳ mẫu `11/2026`<br>*(`P1` · `US-006` AC 1–2)* | Đăng nhập `ketoan`, mở `/admin/invoices`, chọn `Tháng = 11`, `Năm = 2026`, bấm **Tra cứu**. | Hiển thị đúng `3` hóa đơn mẫu: `P.601` (`75.50 m²`, `1.170.250 đ`, **Đã nộp**), `P.602` (`85.00 m²`, `1.317.500 đ`, **Chưa nộp**), `P.1204` (`92.00 m²`, `1.426.000 đ`, **Chưa nộp**). |
| **`UAT-S3-07`** | **Lập bảng kê kỳ mới `12/2026` & Đối chiếu công thức `BigDecimal`**<br>*(`P0` · `US-006` AC 1–2)* | Trong mục **Lập bảng kê thu phí**, chọn `Tháng = 12`, `Năm = 2026`, `Hạn nộp = 2026-12-31`, bấm **Lập bảng kê tháng**. | 1. Flash `"Đã tạo 7 hóa đơn; bỏ qua 0 hóa đơn đã có."`.<br>2. Bảng kê tháng `12/2026` hiển thị đủ `7` căn hộ (`K.101` `1.860.000 đ`, `TM.201` `1.550.000 đ`, `P.601` `1.170.250 đ`, `P.602` `1.317.500 đ`, `P.701` `1.170.250 đ`, `P.1204` `1.426.000 đ`, `PH.3001` `3.410.000 đ`), tất cả ở trạng thái **`Chưa nộp`**. |
| **`UAT-S3-08`** | Chống lập trùng hóa đơn trong cùng kỳ `12/2026`<br>*(`P1` · `US-006` AC 2)* | Giữ nguyên `Tháng = 12`, `Năm = 2026`, bấm **Lập bảng kê tháng** lần thứ 2. | Flash `"Đã tạo 0 hóa đơn; bỏ qua 7 hóa đơn đã có."`; số dòng hóa đơn tháng `12/2026` giữ nguyên `7`, không sinh hóa đơn trùng. |
| **`UAT-S3-09`** | Chặn biên lập bảng kê & Bất biến đơn giá hóa đơn cũ<br>*(`P1` · `US-006` AC 1–3)* | 1. Thử nhập `Năm = 2019` hoặc xóa trống `Hạn nộp` rồi submit.<br>2. Sau khi sửa `FEE-SVC` từ `8.000` → `9.000` (`UAT-S3-04`), quay lại tra cứu bảng kê `11/2026` và `12/2026`. | 1. Trình duyệt / server chặn submit, không tạo hóa đơn sai kỳ.<br>2. Tổng tiền và `invoice_items` của các hóa đơn `11/2026`, `12/2026` đã lập **giữ nguyên** theo đơn giá cũ (`8.000` + `7.500`), không bị đổi hồi tố. |

### Nhóm D — Quầy thu ngân, Gạch nợ `@Version` & Phiếu thu PDF (`UAT-S3-10` → `13`)

| Mã | Mục tiêu & Truy vết | Thao tác kiểm thử | Kết quả kỳ vọng |
|:---:|---|---|---|
| **`UAT-S3-10`** | Thủ quỹ tra cứu công nợ căn hộ tại `/cashier/payments`<br>*(`P1` · `US-007` AC 1)* | 1. Đăng nhập **`thuquy`** / `Password@123`, mở `/cashier/payments`.<br>2. Nhập `P.602` rồi bấm **Tìm hóa đơn**.<br>3. Thử nhập từ khóa không khớp (`P.9999`) và bấm **Xóa tìm kiếm**. | 1. Màn hình ban đầu hiện khung *"Tra cứu căn hộ để bắt đầu"*.<br>2. Tìm `P.602` hiển thị `2` hóa đơn `Chưa nộp` (`11/2026` & `12/2026`, mỗi hóa đơn `1.317.500 đ`, chi tiết đủ `FEE-SVC` & `FEE-MGT`), **Tổng nợ căn hộ: `2,635,000 đ`**.<br>3. Tìm `P.9999` hiện trạng thái rỗng sạch sẽ; xóa tìm kiếm trở lại màn hình đầu. |
| **`UAT-S3-11`** | **Thủ quỹ gạch nợ tiền mặt & chuyển khoản**<br>*(`P0` · `US-007` AC 2)* | 1. Tại `P.602`, chọn hóa đơn kỳ `11/2026`, nhập `Người nộp tiền = Lê Bình Mẫu`, chọn `Hình thức = Tiền mặt`, bấm **Xác nhận gạch nợ**.<br>2. Tìm `P.1204`, chọn hóa đơn kỳ `11/2026`, nhập `Người nộp tiền = Hoàng Cường Mẫu`, chọn `Hình thức = Chuyển khoản`, bấm **Xác nhận gạch nợ**. | 1–2. Flash `"Đã ghi nhận thanh toán."`; hóa đơn chuyển ngay sang mục **Hóa đơn đã thanh toán** (`Đã nộp`), hiện nút **In/Tải Phiếu thu PDF** (`REC-INV-{id}`); tổng nợ căn hộ tự trừ đúng số đã nộp; DB lưu `paid_by_user_id = thuquy`, `version` tăng `+1`, `receipts` và `audit_logs` (`PAY_INVOICE`) ghi đủ. |
| **`UAT-S3-12`** | **Chống gạch nợ trùng bằng khóa lạc quan `@Version`**<br>*(`P0` · `US-007` AC 2)* | 1. Với hóa đơn `P.602` kỳ `12/2026` (`version = 0`): gửi 1 yêu cầu gạch nợ hợp lệ thành công.<br>2. Gửi tiếp yêu cầu gạch nợ thứ 2 dùng đúng `expectedVersion = 0` cũ (mô phỏng 2 tab/2 nhân viên bấm đồng thời). | 1. Giao dịch 1 thành công (`302`, tạo đúng 1 `Receipt`).<br>2. Giao dịch 2 bị chặn **HTTP `409 Conflict`** (*"Hóa đơn đã thay đổi hoặc đã được thanh toán. Vui lòng tải lại."*), DB vẫn chỉ có **1** biên lai duy nhất. *(Ghi nhận UX nếu `409` trả JSON thô thay vì flash HTML.)* |
| **`UAT-S3-13`** | **Tải & Kiểm tra thực tế file Phiếu thu PDF (`REC-INV-*.pdf`)**<br>*(`P1` · `US-007` AC 3)* | 1. Bấm **In/Tải Phiếu thu PDF** trên hóa đơn `P.602` kỳ `11/2026` (Tiền mặt) và `P.1204` kỳ `11/2026` (Chuyển khoản).<br>2. Tải về và render ảnh kiểm tra trực quan toàn bộ nội dung PDF. | 1. HTTP `200`, `application/pdf`, thời gian kết xuất `< 3 giây`.<br>2. Khổ A4, tiếng Việt sắc nét không vỡ dấu (`NotoSans-Regular.ttf`), khớp **100%** tiêu đề `PHIẾU THU PHÍ BẮT BUỘC`, mã phiếu, mã căn, chủ hộ hiện tại (`Lê Bình Mẫu` / `Hoàng Cường Mẫu`), kỳ `11/2026`, người nộp, người thu (`thuquy`), hình thức (`Tiền mặt` / `Chuyển khoản`), bảng 2 dòng phí và tổng tiền (`1317500.00 VNĐ` / `1426000.00 VNĐ`). |

### Nhóm E — Phi chức năng, PostgreSQL & Hồi quy S1–S2 (`UAT-S3-NFR-01` → `03`)

| Mã | Mục tiêu & Truy vết | Thao tác kiểm thử | Kết quả kỳ vọng |
|:---:|---|---|---|
| **`UAT-S3-NFR-01`** | Hiệu năng tải trang, lập bảng kê & xuất Phiếu thu PDF<br>*(`P2` · `NFR-01`)* | Đo bằng Chrome DevTools Trace/Network trên `/admin/fees`, `/admin/invoices`, `/cashier/payments?q=P.602` và endpoint tải PDF. | Toàn bộ trang và PDF hoàn tất `<= 3000 ms`, CLS `0.00`. |
| **`UAT-S3-NFR-02`** | Responsive Desktop/Tablet, Console/CSRF & **Hồi quy bản vá `#P42`–`#P45b`**<br>*(`P2` · `NFR-02`, `NFR-04`)* | 1. Kiểm tra `/admin/fees`, `/admin/invoices`, `/cashier/payments` ở `1440x900` và `768x1024`, theo dõi Console (`0` lỗi JS).<br>2. **Re-test lỗi đã vá S1–S2:** trang `error/403.html`, Tablet `768px` (nút `☰` mở/đóng sidebar), thông báo tiếng Việt Căn hộ (`#P43`), lỗi lọc `minFloor > maxFloor` & cột độ tuổi trên `/admin/residents` (`#P45a`), nhãn tiếng Việt Topbar/user. | 1. Desktop & Tablet hiển thị gọn, nút `☰` hoạt động tại `768px`, `0` lỗi Console JS, không lặp `_csrf`.<br>2. Xác nhận các bản vá `BUG-01..06` và `BUG-S2-01..04` hoạt động đúng trên trình duyệt. |
| **`UAT-S3-NFR-03`** | Đối soát dữ liệu & `audit_logs` trên PostgreSQL 17<br>*(`P2` · `NFR-03`)* | Truy vấn trực tiếp `fee_types`, `invoices`, `invoice_items`, `receipts`, `audit_logs` bằng role `bluemoon_app` sau phiên UAT. | Số liệu `BigDecimal` khớp 100% UI và PDF; mỗi hóa đơn `PAID` chỉ có đúng `1` `receipt` (`MANDATORY_FEE`); `audit_logs` ghi đủ `FeeType`, `GENERATE_MONTHLY`, `PAY_INVOICE`; `leaked_rows = 0`. |

---

## 5. BƯỚC 4–6: QUY TẮC THỰC THI, BUG LOG & NGHIỆM THU `v0.3.0`

- **Thang mức độ lỗi:** `Blocker` / `Critical` (chặn `v0.3.0`) vs `Major` / `Minor` (chấp nhận có điều kiện kèm cam kết vá trước Code Freeze `v1.0`).
- **Hồ sơ thực thi:** Kết quả thực chạy, ảnh đối chiếu Phiếu thu PDF, bằng chứng SQL PostgreSQL 17, Bug Log và khung xác nhận `PM-03` sẽ được ghi nhận đầy đủ tại `docs/sprints/sprint-2-3-4/UAT_REPORT_SPRINT_3.md` ngay sau khi hoàn tất Bước 4.
