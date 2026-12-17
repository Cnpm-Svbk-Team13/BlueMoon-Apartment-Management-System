# KẾ HOẠCH TRIỂN KHAI TỔNG THỂ GIAI ĐOẠN CUỐI (SPRINT 2 – 3 – 4)
## Dự án: BlueMoon BFMS — Phần mềm Quản lý Chung cư BlueMoon
### Học phần: Nhập môn Công nghệ Phần mềm (IT3180) — Nhóm 13, SoICT / HUST

**Phiên bản:** 1.1 (Chốt lịch ban đầu 08/12/2026; điều chỉnh mốc kết thúc về **24/12/2026** kèm ước lượng AI ngày 09/12/2026)  
**Khung thời gian:** 16 ngày (**08/12/2026 – 24/12/2026**)  
**Phạm vi cam kết:** Khóa sổ hồ sơ Sprint 1 + Triển khai đầy đủ **10 User Stories còn lại (`US-002` → `US-011`)**  
**Tài liệu backlog đi kèm:** [github_issues_backlog.md](./sprints/sprint-2-3-4/github_issues_backlog.md)  
**Nguồn chuẩn quy chiếu:** [PROJECT_CONVENTIONS.md](./PROJECT_CONVENTIONS.md) | [05_chi_tiet_us_va_acceptance_criteria.md](./01_requirements_and_planning/05_chi_tiet_us_va_acceptance_criteria.md) | [07_traceability_matrix_va_quan_ly_rui_ro.md](./01_requirements_and_planning/07_traceability_matrix_va_quan_ly_rui_ro.md)

---

## 1. TỔNG QUAN & CHIẾN LƯỢC THỰC THI

Để tăng tốc trong 3 tuần cuối mà vẫn giữ chặt chất lượng kiến trúc và kiểm thử chuẩn IT3180, nhóm áp dụng mô hình **1 Bản Kế hoạch Tổng — 1 Lần Mở rộng CSDL — 3 Chặng Bàn giao Ngắn**:

1. **Gộp tài liệu kế hoạch vào 1 bộ duy nhất:** Thay vì lập 3 bộ kế hoạch rời cho Sprint 2, 3 và 4, toàn bộ lịch trình, thiết kế DB, phân công và checklist nghiệm thu được gom vào tài liệu này và [github_issues_backlog.md](./sprints/sprint-2-3-4/github_issues_backlog.md).
2. **Mở rộng Database PostgreSQL 1 lần duy nhất:** Toàn bộ cấu trúc bảng mới cho cư dân, biểu phí, hóa đơn, quỹ tự nguyện và biên lai được thiết kế, cập nhật quyền và kiểm chứng trên PostgreSQL cô lập một lần ngay trong Chặng 0.
3. **Thực thi theo 3 Chặng bàn giao nối tiếp (`v0.2` → `v0.3` → `v1.0`):** Không dồn code 10 User Stories vào một lần merge cuối kỳ; mỗi chặng có mốc Code Freeze, merge sạch vào `main`, chạy cổng chất lượng Maven và kiểm thử UAT.

```mermaid
flowchart LR
    W0["Chặng 0: 08/12 - 11/12 (Khóa sổ S1 + Chốt DDL Tài chính)"]
    W1["Chặng 1 / Sprint 2: 11/12 - 14/12 (US-002, US-003, US-004 -> v0.2)"]
    W2["Chặng 2 / Sprint 3: 14/12 - 18/12 (US-005, US-006, US-007 -> v0.3)"]
    W3["Chặng 3 / Sprint 4: 17/12 - 24/12 (US-008..US-011, UAT & Bảo vệ -> v1.0)"]

    W0 --> W1
    W0 --> W2
    W1 --> W2
    W2 --> W3
```

