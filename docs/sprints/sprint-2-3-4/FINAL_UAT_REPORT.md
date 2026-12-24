# BÁO CÁO KẾT QUẢ KIỂM THỬ CHẤP NHẬN TỔNG THỂ (FINAL UAT REPORT) — PHIÊN BẢN v1.0
## Dự án: BlueMoon BFMS — Phần mềm Quản lý Chung cư BlueMoon
### Học phần: Nhập môn Công nghệ Phần mềm (IT3180) — Nhóm 13, SoICT / HUST

- **Mã phần việc:** `#P39` (`BA-S4-01`) — GitHub Issue `#124`
- **Phạm vi nghiệm thu:** Toàn bộ 4 luồng nghiệp vụ cốt lõi phiên bản `v1.0` (`US-SEC-01`, `US-SEC-02`, `US-001` → `US-011`, `RAW-001` → `RAW-028`, `NFR-01` → `NFR-05`, 4 bất biến nghiệp vụ pháp lý) và kiểm thử hồi quy toàn bộ các bản vá Sprint 1–3 (`#P42`–`#P47b`)
- **Ngày thực thi Final UAT:** `23/12/2026` (`13:44 – 13:58 GMT+7`)
- **Người thực thi & lập báo cáo:** Phạm Nam Khánh (TV1 — Điều phối Sprint / BA & UAT) *(thực thi trực tiếp trên Google Chrome, kiểm chứng `HTTP 302/409` `@Version`, giải nén đối soát `.xlsx`, mở kiểm tra trực quan 5 ảnh render `.pdf` và truy vấn trực tiếp PostgreSQL `17.12`)*
- **Người kiểm tra & nghiệm thu nội bộ (`PM-03` / `#P41a`):** Nguyễn Xuân Sơn (TV2 — Trưởng nhóm) — **`[x] Đã kiểm tra và ký xác nhận`** (`24/12/2026` — commit `d0857c2`)
- **Tài liệu đối chiếu:**
  - [PROJECT_CONVENTIONS.md](../../PROJECT_CONVENTIONS.md)
  - [05_chi_tiet_us_va_acceptance_criteria.md](../../01_requirements_and_planning/05_chi_tiet_us_va_acceptance_criteria.md)
  - [08_phu_luc_tuan_thu_phap_ly.md](../../01_requirements_and_planning/08_phu_luc_tuan_thu_phap_ly.md)
  - Hồ sơ UAT các chặng trước: [UAT_REPORT_SPRINT_1.md](../sprint-1/UAT_REPORT_SPRINT_1.md) (`21/22 Pass`), [UAT_REPORT_SPRINT_2.md](UAT_REPORT_SPRINT_2.md) (`14/16 Pass`), [UAT_REPORT_SPRINT_3.md](UAT_REPORT_SPRINT_3.md) (`16/16 Pass`)

---

## 1. MÔI TRƯỜNG & ĐIỀU KIỆN THỰC THI THỰC TẾ

