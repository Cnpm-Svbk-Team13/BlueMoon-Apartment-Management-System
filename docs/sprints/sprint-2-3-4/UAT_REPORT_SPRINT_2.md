# BÁO CÁO KẾT QUẢ KIỂM THỬ CHẤP NHẬN NGƯỜI DÙNG (UAT REPORT) — SPRINT 2 (CHẶNG 1)
## Dự án: BlueMoon BFMS — Phần mềm Quản lý Chung cư BlueMoon
### Học phần: Nhập môn Công nghệ Phần mềm (IT3180) — Nhóm 13, SoICT / HUST

- **Mã phần việc:** `#P18` (`BA-S2-01` / GitHub Issue `#103`)
- **Ngày thực thi UAT:** `17/12/2026` (`15:18 – 15:30 GMT+7`)
- **Người thực thi & lập báo cáo:** Phạm Nam Khánh (TV1 — Điều phối Sprint / BA & UAT) *(kết hợp kiểm thử trình duyệt Chrome, đối soát tệp `.xlsx`/`.pdf` và PostgreSQL 17)*
- **Người kiểm tra & nghiệm thu nội bộ (`PM-03`):** Nguyễn Xuân Sơn (TV2 — Trưởng nhóm) — **`[ ] Chờ kiểm tra và ký xác nhận`**
- **Tài liệu kịch bản nguồn:** [UAT_SCENARIOS_SPRINT_2.md](UAT_SCENARIOS_SPRINT_2.md)
- **Quy chuẩn đối chiếu:** [PROJECT_CONVENTIONS.md](../../PROJECT_CONVENTIONS.md) | [05_chi_tiet_us_va_acceptance_criteria.md](../../01_requirements_and_planning/05_chi_tiet_us_va_acceptance_criteria.md)

---

## 1. MÔI TRƯỜNG & ĐIỀU KIỆN THỰC THI THỰC TẾ (BƯỚC 4 UAT)

| Thành phần | Thông số thực tế khi chạy UAT |
|---|---|
| **Nhánh / Commit kiểm thử** | `docs/p18-uat-sprint-2` tách từ `main` tại `c573794` (đã gồm đủ `#P11`–`#P17` cho phân hệ Nhân khẩu, Cư trú & Xuất báo cáo; đồng thời gồm `#P24` và `#P34` vừa merge) |
| **Nền tảng ứng dụng** | Java `25` LTS, Spring Boot `3.5.16`, Hibernate `6.6.53.Final` (`JPA_DDL_AUTO=validate`), chạy tại `http://127.0.0.1:8080` |
| **Cơ sở dữ liệu** | PostgreSQL `17.12` (Docker container `bluemoon-postgres`), nạp sạch mới 14 bảng từ [schema.sql](../../../database/schema.sql), [permissions.sql](../../../database/permissions.sql), [seed_data.sql](../../../database/seed_data.sql); ứng dụng kết nối qua role `bluemoon_app` |
| **Trình duyệt & Khung hình** | Google Chrome (kèm Chrome DevTools Performance Trace / Console / Network); Desktop `1440x900` và Tablet `768x1024` |
| **Dữ liệu & Tệp kiểm thử** | 100% dữ liệu giả theo `seed_data.sql` (`6` nhân khẩu mẫu ban đầu) + hồ sơ thử `Nguyễn Minh UAT`, `Bé An UAT`; bộ tệp thử tổng hợp ngoài repo (`valid-cccd-front.png`, `valid-contract.pdf`, `fake-image.jpg`, `invalid-note.txt`, `oversize-photo.jpg`) |

> **Ghi chú về phương thức thực thi `UAT-S2-10` & `UAT-S2-11`:** Công cụ tự động `upload_file` của Chrome MCP bị chặn quyền truy cập thư mục fixture cục bộ ngoài workspace root (`Access denied`), do đó thao tác gửi `multipart/form-data` lên `POST /admin/residents/7/documents` đã được thực thi trực tiếp vào máy chủ Spring Boot + PostgreSQL thật qua phiên `admin` có `_csrf`, sau đó **mở lại `/admin/residents/7/edit` trên Chrome** để xác minh hiển thị bảng tệp đính kèm, mở tab `Xem trước` (`inline`) và tải `Tải về` (`attachment`). Tệp `.xlsx` và `.pdf` sau khi bấm xuất trên Chrome được tải và kiểm tra cấu trúc XML, bảng dữ liệu, phông chữ tiếng Việt cùng ảnh render thực tế.

