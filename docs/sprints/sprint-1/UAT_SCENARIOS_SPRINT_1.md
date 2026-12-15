# KẾ HOẠCH VÀ BỘ KỊCH BẢN KIỂM THỬ CHẤP NHẬN NGƯỜI DÙNG (UAT) — SPRINT 1
## Dự án: BlueMoon BFMS — Phần mềm Quản lý Chung cư BlueMoon
### Học phần: Nhập môn Công nghệ Phần mềm (IT3180) — Nhóm 13, SoICT / HUST

- **Mã phần việc:** `#P02` (`PM-S1-02` / `PM-02` + `BA-03`)
- **Người biên soạn:** Phạm Nam Khánh (TV1 — Điều phối Sprint / BA & UAT)
- **Người phê duyệt PR (Review chéo):** Nguyễn Xuân Sơn (TV2) hoặc Phạm Thái Hoà (TV3)
- **Ngày biên soạn:** 10/12/2026
- **Trạng thái tài liệu:** **Đã hoàn tất thực thi ngày 14/12/2026** (`21/22 Pass`, `1/22 Partial/Fail` ở `UAT-S1-NFR-02`). Chi tiết nhật ký lỗi (Bug Log), bằng chứng PostgreSQL và khung quyết định nghiệm thu nội bộ (`PM-03`) được tổng hợp tại [UAT_REPORT_SPRINT_1.md](UAT_REPORT_SPRINT_1.md) (`#P03`).
- **Tài liệu quy chiếu chuẩn:**
  - [Quy chuẩn hiện hành](../../PROJECT_CONVENTIONS.md)
  - [Chi tiết User Stories & Acceptance Criteria](../../01_requirements_and_planning/05_chi_tiet_us_va_acceptance_criteria.md)
  - [Client's Wish List & NFR](../../01_requirements_and_planning/06_client_wishlist_as_is_to_be_nfr.md)
  - [Ma trận truy vết](../../01_requirements_and_planning/07_traceability_matrix_va_quan_ly_rui_ro.md)
  - [Thiết kế kiểm thử CFG & Decision Table](kiem_thu_hoc_thuat_cfg_decision_table.md)
  - [Quy ước dữ liệu & hướng dẫn CSDL](../../../database/README.md)

---

## TỔNG QUAN QUY TRÌNH UAT 6 BƯỚC ÁP DỤNG CHO SPRINT 1

Tài liệu này tuân thủ quy trình kiểm thử chấp nhận người dùng 6 bước tiêu chuẩn (SoICT / IT3180), phân tách rõ phần **thiết kế trước khi chạy (`#P02`)** và phần **thực thi – nghiệm thu (`#P03`)**:

| Bước | Tên bước trong quy trình chuẩn | Nội dung thực hiện trong Sprint 1 | Hồ sơ lưu trữ |
|:---:|---|---|---|
| **1** | **Xác định tiêu chí chấp nhận** *(Define acceptance criteria)* | Chốt AC chức năng (`US-SEC-01`, `US-SEC-02`, `US-001` gồm `BA-03`), tiêu chí phi chức năng (`NFR-01..04`) và ngưỡng đạt nghiệm thu. | Mục 1 tài liệu này |
| **2** | **Lập kế hoạch kiểm thử chấp nhận** *(Plan acceptance testing)* | Xác định nhân sự, lịch trình, môi trường UAT PostgreSQL 17, mức bao phủ, thứ tự ưu tiên `P0 → P2` và kế hoạch giảm thiểu rủi ro. | Mục 2 tài liệu này |
| **3** | **Xây dựng các ca kiểm thử chấp nhận** *(Derive acceptance tests)* | Thiết kế **22 kịch bản** (19 chức năng + 3 phi chức năng) kết hợp kiểm thử hộp đen (Black-box) và kiểm thử theo kịch bản (Scenario testing). | Mục 3 & Mục 4 tài liệu này |
| **4** | **Thực thi kiểm thử chấp nhận** *(Run acceptance tests)* | Chạy trực tiếp 22 kịch bản trên trình duyệt kết nối PostgreSQL thật với bộ dữ liệu giả chuẩn hóa, ghi nhận kết quả và ảnh/log minh chứng. | `UAT_REPORT_SPRINT_1.md` (`#P03`) |
| **5** | **Thương lượng kết quả kiểm thử** *(Negotiate test results)* | Phân loại lỗi theo mức độ `Blocker / Critical / Major / Minor`, đánh giá khả năng sử dụng và thống nhất phương án khắc phục với Dev. | `UAT_REPORT_SPRINT_1.md` (`#P03`) |
| **6** | **Chấp nhận hoặc từ chối hệ thống** *(Accept or reject system)* | Ra quyết định chính thức theo 1 trong 3 mức (*Chấp nhận / Chấp nhận có điều kiện / Từ chối & chạy lại UAT*) và xác nhận nghiệm thu nội bộ (`PM-03`). | `UAT_REPORT_SPRINT_1.md` (`#P03`) |

---

## 1. BƯỚC 1: XÁC ĐỊNH TIÊU CHÍ CHẤP NHẬN (DEFINE ACCEPTANCE CRITERIA)

### 1.1. Phạm vi yêu cầu & tiêu chí chức năng Sprint 1
Tiêu chí chấp nhận được trích xuất trực tiếp từ [05_chi_tiet_us_va_acceptance_criteria.md](../../01_requirements_and_planning/05_chi_tiet_us_va_acceptance_criteria.md) và cập nhật theo quyết định đồng bộ dữ liệu ngày `04/11/2026` trong [PROJECT_CONVENTIONS.md](../../PROJECT_CONVENTIONS.md):

| Mã US / NFR | Truy vết gốc | Tiêu chí chấp nhận cốt lõi cần xác minh qua UAT |
|---|---|---|
| **`US-SEC-01`** | `NFR-02`, Core Workflow 1 | 1. Chỉ `ROLE_ADMIN` được truy cập quản lý tài khoản (`/admin/users/**`).<br>2. Tạo/sửa tài khoản yêu cầu đầy đủ username duy nhất, họ tên, email duy nhất giữa các tài khoản, SĐT 10 chữ số, vai trò.<br>3. Kích hoạt/vô hiệu hóa (`is_active`) có hiệu lực ngay với luồng đăng nhập.<br>4. Mật khẩu được băm BCrypt (cost 10), không hiển thị/rò rỉ `password_hash`. |
| **`US-SEC-02`** | `NFR-02`, Core Workflow 1 | 1. Đăng nhập thành công điều hướng đúng theo vai trò (`ROLE_ADMIN` → `/admin`, `ROLE_ACCOUNTANT` → `/admin/apartments`, `ROLE_CASHIER` / `ROLE_RESIDENT` → `/portal`).<br>2. Nhập sai mật khẩu lần thứ 5 liên tiếp khóa tạm `15 phút` (`locked_until`); trong hạn khóa chặn cả mật khẩu đúng và không gia hạn khóa; hết hạn hoặc đăng nhập đúng reset `failed_attempts = 0`.<br>3. Khi thất bại, giao diện chỉ trả lỗi bảo mật chung (*"Tên đăng nhập hoặc mật khẩu không chính xác."*), không tiết lộ username có tồn tại hay đang bị khóa.<br>4. Đổi mật khẩu chủ động (`/admin/users/change-password`) bắt buộc đúng mật khẩu hiện tại, mật khẩu mới `>= 8` ký tự và trùng khớp xác nhận. |
| **`US-001`** *(AC 1–2)* | `RAW-001` | 1. Giao diện quản lý danh mục căn hộ có đủ: Mã căn, Tầng (`1–30`), Diện tích thông thủy (`m²`), Loại mặt bằng (`KIOT`, `COMMERCIAL`, `RESIDENTIAL`, `PENTHOUSE`), Trạng thái (`VACANT`, `OCCUPIED`) và bộ lọc theo tầng.<br>2. Cảnh báo và chặn lưu khi diện tích `<= 0`, tầng ngoài khoảng `1–30`, hoặc mã căn hộ trùng lặp (chuẩn hóa uppercase).<br>3. **Quyết định `04/11/2026`:** Loại mặt bằng **độc lập với số tầng** (bỏ quy tắc cũ cấm Penthouse tầng 1 / Kiot tầng 30). |
| **`US-001`** *(AC 3–4 / `BA-03`)* | `RAW-002` | 1. Khai báo/cập nhật chủ hộ bắt buộc đúng định dạng CCCD `12 chữ số` và SĐT `10 chữ số`, hỗ trợ tra cứu hồ sơ cá nhân sẵn có theo CCCD (`/lookup`) để tránh tạo trùng người.<br>2. Khi gán lần đầu, thay chủ hộ mới hoặc sửa hồ sơ chủ hộ hiện tại, thông tin chủ hộ cũ được lưu vĩnh viễn dưới dạng snapshot trong bảng `household_head_history` (không xóa cứng), hiển thị đúng thời điểm và mã người thực hiện. |
| **`NFR-01` – `NFR-04`** | Phi chức năng | - `NFR-01`: Thời gian tải trang, lọc căn hộ, tra cứu chủ hộ `<= 3 giây`.<br>- `NFR-02`: Bật CSRF cho mọi form `POST`, chặn truy cập trái phép (HTTP `403` / redirect `/login`).<br>- `NFR-03`: Ghi nhận đầy đủ `audit_logs` cho các thao tác đăng nhập, CRUD tài khoản/căn hộ/chủ hộ.<br>- `NFR-04`: Giao diện tiếng Việt rõ ràng, không vỡ khung trên Desktop và Tablet, không trả JSON lỗi thô hay stack trace ra trình duyệt. |

### 1.2. Ngưỡng chấp nhận tổng thể (Exit Criteria)
Sprint 1 chỉ đủ điều kiện **Chấp nhận chính thức** khi đáp ứng đồng thời:
1. **0 lỗi Blocker** và **0 lỗi Critical** còn mở sau vòng vá lỗi.
2. **100% kịch bản ưu tiên `P0` và `P1`** đạt (`Pass`) trên môi trường PostgreSQL thật.
3. Có đầy đủ bằng chứng kiểm thử tự động từ TV5 Huy (`docs/sprints/sprint-1/SPRINT_1_TEST_REPORT.md` đạt `clean verify -Psprint1-quality` với độ bao phủ dòng Service + Controller `>= 85%` và `Sprint1PostgresTest` đạt).
4. Trưởng nhóm Nguyễn Xuân Sơn kiểm tra bằng chứng và ký xác nhận nghiệm thu nội bộ (`PM-03`).

---

## 2. BƯỚC 2: LẬP KẾ HOẠCH KIỂM THỬ CHẤP NHẬN (PLAN ACCEPTANCE TESTING)

### 2.1. Nguồn lực, vai trò & lịch trình
- **Người điều phối & thực thi UAT:** Phạm Nam Khánh (TV1) — đóng vai người dùng nghiệp vụ (Admin BQT, Kế toán, Thủ quỹ) để thực thi toàn bộ 22 kịch bản và lập Bug Log.
- **Đội hỗ trợ xử lý lỗi:** Nguyễn Xuân Sơn (TV2 — DB, Căn hộ, Chủ hộ, Dashboard), Phạm Thái Hoà (TV3 — Spring Security, Đăng nhập, Tài khoản BQT), Nghiêm Đức Anh (TV4 — Giao diện Thymeleaf & Master Layout).
- **Đối chiếu QA tự động:** Nguyễn Hợp Huy (TV5 — cung cấp `SPRINT_1_TEST_REPORT.md` và đối chiếu lỗi tái hiện).
- **Phê duyệt nghiệm thu nội bộ (`PM-03`):** Nguyễn Xuân Sơn (TV2).
- **Lịch trình thực hiện:**
  - Hoàn thiện & review bộ kịch bản (`#P02`): **10/12/2026**.
  - Thực thi UAT trên trình duyệt + PostgreSQL thật, chuyển Dev vá lỗi (nếu có) và chốt `UAT_REPORT_SPRINT_1.md` (`#P03`): **10/12/2026 (tối)** — hoàn tất khóa sổ Sprint 1 trước khi chốt Chặng 1.

### 2.2. Môi trường kiểm thử UAT mô phỏng sát thực tế
- **Mã nguồn kiểm thử:** Nhánh `main` sau PR `#83` (`2f51066` trở về sau, bao gồm đầy đủ hotfix `/admin/dashboard`, thống kê căn hộ, flash error và liên kết Đổi mật khẩu trên `layout.html`).
- **Ứng dụng:** Java 25 LTS, Spring Boot 3.5.16 chạy lệnh `sh ./mvnw spring-boot:run` (macOS/Linux) hoặc `.\mvnw.cmd spring-boot:run` (Windows) tại `http://127.0.0.1:8080`, bật `JPA_DDL_AUTO=validate`.
- **Cơ sở dữ liệu:** PostgreSQL 17 cô lập chạy qua Docker Compose, khởi tạo bằng role owner (`schema.sql` → `permissions.sql` → `seed_data.sql`) và ứng dụng kết nối bằng role ít quyền `bluemoon_app`.
- **Trình duyệt:** Chrome / Edge bản mới nhất; kiểm tra cả khung hình Desktop (`>= 1280px`) và Tablet (`~768px` – `1024px`).
- **Nguyên tắc dữ liệu:** Chỉ sử dụng **dữ liệu giả (synthetic fixtures)** từ [seed_data.sql](../../../database/seed_data.sql) và dữ liệu thử nghiệm có hậu tố `Mẫu` / `@example.test`; tuyệt đối không nhập CCCD hoặc SĐT cư dân thật.

### 2.3. Mức độ bao phủ & thứ tự ưu tiên kiểm thử
Bộ kịch bản bao phủ **100% Acceptance Criteria** của 3 User Stories Sprint 1 và 4 nhóm NFR liên quan, được xếp theo 3 mức ưu tiên thực thi:
1. **Ưu tiên `P0` (Chạy đầu tiên — Bảo mật & Xác thực):** `UAT-S1-01` → `UAT-S1-09` (`US-SEC-01`, `US-SEC-02`, `NFR-02`). Nếu luồng đăng nhập hoặc RBAC lỗi, dừng mở rộng UAT và báo Dev xử lý ngay.
2. **Ưu tiên `P1` (Nghiệp vụ cốt lõi — Căn hộ, Chủ hộ & Lịch sử):** `UAT-S1-10` → `UAT-S1-19` (`US-001`, `BA-03`).
3. **Ưu tiên `P2` (Phi chức năng & Trải nghiệm):** `UAT-S1-NFR-01` → `UAT-S1-NFR-03` (`NFR-01`, `NFR-02`, `NFR-03`, `NFR-04`).

### 2.4. Phương án giảm thiểu rủi ro khi chạy UAT
| Rủi ro khi chạy UAT | Tác động | Biện pháp phòng ngừa & ứng phó |
|---|---|---|
| Khóa nhầm tài khoản `admin` khi test 5 lần sai (`UAT-S1-03`) | Gián đoạn toàn bộ phiên UAT quản trị trong 15 phút | **Cấm** chạy kịch bản khóa brute-force trên `admin`; chỉ chạy trên tài khoản `ketoan` (sau khi xong ca RBAC) hoặc trên tài khoản thử nghiệm vừa tạo ở `UAT-S1-08`. |
| Mất mật khẩu hoặc sai lệch dữ liệu mẫu sau các ca ghi/sửa | Sai lệch số liệu thống kê Dashboard hoặc trùng khóa khi chạy lại | Chạy các kịch bản **đọc trước, ghi sau**; giữ sẵn kịch bản reset database Docker trống và nạp lại `schema.sql` → `permissions.sql` → `seed_data.sql` trong `< 2 phút`. |
| Ứng dụng sập / lỗi kết nối DB / lộ lỗi 500 | Không hoàn thành được kịch bản trong phiên test | Mở song song terminal xem log Spring Boot và công cụ DevTools (Network/Console); lưu ngay thời điểm + log stack trace vào Bug Log nếu phát sinh HTTP `500`. |
| Phản hồi chậm bất thường hoặc vỡ giao diện trên màn hình nhỏ | Không đạt `NFR-01` / `NFR-04` | Đo thời gian tải bằng tab Network của Chrome DevTools (tắt cache) và kiểm tra Responsive Mode (`768px`, `1280px`). |

---

## 3. BỘ DỮ LIỆU MẪU CHUẨN & MA TRẬN TRUY VẾT KỊCH BẢN

### 3.1. Dữ liệu mẫu sẵn có từ `database/seed_data.sql`
- **Tài khoản mẫu (mật khẩu chung: `Password@123`):**
  - `admin` (`ROLE_ADMIN`, đang hoạt động)
  - `ketoan` (`ROLE_ACCOUNTANT`, đang hoạt động)
  - `thuquy` (`ROLE_CASHIER`, đang hoạt động)
  - `bqt_inactive` (`ROLE_ACCOUNTANT`, **đã vô hiệu hóa** `is_active = FALSE`)
- **7 căn hộ mẫu ban đầu** (`Tổng số căn hộ = 7`, `Đang sử dụng = 3`, `Còn trống = 4`):
  - `K.101` (Tầng 1, `120.00 m²`, `KIOT`, `VACANT`)
  - `TM.201` (Tầng 2, `100.00 m²`, `COMMERCIAL`, `VACANT`)
  - `P.601` (Tầng 6, `75.50 m²`, `RESIDENTIAL`, `OCCUPIED` — Hộ `HK-BM-00601`, chủ hộ hiện tại `Trần Lan Mẫu`, CCCD `000000000002`, đã có 2 dòng lịch sử từ `Nguyễn An Mẫu` CCCD `000000000001` → `Trần Lan Mẫu`)
  - `P.602` (Tầng 6, `85.00 m²`, `COMMERCIAL`, `OCCUPIED` — Hộ `HK-BM-00602`, chủ hộ `Lê Bình Mẫu`, CCCD `000000000003`, có bản ghi cư trú `HEAD`)
  - `P.701` (Tầng 7, `75.50 m²`, `RESIDENTIAL`, `VACANT` — **chưa có hộ**, dùng để test gán chủ hộ lần đầu)
  - `P.1204` (Tầng 12, `92.00 m²`, `RESIDENTIAL`, `OCCUPIED` — Hộ `HK-BM-01204`, chủ hộ `Hoàng Cường Mẫu`, CCCD `000000000005`)
  - `PH.3001` (Tầng 30, `220.00 m²`, `PENTHOUSE`, `VACANT`)

### 3.2. Ma trận truy vết nhanh (UAT ↔ US/AC ↔ Route)
| Nhóm | Mã kịch bản | Truy vết | Mức ưu tiên | Route kiểm thử chính |
|---|---|---|:---:|---|
| **Nhóm A: Xác thực & Đổi mật khẩu** *(6 ca nền)* | `UAT-S1-01` → `UAT-S1-06` | `US-SEC-02` (AC 1–4), `NFR-02` | `P0` | `/login`, `/admin`, `/admin/dashboard`, `/portal`, `/admin/users/change-password`, `/logout` |
| **Nhóm B: Tài khoản BQT & RBAC** *(3 ca)* | `UAT-S1-07` → `UAT-S1-09` | `US-SEC-01` (AC 1–4), `NFR-02` | `P0` | `/admin/users`, `/admin/users/new`, `/admin/users/{id}/edit`, `/admin/users/{id}/status` |
| **Nhóm C: Căn hộ 30 tầng** *(5 ca nền)* | `UAT-S1-10` → `UAT-S1-14` | `US-001` (AC 1–2), `RAW-001` | `P1` | `/admin/apartments`, `/admin/apartments/new`, `/admin/apartments/{id}/edit` |
| **Nhóm D: Chủ hộ & Lịch sử (`BA-03`)** *(5 ca)* | `UAT-S1-15` → `UAT-S1-19` | `US-001` (AC 3–4), `RAW-002`, `BA-03` | `P1` | `/admin/apartments/{id}/household`, `/lookup`, `/profile` |
| **Nhóm E: Phi chức năng** *(3 ca)* | `UAT-S1-NFR-01` → `03` | `NFR-01`, `NFR-02`, `NFR-03`, `NFR-04` | `P2` | Toàn bộ màn hình Sprint 1 + kiểm tra bảng `audit_logs` |

---

## 4. BƯỚC 3: CHI TIẾT 22 KỊCH BẢN KIỂM THỬ CHẤP NHẬN (DERIVE ACCEPTANCE TESTS)

Chiến lược thiết kế: kết hợp **Kiểm thử hộp đen (Black-box — phân vùng tương đương, giá trị biên, bảng quyết định)** và **Kiểm thử theo kịch bản thực tế (Scenario testing)** mô phỏng thao tác vận hành hằng ngày tại Ban Quản trị chung cư BlueMoon Văn Phú.

### Nhóm A: Đăng nhập, Khóa Brute-force & Đổi mật khẩu (`US-SEC-02`, `NFR-02`)

#### `UAT-S1-01` — Đăng nhập thành công theo đúng vai trò và kiểm tra số liệu Dashboard
- **Truy vết:** `US-SEC-02` AC 1, `US-001` | **Ưu tiên:** `P0`
- **Điều kiện tiên quyết:** Đã khởi động ứng dụng kết nối PostgreSQL nạp dữ liệu mẫu; trình duyệt chưa đăng nhập.
- **Dữ liệu đầu vào:** `admin` / `Password@123`; `ketoan` / `Password@123`; `thuquy` / `Password@123`.
- **Các bước thực hiện:**
  1. Mở `http://127.0.0.1:8080/login`, nhập `admin` và `Password@123`, bấm **Đăng nhập**.
  2. Quan sát URL sau điều hướng và bấm mục **Tổng quan** (`/admin/dashboard`) trên thanh điều hướng bên trái.
  3. Kiểm tra 3 thẻ thống kê trên màn hình **Dashboard**, sau đó bấm **Đăng xuất**.
  4. Lặp lại đăng nhập với `ketoan` / `Password@123`, rồi đăng xuất; tiếp tục đăng nhập với `thuquy` / `Password@123`, rồi đăng xuất.
- **Kết quả kỳ vọng:**
  - `admin` được điều hướng vào `/admin`; bấm **Tổng quan** (`/admin/dashboard`) trả HTTP `200`, hiển thị chính xác: **Tổng số căn hộ = `7`**, **Đang sử dụng = `3`**, **Còn trống = `4`**.
  - `ketoan` được điều hướng vào `/admin/apartments`; `thuquy` được điều hướng vào `/portal`.
  - Sau khi bấm **Đăng xuất**, quay về `/login?logout` và hiện thông báo *"Bạn đã đăng xuất thành công."*
- **Kết quả thực chạy (`#P03`):** `[x] Pass  [ ] Fail` — *Ghi chú:* `Đạt (14/12/2026 22:16). Điều hướng đúng theo vai trò; /admin/dashboard trả HTTP 200 với 7 tổng, 3 đang sử dụng, 4 còn trống.`

#### `UAT-S1-02` — Đăng nhập thất bại (sai mật khẩu 1–4 lần hoặc username không tồn tại) trả lỗi chung
- **Truy vết:** `US-SEC-02` AC 2, AC 3; `NFR-02` | **Ưu tiên:** `P0`
- **Điều kiện tiên quyết:** Trình duyệt đang ở `/login`.
- **Dữ liệu đầu vào:**
  - Lượt 1: `khong_ton_tai_mau` / `SaiMatKhau1!`
  - Lượt 2–4: `ketoan` / `SaiMatKhau1!` (nhập sai 3 lần liên tiếp)
- **Các bước thực hiện:**
  1. Nhập `khong_ton_tai_mau` / `SaiMatKhau1!`, bấm **Đăng nhập**, ghi nhận thông báo lỗi.
  2. Nhập `ketoan` / `SaiMatKhau1!` liên tiếp 3 lần, ghi nhận thông báo lỗi ở mỗi lần.
  3. Đăng nhập lại bằng `ketoan` / `Password@123` để kiểm tra tài khoản chưa bị khóa và bộ đếm được reset về `0`.
- **Kết quả kỳ vọng:**
  - Cả trường hợp username không tồn tại lẫn sai mật khẩu đều chỉ hiển thị đúng thông báo chung: *"Tên đăng nhập hoặc mật khẩu không chính xác."* (không tiết lộ tài khoản có tồn tại hay số lần sai còn lại).
  - Sau 3 lần sai (`< 5`), đăng nhập đúng bằng `ketoan` / `Password@123` vẫn thành công và đặt lại `failed_attempts = 0` trong bảng `users`.
- **Kết quả thực chạy (`#P03`):** `[x] Pass  [ ] Fail` — *Ghi chú:* `Đạt (14/12/2026 22:35). Trả lỗi chung tiếng Việt, không lộ tài khoản tồn tại; đăng nhập đúng reset failed_attempts = 0.`

#### `UAT-S1-03` — Tự động khóa tài khoản tạm thời 15 phút sau lần nhập sai mật khẩu thứ 5 liên tiếp
- **Truy vết:** `US-SEC-02` AC 2, AC 3; `NFR-02` | **Ưu tiên:** `P0`
- **Điều kiện tiên quyết:** Tài khoản `ketoan` đang ở trạng thái `failed_attempts = 0`, `locked_until = NULL`. *(Không chạy ca này trên `admin`.)*
- **Dữ liệu đầu vào:** `ketoan` / `SaiMatKhau5!` (nhập sai đúng 5 lần liên tiếp).
- **Các bước thực hiện:**
  1. Tại `/login`, nhập `ketoan` và `SaiMatKhau5!`, bấm **Đăng nhập** lặp lại đủ **5 lần liên tiếp**.
  2. Kiểm tra thông báo hiển thị trên UI ở lần thứ 5.
  3. Kiểm tra bảng `users` trong PostgreSQL (`SELECT username, failed_attempts, locked_until FROM users WHERE username = 'ketoan';`).
- **Kết quả kỳ vọng:**
  - UI chuyển về `/login?error` và chỉ hiện thông báo bảo mật chung *"Tên đăng nhập hoặc mật khẩu không chính xác."* (không rò rỉ chi tiết trạng thái khóa qua thông báo login).
  - Trong PostgreSQL: `failed_attempts = 5` và `locked_until` được đặt bằng thời điểm lần sai thứ 5 `+ 15 phút`.
- **Kết quả thực chạy (`#P03`):** `[x] Pass  [ ] Fail` — *Ghi chú:* `Đạt (14/12/2026 22:38). Sai 5 lần trên ketoan đặt failed_attempts = 5 và locked_until = now + 15 phút; UI chỉ hiện lỗi chung.`

#### `UAT-S1-04` — Chặn đăng nhập kể cả khi nhập đúng mật khẩu trong thời hạn khóa 15 phút
- **Truy vết:** `US-SEC-02` AC 2; `NFR-02` | **Ưu tiên:** `P0`
- **Điều kiện tiên quyết:** Tiếp nối ngay sau `UAT-S1-03` (tài khoản `ketoan` đang trong thời hạn khóa `now < locked_until`). Ghi lại giá trị `locked_until` ban đầu (`T0`).
- **Dữ liệu đầu vào:** `ketoan` / `Password@123` (mật khẩu **đúng**).
- **Các bước thực hiện:**
  1. Tại `/login`, nhập `ketoan` và mật khẩu đúng `Password@123`, bấm **Đăng nhập**.
  2. Quan sát kết quả trên trình duyệt và đối chiếu lại cột `locked_until` của `ketoan` trong PostgreSQL.
  3. *(Tùy chọn đối soát hết hạn)* Sau khi hết 15 phút (hoặc kiểm tra lại ở cuối phiên UAT), đăng nhập lại bằng `ketoan` / `Password@123`.
- **Kết quả kỳ vọng:**
  - Hệ thống vẫn chặn đăng nhập (không vào được `/admin/apartments`), trả lỗi chung tại `/login?error`.
  - Giá trị `locked_until` trong DB giữ nguyên bằng `T0` (**không** bị gia hạn thêm 15 phút bởi lần thử bị chặn).
  - Khi `now >= locked_until`, đăng nhập lại bằng mật khẩu đúng thành công, `locked_until` trở về `NULL` và `failed_attempts = 0`.
- **Kết quả thực chạy (`#P03`):** `[x] Pass  [ ] Fail` — *Ghi chú:* `Đạt (14/12/2026 22:38; xác nhận mở khóa lúc 23:02). Trong hạn khóa nhập đúng mật khẩu vẫn bị chặn và không gia hạn locked_until; hết 15 phút tự mở khóa.`

#### `UAT-S1-05` — Chặn đăng nhập đối với tài khoản bị vô hiệu hóa (`is_active = false`)
- **Truy vết:** `US-SEC-01` AC 3, `US-SEC-02` AC 3; `NFR-02` | **Ưu tiên:** `P0`
- **Điều kiện tiên quyết:** Tài khoản mẫu `bqt_inactive` trong DB có `is_active = FALSE`.
- **Dữ liệu đầu vào:** `bqt_inactive` / `Password@123`.
- **Các bước thực hiện:**
  1. Tại `/login`, nhập `bqt_inactive` và `Password@123`, bấm **Đăng nhập**.
  2. Quan sát kết quả trên trình duyệt.
- **Kết quả kỳ vọng:**
  - Hệ thống chặn đăng nhập dù mật khẩu khớp BCrypt; quay lại `/login?error` kèm thông báo lỗi chung *"Tên đăng nhập hoặc mật khẩu không chính xác."*
  - Không tạo phiên làm việc hợp lệ.
- **Kết quả thực chạy (`#P03`):** `[x] Pass  [ ] Fail` — *Ghi chú:* `Đạt (14/12/2026 22:39). bqt_inactive bị chặn dù mật khẩu đúng, chỉ hiện thông báo lỗi chung.`

#### `UAT-S1-06` — Đổi mật khẩu chủ động từ thanh Topbar (Master Layout)
- **Truy vết:** `US-SEC-02` AC 4; `NFR-02`; `#P05` | **Ưu tiên:** `P0`
- **Điều kiện tiên quyết:** Đã đăng nhập bằng `thuquy` / `Password@123` (hoặc tài khoản thử nghiệm mới tạo).
- **Dữ liệu đầu vào:**
  - Lượt sai 1 (sai mật khẩu hiện tại): `SaiCu@123` / `MoiHopLe@123` / `MoiHopLe@123`
  - Lượt sai 2 (mật khẩu mới `< 8` ký tự): `Password@123` / `1234567` / `1234567`
  - Lượt sai 3 (xác nhận không khớp): `Password@123` / `MoiHopLe@123` / `KhacNhau@123`
  - Lượt đúng: `Password@123` / `ThuQuyMoi@123` / `ThuQuyMoi@123`
- **Các bước thực hiện:**
  1. Trên thanh Topbar của Master Layout (`layout.html`), bấm nút **Đổi mật khẩu** (`/admin/users/change-password`).
  2. Lần lượt thử 3 lượt sai ở trên và bấm **Cập nhật mật khẩu**.
  3. Nhập lượt đúng và bấm **Cập nhật mật khẩu**.
  4. Bấm **Đăng xuất**, thử đăng nhập lại bằng mật khẩu cũ `Password@123`, rồi đăng nhập bằng mật khẩu mới `ThuQuyMoi@123`. *(Cuối bài đổi lại về `Password@123` nếu giữ nguyên fixture.)*
- **Kết quả kỳ vọng:**
  - Nút **Đổi mật khẩu** trên Topbar hiển thị rõ và mở đúng trang `/admin/users/change-password`.
  - Cả 3 lượt sai đều bị chặn kèm thông báo lỗi tiếng Việt; mật khẩu không đổi.
  - Lượt đúng lưu thành công (hiển thị flash *"Đổi mật khẩu thành công."*), mật khẩu cũ không còn đăng nhập được, mật khẩu mới đăng nhập thành công; cột `password_hash` trong DB lưu dạng BCrypt (`$2a$10$...`), không lưu plain text.
- **Kết quả thực chạy (`#P03`):** `[x] Pass  [ ] Fail` — *Ghi chú:* `Đạt (14/12/2026 22:52). Đổi mật khẩu qua nút trên layout.html chặn đúng các lượt sai và lưu BCrypt thành công; ghi nhận BUG-04 (Minor: portal/home.html của ROLE_CASHIER chưa có Topbar).`

---

### Nhóm B: Quản lý Tài khoản BQT & Phân quyền RBAC (`US-SEC-01`, `NFR-02`)

#### `UAT-S1-07` — Kiểm soát phân quyền RBAC và chặn truy cập chưa đăng nhập
- **Truy vết:** `US-SEC-01` AC 1; `NFR-02` | **Ưu tiên:** `P0`
- **Điều kiện tiên quyết:** Trình duyệt có thể dùng cửa sổ ẩn danh hoặc đăng xuất giữa các vai trò.
- **Dữ liệu đầu vào:** Người dùng chưa đăng nhập; tài khoản `ketoan` (`ROLE_ACCOUNTANT`); tài khoản `thuquy` (`ROLE_CASHIER`).
- **Các bước thực hiện:**
  1. Khi chưa đăng nhập, truy cập trực tiếp `http://127.0.0.1:8080/admin/apartments` và `http://127.0.0.1:8080/admin/users`.
  2. Đăng nhập bằng `thuquy`, truy cập trực tiếp `/admin/users` và `/admin/apartments`.
  3. Đăng xuất, đăng nhập bằng `ketoan`, truy cập `/admin/apartments` và `/admin/users`.
- **Kết quả kỳ vọng:**
  - Chưa đăng nhập → tự động chuyển hướng sang `/login`.
  - `thuquy` truy cập `/admin/users` hoặc `/admin/apartments` → bị chặn HTTP `403 Forbidden`.
  - `ketoan` vào được `/admin/apartments` (HTTP `200`), nhưng truy cập `/admin/users` hoặc `/admin/dashboard` → bị chặn HTTP `403 Forbidden`.
- **Kết quả thực chạy (`#P03`):** `[x] Pass  [ ] Fail` — *Ghi chú:* `Đạt cả 3 bước bảo mật (14/12/2026 23:02). Chưa đăng nhập -> /login; thuquy & ketoan bị chặn 403 đúng quyền. Ghi nhận BUG-01 (Minor: 403 dùng Whitelabel) và BUG-06 (Minor: sidebar hiện link user cho ketoan).`

#### `UAT-S1-08` — Admin tạo mới, chỉnh sửa tài khoản BQT và chặn trùng lặp / sai định dạng
- **Truy vết:** `US-SEC-01` AC 2, AC 4; `NFR-02` | **Ưu tiên:** `P0`
- **Điều kiện tiên quyết:** Đã đăng nhập bằng `admin` (`ROLE_ADMIN`).
- **Dữ liệu đầu vào:**
  - Lượt hợp lệ: Username `Ketoan_Uat01` *(kiểm tra chuẩn hóa lowercase)*, Họ tên `Nguyễn Văn UAT Mẫu`, Email `uat01@example.test`, SĐT `0911223344`, Vai trò `Kế toán` (`ROLE_ACCOUNTANT`), Mật khẩu `UatPass@123` / `UatPass@123`.
  - Lượt lỗi 1 (trùng username): `ketoan_uat01` với email mới `uat02@example.test`.
  - Lượt lỗi 2 (trùng email tài khoản): username `ketoan_uat02`, email `admin@example.test`.
  - Lượt lỗi 3 (SĐT sai định dạng): SĐT `09123` (5 chữ số) hoặc mật khẩu xác nhận không khớp.
- **Các bước thực hiện:**
  1. Mở **Quản lý tài khoản** (`/admin/users`), bấm **＋ Thêm tài khoản** (`/admin/users/new`).
  2. Nhập dữ liệu lượt hợp lệ, bấm **Tạo tài khoản**. Kiểm tra danh sách và dùng ô **Tìm tài khoản...** tìm `ketoan_uat01`.
  3. Bấm **＋ Thêm tài khoản** lần lượt thử các lượt lỗi 1, 2, 3.
  4. Tại dòng `ketoan_uat01`, bấm **Chỉnh sửa**, đổi Họ tên thành `Nguyễn Văn UAT Đã Sửa`, bấm **Lưu thay đổi**.
- **Kết quả kỳ vọng:**
  - Lượt hợp lệ tạo thành công kèm flash *"Tạo tài khoản thành công."*, username lưu dạng chữ thường `ketoan_uat01`, hiển thị đúng trong bảng, không lộ `password_hash` trong mã nguồn HTML.
  - Các lượt lỗi trùng username, trùng email, SĐT không đủ 10 số, hoặc 2 mật khẩu không khớp đều bị chặn và báo lỗi rõ ràng.
  - Sửa họ tên lưu thành công kèm flash *"Cập nhật tài khoản thành công."*
- **Kết quả thực chạy (`#P03`):** `[x] Pass  [ ] Fail` — *Ghi chú:* `Đạt (14/12/2026 23:06). Tạo, chặn trùng/sai định dạng và sửa tài khoản hoạt động đúng; không lộ password_hash.`

#### `UAT-S1-09` — Kích hoạt / Vô hiệu hóa tài khoản và xử lý flash error với ID không tồn tại
- **Truy vết:** `US-SEC-01` AC 3; `#P04` | **Ưu tiên:** `P0`
- **Điều kiện tiên quyết:** Tài khoản `ketoan_uat01` đã được tạo từ `UAT-S1-08` và đang đăng nhập bằng `admin`.
- **Dữ liệu đầu vào:** Tài khoản `ketoan_uat01` / `UatPass@123`; đường dẫn ID không tồn tại `/admin/users/99999/edit`.
- **Các bước thực hiện:**
  1. Tại `/admin/users`, ở dòng `ketoan_uat01`, bấm nút **Vô hiệu hóa** và xác nhận hộp thoại.
  2. Mở cửa sổ ẩn danh, thử đăng nhập bằng `ketoan_uat01` / `UatPass@123`.
  3. Quay lại phiên `admin`, bấm nút **Kích hoạt** lại cho `ketoan_uat01`; sau đó đăng nhập lại bằng `ketoan_uat01` / `UatPass@123` ở cửa sổ ẩn danh.
  4. Trên phiên `admin`, truy cập trực tiếp URL `http://127.0.0.1:8080/admin/users/99999/edit`.
- **Kết quả kỳ vọng:**
  - Khi vô hiệu hóa: trạng thái đổi sang **Đã vô hiệu hóa**, có flash *"Cập nhật trạng thái tài khoản thành công."*; cửa sổ ẩn danh bị chặn đăng nhập.
  - Khi kích hoạt lại: trạng thái đổi sang **Đang hoạt động**; cửa sổ ẩn danh đăng nhập thành công vào `/admin/apartments`.
  - Khi truy cập `/admin/users/99999/edit`: trình duyệt được redirect về `/admin/users` kèm thông báo flash lỗi (`errorMessage`), **không** trả trang JSON 400 hay trang lỗi Whitelabel.
- **Kết quả thực chạy (`#P03`):** `[x] Pass  [ ] Fail` — *Ghi chú:* `Đạt luồng nghiệp vụ (14/12/2026). Vô hiệu hóa -> chặn login -> kích hoạt -> login thành công; /admin/users/99999/edit redirect /admin/users kèm flash lỗi (BUG-03: thông báo tiếng Anh "Account does not exist.").`

---

### Nhóm C: Quản lý Danh mục Căn hộ 30 tầng (`US-001` AC 1–2, `RAW-001`)

#### `UAT-S1-10` — Thêm mới căn hộ đủ các loại hình hợp lệ và lọc danh sách theo tầng
- **Truy vết:** `US-001` AC 1, `RAW-001` | **Ưu tiên:** `P1`
- **Điều kiện tiên quyết:** Đã đăng nhập bằng `admin` hoặc `ketoan`; đang ở `/admin/apartments`.
- **Dữ liệu đầu vào:**
  - Căn 1: Mã `k.102` *(kiểm tra tự chuẩn hóa thành `K.102`)*, Tầng `1`, Diện tích `45.00`, Loại `Kiot`, Mô tả `Kiot tầng 1 UAT`.
  - Căn 2: Mã `P.1205`, Tầng `12`, Diện tích `75.50`, Loại `Căn hộ ở`, Mô tả `Căn hộ 2PN UAT`.
  - Căn 3: Mã `PH.3002`, Tầng `30`, Diện tích `250.00`, Loại `Penthouse`, Mô tả `Penthouse tầng 30 UAT`.
- **Các bước thực hiện:**
  1. Bấm **＋ Thêm căn hộ** (`/admin/apartments/new`), lần lượt nhập và bấm **Tạo căn hộ** cho 3 căn trên.
  2. Tại `/admin/apartments`, nhập `6` vào ô **Nhập số tầng (1–30)** và bấm **Lọc danh sách**.
  3. Bấm **Xóa bộ lọc**, sau đó quay lại **Tổng quan** (`/admin/dashboard` bằng `admin`) kiểm tra số liệu cập nhật.
- **Kết quả kỳ vọng:**
  - Cả 3 căn được lưu thành công, hiển thị đúng mã viết hoa (`K.102`, `P.1205`, `PH.3002`), diện tích thập phân chuẩn (`75.50 m²`, `250.00 m²`), trạng thái mặc định **Còn trống**.
  - Lọc tầng `6` chỉ hiển thị 2 căn tầng 6 (`P.601` — `RESIDENTIAL` và `P.602` — `COMMERCIAL`), thẻ bộ lọc hiển thị **Tầng 6**.
  - Trên Dashboard, **Tổng số căn hộ** tăng thêm `3` (`10`), **Còn trống** tăng thêm `3` (`7`).
- **Kết quả thực chạy (`#P03`):** `[x] Pass  [ ] Fail` — *Ghi chú:* `Đạt (14/12/2026). Tạo K.102, P.1205, PH.3002; lọc tầng 6 chỉ hiện P.601 & P.602; Dashboard cập nhật 10 tổng / 3 sử dụng / 7 trống.`

#### `UAT-S1-11` — Kiểm chứng quy tắc 04/11/2026: Loại mặt bằng độc lập với số tầng
- **Truy vết:** `US-001` AC 1, `RAW-001`, Quyết định `04/11/2026` (`TC_APT_DT_05`) | **Ưu tiên:** `P1`
- **Điều kiện tiên quyết:** Đã đăng nhập bằng `admin` hoặc `ketoan`. *(Kịch bản này thay thế Kịch bản 11 cũ từng chặn Penthouse tầng 1 / Kiot tầng 30.)*
- **Dữ liệu đầu vào:** Mã `P.109`, Tầng `1`, Diện tích `110.00`, Loại `Penthouse` (`PENTHOUSE`).
- **Các bước thực hiện:**
  1. Mở `/admin/apartments/new`.
  2. Nhập Mã căn `P.109`, Tầng `1`, Diện tích `110.00`, Loại mặt bằng **Penthouse**, bấm **Tạo căn hộ**.
- **Kết quả kỳ vọng:**
  - Hệ thống **chấp nhận và lưu thành công** `P.109` tại Tầng 1 với loại `PENTHOUSE`; không phát sinh lỗi xung đột tầng–loại.
- **Kết quả thực chạy (`#P03`):** `[x] Pass  [ ] Fail` — *Ghi chú:* `Đạt (14/12/2026). Tạo P.109 (Tầng 1, 110.00 m², PENTHOUSE) thành công theo quyết định 04/11/2026.`

#### `UAT-S1-12` — Kiểm tra giá trị biên: Chặn diện tích `<= 0` và số tầng ngoài dải `1–30`
- **Truy vết:** `US-001` AC 2, `RAW-001`, Bất biến 2 (`R2`, `R3`) | **Ưu tiên:** `P1`
- **Điều kiện tiên quyết:** Đang ở `/admin/apartments/new`.
- **Dữ liệu đầu vào:**
  - Ca biên 1 (diện tích bằng 0): `P.801`, Tầng `8`, Diện tích `0`, Loại `Căn hộ ở`.
  - Ca biên 2 (diện tích âm): `P.801`, Tầng `8`, Diện tích `-50.5`, Loại `Căn hộ ở`.
  - Ca biên 3 (tầng `< 1`): `P.001`, Tầng `0`, Diện tích `60`, Loại `Kiot`.
  - Ca biên 4 (tầng `> 30`): `P.3101`, Tầng `31`, Diện tích `180`, Loại `Penthouse`.
- **Các bước thực hiện:**
  1. Lần lượt nhập từng ca biên 1 → 4 vào form **Thêm căn hộ mới** và bấm **Tạo căn hộ**.
  2. Quan sát thông báo lỗi dưới từng trường nhập và kiểm tra danh sách `/admin/apartments`.
- **Kết quả kỳ vọng:**
  - Cả 4 ca đều bị chặn lưu ở phía server, hiển thị thông báo lỗi đỏ ngay tại trường vi phạm (`areaSqm` / `floorNumber`), và giữ lại dữ liệu form để người dùng sửa.
  - Không có bản ghi `P.801`, `P.001`, `P.3101` nào xuất hiện trong danh sách căn hộ hoặc DB.
- **Kết quả thực chạy (`#P03`):** `[x] Pass  [ ] Fail` — *Ghi chú:* `Đạt (14/12/2026). Cả 4 ca biên (0, -50.5, tầng 0, tầng 31) đều bị chặn; không phát sinh bản ghi P.801, P.001, P.3101.`

#### `UAT-S1-13` — Chặn tạo căn hộ trùng mã phòng (không phân biệt hoa/thường và khoảng trắng)
- **Truy vết:** `US-001` AC 2, `RAW-001` (`R1`) | **Ưu tiên:** `P1`
- **Điều kiện tiên quyết:** Căn hộ `P.601` đã tồn tại trong seed data.
- **Dữ liệu đầu vào:** Mã căn hộ `  p.601  `, Tầng `6`, Diện tích `80.00`, Loại `Căn hộ ở`.
- **Các bước thực hiện:**
  1. Mở `/admin/apartments/new`, nhập dữ liệu trên, bấm **Tạo căn hộ**.
- **Kết quả kỳ vọng:**
  - Hệ thống chuẩn hóa trim + uppercase thành `P.601`, phát hiện trùng lặp, chặn lưu và hiển thị lỗi dưới trường **Mã căn hộ** (`roomNumber`).
  - Dữ liệu gốc của `P.601` (`75.50 m²`) không bị ghi đè.
- **Kết quả thực chạy (`#P03`):** `[x] Pass  [ ] Fail` — *Ghi chú:* `Đạt chặn trùng (14/12/2026). "  p.601  " bị server từ chối tại trường roomNumber, giữ nguyên P.601 (75.50 m²); ghi nhận BUG-03 ("Room number already exists.").`

#### `UAT-S1-14` — Chỉnh sửa thông tin căn hộ và cập nhật trạng thái `VACANT` / `OCCUPIED`
- **Truy vết:** `US-001` AC 1, AC 2; `RAW-001` | **Ưu tiên:** `P1`
- **Điều kiện tiên quyết:** Căn hộ `K.102` đã được tạo ở `UAT-S1-10` (trạng thái `Còn trống`).
- **Dữ liệu đầu vào:** Diện tích mới `48.25`, Trạng thái `Đang sử dụng` (`OCCUPIED`), Mô tả `Đã cập nhật diện tích UAT`.
- **Các bước thực hiện:**
  1. Tại `/admin/apartments`, ở dòng `K.102`, bấm **Chỉnh sửa**.
  2. Cập nhật Diện tích, Trạng thái, Mô tả theo dữ liệu trên và bấm **Lưu thay đổi**.
  3. Kiểm tra lại dòng `K.102` trên bảng danh sách và số thẻ **Đang sử dụng** trên `/admin/dashboard`.
- **Kết quả kỳ vọng:**
  - Lưu thành công, redirect về `/admin/apartments` kèm thông báo thành công.
  - Bảng hiển thị `48.25 m²` và nhãn trạng thái **Đang sử dụng**; số căn đang sử dụng trên Dashboard tăng thêm `1`.
- **Kết quả thực chạy (`#P03`):** `[x] Pass  [ ] Fail` — *Ghi chú:* `Đạt (14/12/2026). Sửa K.102 thành 48.25 m² và OCCUPIED; Dashboard cập nhật 11 tổng / 4 sử dụng / 7 trống (BUG-03: flash tiếng Anh).`

---

### Nhóm D: Hồ sơ Chủ hộ & Lịch sử Chủ hộ (`BA-03`, `US-001` AC 3–4, `RAW-002`)

#### `UAT-S1-15` — Xem hồ sơ chủ hộ hiện tại và lịch sử snapshot sẵn có trên căn `P.601`
- **Truy vết:** `US-001` AC 3, `RAW-002`, `BA-03` | **Ưu tiên:** `P1`
- **Điều kiện tiên quyết:** Đã đăng nhập bằng `admin` hoặc `ketoan`; dữ liệu mẫu có sẵn lịch sử `HK-BM-00601`.
- **Dữ liệu đầu vào:** Căn hộ `P.601`.
- **Các bước thực hiện:**
  1. Tại `/admin/apartments`, ở dòng `P.601`, bấm **Hộ cư dân** (`/admin/apartments/{id}/household`).
  2. Kiểm tra thẻ **CHỦ HỘ HIỆN TẠI** và bảng **Lịch sử chủ hộ**.
- **Kết quả kỳ vọng:**
  - Thẻ **CHỦ HỘ HIỆN TẠI** hiển thị `Trần Lan Mẫu`, CCCD `000000000002`, SĐT `0900000002`, Email `lan@example.test`.
  - Bảng **Lịch sử chủ hộ** hiển thị đầy đủ 2 mốc:
    1. **Gán chủ hộ lần đầu** (`Chưa có chủ hộ trước` → `Nguyễn An Mẫu`, `000000000001`).
    2. **Thay chủ hộ** (`Nguyễn An Mẫu` → `Trần Lan Mẫu`), kèm thời gian và mã người thực hiện.
- **Kết quả thực chạy (`#P03`):** `[x] Pass  [ ] Fail` — *Ghi chú:* `Đạt (14/12/2026). P.601 hiện Trần Lan Mẫu và 2 mốc lịch sử từ Nguyễn An Mẫu -> Trần Lan Mẫu.`

#### `UAT-S1-16` — Tra cứu CCCD và gán chủ hộ lần đầu cho căn trống `P.701`
- **Truy vết:** `US-001` AC 3, AC 4; `RAW-002`; `BA-03` | **Ưu tiên:** `P1`
- **Điều kiện tiên quyết:** Căn hộ `P.701` chưa có hộ gia đình (`Chưa có chủ hộ`).
- **Dữ liệu đầu vào:** Số CCCD `001090000701`, Họ tên `Vũ Minh Mẫu`, SĐT `0988000701`, Email `minh701@example.test`, Ngày chuyển vào `2026-12-01`.
- **Các bước thực hiện:**
  1. Tại `/admin/apartments`, ở dòng `P.701`, bấm **Hộ cư dân**.
  2. Nhập `001090000701` vào ô **Số CCCD**, bấm **Tra cứu CCCD**.
  3. Quan sát thông báo chưa có hồ sơ cũ, điền tiếp Họ và tên, Số điện thoại, Email, Ngày chuyển vào `2026-12-01`, rồi bấm **Lưu thông tin**.
- **Kết quả kỳ vọng:**
  - Sau khi bấm **Tra cứu CCCD**, hệ thống báo chưa tìm thấy hồ sơ tồn tại để người dùng nhập hồ sơ mới.
  - Sau khi bấm **Lưu thông tin**, hệ thống lưu thành công (flash thành công), thẻ **CHỦ HỘ HIỆN TẠI** hiển thị `Vũ Minh Mẫu` (`001090000701`, `0988000701`).
  - Bảng **Lịch sử chủ hộ** tự động có 1 dòng **Gán chủ hộ lần đầu** (`Chưa có chủ hộ trước` → snapshot `Vũ Minh Mẫu`) kèm mã người thực hiện đúng tài khoản đang đăng nhập.
- **Kết quả thực chạy (`#P03`):** `[x] Pass  [ ] Fail` — *Ghi chú:* `Đạt (14/12/2026). Tra cứu 001090000701 báo chưa có hồ sơ; lưu Vũ Minh Mẫu sinh dòng Gán chủ hộ lần đầu (actor 1); ghi nhận BUG-03 (thông báo tiếng Anh).`

#### `UAT-S1-17` — Chặn khai báo chủ hộ sai định dạng CCCD (12 chữ số) và SĐT (10 chữ số)
- **Truy vết:** `US-001` AC 4, `RAW-002`, `BA-03`, Bất biến 3 | **Ưu tiên:** `P1`
- **Điều kiện tiên quyết:** Mở trang **Hộ cư dân** của một căn chưa có hộ (VD: `K.101`).
- **Dữ liệu đầu vào:**
  - Lượt 1 (CCCD 11 chữ số): CCCD `00109000011`, Họ tên `Nguyễn Sai Mẫu`, SĐT `0988000101`, Ngày chuyển vào `2026-12-01`.
  - Lượt 2 (CCCD có chữ cái): CCCD `00109000012A`, SĐT `0988000101`.
  - Lượt 3 (SĐT 9 chữ số / chứa chữ): CCCD `001090000199`, SĐT `098800010` (9 số).
  - Lượt 4 (thiếu Ngày chuyển vào khi gán lần đầu): CCCD `001090000199`, SĐT `0988000199`, để trống `Ngày chuyển vào`.
- **Các bước thực hiện:**
  1. Lần lượt nhập từng lượt 1 → 4 trên form **Gán chủ hộ lần đầu** (`novalidate` kiểm tra thẳng validation server) và bấm **Lưu thông tin**.
- **Kết quả kỳ vọng:**
  - Cả 4 lượt đều bị chặn lưu; lỗi hiển thị ngay dưới các trường tương ứng (`headPerson.nationalId`, `headPerson.phone`, `movedInDate`).
  - Căn `K.101` vẫn ở trạng thái **Chưa có chủ hộ**, không phát sinh bản ghi rác trong `households` hay `household_head_history`.
- **Kết quả thực chạy (`#P03`):** `[x] Pass  [ ] Fail` — *Ghi chú:* `Đạt (14/12/2026). Chặn cả 4 lượt sai (CCCD 11 số, CCCD có chữ, SĐT 9 số, trống ngày chuyển vào); K.101 giữ nguyên Chưa có chủ hộ.`

#### `UAT-S1-18` — Thay chủ hộ mới và xác minh bảo toàn lịch sử snapshot (không xóa cứng)
- **Truy vết:** `US-001` AC 3, AC 4; `RAW-002`; `BA-03` | **Ưu tiên:** `P1`
- **Điều kiện tiên quyết:** Căn hộ `P.602` đang có chủ hộ `Lê Bình Mẫu` (`000000000003`, có bản ghi cư trú `HEAD` trong `residents`).
- **Dữ liệu đầu vào:**
  - Trường hợp chọn hồ sơ mới: CCCD `001090000602`, Họ tên `Đỗ Thị Lan Mẫu`, SĐT `0988000602`, Email `lan602@example.test`, **Quan hệ mới của chủ hộ cũ** = `Vợ/chồng` (`SPOUSE`).
  - *(Kiểm tra thêm nhánh tra cứu hồ sơ đã có)*: thử nhập CCCD `000000000001` (`Nguyễn An Mẫu`) và bấm **Tra cứu CCCD** để xác nhận hiển thị checkbox **Xác nhận sử dụng hồ sơ đã tồn tại**.
- **Các bước thực hiện:**
  1. Mở `/admin/apartments/{id P.602}/household`.
  2. Thử bấm **Tra cứu CCCD** với `000000000001`, xác nhận hiển thị hộp xác nhận hồ sơ đã tồn tại.
  3. Nhập lại thông tin hồ sơ mới `001090000602` (`Đỗ Thị Lan Mẫu`), chọn **Quan hệ mới của chủ hộ cũ** là **Vợ/chồng**, bấm **Lưu thông tin**.
- **Kết quả kỳ vọng:**
  - Thẻ **CHỦ HỘ HIỆN TẠI** đổi sang `Đỗ Thị Lan Mẫu` (`001090000602`).
  - Bảng **Lịch sử chủ hộ** giữ nguyên dòng gán ban đầu và bổ sung dòng **Thay chủ hộ** với `Chủ hộ trước` = snapshot `Lê Bình Mẫu` (`000000000003`, `0900000003`) và `Chủ hộ mới` = snapshot `Đỗ Thị Lan Mẫu`.
  - Trong PostgreSQL, bản ghi `residents` của `Lê Bình Mẫu` được cập nhật quan hệ sang `SPOUSE` trong cùng giao dịch (không vi phạm trigger `trg_residents_head`).
- **Kết quả thực chạy (`#P03`):** `[x] Pass  [ ] Fail` — *Ghi chú:* `Đạt (14/12/2026). Tra cứu 000000000001 hiện checkbox xác nhận; thay chủ hộ P.602 sang Đỗ Thị Lan Mẫu giữ nguyên snapshot Lê Bình Mẫu và cập nhật residents sang SPOUSE.`

#### `UAT-S1-19` — Cập nhật hồ sơ chủ hộ hiện tại và đối chiếu tính bất biến của snapshot cũ
- **Truy vết:** `US-001` AC 3, AC 4; `RAW-002`; `BA-03` | **Ưu tiên:** `P1`
- **Điều kiện tiên quyết:** Tiếp nối căn `P.701` (đã có chủ hộ `Vũ Minh Mẫu`, SĐT `0988000701`, Email `minh701@example.test` từ `UAT-S1-16`).
- **Dữ liệu đầu vào:** Đổi SĐT sang `0988999701`, Email sang `minh701.moi@example.test`.
- **Các bước thực hiện:**
  1. Tại `/admin/apartments/{id P.701}/household`, bấm **Sửa hồ sơ chủ hộ** (`?editProfile=true`).
  2. Cập nhật Số điện thoại và Email mới, bấm **Lưu thông tin**.
  3. Đối chiếu thẻ **CHỦ HỘ HIỆN TẠI** với 2 dòng trong bảng **Lịch sử chủ hộ**.
- **Kết quả kỳ vọng:**
  - Thẻ **CHỦ HỘ HIỆN TẠI** hiển thị SĐT mới `0988999701` và Email mới `minh701.moi@example.test`.
  - Bảng **Lịch sử chủ hộ** thêm 1 dòng **Cập nhật hồ sơ** (`PROFILE_UPDATED`) ghi rõ snapshot trước (`0988000701`) và snapshot sau (`0988999701`).
  - Dòng **Gán chủ hộ lần đầu** trước đó vẫn giữ nguyên snapshot SĐT cũ `0988000701` (chứng minh dữ liệu lịch sử là bất biến, không đọc đè từ hồ sơ hiện tại).
- **Kết quả thực chạy (`#P03`):** `[x] Pass  [ ] Fail` — *Ghi chú:* `Đạt (14/12/2026). Sửa SĐT/email trên P.701 thêm dòng Cập nhật hồ sơ; dòng Gán chủ hộ lần đầu trước đó vẫn giữ nguyên SĐT cũ 0988000701.`

---

### Nhóm E: Kiểm thử Phi chức năng (`NFR-01` – `NFR-04`)

#### `UAT-S1-NFR-01` — Thời gian phản hồi tải trang, lọc danh sách và tra cứu
- **Truy vết:** `NFR-01` | **Ưu tiên:** `P2`
- **Điều kiện tiên quyết:** Mở Chrome DevTools → tab **Network** (tắt cache).
- **Các bước thực hiện:**
  1. Tải lại `/admin/dashboard`, `/admin/users`, `/admin/apartments`, lọc `?floor=6`, mở `/admin/apartments/{id P.601}/household` và thực hiện `/lookup` CCCD.
  2. Ghi nhận thời gian phản hồi (TTFB / Finish) của từng thao tác.
- **Kết quả kỳ vọng:**
  - Toàn bộ thao tác chuyển trang, lọc và tra cứu hoàn thành trong `<= 3 giây` (mục tiêu khuyến nghị `<= 2 giây` trên localhost).
- **Kết quả thực chạy (`#P03`):** `[x] Pass  [ ] Fail` — *Thời gian đo lớn nhất:* `TTFB 93 ms / LCP 1400 ms (đạt <= 3000 ms)`

#### `UAT-S1-NFR-02` — Trải nghiệm giao diện tiếng Việt, Responsive & bảo vệ bí mật trên trình duyệt
- **Truy vết:** `NFR-02`, `NFR-04` | **Ưu tiên:** `P2`
- **Điều kiện tiên quyết:** Đã đăng nhập bằng `admin`.
- **Các bước thực hiện:**
  1. Kiểm tra lần lượt các màn hình `/login`, `/admin/dashboard`, `/admin/users`, `/admin/apartments`, `/admin/apartments/{id}/household`, `/admin/users/change-password` ở 2 độ phân giải: Desktop (`1440x900`) và Tablet (`768x1024`, bấm nút mở/đóng menu `☰`).
  2. Xem mã nguồn HTML (`View Page Source`) và tab Console của trình duyệt trên các trang trên.
- **Kết quả kỳ vọng:**
  - Giao diện sắc nét, không tràn ngang bất thường, nút **Đổi mật khẩu** và **Đăng xuất** hoạt động tốt trên cả Desktop và Tablet.
  - Console không có lỗi JavaScript chưa xử lý; HTML không chứa `passwordHash` hay chuỗi `$2a$10$...`; toàn bộ form `POST` đều có trường ẩn `_csrf`.
- **Kết quả thực chạy (`#P03`):** `[ ] Pass  [x] Fail` — *Ghi chú:* `Fail một phần (14/12/2026). Đạt Desktop 1440x900, 0 lỗi JS console, không lộ passwordHash/$2a$10$, mọi POST đều có _csrf. Không đạt Tablet 768x1024 (BUG-02 Major: tràn ngang, breakpoint 700px) và còn thông báo tiếng Anh (BUG-03 Major); ghi nhận thêm BUG-05 (Minor).`

#### `UAT-S1-NFR-03` — Đối soát nhật ký kiểm toán (`audit_logs`) và tính append-only sau phiên UAT
- **Truy vết:** `NFR-03`, `US-SEC-02` DoD 3, `US-001` DoD 3 | **Ưu tiên:** `P2`
- **Điều kiện tiên quyết:** Đã chạy xong các kịch bản Nhóm A → Nhóm D trên PostgreSQL.
- **Các bước thực hiện:**
  1. Truy vấn PostgreSQL bằng tài khoản ứng dụng `bluemoon_app`:
     ```sql
     SELECT id, user_id, action, entity_name, entity_id, created_at
     FROM audit_logs
     ORDER BY id DESC
     LIMIT 20;
     ```
  2. Đối chiếu các dòng mới phát sinh với các thao tác vừa chạy ở Nhóm A–D.
- **Kết quả kỳ vọng:**
  - Có đủ bản ghi kiểm toán cho đăng nhập thành công/thất bại, đổi mật khẩu, tạo/sửa/đổi trạng thái tài khoản, tạo/sửa căn hộ và gán/thay/sửa hồ sơ chủ hộ.
  - Cột `details` không chứa mật khẩu dạng rõ hay `password_hash`; toàn bộ thao tác thực hiện với đúng `user_id` tương ứng phiên đăng nhập.
- **Kết quả thực chạy (`#P03`):** `[x] Pass  [ ] Fail` — *Ghi chú:* `Đạt (14/12/2026). PostgreSQL ghi đủ 12 nhóm action (LOGIN_*, PASSWORD_CHANGE, USER, APARTMENT, HOUSEHOLD) đúng user_id/127.0.0.1; leaked_secret_rows = 0.`

---

## 5. KHUNG THỰC THI, THƯƠNG LƯỢNG & NGHIỆM THU (CHUẨN BỊ CHO BƯỚC 4–6 / `#P03`)

Phần này quy định quy chuẩn vận hành khi thực thi `#P03` (`docs/sprints/sprint-1/UAT_REPORT_SPRINT_1.md`):

### 5.1. Hướng dẫn thứ tự thực thi an toàn (Bước 4)
1. Khởi tạo PostgreSQL 17 sạch (`schema.sql` → `permissions.sql` → `seed_data.sql`) và kiểm tra số bản ghi mẫu trước khi chạy app.
2. Thực thi theo thứ tự: `UAT-S1-01` → `02` → `05` → `07` → `08` → `09` → `06` → `03` → `04` *(chạy khóa `ketoan` cuối Nhóm A để không cản trở các ca RBAC)* → Nhóm C (`10` → `14`) → Nhóm D (`15` → `19`) → Nhóm E (`NFR-01` → `03`).
3. Mọi kịch bản `Fail` phải chụp ảnh màn hình / lưu URL + dữ liệu nhập + log server để chuyển Dev tái hiện ngay.

### 5.2. Thang phân loại lỗi & quy tắc thương lượng kết quả (Bước 5)
| Mức độ lỗi | Định nghĩa | Quy tắc xử lý & thương lượng |
|---|---|---|
| **Blocker** | Sập ứng dụng, không đăng nhập được, mất dữ liệu, lỗ hổng vượt quyền RBAC hoặc không khóa sau 5 lần sai. | **Bắt buộc sửa ngay** và chạy lại toàn bộ nhóm kịch bản liên quan trước khi nghiệm thu. |
| **Critical** | Vi phạm AC chính (lưu được diện tích `<= 0`, mất lịch sử chủ hộ cũ, sai định dạng CCCD/SĐT vẫn lưu được). | **Bắt buộc sửa** trong Sprint 1 trước khi ký Chấp nhận chính thức. |
| **Major** | Lỗi thông báo chưa rõ ràng, lệch một phần trải nghiệm nhưng luồng chính vẫn đúng dữ liệu và bảo mật. | Hai bên (BA–Dev) thương lượng: vá ngay nếu `< 2h`, hoặc ghi nhận kèm cam kết hạn vá nếu áp dụng Chấp nhận có điều kiện. |
| **Minor** | Lỗi chính tả nhỏ, căn lề UI nhẹ không ảnh hưởng nghiệp vụ. | Ghi nhận vào Backlog sửa trong đợt tiếp theo. |

### 5.3. Ba mức quyết định nghiệm thu hệ thống (Bước 6)
Tại buổi chốt UAT Sprint 1, sau khi tổng hợp kết quả từ `UAT_REPORT_SPRINT_1.md` và `SPRINT_1_TEST_REPORT.md`, nhóm thống nhất 1 trong 3 quyết định và ghi nhận chữ ký xác nhận nội bộ (`PM-03` — Sơn):
1. **Chấp nhận chính thức (Accepted):** `0` lỗi Blocker/Critical, 100% kịch bản `P0`/`P1` đạt, đủ bằng chứng QA (`>= 85%` coverage) và PostgreSQL. Chuyển sang khóa sổ Sprint 1.
2. **Chấp nhận có điều kiện (Conditionally Accepted):** `0` lỗi Blocker/Critical; còn lỗi `Major`/`Minor` không cản trở vận hành và Dev cam kết thời hạn vá cụ thể trong Chặng 1.
3. **Từ chối & lặp lại UAT (Rejected — Re-test required):** Còn ít nhất 1 lỗi `Blocker`/`Critical` hoặc thiếu bằng chứng chạy PostgreSQL/Quality Gate. Đội Dev sửa lỗi và Khánh chạy lại UAT các kịch bản bị ảnh hưởng.
