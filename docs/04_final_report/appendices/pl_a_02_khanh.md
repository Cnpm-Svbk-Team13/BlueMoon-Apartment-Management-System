<!--
Người viết: Phạm Nam Khánh | Rà soát: Nguyễn Hợp Huy | Hạn: 24/12 12:00 (C8) | Đầu vào: Lịch sử chat/PR thật | Đầu ra: C8 (Phạm Nam Khánh)
Nguồn tái sử dụng trong repo:
  - git log của tác giả PhKah / Phạm Nam Khánh
  - docs/sprints/sprint-1/UAT_SCENARIOS_SPRINT_1.md, UAT_REPORT_SPRINT_1.md
  - docs/sprints/sprint-2-3-4/UAT_SCENARIOS_SPRINT_2.md, UAT_REPORT_SPRINT_2.md
  - docs/sprints/sprint-2-3-4/UAT_SCENARIOS_SPRINT_3.md, UAT_REPORT_SPRINT_3.md
  - docs/sprints/sprint-2-3-4/FINAL_UAT_REPORT.md
  - docs/02_design_and_architecture/architecture.md
  - docs/01_requirements_and_planning/08_phu_luc_tuan_thu_phap_ly.md
Hướng dẫn của template:
  - Ghi ngay trong ngày. Bảng A.1 cho các lần có ảnh hưởng tới sản phẩm nộp; Bảng A.2 gộp các lần dùng nhỏ. Cột quan trọng nhất là giữ, sửa, bỏ và lý do.
Trạng thái: Chờ rà soát
-->

## Nhật ký sử dụng AI — Phạm Nam Khánh

### Bảng A.1 — Các lần sử dụng AI có ảnh hưởng tới sản phẩm