| Thành phần | Thông số thực tế khi chạy Final UAT `v1.0` |
|---|---|
| **Nhánh / Commit kiểm thử** | Nhánh `docs/p39-final-uat-v1` tách từ `main` tại **`5152711`** (đã tích hợp trọn bộ mã nguồn 4 Sprint `#P01`–`#P37` cùng toàn bộ bản vá Sprint 1–3 `#P42`–`#P46b`, PR `#187` `#P47a` GMT+7 và PR `#191` `#P47b` HTML flash 409 + hoàn thiện PDF phiếu thu) |
| **Nền tảng ứng dụng** | Java `25` LTS, Spring Boot `3.5.16`, Hibernate `6.6.53.Final` (`JPA_DDL_AUTO=validate`), Tomcat trên `http://127.0.0.1:8080` (khởi động trong `2.307s`) |
| **Cơ sở dữ liệu thật** | PostgreSQL `17.12` (`aarch64-unknown-linux-musl`, Alpine, Docker container `bluemoon-postgres`), nạp sạch mới hoàn toàn 14 bảng từ [schema.sql](../../../database/schema.sql), [permissions.sql](../../../database/permissions.sql) và [seed_data.sql](../../../database/seed_data.sql); ứng dụng kết nối bằng tài khoản ít quyền `bluemoon_app` |
| **Trình duyệt & Công cụ kiểm chứng** | Google Chrome (DevTools Performance Trace / Console / Network, Desktop `1440x900` & Tablet `768x1024`), `curl` kiểm chứng `Accept` header & tải nhị phân `.xlsx`/`.pdf`, Python `zipfile`/`xml.etree` đối soát nội dung Excel, QuickLook (`qlmanage`) kiểm tra trực quan 5 tệp PDF tiếng Việt |
| **Dữ liệu thử nghiệm** | 100% dữ liệu tổng hợp từ `seed_data.sql` (`admin`, `ketoan`, `thuquy` / mật khẩu mẫu local; `7` căn hộ, `3` hộ đang ở, `6` nhân khẩu, `2` biểu phí mẫu, `3` hóa đơn `11/2026`, `2` đợt vận động mẫu); không sử dụng bất kỳ dữ liệu cư dân thật nào |
| **Trạng thái tiên quyết QA** | `#P35`, `#P36`, `#P37` (PR `#171`) đã merge trên `main` (`5152711`); `#P38` (`FINAL_TEST_REPORT.md`, PR `#189` merge tại `70616f2`) đã vào `main` với **`539/539 PASS`**, JaCoCo `service+controller` **`93.10%`** (`2,579 / 2,770` dòng). |

---

## 2. TỔNG HỢP KẾT QUẢ KIỂM THỬ 18 KỊCH BẢN FINAL UAT v1.0

| Nhóm kiểm thử (4 Luồng cốt lõi & NFR) | Ưu tiên | Tổng ca | Pass | Fail | Tỷ lệ Pass |
|---|:---:|:---:|:---:|:---:|:---:|
| **Luồng 1: Tài khoản BQT, Đăng nhập & Ma trận RBAC v1.0** (`UAT-V1-01`) | `P0` | 1 | **1** | 0 | **100%** |
| **Luồng 2: Hồi quy Căn hộ 30 tầng, Chủ hộ & Nhân khẩu/Cư trú** (`UAT-V1-02`) | `P1` | 1 | **1** | 0 | **100%** |
| **Luồng 3: Bảng kê 12/2026, Gạch nợ & Hồi quy bản vá `#P47a`/`#P47b`** (`UAT-V1-03..04`) | `P0` | 2 | **2** | 0 | **100%** |
| **Luồng 4A: Tạo, Sửa & Đóng/Mở Đợt vận động Quỹ tự nguyện** (`UAT-V1-05..06`) | `P0`/`P1` | 2 | **2** | 0 | **100%** |
| **Luồng 4B: Thu Quỹ tự nguyện `>= 0 VNĐ`, Phiếu xác nhận PDF & XOR** (`UAT-V1-07..09`) | `P0` | 3 | **3** | 0 | **100%** |
| **Luồng 4C: Báo cáo Quỹ, Public Mode (NĐ 13/2023) & Xuất `.xlsx`/`.pdf`** (`UAT-V1-10..13`) | `P0`/`P1` | 4 | **4** | 0 | **100%** |
| **Luồng 4D: Báo cáo Nợ phí bắt buộc, Lịch sử nộp & Xuất `.xlsx`/`.pdf`** (`UAT-V1-14..16`) | `P0`/`P1` | 3 | **3** | 0 | **100%** |
| **Phi chức năng, Responsive & Đối soát toàn vẹn PostgreSQL 17** (`UAT-V1-17..18`) | `P0`/`P1` | 2 | **2** | 0 | **100%** |
| **TỔNG CỘNG FINAL UAT v1.0** | **P0–P1** | **18** | **18** | **0** | **100%** |

> **Tổng số lỗi phát sinh mới trong Final UAT `v1.0`:** **`0` Blocker · `0` Critical · `0` Major · `0` Minor**.
> **Tổng số lỗi còn mở xuyên suốt cả 4 Sprint (`BUG-01..06`, `BUG-S2-01..04`, `BUG-S3-01..03`):** **`0 / 13`** (đã kiểm chứng đóng sạch `13/13`).

---

