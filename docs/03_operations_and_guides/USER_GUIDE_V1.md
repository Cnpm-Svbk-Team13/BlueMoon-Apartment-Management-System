# HƯỚNG DẪN CÀI ĐẶT VÀ SỬ DỤNG HỆ THỐNG BLUEMOON BFMS v1.0

- **Hệ thống:** BlueMoon BFMS — Phần mềm Quản lý Thu phí và Dân cư Chung cư BlueMoon (Nhóm 13 — IT3180, SoICT / HUST)
- **Phiên bản áp dụng:** `v1.0.0` (13 User Story cốt lõi: `US-SEC-01`, `US-SEC-02`, `US-001` → `US-011`)
- **Đối tượng đọc:** Giảng viên hướng dẫn nghiệm thu, Quản trị viên Ban Quản trị (BQT), Kế toán BQT và Thủ quỹ tại quầy
- **Mã phần việc:** `#P40` (`PM-S4-01`) — Traceability: `PRJ-BLUEMOON-2026`, WBS 5.3

---

## 1. Yêu cầu môi trường & Cài đặt nhanh (5 phút)

### 1.1. Công cụ cần có
- **Java Development Kit:** JDK `25` LTS (kiểm tra bằng `java -version`).
- **Docker Desktop:** Để khởi chạy PostgreSQL `17` cục bộ (không cần cài PostgreSQL thủ công).
- **Trình duyệt web:** Google Chrome, Microsoft Edge hoặc Firefox (khuyến nghị độ phân giải Desktop `1440x900` hoặc Tablet `768x1024`).
- *(Maven Wrapper `mvnw` / `mvnw.cmd` đã đóng gói sẵn trong kho mã nguồn, không cần cài Maven riêng.)*

### 1.2. Các bước khởi chạy từ kho mã nguồn
1. **Tạo tệp cấu hình `.env` từ mẫu:**
   - Windows PowerShell: `Copy-Item .env.example .env`
   - macOS / Linux: `cp .env.example .env`
   - Mở `.env` và đặt hai mật khẩu khác nhau cho `POSTGRES_OWNER_PASSWORD` và `DB_PASSWORD` (dùng chuỗi chữ và số, giữ cục bộ không commit lên Git).
2. **Khởi động PostgreSQL `17` và nạp CSDL 14 bảng:**
   ```bash
   docker compose up -d
   docker compose exec postgres pg_isready -U bluemoon_owner -d bluemoon
   docker compose exec postgres createuser -U bluemoon_owner --login --pwprompt bluemoon_app
   docker compose exec -T postgres psql -X -U bluemoon_owner -d bluemoon -v ON_ERROR_STOP=1 < database/schema.sql
   docker compose exec -T postgres psql -X -U bluemoon_owner -d bluemoon -v ON_ERROR_STOP=1 < database/permissions.sql
   docker compose exec -T postgres psql -X -U bluemoon_owner -d bluemoon -v ON_ERROR_STOP=1 < database/seed_data.sql
   ```
   *(Xem chi tiết lệnh PowerShell dùng `docker compose cp` giữ nguyên UTF-8 tại [local-development.md](local-development.md).)*
3. **Khởi chạy ứng dụng Spring Boot:**
   - Windows PowerShell: `.\mvnw.cmd spring-boot:run`
   - macOS / Linux: `sh ./mvnw spring-boot:run`
   - Hoặc chạy từ gói `.jar` đã biên dịch: `java -jar target/bluemoon-bfms-0.0.1-SNAPSHOT.jar`
4. **Truy cập trên trình duyệt:** Mở `http://127.0.0.1:8080/login`.

---

## 2. Tài khoản mẫu & Ma trận phân quyền RBAC

Toàn bộ dữ liệu trong `database/seed_data.sql` là **dữ liệu tổng hợp (synthetic fixtures)** phục vụ kiểm thử và trình diễn; mật khẩu mẫu chung cho môi trường phát triển cục bộ là `Password@123`.

| Tài khoản | Vai trò | Màn hình sau đăng nhập | Phạm vi quyền hạn trong `v1.0` |
|---|---|---|---|
| `admin` | Quản trị viên BQT (`ROLE_ADMIN`) | `/admin` (Tổng quan) | Toàn quyền quản trị tài khoản BQT + toàn bộ nghiệp vụ của Kế toán & Thủ quỹ. |
| `ketoan` | Kế toán BQT (`ROLE_ACCOUNTANT`) | `/admin/apartments` | Quản lý căn hộ, chủ hộ, nhân khẩu, biểu phí, bảng kê, đợt quỹ, báo cáo & hỗ trợ thu tại quầy. **Bị chặn `403`** ở `/admin/users`. |
| `thuquy` | Thủ quỹ (`ROLE_CASHIER`) | `/cashier/payments` | Chỉ sử dụng 2 màn hình quầy thu: **Quầy thu tiền** (`/cashier/payments`) và **Thu quỹ tự nguyện** (`/cashier/funds`). **Bị chặn `403`** ở toàn bộ màn hình quản trị `/admin/**`. |
| `bqt_inactive` | Tài khoản bị vô hiệu hóa | Bị chặn đăng nhập | Dùng để kiểm chứng cơ chế chặn tài khoản ngừng hoạt động (`is_active = false`). |

