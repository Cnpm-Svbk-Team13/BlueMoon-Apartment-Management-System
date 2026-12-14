# BÁO CÁO KẾT QUẢ KIỂM THỬ CHẤP NHẬN NGƯỜI DÙNG (UAT REPORT) — SPRINT 1
## Dự án: BlueMoon BFMS — Phần mềm Quản lý Chung cư BlueMoon
### Học phần: Nhập môn Công nghệ Phần mềm (IT3180) — Nhóm 13, SoICT / HUST

- **Mã phần việc:** `#P03` (`PM-S1-03` / `PM-02` + `BA-03`)
- **Ngày thực thi UAT:** `14/12/2026` (`22:16 – 23:32 GMT+7`)
- **Người thực thi & lập báo cáo:** Phạm Nam Khánh (TV1 — Điều phối Sprint / BA & UAT) *(kết hợp kiểm thử trình duyệt và đối soát PostgreSQL)*
- **Người kiểm tra & nghiệm thu nội bộ (`PM-03`):** Nguyễn Xuân Sơn (TV2 — Trưởng nhóm) — **`[ ] Chờ kiểm tra và ký xác nhận`**
- **Tài liệu kịch bản nguồn:** [UAT_SCENARIOS_SPRINT_1.md](UAT_SCENARIOS_SPRINT_1.md) (`#P02`)
- **Quy chuẩn đối chiếu:** [PROJECT_CONVENTIONS.md](../../PROJECT_CONVENTIONS.md) | [05_chi_tiet_us_va_acceptance_criteria.md](../../01_requirements_and_planning/05_chi_tiet_us_va_acceptance_criteria.md)

---

## 1. MÔI TRƯỜNG & ĐIỀU KIỆN THỰC THI THỰC TẾ (BƯỚC 4 UAT)

| Thành phần | Thông số thực tế khi chạy UAT |
|---|---|
| **Nhánh / Commit kiểm thử** | `docs/p02-uat-scenarios-sprint-1` (`328a12b`) trên nền mã nguồn `main` (`1dc4903`, gồm PR `#83` `2f51066` vá Dashboard, thống kê, flash error và nút Đổi mật khẩu trên `layout.html`) |
| **Nền tảng ứng dụng** | Java `25` LTS, Spring Boot `3.5.16`, Hibernate `6.6.53.Final` (`JPA_DDL_AUTO=validate`), chạy tại `http://127.0.0.1:8080` |
| **Cơ sở dữ liệu** | PostgreSQL `17.12` (Docker container `bluemoon-postgres`), khởi tạo từ [schema.sql](../../../database/schema.sql), [permissions.sql](../../../database/permissions.sql), [seed_data.sql](../../../database/seed_data.sql); ứng dụng kết nối bằng role `bluemoon_app` |
| **Trình duyệt & Khung hình** | Google Chrome (kèm Chrome DevTools Performance Trace / Console / Network); Desktop `1440x900` và Tablet `768x1024` (đối chiếu thêm `680x1024`) |
| **Dữ liệu kiểm thử** | 100% dữ liệu giả theo `seed_data.sql` (`admin`, `ketoan`, `thuquy`, `bqt_inactive`; 7 căn hộ mẫu ban đầu) và dữ liệu thử nghiệm mang hậu tố `Mẫu` / `UAT` / `@example.test` |

> **Ghi chú vận hành trong phiên chạy:** (1) Nền `main` tại `1dc4903` đã mở rộng `schema.sql` và `seed_data.sql` lên 14 bảng phục vụ Chặng 1–3, giữ nguyên toàn bộ 7 bảng và fixture Sprint 1. (2) Khi chạy `UAT-S1-09` → `19`, tài khoản mẫu `admin` được mở khóa và đặt lại về mật khẩu mẫu `Password@123` trên DB Docker cục bộ sau khi đã đổi mật khẩu ở bước trước; trên DB cũng có sẵn tài khoản thử nghiệm `ketoan_uat01` (`ROLE_ADMIN`) đã tạo trong phiên test trước đó.

---

## 2. TỔNG HỢP KẾT QUẢ KIỂM THỬ 22 KỊCH BẢN