## 3. CHI TIẾT KẾT QUẢ THỰC THI TỪNG KỊCH BẢN

| Mã | Tên kịch bản | Truy vết | Kết quả | Bằng chứng thực chạy trên Chrome & PostgreSQL 17 |
|:---:|---|---|:-:|:---|
| `UAT-V1-01` | Ma trận phân quyền RBAC đầy đủ `v1.0` (`thuquy`, `ketoan`, `admin`) | `US-SEC-01`, `US-SEC-02`, `NFR-02` | **Pass** | `thuquy` login đáp thẳng `/cashier/payments`, sidebar chỉ có đúng `2` mục (**Quầy thu tiền**, **Thu quỹ tự nguyện**), vào `/admin/funds`, `/admin/reports/funds`, `/admin/reports/debt`, `/admin/users` đều trả **HTTP 403** trang tiếng Việt `error/403.html`. `ketoan` vào HTTP `200` các trang nghiệp vụ & báo cáo, ẩn và chặn `403` `/admin/users`. `admin` truy cập đủ 11 mục sidebar. |
| `UAT-V1-02` | Hồi quy Căn hộ 30 tầng & Nhân khẩu/Cư trú | `US-001` → `US-004` | **Pass** | `/admin/apartments` hiện đủ `7` căn mẫu (`K.101`, `TM.201`, `P.601`, `P.602`, `P.701`, `P.1204`, `PH.3001`) với nhãn tiếng Việt (`Kiot`, `Thương mại`, `Căn hộ ở`, `Penthouse`, `Còn trống`/`Đang sử dụng`). `/admin/residents` hiện đủ `6` nhân khẩu kèm cột `ĐỘ TUỔI` (`10 tuổi / Trẻ em` → `51 tuổi / Độ tuổi lao động`), `Phạm Đạt Mẫu` (`Tạm trú`), `Hoàng Đức Mẫu` (`Tạm vắng`). |
| `UAT-V1-03` | Lập bảng kê `12/2026`, gạch nợ `P.602` & xác minh sửa múi giờ GMT+7 (`#P47a`) | `US-005`, `US-006`, `US-007`, `BUG-S3-01` | **Pass** | Lập bảng kê `12/2026` (hạn `31/12/2026`) trả *"Đã tạo 7 hóa đơn; bỏ qua 0 hóa đơn đã có."* (`BigDecimal` đúng `15,500 đ/m²`: `P.601` `1,170,250 đ`, `P.602` `1,317,500 đ`, `P.1204` `1,426,000 đ`..., tổng `11,904,000 đ`). `thuquy` gạch nợ `INV-202611-P602` (`1,317,500 đ`, Tiền mặt) sinh `REC-INV-2`; bảng Đã thanh toán hiển thị đúng **`23/12/2026 13:50`** (GMT+7, không còn lệch UTC `06:50`). |
| `UAT-V1-04` | Xác minh sửa xung đột `@Version` HTML flash & Phiếu thu PDF (`#P47b`) | `US-007`, `BUG-S3-02`, `BUG-S3-03` | **Pass** | Gửi `expectedVersion=0` trên hóa đơn đã `PAID` (`id=2`): header `Accept: text/html` trả **`HTTP 302`** về `/cashier/payments?q=P.602` kèm flash tiếng Việt *"Hóa đơn đã thay đổi hoặc đã được thanh toán. Vui lòng tải lại."* ; header `Accept: application/json` trả **`HTTP 409 Conflict`** kèm JSON lỗi. Ảnh render `REC-INV-2.pdf` (`20,169 B`, `103 ms`) hiển thị đúng `1.317.500 VNĐ` kèm 2 ô chữ ký **NGƯỜI NỘP TIỀN** và **THỦ QUỸ**. |
| `UAT-V1-05` | Tạo đợt vận động Quỹ tự nguyện mới | `US-008`, `RAW-021` | **Pass** | `/admin/funds` ban đầu có `2` quỹ mẫu (`FUND-NGHEO-2026` Đang mở, `FUND-BAOLUT-2026` Đã đóng). Tạo `"Quỹ Khuyến học BlueMoon 2026"` (`01/12/2026 – 31/12/2026`, mục tiêu `15,000,000 đ`, đơn vị `"Ban Khuyến học Tổ dân phố Văn Phú"`) → flash *"Đã tạo đợt vận động."*, sinh mã `FUND-1107AE5610394FA79B9BE063` (`id=3`), tổng `3` quỹ / `2` đang mở. |
| `UAT-V1-06` | Chặn biên nhập liệu, Sửa thông tin & Đóng/Mở đợt vận động | `US-008`, `RAW-021` | **Pass** | Chặn `endDate < startDate` (`2026-12-01 < 2026-12-31`) và chặn `targetAmount = -1000` (*"Mục tiêu vận động không được âm."*). Sửa mục đích lưu thành công (*"Đã cập nhật đợt vận động."*). Bấm **Đóng quỹ** → xác nhận dialog → `Đã đóng` (`Đang mở = 1`); bấm **Mở quỹ** → *"Đã cập nhật trạng thái quỹ."* → `Đang mở` (`Đang mở = 2`). |
| `UAT-V1-07` | Thủ quỹ ghi nhận đóng góp `250,000 VNĐ` (Chuyển khoản) | `US-009`, `RAW-023` | **Pass** | `thuquy` tại `/cashier/funds?q=P.1204`: dropdown chỉ liệt kê `2` quỹ `ACTIVE` (ẩn quỹ `CLOSED` `FUND-BAOLUT-2026`). Lưu đóng góp `250,000 đ` (`Hoàng Cường Mẫu`, `Chuyển khoản`) trả *"Đã ghi nhận đóng góp tự nguyện."* kèm nút tải **`REC-FUND-3`**. |
| `UAT-V1-08` | **Bất biến #1 (NĐ 93/2021):** Chấp nhận `0 VNĐ` & chặn số tiền âm | `US-009`, `RAW-022`, `RAW-025` | **Pass** | Nhập `-50000` bị chặn với cảnh báo *"Số tiền đóng góp không được âm."* Nhập **`0` VNĐ** cho `P.602` (`Lê Bình Mẫu`, `Tiền mặt`, ghi chú NĐ 93/2021) lưu thành công và cấp phiếu xác nhận riêng **`REC-FUND-4`**. |
| `UAT-V1-09` | Kiểm tra trực quan Phiếu xác nhận PDF (`250,000 đ` & `0 đ`) và tách biệt XOR | `US-009`, `RAW-023..024` | **Pass** | Tải `REC-FUND-3.pdf` (`20,501 B`, `14.2 ms`) và `REC-FUND-4.pdf` (`20,186 B`, `11.6 ms`) đều `HTTP 200`, `application/pdf`, font tiếng Việt sắc nét, ghi rõ *"PHIẾU XÁC NHẬN ỦNG HỘ TỰ NGUYỆN"*, đúng số tiền (`250.000 VNĐ` & `0 VNĐ`), giờ GMT+7 (`13:52`, `13:53`), lời cảm ơn và 2 ô chữ ký. Gọi chéo endpoint (`REC-INV-2` trên `/cashier/funds/receipts/...` và `REC-FUND-3` trên `/cashier/payments/receipts/...`) đều bị chặn **`HTTP 404`**. |
| `UAT-V1-10` | Báo cáo Quỹ chế độ Quản trị (`publicMode=false`) | `US-010`, `RAW-026` | **Pass** | `/admin/reports/funds` hiện đủ KPI (`Tổng đã thu 450,000 đ`, `Căn tham gia 2/7`, `Tỷ lệ 28.57%`, `Số lượt 4`), bảng đủ `9` cột quản trị gồm CCCD, SĐT, Hình thức, Mã phiếu và thời gian GMT+7 (`23/12/2026 13:52`, `13:53`). |
| `UAT-V1-11` | **Bất biến #4 (NĐ 13/2023):** Chế độ Công khai Sảnh (`publicMode=true`) trên HTML | `US-010`, `RAW-028` | **Pass** | Bật checkbox `Chế độ công khai sảnh (Public Mode)` hiện huy hiệu **`CHẾ ĐỘ CÔNG KHAI`**, rút gọn bảng còn đúng `5` cột (`Mã căn`, `Tầng`, `Người đóng góp`, `Số tiền (VNĐ)`, `Thời gian`), đồng thời chỉ hiển thị các hộ đóng `> 0 đ` (`P.601` `200,000 đ`, `P.1204` `250,000 đ` — không công khai hộ `0 đ`). Kiểm tra DOM: **`0` rò rỉ** CCCD (`000000000002/3/5`), SĐT (`0900000002/3/5`), Hình thức hay Mã phiếu. |
| `UAT-V1-12` | Đối soát tệp xuất Excel (`.xlsx`) & PDF (`.pdf`) Quỹ tự nguyện (Admin vs Public Mode) | `US-010`, `RAW-026`, `RAW-028` | **Pass** | Tải đủ 4 tệp trong `16.4–774.5 ms`: `fund-admin.xlsx` (`5,095 B`, 11 cột, 4 dòng), `fund-public.xlsx` (`4,675 B`, chỉ 5 cột `STT, Mã căn, Họ và tên, Đợt vận động, Số tiền`, 2 dòng `P.601`/`P.1204`, **`0` rò rỉ dữ liệu CCCD/SĐT/Mã phiếu**), `fund-admin.pdf` (`22,676 B`) và `fund-public.pdf` (`22,038 B`, ảnh render có Quốc hiệu, phụ đề NĐ 13/2023, đúng 2 dòng công khai, 2 ô chữ ký **ĐẠI DIỆN TỔ DÂN PHỐ** & **TM. BAN QUẢN TRỊ CHUNG CƯ BLUEMOON**, không vỡ chữ tiếng Việt). |
| `UAT-V1-13` | Lọc Báo cáo Quỹ theo Đợt vận động, khoảng tầng & chặn biên lọc | `US-010`, `RAW-027` | **Pass** | Lọc `fundId=3` + `minFloor=12`, `maxFloor=12` trả đúng `1` dòng (`P.1204`, `250,000 đ`, `1/7`, `14.29%`). Nhập biên sai `minFloor=15 > maxFloor=6` bị chặn với cảnh báo *"Tầng bắt đầu không được lớn hơn tầng kết thúc."* |
| `UAT-V1-14` | **Bất biến #1:** Báo cáo Nợ phí bắt buộc tách biệt tuyệt đối khỏi Quỹ tự nguyện | `US-011`, `RAW-019`, `RAW-024..025` | **Pass** | `/admin/reports/debt?periodMonth=11&periodYear=2026`: `Tổng hóa đơn = 3`, `Đã nộp = 2`, `Tổng còn nợ = 1,426,000 đ`, `Tỷ lệ thu = 63.56%` (theo số tiền `2,487,750 / 3,913,750`). Danh sách nợ **chỉ có** `INV-202611-P1204` (`Quá hạn`); tuyệt đối **không** có bất kỳ hộ đóng `0 VNĐ` (`P.602`) hay hộ chưa đóng quỹ (`P.701`, `K.101`) nào bị liệt kê nợ. |
| `UAT-V1-15` | Tra cứu Lịch sử nộp phí theo mã căn & chặn biên kỳ thu | `US-011`, `RAW-017` | **Pass** | Tra cứu `12/2026` + `roomNumber=P.602`: hiện đủ 7 hóa đơn `12/2026` chưa đến hạn (`11,904,000 đ`) và bảng **Lịch sử nộp phí căn P.602** gồm `BILL-202612-4` (`Chưa nộp`) và `INV-202611-P602` (`Đã nộp`, `23/12/2026 13:50` GMT+7, `thuquy`, `REC-INV-2`). Nhập `periodMonth=13` hiện lỗi *"Kỳ báo cáo không hợp lệ (tháng phải từ 1 đến 12, năm từ 2020 đến 2100)."* |
| `UAT-V1-16` | Đối soát tệp xuất Excel (`.xlsx`) & PDF (`.pdf`) Báo cáo Nợ phí | `US-011`, `RAW-018..019` | **Pass** | `debt-2026-11.xlsx` (`5,027 B`, `28.4 ms`) gồm 2 sheet chuẩn (`Danh sách nợ phí` & `Lịch sử thanh toán` cho `P.602`). Ảnh render `debt-2026-11.pdf` (`23,341 B`, `19.9 ms`, A4 ngang) sắc nét, đủ Quốc hiệu, KPI `1.426.000 VNĐ / 63.56%`, Mục I danh sách nợ bắt buộc, Mục II lịch sử căn `P.602` và 2 ô chữ ký **NGƯỜI LẬP BIỂU / KẾ TOÁN** & **TM. BAN QUẢN TRỊ CHUNG CƯ**. |
| `UAT-V1-17` | Hiệu năng (`<= 3s`), Responsive Tablet `768x1024` & Console JS | `NFR-01`, `NFR-04` | **Pass** | Chrome Trace: `/admin/funds` (`TTFB 89 ms`, `LCP 244 ms`, `CLS 0.00`), `/admin/reports/funds?publicMode=true` (`TTFB 26 ms`, `LCP 165 ms`, `CLS 0.00`), `/admin/reports/debt?periodMonth=11&periodYear=2026` (`TTFB 19 ms`, `LCP 130 ms`, `CLS 0.00`); toàn bộ xuất `.xlsx`/`.pdf` đạt `11.6–774.5 ms` (`<< 3000 ms`). Tablet `768x1024` hiển thị nút `☰` gọn gàng, `0` tràn ngang, **`0` lỗi Console JS**. |
| `UAT-V1-18` | Đối soát 14 bảng, XOR biên lai, quyền bất biến & `audit_logs` trên PostgreSQL 17 | `NFR-02`, `NFR-03`, `NFR-05` | **Pass** | Truy vấn trực tiếp `bluemoon_app`: đủ 14 bảng nhất quán (`invoices=10`, `invoice_items=20`, `campaign_funds=3`, `fund_contributions=4`, `receipts=6`, `audit_logs=22`); `xor_violations = 0`; `secret_or_cccd_leaks = 0`; cả 4 lệnh `UPDATE`/`DELETE` thử trên `receipts` và `audit_logs` đều bị PostgreSQL từ chối (`ERROR: permission denied`). |

