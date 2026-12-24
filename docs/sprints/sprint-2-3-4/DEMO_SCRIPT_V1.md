# KỊCH BẢN DEMO BẢO VỆ ĐỒ ÁN — BLUEMOON BFMS v1.0
## Học phần: Nhập môn Công nghệ Phần mềm (IT3180) — Nhóm 13, SoICT / HUST

- **Mã phần việc:** `#P40` (`PM-S4-01`) — GitHub Issue `#125`
- **Thời lượng trình diễn sản phẩm trực tiếp:** `12 – 15 phút` (kèm `5 phút` hỏi đáp phản biện)
- **Môi trường trình diễn:** Localhost `http://127.0.0.1:8080` kết nối PostgreSQL `17` sạch (14 bảng, nạp từ `schema.sql` + `permissions.sql` + `seed_data.sql`)
- **Bằng chứng nền tảng:** QA [FINAL_TEST_REPORT.md](FINAL_TEST_REPORT.md) (`537/537 PASS`, JaCoCo `93.02%`) · Final UAT [FINAL_UAT_REPORT.md](FINAL_UAT_REPORT.md) (`18/18 PASS`, `0` lỗi)

---

## 1. Checklist chuẩn bị 5 phút trước giờ bảo vệ

- [ ] Docker Desktop đã mở, container `bluemoon-postgres` đang chạy (`docker compose ps`).
- [ ] Đã reset sạch CSDL `bluemoon` bằng `schema.sql`, `permissions.sql`, `seed_data.sql` (14 bảng đúng trạng thái ban đầu: `7` căn hộ, `6` nhân khẩu, `2` biểu phí, `3` hóa đơn `11/2026`, `2` đợt quỹ mẫu).
- [ ] Ứng dụng Spring Boot đang chạy ổn định tại `http://127.0.0.1:8080/login` (tắt các tab thừa, phóng to trình duyệt `100%` ở độ phân giải `1440x900`).
- [ ] Mở sẵn 2 cửa sổ trình duyệt (1 cửa sổ thường cho `admin`/`ketoan`, 1 cửa sổ ẩn danh cho `thuquy` để trình diễn chuyển vai nhanh và kiểm chứng khóa đồng thời `@Version`).
- [ ] Chuẩn bị sẵn 1 ảnh mẫu `.jpg` (`< 1 MB`) để thử tải lên đính kèm hồ sơ nhân khẩu (nếu giảng viên yêu cầu) và mở sẵn 1 cửa sổ terminal `psql -U bluemoon_app` để đối soát `audit_logs` trực tiếp khi cần.

---

## 2. Phân vai trình bày của 5 thành viên

| Phần | Thời lượng | Người trình bày | Nội dung phụ trách |
|---|:---:|---|---|
| **Mở đầu** | `1 phút` | **Nguyễn Xuân Sơn (TV2)** | Giới thiệu bài toán chung cư BlueMoon, 4 bất biến pháp lý và kiến trúc Pure Web 4 lớp + PostgreSQL 14 bảng. |
| **Luồng 1** | `2 phút` | **Phạm Thái Hoà (TV3)** | Demo đăng nhập bảo mật, phân quyền RBAC (`admin` vs `ketoan` vs `thuquy`, trang lỗi `403` tiếng Việt) và quản lý tài khoản BQT. |
| **Luồng 2** | `2.5 phút` | **Nghiêm Đức Anh (TV4)** | Demo danh mục căn hộ 30 tầng, lịch sử chủ hộ bất biến, nhân khẩu/tạm trú-tạm vắng, cột độ tuổi và xuất báo cáo nhân khẩu PDF/Excel. |
| **Luồng 3** | `3.5 phút` | **Nguyễn Xuân Sơn (TV2)** | Demo cấu hình biểu phí TT 02/2016 (chặn đơn giá sai), lập bảng kê `12/2026` (`BigDecimal`), `thuquy` gạch nợ `P.602`, trình diễn chống thu trùng `@Version` trên 2 tab và mở Phiếu thu PDF. |
| **Luồng 4** | `3.5 phút` | **Phạm Nam Khánh (TV1)** | Demo tạo đợt quỹ tự nguyện, ghi nhận khoản **`250,000 VNĐ`** và **`0 VNĐ`**, mở Phiếu xác nhận PDF độc lập, bật **Public Mode** kiểm tra ẩn hoàn toàn CCCD/SĐT (HTML + PDF/Excel) và đối chiếu Báo cáo nợ phí tách biệt 100%. |
| **Chất lượng & Kết thúc** | `1.5 phút` | **Nguyễn Hợp Huy (TV5)** | Tóm tắt kết quả QA (`537/537 PASS`, JaCoCo `93.02%`), Final UAT (`18/18 PASS`), kiểm chứng quyền append-only trên PostgreSQL và hướng mở rộng `v2.0`. |