| Nhóm kiểm thử | Ưu tiên | Tổng ca | Pass | Fail | Tỷ lệ Pass |
|---|:---:|:---:|:---:|:---:|:---:|
| **Nhóm A: Đăng nhập, Khóa 15p & Đổi mật khẩu** (`UAT-S1-01..06`) | `P0` | 6 | **6** | 0 | **100%** |
| **Nhóm B: Tài khoản BQT & Phân quyền RBAC** (`UAT-S1-07..09`) | `P0` | 3 | **3** | 0 | **100%** |
| **Nhóm C: Danh mục Căn hộ 30 tầng** (`UAT-S1-10..14`) | `P1` | 5 | **5** | 0 | **100%** |
| **Nhóm D: Hồ sơ Chủ hộ & Lịch sử `BA-03`** (`UAT-S1-15..19`) | `P1` | 5 | **5** | 0 | **100%** |
| **Nhóm E: Phi chức năng (`NFR-01`..`04`)** (`UAT-S1-NFR-01..03`) | `P2` | 3 | **2** | **1** *(Partial)* | **66.7%** |
| **TỔNG CỘNG SPRINT 1** | **P0–P2** | **22** | **21** | **1** | **95.5%** *(100% P0/P1)* |

### 2.1. Bảng kết quả chi tiết từng kịch bản