---

## 4. BẰNG CHỨNG KIỂM CHỨNG CHI TIẾT (PDF, EXCEL & POSTGRESQL 17)

### 4.1. Kiểm tra trực quan 5 tệp PDF & 3 tệp Excel đã xuất từ hệ thống thật
- **`REC-INV-2.pdf` (`20,169 B`, `103.4 ms`):** `PHIẾU THU PHÍ BẮT BUỘC` cho `P.602` kỳ `11/2026`, hiển thị `85.00 m² × 8.000 = 680.000`, `85.00 m² × 7.500 = 637.500`, `Tổng tiền: 1.317.500 VNĐ`, ngày `23/12/2026 13:50`, có đủ chữ ký **NGƯỜI NỘP TIỀN** và **THỦ QUỸ**.
- **`REC-FUND-3.pdf` (`20,501 B`, `14.2 ms`) & `REC-FUND-4.pdf` (`20,186 B`, `11.6 ms`):** `PHIẾU XÁC NHẬN ỦNG HỘ TỰ NGUYỆN` của Ban Quản trị chung cư BlueMoon, ghi rõ đợt `"Quỹ Khuyến học BlueMoon 2026"`, số tiền `250.000 VNĐ` (`P.1204`, `Chuyển khoản`) và `0 VNĐ` (`P.602`, `Tiền mặt`), câu cảm ơn cư dân và 2 ô chữ ký.
- **`fund-public.pdf` (`22,038 B`, `16.4 ms`) & `fund-public.xlsx` (`4,675 B`, `27.2 ms`):** Bảng danh sách công khai chỉ gồm 5 cột (`STT`, `Mã căn`, `Họ và tên`, `Đợt vận động`, `Số tiền (VNĐ)`), chỉ liệt kê 2 hộ đóng `> 0 VNĐ` (`P.601` `200.000`, `P.1204` `250.000`), tuyệt đối không chứa CCCD, SĐT, phương thức hay mã biên lai.
- **`debt-2026-11.pdf` (`23,341 B`, `19.9 ms`) & `debt-2026-11.xlsx` (`5,027 B`, `28.4 ms`):** Xuất đúng công nợ kỳ `11/2026` (`1.426.000 VNĐ`, chỉ có `INV-202611-P1204`) và bảng lịch sử nộp phí của căn `P.602` (2 kỳ `12/2026` và `11/2026`), không lẫn bất kỳ số liệu quỹ tự nguyện nào.

