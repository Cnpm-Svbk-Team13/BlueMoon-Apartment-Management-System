# 📋 DANH MỤC PHẦN VIỆC BACKLOG CHI TIẾT — SPRINT 2, 3 & 4 (GIAI ĐOẠN CUỐI)
## Dự án: BlueMoon BFMS (IT3180 — Nhóm 13, SoICT / HUST)

> **Lưu ý quy chuẩn:**
> - Đây là danh mục phần việc đề xuất kích thước **2–4 giờ/việc** (tổng **45 phần việc / 158 giờ ước lượng kỹ thuật**, gồm 42 việc gốc `151h` + 3 việc vá lỗi UAT Sprint 1 `7h`; dự kiến **~94–106 giờ thực tế khi có AI hỗ trợ**) cho khung thời gian rút gọn **08/12/2026 – 24/12/2026**, bám sát [KE_HOACH_TRIEN_KHAI_SPRINT_2_3_4.md](../../KE_HOACH_TRIEN_KHAI_SPRINT_2_3_4.md) và [PROJECT_CONVENTIONS.md](../../PROJECT_CONVENTIONS.md).
> - Mã `#P01` → `#P44` là mã đề xuất nội bộ, **chưa phải ID GitHub Issue thực tế** cho tới khi được tạo trên GitHub.
> - Mỗi phần việc chỉ có **1 người phụ trách chính (Primary Assignee)**; review chéo tuân thủ quy tắc Sơn ↔ Hoà, không tự duyệt PR.
> - Cột/dòng **Deadline** cập nhật ngày `09/12/2026` theo mốc kết thúc dự án `24/12/2026`. Các thẻ `#P04`, `#P05` đã merge code qua PR `#83` (`2f51066`).

---

## CHẶNG 0: KHÓA SỔ SPRINT 1 & MỞ RỘNG CSDL 1 LẦN (`08/12 – 11/12/2026`)

### [Sprint 1-Fix][PM] Dọn Kanban Sprint 1 và khởi tạo bộ thẻ Chặng 1–2–3
- **Mã gói / Phần việc:** `#P01` (`PM-S1-01`)
- **Người phụ trách (Assignee):** Phạm Nam Khánh (TV1)
- **Ước lượng:** 3h *(AI: ~2h)* | **Deadline:** **09/12/2026 (tối)**
- **Traceability:** `PM-01`, `PRJ-BLUEMOON-2026`
- **Layer Impact:** Project Governance / GitHub Projects
- **Prerequisites:** Đã chốt [KE_HOACH_TRIEN_KHAI_SPRINT_2_3_4.md](../../KE_HOACH_TRIEN_KHAI_SPRINT_2_3_4.md)
- **Acceptance Criteria (Checklist):**
  - [ ] Đóng toàn bộ GitHub Issues Sprint 1 đã hoàn thành mã nguồn và được nghiệm thu (`#23`, `#57`–`#64` và các thẻ liên quan).
  - [ ] Tạo các GitHub Issues cho Chặng 0 & Chặng 1 lên bảng Kanban và gán đúng Assignee.
  - [ ] Lịch họp Daily 10 phút và các mốc Checkpoint (`10/12`, `14/12`, `18/12`, `22/12`, `24/12`) được thông báo cho cả 5 thành viên.

### [Sprint 1-Fix][BA] Soạn thảo 12 kịch bản UAT nền và kịch bản chủ hộ Sprint 1
- **Mã gói / Phần việc:** `#P02` (`PM-S1-02`)
- **Người phụ trách (Assignee):** Phạm Nam Khánh (TV1)
- **Ước lượng:** 4h *(AI: ~2.5h)* | **Deadline:** **10/12/2026 (trưa)**
- **Traceability:** `US-SEC-01`, `US-SEC-02`, `US-001`, `NFR-02`, `RAW-001`, `RAW-002` (`PM-02`, `BA-03`)
- **Layer Impact:** Docs / UAT Scenarios
- **Prerequisites:** Đọc [05_chi_tiet_us_va_acceptance_criteria.md](../../01_requirements_and_planning/05_chi_tiet_us_va_acceptance_criteria.md)
- **Acceptance Criteria (Checklist):**
  - [ ] Tệp `docs/sprints/sprint-1/UAT_SCENARIOS_SPRINT_1.md` (tệp dự kiến nộp Sprint 1) bao phủ đủ 12 kịch bản nền và các kịch bản chủ hộ/lịch sử `BA-03`.
  - [ ] Mỗi kịch bản có bước thao tác, dữ liệu đầu vào mẫu (dữ liệu giả) và kết quả kỳ vọng rõ ràng.
  - [ ] PR tài liệu được Sơn hoặc Hoà duyệt và merge vào `main` trước ngày 10/12/2026.

### [Sprint 1-Fix][BA] Thực thi UAT Sprint 1 trên PostgreSQL thật và lập báo cáo nghiệm thu
- **Mã gói / Phần việc:** `#P03` (`PM-S1-03`)
- **Người phụ trách (Assignee):** Phạm Nam Khánh (TV1)
- **Ước lượng:** 4h *(AI: ~3.5h)* | **Deadline:** **10/12/2026 (tối)**
- **Traceability:** `US-SEC-01`, `US-SEC-02`, `US-001`, `NFR-02` (`PM-02`, `BA-03`)
- **Layer Impact:** Docs / Manual UAT Execution
- **Prerequisites:** `#P02`, `#P04`, `#P05`
- **Acceptance Criteria (Checklist):**
  - [ ] Thực thi toàn bộ kịch bản UAT trên trình duyệt kết nối PostgreSQL thật (đăng nhập, khóa 15 phút sau 5 lần sai, đổi mật khẩu, Dashboard, tài khoản BQT, căn hộ 30 tầng, tra cứu/gán/thay/sửa chủ hộ).
  - [ ] Ghi nhận đầy đủ kết quả Pass/Fail và Bug Log (nếu có) vào `docs/sprints/sprint-1/UAT_REPORT_SPRINT_1.md`.
  - [ ] Bàn giao báo cáo cho Sơn kiểm tra nghiệm thu nội bộ (`PM-03`) trước 10/12/2026.

### [Sprint 1-Fix][BE] Vá route /admin/dashboard, số liệu thống kê và flash error AdminController
- **Mã gói / Phần việc:** `#P04` (`FIX-S1-01`)
- **Người phụ trách (Assignee):** Nguyễn Xuân Sơn (TV2)
- **Ước lượng:** 2h | **Trạng thái:** **Đã merge PR `#83` (`2f51066` / `81a6103`) ngày 08/12/2026**
- **Traceability:** `US-SEC-01`, `US-001`, `RAW-001`
- **Layer Impact:** Service / Controller / Test
- **Prerequisites:** `main` hiện tại (`51ee505`)
- **Acceptance Criteria (Checklist):**
  - [x] `ApartmentService` cung cấp hàm đếm thống kê căn hộ (`totalApartments`, `occupiedApartments`, `vacantApartments`) với `@Transactional(readOnly = true)`.
  - [x] `AdminController.dashboard()` map cả `/admin` và `/admin/dashboard`, truyền đủ 3 số liệu thống kê lên view `admin/dashboard`.
  - [x] `AdminController.setUserStatus()` và `editUser()` bắt `IllegalArgumentException` và trả flash `errorMessage` thay vì JSON 400.
  - [ ] Bổ sung MockMvc test kiểm tra `/admin/dashboard` trả HTTP 200 kèm đủ model attributes *(đã bổ sung test trong `SecurityControllerTest` & `AdminControllerTest`)* và xác nhận chạy `clean verify` sau merge.

### [Sprint 1-Fix][FE] Gắn liên kết Đổi mật khẩu trên Master Layout
- **Mã gói / Phần việc:** `#P05` (`FIX-S1-02`)
- **Người phụ trách (Assignee):** Nghiêm Đức Anh (TV4)
- **Ước lượng:** 2h | **Trạng thái:** **Đã merge code PR `#83` (`2f51066` / `81a6103`) ngày 08/12/2026** *(chờ UAT `#P03`)*
- **Traceability:** `US-SEC-02`, `NFR-02` (`FE-01`, `FE-03`)
- **Layer Impact:** View (`layout.html`)
- **Prerequisites:** `main` hiện tại (`51ee505`)
- **Acceptance Criteria (Checklist):**
  - [x] Thanh topbar hoặc sidebar trong [layout.html](../../../src/main/resources/templates/fragments/layout.html) có liên kết rõ ràng tới `@{/admin/users/change-password}`.
  - [ ] Giao diện desktop và tablet không vỡ bố cục; hoạt động cho mọi role đã đăng nhập *(kiểm tra cùng UAT `#P03`)*.
  - [ ] Kiểm thử thủ công trên trình duyệt bấm từ giao diện mở đúng màn hình Đổi mật khẩu *(kiểm tra cùng UAT `#P03`)*.

