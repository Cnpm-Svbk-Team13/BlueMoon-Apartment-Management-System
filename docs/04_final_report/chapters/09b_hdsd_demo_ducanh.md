<!--
Người viết: Nghiêm Đức Anh | Rà soát: Phạm Nam Khánh | Hạn: 24/12 18:00 | Đầu vào: tag v1.0.0 | Đầu ra: Ch9.4, Ch9.5
Nguồn tái sử dụng trong repo:
  - docs/03_operations_and_guides/USER_GUIDE_V1.md
  - src/main/resources/templates/
  - src/main/java/com/bluemoon/bfms/controller/
Hướng dẫn của template:
  - Toàn bộ hướng dẫn thao tác chi tiết (7 tác vụ kèm 9 ảnh chụp màn hình) và bảng 7 tình huống xử lý lỗi đã được chuyển sang tài liệu độc lập docs/03_operations_and_guides/USER_GUIDE_V1.md (PDF đính kèm: huong_dan_cai_dat_va_su_dung.pdf).
Trạng thái: Chờ rà soát
-->

## Hướng dẫn sử dụng

Hệ thống được vận hành cục bộ tại `http://127.0.0.1:8080` với ba nhóm tài khoản mẫu theo vai trò: quản trị với tài khoản `admin` phụ trách tài khoản, căn hộ, cư dân, biểu phí và báo cáo; kế toán với tài khoản `ketoan` phụ trách cấu hình khoản thu, lập bảng kê hóa đơn tháng và xuất báo cáo Excel/PDF; thu quỹ với tài khoản `thuquy` phụ trách gạch nợ tại quầy, in phiếu thu PDF và ghi nhận đóng góp quỹ tự nguyện. Toàn bộ hướng dẫn thao tác từng bước cho bảy nhóm công việc, quy tắc xử lý khi nhập sai dữ liệu cùng bộ chín ảnh chụp màn hình minh họa được trình bày đầy đủ tại Phần 2 của tài liệu độc lập `docs/03_operations_and_guides/USER_GUIDE_V1.md` và tệp PDF đính kèm `huong_dan_cai_dat_va_su_dung.pdf`.

## Bản demo

: Thông tin phiên demo {#tbl:ch9-thong-tin-demo}

| Nội dung | Thông tin |
|---|---|
| Hình thức | Chạy cục bộ trên máy phát triển, không có bản trực tuyến |
| Địa chỉ truy cập | `http://127.0.0.1:8080` |
| Tài khoản trình diễn | `admin`, `ketoan`, `thuquy`; mật khẩu dùng thử cấp riêng cho giảng viên theo Bảng \ref{tbl:ch0-tai-khoan-dung-thu} |
| Dữ liệu mẫu | Bảy căn hộ mẫu (`P.601`, `P.602`, `P.1204`...), kỳ `11/2026`, biểu phí `FEE-SVC` và `FEE-MGT`, quỹ `FUND-NGHEO-2026` |
| Tài liệu HDSD và kịch bản lỗi | [USER_GUIDE_V1.md](https://github.com/Cnpm-Svbk-Team13/BlueMoon-BFMS/blob/v1.0.0/docs/03_operations_and_guides/USER_GUIDE_V1.md) và `huong_dan_cai_dat_va_su_dung.pdf` |
| Dữ liệu an toàn | Hoàn toàn tổng hợp, không chứa mật khẩu thật hay hồ sơ công dân thật |

Kịch bản trình diễn chính đi tuần tự qua ba vai trò `admin`, `ketoan` và `thuquy` (Bảng \ref{tbl:ch9-kich-ban-demo}) để minh họa trọn vẹn bốn luồng nghiệp vụ cốt lõi cùng cơ chế phân quyền.

: Kịch bản demo chính theo vai trò {#tbl:ch9-kich-ban-demo}

| Bước | Vai trò | Thao tác | Kết quả quan sát |
|---:|---|---|---|
| 1 | Admin | Đăng nhập và mở danh sách khoản thu | Hiển thị biểu phí `FEE-SVC` và `FEE-MGT` |
| 2 | Admin | Mở danh sách căn hộ và cư dân | Hiển thị dữ liệu tổng hợp, không có thông tin thật |
| 3 | Kế toán | Mở hóa đơn, chọn kỳ `11/2026` | Hiển thị bảng kê hóa đơn của các căn hộ mẫu |
| 4 | Kế toán | Kiểm tra tổng tiền của `P.602` | Tính đúng theo diện tích và hai đơn giá đang áp dụng |
| 5 | Thu quỹ | Tìm `P.602`, chọn hóa đơn chưa thanh toán | Hiển thị số tiền cần thu và số phiên bản hiện tại |
| 6 | Thu quỹ | Chọn Tiền mặt, nhập người nộp và gạch nợ | Hóa đơn chuyển sang đã thanh toán, sinh mã phiếu thu |
| 7 | Thu quỹ | Tải phiếu thu PDF | Tệp PDF đủ mã phiếu, căn hộ, kỳ thu và tổng tiền |
| 8 | Thu quỹ | Ghi nhận đóng góp `0` cho `P.602` | Sinh phiếu quỹ riêng, không phát sinh nợ bắt buộc |
| 9 | Kế toán | Mở báo cáo quỹ và bật chế độ công khai | Ẩn hoàn toàn CCCD và số điện thoại trước khi xuất |
| 10 | Kế toán | Xuất báo cáo công nợ hoặc báo cáo quỹ | Tệp Excel/PDF khớp đúng bộ lọc đã chọn |

Ngoài luồng chính, nhóm cũng chuẩn bị kịch bản kiểm chứng bảy tình huống ngoại lệ gồm đăng nhập sai, truy cập sai quyền 403, trùng mã khoản thu, đơn giá ngoài khung, gạch nợ trùng qua `expectedVersion`, đóng góp `0` VNĐ và ẩn dữ liệu cá nhân ở chế độ công khai. Toàn bộ bảng kiểm chứng lỗi cùng ảnh minh họa trang 403 được lưu tại Phần 3 của tài liệu độc lập `USER_GUIDE_V1.md` và tệp PDF đính kèm `huong_dan_cai_dat_va_su_dung.pdf`.
