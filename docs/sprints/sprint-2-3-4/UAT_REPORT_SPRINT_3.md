# BÁO CÁO KẾT QUẢ KIỂM THỬ CHẤP NHẬN NGƯỜI DÙNG (UAT REPORT) — SPRINT 3 (CHẶNG 2)
## Dự án: BlueMoon BFMS — Phần mềm Quản lý Chung cư BlueMoon
### Học phần: Nhập môn Công nghệ Phần mềm (IT3180) — Nhóm 13, SoICT / HUST

- **Mã phần việc:** `#P29` (`BA-S3-01`)
- **Ngày thực thi UAT:** `22/12/2026` (`15:48 – 16:09 GMT+7`)
- **Người thực thi & lập báo cáo:** Phạm Nam Khánh (TV1 — Điều phối Sprint / BA & UAT) *(kết hợp kiểm thử trình duyệt Chrome, kiểm chứng khóa lạc quan `@Version`, mở ảnh render Phiếu thu PDF và đối soát PostgreSQL 17)*
- **Người kiểm tra & nghiệm thu nội bộ (`PM-03`):** Nguyễn Xuân Sơn (TV2 — Trưởng nhóm) — **`[ ] Chờ kiểm tra và ký xác nhận`**
- **Tài liệu kịch bản nguồn:** [UAT_SCENARIOS_SPRINT_3.md](UAT_SCENARIOS_SPRINT_3.md)
- **Quy chuẩn đối chiếu:** [PROJECT_CONVENTIONS.md](../../PROJECT_CONVENTIONS.md) | [05_chi_tiet_us_va_acceptance_criteria.md](../../01_requirements_and_planning/05_chi_tiet_us_va_acceptance_criteria.md)

---

## 1. MÔI TRƯỜNG & ĐIỀU KIỆN THỰC THI THỰC TẾ (BƯỚC 4 UAT)

| Thành phần | Thông số thực tế khi chạy UAT |
|---|---|
| **Nhánh / Commit kiểm thử** | `docs/p29-uat-sprint-3` rebase trên `main` tại `e6feef3` (đã gồm trọn bộ `#P19`–`#P28`, bản vá S1–S2 `#P42`–`#P45b`, và bản vá điều hướng + sidebar Thủ quỹ PR `#181` `#P46b` & PR `#182` `#P46a`) |
| **Nền tảng ứng dụng** | Java `25` LTS, Spring Boot `3.5.16`, Hibernate `6.6.53.Final` (`JPA_DDL_AUTO=validate`), chạy tại `http://127.0.0.1:8080` |
| **Cơ sở dữ liệu** | PostgreSQL `17.12` (Docker container `bluemoon-postgres`), nạp sạch 14 bảng từ [schema.sql](../../../database/schema.sql), [permissions.sql](../../../database/permissions.sql), [seed_data.sql](../../../database/seed_data.sql); ứng dụng kết nối qua role `bluemoon_app` |
| **Trình duyệt & Khung hình** | Google Chrome (kèm Chrome DevTools Performance Trace / Console / Network); Desktop `1440x900` và Tablet `768x1024` |
| **Tài khoản & Dữ liệu thử** | 100% dữ liệu giả theo `seed_data.sql` (`ketoan`, `thuquy` / `Password@123`; `7` căn hộ mẫu, `2` biểu phí mẫu `FEE-SVC` & `FEE-MGT`, `3` hóa đơn mẫu `11/2026`, lập mới `7` hóa đơn kỳ `12/2026`) |

---

## 2. TỔNG HỢP KẾT QUẢ KIỂM THỬ 16 KỊCH BẢN