> **Chiến lược rút gọn về 24/12/2026:** Sử dụng AI hỗ trợ sinh khung Entity/DTO/CRUD/UI/Unit Test (giảm ~40–50% giờ code thuần, còn ~90–102h thực tế trên 151h ước lượng kỹ thuật), kết hợp gối đầu Backend Chặng sau (`#P19` ngày 14/12, `#P30` ngày 17/12) ngay khi xong DDL `#P08` để giữ trọn 2 ngày đệm `23/12–24/12` cho UAT và nghiệm thu.

---

## 2. BỐN QUYẾT ĐỊNH KIẾN TRÚC & PHẠM VI ĐÃ CHỐT (08/12/2026)

1. **Mở rộng Database 1 lần duy nhất theo Phương án kết hợp (Bootstrap đầy đủ + Migration nâng cấp):**
   - **Đường cài mới (DB trống / CI / chấm bài):** Cập nhật trọn bộ 3 tệp gốc [schema.sql](../database/schema.sql), [permissions.sql](../database/permissions.sql), [seed_data.sql](../database/seed_data.sql) lên đầy đủ 14 bảng v1.0.
   - **Đường nâng cấp từ Sprint 1 (máy 5 thành viên / VM đang có dữ liệu):** Bổ sung thư mục `database/migrations/` gồm 3 tệp nối tiếp (`002_sprint2_3_4_schema.sql`, `002_sprint2_3_4_permissions.sql`, `002_sprint2_3_4_seed.sql`) để nâng cấp an toàn mà không mất dữ liệu Sprint 1.
   - **Nội dung mở rộng:** Bổ sung 2 cột tùy chọn trên bảng `persons` (`national_id_issue_date DATE`, `national_id_issue_place VARCHAR(150)`) để đáp ứng `US-002` AC 1, cùng 7 bảng mới: `resident_documents`, `fee_types`, `invoices`, `invoice_items`, `campaign_funds`, `fund_contributions`, `receipts` (kèm FK `ON DELETE RESTRICT`, index, trigger `updated_at`, trigger append-only cho chứng từ/biên lai, và cấp quyền tối thiểu cho `bluemoon_app`).
   - **Bắt buộc đối soát tương đương:** Kiểm chứng trên PostgreSQL 17 cô lập để bảo đảm cấu trúc cuối cùng của `(Sprint 1 + migration 002)` khớp 100% với `(schema.sql mới)`.
2. **Lưu trữ tệp đính kèm nhân khẩu (`US-002` AC 4):**
   - Bảng `resident_documents` lưu metadata tệp; giới hạn dung lượng `<= 5 MB` (`5,242,880` bytes), chỉ chấp nhận định dạng ảnh (`image/jpeg`, `image/png`, `image/webp`) và `application/pdf`.
   - File nhị phân lưu ở thư mục cấu hình cục bộ ngoài `src/` bằng tên sinh ngẫu nhiên (UUID) nhằm tránh phình DB và chống lỗ hổng path traversal.
3. **Thư viện xuất Excel và PDF tiếng Việt trong [pom.xml](../pom.xml):**
   - **Excel (`.xlsx`):** `org.apache.poi:poi-ooxml` phục vụ `US-004`, `US-010`, `US-011`.
   - **PDF tiếng Việt:** `com.github.librepdf:openpdf` kết hợp font Unicode tiếng Việt nhúng sẵn trong `src/main/resources/fonts/` để xuất Phiếu thu (`US-007`), Phiếu xác nhận quỹ tự nguyện (`US-009`) và biểu mẫu báo cáo hành chính/tài chính (`US-004`, `US-010`, `US-011`).
