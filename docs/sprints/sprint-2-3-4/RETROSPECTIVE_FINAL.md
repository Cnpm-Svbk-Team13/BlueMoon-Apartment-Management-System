# BIÊN BẢN TỔNG KẾT & RETROSPECTIVE CUỐI KỲ — BLUEMOON BFMS v1.0
## Học phần: Nhập môn Công nghệ Phần mềm (IT3180) — Nhóm 13, SoICT / HUST

- **Mã phần việc:** `#P40` (`PM-S4-01`) — GitHub Issue `#125`
- **Ngày tổng kết:** `24/12/2026`
- **Người chủ trì & lập biên bản:** Phạm Nam Khánh (TV1 — Điều phối Sprint / BA & UAT)
- **Thành viên tham dự:** Nguyễn Xuân Sơn (TV2 — Trưởng nhóm), Phạm Thái Hoà (TV3 — Tech Lead), Nghiêm Đức Anh (TV4 — Frontend), Nguyễn Hợp Huy (TV5 — QA), Phạm Nam Khánh (TV1 — PM/BA/UAT)

---

## 1. Tổng kết kết quả đạt được so với kế hoạch ban đầu

| Hạng mục | Mục tiêu kế hoạch `v1.0` | Kết quả thực tế đến `24/12/2026` | Đánh giá |
|---|---|---|---|
| **Phạm vi User Stories** | `13/13` US (`US-SEC-01/02`, `US-001` → `US-011`) | Hoàn tất **`13/13` US (`100%`)** trên `main` (`d0857c2`) | **Đạt** |
| **Cơ sở dữ liệu PostgreSQL** | 14 bảng chuẩn hóa, role ít quyền, append-only | Hoàn tất `schema.sql`, `permissions.sql`, `seed_data.sql` và migration `002`, kiểm chứng trên PostgreSQL `17.12` | **Đạt** |
| **Kiểm thử tự động & Độ phủ** | Quality Gate `-Psprint1-quality`, JaCoCo `>= 85%` | **`539/539` PASS** (`44` lớp test, `8/8` test PostgreSQL thật), JaCoCo `service+controller` đạt **`93.10%`** (`2,579/2,770` dòng, [FINAL_TEST_REPORT.md](FINAL_TEST_REPORT.md)) | **Vượt mục tiêu** |
| **Kiểm thử chấp nhận (UAT)** | `0` Blocker / `0` Critical trên Chrome + PostgreSQL thật | Final UAT `#P39`: **`18/18` PASS (`100%`)**, `0` Blocker/Critical/Major/Minor; đóng sạch `13/13` lỗi UAT Sprint 1–3 ([FINAL_UAT_REPORT.md](FINAL_UAT_REPORT.md)) | **Đạt** |
| **Lộ trình phát hành (SemVer)** | `v0.1.0` → `v0.2.0` → `v0.3.0` → `v1.0.0` | Đã phát hành `v0.1.0` (`2f51066`), `v0.2.0` (`3e2d03f`), `v0.3.0` (`0e47b92`); sẵn sàng đóng băng nhánh `release/v1.0` và gắn tag **`v1.0.0`** | **Đúng tiến độ** |
| **Báo cáo cuối kỳ IT3180** | Nộp PDF + Checklist `.xlsx` ngày `25/12/2026` | Đang hoàn thiện trên nhánh `docs/final-report` (đã xong Ch1, Ch2.3, Ch4, Ch5.2–5.5, Ch6, Ch7, Ch9.4–9.5, C1/C3/C5/C6) | **Đang bám sát hạn** |

---

## 2. Rà soát đóng bảng Kanban & Trạng thái các gói công việc (`#P01` → `#P47b`)

| Chặng / Nhóm công việc | Phạm vi gói việc | Trạng thái Kanban | Ghi chú nghiệm thu |
|---|---|---|---|
| **Chặng 0 — Khóa sổ Sprint 1 & Mở rộng DB** | `#P01` → `#P10` | **Đã hoàn thành / Đóng** | Đã merge `main`, phát hành `v0.1.0`. |
| **Chặng 1 (Sprint 2) — Cư dân, Cư trú & Báo cáo** | `#P11` → `#P18`, `#P42` → `#P45b` | **Đã hoàn thành / Đóng** | Đã merge `main`, phát hành `v0.2.0`, đóng sạch `BUG-01..06` và `BUG-S2-01..04`. |
| **Chặng 2 (Sprint 3) — Biểu phí, Bảng kê & Gạch nợ** | `#P19` → `#P29`, `#P46a/b`, `#P47a/b` | **Đã hoàn thành / Đóng** | Đã merge `main`, phát hành `v0.3.0`, đóng sạch `BUG-S3-01..03` (PR `#187`, `#191`). |
| **Chặng 3 (Sprint 4) — Quỹ tự nguyện, Public Mode & Báo cáo** | `#P30` → `#P39` | **Đã hoàn thành / Đóng** | `#P38` (PR `#189`) và `#P39` (PR `#193`) đã merge lên `main` (`d0857c2`). |
| **Bàn giao cuối kỳ & Ký nghiệm thu** | `#P40`, `#P41a`, `#P41b` | **Đang chốt cuối `24/12`** | `#P40` hoàn tất trong PR này; `#P41a` (Sơn ký `PM-03`) đã mở PR `docs/signoff-p41a-v1-acceptance-126` chờ Hoà duyệt; còn `#P41b` (Hoà ký kiến trúc) để cắt `v1.0.0`. |