| Nhóm kiểm thử | Ưu tiên | Tổng ca | Pass | Fail | Tỷ lệ Pass |
|---|:---:|:---:|:---:|:---:|:---:|
| **Nhóm A: RBAC & Điều hướng (`#P46a`, `#P46b`)** (`UAT-S3-01`) | `P0` | 1 | **1** | 0 | **100%** |
| **Nhóm B: Biểu phí bắt buộc (Thông tư 02/2016)** (`UAT-S3-02..05`) | `P0`/`P1` | 4 | **4** | 0 | **100%** |
| **Nhóm C: Tính phí tự động & Bảng kê tháng** (`UAT-S3-06..09`) | `P0`/`P1` | 4 | **4** | 0 | **100%** |
| **Nhóm D: Quầy thu ngân, `@Version` & Phiếu thu PDF** (`UAT-S3-10..13`) | `P0`/`P1` | 4 | **4** | 0 | **100%** |
| **Nhóm E: Phi chức năng, PostgreSQL & Hồi quy S1–S2** (`UAT-S3-NFR-01..03`) | `P2` | 3 | **3** | 0 | **100%** |
| **TỔNG CỘNG CHẶNG 2 (SPRINT 3)** | **P0–P2** | **16** | **16** | **0** | **100%** |

### 2.1. Bảng kết quả chi tiết từng kịch bản