### [Sprint 1-Fix][QA] Hoàn thiện CFG Đăng nhập và ParameterizedTest Decision Table Căn hộ
- **Mã gói / Phần việc:** `#P06` (`QA-S1-01`)
- **Người phụ trách (Assignee):** Nguyễn Hợp Huy (TV5)
- **Ước lượng:** 3h *(AI: ~2h)* | **Deadline:** **10/12/2026 (sáng)**
- **Traceability:** `US-SEC-02`, `US-001`, `NFR-02` (`QA-02`, `QA-03`)
- **Layer Impact:** Test / Academic QA Docs
- **Prerequisites:** Đọc [kiem_thu_hoc_thuat_cfg_decision_table.md](../../sprints/sprint-1/kiem_thu_hoc_thuat_cfg_decision_table.md) và `AuthService.java` trên `main`
- **Acceptance Criteria (Checklist):**
  - [ ] Sơ đồ CFG và `AuthServiceBasisPathTest` khớp 100% mã nguồn `AuthService.authenticate()` đã merge trên `main` (bao phủ nhánh vô hiệu hóa và mốc hết khóa `now >= lockedUntil`).
  - [ ] `ApartmentServiceTest` có `@ParameterizedTest` bao phủ đầy đủ 5 Rules (`R1–R4, R6`) của Bảng quyết định Căn hộ 30 tầng.
  - [ ] Toàn bộ unit test mới pass xanh 100%.

### [Sprint 1-Fix][QA] Chạy kiểm thử PostgreSQL thật, Quality Gate và nộp Sprint 1 Test Report
- **Mã gói / Phần việc:** `#P07` (`QA-S1-02`)
- **Người phụ trách (Assignee):** Nguyễn Hợp Huy (TV5)
- **Ước lượng:** 3h *(AI: ~2.5h)* | **Deadline:** **10/12/2026 (tối)**
- **Traceability:** `US-SEC-01`, `US-SEC-02`, `US-001`, `NFR-02` (`QA-04`, `QA-05`)
- **Layer Impact:** Integration Test / QA Report
- **Prerequisites:** `#P04`, `#P06`
- **Acceptance Criteria (Checklist):**
  - [ ] Chạy thực tế `Sprint1PostgresTest` trên database PostgreSQL cô lập và ghi nhận kết quả Pass 2/2.
  - [ ] Chạy `.\mvnw.cmd --batch-mode --no-transfer-progress clean verify -Psprint1-quality` trên `main` sau hotfix, xác nhận Service + Controller line coverage `>= 85%`.
  - [ ] Nộp `docs/sprints/sprint-1/SPRINT_1_TEST_REPORT.md` ghi rõ lệnh chạy, số test, kết quả JaCoCo và giới hạn chưa kiểm tra trước 10/12/2026.

### [Sprint 2][DB] Mở rộng schema.sql và tạo migration 002 cho Cư dân, Phí bắt buộc, Quỹ tự nguyện và Biên lai
- **Mã gói / Phần việc:** `#P08` (`DB-234-01`)
- **Người phụ trách (Assignee):** Nguyễn Xuân Sơn (TV2)
- **Ước lượng:** 4h *(AI: ~2.5h)* | **Deadline:** **10/12/2026 (chiều)**
- **Traceability:** `US-002`, `US-005`, `US-006`, `US-007`, `US-008`, `US-009` (`RAW-003..025`)
- **Layer Impact:** Database (PostgreSQL DDL & Migration)
- **Prerequisites:** [schema.sql](../../../database/schema.sql) hiện hành
- **Acceptance Criteria (Checklist):**
  - [ ] Cập nhật [schema.sql](../../../database/schema.sql) thành bản bootstrap đầy đủ 14 bảng (dùng cho DB trống): thêm `national_id_issue_date DATE`, `national_id_issue_place VARCHAR(150)` vào `persons` và 7 bảng mới: `resident_documents` (ràng buộc `file_size_bytes BETWEEN 1 AND 5242880`), `fee_types` (CHECK Phí DV `2500..16500`, Phí QL `>= 7000`), `invoices` (có `version BIGINT NOT NULL DEFAULT 0`, `UNIQUE (apartment_id, period_month, period_year)`), `invoice_items`, `campaign_funds` (`end_date >= start_date`), `fund_contributions` (`amount DECIMAL(12,2) >= 0`), `receipts` (CHECK XOR bắt buộc giữa `invoice_id` và `fund_contribution_id` khớp `receipt_type`).
  - [ ] Tạo tệp nâng cấp `database/migrations/002_sprint2_3_4_schema.sql` (`ALTER TABLE persons` + tạo 7 bảng mới, chỉ mục, trigger `updated_at` và append-only cho `receipts`) để nâng cấp DB Sprint 1 đang chạy mà không mất dữ liệu.
  - [ ] Toàn bộ cột tiền/diện tích dùng `DECIMAL(12,2)`; cấu trúc bảng/ràng buộc cuối cùng giữa bản bootstrap mới và bản nâng cấp khớp nhau 100%.

### [Sprint 2][DB] Cập nhật permissions/seed, tạo migration 002 và kiểm chứng đối chiếu PostgreSQL 17
- **Mã gói / Phần việc:** `#P09` (`DB-234-02`)
- **Người phụ trách (Assignee):** Nguyễn Xuân Sơn (TV2)
- **Ước lượng:** 3h *(AI: ~2.5h)* | **Deadline:** **11/12/2026 (sáng)**
- **Traceability:** `US-002` → `US-011`, `NFR-02`
- **Layer Impact:** Database (PostgreSQL DCL/DML/Migration/Tests)
- **Prerequisites:** `#P08`
- **Acceptance Criteria (Checklist):**
  - [ ] Cập nhật [permissions.sql](../../../database/permissions.sql) & [seed_data.sql](../../../database/seed_data.sql) cho đường cài mới (cấp quyền tối thiểu cho `bluemoon_app`, chỉ `SELECT, INSERT` cho `receipts`; nạp dữ liệu mẫu tổng hợp khi 14 bảng rỗng).
  - [ ] Tạo `database/migrations/002_sprint2_3_4_permissions.sql` và `database/migrations/002_sprint2_3_4_seed.sql` (chỉ nạp mẫu vào các bảng mới khi chúng rỗng, không đụng 7 bảng Sprint 1) kèm hướng dẫn chạy trong [database/README.md](../../../database/README.md).
  - [ ] Viết và chạy `database/tests/sprint2_3_4_schema_checks.sql` trên PostgreSQL 17 cô lập cho cả 2 đường (DB mới và DB Sprint 1 nâng cấp qua migration 002), chứng minh chặn thành công mọi ca vi phạm (đơn giá ngoài biên, `amount < 0`, biên lai vi phạm XOR, trùng kỳ hóa đơn, file > 5MB).

### [Sprint 2][ARCH] Cấu hình thư viện Excel/PDF tiếng Việt và lưu trữ tệp đính kèm trong pom.xml
- **Mã gói / Phần việc:** `#P10` (`ARCH-234-01`)
- **Người phụ trách (Assignee):** Phạm Thái Hoà (TV3)
- **Ước lượng:** 3h *(AI: ~2h)* | **Deadline:** **11/12/2026 (trưa)**
- **Traceability:** `US-002`, `US-004`, `US-007`, `US-009`, `US-010`, `US-011`
- **Layer Impact:** Build (`pom.xml`) / Config / Static Resources
- **Prerequisites:** `#P08` (review chéo PR DB)
- **Acceptance Criteria (Checklist):**
  - [ ] Review chéo PR mở rộng DB của Sơn (`#P08`, `#P09`).
  - [ ] Thêm `org.apache.poi:poi-ooxml` và `com.github.librepdf:openpdf` vào [pom.xml](../../../pom.xml), nhúng sẵn font Unicode tiếng Việt trong `src/main/resources/fonts/`.
  - [ ] Cấu hình thuộc tính đường dẫn lưu tệp đính kèm cục bộ (mặc định ngoài `src/`) trong `application.yml` và `application-test.yml`; lệnh `.\mvnw.cmd clean verify` biên dịch và chạy sạch trên Java 25.