| Mã kịch bản | Tên kịch bản | Truy vết | Kết quả | Quan sát thực tế & Đối soát |
|:---:|---|---|:-:|:---|
| `UAT-S1-01` | Đăng nhập đúng vai trò & Dashboard | `US-SEC-02`, `US-001` | **Pass** | `admin` → `/admin` (Dashboard HTTP 200 hiện `7` tổng, `3` đang sử dụng, `4` trống); `ketoan` → `/admin/apartments`; `thuquy` → `/portal`; đăng xuất về `/login?logout`. *(Xem `BUG-04` về `portal/home.html`.)* |
| `UAT-S1-02` | Sai mật khẩu 1–4 lần / username không tồn tại | `US-SEC-02` AC 2–3 | **Pass** | Trả đúng lỗi chung tiếng Việt *"Tên đăng nhập hoặc mật khẩu không chính xác."*; nhập đúng `ketoan` sau lượt sai reset `failed_attempts = 0`. |
| `UAT-S1-03` | Sai lần thứ 5 khóa tạm 15 phút | `US-SEC-02` AC 2–3 | **Pass** | Nhập sai 5 lần trên `ketoan` ghi nhận `failed_attempts = 5` và `locked_until = now + 15 phút`; UI giữ nguyên lỗi chung. |
| `UAT-S1-04` | Chặn trong hạn khóa 15 phút & tự mở khóa | `US-SEC-02` AC 2 | **Pass** | Nhập đúng mật khẩu trong hạn khóa vẫn bị chặn và không gia hạn `locked_until`; sau 15 phút (`23:02`) `ketoan` đăng nhập lại thành công. |
| `UAT-S1-05` | Chặn tài khoản `is_active = false` | `US-SEC-01/02` | **Pass** | `bqt_inactive` / `Password@123` bị chặn kèm lỗi chung *"Tên đăng nhập hoặc mật khẩu không chính xác."* |
| `UAT-S1-06` | Đổi mật khẩu từ Master Layout | `US-SEC-02` AC 4, `#P05` | **Pass** | Nút **Đổi mật khẩu** trên `layout.html` mở đúng `/admin/users/change-password`; chặn đủ lượt sai, lưu BCrypt hợp lệ. *(Ghi nhận `BUG-04`: `portal/home.html` chưa có Topbar.)* |
| `UAT-S1-07` | Phân quyền RBAC & chặn chưa đăng nhập | `US-SEC-01` AC 1 | **Pass** | Chưa đăng nhập → `/login`; `thuquy` vào `/admin/users` & `/admin/apartments` bị chặn `403`; `ketoan` vào `/admin/apartments` OK nhưng vào `/admin/users` & `/admin/dashboard` bị chặn `403`. *(Ghi nhận `BUG-01`, `BUG-06`.)* |
| `UAT-S1-08` | Admin tạo/sửa tài khoản & chặn trùng/sai định dạng | `US-SEC-01` AC 2, 4 | **Pass** | Tạo, chặn trùng/sai định dạng và sửa họ tên tài khoản hoạt động đúng. |
| `UAT-S1-09` | Bật/tắt trạng thái & flash `/admin/users/99999/edit` | `US-SEC-01` AC 3, `#P04` | **Pass** | Xác nhận bật/tắt trạng thái trên `ketoan_uat01` & đủ chu trình chặn/mở login trên `ketoan`; `/admin/users/99999/edit` redirect về `/admin/users` kèm flash lỗi. *(Ghi nhận `BUG-03`: `"Account does not exist."` tiếng Anh.)* |
| `UAT-S1-10` | Thêm 3 loại căn hộ, lọc tầng & thống kê Dashboard | `US-001` AC 1, `RAW-001` | **Pass** | `k.102` chuẩn hóa `K.102` (`45.00 m²`, `KIOT`), `P.1205` (`75.50 m²`, `RESIDENTIAL`), `PH.3002` (`250.00 m²`, `PENTHOUSE`); lọc tầng 6 chỉ hiện `P.601` & `P.602`; Dashboard lên `10 / 3 / 7`. |
| `UAT-S1-11` | Loại mặt bằng độc lập số tầng (QĐ `04/11/2026`) | `US-001` AC 1, `RAW-001` | **Pass** | Thêm thành công `P.109` tại `Tầng 1` diện tích `110.00 m²` loại `PENTHOUSE`; không còn lỗi xung đột tầng–loại. |
| `UAT-S1-12` | Chặn biên diện tích `<= 0` & tầng ngoài `1–30` | `US-001` AC 2 | **Pass** | Cả 4 ca (`0`, `-50.5`, tầng `0`, tầng `31`) bị chặn phía client (`app.js`); không có bản ghi `P.801`, `P.001`, `P.3101` nào được lưu. |
| `UAT-S1-13` | Chặn trùng mã căn hộ (`  p.601  `) | `US-001` AC 2 | **Pass** | Server từ chối tại trường `roomNumber`, giữ nguyên `P.601` (`75.50 m²`). *(Ghi nhận `BUG-03`: `"Room number already exists."` tiếng Anh.)* |
| `UAT-S1-14` | Sửa căn hộ & đổi trạng thái `VACANT` → `OCCUPIED` | `US-001` AC 1–2 | **Pass** | Cập nhật `K.102` thành `48.25 m²`, **Đang sử dụng**; Dashboard cập nhật `11` tổng / `4` đang sử dụng / `7` còn trống. |
| `UAT-S1-15` | Xem chủ hộ & lịch sử snapshot sẵn có `P.601` | `US-001` AC 3, `BA-03` | **Pass** | Hiện `Trần Lan Mẫu` (`000000000002`, `0900000002`, `lan@example.test`) và 2 dòng lịch sử (`Gán chủ hộ lần đầu` `Nguyễn An Mẫu` → `Thay chủ hộ` `Trần Lan Mẫu`). |
| `UAT-S1-16` | Tra cứu CCCD & gán chủ hộ lần đầu `P.701` | `US-001` AC 3–4, `BA-03` | **Pass** | `/lookup` `001090000701` báo chưa có hồ sơ; lưu `Vũ Minh Mẫu` (`0988000701`, `2026-12-01`) tạo 1 dòng lịch sử **Gán chủ hộ lần đầu** (`actor = 1`). |
| `UAT-S1-17` | Chặn sai định dạng CCCD / SĐT / thiếu ngày vào | `US-001` AC 4, `BA-03` | **Pass** | Cả 4 ca sai (`00109000011`, `00109000012A`, SĐT `098800010`, trống `movedInDate`) bị chặn trên `K.101`; trạng thái giữ nguyên `Chưa có chủ hộ`. |
| `UAT-S1-18` | Thay chủ hộ mới & giữ snapshot cũ trên `P.602` | `US-001` AC 3–4, `BA-03` | **Pass** | `/lookup` `000000000001` hiện checkbox xác nhận `Nguyễn An Mẫu`; thay chủ hộ sang `Đỗ Thị Lan Mẫu` (`001090000602`) giữ snapshot `Lê Bình Mẫu` (`Thay chủ hộ`) và chuyển `residents.relationship_with_head = 'SPOUSE'`. |
| `UAT-S1-19` | Sửa hồ sơ chủ hộ & tính bất biến của snapshot cũ | `US-001` AC 3–4, `BA-03` | **Pass** | Sửa SĐT/email `Vũ Minh Mẫu` (`P.701`) thêm dòng **Cập nhật hồ sơ** (`0988000701` → `0988999701`); dòng **Gán chủ hộ lần đầu** trước đó vẫn giữ nguyên SĐT cũ `0988000701`. |
| `UAT-S1-NFR-01` | Thời gian phản hồi 5 màn hình chính (`<= 3000 ms`) | `NFR-01` | **Pass** | Chrome DevTools Trace: `/admin/dashboard` (TTFB `29 ms`, LCP `1400 ms`), `/admin/users` (`39 ms` / `656 ms`), `/admin/apartments` (`17 ms` / `493 ms`), `?floor=6` (`41 ms` / `1157 ms`), `P.601/household` (`93 ms` / `1139 ms`), CLS `0.00`. |
| `UAT-S1-NFR-02` | Tiếng Việt, Responsive, Console & CSRF/Security | `NFR-02`, `NFR-04` | **Fail (Partial)** | **Đạt:** Desktop `1440x900`, `0` lỗi runtime JS console, `0` rò rỉ `passwordHash`/`$2a$10$`, mọi form POST có `_csrf`. **Không đạt:** Tablet `768x1024` bị tràn ngang & ẩn nút `☰` (`BUG-02`); còn thông báo tiếng Anh (`BUG-03`). |
| `UAT-S1-NFR-03` | Đối soát `audit_logs` & toàn vẹn dữ liệu PostgreSQL | `NFR-03` | **Pass** | Ghi đủ 12 nhóm `action` (`LOGIN_SUCCESS`, `LOGIN_FAILURE`, `PASSWORD_CHANGE`, `CREATE_USER`, `TOGGLE_USER_STATUS`, `CREATE/UPDATE Apartment`, `ASSIGN_HEAD`, `REPLACE_HEAD`, `UPDATE_HEAD_PROFILE`, `household_head_history`); `leaked_secret_rows = 0`. |