| Mã kịch bản | Tên kịch bản | Truy vết | Kết quả | Quan sát thực tế & Đối soát |
|:---:|---|---|:-:|:---|
| `UAT-S3-01` | RBAC, điều hướng `thuquy` & sidebar phân quyền | `US-SEC-01/02`, `#P46a/b` | **Pass** | Chưa login → `/login`. `thuquy` đăng nhập đáp thẳng `/cashier/payments`, sidebar chỉ hiện đúng `2` mục (**Quầy thu tiền**, **Thu quỹ tự nguyện**), bấm logo `BlueMoon` (`/`) ở lại `/cashier/payments`; vào `/admin/fees`, `/admin/invoices`, `/admin/users` đều trả `403` bằng trang tiếng Việt `error/403.html`. `ketoan` mở HTTP `200` cả 3 màn hình, ẩn `Tổng quan` & `Quản lý tài khoản`. |
| `UAT-S3-02` | Danh mục biểu phí mẫu, tạo mới & chặn trùng mã | `US-005` AC 1 | **Pass** | Ban đầu có `FEE-SVC` (`8,000.00 đ`) & `FEE-MGT` (`7,500.00 đ`). Tạo `fee-svc-uat` (`2500`, `active=false`) chuẩn hóa thành `FEE-SVC-UAT` với flash `"Đã tạo biểu phí."` (`3` tổng / `2` đang áp dụng). Thử trùng `FEE-SVC` bị chặn *"Mã biểu phí đã tồn tại."* |
| `UAT-S3-03` | Chặn biên đơn giá Thông tư `02/2016/TT-BXD` (`P0`) | `US-005` AC 1–2 | **Pass** | `SERVICE_MANDATORY`: chặn đủ `2499`, `16501`, `0` (*"Phí dịch vụ phải từ 2.500 đến 16.500 VNĐ/m²/tháng."*) và `-1000`, `5000.123` (*"Đơn giá phải là số dương, tối đa 2 chữ số thập phân."*). `MANAGEMENT_MANDATORY`: chặn `6999` (*"Phí quản lý tối thiểu là 7.000 VNĐ/m²/tháng."*). |
| `UAT-S3-04` | Sửa đơn giá biểu phí & khóa `feeCode` | `US-005` AC 1, 3 | **Pass** | Ô `feeCode` ở trạng thái `readonly`. Sửa `FEE-SVC-UAT` → `16,500.00 đ` và `FEE-SVC` `8,000` → `9,000.00 đ` đều lưu thành công (`"Đã cập nhật biểu phí."`) và ghi `UPDATE` vào `audit_logs` (`user_id = 2`). |
| `UAT-S3-05` | Bật/tắt trạng thái áp dụng biểu phí | `US-005` AC 1, 3 | **Pass** | Bấm **Kích hoạt** (`"Đã bật biểu phí."`, `Đang áp dụng = 3`) rồi **Ngừng áp dụng** (`"Đã tắt biểu phí."`, `Đang áp dụng = 2`) trên `FEE-SVC-UAT`; ghi đủ `ACTIVATE`/`DEACTIVATE` vào `audit_logs`. |
| `UAT-S3-06` | Tra cứu bảng kê mẫu `11/2026` | `US-006` AC 1–2 | **Pass** | Hiển thị đúng `3` hóa đơn mẫu: `P.601` (`1,170,250 đ`, `Đã nộp`), `P.602` (`1,317,500 đ`, `Chưa nộp`), `P.1204` (`1,426,000 đ`, `Chưa nộp`). |
| `UAT-S3-07` | Lập bảng kê `12/2026` & độ chính xác `BigDecimal` (`P0`) | `US-006` AC 1–2 | **Pass** | Flash `"Đã tạo 7 hóa đơn; bỏ qua 0 hóa đơn đã có."`. Toàn bộ `7` căn tính chính xác theo `15.500 đ/m²` (`K.101` `1,860,000 đ`, `TM.201` `1,550,000 đ`, `P.601` `1,170,250 đ`, `P.602` `1,317,500 đ`, `P.701` `1,170,250 đ`, `P.1204` `1,426,000 đ`, `PH.3001` `3,410,000 đ`), tất cả ở trạng thái `Chưa nộp`. |
| `UAT-S3-08` | Chống lập trùng hóa đơn cùng kỳ `12/2026` | `US-006` AC 2 | **Pass** | Chạy lần 2 kỳ `12/2026` trả `"Đã tạo 0 hóa đơn; bỏ qua 7 hóa đơn đã có."`, giữ nguyên `7` dòng không sinh trùng. |
| `UAT-S3-09` | Chặn biên lập bảng kê & bất biến hóa đơn cũ | `US-006` AC 1–3 | **Pass** | `periodYear=2019` và trống `dueDate` bị chặn trước submit. Sau khi đổi `FEE-SVC` từ `8.000` → `9.000`, hóa đơn `11/2026` và `12/2026` vẫn giữ nguyên số tiền cũ (`1,170,250 đ`, `1,317,500 đ`, `1,426,000 đ`). |
| `UAT-S3-10` | Thủ quỹ tra cứu công nợ căn hộ tại `/cashier/payments` | `US-007` AC 1 | **Pass** | Tìm `P.9999` hiện trạng thái rỗng sạch sẽ; tìm `P.602` hiện đủ `2` hóa đơn `Chưa nộp` (`11/2026`, `12/2026`), chi tiết từng khoản `FEE-SVC`/`FEE-MGT` và `Tổng nợ căn hộ: 2,635,000 đ`. |
| `UAT-S3-11` | Thủ quỹ gạch nợ Tiền mặt & Chuyển khoản (`P0`) | `US-007` AC 2 | **Pass** | Gạch nợ `P.602` `11/2026` (`Tiền mặt`, `Lê Bình Mẫu`) và `P.1204` `11/2026` (`Chuyển khoản`, `Hoàng Cường Mẫu`) trả `"Đã ghi nhận thanh toán."`, chuyển sang bảng **Hóa đơn đã thanh toán** kèm nút tải `REC-INV-2` và `REC-INV-3`, trừ đúng tổng nợ căn hộ. *(Ghi chú `BUG-S3-01`: cột `Ngày thanh toán` trên UI hiện giờ UTC `09:01` thay vì `16:01` GMT+7.)* |
| `UAT-S3-12` | Chống gạch nợ trùng bằng khóa lạc quan `@Version` (`P0`) | `US-007` AC 2 | **Pass** | Trên `P.602` `12/2026` (`id=7`, `expectedVersion=0`): lượt 1 trả `HTTP 302` (tạo đúng `1` biên lai `REC-INV-7`, `version` tăng lên `1`); lượt 2 gửi lại đúng `expectedVersion=0` bị chặn **`HTTP 409 Conflict`**, DB chỉ có duy nhất `1` bản ghi biên lai cho `invoice_id=7`. *(Ghi chú `BUG-S3-02`: phản hồi `409` trả `Content-Type: application/json`.)* |
| `UAT-S3-13` | Tải & kiểm tra trực quan file Phiếu thu PDF (`REC-INV-*.pdf`) | `US-007` AC 3 | **Pass** | Tải `REC-INV-2.pdf` (`19,190 B`, `37.9 ms`), `REC-INV-3.pdf` (`19,568 B`, `28.9 ms`), `REC-INV-7.pdf` (`19,186 B`, `28.7 ms`) đều `HTTP 200`, `application/pdf`, `%PDF-1.5`. Ảnh render trực quan khớp **100%** tiêu đề, mã phiếu, mã căn, chủ hộ hiện tại, kỳ `11/2026`, người nộp, người thu (`thuquy`), ngày thu đúng giờ VN (`16:01` / `16:03`), hình thức (`Tiền mặt` / `Chuyển khoản`), bảng 2 dòng phí và tổng tiền, font tiếng Việt sắc nét. *(Ghi chú `BUG-S3-03`.)* |
| `UAT-S3-NFR-01` | Hiệu năng tải trang, bảng kê & xuất PDF (`<= 3000 ms`) | `NFR-01` | **Pass** | Chrome Trace: `/cashier/payments?q=P.602` (`TTFB 47 ms`, `LCP 153 ms`, `CLS 0.00`), `/admin/fees` (`TTFB 21 ms`, `LCP 183 ms`, `CLS 0.00`), `/admin/invoices?periodMonth=12&periodYear=2026` (`TTFB 41 ms`, `LCP 161 ms`, `CLS 0.00`); tải PDF `28.7–37.9 ms`. |
| `UAT-S3-NFR-02` | Responsive `1440x900`/`768x1024`, Console & Hồi quy S1–S2 | `NFR-02`, `NFR-04`, `#P42`–`#P45b` | **Pass** | `0` lỗi Console JS; tại `768x1024` nút `☰` đóng/mở sidebar trơn tru, không vỡ trang (`BUG-02` đã khắc phục). Xác nhận hồi quy Pass: trang `403.html` (`BUG-01`), nhãn loại căn tiếng Việt (`BUG-03`), cột `ĐỘ TUỔI` (`BUG-S2-03`), lỗi lọc `minFloor > maxFloor` (`BUG-S2-01`) và Topbar hiển thị tên/vai trò (`#167`). |
| `UAT-S3-NFR-03` | Đối soát dữ liệu & `audit_logs` PostgreSQL 17 | `NFR-03` | **Pass** | Truy vấn trực tiếp `bluemoon_app`: `3` `fee_types`, `10` `invoices` (`4 PAID` đều `version=1`, `6 UNPAID` đều `version=0`), `6` `receipts` (`4 MANDATORY_FEE` khớp 1-1 với `4` hóa đơn `PAID` + `2 VOLUNTARY_FUND` tách biệt), `19` `audit_logs`, `leaked_rows = 0`. |