### 4.2. Đối soát trực tiếp PostgreSQL `17.12` (tài khoản `bluemoon_app`)
- **Số dòng trên 14 bảng sau toàn bộ chuỗi thao tác UAT:** `users = 4`, `persons = 11`, `apartments = 7`, `households = 3`, `residents = 6`, `household_head_history = 4`, `resident_documents = 0`, `fee_types = 2`, `invoices = 10`, `invoice_items = 20`, `campaign_funds = 3`, `fund_contributions = 4`, `receipts = 6` (`2 MANDATORY_FEE` + `4 VOLUNTARY_FUND`), `audit_logs = 22`.
- **Kiểm chứng bất biến XOR của `receipts`:** `SELECT count(*) FROM receipts WHERE (invoice_id IS NULL) = (fund_contribution_id IS NULL)` → **`0` vi phạm**.
- **Kiểm chứng quyền bất biến (append-only):** Thử chạy `UPDATE`/`DELETE` trên `receipts` và `audit_logs` bằng `bluemoon_app` đều bị PostgreSQL từ chối với thông báo `ERROR: permission denied for table receipts` và `ERROR: permission denied for table audit_logs`.
- **Kiểm chứng `audit_logs` (`22` bản ghi, `10` nhóm hành động):** Ghi đủ `CREATE_FUND`, `UPDATE_FUND`, `CLOSE_FUND`, `REOPEN_FUND`, `RECORD_FUND_CONTRIBUTION` (`2`), `GENERATE_MONTHLY`, `PAY_INVOICE`, `LOGIN_SUCCESS` (`10`), `ASSIGNED` (`3`), `REPLACED` (`1`); truy vấn kiểm tra rò rỉ mật khẩu/BCrypt/CCCD (`secret_or_cccd_leaks`) = **`0`**.