---

## 3. BẰNG CHỨNG ĐỐI SOÁT CƠ SỞ DỮ LIỆU POSTGRESQL (SAU PHIÊN UAT)

Kết quả truy vấn trực tiếp trên container `bluemoon-postgres` (`PostgreSQL 17.12`, role `bluemoon_app`) ngay sau khi kết thúc phiên UAT trình duyệt:
- **Bảng `apartments`:** `total_apartments = 11`, `occupied_apartments = 4`, `vacant_apartments = 7` (khớp 100% số liệu trên `/admin/dashboard`).
- **Bảng `residents`:** Tổng `6` bản ghi; `Lê Bình Mẫu` (`P.602`) đã chuyển `relationship_with_head` từ `HEAD` sang `SPOUSE` trong cùng giao dịch thay chủ hộ (`UAT-S1-18`) mà không vi phạm constraint trigger `trg_residents_head`.
- **Bảng `household_head_history`:** Tổng `7` sự kiện (`4` dòng từ seed + `3` dòng mới: id `5` `P.701` `ASSIGNED` `0988000701`, id `6` `P.602` `REPLACED` `Lê Bình Mẫu` → `Đỗ Thị Lan Mẫu`, id `7` `P.701` `PROFILE_UPDATED` `0988000701` → `0988999701`; toàn bộ đều ghi `changed_by_user_id = 1`). Dòng id `5` giữ nguyên `prev/new_phone = 0988000701`, xác nhận snapshot bất biến.
- **Bảng `audit_logs`:** Tổng `127` bản ghi (`CREATE Apartment`: `4`, `UPDATE Apartment`: `1`, `ASSIGN_HEAD`: `1`, `REPLACE_HEAD`: `1`, `UPDATE_HEAD_PROFILE`: `1`, `CREATE_USER`: `1`, `TOGGLE_USER_STATUS`: `4`, `PASSWORD_CHANGE`: `1`, `LOGIN_SUCCESS`: `17`, `LOGIN_FAILURE`: `92`, cộng `4` dòng seed lịch sử), `ip_address = 127.0.0.1`, `leaked_secret_rows = 0`.