---

## 3. BẰNG CHỨNG KIỂM TRA PHIẾU THU PDF & ĐỐI SOÁT POSTGRESQL 17

### 3.1. Kiểm tra trực quan Phiếu thu PDF (`REC-INV-2.pdf` & `REC-INV-3.pdf`)
- **`REC-INV-2.pdf` (`P.602`, Tiền mặt — `19,190 B`, `37.9 ms`):** Tiêu đề `PHIẾU THU PHÍ BẮT BUỘC`, `Mã phiếu: REC-INV-2`, `Mã căn: P.602`, `Chủ hộ hiện tại: Lê Bình Mẫu`, `Kỳ thu: 11/2026`, `Người nộp: Lê Bình Mẫu`, `Người thu: thuquy`, `Ngày thu: 22/12/2026 16:01`, `Hình thức: Tiền mặt`, bảng `85.00 m² × 8000.00 = 680000.00` + `85.00 m² × 7500.00 = 637500.00`, `Tổng tiền: 1317500.00 VNĐ`.
- **`REC-INV-3.pdf` (`P.1204`, Chuyển khoản — `19,568 B`, `28.9 ms`):** `Mã phiếu: REC-INV-3`, `Mã căn: P.1204`, `Chủ hộ hiện tại: Hoàng Cường Mẫu`, `Kỳ thu: 11/2026`, `Người nộp: Hoàng Cường Mẫu`, `Người thu: thuquy`, `Ngày thu: 22/12/2026 16:03`, `Hình thức: Chuyển khoản`, bảng `92.00 × 8000.00 = 736000.00` + `92.00 × 7500.00 = 690000.00`, `Tổng tiền: 1426000.00 VNĐ`.
- **Phông chữ:** Nhúng `NotoSans-Regular.ttf` sắc nét, không lỗi dấu tiếng Việt trên toàn bộ tài liệu.