---

## CHẶNG 1 / SPRINT 2: NHÂN KHẨU, CƯ TRÚ & BÁO CÁO HÀNH CHÍNH (`11/12 – 14/12/2026` → `v0.2`)

### [Sprint 2][BE] Ánh xạ Entity Person mở rộng, ResidentDocument, Repository và DTOs cư dân
- **Mã gói / Phần việc:** `#P11` (`BE-S2-01`)
- **Người phụ trách (Assignee):** Nguyễn Xuân Sơn (TV2)
- **Ước lượng:** 3h *(AI: ~1.5h)* | **Deadline:** **11/12/2026 (tối)**
- **Traceability:** `US-002`, `US-003` (`RAW-003..008`)
- **Layer Impact:** Entity / Repository / DTO
- **Prerequisites:** `#P08`
- **Acceptance Criteria (Checklist):**
  - [ ] Cập nhật `Person.java` với `nationalIdIssueDate` và `nationalIdIssuePlace` (nullable, tương thích Hibernate `validate`).
  - [ ] Tạo `ResidentDocument.java`, `ResidentDocumentRepository.java`, cập nhật `ResidentRepository.java` với các query tìm kiếm/kiểm tra trùng CCCD toàn cục và lọc đa tiêu chí.
  - [ ] Tạo `ResidentForm`, `ResidentFilterForm`, `ResidentSummaryView` với Jakarta Bean Validation đầy đủ (`@Pattern` CCCD 12 số, ngày sinh, bắt buộc chọn từ `RelationshipWithHead` và `ResidenceStatus`).

### [Sprint 2][BE] Hiện thực hóa ResidentService CRUD nhân khẩu và chặn trùng CCCD toàn cục
- **Mã gói / Phần việc:** `#P12` (`BE-S2-02`)
- **Người phụ trách (Assignee):** Nguyễn Xuân Sơn (TV2)
- **Ước lượng:** 4h *(AI: ~2h)* | **Deadline:** **12/12/2026 (trưa)**
- **Traceability:** `US-002` (`RAW-003..005, 007, 008`)
- **Layer Impact:** Service
- **Prerequisites:** `#P11`
- **Acceptance Criteria (Checklist):**
  - [ ] Cho phép thêm/cập nhật nhân khẩu gắn với hộ `ACTIVE` của căn hộ; trả danh sách nhân khẩu kèm phân loại nhóm tuổi tự động.
  - [ ] Thực hiện Global Validation: chặn lưu và báo lỗi rõ ràng nếu CCCD đã gắn vào nhân khẩu ở căn hộ khác.
  - [ ] Bắt buộc `RelationshipWithHead` thuộc enum chuẩn; toàn bộ thao tác ghi bọc `@Transactional(rollbackFor = Exception.class)` và ghi `AuditLog`.

### [Sprint 2][BE] Hiện thực hóa đổi trạng thái cư trú và upload/download tệp đính kèm <= 5MB
- **Mã gói / Phần việc:** `#P13` (`BE-S2-03`)
- **Người phụ trách (Assignee):** Nguyễn Xuân Sơn (TV2)
- **Ước lượng:** 3h *(AI: ~2h)* | **Deadline:** **12/12/2026 (tối)**
- **Traceability:** `US-002` (AC 4), `US-003` (`RAW-006`, Luật Cư trú 2020)
- **Layer Impact:** Service
- **Prerequisites:** `#P10`, `#P12`
- **Acceptance Criteria (Checklist):**
  - [ ] Trạng thái `THUONG_TRU` tự động đưa `startDate` và `endDate` về `null`; `TAM_TRU` hoặc `TAM_VANG` bắt buộc `startDate != null`, `endDate != null`, `endDate >= startDate`.
  - [ ] Ghi `AuditLog` mỗi lần thay đổi trạng thái cư trú kèm `actorId` và thời gian.
  - [ ] Upload tệp kiểm tra dung lượng `<= 5MB`, chỉ nhận ảnh (JPG/PNG/WEBP) và PDF, lưu tên ngẫu nhiên chống path traversal; hỗ trợ xem trước/tải xuống an toàn.

### [Sprint 2][BE] Hiện thực hóa ResidentReportService xuất Excel/PDF và ResidentController
- **Mã gói / Phần việc:** `#P14` (`BE-S2-04`)
- **Người phụ trách (Assignee):** Phạm Thái Hoà (TV3)
- **Ước lượng:** 3h *(AI: ~2h)* | **Deadline:** **13/12/2026 (trưa)**
- **Traceability:** `US-002`, `US-003`, `US-004` (`RAW-009`, `RAW-010`)
- **Layer Impact:** Service / Controller
- **Prerequisites:** `#P10`, `#P13`
- **Acceptance Criteria (Checklist):**
  - [ ] `ResidentReportService` lọc linh hoạt theo khoảng tầng, mã căn hộ, trạng thái cư trú và tìm kiếm nhanh theo họ tên/CCCD/mã căn.
  - [ ] Xuất `.xlsx` (Apache POI) đúng thứ tự cột: `Mã căn, Họ tên, Ngày sinh, CCCD, Quan hệ, Trạng thái`; xuất `.pdf` (OpenPDF) tiếng Việt có tiêu đề, quốc hiệu tiêu ngữ và ô chữ ký.
  - [ ] `ResidentController` (`/admin/residents/**`) chỉ làm nhiệm vụ điều hướng, `@Valid` DTO và kiểm tra quyền `ROLE_ADMIN`/`ROLE_ACCOUNTANT` qua `AuthenticatedPrincipal`.

### [Sprint 2][FE] Xây dựng màn hình Danh sách Nhân khẩu, Bộ lọc và Xuất báo cáo hành chính
- **Mã gói / Phần việc:** `#P15` (`FE-S2-01`)
- **Người phụ trách (Assignee):** Nghiêm Đức Anh (TV4)
- **Ước lượng:** 4h *(AI: ~2h)* | **Deadline:** **13/12/2026 (tối)** *(dựng khung sớm từ 12/12)*
- **Traceability:** `US-002`, `US-004` (`RAW-009`, `RAW-010`)
- **Layer Impact:** View (`templates/admin/residents.html`, `layout.html`) / JS
- **Prerequisites:** `#P14`
- **Acceptance Criteria (Checklist):**
  - [ ] Mở liên kết **Quản lý cư dân** trong [layout.html](../../../src/main/resources/templates/fragments/layout.html) trỏ tới `/admin/residents`.
  - [ ] Hiển thị bảng nhân khẩu theo căn hộ, bộ lọc khoảng tầng/trạng thái cư trú/mã căn và ô tìm kiếm nhanh.
  - [ ] Có nút **Thêm nhân khẩu**, **Xuất Excel** và **Xuất PDF** gắn đúng route backend, responsive trên desktop/tablet.

### [Sprint 2][FE] Xây dựng Form Thêm/Sửa Nhân khẩu, Ngày Tạm trú/Tạm vắng và Tệp đính kèm
- **Mã gói / Phần việc:** `#P16` (`FE-S2-02`)
- **Người phụ trách (Assignee):** Nghiêm Đức Anh (TV4)
- **Ước lượng:** 4h *(AI: ~2.5h)* | **Deadline:** **14/12/2026 (trưa)**
- **Traceability:** `US-002`, `US-003` (`RAW-003..008`)
- **Layer Impact:** View (`templates/admin/resident-form.html`) / JS
- **Prerequisites:** `#P14`
- **Acceptance Criteria (Checklist):**
  - [ ] Dropdown **Mối quan hệ với chủ hộ** khóa cứng theo danh mục enum, hiển thị nhãn tiếng Việt chuẩn.
  - [ ] JS tự động hiện và đặt `required` cho `startDate`/`endDate` khi chọn `TAM_TRU` hoặc `TAM_VANG`; ẩn và xóa giá trị khi chọn `THUONG_TRU`.
  - [ ] Hỗ trợ chọn tệp ảnh/PDF (kiểm tra kích thước `<= 5MB` phía client) và hiển thị danh sách tệp đã tải để xem trước/tải về.

