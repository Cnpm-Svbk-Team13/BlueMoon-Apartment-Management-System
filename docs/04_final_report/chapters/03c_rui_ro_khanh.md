<!--
Người viết: Phạm Nam Khánh | Rà soát: Phạm Thái Hoà | Hạn: 23/12 17:00 | Đầu vào: C1 (RSK-01..14) | Đầu ra: Ch3.5
Nguồn tái sử dụng trong repo:
  - docs/01_requirements_and_planning/10_ke_hoach_quan_ly_rui_ro_toan_dien.md
Hướng dẫn của template:
  - Bốn đến sáu rủi ro gắn với tình hình thật của nhóm, có ít nhất một rủi ro về sử dụng AI. Phòng ngừa và xử lý là hai việc khác nhau.
Trạng thái: Chờ rà soát
-->

## Quản lý rủi ro

Từ bộ danh mục rủi ro toàn diện đã xây dựng ở giai đoạn lập kế hoạch gồm `RSK-01` đến `RSK-13` cùng rủi ro đặc thù về ứng dụng công cụ AI (`RSK-14`), nhóm chọn lọc sáu rủi ro có xác suất hoặc mức tác động cao nhất đối với bối cảnh triển khai thực tế để giám sát chặt xuyên suốt bốn Sprint. Mỗi rủi ro tách bạch rõ biện pháp phòng ngừa trước khi sự cố phát sinh và phương án xử lý khi rủi ro trở thành hiện thực, như trình bày tại Bảng \ref{tbl:ch3-rui-ro-va-bien-phap}.

: Rủi ro và biện pháp {#tbl:ch3-rui-ro-va-bien-phap}

| Mã | Rủi ro | Khả năng | Ảnh hưởng | Biện pháp phòng ngừa | Cách xử lý khi xảy ra | Người theo dõi |
|---|---|---|---|---|---|---|
| `RSK-01` | Thành viên bị dồn lịch thi các học phần khác hoặc đột xuất giảm thời gian tham gia | Trung bình | Trung bình | Chia gói công việc thành đơn vị 2 đến 4 giờ, tách rõ quyền sở hữu thư mục mã nguồn và chỉ định sẵn cặp dự phòng giữa các thành viên. | Điều phối lại các thẻ chưa bắt đầu sang người dự phòng trong buổi họp hằng ngày và giữ nguyên mục tiêu lõi của Sprint. | Phạm Nam Khánh |
| `RSK-05` | Chậm tiến độ ở giai đoạn đầu dồn áp lực tích hợp và kiểm thử vào sát ngày nộp | Trung bình | Cao | Ưu tiên triển khai các hạng mục mức Must trước, khóa lược đồ 14 bảng trong một lần ở Chặng 0 và gối đầu Backend chặng sau kèm hai ngày đệm UAT cuối kỳ. | Đóng băng mã sớm, cắt tách ngay các lỗi nhỏ không chặn nghiệp vụ sang gói vá riêng thay vì trì hoãn hợp nhất toàn bộ chặng. | Phạm Nam Khánh, Nguyễn Xuân Sơn |
| `RSK-11` | Gộp nhầm quỹ đóng góp tự nguyện vào công nợ phí bắt buộc gây vi phạm Nghị định 93/2021 | Trung bình | Cao | Tách bảng hóa đơn bắt buộc và bảng đóng góp quỹ ngay từ thiết kế cơ sở dữ liệu, đặt ràng buộc XOR trên bảng biên lai và tách riêng hai mẫu phiếu PDF. | Từ chối hợp nhất Pull Request vi phạm, hoàn tác thay đổi lược đồ và bổ sung ca kiểm thử ràng buộc trên PostgreSQL 17 trước khi chạy lại. | Nguyễn Xuân Sơn, Phạm Thái Hoà |
| `RSK-12` | Trùng số CCCD giữa các căn hộ hoặc sai định dạng hồ sơ nhân khẩu, tệp đính kèm | Trung bình | Trung bình | Áp dụng kiểm tra trùng CCCD toàn cục ở tầng dịch vụ kèm chỉ mục duy nhất trên cơ sở dữ liệu, khóa danh mục quan hệ chủ hộ và kiểm tra chữ ký nhị phân tệp dưới 5 MB. | Chặn lưu bản ghi xung đột, trả thông báo tiếng Việt nêu rõ mã căn hộ đang trùng và hướng dẫn kế toán rà soát lại hồ sơ gốc trước khi cập nhật. | Nguyễn Xuân Sơn |
| `RSK-13` | Hai thủ quỹ gạch nợ đồng thời cùng một hóa đơn làm phát sinh biên lai trùng lặp | Thấp | Cao | Bọc luồng thanh toán trong giao dịch ACID và bổ sung trường phiên bản khóa lạc quan trên bảng hóa đơn kết hợp kiểm thử đồng thời hai luồng trên PostgreSQL thật. | Tự động hủy giao dịch đến sau, giữ nguyên một biên lai duy nhất và hiển thị cảnh báo xung đột dữ liệu bằng tiếng Việt để thủ quỹ tải lại màn hình. | Phạm Thái Hoà, Nguyễn Hợp Huy |
| `RSK-14` | Mã hoặc tài liệu có AI hỗ trợ bị lệch quy tắc nghiệp vụ, thành viên không nắm rõ mã hoặc lộ thông tin nhạy cảm | Trung bình | Cao | Ban hành quy ước dùng AI trước khi lập trình: chỉ dùng dữ liệu giả lập, không đưa mật khẩu vào prompt, mọi Pull Request phải có người rà soát độc lập và vượt cổng kiểm thử. | Yêu cầu tác giả giải thích và tự sửa hoặc hoàn tác mã AI đề xuất sai; chạy quét bí mật trên kho mã nguồn và thu hồi ngay khóa truy cập nếu phát hiện rò rỉ. | Phạm Thái Hoà, Phạm Nam Khánh |