4. **Hạn cứng khóa sổ Sprint 1 (`10/12/2026`):**
   - PR hotfix cuối Sprint 1 (`#83`, commit `2f51066` — `#P04`, `#P05`) đã được merge vào `main` (sửa route `/admin/dashboard`, nạp thống kê căn hộ trên Dashboard, gắn nút **Đổi mật khẩu** lên [layout.html](../src/main/resources/templates/fragments/layout.html), và trả flash error cho `setUserStatus`/`editUser` trong [AdminController.java](../src/main/java/com/bluemoon/bfms/controller/AdminController.java)).
   - Huy nộp 1 PR QA chốt Sprint 1 (`docs/sprints/sprint-1/SPRINT_1_TEST_REPORT.md` kèm đồ thị CFG, Decision Table 5 Rules Căn hộ, kết quả `Sprint1PostgresTest` và JaCoCo `>= 85%`).
   - Khánh hoàn thiện `docs/sprints/sprint-1/UAT_SCENARIOS_SPRINT_1.md`, thực thi UAT trên trình duyệt kết nối PostgreSQL thật và nộp `docs/sprints/sprint-1/UAT_REPORT_SPRINT_1.md`.

---

## 3. TUÂN THỦ BỐN BẤT BIẾN NGHIỆP VỤ & KIẾN TRÚC

Mọi mã nguồn và kiểm thử trong 3 chặng bắt buộc tuân thủ các bất biến trong [05_chi_tiet_us_va_acceptance_criteria.md](./01_requirements_and_planning/05_chi_tiet_us_va_acceptance_criteria.md) và quy chuẩn kiến trúc:

1. **Tách biệt tuyệt đối Quỹ tự nguyện (`Nghị định 93/2021/NĐ-CP`):**
   - `fund_contributions.amount` dùng `DECIMAL(12,2)` với ràng buộc `>= 0` (chấp nhận `0` VNĐ), tuyệt đối không nhân theo diện tích `m²`.
   - Không gộp khoản tự nguyện vào công nợ `invoices`, không tính phạt chậm nộp hay đưa vào báo cáo nợ `US-011`.
   - Bảng `receipts` bắt buộc ràng buộc **XOR**: `(invoice_id IS NOT NULL AND fund_contribution_id IS NULL AND receipt_type = 'MANDATORY_FEE') OR (invoice_id IS NULL AND fund_contribution_id IS NOT NULL AND receipt_type = 'VOLUNTARY_FUND')`.
2. **Phí bắt buộc & Toàn vẹn tài chính (`Thông tư 02/2016/TT-BXD`):**
   - Phí dịch vụ (`SERVICE_MANDATORY`): `2,500 – 16,500` VNĐ/m²/tháng; Phí quản lý (`MANAGEMENT_MANDATORY`): `>= 7,000` VNĐ/m²/tháng.
   - Mọi trường tiền và diện tích dùng `BigDecimal` trong Java và `DECIMAL(12,2)` trong PostgreSQL (tuyệt đối không dùng `float`/`double`).
   - Toàn bộ thao tác lập bảng kê tháng (`BillingService`) và thu tiền gạch nợ (`PaymentService`) chạy trong `@Transactional(rollbackFor = Exception.class)`.
   - Bảng `invoices` có cột `version BIGINT NOT NULL DEFAULT 0` ánh xạ `@Version` để chặn double-payment đồng thời (`ObjectOptimisticLockingFailureException`).
3. **Tuân thủ Luật Cư trú 2020 (`US-002`, `US-003`):**
   - Phân loại cư trú: `THUONG_TRU` (`start_date` và `end_date` phải `NULL`), `TAM_TRU` và `TAM_VANG` (bắt buộc `start_date IS NOT NULL`, `end_date IS NOT NULL`, `end_date >= start_date`).
   - CCCD tuân thủ 12 chữ số (`^[0-9]{12}$`) và duy nhất toàn cục; trường quan hệ với chủ hộ khóa cứng từ enum `RelationshipWithHead`.
4. **Bảo vệ dữ liệu cá nhân (`Nghị định 13/2023/NĐ-CP` — `US-010`):**
   - Báo cáo tổng kết quỹ tự nguyện hỗ trợ **Chế độ công khai sảnh (`Public Mode`)**: khi bật, che/ẩn toàn bộ số CCCD và SĐT trên giao diện HTML, file Excel và file PDF xuất ra (chỉ hiển thị Mã căn, Tên chủ hộ/người đóng và Số tiền).
