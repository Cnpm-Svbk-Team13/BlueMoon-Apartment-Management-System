<!--
Người viết: Nguyễn Xuân Sơn | Rà soát: Phạm Thái Hoà | Hạn: 23/12 17:00 | Đầu vào: C3, Ch4.3 | Đầu ra: Ch5.1, Ch5.2a (Sequence phân hệ Sơn)
Nguồn tái sử dụng trong repo:
  - docs/04_final_report/chapters/04a_tac_nhan_uc_khanh.md
  - docs/04_final_report/chapters/04b_dac_ta_uc_huy.md
  - docs/04_final_report/chapters/04c_dac_ta_uc_qt_nfr_hoa.md
  - docs/02_design_and_architecture/erd.md
Hướng dẫn của template:
  - Dung lượng gợi ý: 5-7 trang. Mô hình khái niệm, chưa phụ thuộc công nghệ và ngôn ngữ lập trình.
Trạng thái: Chờ rà soát
-->

# PHÂN TÍCH YÊU CẦU {#sec:ch5}

Chương này chuyển hóa đặc tả yêu cầu ở Chương 4 thành mô hình phân tích ở mức khái niệm, hoàn toàn độc lập với nền tảng công nghệ và ngôn ngữ cài đặt. Nội dung bao gồm việc xác định ba nhóm lớp phân tích cho từng use case, mô hình hóa tương tác qua biểu đồ trình tự, xây dựng biểu đồ lớp phân tích và mô hình thực thể liên kết mức khái niệm.

## Xác định lớp phân tích

Từ danh mục 12 use case nghiệp vụ chính ở Chương 4, nhóm tách các danh từ nghiệp vụ, phân loại theo mô hình biên, điều khiển và thực thể, đồng thời loại bỏ các từ đồng nghĩa và các đại lượng tính được. Kết quả xác định lớp phân tích theo từng use case được tổng hợp tại Bảng \ref{tbl:ch5-lop-phan-tich-theo-use-case}.