### [Sprint 2][QA] Viết Unit Test và MockMvc Integration Test cho Phân hệ Cư dân (US-002/003/004)
- **Mã gói / Phần việc:** `#P17` (`QA-S2-01`)
- **Người phụ trách (Assignee):** Nguyễn Hợp Huy (TV5)
- **Ước lượng:** 4h *(AI: ~2h)* | **Deadline:** **14/12/2026 (trưa)**
- **Traceability:** `US-002`, `US-003`, `US-004`, `NFR-02`
- **Layer Impact:** Test (Service & Controller)
- **Prerequisites:** `#P13`, `#P14`
- **Acceptance Criteria (Checklist):**
  - [ ] `ResidentServiceTest` kiểm tra đủ: trùng CCCD khác căn hộ, biên ngày `TAM_TRU`/`TAM_VANG` (`endDate < startDate`, `THUONG_TRU` có ngày), file `> 5MB` và file sai định dạng.
  - [ ] `ResidentControllerTest` (MockMvc) kiểm tra RBAC (chặn `ROLE_CASHIER` HTTP 403), upload tệp hợp lệ và endpoint xuất `.xlsx`/`.pdf` trả HTTP 200 đúng Content-Type.
  - [ ] Chạy `.\mvnw.cmd --batch-mode --no-transfer-progress clean verify -Psprint1-quality` pass xanh và giữ độ bao phủ `>= 85%`.

### [Sprint 2][BA] Soạn và chạy UAT Chặng 1 (Cư dân, Cư trú & Xuất báo cáo) trên PostgreSQL thật
- **Mã gói / Phần việc:** `#P18` (`BA-S2-01`)
- **Người phụ trách (Assignee):** Phạm Nam Khánh (TV1)
- **Ước lượng:** 3h *(AI: ~2.5h)* | **Deadline:** **14/12/2026 (tối)**
- **Traceability:** `US-002`, `US-003`, `US-004` (`RAW-003..010`)
- **Layer Impact:** Docs / Manual UAT
- **Prerequisites:** `#P15`, `#P16`, `#P17`
- **Acceptance Criteria (Checklist):**
  - [ ] Bổ sung kịch bản UAT Chặng 1 vào hồ sơ UAT và thực thi trực tiếp trên trình duyệt kết nối PostgreSQL thật.
  - [ ] Mở kiểm tra file `.xlsx` và `.pdf` xuất từ `US-004` (đúng cột, không vỡ chữ tiếng Việt).
  - [ ] Cập nhật kết quả đạt/lỗi vào nhật ký UAT để chốt mốc `v0.2` ngày 14/12/2026.

#### Bổ sung vá lỗi sau UAT Sprint 1 ([UAT_REPORT_SPRINT_1.md](../sprint-1/UAT_REPORT_SPRINT_1.md): `BUG-01` → `BUG-06`)

### [Sprint 1-Fix][FE] Sửa tràn khung Tablet 768px, trang lỗi 403 tiếng Việt và hoàn thiện UX Layout
- **Mã gói / Phần việc:** `#P42` (`FIX-UAT-01`)
- **Người phụ trách (Assignee):** Nghiêm Đức Anh (TV4)
- **Ước lượng:** 3h *(AI: ~1.5–2h)* | **Deadline:** **17/12/2026**
- **Traceability:** `NFR-04`, `US-SEC-01`, `US-SEC-02`, `US-001` (`UAT_REPORT_SPRINT_1.md`: `BUG-01`, `BUG-02`, `BUG-03` phần UI, `BUG-04`, `BUG-05`, `BUG-06`)
- **Layer Impact:** View (`templates/error/403.html`, `layout.html`, `portal/home.html`, `apartments.html`, `dashboard.html`, `users.html`, `change-password.html`) / Static (`css/app.css`, `js/app.js`)
- **Prerequisites:** `#P03` ([UAT_REPORT_SPRINT_1.md](../sprint-1/UAT_REPORT_SPRINT_1.md)), `main` (`0d55ec1`)
- **Acceptance Criteria (Checklist):**
  - [ ] (`BUG-02` Major) Nâng breakpoint thu gọn sidebar từ `700px` lên `>= 768px` trong `app.css`/`app.js`; tại `768x1024`, `/admin/dashboard`, `/admin/users`, `/admin/apartments` không tràn ngang và nút menu `☰` hiển thị, đóng/mở đúng.
  - [ ] (`BUG-03` phần UI) Hiển thị nhãn tiếng Việt cho loại mặt bằng trên `apartments.html` (`Kiot`, `Thương mại`, `Căn hộ ở`, `Penthouse`) thay cho mã enum; đồng bộ tiêu đề tiếng Việt trên `dashboard.html`.
  - [ ] (`BUG-01` Minor) Bổ sung trang `templates/error/403.html` tiếng Việt thay cho *Whitelabel Error Page* khi bị chặn quyền `403`.
  - [ ] (`BUG-04` Minor) Bổ sung nút **Đổi mật khẩu** và **Đăng xuất** trên `portal/home.html`.
  - [ ] (`BUG-05`, `BUG-06` Minor) Xóa thẻ `<input name="_csrf">` thủ công bị trùng trên các form đã dùng `th:action`, thêm `id`/`name` cho `input[data-user-search]`, và chỉ hiển thị mục **Quản lý tài khoản** trên sidebar với `ROLE_ADMIN`.
  - [ ] Kiểm thử thủ công trên trình duyệt (`1440x900` và `768x1024`) và pass `clean verify`.

### [Sprint 1-Fix][BE] Việt hóa thông báo flash và validation phân hệ Căn hộ, Chủ hộ
- **Mã gói / Phần việc:** `#P43` (`FIX-UAT-02`)
- **Người phụ trách (Assignee):** Nguyễn Xuân Sơn (TV2)
- **Ước lượng:** 2h *(AI: ~1h)* | **Deadline:** **17/12/2026**
- **Traceability:** `NFR-04`, `US-001`, `RAW-001`, `RAW-002` (`UAT_REPORT_SPRINT_1.md`: `BUG-03`)
- **Layer Impact:** Service / Controller / Test (`ApartmentController`, `ApartmentService`, `HouseholdHeadController`, `HouseholdHeadService` và tests liên quan)
- **Prerequisites:** `#P03` ([UAT_REPORT_SPRINT_1.md](../sprint-1/UAT_REPORT_SPRINT_1.md)), `main` (`0d55ec1`)
- **Acceptance Criteria (Checklist):**
  - [ ] (`BUG-03` Major) Việt hóa toàn bộ thông báo flash/lỗi hiển thị ra UI: tạo/cập nhật căn hộ thành công, trùng mã căn hộ, không tìm thấy hồ sơ khi tra cứu CCCD, lưu chủ hộ thành công và các lỗi validation miền liên quan.
  - [ ] Cập nhật đồng bộ các assertion trong `ApartmentServiceTest`, `ApartmentControllerTest`, `HouseholdHeadWebTest`.
  - [ ] Chạy `.\mvnw.cmd --batch-mode --no-transfer-progress clean verify -Psprint1-quality` đạt **BUILD SUCCESS**, giữ line coverage `>= 85%`.

### [Sprint 1-Fix][BE] Việt hóa thông báo lỗi phân hệ Tài khoản BQT và Xác thực
- **Mã gói / Phần việc:** `#P44` (`FIX-UAT-03`)
- **Người phụ trách (Assignee):** Phạm Thái Hoà (TV3)
- **Ước lượng:** 2h *(AI: ~1h)* | **Deadline:** **17/12/2026**
- **Traceability:** `NFR-04`, `US-SEC-01`, `US-SEC-02`, `NFR-02` (`UAT_REPORT_SPRINT_1.md`: `BUG-03`)
- **Layer Impact:** Service / Controller / Test (`UserService`, `AuthService`, `AdminController`, `AuthController` và tests liên quan)
- **Prerequisites:** `#P03` ([UAT_REPORT_SPRINT_1.md](../sprint-1/UAT_REPORT_SPRINT_1.md)), `main` (`0d55ec1`)
- **Acceptance Criteria (Checklist):**
  - [ ] (`BUG-03` Major) Việt hóa các thông báo lỗi hiển thị ra UI (`"Account does not exist."`, `"Current password is incorrect."`, lỗi trùng username/email); giữ nguyên quy tắc thông báo chung ở màn hình đăng nhập.
  - [ ] Cập nhật đồng bộ các assertion trong `AdminControllerTest`, `UserServiceTest`, `AuthServiceTest`, `SecurityControllerTest`.
  - [ ] Chạy `.\mvnw.cmd --batch-mode --no-transfer-progress clean verify -Psprint1-quality` đạt **BUILD SUCCESS**, giữ line coverage `>= 85%`.