> **Lưu ý quản trị bảng Kanban:** Các issue phát sinh riêng cho việc rà soát câu chữ Báo cáo cuối kỳ (`[Report-Only][Docs]`) trên nhánh `docs/final-report` không làm thay đổi phạm vi hay số liệu sản phẩm `v1.0` và được tách khỏi bảng tổng hợp tiến độ kỹ thuật.

---

## 3. Retrospective theo mô hình Start / Stop / Continue

### 3.1. Continue (Điểm làm tốt cần duy trì)
- **Thiết kế DB-first & Phòng thủ theo chiều sâu:** Khóa sớm lược đồ 14 bảng (`#P08`–`#P09`) với `DECIMAL(12,2)`, `CHECK XOR` trên `receipts`, trigger `append-only` và role ít quyền `bluemoon_app` giúp loại bỏ hoàn toàn lỗi lệch dữ liệu tài chính từ gốc.
- **Kỷ luật review chéo & Quality Gate tự động:** Nguyên tắc Sơn–Hoà duyệt chéo PR kết hợp cổng Maven `-Psprint1-quality` (`>= 85%`) giúp độ phủ đạt `93.10%` và `539/539` test xanh.
- **UAT thực tế trên trình duyệt + PostgreSQL thật theo từng chặng:** Thực thi sớm ở cuối mỗi chặng giúp phát hiện và xử lý triệt để 13 lỗi UX/hiển thị thực tế (`BUG-01..06`, `BUG-S2-01..04`, `BUG-S3-01..03`) trước khi đóng băng `v1.0.0`.
- **Chiến lược phát hành tuyến tính (Hướng 1 — Trunk-Based):** Gắn tag rõ ràng từng mốc `v0.1.0` → `v0.2.0` → `v0.3.0` kèm minh bạch mã gối đầu và Known Issues giúp kiểm soát phiên bản sạch mà không làm gián đoạn tốc độ tích hợp.

### 3.2. Stop (Điểm hạn chế cần chấm dứt ở dự án sau)
- **Merge tính năng trước khi đồng bộ tài liệu & điều hướng phụ trợ:** Ở Chặng 2, có thời điểm Controller mới merge trước test khiến độ phủ JaCoCo sát ngưỡng `85.14%`, và vai trò `thuquy` thiếu nhánh redirect riêng đến tận trước UAT mới phát hiện (`#P46a/b`).
- **Trễ đồng bộ hợp đồng tài liệu (C1/C3) khi viết báo cáo song song:** Việc chậm chốt danh sách mã `UC` khiến các thành viên phải dùng mã tạm và mất thêm vòng rà soát chéo để chuẩn hóa thuật ngữ (như từ *"che"* vs *"ẩn hoàn toàn"* ở Public Mode, hay trùng dải mã `AI-001`–`AI-003`).
- **Tạo nhãn/thông báo lỗi tiếng Anh lẫn tiếng Việt ở giai đoạn đầu:** Gây phát sinh thêm 3 gói sửa lỗi Việt hóa (`#P42`–`#P44`) sau Sprint 1.

### 3.3. Start (Cải tiến áp dụng cho giai đoạn v2.0 hoặc dự án tiếp theo)
- **Thống nhất ngay từ Sprint 1 bộ từ điển nhãn tiếng Việt, múi giờ `Asia/Ho_Chi_Minh` và định dạng số tiền chung** giữa HTML, Excel và PDF.
- **Thêm cache `~/.m2/wrapper` trong GitHub Actions CI** để tránh lỗi `HTTP 429` ngẫu nhiên khi tải Maven Wrapper từ Maven Central.
- **Chốt các hợp đồng mã định danh (C1/C3) và phân dải nhật ký AI trước khi chia nhánh viết báo cáo** để tránh xung đột mã chéo.

---

## 4. Hành động chốt cuối để phát hành `v1.0.0` (`24/12 – 25/12/2026`)
1. Merge PR `#P40` (`docs/p40-hdsd-demo-retro`) vào `main` và đóng Issue `#125` cùng các Issue đã hoàn thành trên bảng Kanban.
2. **Sơn (TV2)** hoàn tất ký nghiệm thu `#P41a` (`PM-03`) và **Hoà (TV3)** xác nhận `#P41b` trên `FINAL_UAT_REPORT.md`.
3. Tách nhánh đóng băng `release/v1.0`, cập nhật `<version>1.0.0</version>` trong `pom.xml`, gắn tag **`v1.0.0`**, đính kèm tệp `.jar` trên GitHub Release.
4. Hợp nhất nhánh `docs/final-report` vào `main`, gắn tag `report-final` và nộp `bao_cao.pdf` + `20261_IT3180_Nhom_13_Checklist.xlsx` ngày `25/12/2026`.