---

## 2. TỔNG HỢP KẾT QUẢ KIỂM THỬ 16 KỊCH BẢN

| Nhóm kiểm thử | Ưu tiên | Tổng ca | Pass | Fail | Tỷ lệ Pass |
|---|:---:|:---:|:---:|:---:|:---:|
| **Nhóm A: Phân quyền RBAC (`/admin/residents/**`)** (`UAT-S2-01`) | `P0` | 1 | **1** | 0 | **100%** |
| **Nhóm B: Danh sách, Bộ lọc & Tìm kiếm** (`UAT-S2-02..03`) | `P1`/`P2` | 2 | **1** | **1** *(P2)* | **50.0%** |
| **Nhóm C: Nhân khẩu & Chặn trùng CCCD toàn cục** (`UAT-S2-04..07`) | `P0`/`P1` | 4 | **4** | 0 | **100%** |
| **Nhóm D: Trạng thái & Biến động cư trú** (`UAT-S2-08..09`) | `P1` | 2 | **2** | 0 | **100%** |
| **Nhóm E: Đính kèm hồ sơ `<= 5 MB` & Preview/Download** (`UAT-S2-10..11`) | `P1` | 2 | **2** | 0 | **100%** |
| **Nhóm F: Xuất báo cáo Excel `.xlsx` & PDF `.pdf`** (`UAT-S2-12..13`) | `P1`/`P2` | 2 | **2** | 0 | **100%** |
| **Nhóm G: Phi chức năng & Đối soát PostgreSQL** (`UAT-S2-NFR-01..03`) | `P2` | 3 | **2** | **1** *(Partial)* | **66.7%** |
| **TỔNG CỘNG CHẶNG 1 (SPRINT 2)** | **P0–P2** | **16** | **14** | **2** | **87.5%** *(100% P0/P1: 11/11)* |

### 2.1. Bảng kết quả chi tiết từng kịch bản

