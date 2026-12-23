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

Trên cơ sở tách danh từ nghiệp vụ từ đặc tả yêu cầu và loại bỏ các từ đồng nghĩa (như "phòng" và "căn hộ", "biên lai" và "phiếu xác nhận"), nhóm xây dựng mô hình lớp phân tích tập trung vào 14 lớp thực thể nghiệp vụ (Hình \ref{fig:ch5-bieu-do-lop-phan-tich}). Mô hình hoàn toàn độc lập với nền tảng công nghệ, ghi đầy đủ bản số ở cả hai đầu quan hệ và đánh dấu các thuộc tính dẫn xuất bằng ký hiệu `/` phía trước gồm:

- `/nhómTuổi` trên lớp **Cá Nhân**: suy diễn từ `ngàySinh` và ngày hiện tại để phân loại trẻ em, người trưởng thành, người cao tuổi phục vụ báo cáo hành chính (`RAW-007`).
- `/thànhTiền` trên lớp **Chi Tiết Hóa Đơn**: tính từ `diệnTíchÁpDụng × đơnGiáÁpDụng`.
- `/tổngTiềnPhảiThu` trên lớp **Hóa Đơn Tháng**: tổng hợp từ toàn bộ các dòng **Chi Tiết Hóa Đơn** thuộc kỳ thu đó.
- `/tổngTiềnĐãQuyGóp` trên lớp **Đợt Vận Động Quỹ**: tổng lũy kế các bản ghi **Đóng Góp Tự Nguyện** thuộc đợt vận động.

