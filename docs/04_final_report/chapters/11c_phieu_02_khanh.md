<!--
Người viết: Phạm Nam Khánh | Rà soát: Phạm Nam Khánh | Hạn: 24/12 18:00 | Đầu vào: C2, C8 | Đầu ra: Ch11.3 (Phạm Nam Khánh)
Nguồn tái sử dụng trong repo:
  - git log cá nhân của Phạm Nam Khánh (PhKah)
  - docs/04_final_report/appendices/pl_a_02_khanh.md
Hướng dẫn của template:
  - Từng thành viên tự viết phiếu của mình, không quá một trang. Tách rõ phần tự làm và phần có AI hỗ trợ. Sao chép bảng cho mỗi thành viên.
Trạng thái: Chờ rà soát
-->

: Phiếu đóng góp cá nhân - Phạm Nam Khánh {#tbl:ch11-phieu-khanh}

| Nội dung | Thành viên tự điền |
|---|---|
| Họ tên, MSSV, vai trò | Phạm Nam Khánh. MSSV 202416240. Vai trò: Điều phối Sprint, phân tích nghiệp vụ và kiểm thử chấp nhận người dùng UAT. |
| Sản phẩm phụ trách chính | Điều phối bảng Kanban, tiến độ và lịch họp bốn Sprint; chuẩn hóa hồ sơ yêu cầu, User Story, Product Backlog và sổ mã định danh C1; thiết kế và thực thi trọn bộ bốn đợt kiểm thử chấp nhận UAT trên trình duyệt kết nối PostgreSQL 17 (`#P02`, `#P03`, `#P18`, `#P29`, `#P39`); quản trị chiến lược phát hành SemVer (`v0.1.0` đến `v1.0.0`); soạn Hướng dẫn sử dụng `v1.0`, kịch bản Demo, biên bản Retrospective (`#P40`) và đồng bộ tài liệu kiến trúc, pháp lý. |
| Phần tự thực hiện | Em trực tiếp điều phối họp hằng ngày, lập và cập nhật Issue trên bảng GitHub Projects, chốt ranh giới phạm vi `v1.0` và `v2.0`, thiết lập môi trường PostgreSQL 17 cục bộ, thực thi kiểm chứng trực tiếp từng luồng nghiệp vụ trên Chrome, mở kiểm tra trực quan các tệp Excel và ảnh dựng PDF tiếng Việt, chạy truy vấn đối soát cơ sở dữ liệu, tự thực hiện chạy cổng kiểm thử Maven và phát hành các tag `v0.1.0`, `v0.2.0`, `v0.3.0`, `v1.0.0`. |
| Phần có AI hỗ trợ | Em sử dụng AI ở mức 1 trong giai đoạn khai phá và lập kế hoạch (giải thích văn bản pháp quy, soát lỗi diễn đạt) và mức 2 trong tám nhóm công việc thực thi dự án (`AI-021` đến `AI-028`) gồm soạn khung kịch bản UAT bốn chặng, tổng hợp số liệu hiệu năng và báo cáo UAT, đối chiếu lỗi UAT để tách gói vá lỗi `#P42` đến `#P44`, soạn mẫu ghi chú phát hành SemVer và rà soát sai lệch giữa tài liệu kiến trúc với mã nguồn thực tế. |
| Cách kiểm chứng phần có AI | Mọi kịch bản và kết quả UAT đều được em đối chiếu trực tiếp với tiêu chí chấp nhận gốc và thực thi lại trên trình duyệt Chrome nối PostgreSQL 17.12, kiểm tra trực tiếp tệp `.xlsx` bằng giải nén XML, kiểm tra dấu tiếng Việt trong các tệp PDF bằng ảnh dựng QuickLook, kiểm chứng xung đột `@Version` bằng yêu cầu HTTP thực tế, chạy truy vấn `psql` xác minh ràng buộc XOR, trigger chỉ chèn mới và đối chiếu lịch sử commit thực tế trước khi mở Pull Request. |
| Khó khăn đã giải quyết | Khi các nhánh của Sprint 2, 3 và 4 hợp nhất gối đầu trên nhánh chính, em đã thiết lập chiến lược phát hành tuyến tính theo chuẩn SemVer ghi rõ mã gối đầu để cắt sạch bốn mốc `v0.1.0` đến `v1.0.0`. Ngoài ra, qua thực thi UAT sớm từng chặng, em đã phát hiện và mở kịp thời các gói vá lỗi quan trọng như tràn khung hình Tablet, điều hướng vai trò Thủ quỹ, múi giờ UTC, phản hồi lỗi `409` dạng JSON và định dạng tiền tệ trên phiếu thu PDF. |
| Đóng góp cho người khác | Rà soát sớm lỗi thực tế và tách gói sửa lỗi theo từng tầng sở hữu mã nguồn (`#P42` đến `#P47b`) giúp Sơn, Hoà và Đức Anh xử lý dứt điểm 13/13 lỗi UAT mà không xung đột nhánh; đồng bộ tài liệu kiến trúc và phụ lục pháp lý khớp mã nguồn thực tế (`PR #180`); cập nhật tiến độ tập trung và rà soát chéo các chương báo cáo cho cả bốn thành viên. |
| Minh chứng | Các commit `07330c7`, `328a12b`, `bc5dbee`, `6cf6cfa`, `8fd60c2`, `f255722`, `4831080`, `3cd3d95`, `2013ad9`, `a50f945`, `eb073cb`, `7b0037e`, `1c94bad`; các Pull Request `#138`, `#139`, `#152`, `#153`, `#180`, `#184`, `#193`, `#204`, `#205`; các tag phát hành `v0.1.0`, `v0.2.0`, `v0.3.0`, `v1.0.0` cùng bốn báo cáo UAT và bộ tài liệu vận hành `v1.0`. |
| Điểm chưa làm tốt | Ở giai đoạn đầu lập báo cáo cuối kỳ, em hoàn thiện sổ mã định danh C1 và danh sách Use Case C3 chậm hơn mốc ban đầu nên một số thành viên phải dùng mã tạm và cần thêm vòng đồng bộ chéo. Ngoài ra, ở cuối Sprint 1 em chưa thiết lập sớm quy chuẩn từ điển nhãn tiếng Việt chung khiến nhóm phải bổ sung gói vá Việt hóa ở chặng tiếp theo. |
| Phần sẵn sàng trình bày khi vấn đáp | Toàn bộ quy trình khai phá, chuẩn hóa yêu cầu và truy vết hai chiều từ `RAW-001` đến `RAW-032`; bốn bất biến pháp lý của BlueMoon BFMS đặc biệt là tách biệt quỹ tự nguyện và chế độ công khai ẩn hoàn toàn CCCD, SĐT; quy trình kiểm thử chấp nhận UAT sáu bước trên PostgreSQL 17, cách tái hiện và xử lý 13 lỗi UAT cùng lộ trình phát hành `v0.1.0` đến `v1.0.0`. |