### 3.2. Kết quả truy vấn đối soát trên PostgreSQL 17 (`bluemoon_app`)
- **`fee_types` (`3` dòng):** `FEE-SVC` (`9000.00`, `t`), `FEE-MGT` (`7500.00`, `t`), `FEE-SVC-UAT` (`16500.00`, `f`).
- **`invoices` (`10` dòng):** `3` hóa đơn `11/2026` đều `PAID` (`version = 1`, `paid_by_user_id = 3`); `7` hóa đơn `12/2026` trong đó `P.602` (`id=7`) đã `PAID` (`version = 1`, `paid_by_user_id = 3`) và `6` căn còn lại `UNPAID` (`version = 0`).
- **`receipts` (`6` dòng):** `4` biên lai `MANDATORY_FEE` (`RCP-FEE-202611-0001` cho `id=1`, `REC-INV-2`, `REC-INV-3`, `REC-INV-7`) + `2` biên lai `VOLUNTARY_FUND` mẫu độc lập (không trộn nợ).
- **`audit_logs` (`19` dòng):** Đầy đủ `CREATE`/`ACTIVATE`/`DEACTIVATE`/`UPDATE` `FeeType`, `2` lượt `GENERATE_MONTHLY` (`created 7 / skipped 0` và `created 0 / skipped 7`), `3` lượt `PAY_INVOICE` (`REC-INV-2`, `REC-INV-3`, `REC-INV-7`), `LOGIN_SUCCESS`, `leaked_rows = 0`.

---

## 4. BƯỚC 5: GHI NHẬN LỖI NHỎ (MINOR BUG LOG) & THƯƠNG LƯỢNG

### 4.1. Danh sách quan sát phát sinh ở Chặng 2 (`0 Blocker`, `0 Critical`, `0 Major`, `3 Minor`)