> **Quy tắc an ninh tài khoản (`US-SEC-02`):** Nhập sai mật khẩu 5 lần liên tiếp sẽ tự động khóa tài khoản trong **15 phút**; hệ thống trả thông báo lỗi chung để tránh dò tên đăng nhập. Mọi người dùng đã đăng nhập đều có thể tự đổi mật khẩu tại nút **Đổi mật khẩu** trên thanh đầu trang (tối thiểu 8 ký tự).

---

## 3. Hướng dẫn vận hành 4 luồng nghiệp vụ cốt lõi

### Luồng 1: Quản trị tài khoản BQT & Xác thực (`US-SEC-01`, `US-SEC-02`)
1. Đăng nhập bằng tài khoản `admin` và chọn mục **Quản lý tài khoản** (`/admin/users`) trên thanh điều hướng bên trái.
2. Bấm **Thêm tài khoản** để tạo cán bộ mới (tên đăng nhập không trùng, họ tên, email, số điện thoại, vai trò và mật khẩu khởi tạo được băm BCrypt cost 10).
3. Dùng nút **Vô hiệu hóa** / **Kích hoạt** để khóa hoặc mở lại quyền đăng nhập của cán bộ nghỉ việc (không xóa bản ghi để giữ nguyên lịch sử `audit_logs`).
4. Để đổi mật khẩu cá nhân, bấm **Đổi mật khẩu** trên thanh đầu trang, nhập mật khẩu hiện tại và mật khẩu mới (tối thiểu 8 ký tự).

### Luồng 2: Quản lý Căn hộ 30 tầng, Chủ hộ & Nhân khẩu/Cư trú (`US-001` → `US-004`)
1. **Danh mục căn hộ (`/admin/apartments`):**
   - Lọc căn hộ theo tầng (`1`–`30`), xem diện tích thông thủy (`m²`), loại mặt bằng (`Kiot`, `Thương mại`, `Căn hộ ở`, `Penthouse`) và trạng thái (`Còn trống`, `Đang sử dụng`).
   - Bấm **Thêm căn hộ** hoặc **Chỉnh sửa** để cập nhật thông tin (hệ thống chặn trùng mã căn và yêu cầu diện tích thông thủy `> 0`).
2. **Hồ sơ chủ hộ & lịch sử thay đổi (`/admin/apartments/{id}/household`):**
   - Nhập số CCCD 12 chữ số vào ô tra cứu nhanh để kiểm tra hồ sơ cá nhân đã tồn tại hay chưa.
   - Khi thay chủ hộ hoặc cập nhật hồ sơ chủ hộ, hệ thống tự động lưu bản chụp lịch sử bất biến (`household_head_history`) phục vụ đối soát.
3. **Nhân khẩu, biến động cư trú & đính kèm giấy tờ (`/admin/residents`):**
   - Lọc theo khoảng tầng, mã căn, trạng thái cư trú (`Thường trú`, `Tạm trú`, `Tạm vắng`) hoặc từ khóa (họ tên, CCCD, mã căn); bảng tự động hiển thị tuổi và phân nhóm độ tuổi (`Trẻ em`, `Độ tuổi lao động`, `Người cao tuổi`).
   - Khi thêm/sửa nhân khẩu: số CCCD 12 chữ số là duy nhất toàn tòa nhà (trẻ em chưa đủ tuổi có thể để trống). Nếu chọn **Tạm trú** hoặc **Tạm vắng**, bắt buộc nhập `Từ ngày` – `Đến ngày` (`Đến ngày >= Từ ngày`).
   - Đính kèm ảnh (`.jpg`, `.png`, `.webp`) hoặc `.pdf` tối đa **5 MB** (hệ thống kiểm tra chữ ký nhị phân chống giả mạo đuôi tệp), hỗ trợ **Xem trước** và **Tải về**.
4. **Xuất báo cáo hành chính (`/admin/residents`):**
   - Bấm **Xuất Excel** hoặc **Xuất PDF** để kết xuất danh sách theo đúng bộ lọc đang chọn (tệp PDF khổ A4 ngang, Quốc hiệu tiêu ngữ, phông tiếng Việt `NotoSans`, ô chữ ký).

### Luồng 3: Biểu phí bắt buộc, Bảng kê tháng & Quầy thu ngân (`US-005` → `US-007`)
1. **Cấu hình biểu phí (`/admin/fees` — Thông tư `02/2016/TT-BXD`):**
   - Thêm, sửa đơn giá hoặc bật/tắt áp dụng cho `Phí dịch vụ chung cư` (`2,500 – 16,500 VNĐ/m²/tháng`) và `Phí quản lý chung cư` (`>= 7,000 VNĐ/m²/tháng`). Mã biểu phí không thể sửa sau khi tạo.