5. **Kiến trúc Pure Web (`Controller -> Service -> Repository -> Entity`):**
   - Controller chỉ điều hướng, kiểm tra `@Valid` DTO và đọc danh tính ổn định qua `AuthenticatedPrincipal`; Service giữ 100% logic nghiệp vụ và giao dịch; View Thymeleaf không chạy truy vấn CSDL.

---

## 4. CHI TIẾT LỘ TRÌNH 3 CHẶNG BÀN GIAO (SPRINT 2 – 3 – 4)

### 4.1. Chặng 0 (08/12 – 11/12): Khóa sổ Sprint 1 & Mở rộng DB 1 lần
- **Hạng mục chính:**
  - PR Hotfix Sprint 1 (`#83` / `2f51066` — `#P04`, `#P05`): đã merge vào `main` ([AdminController.java](../src/main/java/com/bluemoon/bfms/controller/AdminController.java), [ApartmentService.java](../src/main/java/com/bluemoon/bfms/service/ApartmentService.java), [layout.html](../src/main/resources/templates/fragments/layout.html)).
  - Hoàn tất PR QA Sprint 1 & UAT Sprint 1 trước hạn cứng **10/12/2026 (tối)**.
  - Mở rộng bộ bootstrap đầy đủ [schema.sql](../database/schema.sql) và tạo `database/migrations/002_sprint2_3_4_schema.sql` (`#P08`, hạn **10/12 chiều**); hoàn tất `permissions`/`seed`, `002_sprint2_3_4_{permissions,seed}.sql` và kiểm chứng trên PostgreSQL 17 với `database/tests/sprint2_3_4_schema_checks.sql` (`#P09`, hạn **11/12 sáng**).
  - Cập nhật [pom.xml](../pom.xml) với `poi-ooxml`, `openpdf` và font Unicode tiếng Việt (`#P10`, hạn **11/12 trưa**).

### 4.2. Chặng 1 / Sprint 2 (11/12 – 14/12): Nhân khẩu, Cư trú & Báo cáo Hành chính (`v0.2`)
- **Truy vết:** `US-002` (`RAW-003..005, 007..008`), `US-003` (`RAW-006`), `US-004` (`RAW-009..010`).
- **Route & Phân quyền (`SecurityConfig`):** `/admin/residents/**` cho `ROLE_ADMIN`, `ROLE_ACCOUNTANT`.
- **Thành phần triển khai:**
  - Model/Repo/DTO: cập nhật `Person`, thêm `ResidentDocument`, `ResidentDocumentRepository`, `ResidentForm`, `ResidentFilterForm`, `ResidentSummaryView`.
  - Service: `ResidentService` (CRUD nhân khẩu trong hộ `ACTIVE`, chặn trùng CCCD toàn cục, đổi trạng thái cư trú kèm `AuditLog`, upload/download tệp đính kèm `<= 5MB`), `ResidentReportService` (lọc khoảng tầng/mã căn/trạng thái, tìm kiếm nhanh, xuất Excel `.xlsx` & PDF `.pdf`).
  - Controller & Views: `ResidentController`, `templates/admin/residents.html`, `templates/admin/resident-form.html` (kèm JS toggle ngày bắt đầu/kết thúc khi chọn Tạm trú/Tạm vắng).
- **Mốc Code Freeze, Merge & UAT Chặng 1:** **14/12/2026 (tối)** → Bản dựng `v0.2`.