: Lớp phân tích theo use case {#tbl:ch5-lop-phan-tich-theo-use-case}

| Use case | Lớp biên | Lớp điều khiển | Lớp thực thể |
|---|---|---|---|
| `UC-01` | Màn hình quản lý căn hộ | Điều khiển quản lý căn hộ | `Apartment`, `AuditLog` |
| `UC-02` | Màn hình quản lý chủ hộ | Điều khiển hộ gia đình | `Apartment`, `Person`, `Household`, `Resident`, `HouseholdHeadHistory`, `AuditLog` |
| `UC-03` | Màn hình quản lý nhân khẩu | Điều khiển cư trú | `Household`, `Person`, `Resident`, `ResidentDocument`, `AuditLog` |
| `UC-04` | Màn hình quầy thu phí, Biểu mẫu in phiếu thu | Điều khiển thanh toán | `Apartment`, `Invoice`, `InvoiceItem`, `Receipt`, `AuditLog` |
| `UC-05` | Màn hình báo cáo quỹ, Bộ xuất báo cáo quỹ | Điều khiển báo cáo quỹ | `CampaignFund`, `FundContribution`, `Apartment`, `Household`, `Receipt` |
| `UC-06` | Màn hình báo cáo nợ phí, Bộ xuất báo cáo nợ phí | Điều khiển báo cáo nợ phí | `Invoice`, `Apartment`, `Household`, `Receipt` |
| `UC-07` | Màn hình quản trị tài khoản | Điều khiển tài khoản | `Person`, `User`, `AuditLog` |
| `UC-08` | Màn hình báo cáo cư dân, Bộ xuất báo cáo cư dân | Điều khiển báo cáo cư dân | `Apartment`, `Household`, `Person`, `Resident` |
| `UC-09` | Màn hình cấu hình biểu phí | Điều khiển biểu phí | `FeeType`, `AuditLog` |
| `UC-10` | Màn hình lập bảng kê tháng | Điều khiển lập hóa đơn | `Apartment`, `FeeType`, `Invoice`, `InvoiceItem`, `AuditLog` |
| `UC-11` | Màn hình đợt vận động quỹ | Điều khiển đợt vận động | `CampaignFund`, `AuditLog` |
| `UC-12` | Màn hình thu quỹ tự nguyện, Biểu mẫu in phiếu xác nhận | Điều khiển đóng góp tự nguyện | `CampaignFund`, `Apartment`, `FundContribution`, `Receipt`, `AuditLog` |

**Kết quả hợp nhất:** Sau khi rà soát chéo toàn bộ 12 use case, nhóm chuẩn hóa tên lớp thực thể theo quy chuẩn UML tiếng Anh để đồng bộ một-một với thiết kế lớp và cơ sở dữ liệu ở Chương 6. Các danh từ đồng nghĩa như phòng và căn hộ được gom về `Apartment`; phiếu thu bắt buộc và phiếu xác nhận ủng hộ gom về `Receipt` kèm ràng buộc loại trừ lẫn nhau. Thông tin định danh chung của chủ hộ, cư dân và cán bộ BQT được tách vào `Person` nhằm tránh trùng lặp CCCD giữa `User` và `Resident`. Các giá trị suy diễn như `/ageGroup`, `/amount`, `/totalAmount` và `/totalCollected` được giữ dạng thuộc tính dẫn xuất thay vì tạo lớp mới, hội tụ chính xác về 14 lớp thực thể cốt lõi ở Mục 5.3.

## Biểu đồ trình tự

### Biểu đồ trình tự phân hệ căn hộ, cư dân, thu phí và báo cáo

Các biểu đồ trình tự dưới đây mô tả luồng tương tác mức phân tích cho sáu use case cốt lõi từ `UC-01` đến `UC-06`, đối chiếu trực tiếp từng bước với đặc tả ở Mục 4.3. Trong mọi biểu đồ, lớp biên chỉ trao đổi với lớp điều khiển và không thao tác trực tiếp lên lớp thực thể.

Hình \ref{fig:ch5-seq-uc01-can-ho} đối chiếu các bước 1 đến 7 của đặc tả `UC-01`. Quy tắc kiểm tra biên tầng từ 1 đến 30, diện tích thông thủy dương và tính duy nhất mã căn hộ được tập trung tại lớp Điều khiển quản lý căn hộ ở nhánh 4a, 4b và 5a trước khi ghi đồng thời thực thể Căn hộ và Nhật ký hệ thống.

![Biểu đồ trình tự use case UC-01 Thêm mới và cập nhật thông tin căn hộ](../figures/ch05/seq_uc01_can_ho.png){#fig:ch5-seq-uc01-can-ho width=92%}

Hình \ref{fig:ch5-seq-uc02-chu-ho} đối chiếu các bước 1 đến 8 của đặc tả `UC-02`. Lớp Điều khiển hộ gia đình thực hiện tra cứu CCCD dùng chung ở bước 4, đối chiếu mã chủ hộ dự kiến chống ghi đè phiên cũ ở nhánh 6b, chặn cá nhân cư trú đồng thời hai hộ ở nhánh 7c và lưu ảnh chụp lịch sử chủ hộ bất biến ở bước 8.

![Biểu đồ trình tự use case UC-02 Gán và thay đổi chủ hộ của căn hộ](../figures/ch05/seq_uc02_chu_ho.png){#fig:ch5-seq-uc02-chu-ho width=92%}

Hình \ref{fig:ch5-seq-uc03-nhan-khau-cu-tru} đối chiếu các bước 1 đến 8 của đặc tả `UC-03`. Lớp Điều khiển cư trú kiểm tra điều kiện thời hạn Tạm trú và Tạm vắng theo Luật Cư trú 2020 tại nhánh 4b, xác minh hộ đang hoạt động ở nhánh 5a và quét trùng lặp CCCD toàn cục ở nhánh 6a trước khi lưu hồ sơ và tự động phân nhóm tuổi.

![Biểu đồ trình tự use case UC-03 Thêm mới nhân khẩu và quản lý biến động cư trú](../figures/ch05/seq_uc03_nhan_khau_cu_tru.png){#fig:ch5-seq-uc03-nhan-khau-cu-tru width=92%}

Hình \ref{fig:ch5-seq-uc04-thu-tien-gach-no} đối chiếu các bước 1 đến 8 của đặc tả `UC-04`. Lớp Điều khiển thanh toán xác minh phiên bản khóa lạc quan tại bước 5 để hoàn tác giao dịch khi hai thủ quỹ cùng gạch nợ ở nhánh 5b, đồng thời bảo đảm biên lai phí bắt buộc ở bước 6 tuân thủ ràng buộc loại trừ lẫn nhau và tách riêng bước xuất PDF ở bước 8.

![Biểu đồ trình tự use case UC-04 Thu tiền, gạch nợ hóa đơn bắt buộc và in phiếu thu PDF](../figures/ch05/seq_uc04_thu_tien_gach_no.png){#fig:ch5-seq-uc04-thu-tien-gach-no width=92%}

Hình \ref{fig:ch5-seq-uc05-bao-cao-quy-cong-khai} đối chiếu các bước 1 đến 7 của đặc tả `UC-05`. Lớp Điều khiển báo cáo quỹ kiểm tra tính hợp lệ của bộ lọc ngày và tầng ở nhánh 4a, 4b, sau đó áp dụng nhánh 6a khi bật chế độ công khai sảnh để ẩn hoàn toàn CCCD, số điện thoại, phương thức nộp, mã phiếu và dòng 0 VNĐ trước khi xuất tệp.

![Biểu đồ trình tự use case UC-05 Tổng hợp và xuất báo cáo quỹ tự nguyện công khai](../figures/ch05/seq_uc05_bao_cao_quy_cong_khai.png){#fig:ch5-seq-uc05-bao-cao-quy-cong-khai width=92%}

Hình \ref{fig:ch5-seq-uc06-bao-cao-no-phi} đối chiếu các bước 1 đến 7 của đặc tả `UC-06`. Lớp Điều khiển báo cáo nợ phí kiểm tra biên tháng và năm kỳ thu tại nhánh 4a, chỉ truy vấn hóa đơn phí bắt buộc tách biệt hoàn toàn quỹ tự nguyện ở bước 5, hỗ trợ tra cứu lịch sử nhiều kỳ theo mã căn ở bước 6 và xuất báo cáo Excel hoặc PDF ở bước 7.

![Biểu đồ trình tự use case UC-06 Tra cứu lịch sử thanh toán và xuất báo cáo nợ phí bắt buộc](../figures/ch05/seq_uc06_bao_cao_no_phi.png){#fig:ch5-seq-uc06-bao-cao-no-phi width=92%}