: Nhật ký sử dụng AI (Phạm Nam Khánh) {#tbl:pl-a-nhat-ky-khanh}

| Mã, ngày, thành viên | Công đoạn, sản phẩm | Công cụ, mô hình | Mục đích | Prompt chính | Kết quả AI tạo ra | Giữ, sửa, bỏ và lý do | Cách kiểm chứng | Mức AI, minh chứng |
|---|---|---|---|---|---|---|---|---|
| `AI-021`, 14/12, Phạm Nam Khánh | Kế hoạch và bộ 22 kịch bản UAT Sprint 1 (`#P02`) | Antigravity (Gemini) | Soạn bộ kịch bản UAT bám sát tiêu chí chấp nhận và mã nguồn thực tế cho đăng nhập, tài khoản, căn hộ và chủ hộ | Lập kế hoạch và viết bộ kịch bản UAT Sprint 1 theo quy trình 6 bước dựa trên tài liệu User Story và mã nguồn hiện có | Sinh bộ 22 kịch bản có truy vết `US-SEC-01`, `US-SEC-02`, `US-001` và `NFR-01` đến `NFR-04` | Giữ cấu trúc 6 bước và ma trận truy vết; điều chỉnh lại các trường hợp biên theo đúng dữ liệu mẫu PostgreSQL để tránh sai kỳ vọng | Đối chiếu từng kịch bản với `05_chi_tiet_us_va_acceptance_criteria.md` và `database/seed_data.sql` | 2, commit `328a12b` (PR `#138`) |
| `AI-022`, 14/12, Phạm Nam Khánh | Thực thi UAT Sprint 1 và lập `UAT_REPORT_SPRINT_1.md` (`#P03`) | Antigravity (Gemini + Chrome DevTools) | Hỗ trợ chạy kịch bản trên trình duyệt kết nối PostgreSQL 17, tổng hợp số liệu hiệu năng và lập báo cáo kết quả | Chạy 22 kịch bản UAT Sprint 1 trên Chrome với PostgreSQL thật, kiểm tra `audit_logs` và xuất báo cáo kèm Bug Log | Ghi nhận kết quả 21/22 đạt, phát hiện 2 lỗi Major (`BUG-02` Tablet, `BUG-03` tiếng Anh) và 4 lỗi Minor | Giữ toàn bộ bằng chứng đo thực tế; tự soát lại phân mức độ nghiêm trọng và đề xuất chấp nhận có điều kiện theo quy định | Xác minh trực tiếp truy vấn `psql` trên PostgreSQL 17.12, chụp ảnh khung hình Tablet và gửi PR rà soát | 2, commit `bc5dbee` (PR `#139`) |
| `AI-023`, 16/12, Phạm Nam Khánh | Đối chiếu lỗi UAT Sprint 1 và lập gói sửa lỗi `#P42` đến `#P44` | Antigravity (Gemini) | So sánh Bug Log Sprint 1 với backlog Sprint 2 đến 4 để không bỏ sót lỗi và tránh xung đột nhánh giữa các thành viên | Kiểm tra lỗi nào trong `UAT_REPORT_SPRINT_1.md` chưa có trong backlog Sprint 2 đến 4 và tách issue sửa lỗi | Đề xuất 3 gói việc tách biệt theo tầng mã nguồn gồm `#P42` (FE Đức Anh), `#P43` (Căn hộ/Chủ hộ Sơn), `#P44` (Tài khoản/Xác thực Hoà) | Giữ cách tách theo thành viên để tránh xung đột Git; tự điều chỉnh thời hạn về mốc 17/12 và 19/12 cho khớp lịch nhóm | Rà soát trực tiếp file backlog và mở issue thực tế trên GitHub | 2, commit `6cf6cfa` (PR `#152`) |
| `AI-024`, 17/12, Phạm Nam Khánh | Kịch bản và báo cáo UAT Chặng 1 `#P18` (`US-002` đến `US-004`) | Antigravity (Gemini + Chrome DevTools) | Soạn 16 kịch bản Chặng 1, hỗ trợ chạy UAT trên PostgreSQL 17 và kiểm tra tệp Excel, PDF nhân khẩu | Lập và chạy 16 kịch bản UAT Chặng 1 cho phân hệ cư dân, tệp đính kèm 5 MB và xuất Excel, PDF hành chính | Tạo bộ 16 kịch bản và báo cáo 14/16 đạt, phát hiện 4 lỗi Minor (`BUG-S2-01` đến `BUG-S2-04`) | Giữ kết quả đo và kiểm tra magic bytes tệp đính kèm; bỏ qua bước dùng `upload_file` bị chặn quyền và chuyển sang kiểm chứng tải tệp qua `curl` kết hợp kiểm tra trên Chrome | Giải nén XML kiểm tra `.xlsx`, dựng ảnh QuickLook kiểm tra dấu tiếng Việt `.pdf` và đối soát `audit_logs` | 2, commit `8fd60c2` (PR `#153`) |
| `AI-025`, 17/12, Phạm Nam Khánh | Kế hoạch phát hành SemVer và ghi chú phát hành `v0.1.0` đến `v0.3.0` | Antigravity (Gemini) | Xác định chiến lược cắt bản phát hành khi các nhánh sprint hợp nhất đan xen trên `main` và soạn mẫu Release Notes | Phân tích các hướng tạo release khi các sprint merge không tuần tự, dự đoán và đối chiếu kết quả kiểm thử cổng chất lượng | So sánh hai hướng và đề xuất Hướng 1 gắn tag tuyến tính kèm danh sách mã gối đầu và Known Issues | Giữ chiến lược Hướng 1; tự thực hiện chạy `clean verify -Psprint1-quality`, đối chiếu hash commit `2f51066`, `3e2d03f`, `0e47b92` và tự đẩy tag trên GitHub | Đối chiếu `git log`, kết quả Surefire và báo cáo JaCoCo tại từng mốc phát hành | 2, các tag `v0.1.0`, `v0.2.0`, `v0.3.0` |
| `AI-026`, 22/12, Phạm Nam Khánh | Đồng bộ `architecture.md` và mục 2.5 `08_phu_luc_tuan_thu_phap_ly.md` | Antigravity (Gemini) | Rà soát sai lệch giữa tài liệu thiết kế kiến trúc, phụ lục pháp lý với cấu trúc gói Java và cơ chế Public Mode thực tế | Kiểm tra bất tương đồng giữa `architecture.md` với mã nguồn thực tế và cập nhật mục 2.5 phụ lục pháp lý theo cơ chế ẩn hoàn toàn CCCD, SĐT | Đề xuất tách rõ 3 tầng vật lý và 4 lớp logic khớp 1-1 gói Java, loại bỏ mô tả Virtual Threads chưa cài đặt và cập nhật cơ chế ẩn cột Public Mode | Giữ các chỉnh sửa khớp mã nguồn; giới hạn phạm vi sửa đúng mục 2.5 theo yêu cầu, không thay đổi các điều khoản pháp lý khác | Kiểm chứng số lượng lớp trong `src/main/java` bằng lệnh tìm kiếm và mở PR rà soát | 2, commits `f255722`, `4831080` (PR `#180`) |
| `AI-027`, 22/12, Phạm Nam Khánh | Kịch bản và báo cáo UAT Chặng 2 `#P29` (`US-005` đến `US-007`) | Antigravity (Gemini + Chrome DevTools) | Soạn và chạy 16 kịch bản cho biểu phí, bảng kê, quầy thu ngân `@Version`, kiểm chứng phiếu thu PDF và hồi quy lỗi Sprint 1 đến 2 | Chạy UAT Chặng 2 trên PostgreSQL 17 sau khi merge bản vá điều hướng Thủ quỹ `#P46a`, `#P46b` và lập báo cáo | Hoàn thiện 16/16 kịch bản đạt và phát hiện 3 quan sát Minor gồm `BUG-S3-01` múi giờ UTC, `BUG-S3-02` phản hồi 409 dạng JSON và `BUG-S3-03` định dạng số PDF | Giữ toàn bộ bằng chứng đo thực tế; chủ động mở trước 2 gói vá điều hướng Thủ quỹ trước khi chạy và tách 3 lỗi Minor thành `#P47a`, `#P47b` | Kiểm chứng trực tiếp phản hồi `HTTP 409`, mở ảnh render `REC-INV-2.pdf`, `REC-INV-3.pdf` và truy vấn PostgreSQL 17 | 2, commits `3cd3d95`, `2013ad9` (PR `#184`) |
| `AI-028`, 23/12, Phạm Nam Khánh | Chạy Final UAT tổng thể `v1.0` và lập `FINAL_UAT_REPORT.md` (`#P39`) | Antigravity (Gemini + Chrome DevTools) | Kiểm thử đầu cuối 4 luồng cốt lõi trên PostgreSQL 17 gồm quỹ tự nguyện 0 VNĐ, Public Mode, báo cáo nợ phí và hồi quy `#P47a`, `#P47b` | Chạy UAT tổng thể `v1.0` trên Chrome kết nối PostgreSQL 17 sạch, kiểm tra tệp Excel, PDF và lập `FINAL_UAT_REPORT.md` | Hoàn thiện báo cáo 18/18 kịch bản đạt, 0 lỗi Blocker/Critical/Major/Minor và đóng sạch 13/13 lỗi UAT 4 Sprint | Giữ kết quả kiểm chứng thực tế; bổ sung ghi nhận minh bạch về phạm vi sinh hóa đơn 7 căn và cách tính tỷ lệ thu theo dòng tiền; sửa lại tham số `expectedVersion` khi kiểm chứng `HTTP 302/409` | Mở trực quan 5 ảnh PDF (`REC-INV-2`, `REC-FUND-3`, `REC-FUND-4`, `fund-public`, `debt-2026-11`), giải nén 3 tệp `.xlsx` và thử `UPDATE`/`DELETE` trên PostgreSQL 17 | 2, commit `a50f945` (PR `#193`) |

### Bảng A.2 — Các lần sử dụng AI nhỏ

: Các lần sử dụng AI nhỏ của Phạm Nam Khánh {#tbl:pl-a-su-dung-nho-khanh}

| Ngày | Công cụ, mô hình | Mục đích ngắn | Kết quả và quyết định |
|---|---|---|---|
| 09/12 | Antigravity (Gemini) | Rà soát lại hạn chót các sprint và danh sách 45 phần việc trong backlog | Đối chiếu với trưởng nhóm trước khi cập nhật commit `07330c7` |
| 18/12 | Antigravity (Gemini) | Kiểm tra nguyên nhân lỗi `HTTP 429` khi tải Maven Wrapper trên GitHub Actions | Xác định do giới hạn tần suất Maven Central, chọn chạy lại job thay vì sửa cấu hình build |
| 20/12 | Antigravity (Gemini) | Rà soát chéo chất lượng nhánh sửa lỗi Việt hóa `#P43` và ghi nhận phương pháp bám sát mục tiêu | Giữ các nhận xét có bằng chứng từ diff thực tế, lưu vào ghi chú điều phối nội bộ |
| 22/12 | Antigravity (Gemini) | Kiểm tra nhanh PR `#181` và PR `#182` về điều hướng Thủ quỹ trước khi chạy UAT Chặng 2 | Xác nhận khớp tiêu chí chấp nhận và cho chạy UAT ngay sau khi merge |
