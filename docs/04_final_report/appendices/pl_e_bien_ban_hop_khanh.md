<!--
Người viết: Phạm Nam Khánh | Rà soát: Nguyễn Xuân Sơn | Hạn: 24/12 18:00 | Đầu vào: Biên bản họp thật | Đầu ra: PL E
Nguồn tái sử dụng trong repo:
  - docs/01_requirements_and_planning/07_traceability_matrix_va_quan_ly_rui_ro.md
  - docs/PROJECT_CONVENTIONS.md
  - docs/KE_HOACH_TRIEN_KHAI_SPRINT_2_3_4.md
  - docs/sprints/sprint-2-3-4/RETROSPECTIVE_FINAL.md
Hướng dẫn của template:
  - Ghi quyết định và lý do. Trình bày một đến hai biên bản tiêu biểu, còn lại dẫn link.
Trạng thái: Chờ rà soát
-->

# Biên bản họp nhóm {#sec:pl-e}

Phụ lục này tổng hợp danh sách các buổi họp mốc chính xuyên suốt quá trình triển khai dự án BlueMoon BFMS và trình bày chi tiết hai biên bản quyết định có ảnh hưởng lớn nhất tới thiết kế dữ liệu, phân công và lộ trình bàn giao phiên bản `v1.0.0`. Các biên bản và hồ sơ quyết định khác được lưu trữ trực tiếp trên kho mã nguồn của nhóm như liệt kê tại Bảng \ref{tbl:pl-e-danh-sach-buoi-hop}.