| Mã kịch bản | Tên kịch bản | Truy vết | Kết quả | Quan sát thực tế & Đối soát |
|:---:|---|---|:-:|:---|
| `UAT-S2-01` | Phân quyền RBAC `/admin/residents/**` | `US-SEC-01/02`, `NFR-02` | **Pass** | Chưa đăng nhập → `302` về `/login`. `thuquy` truy cập `/admin/residents`, `/new`, `/export/excel`, `/export/pdf` đều bị chặn `403`. `ketoan` và `admin` mở được HTTP `200` từ sidebar `Quản lý nhân khẩu`. *(Tái xác nhận lỗi nền `BUG-01` trang 403 Whitelabel & `BUG-04` `/portal` thiếu nút đăng xuất.)* |
| `UAT-S2-02` | Lọc đa tiêu chí & Xóa bộ lọc | `US-004` AC 1 | **Pass** | Gốc `6` người (`P.601`, `P.602`, `P.1204`). Lọc tầng `6–6` → `4` dòng; `roomNumber=P.1204` → `2` dòng; `TAM_TRU` → `1` (`Phạm Đạt Mẫu`); `TAM_VANG` → `1` (`Hoàng Đức Mẫu`); `keyword=Trần Lan` (`1`), `000000000004` (`1`), `601` (`2`); `Xóa bộ lọc` trả lại `6` dòng. *(Ghi chú `BUG-S2-03` thiếu cột độ tuổi & `BUG-S2-04` thẻ tóm tắt chỉ hiện `roomNumber`.)* |
| `UAT-S2-03` | Chặn biên bộ lọc tầng (`minFloor=12 > maxFloor=6`) | `US-004` AC 1 | **Fail** *(P2)* | Server không lỗi `500` (trả `200`, `0` bản ghi) và `ResidentController` đã `errors.reject("invalidFilter", "Tầng bắt đầu không được lớn hơn tầng kết thúc.")`, **nhưng** `residents.html` thiếu `#fields.hasGlobalErrors()` nên giao diện không hiện cảnh báo đỏ mà chỉ hiện *"Chưa tìm thấy nhân khẩu"*. *(Ghi nhận `BUG-S2-01`.)* |
| `UAT-S2-04` | Thêm nhân khẩu mới & khóa dropdown quan hệ | `US-002` AC 1, 3 | **Pass** | Trên `/admin/residents/new`, dropdown `Mối quan hệ với chủ hộ` chỉ có `Vợ/Chồng`, `Con đẻ/nuôi`, `Bố/Mẹ`, `Khách thuê`, `Khác` (`HEAD` bị vô hiệu hóa). Tạo `Nguyễn Minh UAT` (`000000000901`, `SPOUSE`) và trẻ em `Bé An UAT` (trống CCCD, `CHILD`) tại `P.601` thành công với flash `"Đã thêm nhân khẩu."`, tổng lên `8` người. |
| `UAT-S2-05` | **Chặn trùng CCCD toàn cục (`P0`)** | `US-002` AC 2 | **Pass** | Nhập `000000000002` (của `Trần Lan Mẫu` ở `P.601`) vào `P.602` → chặn lưu, hiện cảnh báo đỏ *"Số CCCD 000000000002 đã được đăng ký cư trú tại căn hộ P.601."* Nhập vào `P.601` → chặn *"Nhân khẩu có số CCCD 000000000002 đã tồn tại trong hộ."* |
| `UAT-S2-06` | Chặn căn hộ chưa có hộ `ACTIVE` & sai định dạng | `US-002` AC 1 | **Pass** | Chọn căn trống `P.701` → chặn *"Căn hộ chưa có hộ gia đình hoạt động. Vui lòng gán chủ hộ trước."* Nhập `nationalId=12345`, `phone=0912` hoặc bỏ trống `Họ tên` bị HTML5 validation chặn đúng trước khi gửi. |
| `UAT-S2-07` | Sửa hồ sơ & bảo vệ bất biến Chủ hộ | `US-002` AC 1, 3 | **Pass** | Trên `/admin/residents/7/edit`, ô căn hộ `P.601 · Tầng 6` ở trạng thái `readonly`; cập nhật `Ngày cấp`, `Nơi cấp`, `Ghi chú` lưu thành công (`"Đã cập nhật nhân khẩu."`). Trên `Trần Lan Mẫu` (`/2/edit`), thử đổi `HEAD` → `SPOUSE` bị chặn *"Người đang là chủ hộ phải giữ quan hệ Chủ hộ; hãy thay chủ hộ trước nếu muốn đổi quan hệ."* |
| `UAT-S2-08` | Ẩn/hiện & bắt buộc ngày `Tạm trú`/`Tạm vắng` | `US-003` AC 1–2 | **Pass** | Mặc định `THUONG_TRU` ẩn `startDate`/`endDate`. Chuyển sang `TAM_TRU`/`TAM_VANG` hiện ngay 2 ô ngày `required`; bỏ trống ngày hoặc nhập `2026-12-20` → `2026-12-10` bị client JS chặn tại `Thời hạn đến ngày *`. Chọn lại `THUONG_TRU` ẩn sạch 2 ô ngày. |
| `UAT-S2-09` | Chuyển `Tạm vắng` → `Thường trú` & Audit Log | `US-003` AC 1–3 | **Pass** | Chuyển `Nguyễn Minh UAT` sang `TAM_VANG` (`2026-12-18` → `2027-01-18`) rồi về `THUONG_TRU` đều lưu flash `"Đã cập nhật nhân khẩu."`; DB xóa `start_date = NULL, end_date = NULL` và ghi `audit_logs` `actor=1`. *(Ghi nhận `BUG-S2-02`: UI không có form riêng gọi `/status` nên log ghi `UPDATE_RESIDENT` thay vì `CHANGE_RESIDENCE_STATUS`.)* |
| `UAT-S2-10` | Upload ảnh/PDF hợp lệ, `Xem trước` & `Tải về` | `US-002` AC 4 | **Pass** | Tải lên `valid-cccd-front.png` (`79 B`, `CCCD_FRONT`) & `valid-contract.pdf` (`595 B`, `RENTAL_CONTRACT`) thành công; lưu tên UUID trên đĩa `./uploads/resident-documents/`. Kiểm tra trên Chrome: bảng hiển thị đủ 2 tệp, `Xem trước` mở tab mới `inline` HTTP `200` hiển thị đúng ảnh/PDF, `Tải về` HTTP `200` `attachment`. |
| `UAT-S2-11` | Chặn tệp `> 5 MB`, sai định dạng & giả mạo magic bytes | `US-002` AC 4 | **Pass** | Gửi lên server: `fake-image.jpg` (text đổi đuôi `.jpg`) bị chặn với flash `"Nội dung tệp không khớp với định dạng ảnh/PDF cho phép."`; `invalid-note.txt` bị chặn `"Chỉ chấp nhận tệp ảnh (JPG, PNG, WEBP) hoặc PDF."`; `oversize-photo.jpg` (`5.3 MB`) bị chặn HTTP `413` (`max-file-size: 5MB`, client JS trong `app.js` cũng chặn trước submit). Không tạo tệp rác trên đĩa/DB. |
| `UAT-S2-12` | Xuất & kiểm tra thực tế tệp Excel `.xlsx` | `US-004` AC 2 | **Pass** | Xuất toàn bộ (`4,170 B`, `31.1 ms`) & lọc tầng 6 (`4,059 B`, `25.2 ms`) trả HTTP `200`. Mở kiểm tra XML: sheet `"Danh sách nhân khẩu"`, đúng 6 cột `Mã căn, Họ tên, Ngày sinh, CCCD, Quan hệ, Trạng thái`, `8` dòng (toàn bộ) và `6` dòng (tầng 6), ngày `dd/MM/yyyy`, tiếng Việt UTF-8 chuẩn. |
| `UAT-S2-13` | Xuất & kiểm tra thực tế tệp PDF `.pdf` | `US-004` AC 3 | **Pass** | Xuất toàn bộ (`22,225 B`, `21.8 ms`), lọc tầng 6 (`21,838 B`, `19.5 ms`) và lọc `TAM_TRU&keyword=Đạt` (`20,988 B`, `19.7 ms`). Render kiểm tra trực quan: A4 ngang, Quốc hiệu tiêu ngữ, tiêu đề, bảng 6 cột, ô chữ ký đủ, font tiếng Việt `NotoSans-Regular.ttf` sắc nét không vỡ dấu. *(Ghi chú `BUG-S2-04`: dòng tóm tắt PDF chưa in `keyword`.)* |
| `UAT-S2-NFR-01` | Hiệu năng tải trang, lọc & xuất báo cáo | `NFR-01` | **Pass** | Chrome Trace `/admin/residents`: TTFB `37 ms`, Render delay `116 ms`, LCP `152 ms`, CLS `0.00`. Xuất Excel/PDF từ `19.5` đến `31.1 ms` (đạt ngưỡng `<= 3000 ms`). |
| `UAT-S2-NFR-02` | Tiếng Việt, Responsive, Console & CSRF/UI | `NFR-02`, `NFR-04`, `RAW-007` | **Fail** *(Partial)* | **Đạt:** Desktop `1440x900` sạch đẹp, `0` lỗi Console JS trên các trang nghiệp vụ, mọi POST có `_csrf`. **Chưa đạt:** Tablet `768x1024` tái hiện `BUG-02` (sidebar không thu gọn làm bảng 7 cột bị cắt tràn phải); lặp hidden `_csrf` ở `resident-form.html` (`BUG-05`); chưa hiển thị độ tuổi (`BUG-S2-03`). |
| `UAT-S2-NFR-03` | Đối soát dữ liệu & `audit_logs` PostgreSQL 17 | `NFR-03` | **Pass** | Truy vấn `bluemoon_app`: `8` bản ghi `residents`, `2` bản ghi `resident_documents` khớp `2` tệp UUID trên đĩa, `16` dòng `audit_logs` (`CREATE_RESIDENT` x2, `UPDATE_RESIDENT` x3, `UPLOAD_RESIDENT_DOCUMENT` x2, `LOGIN_SUCCESS` x5, seed x4), `leaked_rows = 0`. |