---

## 5. TỔNG HỢP ĐÓNG LỖI XUYÊN SUỐT 4 SPRINT & GHI NHẬN QUAN SÁT

### 5.1. Đối soát đóng toàn bộ 13 lỗi UAT Sprint 1 – Sprint 3 (`13/13 Verified Pass`)

| Đợt UAT | Mã lỗi | Mức độ | Trạng thái sau Final UAT `v1.0` | PR khắc phục đã kiểm chứng |
|---|---|:---:|:---:|---|
| Sprint 1 (`#P03`) | `BUG-01`, `BUG-02`, `BUG-03`, `BUG-04`, `BUG-05`, `BUG-06` | 2 Major, 4 Minor | **Đã đóng (Verified Pass)** | PR `#151` (`#P44`), `#156` (`#P42`), `#158` (`#P43`), `#162` (`#P45a`), `#181`/`#182` (`#P46a/b`) |
| Sprint 2 (`#P18`) | `BUG-S2-01`, `BUG-S2-02`, `BUG-S2-03`, `BUG-S2-04` | 4 Minor | **Đã đóng (Verified Pass)** | PR `#156`/`#162` (`#P45a`), `#163` (`#P45b`) |
| Sprint 3 (`#P29`) | `BUG-S3-01` *(UTC trên UI)*, `BUG-S3-02` *(409 JSON)*, `BUG-S3-03` *(định dạng số & chữ ký PDF)* | 3 Minor | **Đã đóng (Verified Pass `23/12`)** | PR `#187` (`#P47a`), PR `#191` (`#P47b`) |
| **Final UAT `v1.0` (`#P39`)** | **Không phát sinh lỗi mới** | **0 Blocker / 0 Critical / 0 Major / 0 Minor** | **Đạt chuẩn phát hành `v1.0.0`** | — |