---

## 3. Kịch bản thao tác chi tiết 4 luồng cốt lõi

### Luồng 1 — Bảo mật, Phân quyền RBAC & Tài khoản (`US-SEC-01`, `US-SEC-02`) — *2 phút*
1. Truy cập `http://127.0.0.1:8080/login`. Thử đăng nhập sai 1 lần → nhấn mạnh thông báo lỗi chung tiếng Việt không tiết lộ tài khoản tồn tại (nhắc cơ chế khóa 15 phút sau lần sai thứ 5).
2. Đăng nhập **`thuquy` / `Password@123`** trên cửa sổ ẩn danh:
   - Hệ thống tự điều hướng thẳng tới `/cashier/payments`; sidebar chỉ hiển thị đúng **2 mục** (*Quầy thu tiền*, *Thu quỹ tự nguyện*).
   - Gõ trực tiếp `/admin/users` hoặc `/admin/reports/debt` → hệ thống chặn **HTTP 403** bằng trang lỗi tiếng Việt tùy biến (`error/403.html`).
3. Trên cửa sổ chính, đăng nhập **`admin` / `Password@123`**:
   - Vào `/admin/users`, chỉ nhanh danh sách tài khoản BQT, vai trò, trạng thái và nút **Đổi mật khẩu** trên thanh đầu trang.

### Luồng 2 — Căn hộ 30 tầng, Chủ hộ & Nhân khẩu (`US-001` → `US-004`) — *2.5 phút*
1. Vào `/admin/apartments`: chỉ nhanh 7 căn hộ mẫu đại diện 4 loại mặt bằng (`Kiot`, `Thương mại`, `Căn hộ ở`, `Penthouse`) và lọc theo tầng `6`.
2. Bấm vào hồ sơ chủ hộ của căn **`P.601`**: chỉ bảng lịch sử snapshot bất biến (chuyển chủ hộ từ `Nguyễn An Mẫu` sang `Trần Lan Mẫu`).
3. Vào `/admin/residents`:
   - Chỉ cột **Độ tuổi / Nhóm tuổi** tự động (`Trẻ em`, `Độ tuổi lao động`), trạng thái `Tạm trú` (`Phạm Đạt Mẫu` kèm khoảng ngày) và `Tạm vắng` (`Hoàng Đức Mẫu`).
   - Bấm **Xuất PDF** → mở nhanh tệp PDF hành chính khổ A4 ngang tiếng Việt sắc nét.

### Luồng 3 — Biểu phí, Bảng kê tháng & Gạch nợ `@Version` (`US-005` → `US-007`) — *3.5 phút*
1. Vào `/admin/fees`: thử sửa đơn giá Phí quản lý xuống `6,000` → hệ thống chặn ngay theo Thông tư `02/2016/TT-BXD` (`>= 7,000 VNĐ/m²/tháng`).
2. Vào `/admin/invoices`: chọn kỳ **`12/2026`**, hạn `31/12/2026`, bấm **Lập bảng kê tháng**:
   - Hiển thị *"Đã tạo 7 hóa đơn; bỏ qua 0 hóa đơn đã có."* (`BigDecimal` đúng `diện tích × 15,500 đ/m²`).
   - Bấm lập lại kỳ `12/2026` lần 2 → hệ thống báo *"Đã tạo 0 hóa đơn; bỏ qua 7 hóa đơn đã có."* (chống trùng kỳ).
3. Chuyển sang cửa sổ ẩn danh (**`thuquy`**) tại `/cashier/payments`:
   - Tìm **`P.602`** → mở song song thêm 1 tab phụ cùng màn hình `P.602` (để chuẩn bị demo xung đột `@Version`).
   - Trên tab 1: gạch nợ hóa đơn `INV-202611-P602` (`1,317,500 đ`, `Tiền mặt`) → thành công, hiển thị giờ thanh toán đúng **GMT+7** và bấm **In phiếu thu PDF** (`REC-INV-2.pdf`) cho giảng viên xem định dạng tiền `1.317.500 VNĐ` kèm 2 ô chữ ký.
   - Chuyển sang tab 2 (đang giữ `expectedVersion=0` cũ) và bấm gạch nợ cùng hóa đơn đó → hệ thống chặn tức thì và hiển thị flash cảnh báo tiếng Việt *"Hóa đơn đã thay đổi hoặc đã được thanh toán. Vui lòng tải lại."*

