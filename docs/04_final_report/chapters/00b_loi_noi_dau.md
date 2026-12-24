<!--
Người viết: Phạm Nam Khánh | Rà soát: Nguyễn Xuân Sơn | Hạn: 25/12 11:00 | Đầu vào: Ch1–Ch11 | Đầu ra: Lời nói đầu
Nguồn tái sử dụng trong repo:
  - docs/01_requirements_and_planning/00_tong_quan_proposal.md
  - docs/04_final_report/chapters/01_tong_quan.md
  - docs/04_final_report/chapters/11a_ke_hoach_khanh.md
Hướng dẫn của template:
  - Tối đa một trang, viết sau khi hoàn thành các chương. Gồm ba ý: bài toán và lý do thực hiện; cách tiếp cận; kết quả nổi bật và giới hạn, có số liệu.
Trạng thái: Chờ rà soát
-->

# LỜI NÓI ĐẦU {.unnumbered}

Tại các tòa nhà chung cư nhiều tầng, việc quản lý danh mục căn hộ, biến động nhân khẩu và thu nộp các khoản phí hàng tháng bằng sổ giấy kết hợp bảng tính rời rạc thường phát sinh sai lệch công nợ, tốn nhiều thời gian đối soát và thiếu minh bạch chứng từ. Đặc biệt, bài toán vận hành tại chung cư BlueMoon quy mô 30 tầng còn đặt ra các ràng buộc pháp lý chặt chẽ về đơn giá phí bắt buộc theo Thông tư 02/2016/TT-BXD, quản lý cư trú theo Luật Cư trú 2020, tách biệt tuyệt đối quỹ đóng góp tự nguyện theo Nghị định 93/2021/NĐ-CP và bảo vệ dữ liệu cá nhân khi công khai danh sách ủng hộ theo Nghị định 13/2023/NĐ-CP. Vì vậy, nhóm chúng em thực hiện đồ án xây dựng **Hệ thống Quản lý Thu phí và Dân cư Chung cư BlueMoon (BlueMoon BFMS)** trong khuôn khổ học phần Nhập môn Công nghệ phần mềm (IT3180).

Để giải quyết bài toán một cách bài bản và kiểm chứng được, nhóm chúng em tiếp cận theo quy trình phát triển lặp gồm bốn Sprint, duy trì truy vết xuyên suốt từ yêu cầu thô đến thiết kế, mã nguồn và kiểm thử. Hệ thống được xây dựng theo kiến trúc Pure Web bốn lớp trên nền tảng Java 25, Spring Boot 3.5.16, Thymeleaf và cơ sở dữ liệu PostgreSQL 17. Các bất biến quan trọng về tài chính và pháp lý được khóa chặt ngay từ tầng cơ sở dữ liệu bằng kiểu số thập phân chính xác `DECIMAL(12,2)`, khóa lạc quan `@Version` chống gạch nợ trùng, ràng buộc loại trừ XOR trên bảng biên lai và trigger ngăn sửa xóa chứng từ, kết hợp kiểm thử tự động và kiểm thử chấp nhận người dùng trực tiếp trên trình duyệt theo từng chặng.

Kết thúc đồ án, nhóm chúng em đã đóng gói và phát hành chính thức phiên bản `v1.0.0` đáp ứng 13/13 User Story thuộc phạm vi bàn giao trên lược đồ 14 bảng PostgreSQL 17. Bộ kiểm thử tự động đạt 539/539 ca thành công với độ phủ dòng lệnh JaCoCo gộp tầng Service và Controller đạt 93.10%, vượt ngưỡng tối thiểu 85%; đợt kiểm thử chấp nhận tổng thể trên Chrome nối PostgreSQL 17 đạt 18/18 kịch bản với 0 lỗi tồn đọng và đóng sạch toàn bộ 13 lỗi phát hiện qua các chặng trước. Phiên bản hiện tại tập trung phục vụ vận hành nội bộ cho Ban Quản trị, Kế toán và Thủ quỹ bằng dữ liệu giả lập chuẩn hóa; các nhu cầu mở rộng như phí gửi xe, thu hộ điện nước, thanh toán VietQR tự động và cổng tra cứu cư dân được quy hoạch rõ ràng sang lộ trình `v2.0`.

Nhóm chúng em xin gửi lời cảm ơn chân thành đến thầy Nguyễn Mạnh Tuấn cùng các thầy cô thuộc Trường Công nghệ Thông tin và Truyền thông, Đại học Bách khoa Hà Nội đã hướng dẫn phương pháp, góp ý chuyên môn và tạo điều kiện để nhóm hoàn thiện sản phẩm cũng như báo cáo này.