---

## CHẶNG 2 / SPRINT 3: BIỂU PHÍ, TÍNH PHÍ TỰ ĐỘNG & GẠCH NỢ QUẦY (`14/12 – 18/12/2026` → `v0.3`)

### [Sprint 3][BE] Ánh xạ JPA Entities và Repositories phân hệ Thu phí bắt buộc
- **Mã gói / Phần việc:** `#P19` (`BE-S3-01`)
- **Người phụ trách (Assignee):** Phạm Thái Hoà (TV3)
- **Ước lượng:** 3h *(AI: ~1.5h)* | **Deadline:** **14/12/2026 (tối)** *(gối đầu ngay sau `#P08`)*
- **Traceability:** `US-005`, `US-006`, `US-007` (`RAW-011..017, 020`)
- **Layer Impact:** Entity / Repository / DTO
- **Prerequisites:** `#P08`
- **Acceptance Criteria (Checklist):**
  - [ ] Tạo `FeeType`, `FeeCategory`, `Invoice` (khai báo `@Version private Long version`), `InvoiceItem`, `PaymentStatus`, `Receipt`, `ReceiptType`, `PaymentMethod`.
  - [ ] Toàn bộ trường đơn giá, diện tích, thành tiền dùng `BigDecimal` (tuyệt đối không dùng `float`/`double`).
  - [ ] Tạo các Repository và DTO (`FeeTypeForm`, `BillingRunForm`, `PaymentForm`, `InvoiceSummaryView`) tương thích Hibernate `validate`.

### [Sprint 3][BE] Hiện thực hóa FeeTypeService và FeeTypeController cấu hình biểu phí theo m2
- **Mã gói / Phần việc:** `#P20` (`BE-S3-02`)
- **Người phụ trách (Assignee):** Phạm Thái Hoà (TV3)
- **Ước lượng:** 3h *(AI: ~1.5h)* | **Deadline:** **15/12/2026 (trưa)**
- **Traceability:** `US-005` (`RAW-011`, `RAW-013`, `RAW-014`, Thông tư 02/2016/TT-BXD)
- **Layer Impact:** Service / Controller
- **Prerequisites:** `#P19`
- **Acceptance Criteria (Checklist):**
  - [ ] Kiểm tra nghiêm ngặt bằng `BigDecimal`: Phí dịch vụ trong `[2500.00, 16500.00]`; Phí quản lý `>= 7000.00`.
  - [ ] Thao tác thêm/sửa/bật-tắt biểu phí bọc trong `@Transactional(rollbackFor = Exception.class)` và ghi `AuditLog`.
  - [ ] `FeeTypeController` (`/admin/fees/**`) chỉ cho phép `ROLE_ADMIN` và `ROLE_ACCOUNTANT`.

### [Sprint 3][BE] Hiện thực hóa BillingService và BillingController lập bảng kê công nợ tháng
- **Mã gói / Phần việc:** `#P21` (`BE-S3-03`)
- **Người phụ trách (Assignee):** Phạm Thái Hoà (TV3)
- **Ước lượng:** 4h *(AI: ~2h)* | **Deadline:** **15/12/2026 (tối)**
- **Traceability:** `US-006` (`RAW-012`, `RAW-015`)
- **Layer Impact:** Service / Controller
- **Prerequisites:** `#P20`
- **Acceptance Criteria (Checklist):**
  - [ ] `BillingService.generateMonthlyInvoices(month, year, actorId, ip)` chạy trong `@Transactional(rollbackFor = Exception.class)`, lấy toàn bộ căn hộ hợp lệ (`areaSqm > 0`) nhân với đơn giá các biểu phí đang hoạt động.
  - [ ] Tạo `Invoice` trạng thái `UNPAID` kèm các `InvoiceItem` chi tiết; chống phát sinh trùng kỳ `(apartment_id, period_month, period_year)`.
  - [ ] Trả về kết quả tổng hợp (số hóa đơn đã tạo, bỏ qua đã có, cảnh báo nếu có căn hộ diện tích bất thường) cho `BillingController` (`/admin/invoices/**`).

### [Sprint 3][BE] Hiện thực hóa PaymentService gạch nợ ACID và khóa lạc quan @Version
- **Mã gói / Phần việc:** `#P22` (`BE-S3-04`)
- **Người phụ trách (Assignee):** Nguyễn Xuân Sơn (TV2)
- **Ước lượng:** 4h *(AI: ~2.5h)* | **Deadline:** **16/12/2026 (chiều)**
- **Traceability:** `US-007` (`RAW-016`, `RAW-017`, `RAW-020`, `AGENTS.md` Mục 3)
- **Layer Impact:** Service
- **Prerequisites:** `#P19`, `#P21`
- **Acceptance Criteria (Checklist):**
  - [ ] Hàm `payInvoice(invoiceId, expectedVersion, paymentMethod, actorId, ip)` chạy trong `@Transactional(rollbackFor = Exception.class)`.
  - [ ] Chỉ cho phép gạch nợ hóa đơn `UNPAID`; cập nhật `PAID`, `paidAt`, `paidByUser` và đối chiếu `expectedVersion` với `@Version` để chặn double-payment đồng thời (`ObjectOptimisticLockingFailureException`).
  - [ ] Tạo bản ghi `Receipt` loại `MANDATORY_FEE` liên kết `invoice_id` (`fund_contribution_id = null`) và ghi `AuditLog`.

### [Sprint 3][BE] Hiện thực hóa ReceiptPdfService, CashierController và phân quyền ROLE_CASHIER
- **Mã gói / Phần việc:** `#P23` (`BE-S3-05`)
- **Người phụ trách (Assignee):** Nguyễn Xuân Sơn (TV2)
- **Ước lượng:** 4h *(AI: ~2.5h)* | **Deadline:** **17/12/2026 (trưa)**
- **Traceability:** `US-007`, `US-SEC-01`, `NFR-02`
- **Layer Impact:** Config / Service / Controller
- **Prerequisites:** `#P10`, `#P22`
- **Acceptance Criteria (Checklist):**
  - [ ] Cập nhật `SecurityConfig` mở `/cashier/**` cho `ROLE_ADMIN`, `ROLE_ACCOUNTANT`, `ROLE_CASHIER` (chặn `ROLE_RESIDENT`).
  - [ ] `ReceiptPdfService` sinh Phiếu thu phí bắt buộc PDF tiếng Việt rõ dấu (mã biên lai, mã căn, chủ hộ, kỳ thu, chi tiết các khoản phí, tổng tiền, hình thức nộp, người thu, ngày thu).
  - [ ] `CashierController` (`/cashier/payments/**`) hỗ trợ tra cứu nhanh theo số phòng, xem danh sách hóa đơn chưa nộp, bấm gạch nợ và tải file PDF.

### [Sprint 3][FE] Xây dựng giao diện Cấu hình Biểu phí theo m2 (US-005)
- **Mã gói / Phần việc:** `#P24` (`FE-S3-01`)
- **Người phụ trách (Assignee):** Nghiêm Đức Anh (TV4)
- **Ước lượng:** 4h *(AI: ~2h)* | **Deadline:** **16/12/2026 (trưa)**
- **Traceability:** `US-005` (`RAW-011`, `RAW-013`, `RAW-014`)
- **Layer Impact:** View (`templates/admin/fees.html`, `fee-form.html`) / JS
- **Prerequisites:** `#P20`
- **Acceptance Criteria (Checklist):**
  - [ ] Hiển thị bảng danh mục biểu phí hiện hành, đơn giá (VNĐ/m²), trạng thái và nút Thêm/Sửa.
  - [ ] Form cấu hình kiểm tra biên phía client theo loại phí (Phí DV `2.500–16.500`, Phí QL `>= 7.000`) và hiển thị lỗi validation từ backend.

