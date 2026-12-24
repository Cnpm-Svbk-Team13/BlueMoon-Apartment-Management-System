<!--
Người viết: Nghiêm Đức Anh | Rà soát: Nguyễn Hợp Huy | Hạn: 24/12 12:00 (C8) | Đầu vào: Lịch sử chat/PR thật | Đầu ra: C8 (Nghiêm Đức Anh)
Nguồn tái sử dụng trong repo:
  - git log của tác giả Ducanh-0/Nghiêm Đức Anh
  - src/main/resources/templates/
  - src/main/resources/static/
  - src/test/java/com/bluemoon/bfms/controller/CashierPaymentViewTest.java
Hướng dẫn của template:
  - Bảng A.1 ghi các lần dùng AI có ảnh hưởng tới sản phẩm nộp
  - Bảng A.2 gộp các lần dùng AI nhỏ
-->

## Nhật ký sử dụng AI — Nghiêm Đức Anh

### Bảng A.1 — Các lần sử dụng AI có ảnh hưởng tới sản phẩm

: Nhật ký sử dụng AI (Nghiêm Đức Anh) {#tbl:pl-a-nhat-ky-ducanh}

| Mã, ngày, thành viên | Công đoạn, sản phẩm | Công cụ, mô hình | Mục đích | Prompt chính | Kết quả AI tạo ra | Giữ, sửa, bỏ và lý do | Cách kiểm chứng | Mức AI, minh chứng |
|---|---|---|---|---|---|---|---|---|
| AI-001, 12/11, Nghiêm Đức Anh | Layout chung và flash message | chatgpt | tạo layout, flash message, gom css đang ở các file html riêng về file css chung và tích hợp flash message vào các trang mẫu | tạo layout dùng chung và tích hợp flash mess cho các trang có sẵn lúc đấy | AI tạo ra layout, flash mess và tích hợp vào các trang nhưng lại tạo cả giao diện cho trang quản lý căn hộ, form căn hộ và chủ hộ  | giữ phần layout và flash mess, xóa các giao diện tự ý sinh ra, tự tích hợp lại vị trí của flash mess trong file tham khảo vị trí trong file sinh ra bởi AI | Kiểm tra giao diện và commit `6f672a8` | 2, commit `6f672a8` |
| AI-002, 19/11, Nghiêm Đức Anh | Giao diện đăng nhập và liên kết Spring Security | ChatGPT | tạo giao diện trang đăng nhập liên kết với spring security | tạo trang login liên kết spring security | trang login tạo ra nhưng có nhiều thứ không cần thiết | xóa logo thừa, chức năng thừa như quên mật khẩu, tạo tài khoản | Kiểm tra giao diện và commit `45a5e63` | 2, commit `45a5e63` |
| AI-003, 21/11, Nghiêm Đức Anh | Giao diện quản lý tài khoản BQT: danh sách, form tài khoản, đổi mật khẩu | Copilot chat | tạo giao diện quản lý tài khoản | tạo bảng danh sách cán bộ hiện đầy đủ thông tin, badge vai trò và trạng thái, tạo mới tài khoản BQT có validate dữ liệu đầu vào, có nút đổi trạng thái | Kết quả AI ra đầy đủ theo yêu cầu | sửa một số thẻ có chữ tiếng việt diễn đạt chưa tốt  | Kiểm tra route/form và commit `149d7fe` | 2, commit `149d7fe` |
| AI-004, 22/11, Nghiêm Đức Anh | Dashboard và quản lý căn hộ | Copilot chat | tạo trang dashboard và quản lý căn hộ | tạo các trang dashboard và quản lý căn hộ có giao diện gọn gàng dễ thao tác, có validate dữ liệu  | kết quả ra giao diện gọn gàng, dễ thao tác như yêu cầu  | giữ lại các file giao diện html, css và js nhưng trên file html dùng "Chỉnh sửa căn hộ" nhưng test là "Edit apartment" nên đã sửa lại test | Kiểm tra UI, controller test liên quan và commit `a4eeffa` | 2, commit `a4eeffa` |
| AI-005, 25/11, Nghiêm Đức Anh | Form chủ hộ và màn hình lịch sử chủ hộ | Copilot Chat | tạo trang form chủ hộ | tạo form thêm/sửa căn hộ có hồ sơ chủ hộ, lỗi tiếng việt, lịch sử thể hiện chủ cũ/mới và thời điểm thay, dữ liệu sai bị chặn phía server | giao diện tốt nhưng có lỗi ở phần tra cứu công dân và không qua bộ test | giữ phần giao diện, sửa phần tra cứu căn cước công dân, sửa phần test từ tiếng anh thành việt | `HouseholdHeadWebTest` và commit `dbddd3e` | 2, commit `dbddd3e` |
| AI-006, 12/12, Nghiêm Đức Anh | Danh sách cư dân, bộ lọc, xuất báo cáo và form cư trú/tệp đính kèm | Copilot Chat | tạo trang quản lý nhân khẩu, form thêm/chỉnh sửa nhân khẩu | tạo trang quản lý cư dân hiển thị bảng nhân khẩu theo căn hộ, bộ lọc khoảng tầng/trạng thái cư trú/mã căn và ô tìm kiếm nhanh, có form thêm/chỉnh sửa | giao diện đầy đủ nhưng có lỗi ở phần thẻ form và không có chỗ chỉnh sửa nhân khẩu | giữ lại giao diện, sửa lỗi chỗ thẻ form và thêm thao tác chỉnh sửa nhân khẩu | Kiểm tra form, bộ lọc, upload và commits `d604e3e`, `f1dc0b3` | 2, commits `d604e3e`, `f1dc0b3` |
| AI-007, 16/12, Nghiêm Đức Anh | Giao diện cấu hình khoản thu và tích hợp backend | ChatGPT | tạo giao diện cấu hình biểu phí | tạo giao diện cấu hình biểu phí theo m2 có trạng thái và nút Thêm/Sửa, thông báo validate dữ liệu từ backend | giao diện tạo ra đầy đủ nhưng tự tạo thêm cả preview mode, thừa _csrf thủ công | giữ phần giao diện, xóa preview mode và _csrf thủ công | Kiểm tra form/list và commit `610c750` | 2, commit `610c750` |
| AI-008, 19/12, Nghiêm Đức Anh | Tính phí tháng và danh sách hóa đơn | Codex | tạo giao diện trang lập bảng kê tháng | tạo giao diện tính phí tự động có lập bảng kê tháng, hiển thị bảng kê theo kỳ và banner cảnh báo | kết quả ra đầy đủ giao diện nhưng thiếu bộ lọc xem 1 kỳ thu bất kì | giữ lại phần giao diện, thêm phần xem kỳ thu | `BilllingControllerTest` và commit `471b18e` | 2, commit `471b18e` |
| AI-009, 19/12, Nghiêm Đức Anh | Giao diện thu phí tại quầy, gạch nợ và link phiếu thu PDF | Codex | tạo giao diện quầy thu tiền | tạo giao diện thu tiền cho phép tìm kiếm nhanh, gạch nợ, xuất pdf | giao diện tốt, đầy đủ, không lỗi | toàn bộ đều ổn nên giữ lại | `CashierPaymentViewTest`: 1/1 pass, commit `d1da004` | 3, commit `d1da004`, file `CashierPaymentViewTest.java` |
| AI-010, 20/12, Nghiêm Đức Anh | Hiển thị tên tài khoản, vai trò và avatar người dùng đang đăng nhập trên Topbar | ChatGPT | Tạo controller và test | Tạo controller và test cho thông tin đăng nhập dùng chung các trang | 2 file controller và test | giữ lại cả 2 file | Kiểm tra topbar và commits `221a827` | 2, commits `221a827` |
| AI-011, 21/12, Nghiêm Đức Anh | Chiến dịch quỹ tự nguyện, thu đóng góp, public mode và báo cáo công nợ | Codex | tạo trang báo cáo cho quỹ tự nguyện, công nợ | Tạo trang báo cáo quỹ tự nguyện, công nợ có bộ lọc, lịch sử, xuất pdf | kết quả cho ra tốt, có chút lỗi hiển thị enun |  giữ giao diện, sửa lỗi hiển thị enum | Kiểm tra các màn hình quỹ/báo cáo và commits `f015018`, `3621b69` | 2, commits `f015018`, `3621b69` |

### Bảng A.2 — Các lần sử dụng AI nhỏ

| Ngày | Công cụ/model | Mục đích ngắn | Kết quả và quyết định |
|---|---|---|---|
| 25/11 | ChatGPT | Giải thích chỗ lỗi trong PR #81 | xóa các phần gây lỗi |
| 12/12 | ChatGPT | kiểm tra xem việc thêm nút Thao tác trong PR #129 đã đúng chưa | AI bảo đúng, bản thân test cũng đúng nên giữ |
| 22/12 | ChatGPT | Sửa CashierPaymentViewTest.java để test thời gian Asia/Ho_Chi_Minh | Test chạy tốt nên giữ lại |
