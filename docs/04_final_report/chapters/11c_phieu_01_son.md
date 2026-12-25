<!--
Người viết: Nguyễn Xuân Sơn | Rà soát: Phạm Nam Khánh | Hạn: 24/12 18:00 | Đầu vào: C2, C8 | Đầu ra: Ch11.3 (Nguyễn Xuân Sơn)
Nguồn tái sử dụng trong repo:
  - git log cá nhân (Nguyễn Xuân Sơn / cacancap) trên tag v1.0.0 và nhánh docs/final-report
  - docs/04_final_report/appendices/pl_a_01_son.md
Hướng dẫn của template:
  - Từng thành viên tự viết phiếu của mình, không quá một trang. Tách rõ phần tự làm và phần có AI hỗ trợ. Sao chép bảng cho mỗi thành viên.
Trạng thái: Chờ rà soát
-->

## Đóng góp của từng thành viên

<!-- Hướng dẫn mục: Từng thành viên tự viết phiếu của mình, không quá một trang. Tách rõ phần tự làm và phần có AI hỗ trợ. Sao chép bảng cho mỗi thành viên. -->

: Phiếu đóng góp cá nhân - Nguyễn Xuân Sơn {#tbl:ch11-phieu-son}

| Nội dung | Thành viên tự điền |
|---|---|
| Họ tên, MSSV, vai trò | Nguyễn Xuân Sơn, MSSV 202416345. Vai trò: Nhóm trưởng, phụ trách thiết kế cơ sở dữ liệu PostgreSQL, phát triển tầng máy chủ (Backend) và xác nhận nghiệm thu nội bộ (`PM-03`). |
| Sản phẩm phụ trách chính | Thiết kế và chuẩn hóa lược đồ PostgreSQL 17 từ 7 bảng Sprint 1 lên 14 bảng `v1.0` kèm kịch bản nâng cấp `002`, phân quyền ít quyền `bluemoon_app` và dữ liệu mẫu tổng hợp; xây dựng tầng máy chủ cho phân hệ Căn hộ, Hộ gia đình và lịch sử chủ hộ (`US-001`), phân hệ Cư dân, biến động cư trú và tệp đính kèm tối đa 5 MB (`US-002`, `US-003`), ánh xạ dữ liệu biểu phí và hóa đơn (`#P19`), toàn bộ phân hệ Báo cáo công nợ, lịch sử thanh toán, Báo cáo quỹ tự nguyện, chế độ công khai ẩn thông tin cá nhân và xuất Excel/PDF (`US-010`, `US-011`); xử lý lỗi UAT về Việt hóa, truy vấn PostgreSQL, xung đột `@Version` và định dạng phiếu thu PDF; chủ trì bộ khung báo cáo LaTeX modular và biên soạn Ch1, Ch2.3, Ch5.1–5.4, Ch6.4, Ch11.2. |
| Phần tự thực hiện | Em trực tiếp thiết kế kiến trúc dữ liệu cốt lõi gồm tách bảng `persons` khỏi `users`/`residents`, ràng buộc loại trừ `CHECK XOR` trên bảng `receipts` theo Nghị định 93/2021 và thuộc tính `apartment_type` độc lập số tầng; quyết định chốt phạm vi, tiêu chí nghiệm thu nội bộ `v1.0.0` và quy ước kỹ thuật chung; trực tiếp rà soát Pull Request của Hoà và các thành viên khác; thiết lập hệ thống đồng bộ LaTeX modular kèm đường ống tự động dựng biểu đồ PlantUML cho toàn nhóm. |
| Phần có AI hỗ trợ | Em sử dụng AI ở mức 2 trong 9 lượt công việc chính (`AI-042` đến `AI-050`) gồm hỗ trợ sinh khung DDL và dữ liệu mẫu tổng hợp, dựng biểu đồ PlantUML quy trình, lớp phân tích, trình tự và ERD, khung mã nguồn tầng thực thể, dịch vụ cư dân, dịch vụ báo cáo tài chính xuất Apache POI/OpenPDF và xử lý lỗi UAT Chặng 2. |
| Cách kiểm chứng phần có AI | Mọi thay đổi cơ sở dữ liệu đều được chạy kiểm chứng trực tiếp trên PostgreSQL 17 cục bộ cả kịch bản cài mới lẫn nâng cấp `002`; mọi mã nguồn tầng máy chủ đều vượt qua cổng kiểm thử `mvnw verify` trên H2 và kiểm thử tích hợp PostgreSQL, được mở trực tiếp tệp Excel/PDF để kiểm tra số thập phân và font tiếng Việt, đồng thời có rà soát chéo từ Hoà; toàn bộ nội dung báo cáo được kiểm tra bằng `lint_report.ps1` và đối chiếu trực tiếp mã nguồn `v1.0.0`. |
| Khó khăn đã giải quyết | Xử lý triệt để lỗi JPQL tham số null trên PostgreSQL bằng cách chuyển sang JPA `Specification` (`#172`); khắc phục lỗi mất chữ số thập phân tiền tệ khi xuất Excel/PDF (`#173`); đồng bộ hoàn toàn chế độ công khai sảnh ẩn 5 thông tin nhạy cảm và dòng 0 VNĐ (`#175`); sửa xung đột khóa lạc quan `@Version` trả cảnh báo flash HTML tiếng Việt thay vì JSON 409 thô (`#186`, `PR #191`). |
| Đóng góp cho người khác | Rà soát chéo kỹ thuật các Pull Request lõi của Hoà (`#79`, `#131`, `#136`, `#140`, `#154`) và giao diện của Đức Anh; hoàn thiện sớm lược đồ 14 bảng ở Chặng 0 để cả nhóm triển khai gối đầu không tắc nghẽn; xây dựng hạ tầng dựng biểu đồ PlantUML tự động, Lua filter tối ưu dàn trang bảng và cơ chế đồng bộ `sync_tex.ps1` giúp giảm dung lượng PDF toàn nhóm và hỗ trợ xuất bản sạch. |
| Minh chứng | Các Pull Request `#6`, `#9`, `#84`, `#128`, `#135`, `#141`, `#158`, `#159`, `#191`, `#210`, `#211`; các commit tiêu biểu `5a323f4`, `1f77c8a`, `34e3d84`, `1a38ca9`, `235d9f2`, `8227381`, `ea9a22b`, `51257e3`, `2549023`, `6dac3fa`, `98df86a`, `7b37b7e` trên tag `v1.0.0` và nhánh `docs/final-report`. |
| Điểm chưa làm tốt | Ở giai đoạn đầu Sprint 2, một số thông báo lỗi tiếng Anh ở phân hệ căn hộ và lỗi tham số null trên PostgreSQL chỉ được phát hiện khi sang kiểm thử UAT thực tế; phần nhật ký AI cá nhân và phiếu đóng góp hoàn thiện muộn hơn mốc Đợt 1 nên làm chậm bước tổng hợp Chương 10 và Chương 11 của nhóm. |
| Phần sẵn sàng trình bày khi vấn đáp | Thiết kế cơ sở dữ liệu 14 bảng và cơ chế bảo toàn toàn vẹn giữa PostgreSQL với JPA gồm `BigDecimal`, `CHECK XOR`, khóa lạc quan `@Version` và chỉ mục duy nhất có điều kiện; kiến trúc phân hệ Cư dân và Báo cáo tài chính với chế độ Public Mode theo Nghị định 13/2023 cùng tách bạch quỹ theo Nghị định 93/2021; cách xử lý các lỗi kỹ thuật thực tế trên PostgreSQL 17 và kết quả truy vết đầu cuối phiên bản `v1.0.0`. |
