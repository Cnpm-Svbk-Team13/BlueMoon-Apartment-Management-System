<!--
Người viết: Nghiêm Đức Anh | Rà soát: Phạm Nam Khánh | Hạn: 24/12 18:00 | Đầu vào: tag v1.0.0 | Đầu ra: Ch9.4, Ch9.5
Nguồn tái sử dụng trong repo:
  - src/main/resources/templates/
  - src/main/java/com/bluemoon/bfms/controller/
  - database/README.md
  - database/seed_data.sql
  - docs/03_operations_and_guides/local-development.md
Hướng dẫn của template:
  - Tổ chức theo công việc người dùng cần làm, viết cho người không biết lập trình, nêu cách xử lý khi nhầm lẫn.
  - Dùng tài khoản và dữ liệu tổng hợp có trong seed của môi trường cục bộ.
  - Nếu không có bản trực tuyến, ghi rõ hệ thống chỉ chạy cục bộ.
Trạng thái: Chờ rà soát
-->

## Hướng dẫn sử dụng

Hệ thống được dùng cục bộ trong môi trường demo của nhóm. Người sử dụng mở trình duyệt tại `http://127.0.0.1:8080`, sau đó đăng nhập bằng tài khoản phù hợp với vai trò. Các tên người, căn hộ, khoản tiền và thời gian trong phần này là dữ liệu tổng hợp phục vụ trình diễn, không phải dữ liệu cư dân thật.

### Chuẩn bị trước khi sử dụng

Trước khi đăng nhập, cần bảo đảm PostgreSQL và ứng dụng đã được khởi động theo hướng dẫn cài đặt của Chương 9. Cơ sở dữ liệu demo phải được nạp các tệp seed tương ứng với phiên bản đang trình bày. Nếu ứng dụng dùng cổng khác, thay `8080` bằng cổng đã cấu hình.

| Nội dung | Giá trị demo |
|---|---|
| Địa chỉ cục bộ | `http://127.0.0.1:8080` |
| Tài khoản quản trị | `admin` |
| Tài khoản kế toán | `ketoan` |
| Tài khoản thu quỹ | `thuquy` |
| Mật khẩu demo | `Password@123` |
| Căn hộ mẫu | `P.601`, `P.602`, `P.1204` |
| Kỳ hóa đơn mẫu | `11/2026` |
| Biểu phí mẫu | Phí dịch vụ `8,000` VNĐ/m² và phí quản lý `7,500` VNĐ/m² |
| Quỹ mẫu | `FUND-NGHEO-2026` và `FUND-BAOLUT-2026` |

Mật khẩu trên chỉ có giá trị trong cơ sở dữ liệu demo cục bộ. Không sử dụng tài khoản hoặc mật khẩu này ở môi trường công khai. Hệ thống không cung cấp bản demo trực tuyến, mọi thao tác trong chương được thực hiện trên máy cục bộ.

### Đăng nhập và đổi mật khẩu

1. Mở `http://127.0.0.1:8080/login`.
2. Nhập tên tài khoản và mật khẩu demo, sau đó chọn **Đăng nhập**.
3. Kiểm tra thanh điều hướng hiển thị đúng nhóm chức năng của vai trò.
4. Chọn **Đổi mật khẩu** ở khu vực tài khoản nếu cần thay đổi mật khẩu.
5. Nhập mật khẩu mới hai lần và lưu biểu mẫu.

