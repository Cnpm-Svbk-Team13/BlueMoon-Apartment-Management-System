<!--
Người viết: Phạm Nam Khánh | Rà soát: Phạm Thái Hoà | Hạn: 23/12 17:00 | Đầu vào: C1 | Đầu ra: Ch3.1–3.3
Nguồn tái sử dụng trong repo:
  - docs/01_requirements_and_planning/09_ke_hoach_du_an_chi_tiet.md
  - docs/01_requirements_and_planning/10_ke_hoach_quan_ly_rui_ro_toan_dien.md
  - docs/KE_HOACH_CHI_TIET_SPRINT_1.md
  - docs/KE_HOACH_TRIEN_KHAI_SPRINT_2_3_4.md
  - docs/sprints/sprint-1/github_issues_backlog.md
  - docs/sprints/sprint-2-3-4/github_issues_backlog.md
Hướng dẫn của template:
  - Dung lượng gợi ý: 5-7 trang. Chỉ trình bày kế hoạch; kết quả thực tế để ở Chương 11. Viết từ đầu dự án, không lập lại sau khi hoàn thành.
Trạng thái: Chờ rà soát
-->

# KẾ HOẠCH VÀ TỔ CHỨC DỰ ÁN {#sec:ch3}

Chương này trình bày cơ cấu phân công nhân sự, nhịp vận hành quy trình phát triển lặp, kế hoạch bốn Sprint, quy ước quản lý kho mã nguồn, kế hoạch phòng ngừa rủi ro và nguyên tắc sử dụng AI được nhóm thống nhất trước khi bước vào cài đặt. Toàn bộ kết quả thực hiện thực tế và số liệu đối chiếu so với kế hoạch được đánh giá riêng tại Chương 11.

## Tổ chức nhóm

Nhóm gồm năm thành viên, áp dụng nguyên tắc mỗi hạng mục có một người chịu trách nhiệm chính và một người dự phòng để tránh phụ thuộc vào cá nhân duy nhất. Mọi thành viên đều đảm nhận trực tiếp phần việc kỹ thuật hoặc kiểm chứng hệ thống trên môi trường thực tế, không tồn tại vai trò chỉ quản lý thuần túy. Cơ cấu phân vai sau khi chuẩn hóa ngày 01/11/2026 được trình bày tại Bảng \ref{tbl:ch3-vai-tro-va-trach-nhiem}.