---

## 4. BƯỚC 5: NHẬT KÝ LỖI (BUG LOG) & THƯƠNG LƯỢNG KẾT QUẢ KIỂM THỬ

### 4.1. Danh sách lỗi phát hiện (`0 Blocker`, `0 Critical`, `2 Major`, `4 Minor`)

| Mã lỗi | Kịch bản / Truy vết | Mức độ | Mô tả lỗi & Bối cảnh tái hiện | Phụ trách sửa | Trạng thái |
|:---:|---|:---:|---|:---:|:---:|
| **`BUG-01`** | `UAT-S1-07` / `NFR-04` | `Minor` | Khi `thuquy`/`ketoan` truy cập route không có quyền, server chặn đúng HTTP `403` nhưng chưa có trang lỗi tiếng Việt (`templates/error/403.html`), hiển thị *Whitelabel Error Page* mặc định. | Đ.Anh / Hoà | Open |
| **`BUG-02`** | `UAT-S1-NFR-02` / `NFR-04` | `Major` | Tại độ phân giải Tablet `768x1024`, sidebar không thu gọn do breakpoint CSS/JS đang đặt `max-width: 700px` thay vì `>= 768px`, gây tràn ngang trên `/admin/dashboard`, `/admin/users`, `/admin/apartments` và ẩn nút menu `☰` *(ở `680x1024` nút `☰` hoạt động bình thường)*. | Đ.Anh | Open |
| **`BUG-03`** | `UAT-S1-09`, `13`, `14`, `16`, `NFR-02` / `NFR-04` | `Major` | Một số thông báo flash/validation phía server vẫn dùng tiếng Anh (`"Account does not exist."`, `"Room number already exists."`, `"Apartment created successfully."`, `"Apartment updated successfully."`, `"No existing person was found. Enter a new profile."`, `"Household head information saved."`); cột loại căn ở `/admin/apartments` hiện mã enum (`KIOT`, `RESIDENTIAL`...) và tiêu đề trang tổng quan ghi `"Dashboard"`. | Sơn / Hoà / Đ.Anh | Open |
| **`BUG-04`** | `UAT-S1-01`, `06` / `NFR-04` | `Minor` | Trang khung `portal/home.html` (điểm vào mặc định của `ROLE_CASHIER` ở Sprint 1) chưa gắn `layout.html` nên thiếu nút **Đổi mật khẩu** và **Đăng xuất**. | Đ.Anh | Open |
| **`BUG-05`** | `UAT-S1-NFR-02` / `NFR-04` | `Minor` | Các form `POST` dùng `th:action` đồng thời khai báo thêm thẻ `<input type="hidden" name="_csrf">` thủ công nên sinh 2 input `_csrf` trùng nhau (`/logout`, `/admin/users/{id}/status`, `/admin/users/change-password`); ô tìm kiếm `input[data-user-search]` trên `/admin/users` thiếu `id`/`name`. | Đ.Anh | Open |
| **`BUG-06`** | `UAT-S1-07` / `NFR-04` | `Minor` | Thanh sidebar vẫn hiển thị liên kết **Quản lý tài khoản** (`/admin/users`) với tài khoản `ROLE_ACCOUNTANT` dù backend đã chặn `403`. | Đ.Anh | Open |

*(Ghi chú quan sát phụ khi test `UAT-S1-16`/`18`: trên `P.701` và `P.602` sau khi gán/thay chủ hộ thành công, form **Thay chủ hộ** ẩn ô chọn `Quan hệ mới của chủ hộ cũ` do chủ hộ mới vừa tạo chưa có dòng `residents` kèm theo ở Sprint 1 — hành vi này phù hợp ràng buộc Sprint 1 và sẽ được tích hợp đầy đủ cùng phân hệ Nhân khẩu `US-002` ở Chặng 1.)*