### 4.3. Chặng 2 / Sprint 3 (14/12 – 18/12): Biểu phí, Tính phí tự động & Gạch nợ quầy (`v0.3`)
- **Truy vết:** `US-005` (`RAW-011, 013..014`), `US-006` (`RAW-012, 015`), `US-007` (`RAW-016..017, 020`).
- **Route & Phân quyền (`SecurityConfig`):** `/admin/fees/**` và `/admin/invoices/**` (`ROLE_ADMIN`, `ROLE_ACCOUNTANT`); `/cashier/payments/**` (`ROLE_ADMIN`, `ROLE_ACCOUNTANT`, `ROLE_CASHIER`).
- **Thành phần triển khai (gối đầu Entities/DTO từ 14/12):**
  - Model/Repo/DTO: `FeeType`, `FeeCategory`, `Invoice` (`@Version`), `InvoiceItem`, `PaymentStatus`, `Receipt`, `ReceiptType`, `PaymentMethod` và các Repository tương ứng.
  - Service: `FeeTypeService` (biên giá Phí DV & Phí QL + `AuditLog`), `BillingService` (batch lập hóa đơn tháng theo `areaSqm > 0`, chống trùng kỳ, cảnh báo căn hộ bất thường), `PaymentService` (gạch nợ `@Transactional` + `@Version`, sinh `Receipt` loại `MANDATORY_FEE`), `ReceiptPdfService` (xuất Phiếu thu PDF tiếng Việt).
  - Controller & Views: `FeeTypeController`, `BillingController`, `CashierController`; `templates/admin/fees.html`, `templates/admin/fee-form.html`, `templates/admin/invoices.html`, `templates/cashier/payment.html`.
- **Mốc Code Freeze, Merge & UAT Chặng 2:** **18/12/2026 (tối)** → Bản dựng `v0.3`.

### 4.4. Chặng 3 / Sprint 4 (17/12 – 24/12): Quỹ tự nguyện, Public Mode, Báo cáo nợ & Nghiệm thu (`v1.0`)
- **Truy vết:** `US-008` (`RAW-021`), `US-009` (`RAW-022..025`), `US-010` (`RAW-026..028`), `US-011` (`RAW-017..019`).
- **Route & Phân quyền (`SecurityConfig`):** `/admin/funds/**`, `/admin/reports/**` (`ROLE_ADMIN`, `ROLE_ACCOUNTANT`); `/cashier/funds/**` (`ROLE_ADMIN`, `ROLE_ACCOUNTANT`, `ROLE_CASHIER`).
- **Thành phần triển khai (gối đầu Entities/DTO từ 17/12):**
  - Model/Repo/DTO: `CampaignFund`, `CampaignFundStatus`, `FundContribution`, các Repository và DTO báo cáo.
  - Service: `CampaignFundService` (quản lý đợt vận động, kiểm tra `endDate >= startDate`), `FundContributionService` (ghi nhận `>= 0`, sinh `Receipt` loại `VOLUNTARY_FUND`, xuất PDF "Phiếu xác nhận ủng hộ tự nguyện"), `FinancialReportService` (tổng kết quỹ hỗ trợ **Public Mode** che CCCD/SĐT; danh sách nợ phí & lịch sử thanh toán `US-011`, xuất Excel & PDF).
  - Controller & Views: `FundController`, `ReportController`; `templates/admin/funds.html`, `templates/admin/fund-form.html`, `templates/cashier/fund-contribution.html`, `templates/admin/fund-report.html`, `templates/admin/debt-report.html`.
- **Mốc Code Freeze `v1.0` & Final Test Report (`#P38`, `#P41b`):** **22/12/2026 (tối)** (`clean verify -Psprint1-quality` với `>= 85%` Service + Controller + bộ kiểm thử PostgreSQL).
- **Chốt hồ sơ & Nghiệm thu v1.0 (`23/12 – 24/12/2026`):** Chạy UAT tổng thể `FINAL_UAT_REPORT.md` (`#P39`), Sơn nghiệm thu nội bộ `PM-03` (`#P41a` — **23/12 tối**), hoàn thiện HDSD & kịch bản Demo/Retro (`#P40` — **24/12 chiều**).

---

