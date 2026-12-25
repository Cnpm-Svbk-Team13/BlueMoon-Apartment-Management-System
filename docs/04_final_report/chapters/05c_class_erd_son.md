<!--
Người viết: Nguyễn Xuân Sơn | Rà soát: Phạm Thái Hoà | Hạn: 23/12 17:00 (C5) | Đầu vào: C3, Ch5.1–5.2 | Đầu ra: C5, Ch5.3–5.5
Nguồn tái sử dụng trong repo:
  - docs/02_design_and_architecture/erd.md
  - docs/02_design_and_architecture/workflows.md
  - docs/02_design_and_architecture/SRS.md
Hướng dẫn của template:
  - Tập trung vào lớp thực thể. Ghi bản số ở cả hai đầu quan hệ. Giá trị tính được đánh dấu bằng dấu / phía trước.
  - Chưa cần kiểu dữ liệu hay khóa ngoại. Dùng thống nhất một loại ký hiệu. Thử mô hình bằng một dữ liệu cụ thể.
Trạng thái: Chờ rà soát
-->

## Biểu đồ lớp phân tích

Trên cơ sở tách danh từ nghiệp vụ từ đặc tả yêu cầu và hợp nhất ở Mục 5.1, nhóm xây dựng mô hình lớp phân tích tập trung vào 14 lớp thực thể nghiệp vụ tại Hình \ref{fig:ch5-bieu-do-lop-phan-tich}. Tên lớp và thuộc tính nghiệp vụ được chuẩn hóa theo quy ước tiếng Anh đồng bộ với mô hình miền ở Chương 6 nhưng vẫn giữ mức khái niệm, lược bỏ kiểu dữ liệu và khóa kỹ thuật. Mô hình ghi đầy đủ bản số ở cả hai đầu quan hệ và đánh dấu bốn thuộc tính dẫn xuất bằng ký hiệu `/` phía trước:

- **Nhóm tuổi** (`/ageGroup`) trên `Person`: suy diễn từ `dateOfBirth` và ngày hiện tại để phân loại trẻ em, người trưởng thành và người cao tuổi phục vụ báo cáo hành chính (`RAW-007`).
- **Thành tiền** (`/amount`) trên `InvoiceItem`: tính bằng tích giữa `quantity` và `unitPrice`.
- **Tổng tiền phải thu** (`/totalAmount`) trên `Invoice`: tổng hợp từ toàn bộ các dòng `InvoiceItem` thuộc kỳ thu đó.
- **Tổng tiền đã quyên góp** (`/totalCollected`) trên `CampaignFund`: tổng lũy kế các bản ghi `FundContribution` thuộc đợt vận động.

