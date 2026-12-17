# KẾ HOẠCH VÀ BỘ KỊCH BẢN KIỂM THỬ CHẤP NHẬN NGƯỜI DÙNG (UAT) — SPRINT 2 (CHẶNG 1)
## Dự án: BlueMoon BFMS — Phần mềm Quản lý Chung cư BlueMoon
### Học phần: Nhập môn Công nghệ Phần mềm (IT3180) — Nhóm 13, SoICT / HUST

- **Mã phần việc:** `#P18` (`BA-S2-01` / GitHub Issue `#103`)
- **Người biên soạn:** Phạm Nam Khánh (TV1 — Điều phối Sprint / BA & UAT)
- **Người phê duyệt PR (Review chéo):** Nguyễn Xuân Sơn (TV2) hoặc Phạm Thái Hoà (TV3)
- **Ngày biên soạn:** `17/12/2026`
- **Trạng thái tài liệu:** **Đã hoàn tất thực thi ngày 17/12/2026** (`14/16 Pass`, `11/11 P0/P1 Pass`, `2/16 Fail/Partial` ở `UAT-S2-03` và `UAT-S2-NFR-02`). Chi tiết kết quả, bằng chứng `.xlsx`/`.pdf`/PostgreSQL, Bug Log và khung nghiệm thu chốt mốc `v0.2.0` được tổng hợp tại [UAT_REPORT_SPRINT_2.md](UAT_REPORT_SPRINT_2.md).
- **Tài liệu quy chiếu chuẩn:**
  - [Quy chuẩn hiện hành](../../PROJECT_CONVENTIONS.md)
  - [Chi tiết User Stories & Acceptance Criteria](../../01_requirements_and_planning/05_chi_tiet_us_va_acceptance_criteria.md)
  - [Client's Wish List & NFR](../../01_requirements_and_planning/06_client_wishlist_as_is_to_be_nfr.md)
  - [Ma trận truy vết](../../01_requirements_and_planning/07_traceability_matrix_va_quan_ly_rui_ro.md)
  - [Quy ước dữ liệu & hướng dẫn CSDL](../../../database/README.md)

---

## TỔNG QUAN QUY TRÌNH UAT 6 BƯỚC ÁP DỤNG CHO CHẶNG 1 (SPRINT 2)

Tài liệu này tuân thủ quy trình kiểm thử chấp nhận người dùng 6 bước tiêu chuẩn (SoICT / IT3180), bao phủ toàn bộ phân hệ **Nhân khẩu, Biến động cư trú & Xuất báo cáo hành chính** (`v0.2.0`):

| Bước | Tên bước trong quy trình chuẩn | Nội dung thực hiện trong `#P18` | Hồ sơ lưu trữ |
|:---:|---|---|---|
| **1** | **Xác định tiêu chí chấp nhận** *(Define acceptance criteria)* | Chốt AC chức năng (`US-002`, `US-003`, `US-004` / `RAW-003..010`), tiêu chí phi chức năng (`NFR-01..04`) và ngưỡng đạt Chặng 1 (`v0.2.0`). | Mục 1 tài liệu này |
| **2** | **Lập kế hoạch kiểm thử chấp nhận** *(Plan acceptance testing)* | Xác định nhân sự, lịch trình, môi trường PostgreSQL 17 sạch (`14` bảng), mức bao phủ, thứ tự ưu tiên `P0 → P2` và phương án giảm thiểu rủi ro. | Mục 2 tài liệu này |
| **3** | **Xây dựng các ca kiểm thử chấp nhận** *(Derive acceptance tests)* | Thiết kế **16 kịch bản** (`13` chức năng `UAT-S2-01..13` + `3` phi chức năng `UAT-S2-NFR-01..03`) kết hợp Hộp đen và Kịch bản nghiệp vụ thực tế. | Mục 3 & Mục 4 tài liệu này |
| **4** | **Thực thi kiểm thử chấp nhận** *(Run acceptance tests)* | Chạy trực tiếp 16 kịch bản trên Chrome + PostgreSQL 17 thật, mở kiểm tra tệp `.xlsx`/`.pdf` xuất thực tế và truy vấn đối soát DB. | [UAT_REPORT_SPRINT_2.md](UAT_REPORT_SPRINT_2.md) |
| **5** | **Thương lượng kết quả kiểm thử** *(Negotiate test results)* | Ghi nhận lỗi theo thang `Blocker / Critical / Major / Minor`, tách biệt lỗi mới Sprint 2 với lỗi nền đã mở issue (`#P42`–`#P44`). | [UAT_REPORT_SPRINT_2.md](UAT_REPORT_SPRINT_2.md) |
| **6** | **Chấp nhận hoặc từ chối hệ thống** *(Accept or reject system)* | Đề xuất quyết định nghiệm thu (*Chấp nhận chính thức / Chấp nhận có điều kiện / Từ chối*) gửi Trưởng nhóm kiểm tra để chốt mốc `v0.2.0`. | [UAT_REPORT_SPRINT_2.md](UAT_REPORT_SPRINT_2.md) |

---

## 1. BƯỚC 1: XÁC ĐỊNH TIÊU CHÍ CHẤP NHẬN (DEFINE ACCEPTANCE CRITERIA)

### 1.1. Phạm vi yêu cầu & tiêu chí chức năng Sprint 2 (Chặng 1)
Tiêu chí chấp nhận được trích xuất từ [05_chi_tiet_us_va_acceptance_criteria.md](../../01_requirements_and_planning/05_chi_tiet_us_va_acceptance_criteria.md) và [PROJECT_CONVENTIONS.md](../../PROJECT_CONVENTIONS.md):

| Mã US / NFR | Truy vết gốc | Tiêu chí chấp nhận cốt lõi cần xác minh qua UAT |
|---|---|---|
| **`US-002`** *(AC 1–4)* | `RAW-003`, `RAW-004`, `RAW-005`, `RAW-007`, `RAW-008` | 1. Có màn hình & nút **Thêm nhân khẩu** (`/admin/residents/new`) với các trường: Căn hộ (chỉ hộ `ACTIVE`), Họ tên, Ngày sinh, Giới tính, CCCD (`12` chữ số, tùy chọn đối với trẻ em), Ngày cấp/Nơi cấp CCCD, SĐT (`10` chữ số), Email, Mối quan hệ, Trạng thái cư trú, Ghi chú.<br>2. **Chặn trùng CCCD toàn cục (Global Validation):** nếu CCCD đã gắn với nhân khẩu ở căn hộ khác (hoặc cùng hộ), hệ thống hiển thị cảnh báo lỗi rõ căn hộ xung đột và chặn lưu.<br>3. Trường **Mối quan hệ với chủ hộ** khóa cứng bằng dropdown (`SPOUSE`, `CHILD`, `PARENT`, `TENANT`, `OTHER`; không cho chọn `HEAD` khi thêm mới, không cho đổi trực tiếp quan hệ Chủ hộ).<br>4. Tải lên tệp đính kèm (ảnh JPG/PNG/WEBP hoặc PDF, `<= 5 MB`) vào hồ sơ nhân khẩu, kiểm tra chữ ký nhị phân (magic bytes), hỗ trợ **Xem trước** (`/preview`) và **Tải về** (`/download`).<br>5. Hỗ trợ tính/phân loại độ tuổi (`RAW-007`). |
| **`US-003`** *(AC 1–3)* | `RAW-006`, Luật Cư trú 2020 | 1. Chọn trạng thái cư trú trong 3 giá trị: `Thường trú` (mặc định khi thêm mới), `Tạm trú`, `Tạm vắng`.<br>2. Khi chọn `Tạm trú` hoặc `Tạm vắng`, giao diện tự động hiện và bật bắt buộc 2 trường `Thời hạn từ ngày` (`startDate`) và `Thời hạn đến ngày` (`endDate`), đồng thời chặn lưu nếu thiếu ngày hoặc `endDate < startDate`; khi chuyển về `Thường trú` tự động xóa rỗng (`NULL`) hai mốc ngày.<br>3. Lưu vết lịch sử thao tác/thay đổi trạng thái vào bảng `audit_logs` kèm `actor_id` và thời điểm thao tác. |
| **`US-004`** *(AC 1–3)* | `RAW-009`, `RAW-010` | 1. Màn hình danh sách hỗ trợ lọc theo **Khoảng tầng** (`minFloor`–`maxFloor`), **Mã căn hộ**, **Trạng thái cư trú** và tìm nhanh theo **Từ khóa** (tên, CCCD, mã căn), có nút **Xóa bộ lọc**.<br>2. Nhấn **Xuất Excel** tải về tệp `.xlsx` mang đúng bộ lọc đang chọn, sắp xếp đúng thứ tự 6 cột: `Mã căn`, `Họ tên`, `Ngày sinh`, `CCCD`, `Quan hệ`, `Trạng thái`, tiếng Việt UTF-8 đầy đủ dấu.<br>3. Nhấn **Xuất PDF** kết xuất tệp `.pdf` (khổ A4 ngang, có Quốc hiệu tiêu ngữ, tiêu đề `DANH SÁCH NHÂN KHẨU`, tóm tắt bộ lọc, bảng dữ liệu và ô chữ ký), tiếng Việt không lỗi font (`NotoSans-Regular.ttf`), hoàn thành `< 3 giây`. |
| **`NFR-01` – `NFR-04`** | Phi chức năng | - `NFR-01`: Tải trang, lọc/tìm kiếm, xuất `.xlsx` và xuất `.pdf` `<= 3 giây`.<br>- `NFR-02`: RBAC `/admin/residents/**` chỉ cho `ROLE_ADMIN` và `ROLE_ACCOUNTANT`; chặn `ROLE_CASHIER` (`403`) và người chưa đăng nhập (`/login`); form `POST` có `_csrf`; tệp lưu tên UUID tránh path traversal.<br>- `NFR-03`: Ghi đủ `audit_logs` cho `CREATE_RESIDENT`, `UPDATE_RESIDENT`, `UPLOAD_RESIDENT_DOCUMENT` / `CHANGE_RESIDENCE_STATUS`; bảng `resident_documents` lưu metadata nhất quán.<br>- `NFR-04`: Tiếng Việt rõ ràng, responsive Desktop/Tablet, không stack trace/lỗi `500`. |

### 1.2. Ngưỡng chấp nhận Chặng 1 (Exit Criteria cho `v0.2.0`)
Chặng 1 chỉ đủ điều kiện **Chấp nhận** để chốt mốc `v0.2.0` khi:
1. **0 lỗi Blocker** và **0 lỗi Critical** còn mở sau kiểm thử.
2. **100% kịch bản `P0` và `P1`** đạt (`Pass`) trên Chrome + PostgreSQL 17 thật.
3. Đã tải về và kiểm tra thực tế cả file **`.xlsx`** lẫn **`.pdf`** (đúng cột, đúng dữ liệu lọc, không vỡ chữ tiếng Việt).
4. Các phát hiện thuộc giao diện nền hoặc nâng cấp phụ (nếu có) được lập Bug Log đầy đủ để điều phối sang backlog sửa lỗi.

---

## 2. BƯỚC 2: LẬP KẾ HOẠCH KIỂM THỬ CHẤP NHẬN (PLAN ACCEPTANCE TESTING)

### 2.1. Nguồn lực, vai trò & điều kiện tiên quyết
- **Điều kiện tiên quyết đã hoàn tất trên `main`:** `#P15` (BE Nhân khẩu & Cư trú), `#P16` (BE Báo cáo Excel/PDF), `#P17` (FE Nhân khẩu & Báo cáo), `#P14` (QA Sprint 2).
- **Người biên soạn & chạy UAT:** Phạm Nam Khánh (TV1 — đóng vai Admin / Kế toán BQT và kiểm tra RBAC Thủ quỹ).
- **Nhóm hỗ trợ kỹ thuật & xử lý lỗi:** Nguyễn Xuân Sơn (TV2 — BE/DB), Phạm Thái Hoà (TV3 — BE/Security), Nghiêm Đức Anh (TV4 — FE), Nguyễn Hợp Huy (TV5 — QA).
- **Người xác nhận nghiệm thu nội bộ:** Nguyễn Xuân Sơn (TV2).

### 2.2. Môi trường kiểm thử UAT mô phỏng sát thực tế
- **Mã nguồn:** Nhánh `docs/p18-uat-sprint-2` tách trực tiếp từ `main` (`c573794`).
- **Ứng dụng:** Java `25` LTS, Spring Boot `3.5.16`, chạy tại `http://127.0.0.1:8080`, `JPA_DDL_AUTO=validate`.
- **Cơ sở dữ liệu:** PostgreSQL `17.12` (Docker container `bluemoon-postgres`), nạp mới sạch 14 bảng từ [schema.sql](../../../database/schema.sql), [permissions.sql](../../../database/permissions.sql) và [seed_data.sql](../../../database/seed_data.sql), ứng dụng kết nối qua role `bluemoon_app`.
- **Tệp đính kèm thử nghiệm (nằm ngoài repo tại `PM/uat-fixtures/`):**
  - `valid-cccd-front.png` (PNG hợp lệ, `< 1 KB`)
  - `valid-contract.pdf` (PDF hợp lệ, `< 1 KB`)
  - `oversize-photo.jpg` (JPEG `~5.3 MB`, vượt ngưỡng `5 MB`)
  - `invalid-note.txt` (Tệp văn bản thuần `.txt`)
  - `fake-image.jpg` (Văn bản thuần đổi đuôi `.jpg` để kiểm thử kiểm tra magic bytes)

### 2.3. Thứ tự ưu tiên & giảm thiểu rủi ro
- **Thứ tự thực thi:** `P0` (`UAT-S2-01`, `05`) → `P1` (`UAT-S2-02`, `04`, `06`–`12`) → `P2` (`UAT-S2-03`, `13`, `UAT-S2-NFR-01`–`03`).
- **Giảm thiểu rủi ro:**
  - Chạy trên CSDL vừa reset sạch để tránh dữ liệu thừa từ Sprint 1 làm sai lệch số đếm `6` nhân khẩu gốc.
  - Dọn sạch thư mục `./uploads/resident-documents/` trước phiên test để đối chiếu chính xác số tệp UUID sinh ra.
  - Chỉ sử dụng dữ liệu giả mang hậu tố `Mẫu` / `UAT`; không dùng thông tin cư dân thật.

---

## 3. BƯỚC 3: DỮ LIỆU MẪU GỐC & MA TRẬN TRUY VẾT

### 3.1. Bộ 6 nhân khẩu mẫu ban đầu (`seed_data.sql`)
- **Hộ `P.601` (`HK-BM-00601`):** `Trần Lan Mẫu` (CCCD `000000000002`, `Chủ hộ`, `Thường trú`), `Bé Mẫu Không CCCD` (`NULL`, `Con`, `Thường trú`, sinh `05/11/2016`).
- **Hộ `P.602` (`HK-BM-00602`):** `Lê Bình Mẫu` (CCCD `000000000003`, `Chủ hộ`, `Thường trú`), `Phạm Đạt Mẫu` (CCCD `000000000004`, `Người thuê`, `Tạm trú` `01/10/2026` → `30/09/2027`).
- **Hộ `P.1204` (`HK-BM-01204`):** `Hoàng Cường Mẫu` (CCCD `000000000005`, `Chủ hộ`, `Thường trú`), `Hoàng Đức Mẫu` (CCCD `000000000006`, `Con`, `Tạm vắng` `01/10/2026` → `31/03/2027`).
- **Căn hộ trống chưa có hộ `ACTIVE` (dùng cho test âm):** `K.101`, `TM.201`, `P.701`, `PH.3001`.

### 3.2. Ma trận truy vết nhanh (16 kịch bản)

| Nhóm | Mã kịch bản | Truy vết | Ưu tiên | Route / Tính năng kiểm thử |
|---|---|---|:---:|---|
| **Nhóm A: RBAC** | `UAT-S2-01` | `US-SEC-01/02`, `NFR-02` | `P0` | `/admin/residents`, `/new`, `/export/excel`, `/export/pdf` |
| **Nhóm B: Danh sách & Lọc** | `UAT-S2-02` → `03` | `US-004` AC 1 | `P1`/`P2` | Bộ lọc khoảng tầng, mã căn, trạng thái, từ khóa, xóa lọc |
| **Nhóm C: Nhân khẩu & CCCD** | `UAT-S2-04` → `07` | `US-002` AC 1–3, `RAW-003..005` | `P0`/`P1` | Tạo/sửa nhân khẩu, khóa dropdown quan hệ, chặn trùng CCCD toàn cục |
| **Nhóm D: Biến động cư trú** | `UAT-S2-08` → `09` | `US-003` AC 1–3, `RAW-006` | `P1` | Ẩn/hiện ngày, bắt buộc khoảng ngày `Tạm trú`/`Tạm vắng`, audit log |
| **Nhóm E: Đính kèm hồ sơ** | `UAT-S2-10` → `11` | `US-002` AC 4, `RAW-008` | `P1` | Upload PNG/PDF `<= 5 MB`, Preview, Download, chặn `> 5 MB` & giả mạo |
| **Nhóm F: Xuất Excel & PDF** | `UAT-S2-12` → `13` | `US-004` AC 2–3, `RAW-009..010` | `P1`/`P2` | Mở kiểm tra `.xlsx` 6 cột và `.pdf` A4 ngang tiếng Việt |
| **Nhóm G: Phi chức năng** | `UAT-S2-NFR-01` → `03` | `NFR-01..04`, `RAW-007` | `P2` | Hiệu năng `<= 3s`, Responsive, Console/CSRF, đối soát PostgreSQL |

---

## 4. CHI TIẾT 16 KỊCH BẢN KIỂM THỬ CHẤP NHẬN SPRINT 2

### Nhóm A — Phân quyền & Truy cập (`UAT-S2-01`)

| Mã | Mục tiêu & Truy vết | Thao tác kiểm thử (Hộp đen / Scenario) | Kết quả kỳ vọng |
|:---:|---|---|---|
| **`UAT-S2-01`** | Xác minh RBAC cho `/admin/residents/**`<br>*(`P0` · `US-SEC-01/02`, `NFR-02`)* | 1. Truy cập `/admin/residents` khi chưa đăng nhập.<br>2. Đăng nhập `thuquy` / `Password@123`, truy cập `/admin/residents`, `/admin/residents/new`, `/admin/residents/export/excel`, `/admin/residents/export/pdf`.<br>3. Đăng nhập `ketoan` và `admin`, mở mục **Quản lý nhân khẩu** trên sidebar. | 1. Chưa đăng nhập chuyển hướng về `/login`.<br>2. `thuquy` bị chặn HTTP `403` trên cả 4 route.<br>3. `ketoan` và `admin` truy cập HTTP `200`, thấy đủ bảng danh sách. |

### Nhóm B — Danh sách, Bộ lọc & Tìm kiếm (`UAT-S2-02` → `03`)

| Mã | Mục tiêu & Truy vết | Thao tác kiểm thử | Kết quả kỳ vọng |
|:---:|---|---|---|
| **`UAT-S2-02`** | Lọc đa tiêu chí & Xóa bộ lọc<br>*(`P1` · `US-004` AC 1)* | 1. Mở `/admin/residents` (không lọc).<br>2. Lọc `Tầng từ = 6`, `Tầng đến = 6`.<br>3. Lọc `Mã căn hộ = P.1204`.<br>4. Lọc `Trạng thái cư trú = Tạm trú`, rồi đổi sang `Tạm vắng`.<br>5. Tìm theo `keyword`: nhập `Trần Lan`, nhập `000000000004`, nhập `601`.<br>6. Bấm **Xóa bộ lọc**. | 1. Hiện đủ `6` nhân khẩu mẫu (`Tổng nhân khẩu = 6`).<br>2. Tầng 6 hiện `4` người (`P.601`, `P.602`).<br>3. `P.1204` hiện `2` người (`Hoàng Cường Mẫu`, `Hoàng Đức Mẫu`).<br>4. `Tạm trú` ra `Phạm Đạt Mẫu`; `Tạm vắng` ra `Hoàng Đức Mẫu`.<br>5. Từ khóa khớp đúng tên, CCCD, mã căn.<br>6. Xóa bộ lọc trả về toàn bộ danh sách. |
| **`UAT-S2-03`** | Chặn biên bộ lọc tầng không hợp lệ<br>*(`P2` · `US-004` AC 1)* | Nhập `Tầng từ = 12`, `Tầng đến = 6` rồi bấm **Lọc danh sách**. | Chặn lọc, hiển thị thông báo lỗi tiếng Việt (*"Tầng bắt đầu không được lớn hơn tầng kết thúc."*), không phát sinh HTTP `500`. |

### Nhóm C — Quản lý Nhân khẩu & Chặn trùng CCCD Toàn cục (`UAT-S2-04` → `07`)

| Mã | Mục tiêu & Truy vết | Thao tác kiểm thử | Kết quả kỳ vọng |
|:---:|---|---|---|
| **`UAT-S2-04`** | Thêm nhân khẩu hợp lệ & khóa dropdown quan hệ<br>*(`P1` · `US-002` AC 1, 3)* | 1. Mở `/admin/residents/new`, kiểm tra danh sách dropdown **Mối quan hệ với chủ hộ**.<br>2. Tạo mới tại `P.601`: `Nguyễn Minh UAT`, CCCD `000000000901`, ngày sinh `1992-08-15`, giới tính `Nam`, SĐT `0912345901`, email `minh.uat@example.test`, quan hệ `Vợ/Chồng`, trạng thái `Thường trú`.<br>3. Tạo mới trẻ em tại `P.601`: `Bé An UAT`, bỏ trống CCCD, ngày sinh `2020-05-10`, quan hệ `Con đẻ/nuôi`, `Thường trú`. | 1. Chỉ cho chọn từ danh mục chuẩn (`SPOUSE`, `CHILD`, `PARENT`, `TENANT`, `OTHER`); mục `Chủ hộ` (`HEAD`) bị vô hiệu hóa (`disabled`), không gõ tự do.<br>2. Lưu thành công cả 2 hồ sơ, redirect `/admin/residents` kèm flash `"Đã thêm nhân khẩu."`. |
| **`UAT-S2-05`** | **Chặn trùng CCCD toàn cục**<br>*(`P0` · `US-002` AC 2)* | 1. Mở `/admin/residents/new`, chọn căn hộ `P.602`, nhập họ tên `Người Trùng CCCD UAT`, nhập CCCD `000000000002` (đang thuộc `Trần Lan Mẫu` tại `P.601`), bấm **Thêm nhân khẩu**.<br>2. Thử tương tự nhưng chọn chính căn hộ `P.601`. | 1. Chặn lưu, hiển thị cảnh báo đỏ nêu rõ số CCCD `000000000002` đã đăng ký cư trú tại căn hộ `P.601`.<br>2. Chặn lưu khi trùng trong cùng hộ `P.601`. Không ghi dữ liệu vào DB. |
| **`UAT-S2-06`** | Chặn căn hộ chưa có hộ `ACTIVE` & sai định dạng<br>*(`P1` · `US-002` AC 1)* | 1. Chọn căn trống `P.701` (chưa có hộ `ACTIVE`), nhập dữ liệu hợp lệ `Nguyễn Trống UAT`, bấm lưu.<br>2. Chọn `P.601`, nhập sai định dạng: CCCD `12345`, SĐT `0912`, bỏ trống Họ tên. | 1. Chặn lưu với thông báo tiếng Việt (*"Căn hộ chưa có hộ gia đình hoạt động. Vui lòng gán chủ hộ trước."*).<br>2. Trình duyệt / server chặn lưu các trường sai định dạng. |
| **`UAT-S2-07`** | Sửa hồ sơ nhân khẩu & bảo vệ bất biến Chủ hộ<br>*(`P1` · `US-002` AC 1, 3)* | 1. Mở trang **Sửa** của `Nguyễn Minh UAT`: kiểm tra ô **Căn hộ**, cập nhật `Ngày cấp CCCD = 2022-04-10`, `Nơi cấp = Cục CSQLHC về TTXH`, `Ghi chú = Hồ sơ UAT đã kiểm tra`, bấm **Lưu thay đổi**.<br>2. Mở trang **Sửa** của chủ hộ `Trần Lan Mẫu` (`P.601`): thử xóa trống SĐT hoặc đổi quan hệ sang `Vợ/Chồng`. | 1. Ô **Căn hộ** ở trạng thái chỉ đọc (`readonly`), dữ liệu cập nhật lưu thành công kèm flash `"Đã cập nhật nhân khẩu."`.<br>2. Chủ hộ bị chặn nếu thiếu CCCD/SĐT hoặc đổi sang quan hệ khác `Chủ hộ`. |

### Nhóm D — Trạng thái & Biến động Cư trú (`UAT-S2-08` → `09`)

| Mã | Mục tiêu & Truy vết | Thao tác kiểm thử | Kết quả kỳ vọng |
|:---:|---|---|---|
| **`UAT-S2-08`** | Ẩn/hiện & bắt buộc khoảng ngày `Tạm trú`/`Tạm vắng`<br>*(`P1` · `US-003` AC 1–2)* | 1. Trên `/admin/residents/new`, kiểm tra trạng thái mặc định và vùng ngày.<br>2. Đổi sang `Tạm trú` rồi `Tạm vắng`.<br>3. Thử lưu khi để trống ngày hoặc nhập `Từ ngày = 2026-12-20`, `Đến ngày = 2026-12-10` (`endDate < startDate`). | 1. Mặc định là `Thường trú`, hai ô ngày bị ẩn và vô hiệu hóa.<br>2. Chọn `Tạm trú`/`Tạm vắng` lập tức hiện hai ô ngày và bật `required`.<br>3. Chặn submit khi thiếu ngày hoặc `endDate < startDate`. |
| **`UAT-S2-09`** | Chuyển trạng thái, hoàn nguyên `Thường trú` & Audit Log<br>*(`P1` · `US-003` AC 1–3)* | 1. Chuyển `Nguyễn Minh UAT` sang `Tạm vắng` (`2026-12-18` → `2027-01-18`), bấm **Lưu thay đổi**.<br>2. Chuyển ngược về `Thường trú`, bấm **Lưu thay đổi**.<br>3. Kiểm tra bảng `residents` và `audit_logs` trên PostgreSQL *(đồng thời kiểm tra có nút/form UI gọi `POST /admin/residents/{id}/status` hay chỉ đi qua form sửa chính)*. | 1. DB lưu đúng `TAM_VANG` kèm `start_date = 2026-12-18`, `end_date = 2027-01-18`.<br>2. Chuyển về `THUONG_TRU` xóa sạch `start_date = NULL`, `end_date = NULL`.<br>3. Ghi nhận `audit_logs` đúng người thao tác (`actor_id`) và thời điểm; ghi chú nếu thiếu luồng UI riêng cho `CHANGE_RESIDENCE_STATUS`. |

### Nhóm E — Đính kèm Giấy tờ Hồ sơ (`UAT-S2-10` → `11`)

| Mã | Mục tiêu & Truy vết | Thao tác kiểm thử | Kết quả kỳ vọng |
|:---:|---|---|---|
| **`UAT-S2-10`** | Upload ảnh/PDF hợp lệ, Xem trước & Tải về<br>*(`P1` · `US-002` AC 4)* | 1. Trên trang sửa `Nguyễn Minh UAT`, chọn `CCCD mặt trước` + tệp `valid-cccd-front.png`, bấm **Tải tệp lên**.<br>2. Chọn `Hợp đồng thuê nhà` + tệp `valid-contract.pdf`, bấm **Tải tệp lên**.<br>3. Bấm **Xem trước** và **Tải về** trên bảng tệp đính kèm.<br>4. Kiểm tra thư mục `./uploads/resident-documents/` và bảng `resident_documents`. | 1–2. Flash `"Đã tải giấy tờ lên hồ sơ."`, bảng hiển thị đủ tên file, loại giấy tờ, ngày tải, dung lượng.<br>3. **Xem trước** mở tab mới (`Content-Disposition: inline`), **Tải về** tải đúng tên tệp gốc (`attachment`).<br>4. Tệp trên đĩa lưu tên UUID ngẫu nhiên bên ngoài `src/`, metadata khớp DB. |
| **`UAT-S2-11`** | Chặn vượt `5 MB`, sai định dạng & giả mạo magic bytes<br>*(`P1` · `US-002` AC 4)* | 1. Chọn tệp `oversize-photo.jpg` (`~5.3 MB`).<br>2. Chọn tệp `invalid-note.txt`.<br>3. Chọn tệp `fake-image.jpg` (text thuần đổi đuôi `.jpg`) rồi bấm **Tải tệp lên**. | 1–2. Chặn ngay tại form (JS validation báo lỗi vượt `5 MB` / sai định dạng).<br>3. Form gửi lên server và bị `ResidentDocumentService` từ chối qua magic bytes với flash lỗi (*"Nội dung tệp không khớp với định dạng ảnh/PDF cho phép."*), không lưu tệp rác trên đĩa/DB. |

### Nhóm F — Xuất Báo cáo Excel `.xlsx` & PDF `.pdf` (`UAT-S2-12` → `13`)

| Mã | Mục tiêu & Truy vết | Thao tác kiểm thử | Kết quả kỳ vọng |
|:---:|---|---|---|
| **`UAT-S2-12`** | Xuất & mở kiểm tra thực tế tệp Excel `.xlsx`<br>*(`P1` · `US-004` AC 2)* | 1. Tại `/admin/residents` không lọc, bấm **Xuất Excel**.<br>2. Bật bộ lọc `Tầng từ = 6`, `Tầng đến = 6`, bấm **Lọc danh sách**, rồi bấm **Xuất Excel**.<br>3. Mở cả 2 tệp `.xlsx` để kiểm tra cấu trúc, font/dấu tiếng Việt và dữ liệu từng ô. | 1. Tải về `bao-cao-nhan-khau-YYYYMMDD.xlsx` (`HTTP 200`), sheet `"Danh sách nhân khẩu"`, đúng 6 cột: `Mã căn`, `Họ tên`, `Ngày sinh`, `CCCD`, `Quan hệ`, `Trạng thái`.<br>2. Bản đã lọc chỉ chứa nhân khẩu tầng 6 khớp 100% bảng UI.<br>3. Ngày sinh định dạng `dd/MM/yyyy`, tiếng Việt UTF-8 không lỗi font. |
| **`UAT-S2-13`** | Xuất & mở kiểm tra thực tế tệp PDF `.pdf`<br>*(`P1`/`P2` · `US-004` AC 3)* | 1. Tại `/admin/residents` không lọc, bấm **Xuất PDF**.<br>2. Bật bộ lọc `Trạng thái = Tạm trú` (và thử thêm trường hợp có `Từ khóa`), bấm **Xuất PDF**.<br>3. Mở cả 2 tệp `.pdf` kiểm tra trực quan và trích xuất nội dung văn bản. | 1. Tải về `bao-cao-nhan-khau-YYYYMMDD.pdf` trong `< 3 giây`, khổ giấy A4 ngang.<br>2. Đủ Quốc hiệu tiêu ngữ, `BAN QUẢN TRỊ CHUNG CƯ BLUEMOON`, tiêu đề `DANH SÁCH NHÂN KHẨU`, dòng tóm tắt bộ lọc, bảng 6 cột, ô chữ ký (`NGƯỜI LẬP BIỂU` & `TM. BAN QUẢN TRỊ`).<br>3. Toàn bộ dấu tiếng Việt hiển thị chuẩn (`NotoSans-Regular.ttf`), không vỡ chữ. |

### Nhóm G — Phi chức năng & Đối soát PostgreSQL (`UAT-S2-NFR-01` → `03`)

| Mã | Mục tiêu & Truy vết | Thao tác kiểm thử | Kết quả kỳ vọng |
|:---:|---|---|---|
| **`UAT-S2-NFR-01`** | Hiệu năng tải trang, lọc & xuất báo cáo<br>*(`P2` · `NFR-01`)* | Đo thời gian thực tế bằng Chrome DevTools Trace/Network khi mở `/admin/residents`, lọc tầng/từ khóa, xuất `.xlsx` và xuất `.pdf`. | Mọi thao tác tải, lọc và xuất tệp hoàn tất `<= 3000 ms`, không nghẽn hoặc lỗi mạng. |
| **`UAT-S2-NFR-02`** | Tiếng Việt, Responsive, Console/CSRF & các điểm kiểm tra giao diện<br>*(`P2` · `NFR-02`, `NFR-04`, `RAW-007`)* | 1. Kiểm tra `/admin/residents` và `/admin/residents/new` ở Desktop `1440x900` và Tablet `768x1024`, theo dõi Console/Network.<br>2. Kiểm tra DOM các form `POST`, cột hiển thị nhóm tuổi (`RAW-007`) và các chuỗi tiếng Việt. | 1. Không có lỗi runtime JS console hay HTTP `500`; giao diện rõ ràng trên cả Desktop và Tablet.<br>2. Ghi nhận thực tế vào Bug Log nếu còn lỗi nền (như lặp `_csrf`, thiếu cột tuổi trên UI hay thiếu `Từ khóa` trên dòng tóm tắt PDF). |
| **`UAT-S2-NFR-03`** | Đối soát dữ liệu & Nhật ký PostgreSQL 17<br>*(`P2` · `NFR-03`)* | Truy vấn trực tiếp `residents`, `resident_documents`, `audit_logs` trên Docker PostgreSQL (`bluemoon_app`) sau phiên UAT. | Mọi bản ghi cư dân, tệp đính kèm và log thao tác (`CREATE_RESIDENT`, `UPDATE_RESIDENT`, `UPLOAD_RESIDENT_DOCUMENT`) khớp 100% thao tác đã chạy, không lộ mật khẩu/thông tin nhạy cảm. |

---

## 5. BƯỚC 4–6: QUY TẮC THỰC THI, PHÂN LOẠI LỖI & NGHIỆM THU

- **Mức độ lỗi (Severity):**
  - `Blocker`: Không mở được phân hệ, lỗi 500 liên hoàn, mất dữ liệu hoặc vượt quyền RBAC nghiêm trọng → dừng UAT yêu cầu vá nóng.
  - `Critical`: Vi phạm bất biến nghiệp vụ (cho phép trùng CCCD khác căn hộ, không lưu ngày tạm trú/tạm vắng, file `.xlsx`/`.pdf` hỏng hoặc vỡ hết chữ tiếng Việt) → chặn chốt `v0.2.0`.
  - `Major`: Thiếu luồng UI phụ theo AC (VD: thiếu nút/cột hiển thị không làm hỏng dữ liệu lõi) hoặc vỡ layout Tablet → ghi nhận mở issue/khắc phục theo kế hoạch.
  - `Minor`: Lỗi thẩm mỹ, thiếu tóm tắt phụ, lặp hidden input không gây lỗi chức năng → ghi nhận theo dõi.
- **Báo cáo thực thi:** Toàn bộ bảng kết quả `Pass / Fail`, thời gian đo đạc, kết quả kiểm tra tệp `.xlsx`/`.pdf`, truy vấn PostgreSQL, Bug Log và khung xác nhận nghiệm thu `v0.2.0` được lưu tại [UAT_REPORT_SPRINT_2.md](UAT_REPORT_SPRINT_2.md).
