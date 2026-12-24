# Changelog — BlueMoon BFMS

Tài liệu ghi nhận lịch sử các bản phát hành của **BlueMoon BFMS** (Phần mềm Quản lý Thu phí và Dân cư Chung cư BlueMoon — Nhóm 13, IT3180) theo chuẩn [Keep a Changelog](https://keepachangelog.com/vi/1.1.0/) và [Semantic Versioning](https://semver.org/).

---

## [1.0.0] — 2026-12-24 *(Phát hành chính thức — Tag `v1.0.0`)*

### Added
- **Quỹ đóng góp tự nguyện (`US-008`, `US-009` — Nghị định `93/2021/NĐ-CP`):** Quản lý đợt vận động quyên góp (tạo, sửa, đóng/mở), quầy thu quỹ chấp nhận số tiền tùy tâm `>= 0 VNĐ` (ẩn quỹ đã đóng) và xuất Phiếu xác nhận ủng hộ PDF độc lập có ràng buộc `XOR` với phiếu thu bắt buộc (`#P30`–`#P32`, `#P35`).
- **Báo cáo Quỹ & Chế độ Công khai Sảnh (`US-010` — Nghị định `13/2023/NĐ-CP`):** Lọc theo đợt, khoảng ngày, khoảng tầng; bật `Public Mode` ẩn hoàn toàn CCCD, SĐT, hình thức nộp, mã phiếu và các dòng `0 VNĐ` trên giao diện HTML, tệp Excel (`5` cột) và tệp PDF niêm yết (`#P33`, `#P36`).
- **Báo cáo Nợ phí bắt buộc & Lịch sử nộp tiền (`US-011`):** Theo dõi công nợ kỳ thu, tỷ lệ thu theo dòng tiền, tra cứu lịch sử theo mã căn và xuất Excel/PDF tách biệt tuyệt đối khỏi quỹ tự nguyện (`#P34`, `#P36`).
- **Hồ sơ nghiệm thu, QA & Vận hành `v1.0`:** Báo cáo kiểm thử tổng hợp `FINAL_TEST_REPORT.md` (`539/539 PASS`, JaCoCo `93.10%`, PR `#189`), Báo cáo Final UAT `FINAL_UAT_REPORT.md` (`18/18 PASS`, `0` lỗi, PR `#193`), Hướng dẫn sử dụng `USER_GUIDE_V1.md`, Kịch bản Demo `DEMO_SCRIPT_V1.md` và Biên bản Retrospective `RETROSPECTIVE_FINAL.md` (`#P40`).

### Fixed
- **Bản vá sau UAT Sprint 3 (`#P47a`, `#P47b`):**
  - Chuyển đổi hiển thị thời gian sang múi giờ Việt Nam `Asia/Ho_Chi_Minh` (`GMT+7`) trên các giao diện thanh toán và báo cáo (`BUG-S3-01`, PR `#187`).
  - Xử lý xung đột khóa lạc quan `@Version` trả flash redirect HTML tiếng Việt với trình duyệt (`Accept: text/html`) và giữ `HTTP 409 Conflict` JSON cho API (`BUG-S3-02`, PR `#191`).
  - Định dạng dấu phân cách hàng nghìn và bổ sung 2 ô chữ ký **Người nộp tiền / Thủ quỹ** trên Phiếu thu PDF (`BUG-S3-03`, PR `#191`).

---

## [0.3.0] — 2026-12-22 *(Pre-release — Tag `v0.3.0` tại `0e47b92`)*

### Added
- **Biểu phí bắt buộc (`US-005` — Thông tư `02/2016/TT-BXD`):** Cấu hình, cập nhật và bật/tắt đơn giá Phí dịch vụ (`2,500 – 16,500 VNĐ/m²/tháng`) và Phí quản lý (`>= 7,000 VNĐ/m²/tháng`).
- **Lập bảng kê tự động hàng tháng (`US-006`):** Tính phí bằng `BigDecimal`, chụp diện tích thông thủy và chặn lập trùng kỳ.
- **Quầy thu ngân & Phiếu thu PDF (`US-007`):** Tra cứu nợ theo mã căn, gạch nợ trong `@Transactional` kèm khóa lạc quan `@Version`, sinh biên lai bất biến `MANDATORY_FEE` và xuất Phiếu thu PDF.
- **Báo cáo UAT Chặng 2:** `UAT_SCENARIOS_SPRINT_3.md` & `UAT_REPORT_SPRINT_3.md` (`16/16 PASS`, PR `#184`).

### Fixed
- Hoàn tất toàn bộ 5 gói vá lỗi UAT Sprint 1–2 (`#P42`–`#P45b`: trang `403` tiếng Việt, responsive Tablet `768x1024`, Việt hóa thông báo Căn hộ/Chủ hộ, cột Độ tuổi cư dân, hiển thị lỗi `minFloor > maxFloor`, form đổi trạng thái cư trú riêng, lọc từ khóa PDF và xử lý vượt `5 MB`).
- Điều hướng `ROLE_CASHIER` (`thuquy`) đáp thẳng `/cashier/payments` và phân quyền sidebar (`#P46a`, `#P46b`, PR `#181`, `#182`).
- Đồng bộ `architecture.md` khớp 1-1 cấu trúc gói Java và cập nhật mục 2.5 `08_phu_luc_tuan_thu_phap_ly.md` (PR `#180`).

---

## [0.2.0] — 2026-12-17 *(Pre-release — Tag `v0.2.0` tại `3e2d03f`)*

### Added
- **Mở rộng CSDL v1.0 (14 bảng PostgreSQL 17):** Hoàn thiện `database/schema.sql`, `permissions.sql`, `seed_data.sql` và bộ migration `002_sprint2_3_4_*.sql`.
- **Quản lý Nhân khẩu & Biến động Cư trú (`US-002`, `US-003` — Luật Cư trú 2020):** CRUD nhân khẩu, chặn trùng CCCD 12 số toàn cục, hỗ trợ trẻ em chưa có CCCD, đính kèm giấy tờ `<= 5 MB` kiểm tra chữ ký nhị phân (magic bytes), quản lý `Thường trú`/`Tạm trú`/`Tạm vắng` kèm ràng buộc ngày và `audit_logs`.
- **Báo cáo Nhân khẩu học Hành chính (`US-004`):** Lọc đa tiêu chí và xuất tệp `.xlsx` & `.pdf` khổ A4 ngang tiếng Việt (`NotoSans-Regular.ttf`).
- **Báo cáo UAT Chặng 1:** `UAT_SCENARIOS_SPRINT_2.md` & `UAT_REPORT_SPRINT_2.md` (`14/16 PASS`, `11/11 P0/P1 PASS`, PR `#153`).

### Fixed
- Việt hóa thông báo lỗi phân hệ Tài khoản BQT & Xác thực (`#P44`, PR `#151`).

---

## [0.1.0] — 2026-12-17 *(Pre-release — Tag `v0.1.0` tại `2f51066`)*

### Added
- **Nền tảng Pure Web Java 25 LTS + Spring Boot 3.5.16 + Thymeleaf + PostgreSQL 17** (bootstrap 7 bảng ban đầu).
- **Quản trị tài khoản BQT & Bảo mật (`US-SEC-01`, `US-SEC-02`, `NFR-02`):** Phân quyền RBAC, mật khẩu BCrypt cost 10, tự động khóa 15 phút sau lần nhập sai thứ 5 liên tiếp, đổi mật khẩu và `audit_logs`.
- **Quản lý Căn hộ 30 tầng & Chủ hộ/Lịch sử (`US-001`):** CRUD căn hộ 4 loại mặt bằng độc lập số tầng, tra cứu CCCD, gán/thay/sửa chủ hộ kèm lưu bản chụp lịch sử bất biến `household_head_history`.
- **Hồ sơ kiểm thử & UAT Sprint 1:** `SPRINT_1_TEST_REPORT.md` (`174/174 PASS`, JaCoCo `88.99%`) và `UAT_REPORT_SPRINT_1.md` (`21/22 PASS`, `19/19 P0/P1 PASS`).