![Biểu đồ lớp phân tích](../figures/ch05/class_phan_tich.png){#fig:ch5-bieu-do-lop-phan-tich width=96%}

## Mô hình thực thể liên kết

Mô hình thực thể liên kết mức khái niệm sử dụng thống nhất ký hiệu chân chim và lược bỏ các chi tiết triển khai như kiểu dữ liệu SQL hay cột khóa ngoại tại Hình \ref{fig:ch5-bieu-do-thuc-the-lien-ket-erd-muc-khai-n}. Điểm thiết kế trọng yếu là tách riêng `PERSON` khỏi `USER` và `RESIDENT` nhằm tránh trùng lặp số CCCD khi một cá nhân vừa là cán bộ BQT vừa là cư dân. Đồng thời, nhánh `INVOICE` của phí bắt buộc được tách hoàn toàn khỏi nhánh `FUND_CONTRIBUTION` của quỹ tự nguyện thông qua ràng buộc loại trừ lẫn nhau `XOR` tại `RECEIPT`.

![Biểu đồ thực thể liên kết (ERD) mức khái niệm](../figures/ch05/erd_khai_niem.png){#fig:ch5-bieu-do-thuc-the-lien-ket-erd-muc-khai-n width=96%}

Ý nghĩa nghiệp vụ, bản số hai đầu và căn cứ yêu cầu của các mối quan hệ chính được tổng hợp trong Bảng \ref{tbl:ch5-mo-ta-cac-quan-he}.

: Mô tả các quan hệ {#tbl:ch5-mo-ta-cac-quan-he}

| Quan hệ | Bản số | Ý nghĩa và căn cứ |
|---|---|---|
| `Person` – `User` | `1` – `0..1` | Một cá nhân có thể không có tài khoản hoặc có tối đa một tài khoản đăng nhập hệ thống (`US-SEC-01`, `US-SEC-02`). |
| `User` – `AuditLog` | `0..1` – `0..*` | Mọi thao tác nghiệp vụ và đăng nhập hợp lệ đều gắn với một tài khoản; trường hợp đăng nhập sai tên tài khoản không tồn tại được phép ghi nhật ký không gắn tài khoản (`NFR-02`). |
| `Apartment` – `Household` | `1` – `0..*` | Một căn hộ có thể đang trống hoặc lưu lịch sử nhiều hộ gia đình theo thời gian, nhưng tại cùng một thời điểm chỉ có tối đa một hộ ở trạng thái hoạt động (`US-001`). |
| `Person` – `Household` | `1` – `0..*` | Một cá nhân có đủ CCCD 12 chữ số và số điện thoại 10 chữ số có thể đại diện làm chủ hộ cho một hoặc nhiều hộ gia đình (`RAW-002`, `RSK-12`). |
| `Household` – `Resident` | `1` – `1..*` | Mỗi hộ gia đình có ít nhất một nhân khẩu là chủ hộ; mỗi cá nhân tại một thời điểm chỉ cư trú tại tối đa một hộ (`US-002`, `US-003`). |
| `Resident` – `ResidentDocument` | `1` – `0..*` | Mỗi nhân khẩu có thể đính kèm nhiều ảnh hoặc tệp PDF giấy tờ phục vụ đối chiếu hành chính (`RAW-008`, `US-002`). |
| `Household` – `HouseholdHeadHistory` | `1` – `0..*` | Ghi nhận bất biến mọi lần thay đổi chủ hộ kèm ảnh chụp thông tin trước và sau khi thay đổi (`US-001`). |
| `Apartment` – `Invoice` | `1` – `0..*` | Mỗi căn hộ phát sinh tối đa một hóa đơn bắt buộc cho mỗi cặp tháng và năm kỳ thu (`US-006`). |
| `Invoice` – `InvoiceItem` | `1` – `1..*` | Mỗi hóa đơn tháng phải gồm ít nhất một dòng khoản phí bắt buộc; mỗi dòng gắn với đúng một loại phí `FeeType` (`US-005`, `US-006`). |
| `Apartment` – `FundContribution` | `1` – `0..*` | Căn hộ có thể không ủng hộ hoặc ủng hộ nhiều lần cho các đợt quỹ khác nhau với số tiền tùy tâm từ 0 VNĐ trở lên (`US-009`, Nghị định 93/2021). |
| `CampaignFund` – `FundContribution` | `1` – `0..*` | Một đợt vận động quyên góp tiếp nhận không giới hạn số lượt đóng góp từ các căn hộ trong thời gian mở đợt (`US-008`, `US-009`). |
| `Invoice` / `FundContribution` – `Receipt` | `0..1` – `0..1` (`XOR`) | Khi hóa đơn được thanh toán sẽ phát sinh đúng một biên lai phí bắt buộc; khi ghi nhận ủng hộ sẽ phát sinh đúng một phiếu xác nhận quỹ và hai nguồn này loại trừ nhau hoàn toàn (`RAW-024`, `US-007`, `US-009`). |

### Kiểm chứng mô hình khái niệm bằng dữ liệu cụ thể

Để kiểm chứng mô hình không có mâu thuẫn bản số hay thiếu liên kết, nhóm thử nghiệm trên một kịch bản dữ liệu tổng hợp tại căn hộ `P1204`:

1. **Hồ sơ căn hộ và hộ gia đình:** Căn hộ `P1204` nằm ở tầng 12 với diện tích thông thủy 75.50 m² thuộc loại căn hộ ở, đang gắn với hộ gia đình `HK-1204-2026` ở trạng thái hoạt động. Cá nhân Nguyễn Văn An mang CCCD 12 chữ số hợp lệ và số điện thoại hợp lệ vừa là chủ hộ của hộ trên, vừa có bản ghi Nhân khẩu mang quan hệ Chủ hộ ở trạng thái Thường trú. Thành viên thứ hai là Trần Thị Bình mang quan hệ Vợ/Chồng ở trạng thái Tạm trú từ ngày 01/11/2026 đến ngày 31/12/2026 kèm một tệp ảnh giấy tờ.
2. **Kỳ thu phí bắt buộc tháng 12/2026:** Từ hai biểu phí đang áp dụng gồm phí dịch vụ 6,000 VNĐ/m² và phí quản lý 7,000 VNĐ/m², hệ thống lập Hóa đơn tháng `BILL-202612-12` chụp diện tích 75.50 m² gồm hai dòng chi tiết là 453,000 VNĐ và 528,500 VNĐ, cho tổng tiền phải thu 981,500 VNĐ. Khi thủ quỹ gạch nợ, hệ thống phát hành Chứng từ thu tiền `REC-INV-101` loại phí bắt buộc chỉ liên kết tới hóa đơn `BILL-202612-12`.
3. **Ủng hộ quỹ tự nguyện:** Cùng ngày, gia đình ủng hộ 100,000 VNĐ cho Đợt vận động quỹ Khuyến học 2026 (`FUND-KH-2026`). Hệ thống lưu một bản ghi Đóng góp tự nguyện độc lập và phát hành Chứng từ thu tiền `REC-FUND-205` loại quỹ tự nguyện chỉ liên kết tới bản ghi đóng góp đó, không làm thay đổi công nợ hay biên lai của `BILL-202612-12`. Khi xuất danh sách niêm yết ở chế độ công khai (Public Mode) theo Nghị định 13/2023/NĐ-CP, hệ thống giữ nguyên dữ liệu 12 chữ số CCCD trong quản trị nội bộ nhưng ẩn hoàn toàn CCCD, số điện thoại, hình thức nộp, mã phiếu xác nhận và các dòng đóng góp 0 VNĐ.

Kịch bản trên đi qua đầy đủ các liên kết chính của mô hình mà không phát sinh dư thừa dữ liệu định danh hay vi phạm ràng buộc tách bạch pháp lý.

## Đóng góp và sử dụng AI trong chương

Bảng \ref{tbl:ch5-dong-gop-va-su-dung-ai-trong-chuong-5} tổng hợp đóng góp, rà soát chéo và mức độ sử dụng AI của toàn bộ Chương 5 theo thang đo từ 0 đến 3.

: Đóng góp và sử dụng AI trong Chương 5 {#tbl:ch5-dong-gop-va-su-dung-ai-trong-chuong-5}

| Sản phẩm | Người thực hiện | Người rà soát | Mức AI | Mã nhật ký | Minh chứng |
|---|---|---|---|---|---|
| Xác định lớp phân tích và hợp nhất thực thể (5.1) | Nguyễn Xuân Sơn | Phạm Thái Hoà | 2 | `AI-044` | `chapters/05a_phan_tich_seq_son.md` |
| Biểu đồ trình tự `UC-01` đến `UC-06` (5.2a) | Nguyễn Xuân Sơn | Phạm Thái Hoà | 2 | `AI-044` | `diagrams/ch05/seq_uc01_can_ho.puml` đến `seq_uc06_bao_cao_no_phi.puml`, `chapters/05a_phan_tich_seq_son.md` |
| Biểu đồ trình tự `UC-07` đến `UC-12` (5.2b) | Phạm Thái Hoà | Nguyễn Xuân Sơn | 2 | Chờ cập nhật (`AI-061`–`AI-080`) | `figures/ch05/seq_quan_ly_tai_khoan.png` đến `seq_ghi_nhan_dong_gop.png`, `chapters/05b_seq_hoa.md` |
| Biểu đồ lớp phân tích (5.3) và ERD khái niệm (5.4) | Nguyễn Xuân Sơn | Phạm Thái Hoà | 2 | `AI-043` | `diagrams/ch05/class_phan_tich.puml`, `diagrams/ch05/erd_khai_niem.puml`, `chapters/05c_class_erd_son.md` |

Khi đối chiếu bản vẽ nháp đầu tiên do AI sinh ra với đặc tả `US-001`, `US-007` và `US-009`, nhóm phát hiện hai lỗi nghiệp vụ nghiêm trọng. Thứ nhất, AI nối trực tiếp Căn hộ với Hộ gia đình theo quan hệ một tới không hoặc một, làm mất khả năng lưu lịch sử các hộ đã chuyển đi. Thứ hai, AI cho phép một Chứng từ thu tiền liên kết đồng thời cả Hóa đơn tháng lẫn Đóng góp tự nguyện, vi phạm Nghị định 93/2021/NĐ-CP. Nhóm đã sửa bản số Căn hộ tới Hộ gia đình thành một tới nhiều kèm quy tắc tối đa một hộ đang hoạt động, đồng thời bổ sung ràng buộc loại trừ lẫn nhau `XOR` vào cả biểu đồ lớp phân tích, ERD khái niệm và biểu đồ trình tự `UC-04`.
