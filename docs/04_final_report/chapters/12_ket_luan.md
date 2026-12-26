<!--
Người viết: Phạm Nam Khánh | Rà soát: Nguyễn Xuân Sơn | Hạn: 25/12 11:00 | Đầu vào: Ch1–Ch11 | Đầu ra: Kết luận và hướng phát triển
Nguồn tái sử dụng trong repo:
  - docs/04_final_report/chapters/01_tong_quan.md
  - docs/04_final_report/chapters/11a_ke_hoach_khanh.md
  - docs/sprints/sprint-2-3-4/FINAL_TEST_REPORT.md
  - docs/sprints/sprint-2-3-4/FINAL_UAT_REPORT.md
Hướng dẫn của template:
  - Tối đa hai trang, không đưa thông tin mới. Hướng phát triển gắn với hạn chế hoặc phần chưa thực hiện.
Trạng thái: Chờ rà soát
-->

# KẾT LUẬN VÀ HƯỚNG PHÁT TRIỂN {.unnumbered}

## Kết luận mức độ đạt mục tiêu

Sau bốn Sprint triển khai theo quy trình phát triển lặp có kiểm soát chất lượng chặt chẽ, nhóm đã hoàn thiện và phát hành chính thức hệ thống **BlueMoon BFMS phiên bản `v1.0.0`**. Sản phẩm giải quyết trọn vẹn bốn luồng nghiệp vụ cốt lõi của Ban Quản trị chung cư BlueMoon gồm quản trị tài khoản phân quyền, quản lý căn hộ và nhân khẩu, cấu hình biểu phí cùng thu phí bắt buộc tại quầy, và vận hành quỹ đóng góp tự nguyện kèm chế độ công khai bảo vệ dữ liệu cá nhân. Bảng \ref{tbl:ch12-danh-gia-muc-tieu-san-pham} đối chiếu trực tiếp kết quả đạt được với bốn mục tiêu sản phẩm đã xác lập tại Chương 1.

: Đánh giá mức độ đạt mục tiêu sản phẩm {#tbl:ch12-danh-gia-muc-tieu-san-pham}

| Mã | Mục tiêu | Kết quả | Kết luận | Căn cứ |
|---|---|---|---|---|
| `MT-01` | Số hóa toàn diện hồ sơ căn hộ, hộ gia đình và biến động cư trú tuân thủ Luật Cư trú 2020 | 100% căn hộ có diện tích thông thủy lớn hơn 0, lịch sử đổi chủ hộ lưu bất biến, chặn trùng CCCD 12 chữ số toàn tòa nhà, bắt buộc khoảng ngày cho tạm trú hoặc tạm vắng, hỗ trợ đính kèm tối đa 5 MB và xuất Excel, PDF hành chính. | Đạt | `US-001` đến `US-004`, kiểm thử tự động và Final UAT 18/18 đạt |
| `MT-02` | Tự động hóa lập bảng kê phí bắt buộc theo diện tích thông thủy và gạch nợ an toàn giao dịch | 100% tính toán dùng `BigDecimal` và `DECIMAL(12,2)` đúng khung Thông tư 02/2016/TT-BXD, chặn lập trùng kỳ, 0 ca thanh toán trùng nhờ giao dịch ACID và khóa lạc quan `@Version`, xuất phiếu thu PDF tiếng Việt đầy đủ. | Đạt | `US-005` đến `US-007`, `US-011`, kiểm thử đồng thời PostgreSQL 17 và Final UAT |
| `MT-03` | Tách biệt tuyệt đối quỹ đóng góp tự nguyện và bảo vệ dữ liệu cá nhân công khai | 100% khoản đóng góp từ 0 VNĐ trở lên tách biệt khỏi bảng hóa đơn nợ, 0 vi phạm ràng buộc XOR trên bảng biên lai, chế độ công khai ẩn hoàn toàn CCCD, SĐT, mã phiếu và các dòng 0 VNĐ trên HTML, Excel và PDF. | Đạt | `US-008` đến `US-010`, đối soát PostgreSQL 17 và 8 tệp xuất kiểm chứng |
| `MT-04` | Đảm bảo chất lượng kỹ thuật, bảo mật RBAC và khả năng truy vết đầy đủ ở phiên bản `v1.0` | 539/539 ca kiểm thử tự động đạt, độ phủ JaCoCo Service và Controller đạt 93.10% vượt ngưỡng 85%, 100% tuyến quản trị bảo vệ RBAC, 28/28 yêu cầu thô trong phạm vi và `NFR-02` truy vết đủ tới mã nguồn và kiểm thử. | Vượt mục tiêu | Báo cáo kiểm thử tổng hợp, báo cáo Final UAT và ma trận truy vết Chương 11 |

## Hạn chế hiện tại

Bên cạnh các kết quả đã đạt được, phiên bản `v1.0.0` vẫn tồn tại một số giới hạn xuất phát từ phạm vi đồ án học phần và ưu tiên hoàn thiện độ tin cậy của bốn luồng nghiệp vụ nền tảng:

- **Phạm vi người dùng nội bộ:** Giao diện phiên bản `v1.0.0` mới phục vụ trực tiếp Ban Quản trị, Kế toán và Thủ quỹ; vai trò cư dân mới được dự phòng ở tầng cơ sở dữ liệu và chưa có màn hình tự tra cứu trực tuyến.
- **Tác nghiệp đối soát và thông báo còn bán tự động:** Việc lập bảng kê tháng do Kế toán chủ động khởi tạo, chưa có lịch chạy tự động định kỳ; hệ thống chưa tích hợp gửi thông báo thu phí qua email hoặc Zalo và chưa tự động gạch nợ từ sao kê ngân hàng.
- **Dữ liệu kiểm chứng giả lập:** Để bảo đảm tuân thủ Nghị định 13/2023/NĐ-CP trong môi trường học phần, toàn bộ dữ liệu thử nghiệm và trình diễn đều sử dụng bộ dữ liệu tổng hợp thay cho hồ sơ cư dân thực tế.

## Hướng phát triển giai đoạn tiếp theo

Gắn trực tiếp với các hạn chế nêu trên và bốn yêu cầu đã được quy hoạch ngoài phạm vi phiên bản đầu tiên thuộc nhóm `EP-05`, `FE-14`, định hướng mở rộng sang phiên bản `v2.0` tập trung vào bốn hạng mục trọng tâm:

- **Quản lý phương tiện và phí gửi xe định kỳ (`RAW-029`):** Bổ sung danh mục thẻ xe theo căn hộ và tích hợp tự động phí gửi xe máy 70,000 VNĐ/tháng, ô tô 1,200,000 VNĐ/tháng vào mục phí bắt buộc trên bảng kê hàng tháng.
- **Thu hộ tiện ích bên thứ ba (`RAW-030`):** Xây dựng bộ nạp và đối soát dữ liệu tiêu thụ điện, nước sạch, internet từ đơn vị cung cấp bên ngoài để giảm khâu thanh toán rời rạc cho cư dân.
- **Thanh toán số và gạch nợ tự động (`RAW-031`):** Sinh mã VietQR động cho từng hóa đơn bắt buộc và tích hợp cơ chế tiếp nhận thông báo giao dịch từ ngân hàng để tự động gạch nợ, giảm thao tác đối soát thủ công tại quầy.
- **Cổng thông tin cư dân và thông báo tự động (`RAW-032`):** Kích hoạt vai trò cư dân đã dự phòng sẵn để chủ hộ tự tra cứu công nợ, tải biên lai PDF và xem báo cáo công khai quỹ tự nguyện, kết hợp gửi thông báo nhắc phí định kỳ qua email hoặc Zalo.