: Danh sách buổi họp {#tbl:pl-e-danh-sach-buoi-hop}

| STT | Ngày, thời lượng | Loại buổi họp | Người tham dự | Người ghi biên bản | Vị trí biên bản |
|---|---|---|---|---|---|
| 1 | 09/10/2026, 60 phút | Chốt khai phá yêu cầu và xử lý xung đột quỹ tự nguyện | Sơn, Hoà, Khánh, Đức Anh, Huy | Phạm Nam Khánh | `docs/01_requirements_and_planning/07_traceability_matrix_va_quan_ly_rui_ro.md` |
| 2 | 25/10/2026, 50 phút | Chốt WBS bốn Sprint và ma trận quản lý rủi ro | Sơn, Hoà, Khánh, Đức Anh, Huy | Phạm Nam Khánh | `docs/01_requirements_and_planning/09_ke_hoach_du_an_chi_tiet.md` |
| 3 | 04/11/2026, 45 phút | Đồng bộ dữ liệu bảy bảng Sprint 1 và quy ước kỹ thuật | Sơn, Hoà, Khánh, Đức Anh, Huy | Phạm Nam Khánh | Trình bày chi tiết tại Bảng \ref{tbl:pl-e-bien-ban-04-11} và `docs/PROJECT_CONVENTIONS.md` |
| 4 | 08/12/2026, 60 phút | Lập kế hoạch tổng Sprint 2 đến 4 và mở rộng CSDL 14 bảng | Sơn, Hoà, Khánh, Đức Anh, Huy | Phạm Nam Khánh | Trình bày chi tiết tại Bảng \ref{tbl:pl-e-bien-ban-08-12} và `docs/KE_HOACH_TRIEN_KHAI_SPRINT_2_3_4.md` |
| 5 | 16/12/2026, 25 phút | Phân loại lỗi UAT Sprint 1 và tách gói vá `#P42` đến `#P44` | Sơn, Hoà, Khánh, Đức Anh | Phạm Nam Khánh | `docs/sprints/sprint-2-3-4/github_issues_backlog.md` (PR `#152`, commit `6cf6cfa`) |
| 6 | 17/12/2026, 30 phút | Chốt phát hành `v0.1.0`, `v0.2.0` và gom gói vá Chặng 1 `#P45a`, `#P45b` | Sơn, Hoà, Khánh, Đức Anh, Huy | Phạm Nam Khánh | `docs/sprints/sprint-2-3-4/UAT_REPORT_SPRINT_2.md` (PR `#153`, PR `#163`) |
| 7 | 22/12/2026, 30 phút | Xử lý điều hướng Thủ quỹ `#P46a`, `#P46b`, đồng bộ tài liệu và chốt vá `#P47a`, `#P47b` | Sơn, Hoà, Khánh, Đức Anh, Huy | Phạm Nam Khánh | `docs/sprints/sprint-2-3-4/UAT_REPORT_SPRINT_3.md` (PR `#180`, `#181`, `#182`, `#184`, `#187`, `#191`) |
| 8 | 24/12/2026, 35 phút | Tổng kết Retrospective cuối kỳ và nghiệm thu phát hành `v1.0.0` | Sơn, Hoà, Khánh, Đức Anh, Huy | Phạm Nam Khánh | `docs/sprints/sprint-2-3-4/RETROSPECTIVE_FINAL.md` (PR `#203`, `#204`, `#205`) |

## Biên bản tiêu biểu 1: Đồng bộ dữ liệu và quy ước Sprint 1

Bảng \ref{tbl:pl-e-bien-ban-04-11} ghi nhận nội dung buổi họp kỹ thuật ngày 04/11/2026 nhằm tháo gỡ mâu thuẫn giữa bản đặc tả ban đầu và lược đồ cơ sở dữ liệu khi triển khai phân hệ tài khoản và căn hộ.

: Biên bản họp đồng bộ dữ liệu Sprint 1 ngày 04/11/2026 {#tbl:pl-e-bien-ban-04-11}

| Mục | Nội dung |
|---|---|
| Thời gian và hình thức | 21:00 đến 21:45 ngày 04/11/2026, họp trực tuyến cả năm thành viên. |
| Mục tiêu buổi họp | Thống nhất mô hình dữ liệu bảy bảng nền tảng Sprint 1, làm rõ quan hệ giữa người dùng, chủ hộ và căn hộ, đồng thời chuẩn hóa phân công điều phối và rà soát chéo. |
| Quyết định 1 và lý do | Dùng bảng `persons` làm nguồn hồ sơ cá nhân dùng chung với `users.person_id` duy nhất và tách rõ khái niệm chủ hộ đại diện khỏi chủ sở hữu. Lý do: tránh trùng lặp dữ liệu họ tên, CCCD, số điện thoại giữa bảng tài khoản và bảng cư dân. |
| Quyết định 2 và lý do | Lưu loại mặt bằng (`KIOT`, `COMMERCIAL`, `RESIDENTIAL`, `PENTHOUSE`) độc lập với số tầng từ 1 đến 30; trạng thái căn hộ chỉ gồm `VACANT` và `OCCUPIED`. Lý do: một số tầng khối đế có thể thay đổi công năng theo quyết định BQT, tránh ràng buộc cứng gây lỗi nhập liệu. |
| Quyết định 3 và lý do | Bảng lịch sử `household_head_history` tham chiếu trực tiếp hộ gia đình và lưu bản chụp bất biến; danh mục quan hệ cư trú được kiểm tra ở cuối giao dịch. Lý do: bảo toàn dấu vết thay đổi chủ hộ mà không xóa cứng dữ liệu cũ. |
| Quyết định 4 và lý do | Giữ phân công Khánh điều phối Sprint, BA và UAT (`PM-01`, `PM-02`, `BA-03`); Sơn tập trung cơ sở dữ liệu, Backend và rà soát nghiệm thu nội bộ (`PM-03`); Sơn và Hoà rà soát chéo Pull Request theo nguyên tắc không tự duyệt. Lý do: tránh chồng chéo trách nhiệm giữa vận hành hằng ngày và kiểm soát kỹ thuật. |
| Kết quả bàn giao sau họp | Cập nhật đồng bộ vào `docs/PROJECT_CONVENTIONS.md`, `database/schema.sql` và danh mục 24 gói việc Sprint 1 (138 giờ, 36 SP). |

## Biên bản tiêu biểu 2: Chốt kế hoạch tổng ba chặng Sprint 2 đến 4

Bảng \ref{tbl:pl-e-bien-ban-08-12} ghi nhận các quyết định kiến trúc và lịch trình then chốt ngày 08/12/2026 (cập nhật hạn hoàn tất về 24/12/2026 ngày 09/12/2026) để hoàn thiện trọn bộ 10 User Story còn lại của phiên bản `v1.0.0`.

: Biên bản họp chốt kế hoạch Sprint 2 đến 4 ngày 08/12/2026 {#tbl:pl-e-bien-ban-08-12}

| Mục | Nội dung |
|---|---|
| Thời gian và hình thức | 20:30 đến 21:30 ngày 08/12/2026, họp trực tuyến cả năm thành viên. |
| Mục tiêu buổi họp | Khóa sổ Sprint 1, chốt thiết kế mở rộng cơ sở dữ liệu cho toàn bộ phân hệ cư dân và tài chính, thống nhất thư viện xuất tệp và lộ trình ba chặng bàn giao. |
| Quyết định 1 và lý do | Mở rộng cơ sở dữ liệu PostgreSQL một lần duy nhất lên đủ 14 bảng ngay trong Chặng 0 theo hai đường song song gồm bộ khởi tạo mới và kịch bản nâng cấp `002_sprint2_3_4_*.sql`. Lý do: tránh xung đột lược đồ liên tục giữa các Sprint và bảo đảm mọi máy nâng cấp từ Sprint 1 khớp 100% với môi trường cài mới. |
| Quyết định 2 và lý do | Khóa cứng các ràng buộc pháp lý ở tầng cơ sở dữ liệu gồm `DECIMAL(12,2)`, cột `@Version` chống thanh toán trùng trên `invoices`, ràng buộc `CHECK XOR` trên `receipts` tách biệt phí bắt buộc với quỹ tự nguyện và trigger chỉ cho phép chèn mới trên biên lai. Lý do: bảo đảm an toàn tài chính theo chiều sâu kể cả khi giao diện phát sinh lỗi. |
| Quyết định 3 và lý do | Chọn Apache POI (`poi-ooxml`) xuất Excel và OpenPDF nhúng font tiếng Việt `NotoSans-Regular.ttf` xuất PDF; tệp đính kèm cư dân giới hạn tối đa 5 MB lưu ngoài mã nguồn bằng tên UUID. Lý do: đáp ứng chuẩn biểu mẫu tiếng Việt không vỡ dấu và ngăn lỗ hổng ghi đè đường dẫn tệp. |
| Quyết định 4 và lý do | Chia triển khai thành ba chặng nối tiếp tương ứng các mốc `v0.2.0`, `v0.3.0`, `v1.0.0`, gối đầu Backend chặng sau và giữ hai ngày đệm 23/12 đến 24/12 cho kiểm thử UAT tổng thể trên PostgreSQL 17. Lý do: phát hiện và sửa sớm lỗi tích hợp theo từng chặng thay vì dồn toàn bộ vào cuối kỳ. |
| Kết quả bàn giao sau họp | Ban hành `docs/KE_HOACH_TRIEN_KHAI_SPRINT_2_3_4.md` và danh mục 45 gói công việc 2 đến 4 giờ trong `docs/sprints/sprint-2-3-4/github_issues_backlog.md`. |