### 5.2. Ghi nhận minh bạch về hành vi nghiệp vụ (Thông tin tham khảo — không phải lỗi)
1. **Phạm vi sinh hóa đơn tháng (`US-006`):** Chức năng lập bảng kê tháng sinh hóa đơn cho toàn bộ các căn hộ hiện có trong tòa nhà (`7` căn trong bộ dữ liệu mẫu, bao gồm cả căn đang `Còn trống`), tính theo diện tích thông thủy nhân đơn giá phí dịch vụ và quản lý theo Thông tư `02/2016/TT-BXD`.
2. **Công thức `Tỷ lệ thu` trên Báo cáo Nợ phí (`US-011`):** Tính theo tỷ lệ tổng số tiền đã thu trên tổng số tiền phải thu của kỳ (`2,487,750 / 3,913,750 = 63.56%`), chính xác về mặt kế toán dòng tiền.
3. **KPI `Số lượt đóng góp` trong `fund-public.xlsx`:** Sheet `Tổng hợp Quỹ` thống kê tổng `4` lượt ghi nhận (nhất quán với báo cáo quản trị), trong khi Sheet `Danh sách đóng góp` và tệp `fund-public.pdf` chỉ công khai `2` khoản đóng góp `> 0 VNĐ` (`P.601`, `P.1204`) nhằm bảo vệ sự tự nguyện và tránh công khai hộ không đóng góp theo Nghị định `93/2021/NĐ-CP`.