### 4.2. Nội dung thương lượng giữa BA (TV1) và Nhóm phát triển (TV2, TV3, TV4)
- **Đánh giá mức độ ảnh hưởng:** Không có lỗi `Blocker` hoặc `Critical`. Toàn bộ 19 kịch bản nghiệp vụ cốt lõi và bảo mật (`US-SEC-01`, `US-SEC-02`, `US-001`, `BA-03`) cùng đối soát PostgreSQL (`NFR-03`) và hiệu năng (`NFR-01`) đều đạt `100%`.
- **Phương án khắc phục thống nhất dự kiến:**
  1. Đưa **`BUG-02`** (nâng breakpoint responsive lên `>= 768px`) và **`BUG-03`** (Việt hóa thông báo server + nhãn loại căn) vào đợt vá lỗi ngay đầu **Chặng 1 (`v0.2`)** khi Đức Anh/Hoà/Sơn hoàn thiện giao diện và controller phân hệ Cư dân.
  2. Xử lý các lỗi `Minor` (`BUG-01`, `BUG-04`, `BUG-05`, `BUG-06`) song song cùng việc cập nhật `layout.html` và màn hình Thu ngân/Cư dân ở Chặng 1–2.

---

## 5. BƯỚC 6: ĐỀ XUẤT QUYẾT ĐỊNH NGHIỆM THU & CÁC ĐIỀU KIỆN CÒN LẠI

### 5.1. Đề xuất kết quả UAT từ BA / UAT (Phạm Nam Khánh — TV1)
- **Đề xuất:** **Chấp nhận có điều kiện (Conditionally Accepted)** đối với phần kiểm thử chấp nhận người dùng Sprint 1.
- **Căn cứ:** `0` lỗi Blocker, `0` lỗi Critical, `19/19` ca ưu tiên `P0`/`P1` Pass, `NFR-01` & `NFR-03` Pass; 2 lỗi `Major` (`BUG-02`, `BUG-03`) và 4 lỗi `Minor` chỉ thuộc giao diện/ngôn ngữ hiển thị (`NFR-04`), không làm sai lệch dữ liệu tài chính/cư trú hay lỗ hổng bảo mật.

### 5.2. Giới hạn & hạng mục cần đủ để khóa sổ Sprint 1 theo [PROJECT_CONVENTIONS.md](../../PROJECT_CONVENTIONS.md)
Báo cáo UAT này chỉ xác nhận kết quả **kiểm thử chấp nhận trên giao diện & PostgreSQL**. Để đóng hoàn toàn Sprint 1 cần hoàn tất thêm:
1. **Báo cáo kiểm thử tự động (`#P06`, `#P07` — TV5 Huy):** Nộp `docs/sprints/sprint-1/SPRINT_1_TEST_REPORT.md` kèm kết quả chạy `./mvnw --batch-mode --no-transfer-progress clean verify -Psprint1-quality` (`Service + Controller` line coverage `>= 85%`) và `Sprint1PostgresTest`.
2. **Xác nhận nghiệm thu nội bộ (`PM-03` — TV2 Sơn):** Kiểm tra đối chiếu báo cáo UAT này, `SPRINT_1_TEST_REPORT.md`, cam kết thời hạn vá `BUG-02`/`BUG-03`, và ký xác nhận bên dưới.

### 5.3. Khung xác nhận nghiệm thu nội bộ (`PM-03`)
- **Người lập báo cáo UAT (TV1 — Khánh):** Đã thực thi và tổng hợp kết quả ngày `14/12/2026`.
- **Trưởng nhóm xác nhận nghiệm thu nội bộ (`PM-03` — TV2 Sơn):**
  - Quyết định: `[ ] Chấp nhận chính thức`  `[ ] Chấp nhận có điều kiện (kèm hạn vá BUG-02, BUG-03)`  `[ ] Từ chối`
  - Ngày xác nhận & Ghi chú: `____________________`