2. **Lập bảng kê tự động hàng tháng (`/admin/invoices`):**
   - Chọn **Tháng**, **Năm** và **Hạn thanh toán**, sau đó bấm **Lập bảng kê tháng**.
   - Hệ thống tự động nhân diện tích thông thủy (`BigDecimal`) với các biểu phí đang áp dụng, chụp cố định diện tích và số tiền vào hóa đơn kỳ đó. Nếu chạy lại cùng kỳ, các căn đã có hóa đơn sẽ tự động được bỏ qua để chống lập trùng.
3. **Thu tiền, gạch nợ & in phiếu thu PDF (`/cashier/payments`):**
   - Đăng nhập bằng `thuquy` (tự động vào thẳng quầy thu) hoặc `ketoan`/`admin`.
   - Nhập mã căn (ví dụ `P.602`) để xem danh sách hóa đơn chưa nộp và tổng nợ của căn hộ.
   - Nhập tên người nộp, chọn hình thức (`Tiền mặt` hoặc `Chuyển khoản`) rồi bấm **Xác nhận gạch nợ**.
   - Nếu hai thu ngân cùng thao tác trên một hóa đơn, hệ thống tự động chặn giao dịch thứ hai bằng khóa lạc quan (`@Version`) và hiển thị cảnh báo tiếng Việt yêu cầu tải lại.
   - Bấm **In phiếu thu PDF** để tải biên lai `REC-INV-{id}.pdf` (định dạng tiền chuẩn, giờ GMT+7 và 2 ô chữ ký **Người nộp tiền** / **Thủ quỹ**).

### Luồng 4: Quỹ đóng góp tự nguyện, Public Mode & Báo cáo nợ phí (`US-008` → `US-011`)
1. **Quản lý đợt vận động (`/admin/funds` — Nghị định `93/2021/NĐ-CP`):**
   - Tạo đợt quyên góp mới (tên đợt, ngày bắt đầu/kết thúc, mục đích, đơn vị tiếp nhận, mục tiêu không âm).
   - Dùng nút **Đóng quỹ** / **Mở quỹ** để kiểm soát thời gian tiếp nhận (quỹ đã đóng sẽ tự động ẩn tại quầy thu).
2. **Ghi nhận đóng góp tự nguyện (`/cashier/funds`):**
   - Tra cứu mã căn hộ, chọn đợt vận động đang mở, nhập người nộp, hình thức và số tiền tùy tâm **`>= 0 VNĐ`** (chấp nhận cả mức `0 VNĐ`, chặn số âm).
   - Hệ thống cấp **Phiếu xác nhận ủng hộ tự nguyện PDF** (`REC-FUND-{id}.pdf`) độc lập hoàn toàn với phiếu thu phí bắt buộc.
3. **Báo cáo Quỹ & Chế độ Công khai Sảnh (`/admin/reports/funds` — Nghị định `13/2023/NĐ-CP`):**
   - Lọc theo đợt vận động, khoảng ngày, khoảng tầng để xem KPI tổng hợp (`Tổng đã thu`, `Căn tham gia`, `Tỷ lệ tham gia`, `Số lượt đóng góp`).
   - Tích chọn **Chế độ công khai sảnh (Public Mode)** trước khi niêm yết: hệ thống tự động **ẩn hoàn toàn** CCCD, SĐT chủ hộ, hình thức nộp, mã phiếu và các dòng đóng góp `0 VNĐ` trên cả giao diện web, tệp Excel (`5` cột công khai) và tệp PDF A4 niêm yết có ô chữ ký BQT & Tổ dân phố.
4. **Báo cáo Nợ phí bắt buộc & Lịch sử nộp tiền (`/admin/reports/debt`):**
   - Chọn **Tháng**, **Năm** để xem danh sách các hóa đơn bắt buộc còn nợ và tỷ lệ thu thực tế theo dòng tiền. Các khoản quỹ tự nguyện tuyệt đối không xuất hiện tại đây.
   - Nhập thêm **Mã căn** (ví dụ `P.602`) để xem bảng **Lịch sử nộp phí** đầy đủ các kỳ; bấm **Xuất Excel** hoặc **Xuất PDF** để lưu trữ báo cáo.

---

## 4. Xử lý sự cố thường gặp & Bảo trì

- **Xem hướng dẫn xử lý lỗi kết nối CSDL, đổi cổng, chạy test Maven & sao lưu/khôi phục `pg_dump`:** tại [local-development.md](local-development.md#4-xử-lý-lỗi-thường-gặp).
- **Lệnh kiểm chứng chất lượng toàn bộ dự án `v1.0`:**
  ```bash
  sh ./mvnw --batch-mode --no-transfer-progress clean verify -Psprint1-quality
  ```
- **Lưu ý bảo mật khi vận hành:** Luôn đổi mật khẩu mẫu trước khi triển khai thực tế; không chia sẻ tệp `.env` hoặc dữ liệu cư dân thật lên kho lưu trữ công khai.