### Luồng 4 — Quỹ tự nguyện, Public Mode & Báo cáo nợ phí (`US-008` → `US-011`) — *3.5 phút*
1. Trên cửa sổ **`admin`**, vào `/admin/funds`: bấm **Thêm đợt vận động** tạo `"Quỹ Khuyến học BlueMoon 2026"` (`01/12/2026 – 31/12/2026`, mục tiêu `15,000,000 đ`).
2. Sang cửa sổ **`thuquy`**, vào `/cashier/funds`:
   - Tra cứu `P.1204`, chỉ rõ dropdown **chỉ hiện quỹ đang mở** (ẩn quỹ `FUND-BAOLUT-2026` đã đóng).
   - Ghi nhận **`250,000 VNĐ`** (`Chuyển khoản`) cho `P.1204` → mở nhanh **Phiếu xác nhận ủng hộ PDF** (`REC-FUND-3.pdf`).
   - Tra cứu `P.602`, thử nhập `-50000` (bị chặn), sau đó nhập **`0 VNĐ`** (`Tiền mặt`) → hệ thống **chấp nhận lưu** và cấp phiếu xác nhận riêng (`REC-FUND-4.pdf`) đúng Nghị định `93/2021/NĐ-CP`.
3. Quay về cửa sổ **`admin`**, vào `/admin/reports/funds`:
   - Cho xem chế độ Quản trị (đủ 9 cột gồm CCCD, SĐT, Hình thức, Mã phiếu và cả dòng `0 VNĐ`).
   - Tích chọn **Chế độ công khai sảnh (Public Mode)** → bảng rút gọn còn đúng **5 cột**, ẩn hoàn toàn CCCD, SĐT, hình thức, mã phiếu và dòng `0 VNĐ`.
   - Bấm **Xuất PDF** → mở `bao-cao-quy-tu-nguyen-cong-khai-*.pdf` cho thấy Quốc hiệu, phụ đề Nghị định `13/2023/NĐ-CP`, 0 thông tin nhạy cảm và 2 ô chữ ký.
4. Vào `/admin/reports/debt`, chọn kỳ **`11/2026`** và mã căn **`P.602`**:
   - Chỉ rõ danh sách nợ chỉ còn duy nhất `INV-202611-P1204` (`1,426,000 đ`, `Quá hạn`), **tuyệt đối không có hộ đóng `0 VNĐ` hay hộ chưa đóng quỹ tự nguyện**.
   - Chỉ bảng **Lịch sử nộp phí căn P.602** hiển thị đủ kỳ `11/2026` (`Đã nộp`, `thuquy`, `REC-INV-2`) và `12/2026` (`Chưa nộp`).

---

## 4. Bộ câu hỏi phản biện thường gặp & Gợi ý trả lời nhanh

| Câu hỏi dự kiến của giảng viên | Điểm chốt trả lời & Bằng chứng |
|---|---|
| *Làm sao đảm bảo tuyệt đối không cộng nhầm quỹ tự nguyện vào nợ bắt buộc?* | Phòng thủ 3 tầng: tách bảng `invoices` và `fund_contributions`; ràng buộc `CHECK XOR` (`chk_receipts_xor_source`) trên `receipts`; báo cáo nợ phí `US-011` chỉ truy vấn `invoices`, có bộ test tự động `VoluntaryFundInvariantTest` chứng minh. |
| *Hai thu ngân bấm gạch nợ cùng lúc thì xử lý thế nào?* | Dùng `@Version` (Optimistic Locking) trên `Invoice` + `expectedVersion` từ form + `@Transactional(rollbackFor = Exception.class)`. Đã chứng minh bằng test đồng thời thật trên PostgreSQL (`PaymentConcurrencyPostgresTest` 4/4 PASS) và demo trực tiếp 2 tab. |
| *Tại sao trong Public Mode lại ẩn hoàn toàn cột CCCD/SĐT thay vì che `****`?* | Phù hợp nguyên tắc tối thiểu hóa dữ liệu cá nhân theo Nghị định `13/2023/NĐ-CP`: gán `null` ngay từ DTO và bỏ hẳn cột trên HTML/Excel/PDF giúp tránh rò rỉ một phần định danh; đã cập nhật đồng bộ ở mục 2.5 `08_phu_luc_tuan_thu_phap_ly.md`. |
| *Nhân viên có thể tự sửa/xóa biên lai hoặc nhật ký kiểm toán trong CSDL không?* | Không: `permissions.sql` thu hồi hoàn toàn quyền `DELETE` của `bluemoon_app` trên cả 14 bảng và chỉ cấp `SELECT, INSERT` (kèm trigger `reject_history_mutation()`) cho `receipts`, `audit_logs`, `household_head_history`. |
| *Tại sao Kế toán được phép vào quầy thu (`/cashier/**`)?* | Phù hợp quy mô BQT chung cư (Kế toán có thể hỗ trợ thu khi Thủ quỹ vắng mặt); hệ thống vẫn tách chặt role `ROLE_CASHIER` chỉ vào được 2 màn hình quầy thu, đồng thời mọi biên lai đều ghi đích danh `issued_by_user_id` và `audit_logs`. |