---

## 6. TÁCH BẠCH TRẠNG THÁI & XÁC NHẬN NGHIỆM THU PHÁT HÀNH v1.0.0

| Tầng trạng thái | Tình trạng tại `23/12/2026` | Bằng chứng cụ thể |
|---|---|---|
| **Đã thiết kế (Designed)** | Hoàn tất `100%` | 13 User Story (`US-SEC-01/02`, `US-001` → `US-011`), `database/schema.sql` 14 bảng, `architecture.md` đã đồng bộ 1-1 với mã nguồn (`#180`). |
| **Đã cài đặt (Implemented)** | Hoàn tất `100%` trên `main` (`5152711`) | Đủ toàn bộ Backend, Frontend Thymeleaf, PDF/Excel Export, RBAC, `@Version`, Public Mode và toàn bộ bản vá `#P42`–`#P47b`. |
| **Đã kiểm chứng (Executed)** | Hoàn tất `100%` | Final UAT `#P39`: **`18/18` kịch bản Pass (`100%`)** trên Chrome + PostgreSQL `17.12`, `0` Blocker/Critical/Major/Minor, `5` tệp PDF & `3` tệp Excel đối soát trực tiếp. *(Báo cáo QA tự động `#P38` PR `#189` đã merge trên `main`: `539/539 PASS`, JaCoCo `93.10%`; Sơn đã xác minh độc lập tại `d0857c2`: `531` H2/MockMvc PASS + `8` `*PostgresTest` skipped do không đặt `BLUEMOON_PG_TEST_URL`, `14/14` Testcontainers PostgreSQL IT PASS, JaCoCo `93.10%`.)* |
| **Chấp nhận phát hành (Accepted — `PM-03` / `#P41a`)** | **Đã ký xác nhận bởi Sơn (TV2) ngày `24/12/2026`** | PR `#P38` (`FINAL_TEST_REPORT.md`) và PR `#P39` (`FINAL_UAT_REPORT.md`) đều đã merge vào `main`; Sơn xác nhận nghiệm thu nội bộ **`v1.0.0`** (`d0857c2`). *(`#P41b` của Hoà ký bổ sung độc lập.)* |

### Xác nhận ký duyệt nội bộ (`PM-03` / `#P41a`)
- **Người lập báo cáo UAT (TV1 — Phạm Nam Khánh):** Đã thực thi và xác nhận `18/18` kịch bản đạt, `0` lỗi Blocker/Critical/Major/Minor ngày `23/12/2026`.
- **Trưởng nhóm nghiệm thu (`PM-03` — TV2 — Nguyễn Xuân Sơn):** `[x] Đồng ý chấp nhận phát hành v1.0.0` | Ngày ký: `24/12/2026`.
- **Kiểm soát kiến trúc & bảo mật (`#P41b` — TV3 — Phạm Thái Hoà):** `[ ] Xác nhận kiến trúc Pure Web & bảo mật đạt chuẩn v1.0.0` | Ngày ký: `___/12/2026`.