![Màn hình đăng nhập bằng tài khoản quản trị](../figures/ch09/ch09-01-dang-nhap-admin.png){#fig:ch9-dang-nhap-admin width=80%}

Nếu nhập sai nhiều lần, tài khoản có thể bị khóa tạm thời. Khi gặp lỗi này, không tiếp tục thử liên tục, chờ hết thời gian khóa hoặc nhờ tài khoản quản trị kiểm tra trạng thái tài khoản. Nếu mở trang không thuộc quyền, hệ thống hiển thị trang 403 và không thực hiện thao tác nghiệp vụ.

### Quản lý căn hộ và cư dân

Tài khoản `admin` hoặc `ketoan` mở **Quản lý căn hộ** tại `/admin/apartments`. Người dùng có thể xem danh sách, tạo căn hộ mới hoặc sửa thông tin căn hộ. Khi nhập diện tích, cần dùng diện tích thông thủy lớn hơn 0. Không xóa hoặc thay đổi dữ liệu mẫu trong lúc trình diễn nếu chưa tạo bản sao cơ sở dữ liệu.

Để quản lý cư dân, mở `/admin/residents` rồi thực hiện các bước sau:

1. Dùng bộ lọc theo căn hộ, tầng, trạng thái hoặc từ khóa để tìm hồ sơ.
2. Chọn **Thêm cư dân** khi cần tạo hồ sơ mới.
3. Nhập CCCD 12 chữ số, thông tin liên hệ và trạng thái cư trú.
4. Nếu chọn Tạm trú hoặc Tạm vắng, nhập đủ ngày bắt đầu và ngày kết thúc.
5. Lưu biểu mẫu và kiểm tra thông báo kết quả.
6. Dùng chức năng xuất Excel hoặc PDF nếu cần lập danh sách.

Nếu hệ thống báo trùng CCCD hoặc sai khoảng ngày, sửa dữ liệu trên biểu mẫu rồi lưu lại. Không dùng CCCD thật trong dữ liệu demo.

### Cấu hình khoản thu và lập hóa đơn

Tài khoản `admin` hoặc `ketoan` mở `/admin/fees` để xem biểu phí. Chọn **Thêm khoản thu** để tạo khoản mới, hoặc chọn một dòng để chỉnh sửa. Đơn giá phải phù hợp với loại phí, mã khoản thu đã tồn tại không được dùng lại. Sau khi lưu, kiểm tra trạng thái áp dụng và đơn giá trong danh sách.

![Danh sách khoản thu mẫu](../figures/ch09/ch09-02-quan-ly-khoan-thu.png){#fig:ch9-quan-ly-khoan-thu width=80%}

Để lập bảng kê hóa đơn:

1. Mở `/admin/invoices`.
2. Chọn tháng và năm cần lập bảng kê.
3. Chọn **Lập bảng kê**.
4. Kiểm tra tổng tiền theo diện tích và đơn giá đã cấu hình.
5. Nếu kỳ đã có hóa đơn, không bấm lặp lại để tạo dữ liệu không cần thiết, hệ thống phải bỏ qua hóa đơn đã tồn tại.

Hóa đơn đã tạo giữ đơn giá snapshot của kỳ đó. Vì vậy, khi biểu phí thay đổi ở kỳ sau, số tiền của hóa đơn cũ không được tự động thay đổi.

![Màn hình lập hóa đơn theo kỳ](../figures/ch09/ch09-03-lap-hoa-don.png){#fig:ch9-lap-hoa-don width=80%}

### Thu phí tại quầy và tải phiếu thu

Tài khoản `thuquy` mở `/cashier/payments`. Quy trình thu một hóa đơn gồm:

1. Nhập mã căn hộ hoặc bộ lọc để tìm căn hộ cần thu.
2. Chọn hóa đơn chưa thanh toán, ví dụ hóa đơn kỳ `11/2026` của `P.602`.
3. Kiểm tra số tiền và nhập tên người nộp.
4. Chọn **Tiền mặt** hoặc **Chuyển khoản**.
5. Chọn **Ghi nhận thanh toán**.
6. Kiểm tra hóa đơn chuyển sang trạng thái đã thanh toán.
7. Chọn tải phiếu thu PDF từ mã receipt được hiển thị.

![Màn hình thu phí căn hộ P.602](../figures/ch09/ch09-04-thu-phi-p602.png){#fig:ch9-thu-phi-p602 width=80%}

![Phiếu thu PDF sau khi thanh toán](../figures/ch09/ch09-05-phieu-thu-pdf.png){#fig:ch9-phieu-thu-pdf width=80%}

Trong kịch bản hai cửa sổ cùng thanh toán một hóa đơn, chỉ request đầu tiên được ghi nhận. Request sau bị từ chối do phiên bản hóa đơn đã thay đổi. Người thu quỹ cần tải lại danh sách trước khi thao tác tiếp, không gửi lại biểu mẫu cũ nhiều lần.

### Ghi nhận đóng góp quỹ tự nguyện

Tài khoản `thuquy` mở `/cashier/funds` để ghi nhận đóng góp, tài khoản `admin` hoặc `ketoan` mở `/admin/funds` để quản lý đợt vận động. Khi ghi nhận đóng góp, chọn đợt quỹ, căn hộ, tên người đóng góp, số tiền và phương thức thanh toán. Số tiền có thể bằng 0 theo tính chất tự nguyện.

Sau khi lưu, kiểm tra hai kết quả riêng biệt:

- Khoản đóng góp có receipt loại quỹ tự nguyện.
- Khoản đóng góp không xuất hiện trong nợ của hóa đơn phí bắt buộc.

Không chuyển khoản đóng góp tự nguyện vào màn hình gạch nợ hóa đơn. Nếu cần xem phiếu xác nhận, tải PDF tại đường dẫn receipt của quỹ.

![Màn hình ghi nhận đóng góp tự nguyện](../figures/ch09/ch09-06-dong-gop-tu-nguyen.png){#fig:ch9-dong-gop-tu-nguyen width=80%}

### Xem và xuất báo cáo

Tài khoản `admin` hoặc `ketoan` mở `/admin/reports`. Báo cáo công nợ cho phép lọc theo kỳ, căn hộ và trạng thái thanh toán, báo cáo quỹ cho phép lọc theo đợt vận động, căn hộ và khoảng thời gian.

Quy trình xuất báo cáo:

1. Chọn loại báo cáo.
2. Nhập các bộ lọc cần thiết.
3. Chọn **Xem báo cáo** để kiểm tra dữ liệu trên màn hình.
4. Chọn **Xuất Excel** hoặc **Xuất PDF**.
5. Mở tệp vừa tải và đối chiếu kỳ, căn hộ, tổng tiền và trạng thái.

![Báo cáo công nợ theo bộ lọc](../figures/ch09/ch09-07-bao-cao-cong-no.png){#fig:ch9-bao-cao-cong-no width=80%}

Khi chọn chế độ công khai cho báo cáo quỹ, các thông tin định danh nhạy cảm phải được che trước khi hiển thị hoặc xuất tệp. Chế độ công khai không được làm thay đổi bản ghi quản trị nội bộ.

![Báo cáo quỹ ở chế độ công khai](../figures/ch09/ch09-08-bao-cao-cong-khai.png){#fig:ch9-bao-cao-cong-khai width=80%}

## Bản demo

### Thông tin demo

: Thông tin phiên demo {#tbl:ch9-thong-tin-demo}

| Nội dung | Thông tin |
|---|---|
| Hình thức | Chạy cục bộ trên máy phát triển, không có bản trực tuyến |
| URL | `http://127.0.0.1:8080` |
| Tài khoản trình diễn | `admin`, `ketoan`, `thuquy` |
| Dữ liệu chính | Bảy căn hộ mẫu, biểu phí mẫu, hóa đơn kỳ `11/2026`, quỹ `FUND-NGHEO-2026` |
| Kết quả cần quan sát | Đăng nhập đúng vai trò, lập hóa đơn, gạch nợ, tạo receipt, tách quỹ tự nguyện và xuất báo cáo |
| Dữ liệu an toàn | Dữ liệu tổng hợp, không sử dụng mật khẩu cơ sở dữ liệu hoặc hồ sơ công dân thật |

### Kịch bản demo chính

Kịch bản bắt đầu bằng tài khoản `admin` để kiểm tra cấu hình, chuyển sang `ketoan` để kiểm tra hóa đơn, rồi dùng `thuquy` để ghi nhận thanh toán. Trình tự này thể hiện sự phân tách quyền giữa quản trị, kế toán và thu quỹ.

| Bước | Vai trò | Thao tác | Kết quả quan sát |
|---:|---|---|---|
| 1 | Admin | Đăng nhập và mở danh sách khoản thu | Hiển thị biểu phí `FEE-SVC` và `FEE-MGT` |
| 2 | Admin | Mở danh sách căn hộ và cư dân | Hiển thị dữ liệu mẫu, không có thông tin thật |
| 3 | Kế toán | Mở hóa đơn, chọn kỳ `11/2026` | Hiển thị hóa đơn của các căn hộ mẫu |
| 4 | Kế toán | Kiểm tra tổng tiền của `P.602` | Tiền được tính theo diện tích và hai đơn giá mẫu |
| 5 | Thu quỹ | Tìm `P.602`, chọn hóa đơn chưa thanh toán | Hiển thị số tiền cần thu và phiên bản hiện tại |
| 6 | Thu quỹ | Chọn Tiền mặt, nhập người nộp và ghi nhận | Hóa đơn chuyển sang đã thanh toán, receipt được tạo |
| 7 | Thu quỹ | Tải phiếu thu PDF | Tệp PDF chứa mã phiếu, căn hộ, kỳ thu và tổng tiền |
| 8 | Thu quỹ | Ghi nhận khoản đóng góp `0` cho `P.602` | Có receipt quỹ riêng, không phát sinh nợ bắt buộc |
| 9 | Kế toán | Mở báo cáo quỹ và bật chế độ công khai | Thông tin nhạy cảm được che trước khi xuất |
| 10 | Kế toán | Xuất báo cáo công nợ hoặc báo cáo quỹ | Tệp tải xuống khớp với bộ lọc đã chọn |

### Kịch bản xử lý tình huống sai

Trong phần trình diễn, có thể dùng các tình huống sau để chứng minh phản hồi của hệ thống:

| Tình huống | Cách thực hiện | Kết quả mong đợi |
|---|---|---|
| Đăng nhập sai | Nhập sai mật khẩu trong tài khoản mẫu | Hiển thị thông báo lỗi, không vào trang quản trị |
| Truy cập sai quyền | Dùng `thuquy` mở trang chỉ dành cho quản trị | Hiển thị trang 403, không thực hiện thao tác |
| Mã khoản thu trùng | Tạo khoản thu dùng lại mã đã có | Form báo lỗi và không tạo bản ghi mới |
| Đơn giá không hợp lệ | Nhập đơn giá ngoài giới hạn loại phí | Không lưu dữ liệu, hiển thị lỗi nghiệp vụ |
| Gạch nợ hai lần | Gửi lại biểu mẫu với `expectedVersion` cũ | Request sau bị chặn, không tạo receipt thứ hai |
| Đóng góp bằng 0 | Ghi nhận `0` cho quỹ tự nguyện | Có bản ghi đóng góp riêng, không tạo nợ bắt buộc |
| Xuất công khai | Bật public mode trong báo cáo quỹ | CCCD và số điện thoại được che trong dữ liệu xuất |

![Thông báo khi tài khoản truy cập sai quyền](../figures/ch09/ch09-09-loi-phan-quyen-403.png){#fig:ch9-loi-phan-quyen-403 width=80%}

Kết thúc demo bằng cách đăng xuất khỏi tài khoản thu quỹ và đóng trình duyệt. Nếu cần chạy lại, khôi phục cơ sở dữ liệu demo theo hướng dẫn cài đặt, không tự ý xóa hoặc nạp lại dữ liệu trên môi trường dùng chung.