: Vai trò và trách nhiệm {#tbl:ch3-vai-tro-va-trach-nhiem}

| Thành viên | Vai trò Scrum | Lĩnh vực kỹ thuật phụ trách | Trách nhiệm chính | Người dự phòng |
|---|---|---|---|---|
| Nguyễn Xuân Sơn | Trưởng nhóm, lập trình viên | Cơ sở dữ liệu PostgreSQL, Backend lõi | Thiết kế lược đồ, phân quyền và dữ liệu mẫu PostgreSQL; triển khai căn hộ, chủ hộ, cư dân, báo cáo nợ phí và công khai quỹ; rà soát Pull Request của Hoà; chốt phạm vi và xác nhận nghiệm thu nội bộ. | Phạm Thái Hoà |
| Phạm Thái Hoà | Dẫn dắt kỹ thuật, lập trình viên | Kiến trúc Pure Web, bảo mật, Backend tài chính | Khởi tạo khung ứng dụng, cấu hình Spring Security và RBAC; triển khai xác thực, tài khoản, biểu phí, lập hóa đơn tự động, gạch nợ quầy, phiếu thu PDF và quỹ tự nguyện; rà soát Pull Request của Sơn và nhóm. | Nguyễn Xuân Sơn |
| Phạm Nam Khánh | Điều phối Sprint, phân tích nghiệp vụ | Kịch bản UAT, kiểm chứng PostgreSQL, quản trị phát hành | Vận hành bảng Kanban, họp hằng ngày và gỡ trở ngại; chuẩn hóa User Story và truy vết; soạn và thực thi kiểm thử chấp nhận UAT trên trình duyệt kết nối PostgreSQL 17; điều phối phát hành theo chuẩn SemVer và tài liệu vận hành. | Nguyễn Hợp Huy |
| Nghiêm Đức Anh | Lập trình viên giao diện | Giao diện Thymeleaf, biểu mẫu, tương tác người dùng | Xây dựng bố cục dùng chung, giao diện đăng nhập, quản trị tài khoản, căn hộ, nhân khẩu, biểu phí, bảng kê, quầy thu ngân, quỹ tự nguyện và báo cáo; xử lý tương thích khung hình Tablet và biên tập tài liệu hướng dẫn. | Nguyễn Xuân Sơn |
| Nguyễn Hợp Huy | Chuyên trách bảo đảm chất lượng | Kiểm thử tự động, kiểm thử đồng thời, độ phủ mã nguồn | Thiết kế đồ thị luồng điều khiển, bảng quyết định, kiểm thử đơn vị, MockMvc và kiểm thử đồng thời trên PostgreSQL thật; giám sát độ phủ JaCoCo tối thiểu 85% trên tầng Service và Controller; tổng hợp báo cáo kiểm thử. | Phạm Nam Khánh |

## Quy trình làm việc

Nhóm áp dụng quy trình phát triển lặp theo Scrum rút gọn kết hợp bảng GitHub Projects bốn cột gồm Backlog, To Do, In Progress và Done. Nhịp họp được giữ gọn để phù hợp lịch học của sinh viên nhưng vẫn bảo đảm minh bạch tiến độ và xử lý sớm các điểm nghẽn liên tầng, như tổng hợp tại Bảng \ref{tbl:ch3-nhip-lam-viec-va-hop-nhom}.

: Nhịp làm việc và các buổi họp nhóm {#tbl:ch3-nhip-lam-viec-va-hop-nhom}

| Buổi | Thời điểm, thời lượng | Nội dung | Kết quả lưu lại |
|---|---|---|---|
| Lập kế hoạch Sprint | Đầu mỗi Sprint hoặc Chặng, 45 phút | Chốt Sprint Goal, chọn hạng mục từ Product Backlog, rã thẻ công việc 2 đến 4 giờ và thống nhất phụ thuộc bàn giao giữa các tầng. | Danh mục Issue trên GitHub Projects và kế hoạch Sprint |
| Cập nhật tiến độ hằng ngày | 21:00 mỗi ngày làm việc, 10 đến 15 phút | Mỗi thành viên tự cập nhật tiến độ công việc của mình, nêu điểm vướng kỹ thuật cho Sơn hoặc Hoà và trở ngại tiến độ cho Khánh điều phối. | Ghi chú trạng thái trên bảng Kanban và kênh trao đổi nhóm |
| Rà soát mã nguồn và tích hợp | Xuyên suốt Sprint khi mở Pull Request | Kiểm tra kiến trúc bốn tầng, truy vết mã yêu cầu, kết quả CI tự động và kiểm thử liên quan theo nguyên tắc không tự phê duyệt. | Bình luận rà soát và lượt phê duyệt trên từng Pull Request |
| Trình diễn cuối Sprint | Cuối mỗi chặng, 30 đến 45 phút | Người triển khai trình diễn trực tiếp phần mềm chạy trên PostgreSQL 17; Khánh đối chiếu kết quả UAT và Sơn kiểm tra bằng chứng nghiệm thu nội bộ. | Báo cáo UAT từng chặng và danh sách lỗi cần xử lý |
| Cải tiến cuối kỳ | Sau hoàn tất kiểm thử tổng thể, 30 phút | Nhìn lại quy trình phối hợp theo mô hình giữ nguyên, dừng lại và bắt đầu áp dụng; chốt bài học cho giai đoạn sau. | Biên bản tổng kết và cải tiến cuối kỳ |

Để tránh tình trạng đánh dấu hoàn thành khi mã chỉ biên dịch thành công trên bộ nhớ tạm, nhóm thống nhất Định nghĩa hoàn thành gồm bảy tiêu chí kiểm tra được trong Bảng \ref{tbl:ch3-dinh-nghia-hoan-thanh-definition-of-done}. Mọi công việc thiếu bằng chứng kiểm tra vẫn giữ trạng thái mở trên bảng công việc.

: Định nghĩa hoàn thành (Definition of Done) {#tbl:ch3-dinh-nghia-hoan-thanh-definition-of-done}

| STT | Tiêu chí | Cách kiểm tra | Người xác nhận |
|---|---|---|---|
| 1 | Truy vết đầy đủ yêu cầu và phạm vi | Issue và Pull Request ghi rõ mã `US`, `RAW` hoặc `NFR` liên quan, không phát sinh tính năng ngoài phạm vi. | Phạm Nam Khánh |
| 2 | Tuân thủ kiến trúc Pure Web và bốn bất biến nghiệp vụ | Rà soát mã nguồn bảo đảm tách lớp Controller, Service, Repository, Entity; tiền tệ và diện tích dùng `BigDecimal`; không gộp quỹ tự nguyện vào công nợ. | Nguyễn Xuân Sơn, Phạm Thái Hoà |
| 3 | Biên dịch sạch và đạt ngưỡng độ phủ kiểm thử tự động | Chạy `clean verify -Psprint1-quality` đạt 0 lỗi kiểm thử và độ phủ dòng lệnh JaCoCo gộp Service và Controller tối thiểu 85%. | Nguyễn Hợp Huy |
| 4 | Xác minh ràng buộc dữ liệu trên PostgreSQL 17 thật | Chạy kịch bản kiểm tra DDL, khóa ngoại, chỉ mục duy nhất, trigger bất biến và kiểm thử đồng thời trên PostgreSQL cô lập thay vì chỉ dùng H2. | Nguyễn Xuân Sơn, Nguyễn Hợp Huy |
| 5 | Rà soát mã nguồn chéo và không lộ bí mật | Có phê duyệt của Sơn hoặc Hoà theo quy tắc không tự duyệt; không đưa mật khẩu, chuỗi kết nối thật hay dữ liệu công dân thật vào kho mã nguồn. | Nguyễn Xuân Sơn, Phạm Thái Hoà |
| 6 | Kiểm soát chất lượng phần việc có AI hỗ trợ | Tác giả giải thích được toàn bộ mã hoặc tài liệu đề xuất, đối chiếu với đặc tả gốc, chạy kiểm chứng thực tế và ghi nhật ký AI khi có ảnh hưởng tới sản phẩm. | Người rà soát Pull Request |
| 7 | Nghiệm thu nghiệp vụ trên trình duyệt | Thực thi kịch bản UAT trực tiếp trên trình duyệt kết nối PostgreSQL 17 với 0 lỗi nghiêm trọng và lưu biên bản kiểm tra. | Phạm Nam Khánh, Nguyễn Xuân Sơn |

## Kế hoạch sprint

Theo hồ sơ phân rã công việc ban đầu, dự án được hoạch định thành bốn Sprint tương ứng bốn mốc phiên bản `v0.1.0`, `v0.2.0`, `v0.3.0` và `v1.0.0`. Sau khi khóa sổ giai đoạn nền tảng Sprint 1, nhóm hợp nhất lịch triển khai ba Sprint cuối thành kế hoạch tổng ba chặng nối tiếp từ 08/12/2026 đến 24/12/2026 với chiến lược mở rộng cơ sở dữ liệu lên 14 bảng trong một lần duy nhất nhằm giảm xung đột tích hợp. Kế hoạch tổng thể bốn Sprint được trình bày tại Bảng \ref{tbl:ch3-ke-hoach-cac-sprint}.

: Kế hoạch các sprint {#tbl:ch3-ke-hoach-cac-sprint}

| Sprint | Thời gian | Mục tiêu sprint (Sprint Goal) | PBI dự kiến | Khối lượng | Kết quả trình diễn cuối sprint |
|---|---|---|---|---|---|
| Sprint 1 | 31/10/2026 – 06/11/2026 (khóa sổ đến 10/12/2026) | Dựng khung Pure Web, bảo mật đăng nhập khóa sau 5 lần sai, quản trị tài khoản RBAC và quản lý căn hộ 30 tầng kèm lịch sử chủ hộ. | `PBI-001`, `PBI-002`, `PBI-003` | 138 giờ (36 SP, 24 gói cha) | Bản dựng `v0.1.0` đăng nhập phân quyền, quản trị tài khoản, CRUD căn hộ và chủ hộ trên PostgreSQL 17. |
| Sprint 2 (Chặng 1) | 11/12/2026 – 14/12/2026 (sau mở rộng DB 08/12 – 11/12) | Mở rộng trọn bộ 14 bảng PostgreSQL 17, số hóa hồ sơ nhân khẩu, chặn trùng CCCD toàn cục, quản lý cư trú và xuất báo cáo hành chính. | `PBI-004`, `PBI-005`, `PBI-006` | 35 giờ (gồm 31 giờ Chặng 0 mở rộng DB và khóa sổ S1) | Bản dựng `v0.2.0` quản lý cư dân, tệp đính kèm tối đa 5 MB, biến động cư trú và xuất Excel, PDF. |
| Sprint 3 (Chặng 2) | 14/12/2026 – 18/12/2026 | Hoàn thiện lõi thu phí bắt buộc gồm biểu phí theo Thông tư 02/2016, lập bảng kê tháng tự động và quầy thu ngân gạch nợ an toàn đồng thời. | `PBI-007`, `PBI-008`, `PBI-009` | 42 giờ (gối đầu Backend từ 14/12) | Bản dựng `v0.3.0` chạy thông suốt luồng biểu phí, bảng kê, gạch nợ khóa lạc quan và in phiếu thu PDF. |
| Sprint 4 (Chặng 3) | 17/12/2026 – 24/12/2026 | Hoàn thiện quỹ tự nguyện tách biệt theo Nghị định 93/2021, chế độ công khai ẩn CCCD và SĐT, báo cáo nợ phí và kiểm thử nghiệm thu toàn hệ thống. | `PBI-010`, `PBI-011`, `PBI-012`, `PBI-013` | 50 giờ (kèm 2 ngày đệm UAT và nghiệm thu) | Bản phát hành chính thức `v1.0.0` đạt đủ 13 User Story, tài liệu vận hành và hồ sơ nghiệm thu nội bộ. |

Bảng \ref{tbl:ch3-sprint-backlog-cua-sprint-so} minh họa chi tiết Sprint Backlog của Sprint 1 gồm đủ 24 gói cha (chia nhỏ thành 44 đơn vị giao việc từ 2 đến 4 giờ) với tổng ước lượng 138 giờ. Danh mục chi tiết 45 gói công việc của các Sprint 2, 3 và 4 được lưu trữ tập trung trong tài liệu backlog triển khai của kho mã nguồn.

: Sprint Backlog của Sprint 1 {#tbl:ch3-sprint-backlog-cua-sprint-so}

| Mã việc | User story | Công việc | Người phụ trách | Ước lượng (giờ) | Phụ thuộc |
|---|---|---|---|---|---|
| `PM-01` | Nền tảng quản trị | Thiết lập bảng Kanban, lịch họp hằng ngày và chủ trì trình diễn, cải tiến | Phạm Nam Khánh | 6 | Không có |
| `PM-02`, `BA-03` | `US-SEC-01`, `US-SEC-02`, `US-001` | Soạn bộ kịch bản UAT đăng nhập, căn hộ, chủ hộ và thực thi kiểm thử trình duyệt | Phạm Nam Khánh | 16 | Tiêu chí chấp nhận và bản dựng Web |
| `DB-01`, `DB-02` | `US-SEC-01`, `US-001` | Khởi tạo, kiểm chứng lược đồ 7 bảng PostgreSQL, phân quyền, dữ liệu mẫu và lịch sử chủ hộ | Nguyễn Xuân Sơn | 11 | Không có |
| `BE-01` | `US-001` | Xây dựng lớp thực thể JPA và kho truy vấn cho căn hộ, hộ gia đình, cư dân | Nguyễn Xuân Sơn | 9 | `DB-01` |
| `BE-02`, `BE-03` | `US-001` | Hiện thực dịch vụ và bộ điều khiển quản lý căn hộ 30 tầng, giao dịch thay đổi chủ hộ | Nguyễn Xuân Sơn | 13 | `BE-01`, `DB-02` |
| `ARCH-01` | Nền tảng kiến trúc | Khởi tạo khung ứng dụng Spring Boot 3.5, kết nối HikariCP và xử lý ngoại lệ tập trung | Phạm Thái Hoà | 5 | Không có |
| `SEC-01`, `SEC-02` | `US-SEC-02` | Cấu hình Spring Security 6, CSRF, đăng nhập BCrypt, khóa 15 phút sau 5 lần sai và đổi mật khẩu | Phạm Thái Hoà | 14 | `ARCH-01`, `DB-01` |
| `SEC-03` | `US-SEC-01` | Xây dựng kho truy vấn, dịch vụ và bộ điều khiển quản trị tài khoản BQT theo RBAC | Phạm Thái Hoà | 6 | `DB-01`, `SEC-01` |
| `SEC-04`, `PM-03` | Toàn Sprint 1 | Rà soát mã nguồn chéo giữa Sơn và Hoà, kiểm tra bằng chứng nghiệm thu nội bộ | Phạm Thái Hoà, Nguyễn Xuân Sơn | 6 | Xuyên suốt Sprint 1 |
| `FE-01`, `FE-02` | `US-SEC-02` | Xây dựng bố cục dùng chung Thymeleaf và giao diện đăng nhập kèm bảo vệ CSRF | Nghiêm Đức Anh | 12 | `ARCH-01`, `SEC-01` |
| `FE-03` | `US-SEC-01`, `US-SEC-02` | Xây dựng giao diện danh sách, biểu mẫu quản trị tài khoản và đổi mật khẩu | Nghiêm Đức Anh | 6 | `FE-01`, `SEC-03` |
| `FE-04`, `FE-05` | `US-001` | Xây dựng giao diện bảng điều khiển, căn hộ 30 tầng và lịch sử thay đổi chủ hộ | Nghiêm Đức Anh | 10 | `FE-01`, `BE-02`, `BE-03` |
| `QA-01`, `QA-02` | `US-SEC-02` | Chuẩn bị dữ liệu kiểm thử giả lập, đồ thị luồng điều khiển và kiểm thử luồng đăng nhập | Nguyễn Hợp Huy | 10 | `SEC-02` |
| `QA-03`, `QA-04`, `QA-05` | `US-SEC-01`, `US-001` | Kiểm thử bảng quyết định căn hộ, MockMvc bảo mật, giao dịch chủ hộ và đo độ phủ JaCoCo | Nguyễn Hợp Huy | 14 | `BE-02`, `BE-03`, `FE-01` đến `FE-05` |