---

## 3. BẰNG CHỨNG KIỂM TRA TỆP `.xlsx`, `.pdf` & ĐỐI SOÁT POSTGRESQL 17

### 3.1. Kết quả mở kiểm tra tệp Excel & PDF xuất thực tế (`US-004`)
- **Tệp Excel (`bao-cao-nhan-khau-20261217.xlsx`):**
  - Tên sheet: `Danh sách nhân khẩu`.
  - Hàng tiêu đề (Row 1): `['Mã căn', 'Họ tên', 'Ngày sinh', 'CCCD', 'Quan hệ', 'Trạng thái']`.
  - Bản không lọc (`8` dòng dữ liệu Row 2–9) khớp chính xác bảng UI; bản lọc `minFloor=6&maxFloor=6` (`6` dòng dữ liệu Row 2–7) chỉ gồm nhân khẩu `P.601` và `P.602`.
  - Định dạng ngày `dd/MM/yyyy` (VD `05/11/2016`, `15/08/1992`), ô CCCD trống của trẻ em để rỗng sạch, không lỗi mã hóa tiếng Việt.
- **Tệp PDF (`bao-cao-nhan-khau-20261217.pdf`):**
  - Kiểm tra ảnh render thực tế bằng QuickLook (`all.pdf`, `tamtru_keyword.pdf`): khổ A4 ngang, góc trái `BAN QUẢN TRỊ CHUNG CƯ BLUEMOON`, góc phải `CỘNG HÒA XÃ HỘI CHỦ NGHĨA VIỆT NAM / Độc lập - Tự do - Hạnh phúc`, tiêu đề `DANH SÁCH NHÂN KHẨU`, phụ đề `Phục vụ công tác kiểm tra hành chính`, bảng 6 cột nền tiêu đề xanh nhạt, 2 ô chữ ký `NGƯỜI LẬP BIỂU` và `TM. BAN QUẢN TRỊ`. Toàn bộ dấu thanh điệu tiếng Việt hiển thị sắc nét.
  - Bản lọc `residenceStatus=TAM_TRU&keyword=Đạt` xuất đúng `1` dòng duy nhất (`P.602 | Phạm Đạt Mẫu | 15/03/1998 | 000000000004 | Người thuê | Tạm trú`).