> **Ghi chú bàn giao cho Đức Anh (TV4)**
>
> Trong `fee-form.html`, form sửa dùng `th:object="${feeTypeForm}"` và gửi lại giá trị backend cấp bằng `<input type="hidden" th:field="*{revision}">`. Nếu biểu phí đã thay đổi sau khi mở form, hiển thị lỗi chung của form để người dùng biết cần mở lại. Form tạo mới không cần trường này.

### [Sprint 3][FE] Xây dựng giao diện Tính phí tự động hàng tháng (US-006)
- **Mã gói / Phần việc:** `#P25` (`FE-S3-02`)
- **Người phụ trách (Assignee):** Nghiêm Đức Anh (TV4)
- **Ước lượng:** 4h *(AI: ~2h)* | **Deadline:** **16/12/2026 (tối)**
- **Traceability:** `US-006` (`RAW-012`, `RAW-015`)
- **Layer Impact:** View (`templates/admin/invoices.html`)
- **Prerequisites:** `#P21`
- **Acceptance Criteria (Checklist):**
  - [ ] Có form chọn tháng/năm và nút **Lập bảng kê tháng** gửi POST kèm CSRF token.
  - [ ] Hiển thị bảng kê hóa đơn theo kỳ (mã hóa đơn, mã căn, diện tích, tổng tiền, hạn nộp, trạng thái `Chưa nộp`/`Đã nộp`) và banner cảnh báo (nếu có).

### [Sprint 3][FE] Xây dựng giao diện Quầy thu tiền, Gạch nợ và Tải phiếu thu PDF (US-007)
- **Mã gói / Phần việc:** `#P26` (`FE-S3-03`)
- **Người phụ trách (Assignee):** Nghiêm Đức Anh (TV4)
- **Ước lượng:** 4h *(AI: ~2.5h)* | **Deadline:** **17/12/2026 (tối)**
- **Traceability:** `US-007` (`RAW-016`, `RAW-017`, `RAW-020`)
- **Layer Impact:** View (`templates/cashier/payment.html`, `layout.html`)
- **Prerequisites:** `#P23`
- **Acceptance Criteria (Checklist):**
  - [ ] Mở liên kết **Quản lý thu phí** trong [layout.html](../../../src/main/resources/templates/fragments/layout.html) dẫn tới màn hình thu tiền/bảng kê.
  - [ ] Form tìm kiếm nhanh theo số phòng, hiển thị chi tiết từng khoản của hóa đơn `UNPAID`, truyền trường ẩn `version` khi bấm **Xác nhận gạch nợ** và có nút **In/Tải Phiếu thu PDF** cho hóa đơn `PAID`.

### [Sprint 3][QA] Viết Unit Test biên giá FeeType và độ chính xác BigDecimal BillingService
- **Mã gói / Phần việc:** `#P27` (`QA-S3-01`)
- **Người phụ trách (Assignee):** Nguyễn Hợp Huy (TV5)
- **Ước lượng:** 4h *(AI: ~2h)* | **Deadline:** **16/12/2026 (tối)**
- **Traceability:** `US-005`, `US-006`
- **Layer Impact:** Test (Service)
- **Prerequisites:** `#P20`, `#P21`
- **Acceptance Criteria (Checklist):**
  - [ ] `FeeTypeServiceTest` kiểm tra bằng `@ParameterizedTest` các giá trị biên (`2499.99`, `2500.00`, `16500.00`, `16500.01` cho Phí DV; `6999.99`, `7000.00` cho Phí QL).
  - [ ] `BillingServiceTest` kiểm tra phép nhân `BigDecimal` chính xác đến 2 chữ số thập phân và chống tạo trùng hóa đơn cùng tháng/năm.

### [Sprint 3][QA] Viết test Gạch nợ, RBAC Thủ quỹ và cạnh tranh @Version trên PostgreSQL
- **Mã gói / Phần việc:** `#P28` (`QA-S3-02`)
- **Người phụ trách (Assignee):** Nguyễn Hợp Huy (TV5)
- **Ước lượng:** 4h *(AI: ~3h)* | **Deadline:** **18/12/2026 (trưa)**
- **Traceability:** `US-007`, `NFR-02`, `AGENTS.md` Mục 3
- **Layer Impact:** Test (Service / MockMvc / PostgreSQL Concurrency)
- **Prerequisites:** `#P22`, `#P23`
- **Acceptance Criteria (Checklist):**
  - [ ] `PaymentServiceTest` và `CashierControllerTest` kiểm tra gạch nợ thành công, chặn gạch nợ hóa đơn đã `PAID`, tải PDF trả HTTP 200 (`application/pdf`), và `ROLE_CASHIER` không vào được `/admin/users`.
  - [ ] `PaymentConcurrencyPostgresTest` chứng minh 2 luồng cùng gạch nợ 1 hóa đơn trên PostgreSQL thật chỉ có đúng 1 luồng thành công và chỉ tạo 1 `Receipt`.
  - [ ] Chạy `.\mvnw.cmd --batch-mode --no-transfer-progress clean verify -Psprint1-quality` pass xanh (`>= 85%`).

### [Sprint 3][BA] Chạy UAT Chặng 2 luồng Biểu phí → Bảng kê → Gạch nợ & Phiếu thu PDF
- **Mã gói / Phần việc:** `#P29` (`BA-S3-01`)
- **Người phụ trách (Assignee):** Phạm Nam Khánh (TV1)
- **Ước lượng:** 4h *(AI: ~3.5h)* | **Deadline:** **18/12/2026 (tối)**
- **Traceability:** `US-005`, `US-006`, `US-007`
- **Layer Impact:** Docs / Manual UAT
- **Prerequisites:** `#P24`, `#P25`, `#P26`, `#P28`
- **Acceptance Criteria (Checklist):**
  - [ ] Thực thi UAT bằng cả tài khoản `ketoan` và `thuquy` trên PostgreSQL thật: cấu hình biểu phí, lập bảng kê tháng cho căn hộ 30 tầng, gạch nợ tại quầy.
  - [ ] Kiểm tra nội dung file Phiếu thu PDF tải về khớp 100% số tiền và tên chủ hộ, ghi nhận kết quả chốt mốc `v0.3` ngày 18/12/2026.

---

## CHẶNG 3 / SPRINT 4: QUỸ TỰ NGUYỆN, PUBLIC MODE, BÁO CÁO NỢ & V1.0 (`17/12 – 24/12/2026` → `v1.0`)

### [Sprint 4][BE] Ánh xạ Entities và Repositories cho Đợt vận động & Đóng góp Quỹ tự nguyện
- **Mã gói / Phần việc:** `#P30` (`BE-S4-01`)
- **Người phụ trách (Assignee):** Phạm Thái Hoà (TV3)
- **Ước lượng:** 3h *(AI: ~1.5h)* | **Deadline:** **17/12/2026 (trưa)** *(gối đầu ngay sau `#P08`)*
- **Traceability:** `US-008`, `US-009` (`RAW-021..025`)
- **Layer Impact:** Entity / Repository / DTO
- **Prerequisites:** `#P08`
- **Acceptance Criteria (Checklist):**
  - [ ] Tạo `CampaignFund`, `CampaignFundStatus`, `FundContribution`, các Repository tương ứng và DTOs (`CampaignFundForm`, `FundContributionForm`, `FundReportFilterForm`).
  - [ ] Toàn bộ số tiền dùng `BigDecimal` khớp `DECIMAL(12,2)` và tương thích Hibernate `validate`.

### [Sprint 4][BE] Hiện thực hóa CampaignFundService quản lý đợt vận động quyên góp
- **Mã gói / Phần việc:** `#P31` (`BE-S4-02`)
- **Người phụ trách (Assignee):** Phạm Thái Hoà (TV3)
- **Ước lượng:** 3h *(AI: ~1.5h)* | **Deadline:** **17/12/2026 (tối)**
- **Traceability:** `US-008` (`RAW-021`)
- **Layer Impact:** Service
- **Prerequisites:** `#P30`
- **Acceptance Criteria (Checklist):**
  - [ ] Tự sinh mã đợt vận động duy nhất (`fundCode`), kiểm tra tên đợt không rỗng và `endDate >= startDate`.
  - [ ] Hỗ trợ chuyển trạng thái `ACTIVE` / `CLOSED`; chỉ đợt `ACTIVE` xuất hiện trong danh mục thu quỹ.
  - [ ] Bọc thao tác ghi trong `@Transactional(rollbackFor = Exception.class)` và ghi `AuditLog`.

