<!--
Người viết: Phạm Thái Hoà | Rà soát: Phạm Nam Khánh | Hạn: 24/12 18:00 | Đầu vào: C2, C8 | Đầu ra: Ch11.3 (Phạm Thái Hoà)
Nguồn tái sử dụng trong repo:
  - Lịch sử pull request của Phạm Thái Hoà tại tag v1.0.0
  - Phụ lục A và D của báo cáo
Hướng dẫn của template:
  - Từng thành viên tự viết phiếu của mình, không quá một trang. Tách rõ phần tự làm và phần có AI hỗ trợ. Sao chép bảng cho mỗi thành viên.
Trạng thái: Chờ rà soát
-->

: Phiếu đóng góp cá nhân - Phạm Thái Hoà {#tbl:ch11-phieu-hoa}

| Nội dung | Thành viên tự điền |
|---|---|
| Họ tên, MSSV, vai trò | Phạm Thái Hoà, MSSV 202416205. Phụ trách backend và hỗ trợ xây dựng cơ sở dữ liệu. |
| Sản phẩm phụ trách chính | Backend cho quản lý tài khoản và đăng nhập, xuất báo cáo cư dân, cấu hình biểu phí, lập hóa đơn và thu phí tại quầy. Phần quỹ gồm quản lý đợt vận động và ghi nhận đóng góp tự nguyện. |
| Phần tự thực hiện | Đối chiếu PR #129 và #131 khi ghép giao diện cư dân với backend, xác định các điểm cần sửa ở bộ lọc, biểu mẫu chỉnh sửa, cách trả tệp và giới hạn tải lên. Xác định phạm vi xử lý phần quỹ trên lược đồ hiện có. |
| Phần có AI hỗ trợ | Dùng Codex để hỗ trợ viết mã và bổ sung ca kiểm thử, ghi ở các lượt AI-041 đến AI-052. Dùng GitHub Copilot để đọc mã và kiểm tra quyền truy cập theo vai trò. |
| Cách kiểm chứng phần có AI | Đối chiếu thay đổi với tiêu chí chấp nhận, giao diện và các ca kiểm thử tương ứng. Các ca kiểm thử bao gồm biểu mẫu, tải tệp và phân quyền ở PR #131, lập hóa đơn đồng thời ở PR #136, tra cứu và tải lại phiếu thu ở PR #140. |
| Khó khăn đã giải quyết | Phát hiện thu ngân chưa thể tìm lại hóa đơn đã thanh toán khi rà soát luồng thu tiền. Bổ sung chức năng tra cứu hóa đơn và tải lại phiếu thu đã phát hành. |
| Đóng góp cho người khác | Phối hợp với Đức Anh để ghép giao diện cư dân với backend. Rà soát các PR #84, #135 và #159 của Sơn về lược đồ cơ sở dữ liệu, mô hình biểu phí và báo cáo quỹ. |
| Minh chứng | [Tài khoản và xác thực, PR #79](https://github.com/Cnpm-Svbk-Team13/BlueMoon-BFMS/pull/79), [báo cáo cư dân, PR #131](https://github.com/Cnpm-Svbk-Team13/BlueMoon-BFMS/pull/131), [biểu phí và hóa đơn, PR #136](https://github.com/Cnpm-Svbk-Team13/BlueMoon-BFMS/pull/136), [thu phí, PR #140](https://github.com/Cnpm-Svbk-Team13/BlueMoon-BFMS/pull/140), [quỹ tự nguyện, PR #154](https://github.com/Cnpm-Svbk-Team13/BlueMoon-BFMS/pull/154). |
| Điểm chưa làm tốt | Bỏ sót nhu cầu tra cứu hóa đơn đã nộp khi lập kế hoạch ban đầu. Cần rà cả các thao tác sau thanh toán, nhất là tra cứu và tải lại chứng từ. |
| Phần sẵn sàng trình bày khi vấn đáp | Phân quyền và khóa tạm tài khoản, lập hóa đơn theo kỳ, kiểm tra phiên bản hóa đơn để tránh thu trùng và tách phiếu đóng góp tự nguyện khỏi phiếu thu phí bắt buộc. |