### 3.2. Kết quả truy vấn đối soát trên Docker PostgreSQL (`bluemoon-postgres`, `PostgreSQL 17.12`, role `bluemoon_app`)
- **Bảng `residents`:** `8` dòng (`6` dòng seed + `id=7` `Nguyễn Minh UAT` `SPOUSE` `THUONG_TRU` `start_date=NULL, end_date=NULL` + `id=8` `Bé An UAT` `CHILD` `THUONG_TRU`).
- **Bảng `resident_documents` & ổ đĩa `./uploads/resident-documents/`:**
  - `id=1`: `resident_id=7`, `CCCD_FRONT`, `valid-cccd-front.png` → `da6eda40-e2a9-4245-997f-4e7f3b2f22f4.png` (`image/png`, `79 B`).
  - `id=2`: `resident_id=7`, `RENTAL_CONTRACT`, `valid-contract.pdf` → `a47f83cf-eaa1-4915-93e2-a31c9b630874.pdf` (`application/pdf`, `595 B`).
  - Không phát sinh tệp rác từ các lần gửi `fake-image.jpg`, `invalid-note.txt`, `oversize-photo.jpg`.
- **Bảng `audit_logs`:** Tổng `16` bản ghi (`CREATE_RESIDENT` `2`, `UPDATE_RESIDENT` `3`, `UPLOAD_RESIDENT_DOCUMENT` `2`, `LOGIN_SUCCESS` `5`, cộng `4` dòng seed), `ip_address = 127.0.0.1`, `leaked_rows = 0`.