> Quỹ được đóng/mở thủ công. Từ ngày sau ngày kết thúc theo giờ Việt Nam, quỹ còn `ACTIVE` hiện cảnh báo “Đã qua ngày kết thúc, quỹ vẫn đang mở” trên màn hình quản lý. Quầy tiếp tục nhận đóng góp khi quỹ còn `ACTIVE`. Service từ chối thao tác thu sau khi quỹ chuyển sang `CLOSED`.

### [Sprint 4][BE] Hiện thực hóa FundContributionService, PDF Phiếu xác nhận và FundController
- **Mã gói / Phần việc:** `#P32` (`BE-S4-03`)
- **Người phụ trách (Assignee):** Phạm Thái Hoà (TV3)
- **Ước lượng:** 4h *(AI: ~2.5h)* | **Deadline:** **18/12/2026 (tối)**
- **Traceability:** `US-009` (`RAW-022..025`, Nghị định 93/2021/NĐ-CP)
- **Layer Impact:** Service / Controller
- **Prerequisites:** `#P23`, `#P31`
- **Acceptance Criteria (Checklist):**
  - [ ] Nhận số tiền đóng góp tùy tâm `>= 0` (chấp nhận `0` VNĐ), hỗ trợ `CASH` / `BANK_TRANSFER`, lưu tên người trực tiếp nộp; tuyệt đối không nhân `m²` và không chạm bảng `invoices`.
  - [ ] Sinh bản ghi `Receipt` loại `VOLUNTARY_FUND` (`invoice_id = null`) và xuất PDF **"Phiếu xác nhận ủng hộ tự nguyện"** độc lập với hóa đơn dịch vụ.
  - [ ] `FundController` (`/admin/funds/**` cho BQT/Kế toán; `/cashier/funds/**` cho cả Thủ quỹ).

### [Sprint 4][BE] Hiện thực hóa Báo cáo Quỹ tự nguyện và Chế độ công khai sảnh Public Mode
- **Mã gói / Phần việc:** `#P33` (`BE-S4-04`)
- **Người phụ trách (Assignee):** Nguyễn Xuân Sơn (TV2)
- **Ước lượng:** 4h *(AI: ~2.5h)* | **Deadline:** **19/12/2026 (tối)**
- **Traceability:** `US-010` (`RAW-026..028`, Nghị định 13/2023/NĐ-CP)
- **Layer Impact:** Service
- **Prerequisites:** `#P32`
- **Acceptance Criteria (Checklist):**
  - [ ] Lọc đóng góp theo đợt vận động, khoảng thời gian và khoảng tầng (1–30); tính chính xác 100% tổng số tiền đã thu, số căn tham gia và tỷ lệ tham gia toàn tòa nhà.
  - [ ] Khi `publicMode = true`, che/ẩn triệt để số CCCD và số điện thoại ở DTO trả về, file Excel và file PDF xuất ra (chỉ hiển thị Mã căn, Họ tên và Số tiền).
  - [ ] Xuất biểu mẫu PDF A4 có phần chữ ký BQT & Tổ dân phố và file Excel `.xlsx` đối soát.

### [Sprint 4][BE] Hiện thực hóa Báo cáo Nợ phí bắt buộc, Lịch sử thu và ReportController
- **Mã gói / Phần việc:** `#P34` (`BE-S4-05`)
- **Người phụ trách (Assignee):** Nguyễn Xuân Sơn (TV2)
- **Ước lượng:** 4h *(AI: ~2h)* | **Deadline:** **20/12/2026 (tối)**
- **Traceability:** `US-011` (`RAW-017..019`)
- **Layer Impact:** Service / Controller
- **Prerequisites:** `#P22`, `#P33`
- **Acceptance Criteria (Checklist):**
  - [ ] Truy vấn danh sách căn hộ còn nợ phí bắt buộc (`invoices.payment_status = 'UNPAID'`) theo tháng/năm và lịch sử thanh toán theo từng căn hộ; bảo đảm khoản quỹ tự nguyện không bao giờ lọt vào danh sách nợ.
  - [ ] Xuất danh sách nợ phí và tổng hợp thu chi ra Excel `.xlsx` và PDF `.pdf`.
  - [ ] `ReportController` (`/admin/reports/**`) phục vụ đầy đủ cả `US-010` và `US-011`.

### [Sprint 4][FE] Xây dựng giao diện Quản lý Đợt vận động và Thu quỹ tự nguyện (US-008/009)
- **Mã gói / Phần việc:** `#P35` (`FE-S4-01`)
- **Người phụ trách (Assignee):** Nghiêm Đức Anh (TV4)
- **Ước lượng:** 4h *(AI: ~2.5h)* | **Deadline:** **19/12/2026 (tối)**
- **Traceability:** `US-008`, `US-009`
- **Layer Impact:** View (`templates/admin/funds.html`, `fund-form.html`, `templates/cashier/fund-contribution.html`)
- **Prerequisites:** `#P31`, `#P32`
- **Acceptance Criteria (Checklist):**
  - [ ] Giao diện danh sách & form đợt vận động kiểm tra ngày kết thúc `>=` ngày bắt đầu, hỗ trợ nút Đóng/Mở quỹ.
  - [ ] Giao diện thu quỹ tìm nhanh mã căn, cho phép nhập số tiền `>= 0` (hỗ trợ `0`), chọn Tiền mặt/Chuyển khoản và có nút **Lưu & In phiếu xác nhận PDF**.

> **Contract bàn giao P35:** `GET /admin/funds` trả `campaigns`, mỗi dòng gồm `fund` và `overdue`. Hiện cảnh báo cạnh nút đóng quỹ khi `overdue = true`. Form danh mục dùng `campaignFundForm`; thao tác đóng/mở gửi `status=ACTIVE|CLOSED` tới `POST /admin/funds/{id}/status`. Quầy thu dùng `GET /cashier/funds?q=<mã căn>` với model `activeFunds`, `apartments`, `paymentMethods` và `fundContributionForm`. Gửi form đến `POST /cashier/funds/contributions` kèm CSRF. Sau khi lưu, dùng flash `receiptCode` để mở `GET /cashier/funds/receipts/{receiptCode}/pdf`.

### [Sprint 4][FE] Xây dựng giao diện Báo cáo Quỹ (Public Mode) và Báo cáo Nợ phí (US-010/011)
- **Mã gói / Phần việc:** `#P36` (`FE-S4-02`)
- **Người phụ trách (Assignee):** Nghiêm Đức Anh (TV4)
- **Ước lượng:** 4h *(AI: ~2.5h)* | **Deadline:** **21/12/2026 (chiều)**
- **Traceability:** `US-010`, `US-011`, Nghị định 13/2023/NĐ-CP
- **Layer Impact:** View (`templates/admin/fund-report.html`, `debt-report.html`, `layout.html`)
- **Prerequisites:** `#P33`, `#P34`
- **Acceptance Criteria (Checklist):**
  - [ ] Mở liên kết **Báo cáo** (và điều hướng Quỹ tự nguyện) trên [layout.html](../../../src/main/resources/templates/fragments/layout.html).
  - [ ] Trang báo cáo quỹ có bộ lọc đợt/ngày/tầng, thẻ tổng hợp và checkbox **Chế độ công khai sảnh (Public Mode)** đồng bộ cho cả bảng HTML và nút Xuất Excel/PDF.
  - [ ] Trang báo cáo nợ phí hiển thị danh sách nợ theo tháng, lịch sử nộp theo mã căn và nút Xuất Excel/PDF.

### [Sprint 4][QA] Viết test Bất biến Quỹ tự nguyện (0 VNĐ) và che dữ liệu Public Mode (NĐ 13/2023)
- **Mã gói / Phần việc:** `#P37` (`QA-S4-01`)
- **Người phụ trách (Assignee):** Nguyễn Hợp Huy (TV5)
- **Ước lượng:** 4h *(AI: ~2h)* | **Deadline:** **21/12/2026 (tối)**
- **Traceability:** `US-008`, `US-009`, `US-010`, `US-011`, Nghị định 93/2021, Nghị định 13/2023
- **Layer Impact:** Test (Service)
- **Prerequisites:** `#P32`, `#P33`, `#P34`
- **Acceptance Criteria (Checklist):**
  - [ ] `FundContributionServiceTest` chứng minh nhập `0` VNĐ thành công, không tính theo `m²`, và căn hộ đó không xuất hiện trong báo cáo nợ `US-011`.
  - [ ] `FinancialReportServiceTest` chứng minh khi bật `publicMode = true`, dữ liệu trả về, file Excel (`.xlsx`) và text PDF trích xuất không chứa CCCD/SĐT thô của cư dân.