| Mã lỗi | Kịch bản / Truy vết | Mức độ | Mô tả chi tiết & Bối cảnh tái hiện | Phụ trách đề xuất | Trạng thái |
|:---:|---|:---:|---|:---:|:---:|
| **`BUG-S3-01`** | `UAT-S3-11` / `NFR-04` | `Minor` | Trên bảng **Hóa đơn đã thanh toán** của [cashier/payment.html](../../../src/main/resources/templates/cashier/payment.html#L174), cột `Ngày thanh toán` format trực tiếp `invoice.paidAt` (lưu theo UTC) nên hiển thị `22/12/2026 09:01`, lệch `-7` giờ so với giờ Việt Nam `22/12/2026 16:01` in trên Phiếu thu PDF (`Asia/Ho_Chi_Minh`). | Đức Anh / Sơn | Open |
| **`BUG-S3-02`** | `UAT-S3-12` / `NFR-04` | `Minor` | Khi xảy ra xung đột gạch nợ `@Version` (`HTTP 409 Conflict`), server chặn đúng giao dịch trùng nhưng [CashierController.java](../../../src/main/java/com/bluemoon/bfms/controller/CashierController.java#L105-L108) trả `ResponseEntity` dạng `application/json` thay vì redirect kèm flash `errorMessage` tiếng Việt về `/cashier/payments`. | Sơn | Open |
| **`BUG-S3-03`** | `UAT-S3-13` / `NFR-04` | `Minor` | Phiếu thu PDF xuất từ [ReceiptPdfService.java](../../../src/main/java/com/bluemoon/bfms/service/ReceiptPdfService.java#L99-L107) in số tiền dạng chuỗi thô không dấu phân cách hàng nghìn (`1317500.00 VNĐ` thay vì `1.317.500 VNĐ`) và chưa có ô ký tên Người nộp / Thủ quỹ ở cuối phiếu. | Sơn | Open |

### 4.2. Đánh giá thương lượng
- Toàn bộ **16/16 kịch bản** (`100%` `P0`, `P1`, `P2`) đạt, `0` lỗi Blocker/Critical/Major; toàn bộ các lỗi UAT Sprint 1 & 2 (`BUG-01..06`, `BUG-S2-01..04`) cùng điều hướng Thủ quỹ (`#P46a`, `#P46b`) đều xác nhận đã khắc phục triệt để.
- Ba ghi chú `BUG-S3-01..03` đều ở mức `Minor` thẩm mỹ/hiển thị, không ảnh hưởng tính đúng đắn tài chính hay bảo mật; có thể hoàn thiện nhanh trước khi đóng băng `v1.0.0` (lưu ý nhánh `origin/fix/sprint4-pdf-money-precision-173` của nhóm có thể đang tinh chỉnh phần định dạng số tiền PDF).

---

## 5. BƯỚC 6: ĐỀ XUẤT QUYẾT ĐỊNH NGHIỆM THU CHO MỐC `v0.3.0`

### 5.1. Đề xuất kết quả UAT từ BA / UAT (Phạm Nam Khánh — TV1)
- **Đề xuất:** **Chấp nhận chính thức (Accepted — kèm 3 ghi chú cải thiện Minor `BUG-S3-01..03` trước `v1.0`)** cho UAT Chặng 2 (Sprint 3 — `#P29`).
- **Căn cứ:** `16/16` kịch bản Pass (`100%`), `0` Blocker/Critical/Major, tính phí `BigDecimal` chuẩn xác từng đồng, khóa `@Version` chặn `409 Conflict` bảo toàn `1` biên lai duy nhất, Phiếu thu PDF tiếng Việt sắc nét khớp `100%` dữ liệu, hiệu năng `TTFB 21–47 ms / LCP <= 183 ms / PDF <= 38 ms`, và xác nhận hồi quy sạch các bản vá Sprint 1–2.

### 5.2. Phạm vi & giới hạn xác minh
- Báo cáo xác minh kết quả **UAT trực tiếp trên Chrome + kiểm chứng `409 Conflict` `@Version` + ảnh render Phiếu thu PDF + PostgreSQL 17 thật** cho phạm vi `#P29`.
- PR này không chạy lại `./mvnw clean verify -Psprint1-quality` (chỉ bổ sung hồ sơ UAT; nên chạy cổng Maven 1 lần trên `main` ngay trước khi gắn tag `v0.3.0`).

### 5.3. Khung xác nhận nghiệm thu nội bộ (`PM-03`)
- **Người lập báo cáo UAT (TV1 — Khánh):** Đã thực thi và tổng hợp kết quả ngày `22/12/2026`.
- **Trưởng nhóm xác nhận nghiệm thu nội bộ (`PM-03` — TV2 Sơn):**
  - Quyết định: `[ ] Chấp nhận chính thức`  `[ ] Chấp nhận có điều kiện`  `[ ] Từ chối`
  - Ngày xác nhận & Ghi chú: `____________________`