---

## 4. BƯỚC 5: NHẬT KÝ LỖI (BUG LOG) & THƯƠNG LƯỢNG KẾT QUẢ KIỂM THỬ

### 4.1. Lỗi mới phát hiện ở Chặng 1 (`0 Blocker`, `0 Critical`, `0 Major` mới, `4 Minor` mới)

| Mã lỗi | Kịch bản / Truy vết | Mức độ | Mô tả lỗi & Bối cảnh tái hiện | Phụ trách đề xuất | Trạng thái |
|:---:|---|:---:|---|:---:|:---:|
| **`BUG-S2-01`** | `UAT-S2-03` / `US-004` AC 1 | `Minor` | Khi nhập `minFloor=12 > maxFloor=6`, `ResidentController` đã `errors.reject("invalidFilter", "Tầng bắt đầu không được lớn hơn tầng kết thúc.")`, nhưng [residents.html](../../../src/main/resources/templates/admin/residents.html#L107-L110) chỉ kiểm tra lỗi từng trường (`minFloor`, `maxFloor`, `roomNumber`, `keyword`) mà thiếu `${#fields.hasGlobalErrors()}` nên thông báo lỗi bị nuốt, chỉ hiện trạng thái rỗng *"Chưa tìm thấy nhân khẩu"*. | Đức Anh | Open |
| **`BUG-S2-02`** | `UAT-S2-09` / `US-003` AC 3 | `Minor` | `ResidentController` đã cài `POST /admin/residents/{id}/status` ghi action `CHANGE_RESIDENCE_STATUS` kèm chi tiết `trạng thái cũ -> mới`, nhưng [resident-form.html](../../../src/main/resources/templates/admin/resident-form.html) không có nút/form riêng gọi endpoint này; đổi trạng thái qua form sửa chính chỉ ghi `UPDATE_RESIDENT` (vẫn có `actor_id` và timestamp nhưng không ghi chi tiết chuyển trạng thái `cũ -> mới`). | Đức Anh / Sơn | Open |
| **`BUG-S2-03`** | `UAT-S2-02`, `NFR-02` / `US-002`, `RAW-007` | `Minor` | `ResidentService` đã tính sẵn `age` và `ageGroup`, nhưng bảng [residents.html](../../../src/main/resources/templates/admin/residents.html#L116-L125) mới hiển thị `Ngày sinh`, chưa hiển thị tuổi hoặc nhóm tuổi của nhân khẩu. | Đức Anh | Open |
| **`BUG-S2-04`** | `UAT-S2-02`, `11`, `13` / `NFR-04` | `Minor` | Một số chi tiết nhỏ UX: (a) Thẻ `Bộ lọc hiện tại` trên `/admin/residents` hiện `"Tất cả căn hộ"` ngay cả khi đang lọc theo tầng/trạng thái/từ khóa; (b) Dòng tóm tắt trên PDF thiếu hiển thị `Từ khóa`; (c) Tệp nhỏ `< 1 KB` (`79 B`) hiển thị `"0 KB"`; (d) Nếu bỏ qua client JS gửi tệp `> 5 MB`, Spring trả HTTP `413` thô thay vì flash redirect tiếng Việt. | Hoà / Đức Anh | Open |

### 4.2. Lỗi nền từ Sprint 1 tái quan sát trong phiên UAT Chặng 1 (đã theo dõi trong `#P42`–`#P44`)
- **`BUG-01` (`Minor`):** `thuquy` truy cập `/admin/residents/**` nhận HTTP `403` dạng *Whitelabel Error Page* (chưa có `error/403.html`).
- **`BUG-02` (`Major`):** Tại Tablet `768x1024`, sidebar giữ nguyên chiều rộng cố định không thu gọn, khiến bảng 7 cột ở `/admin/residents` bị tràn và cắt mất cột `Quan hệ`, `Trạng thái`, `Thao tác` về phía phải.
- **`BUG-04` (`Minor`):** `portal/home.html` (`thuquy`) chưa gắn layout Topbar nên thiếu nút **Đăng xuất** / **Đổi mật khẩu**.
- **`BUG-05` (`Minor`):** `resident-form.html` (form chính và form upload) đặt `<input type="hidden" name="_csrf">` thủ công bên trong `th:action` làm trùng hidden `_csrf`.

### 4.3. Phương án thương lượng giữa BA (TV1) và Nhóm phát triển
- Toàn bộ nghiệp vụ cốt lõi `US-002`, `US-003`, `US-004` (`11/11` kịch bản `P0` và `P1`) hoạt động chính xác trên PostgreSQL 17 thật: chặn trùng CCCD toàn cục, khóa dropdown quan hệ, bảo vệ bất biến chủ hộ, bắt buộc khoảng ngày `Tạm trú`/`Tạm vắng`, upload/preview/download + magic bytes, xuất `.xlsx` và `.pdf` tiếng Việt sắc nét trong `20–31 ms`.
- Bốn lỗi `BUG-S2-01..04` đều ở mức `Minor` (không chặn dữ liệu hay bảo mật) và nên gộp vào đợt hoàn thiện giao diện cùng `#P42` trước khi đóng băng mã nguồn `v1.0` (`22/12`), không chặn chốt mốc **`v0.2.0`**.

---

## 5. BƯỚC 6: ĐỀ XUẤT QUYẾT ĐỊNH NGHIỆM THU & KHẢ NĂNG CHỐT MỐC `v0.2.0`

### 5.1. Đề xuất kết quả UAT từ BA / UAT (Phạm Nam Khánh — TV1)
- **Đề xuất:** **Chấp nhận có điều kiện (Conditionally Accepted)** cho UAT Chặng 1 (Sprint 2 — `#P18`).
- **Căn cứ:** `0` Blocker, `0` Critical, `11/11` kịch bản `P0` và `P1` Pass (`100%`), tệp `.xlsx` và `.pdf` đạt chuẩn tiếng Việt & biểu mẫu hành chính, PostgreSQL `residents`, `resident_documents` và `audit_logs` toàn vẹn `100%`. Hai điểm Fail/Partial (`UAT-S2-03` và `UAT-S2-NFR-02`) đến từ hiển thị global error filter (`BUG-S2-01`), bảng tuổi/UX (`BUG-S2-03`), và lỗi nền Tablet `768px` (`BUG-02` đã có issue `#P42`).

### 5.2. Phạm vi & giới hạn xác minh theo quy chuẩn dự án
- Báo cáo này xác minh kết quả **UAT thủ công trên Chrome + HTTP multipart + đối soát tệp `.xlsx`/`.pdf` + PostgreSQL 17 thật** cho phạm vi `#P18`.
- PR này không chạy lại `./mvnw clean verify` (do chỉ bổ sung tài liệu UAT; bằng chứng test tự động Sprint 2 của `#P17` đã merge tại `1b9de19`). Trước khi gắn tag phát hành `v0.2.0` trên `main`, Trưởng nhóm Nguyễn Xuân Sơn cần kiểm tra báo cáo này và ký xác nhận bên dưới.

### 5.3. Khung xác nhận nghiệm thu nội bộ (`PM-03`)
- **Người lập báo cáo UAT (TV1 — Khánh):** Đã thực thi và tổng hợp kết quả ngày `17/12/2026`.
- **Trưởng nhóm xác nhận nghiệm thu nội bộ (`PM-03` — TV2 Sơn):**
  - Quyết định: `[ ] Chấp nhận chính thức`  `[ ] Chấp nhận có điều kiện (gộp BUG-S2-01..04 vào đợt vá UI cùng #P42)`  `[ ] Từ chối`
  - Ngày xác nhận & Ghi chú: `____________________`