## 5. PHÂN CÔNG 5 THÀNH VIÊN & QUẢN TRỊ CHẤT LƯỢNG

| Thành viên | Vai trò chính | Trách nhiệm sở hữu trong 16 ngày (`09/12–24/12`) | Giờ gốc → Dự kiến với AI |
|---|---|---|:---:|
| **TV1: Khánh** | Điều phối Sprint / BA & UAT | Vận hành Kanban/Daily (không gán việc điều phối cho Sơn), khóa sổ UAT Sprint 1 (`10/12`), soạn & chạy UAT Chặng 1–2–3, lập HDSD & kịch bản Demo/Retrospective | **26h** → **~18–20h** *(7 việc)* |
| **TV2: Sơn** | Trưởng nhóm / DB & Core BE | Hotfix Sprint 1 (đã merge `#83`), mở rộng Schema/Permissions/Seed 1 lần (`10–11/12`), `US-002`/`003` (Cư dân), vá i18n UAT (`#P43`), `US-007` (Gạch nợ `@Version` & PDF), `US-010`/`011` (Báo cáo & Public Mode), review PR Hoà & xác nhận nghiệm thu nội bộ (`PM-03`) | **41h** → **~23–26h** *(12 việc)* |
| **TV3: Hoà** | Tech Lead / Security & Core BE | Cấu hình thư viện Excel/PDF & `SecurityConfig`, vá i18n Auth/User (`#P44`), `US-004` (Export cư dân), `US-005`/`006` (Biểu phí & Batch hóa đơn), `US-008`/`009` (Quỹ tự nguyện & PDF), review PR Sơn/Đức Anh/Huy | **32h** → **~18–21h** *(10 việc)* |
| **TV4: Đức Anh** | Frontend Thymeleaf & UI/UX | Link Đổi mật khẩu (đã merge `#83`), vá responsive/403/UX Sprint 1 (`#P42`), toàn bộ giao diện & JS validation cho Chặng 1 (`residents`), Chặng 2 (`fees`, `invoices`, `payment`), Chặng 3 (`funds`, `fund-contribution`, `fund-report`, `debt-report`) | **33h** → **~17.5–21h** *(9 việc)* |
| **TV5: Huy** | QA Lead & Test Automation | Chốt hồ sơ QA Sprint 1 (`10/12`), Unit/Decision Table/MockMvc/PostgreSQL concurrency tests cho cả 3 chặng, kiểm soát độ bao phủ `>= 85%` và xuất báo cáo Test tổng kết `v1.0` (`22/12`) | **26h** → **~16–18h** *(7 việc)* |
| **TỔNG CỘNG** | | **Wave 0 (31h) + Wave 1 & Fix UAT S1 (35h) + Wave 2 (42h) + Wave 3 (50h)** | **158h** → **~94–106h** *(45 việc)* |

> **Lưu ý quản trị & đường găng (Critical Path):** Các con số giờ gốc (`158h`, gồm `151h` ban đầu + `7h` vá lỗi UAT Sprint 1 `#P42`–`#P44`) là ước lượng kỹ thuật chuẩn; mốc thực tế (`~94–106h`) dự kiến có AI hỗ trợ sinh khung code/test nhưng vẫn cần giữ kỷ luật 3 điểm nghẽn: (1) `#P08` (`10/12 chiều`) & `#P10` (`11/12 trưa`) không được trễ; (2) Hoà gối đầu `#P19` (`14/12`) và `#P30` (`17/12`); (3) Sơn ↔ Hoà review PR trong ngày để giữ 2 ngày đệm `23/12–24/12` cho UAT và nghiệm thu. PR của Đức Anh, Huy, Khánh phải có ít nhất Sơn hoặc Hoà duyệt; **không tự duyệt PR**. Deadline chi tiết từng task xem [github_issues_backlog.md](./sprints/sprint-2-3-4/github_issues_backlog.md).

---