![Biểu đồ lớp phân tích](../figures/ch05/class_phan_tich.png){#fig:ch5-bieu-do-lop-phan-tich width=96%}

## Mô hình thực thể liên kết

Mô hình thực thể liên kết (ERD) mức khái niệm sử dụng thống nhất ký hiệu chân chim (Crow's Foot) và lược bỏ các chi tiết triển khai như kiểu dữ liệu SQL hay cột khóa ngoại (Hình \ref{fig:ch5-bieu-do-thuc-the-lien-ket-erd-muc-khai-n}). Điểm thiết kế trọng yếu của mô hình là tách riêng thực thể **Cá Nhân** khỏi **Tài Khoản** và **Nhân Khẩu** (tránh trùng lặp thông tin định danh CCCD khi một cá nhân vừa là thành viên BQT vừa là cư dân), đồng thời tách hoàn toàn nhánh **Hóa Đơn Tháng** (phí bắt buộc) khỏi nhánh **Đóng Góp Tự Nguyện** (quỹ tùy tâm) thông qua ràng buộc loại trừ `{XOR}` tại thực thể **Chứng Từ Thu Tiền**.

![Biểu đồ thực thể liên kết (ERD) mức khái niệm](../figures/ch05/erd_khai_niem.png){#fig:ch5-bieu-do-thuc-the-lien-ket-erd-muc-khai-n width=96%}

Ý nghĩa nghiệp vụ, bản số hai đầu và căn cứ yêu cầu của các mối quan hệ chính được tổng hợp trong Bảng \ref{tbl:ch5-mo-ta-cac-quan-he}.

: Mô tả các quan hệ {#tbl:ch5-mo-ta-cac-quan-he}

| Quan hệ | Bản số | Ý nghĩa và căn cứ |
|---|---|---|
| Cá Nhân – Tài Khoản | `1` – `0..1` | Một cá nhân có thể không có tài khoản (cư dân thông thường) hoặc có tối đa một tài khoản đăng nhập hệ thống (`US-SEC-01`, `US-SEC-02`). |
| Tài Khoản – Nhật Ký Hệ Thống | `0..1` – `0..*` | Mọi thao tác nghiệp vụ và đăng nhập hợp lệ đều gắn với một tài khoản; riêng trường hợp đăng nhập sai tên tài khoản không tồn tại được phép ghi nhật ký không gắn tài khoản (`NFR-02`). |
| Căn Hộ – Hộ Gia Đình | `1` – `0..*` | Một căn hộ có thể đang trống (`0`) hoặc lưu lịch sử nhiều hộ gia đình theo thời gian, nhưng tại cùng một thời điểm chỉ có tối đa **1 hộ đang ở (`ACTIVE`)** (`US-001`). |
| Cá Nhân – Hộ Gia Đình | `1` – `0..*` | Một cá nhân có đầy đủ CCCD 12 chữ số và SĐT 10 chữ số có thể đại diện làm chủ hộ cho một hoặc nhiều hộ gia đình (ví dụ chủ sở hữu nhiều căn hộ, `RAW-002`, `RSK-12`). |
| Hộ Gia Đình – Nhân Khẩu | `1` – `1..*` | Mỗi hộ gia đình có ít nhất một nhân khẩu (tối thiểu là chủ hộ có quan hệ `HEAD`), và mỗi cá nhân tại một thời điểm chỉ cư trú tại tối đa một hộ (`US-002`, `US-003`). |
| Nhân Khẩu – Giấy Tờ Cư Trú | `1` – `0..*` | Mỗi nhân khẩu có thể đính kèm nhiều ảnh/PDF giấy tờ (CCCD hai mặt, hợp đồng thuê nhà) phục vụ đối chiếu hành chính (`RAW-008`, `US-002`). |
| Hộ Gia Đình – Lịch Sử Chủ Hộ | `1` – `0..*` | Ghi nhận bất biến mọi lần thay đổi chủ hộ kèm ảnh chụp thông tin trước và sau khi thay đổi (`US-001`). |
| Căn Hộ – Hóa Đơn Tháng | `1` – `0..*` | Mỗi căn hộ phát sinh tối đa một hóa đơn bắt buộc cho mỗi cặp `(Tháng, Năm)` kỳ thu (`US-006`). |
| Hóa Đơn Tháng – Chi Tiết Hóa Đơn | `1` – `1..*` | Mỗi hóa đơn tháng phải gồm ít nhất một dòng khoản phí bắt buộc; mỗi dòng gắn với đúng một loại phí bắt buộc (`US-005`, `US-006`). |
| Căn Hộ – Đóng Góp Tự Nguyện | `1` – `0..*` | Căn hộ có thể không ủng hộ (`0`) hoặc ủng hộ nhiều lần cho các đợt quỹ khác nhau với số tiền tùy tâm $\ge 0$ VNĐ (`US-009`, Nghị định 93/2021). |
| Đợt Vận Động Quỹ – Đóng Góp Tự Nguyện | `1` – `0..*` | Một đợt vận động quyên góp tiếp nhận không giới hạn số lượt đóng góp từ các căn hộ trong thời gian mở đợt (`US-008`, `US-009`). |
| Hóa Đơn Tháng / Đóng Góp Tự Nguyện – Chứng Từ Thu Tiền | `0..1` – `0..1` (`XOR`) | Khi hóa đơn được thanh toán sẽ phát sinh đúng một biên lai phí bắt buộc; khi ghi nhận ủng hộ sẽ phát sinh đúng một phiếu xác nhận quỹ. Hai nguồn này loại trừ nhau hoàn toàn (`RAW-024`, `US-007`, `US-009`). |

### Kiểm chứng mô hình khái niệm bằng dữ liệu cụ thể

Để kiểm chứng mô hình không có mâu thuẫn bản số hay thiếu liên kết, nhóm thử nghiệm trên một kịch bản dữ liệu tổng hợp tại căn hộ `P1204`:

1. **Hồ sơ căn hộ và hộ gia đình:** Căn hộ `P1204` (tầng 12, diện tích thông thủy $75{,}50\text{ m}^2$, loại `RESIDENTIAL`) đang gắn với hộ gia đình `HK-1204-2026` (`ACTIVE`). Cá nhân *Nguyễn Văn An* (CCCD 12 chữ số hợp lệ, hiển thị che `001090****12`, SĐT `0912****01`) vừa là chủ hộ của `HK-1204-2026`, vừa là bản ghi **Nhân Khẩu** có quan hệ `HEAD`, trạng thái `THUONG_TRU`. Thành viên thứ hai là *Trần Thị Bình* (quan hệ `SPOUSE`, trạng thái `TAM_TRU`, từ `01/11/2026` đến `31/12/2026`, đính kèm 1 tệp ảnh CCCD).
2. **Kỳ thu phí bắt buộc tháng 12/2026:** Từ hai **Loại Phí Bắt Buộc** đang áp dụng là *Phí dịch vụ* ($6.000$ VNĐ/$\text{m}^2$) và *Phí quản lý* ($7.000$ VNĐ/$\text{m}^2$), hệ thống tạo 1 **Hóa Đơn Tháng** `BILL-202612-12` (mã sinh theo `apartment_id = 12`) chụp diện tích $75{,}50\text{ m}^2$, gồm 2 **Chi Tiết Hóa Đơn**: $453.000$ VNĐ và $528.500$ VNĐ, dẫn xuất `/tổngTiềnPhảiThu` $= 981.500$ VNĐ. Khi thủ quỹ gạch nợ, hệ thống phát hành **Chứng Từ Thu Tiền** `REC-INV-101` (loại `MANDATORY_FEE`) chỉ liên kết tới `BILL-202612-12`.
3. **Ủng hộ quỹ tự nguyện:** Cùng ngày, gia đình ủng hộ $100.000$ VNĐ cho **Đợt Vận Động Quỹ** *Quỹ Khuyến học 2026* (`FUND-KH-2026`). Hệ thống lưu 1 **Đóng Góp Tự Nguyện** độc lập và phát hành **Chứng Từ Thu Tiền** `REC-FUND-205` (loại `VOLUNTARY_FUND`) chỉ liên kết tới bản ghi đóng góp đó — không làm thay đổi công nợ hay biên lai của `BILL-202612-12`.

Kịch bản trên đi qua đủ các liên kết chính của mô hình mà không phát sinh dư thừa dữ liệu định danh hay vi phạm ràng buộc tách bạch pháp lý.

## Đóng góp và sử dụng AI trong chương

Bảng \ref{tbl:ch5-dong-gop-va-su-dung-ai-trong-chuong-5} tổng hợp đóng góp, rà soát chéo và mức độ sử dụng AI của phần việc phân tích yêu cầu (Chương 5.3–5.4 do Sơn thực hiện, bàn giao theo Hợp đồng C5 cho Hoà; các dòng cho mục 5.1–5.2 sẽ được cập nhật đầy đủ sau khi chốt C3 và 5.2b).

: Đóng góp và sử dụng AI trong Chương 5 {#tbl:ch5-dong-gop-va-su-dung-ai-trong-chuong-5}

| Sản phẩm | Người thực hiện | Người rà soát | Mức AI | Mã nhật ký | Minh chứng |
|---|---|---|---|---|---|
| Biểu đồ lớp phân tích (`5.3`) và ERD khái niệm (`5.4`) — đầu ra C5 | Nguyễn Xuân Sơn | Phạm Thái Hoà | 2 | `AI-003` | `diagrams/ch05/class_phan_tich.puml`, `diagrams/ch05/erd_khai_niem.puml`, `chapters/05c_class_erd_son.md` |

*Nhận xét kiểm chứng AI:* Khi đối chiếu bản vẽ nháp đầu tiên do AI sinh ra với đặc tả `US-001` và `US-007`/`US-009`, nhóm phát hiện **hai lỗi nghiệp vụ nghiêm trọng**: (1) AI nối trực tiếp `Căn Hộ` với `Hộ Gia Đình` theo quan hệ `1 – 0..1`, làm mất khả năng lưu lịch sử các hộ đã chuyển đi (`MOVED_OUT`/`TRANSFERRED`); và (2) AI cho phép một `Chứng Từ Thu Tiền` liên kết đồng thời cả `Hóa Đơn Tháng` lẫn `Đóng Góp Tự Nguyện`, vi phạm Nghị định 93/2021/NĐ-CP. Nhóm đã sửa bản số `Căn Hộ – Hộ Gia Đình` thành `1 – 0..*` (kèm quy tắc tối đa 1 hộ `ACTIVE`) và bổ sung ràng buộc loại trừ `{XOR}` vào cả hai biểu đồ.