### [Sprint 4][QA] Viết Controller Test Chặng 3, chạy Quality Gate cuối và xuất Final Test Report
- **Mã gói / Phần việc:** `#P38` (`QA-S4-02`)
- **Người phụ trách (Assignee):** Nguyễn Hợp Huy (TV5)
- **Ước lượng:** 4h *(AI: ~3h)* | **Deadline:** **22/12/2026 (tối)** *(Code Freeze `v1.0`)*
- **Traceability:** `US-001` → `US-011`, `US-SEC-01`, `US-SEC-02`, `NFR-02`
- **Layer Impact:** Test (MockMvc / Quality Gate) / QA Report
- **Prerequisites:** `#P35`, `#P36`, `#P37`
- **Acceptance Criteria (Checklist):**
  - [ ] Viết `FundControllerTest` và `ReportControllerTest` (MockMvc).
  - [ ] Chạy `.\mvnw.cmd --batch-mode --no-transfer-progress clean verify -Psprint1-quality` trên toàn bộ mã nguồn `v1.0` đạt **BUILD SUCCESS**, JaCoCo Service + Controller `>= 85%`.
  - [ ] Chạy lại toàn bộ test PostgreSQL (`Sprint1PostgresTest`, `PaymentConcurrencyPostgresTest`) và nộp `docs/sprints/sprint-2-3-4/FINAL_TEST_REPORT.md`.

### [Sprint 4][BA] Chạy UAT tổng thể v1.0 trên PostgreSQL thật và lập Final UAT Report
- **Mã gói / Phần việc:** `#P39` (`BA-S4-01`)
- **Người phụ trách (Assignee):** Phạm Nam Khánh (TV1)
- **Ước lượng:** 4h *(AI: ~3.5h)* | **Deadline:** **23/12/2026 (chiều)**
- **Traceability:** `US-001` → `US-011`, `US-SEC-01`, `US-SEC-02`
- **Layer Impact:** Docs / Final UAT
- **Prerequisites:** `#P35`, `#P36`, `#P38`
- **Acceptance Criteria (Checklist):**
  - [ ] Thực thi UAT đầu–cuối cả 4 luồng cốt lõi trên trình duyệt kết nối PostgreSQL thật (bao gồm kiểm tra phiếu xác nhận quỹ tự nguyện PDF và xuất Public Mode che CCCD/SĐT).
  - [ ] Xác nhận 0 lỗi Blocker/Critical còn mở và lập `docs/sprints/sprint-2-3-4/FINAL_UAT_REPORT.md`.

### [Sprint 4][PM] Hoàn thiện tài liệu HDSD, dọn Kanban và chuẩn bị Demo bảo vệ
- **Mã gói / Phần việc:** `#P40` (`PM-S4-01`)
- **Người phụ trách (Assignee):** Phạm Nam Khánh (TV1)
- **Ước lượng:** 4h *(AI: ~2.5h)* | **Deadline:** **24/12/2026 (chiều)**
- **Traceability:** `PRJ-BLUEMOON-2026`, WBS `5.3`, `5.4`
- **Layer Impact:** Docs / Project Governance
- **Prerequisites:** `#P39`
- **Acceptance Criteria (Checklist):**
  - [ ] Cập nhật hướng dẫn cài đặt/sử dụng hoàn chỉnh `v1.0` cho giảng viên và người dùng cuối.
  - [ ] Đóng toàn bộ GitHub Issues đã hoàn thành trên bảng Kanban; chuẩn bị kịch bản Demo 4 luồng và biên bản Retrospective cuối kỳ.

### [Sprint 4][Review] Review chéo giai đoạn cuối và nghiệm thu nội bộ toàn dự án v1.0
- **Mã gói / Phần việc:** `#P41a` (`PM-S4-02` — Sơn) & `#P41b` (`SEC-234-01` — Hoà)
  - *Tách thành 2 phần việc độc lập (1 người phụ trách/việc) theo quy tắc `bluemoon-sprint-task`:*

#### [Sprint 4][PM] Kiểm tra bằng chứng, review PR của Hoà và xác nhận nghiệm thu nội bộ v1.0 (`#P41a`)
- **Mã gói / Phần việc:** `#P41a` (`PM-S4-02`)
- **Người phụ trách (Assignee):** Nguyễn Xuân Sơn (TV2)
- **Ước lượng:** 4h *(AI: ~3h)* | **Deadline:** **23/12/2026 (tối)**
- **Traceability:** `PM-03`, `US-001` → `US-011`, `US-SEC-01`, `US-SEC-02`
- **Layer Impact:** Code Review / Acceptance
- **Prerequisites:** `#P38`, `#P39`
- **Acceptance Criteria (Checklist):**
  - [ ] Review toàn bộ PR do Hoà phụ trách trong 3 chặng (không tự duyệt PR của mình).
  - [ ] Đối chiếu kết quả `FINAL_TEST_REPORT.md`, `FINAL_UAT_REPORT.md`, bằng chứng PostgreSQL và JaCoCo `>= 85%` để ký xác nhận nghiệm thu nội bộ `v1.0`.

#### [Sprint 4][SEC] Review chéo kiến trúc Pure Web, bảo mật RBAC và PR toàn đội Chặng 1–2–3 (`#P41b`)
- **Mã gói / Phần việc:** `#P41b` (`SEC-234-01`)
- **Người phụ trách (Assignee):** Phạm Thái Hoà (TV3)
- **Ước lượng:** 4h *(AI: ~3h)* | **Deadline:** **22/12/2026 (tối)**
- **Traceability:** `SEC-04`, `NFR-02`, Pure Web Invariant
- **Layer Impact:** Code Review / Architecture & Security Gatekeeping
- **Prerequisites:** `#P36`, `#P37`
- **Acceptance Criteria (Checklist):**
  - [ ] Review toàn bộ PR của Sơn, Đức Anh và Huy trong 3 chặng.
  - [ ] Xác nhận 100% Controller không chứa SQL/tính tiền, mọi thao tác ghi tài chính/cư dân nằm trong `@Transactional(rollbackFor = Exception.class)`, và `SecurityConfig` phân quyền đúng cho 4 vai trò.

---

## BẢNG TỔNG HỢP KHỐI LƯỢNG THEO THÀNH VIÊN VÀ CHẶNG

*(Ước lượng kỹ thuật theo từng phần việc 2–4 giờ; cột tổng kèm dự kiến thực tế khi có AI hỗ trợ cho mốc kết thúc **24/12/2026**. Cần xác nhận lại quỹ thời gian học/thi thực tế của từng thành viên.)*

| Thành viên | Chặng 0 (08–11/12) | Chặng 1 + Fix UAT S1 (11–17/12) | Chặng 2 (14–18/12: `v0.3`) | Chặng 3 (17–24/12: `v1.0`) | Tổng gốc → AI | Số phần việc |
|---|:---:|:---:|:---:|:---:|:---:|:---:|
| **TV1: Khánh** | 11h *(3 việc)* | 3h *(1 việc)* | 4h *(1 việc)* | 8h *(2 việc)* | **26h → ~18–20h** | **7** |
| **TV2: Sơn** | 9h *(3 việc, `#P04` xong)* | 12h *(4 việc)* | 8h *(2 việc)* | 12h *(3 việc)* | **41h → ~23–26h** | **12** |
| **TV3: Hoà** | 3h *(1 việc)* | 5h *(2 việc)* | 10h *(3 việc)* | 14h *(4 việc)* | **32h → ~18–21h** | **10** |
| **TV4: Đức Anh** | 2h *(1 việc, `#P05` xong)* | 11h *(3 việc)* | 12h *(3 việc)* | 8h *(2 việc)* | **33h → ~17.5–21h** | **9** |
| **TV5: Huy** | 6h *(2 việc)* | 4h *(1 việc)* | 8h *(2 việc)* | 8h *(2 việc)* | **26h → ~16–18h** | **7** |
| **TỔNG CỘNG** | **31h** *(10 việc)* | **35h** *(11 việc)* | **42h** *(11 việc)* | **50h** *(13 việc)* | **158h → ~94–106h** | **45** |