## 6. ĐỊNH NGHĨA HOÀN THÀNH (DoD) & KẾ HOẠCH KIỂM CHỨNG

Mỗi Chặng chỉ được ghi nhận trạng thái theo 4 mức tách biệt: **đã thiết kế → đã triển khai → đã chạy kiểm tra → đã nghiệm thu** (CI xanh không đồng nghĩa hoàn thành nghiệp vụ).

### 6.1. Kiểm thử tự động (chạy ở mỗi mốc Chặng và trước bàn giao cuối)
1. **Maven Build & Quality Gate (Windows):**
   ```powershell
   .\mvnw.cmd --batch-mode --no-transfer-progress clean verify -Psprint1-quality
   ```
   - Yêu cầu: **0 failures, 0 errors**, JaCoCo tổng hợp `com/bluemoon/bfms/service/**` và `com/bluemoon/bfms/controller/**` đạt **Line Coverage >= 85%**.
2. **Kiểm chứng DDL, Migration & Ràng buộc trên PostgreSQL 17 cô lập:**
   - Kiểm chứng cả 2 đường khởi tạo (`schema.sql` + `permissions.sql` + `seed_data.sql` trên DB trống) và nâng cấp (`Sprint 1` + `database/migrations/002_sprint2_3_4_{schema,permissions,seed}.sql`) đều cho cấu trúc cuối giống hệt nhau.
   - Chạy `database/tests/sprint2_3_4_schema_checks.sql` (tệp dự kiến tạo ở Chặng 0) để xác nhận chặn đơn giá ngoài biên, chặn `amount < 0`, chặn biên lai vi phạm XOR, chặn trùng kỳ hóa đơn, và chặn file > 5MB.
3. **Kiểm thử đồng thời & Bất biến nghiệp vụ:**
   - `PaymentConcurrencyPostgresTest` trên PostgreSQL thật: 2 yêu cầu gạch nợ cùng 1 hóa đơn tại cùng thời điểm chỉ có **đúng 1 giao dịch thành công**, giao dịch còn lại nhận `ObjectOptimisticLockingFailureException` và chỉ có 1 `Receipt`.
   - Kiểm chứng hộ đóng `0` đ quỹ tự nguyện không bao giờ xuất hiện trong danh sách nợ `US-011`; khi bật `Public Mode` (`US-010`), HTML/Excel/PDF không rò rỉ CCCD hoặc SĐT.

### 6.2. Kiểm thử thủ công (UAT trên trình duyệt + PostgreSQL thật)
- **Mốc 10/12 (Khóa sổ Sprint 1):** Đăng nhập `admin`, bấm **Tổng quan** (HTTP 200, hiện đúng số liệu căn hộ), mở **Đổi mật khẩu** từ giao diện; xác nhận đầy đủ `SPRINT_1_TEST_REPORT.md` và `UAT_REPORT_SPRINT_1.md`.
- **Mốc 14/12 (`v0.2`):** Thêm nhân khẩu, thử trùng CCCD ở căn khác (bị chặn), chuyển `TAM_TRU`/`TAM_VANG` (bắt buộc nhập khoảng ngày), upload file `<= 5MB`, xuất `.xlsx` và `.pdf` kiểm tra đúng tiếng Việt.
- **Mốc 18/12 (`v0.3`):** Thử nhập phí quản lý `< 7,000` (bị chặn), lập bảng kê tháng tự động, đăng nhập `thuquy` gạch nợ và tải Phiếu thu PDF.
- **Mốc 23–24/12 (`v1.0`):** Tạo đợt vận động, thu `0` đ và `200,000` đ, in Phiếu xác nhận độc lập, bật **Chế độ công khai sảnh** xuất báo cáo đối chiếu che CCCD/SĐT, kiểm tra báo cáo nợ phí `US-011`, hoàn tất `FINAL_UAT_REPORT.md`, nghiệm thu nội bộ `PM-03` và bàn giao Demo/HDSD.
