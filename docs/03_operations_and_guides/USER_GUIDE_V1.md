<!--
Tài liệu độc lập: Hướng dẫn cài đặt và sử dụng hệ thống BlueMoon BFMS v1.0.0
Tách từ Chương 9 Báo cáo cuối kỳ IT3180 (Nhóm 13) để tối ưu dung lượng báo cáo chính và phục vụ cài đặt, vận hành độc lập.
Đồng biên soạn: Phạm Thái Hoà (Cài đặt & môi trường), Nghiêm Đức Anh (HDSD & kịch bản demo) | Rà soát: Nguyễn Hợp Huy, Phạm Nam Khánh
-->

# YÊU CẦU MÔI TRƯỜNG VÀ CÀI ĐẶT HỆ THỐNG {#sec:guide-install}

Tài liệu này hướng dẫn chi tiết cách cài đặt, cấu hình cơ sở dữ liệu PostgreSQL, khởi chạy ứng dụng BlueMoon BFMS trên môi trường cục bộ và sử dụng các chức năng theo từng vai trò. Phiên bản áp dụng là `v1.0.0` (commit `ef62ee9`, phát hành ngày 24/12/2026), sử dụng hoàn toàn dữ liệu tổng hợp phục vụ kiểm thử và trình diễn.

## Yêu cầu môi trường

: Yêu cầu môi trường triển khai cục bộ {#tbl:guide-yeu-cau-moi-truong}

| Thành phần | Yêu cầu tối thiểu | Môi trường nhóm đã thử | Ghi chú |
|---|---|---|---|
| Hệ điều hành | Hỗ trợ JDK 25 và Docker | Windows 11 | Các lệnh mẫu trong tài liệu dùng PowerShell. |
| Phần cứng | Đủ tài nguyên để chạy JDK và một container PostgreSQL | Chưa có số đo CPU, RAM và dung lượng đĩa trong hồ sơ kiểm thử | Nhóm chưa xác định ngưỡng phần cứng tối thiểu. |
| Phần mềm nền | Git, JDK 25, Docker Engine và Docker Compose | JDK 25.0.5, Maven Wrapper 3.9.9 và Docker | Maven Wrapper đi kèm mã nguồn. |
| Cơ sở dữ liệu | PostgreSQL 17 theo cấu hình bàn giao | PostgreSQL 17.12 trong Docker | Dùng dữ liệu mẫu khi cài thử. |
| Mạng, cổng kết nối | Hai cổng TCP cục bộ còn trống. Lần đầu cần mạng để lấy mã, thư viện và ảnh PostgreSQL. | HTTP `8080`, PostgreSQL `5432` theo cấu hình mẫu | Có thể đổi cổng trong `.env`. |
| Phía người dùng | Trình duyệt web có JavaScript | Google Chrome trên kích thước màn hình máy tính và máy tính bảng | Mở trang đăng nhập trên máy chạy ứng dụng. |

## Quy trình cài đặt tổng quan

Quy trình cài mới sử dụng dữ liệu giả lập. Toàn bộ lệnh dưới đây được thực thi tại thư mục gốc của phiên bản bàn giao.

: Các bước cài đặt và xử lý lỗi thường gặp {#tbl:guide-cac-buoc-cai-dat}

| Bước | Thực hiện | Dấu hiệu thành công | Lỗi thường gặp và cách xử lý |
|---|---|---|---|
| 1 | Lấy kho mã tại tag `v1.0.0` và kiểm tra JDK. | Commit hiện là `ef62ee9`. Lệnh `java -version` hiển thị JDK 25. | Nếu terminal dùng JDK khác, kiểm tra `JAVA_HOME` và thứ tự trong `PATH`. |
| 2 | Tạo `.env` từ mẫu, đặt cấu hình cục bộ và chạy Docker Compose. | `docker compose config --quiet` kết thúc thành công. PostgreSQL báo sẵn sàng nhận kết nối. | Nếu Docker Engine chưa chạy, khởi động Docker. Nếu cổng PostgreSQL đã được dùng, sửa cùng cổng ở `POSTGRES_LOCAL_PORT` và `DB_URL`. |
| 3 | Tạo tài khoản ứng dụng, nạp lược đồ, quyền và dữ liệu mẫu theo thứ tự. | Ba lệnh `psql` kết thúc thành công. Kết nối TCP bằng `bluemoon_app` đọc được dữ liệu căn hộ mẫu. | Nếu xác thực thất bại, đối chiếu tên tài khoản và mật khẩu với volume đang dùng. Với volume đã có dữ liệu, áp dụng hướng dẫn nâng cấp của dự án. |
| 4 | Đóng gói bằng Maven Wrapper và khởi chạy tệp JAR. | Xuất hiện tệp JAR trong `target/` và ứng dụng mở trang đăng nhập ở cổng đã cấu hình. | Nếu Hibernate báo lỗi xác thực lược đồ, kiểm tra `DB_URL`, quyền tài khoản và phiên bản lược đồ. Nếu cổng HTTP bị chiếm, đổi `PORT`. |
| 5 | Mở trang đăng nhập bằng trình duyệt và thử tài khoản mẫu theo vai trò. | Trang đăng nhập tải được. Sau khi đăng nhập, giao diện mở khu vực phù hợp với vai trò đã cấp. | Nếu gặp lỗi 403, kiểm tra vai trò của tài khoản và chức năng đang truy cập. Sau năm lần nhập sai liên tiếp, tài khoản bị khóa tạm 15 phút. |

## Lấy mã nguồn và cấu hình cục bộ

```powershell
git clone --branch v1.0.0 --single-branch `
  https://github.com/Cnpm-Svbk-Team13/BlueMoon-BFMS.git BlueMoon-BFMS
Set-Location BlueMoon-BFMS
git rev-parse --short HEAD
java -version
Copy-Item .env.example .env
```

Nếu đã có tệp `.env`, giữ cấu hình hiện tại và đối chiếu các khóa với tệp mẫu `.env.example`. Trên Linux hoặc macOS, thay bằng lệnh `cd BlueMoon-BFMS` và `cp .env.example .env`.

- Giữ tên tài khoản owner mặc định `bluemoon_owner` và tài khoản ứng dụng `bluemoon_app` cho quy trình cài mới. Tự đặt hai mật khẩu khác nhau tại các khóa `POSTGRES_OWNER_PASSWORD` và `DB_PASSWORD`.
- Kiểm tra `POSTGRES_LOCAL_PORT` và `DB_URL` dùng cùng cổng PostgreSQL. Giữ `server.address` ở `127.0.0.1` và `JPA_DDL_AUTO` ở `validate`.
- Lưu các giá trị cấu hình riêng trong tệp `.env` cục bộ đã được Git bỏ qua, không đưa vào kho mã nguồn.

## Khởi tạo PostgreSQL và nạp dữ liệu mẫu

Khởi động container PostgreSQL và kiểm tra trạng thái sẵn sàng. Chỉ thực hiện tiếp khi lệnh `pg_isready` báo nhận kết nối.

```powershell
docker compose config --quiet
docker compose up -d
docker compose ps
docker compose exec postgres pg_isready `
  -h 127.0.0.1 -U bluemoon_owner -d bluemoon
```

Với cơ sở dữ liệu trống, tạo tài khoản ứng dụng trước khi cấp quyền. Tại lời nhắc của `createuser`, nhập giá trị đã đặt cho `DB_PASSWORD`. Chạy từng lệnh theo đúng thứ tự và chỉ tiếp tục sau khi lệnh trước thành công:

```powershell
docker compose exec postgres createuser `
  -U bluemoon_owner --login --pwprompt bluemoon_app

docker compose cp database/schema.sql postgres:/tmp/bluemoon-schema.sql
docker compose cp database/permissions.sql postgres:/tmp/bluemoon-permissions.sql
docker compose cp database/seed_data.sql postgres:/tmp/bluemoon-seed.sql

docker compose exec -T postgres psql -X -U bluemoon_owner -d bluemoon `
  -v ON_ERROR_STOP=1 -f /tmp/bluemoon-schema.sql
docker compose exec -T postgres psql -X -U bluemoon_owner -d bluemoon `
  -v ON_ERROR_STOP=1 -f /tmp/bluemoon-permissions.sql
docker compose exec -T postgres psql -X -U bluemoon_owner -d bluemoon `
  -v ON_ERROR_STOP=1 -f /tmp/bluemoon-seed.sql
```

Kiểm tra kết nối qua TCP bằng tài khoản ứng dụng `bluemoon_app` và nhập mật khẩu ứng dụng tại lời nhắc. Kết quả với bộ dữ liệu mẫu mới phải hiển thị tài khoản `bluemoon_app` và 7 căn hộ:

```powershell
docker compose exec postgres psql -X -h 127.0.0.1 `
  -U bluemoon_app -d bluemoon -W -v ON_ERROR_STOP=1 `
  -c "SELECT current_user, count(*) FROM apartments;"
```

Tệp `schema.sql` chỉ dành cho cơ sở dữ liệu trống. Chỉ nạp `seed_data.sql` khi ứng dụng đã dừng và cả 14 bảng chưa có bản ghi. Với cơ sở dữ liệu Sprint 1 đã khởi tạo trước đó, áp dụng quy trình nâng cấp 002 trong [hướng dẫn cơ sở dữ liệu](https://github.com/Cnpm-Svbk-Team13/BlueMoon-BFMS/blob/v1.0.0/database/README.md).

## Đóng gói, khởi chạy và kiểm tra ban đầu

Trên Windows, đóng gói và chạy ứng dụng từ thư mục gốc để ứng dụng đọc được tệp `.env`:

```powershell
.\mvnw.cmd --batch-mode --no-transfer-progress -DskipTests package
java -jar target/bluemoon-bfms-1.0.0.jar
```

Trên Linux hoặc macOS, thay lệnh đóng gói bằng `sh ./mvnw --batch-mode --no-transfer-progress -DskipTests package`, sau đó chạy cùng lệnh `java -jar`.

Mở trình duyệt tại địa chỉ [http://127.0.0.1:8080/login](http://127.0.0.1:8080/login) (hoặc thay `8080` bằng giá trị `PORT` đã cấu hình). Khi kết thúc phiên làm việc, nhấn Ctrl+C để dừng ứng dụng và chạy `docker compose stop postgres` để dừng container mà vẫn giữ lại dữ liệu trong volume.

## Kết quả cài đặt thử trên máy khác

Kiểm tra cài đặt độc lập trên bản sao riêng của tag `v1.0.0` đã nạp thành công dữ liệu mẫu, đóng gói được tệp JAR và nhận mã phản hồi HTTP 200 tại trang đăng nhập.

: Kết quả cài đặt thử độc lập {#tbl:guide-cai-thu}

| Nội dung | Kết quả |
|---|---|
| Kết quả cài đặt | Thành công. |
| Người cài thử độc lập | Nguyễn Hợp Huy, theo phân công kiểm chứng của nhóm. |
| Môi trường tham chiếu | Windows x64, JDK 25.0.5, Docker 29.10.2 và Docker Compose 5.8.1. |
| Thời gian hoàn thành | 10–20 phút từ lúc lấy mã đến khi mở được trang đăng nhập khi đã cài sẵn JDK và Docker; thời gian phụ thuộc tốc độ tải ảnh PostgreSQL và thư viện Maven. |
| Vướng mắc thường gặp và cách xử lý | Docker Engine chưa khởi động hoặc trùng cổng cục bộ. Kiểm tra trạng thái Docker và đồng bộ cổng giữa `POSTGRES_LOCAL_PORT` với `DB_URL` tại bước 2. |

# HƯỚNG DẪN SỬ DỤNG THEO VAI TRÒ {#sec:guide-usage}

Hệ thống hoạt động cục bộ trong môi trường cài đặt của nhóm. Người sử dụng mở trình duyệt tại `http://127.0.0.1:8080`, sau đó đăng nhập bằng tài khoản tương ứng với vai trò nghiệp vụ. Mọi tên cá nhân, căn hộ, số tiền và thời điểm trong phần này là dữ liệu tổng hợp phục vụ trình diễn, không chứa dữ liệu cư dân thật.

## Chuẩn bị và thông tin tài khoản mẫu

Trước khi thao tác, bảo đảm PostgreSQL và ứng dụng đã được khởi động theo Phần 1 và đã nạp đầy đủ bộ dữ liệu mẫu. Nếu ứng dụng dùng cổng khác, thay `8080` bằng cổng đã cấu hình.

: Thông tin môi trường và tài khoản mẫu cục bộ {#tbl:guide-tai-khoan-mau}

| Nội dung | Giá trị demo |
|---|---|
| Địa chỉ cục bộ | `http://127.0.0.1:8080` |
| Tài khoản quản trị | `admin` |
| Tài khoản kế toán | `ketoan` |
| Tài khoản thu quỹ | `thuquy` |
| Mật khẩu demo | Cấp riêng cho giảng viên (dữ liệu mẫu cục bộ) |
| Căn hộ mẫu | `P.601`, `P.602`, `P.1204` |
| Kỳ hóa đơn mẫu | `11/2026` |
| Biểu phí mẫu | Phí dịch vụ `8,000` VNĐ/m² và phí quản lý `7,500` VNĐ/m² |
| Quỹ mẫu | `FUND-NGHEO-2026` và `FUND-BAOLUT-2026` |

Do kho mã nguồn được đặt ở chế độ công khai, mật khẩu dùng thử của bộ dữ liệu mẫu cục bộ không ghi trực tiếp trong tài liệu mà được cung cấp riêng cho giảng viên. Tài khoản mẫu chỉ áp dụng trên môi trường cục bộ, không sử dụng cho triển khai thực tế. Hệ thống hiện không cung cấp bản trực tuyến.

## Đăng nhập và đổi mật khẩu

1. Mở `http://127.0.0.1:8080/login`.
2. Nhập tên tài khoản và mật khẩu mẫu, sau đó chọn **Đăng nhập**.
3. Kiểm tra thanh điều hướng hiển thị đúng nhóm chức năng theo vai trò được cấp.
4. Chọn **Đổi mật khẩu** tại khu vực tài khoản nếu cần cập nhật mật khẩu.
5. Nhập mật khẩu mới hai lần và lưu biểu mẫu.

![Màn hình đăng nhập bằng tài khoản quản trị](../04_final_report/figures/ch09/ch09-01-dang-nhap-admin.png){#fig:guide-dang-nhap-admin width=80%}

Nếu nhập sai mật khẩu 5 lần liên tiếp, tài khoản sẽ bị khóa tạm trong 15 phút. Khi gặp thông báo khóa, không thử lại liên tục mà chờ hết thời hạn khóa hoặc liên hệ tài khoản quản trị để kiểm tra trạng thái. Nếu truy cập đường dẫn ngoài phạm vi phân quyền, hệ thống trả về trang lỗi 403 và không thực hiện thay đổi dữ liệu.

## Quản lý căn hộ và cư dân

Tài khoản `admin` hoặc `ketoan` mở mục **Quản lý căn hộ** tại `/admin/apartments` để xem danh sách, thêm mới hoặc cập nhật thông tin căn hộ. Diện tích nhập vào là diện tích thông thủy lớn hơn 0. Không xóa hoặc thay đổi tùy tiện dữ liệu mẫu trong lúc trình diễn nếu chưa sao lưu cơ sở dữ liệu.

Để quản lý cư dân, mở `/admin/residents` và thực hiện theo trình tự:

1. Dùng bộ lọc theo căn hộ, tầng, trạng thái cư trú hoặc từ khóa để tìm hồ sơ.
2. Chọn **Thêm cư dân** khi cần tạo hồ sơ nhân khẩu mới.
3. Nhập số CCCD 12 chữ số, thông tin liên hệ và trạng thái cư trú (Thường trú, Tạm trú hoặc Tạm vắng).
4. Nếu chọn Tạm trú hoặc Tạm vắng, nhập đầy đủ ngày bắt đầu và ngày kết thúc hợp lệ.
5. Lưu biểu mẫu và kiểm tra thông báo phản hồi.
6. Dùng chức năng xuất Excel hoặc PDF khi cần lập danh sách báo cáo hành chính.

Nếu hệ thống cảnh báo trùng số CCCD toàn cục hoặc sai khoảng ngày, điều chỉnh lại dữ liệu trên biểu mẫu rồi lưu lại.

## Cấu hình khoản thu và lập hóa đơn

Tài khoản `admin` hoặc `ketoan` mở `/admin/fees` để xem danh mục biểu phí. Chọn **Thêm khoản thu** để tạo mới hoặc chọn một dòng hiện có để cập nhật. Đơn giá phải nằm trong khung quy định của loại phí và mã khoản thu không được trùng lặp.

![Danh sách khoản thu mẫu](../04_final_report/figures/ch09/ch09-02-quan-ly-khoan-thu.png){#fig:guide-quan-ly-khoan-thu width=80%}

Để lập bảng kê hóa đơn bắt buộc hàng tháng:

1. Mở `/admin/invoices`.
2. Chọn tháng và năm cần lập bảng kê.
3. Chọn **Lập bảng kê**.
4. Kiểm tra tổng số tiền được tính tự động theo diện tích thông thủy và các đơn giá đang áp dụng.
5. Nếu kỳ đó đã phát sinh hóa đơn, hệ thống tự động bỏ qua căn hộ đã có hóa đơn để tránh trùng lặp.

Hóa đơn sau khi tạo sẽ lưu cứng đơn giá tại thời điểm lập kỳ. Việc điều chỉnh biểu phí cho kỳ sau không làm thay đổi số tiền của các hóa đơn đã phát hành trước đó.

![Màn hình lập hóa đơn theo kỳ](../04_final_report/figures/ch09/ch09-03-lap-hoa-don.png){#fig:guide-lap-hoa-don width=80%}

## Thu phí tại quầy và tải phiếu thu

Tài khoản `thuquy` mở `/cashier/payments` để thực hiện thu phí và gạch nợ tại quầy:

1. Nhập mã căn hộ hoặc bộ lọc để tìm hộ gia đình cần thanh toán.
2. Chọn hóa đơn ở trạng thái chưa thanh toán, ví dụ hóa đơn kỳ `11/2026` của `P.602`.
3. Kiểm tra tổng tiền phải thu và nhập họ tên người nộp.
4. Chọn phương thức **Tiền mặt** hoặc **Chuyển khoản**.
5. Chọn **Ghi nhận thanh toán**.
6. Kiểm tra trạng thái hóa đơn chuyển sang đã thanh toán.
7. Chọn tải phiếu thu PDF từ mã biên lai vừa sinh ra.

![Màn hình thu phí căn hộ P.602](../04_final_report/figures/ch09/ch09-04-thu-phi-p602.png){#fig:guide-thu-phi-p602 width=80%}

![Phiếu thu PDF sau khi thanh toán](../04_final_report/figures/ch09/ch09-05-phieu-thu-pdf.png){#fig:guide-phieu-thu-pdf width=80%}

Trong tình huống hai cửa sổ trình duyệt cùng bấm gạch nợ một hóa đơn tại một thời điểm, cơ chế khóa lạc quan chỉ cho phép giao dịch đầu tiên thành công. Giao dịch đến sau bị từ chối do phiên bản hóa đơn đã thay đổi; thu quỹ cần tải lại danh sách để cập nhật trạng thái mới nhất thay vì gửi lại biểu mẫu cũ.

## Ghi nhận đóng góp quỹ tự nguyện

Tài khoản `thuquy` mở `/cashier/funds` để ghi nhận ủng hộ của cư dân, còn tài khoản `admin` hoặc `ketoan` mở `/admin/funds` để quản lý các đợt vận động. Khi ghi nhận, chọn đợt quỹ, căn hộ, người đóng góp, số tiền và phương thức thanh toán. Số tiền đóng góp được phép bằng 0 theo đúng nguyên tắc tự nguyện.

Sau khi lưu, cần kiểm tra hai bất biến nghiệp vụ quan trọng:

- Khoản đóng góp phát sinh mã phiếu xác nhận riêng thuộc loại quỹ tự nguyện.
- Khoản đóng góp không bao giờ bị gộp vào công nợ hóa đơn phí bắt buộc và không phát sinh phạt chậm nộp.

![Màn hình ghi nhận đóng góp tự nguyện](../04_final_report/figures/ch09/ch09-06-dong-gop-tu-nguyen.png){#fig:guide-dong-gop-tu-nguyen width=80%}

## Xem và xuất báo cáo

Tài khoản `admin` hoặc `ketoan` mở `/admin/reports`. Báo cáo công nợ cho phép lọc theo kỳ, căn hộ và trạng thái thanh toán; báo cáo quỹ cho phép lọc theo đợt vận động, căn hộ và khoảng thời gian.

Quy trình tra cứu và xuất tệp:

1. Chọn loại báo cáo cần lập.
2. Thiết lập các tiêu chí lọc phù hợp.
3. Chọn **Xem báo cáo** để kiểm tra số liệu trực tiếp trên giao diện.
4. Chọn **Xuất Excel** hoặc **Xuất PDF**.
5. Mở tệp tải về để đối chiếu kỳ, căn hộ, tổng số tiền và trạng thái.

![Báo cáo công nợ theo bộ lọc](../04_final_report/figures/ch09/ch09-07-bao-cao-cong-no.png){#fig:guide-bao-cao-cong-no width=80%}

Khi bật chế độ công khai cho báo cáo quỹ tự nguyện nhằm niêm yết tại sảnh chung cư, các trường định danh nhạy cảm (CCCD, số điện thoại) được ẩn hoàn toàn trên màn hình và trong tệp xuất, đồng thời không làm thay đổi dữ liệu quản trị gốc.

![Báo cáo quỹ ở chế độ công khai](../04_final_report/figures/ch09/ch09-08-bao-cao-cong-khai.png){#fig:guide-bao-cao-cong-khai width=80%}

# KỊCH BẢN DEMO VÀ XỬ LÝ TÌNH HUỐNG LỖI {#sec:guide-demo}

## Kịch bản demo luồng chính

Kịch bản trình diễn thực hiện lần lượt bằng tài khoản `admin` cho cấu hình và danh mục, chuyển sang `ketoan` cho lập hóa đơn và báo cáo, rồi dùng `thuquy` cho gạch nợ, xuất phiếu thu và thu quỹ tự nguyện nhằm thể hiện rõ phân tách quyền hạn theo vai trò.

: Kịch bản trình diễn 10 bước luồng chính {#tbl:guide-kich-ban-demo}

| Bước | Vai trò | Thao tác | Kết quả quan sát |
|---:|---|---|---|
| 1 | Admin | Đăng nhập và mở danh sách khoản thu | Hiển thị biểu phí `FEE-SVC` và `FEE-MGT` |
| 2 | Admin | Mở danh sách căn hộ và cư dân | Hiển thị dữ liệu mẫu, không có thông tin thật |
| 3 | Kế toán | Mở hóa đơn, chọn kỳ `11/2026` | Hiển thị hóa đơn của các căn hộ mẫu |
| 4 | Kế toán | Kiểm tra tổng tiền của `P.602` | Tiền được tính theo diện tích và hai đơn giá mẫu |
| 5 | Thu quỹ | Tìm `P.602`, chọn hóa đơn chưa thanh toán | Hiển thị số tiền cần thu và phiên bản hiện tại |
| 6 | Thu quỹ | Chọn Tiền mặt, nhập người nộp và ghi nhận | Hóa đơn chuyển sang đã thanh toán, phiếu thu được tạo |
| 7 | Thu quỹ | Tải phiếu thu PDF | Tệp PDF chứa mã phiếu, căn hộ, kỳ thu và tổng tiền |
| 8 | Thu quỹ | Ghi nhận khoản đóng góp `0` cho `P.602` | Có phiếu quỹ riêng, không phát sinh nợ bắt buộc |
| 9 | Kế toán | Mở báo cáo quỹ và bật chế độ công khai | Thông tin nhạy cảm được ẩn trước khi xuất |
| 10 | Kế toán | Xuất báo cáo công nợ hoặc báo cáo quỹ | Tệp tải xuống khớp với bộ lọc đã chọn |

## Kịch bản kiểm chứng tình huống lỗi và ngoại lệ

Các tình huống sau dùng để kiểm chứng khả năng phòng vệ nghiệp vụ và bảo mật của hệ thống trong buổi trình diễn:

: Kịch bản kiểm chứng 7 tình huống lỗi và ngoại lệ {#tbl:guide-tinh-huong-loi}

| Tình huống | Cách thực hiện | Kết quả mong đợi |
|---|---|---|
| Đăng nhập sai | Nhập sai mật khẩu cho tài khoản mẫu | Hiển thị thông báo lỗi chung, không vào trang quản trị |
| Truy cập sai quyền | Dùng `thuquy` mở trang chỉ dành cho quản trị | Hiển thị trang lỗi 403, không thực hiện thao tác |
| Mã khoản thu trùng | Tạo khoản thu dùng lại mã đã tồn tại | Biểu mẫu báo lỗi và không tạo bản ghi mới |
| Đơn giá không hợp lệ | Nhập đơn giá ngoài khung giới hạn loại phí | Không lưu dữ liệu, hiển thị thông báo lỗi nghiệp vụ |
| Gạch nợ hai lần | Gửi lại biểu mẫu với `expectedVersion` cũ | Yêu cầu sau bị chặn, không tạo phiếu thu thứ hai |
| Đóng góp bằng 0 | Ghi nhận `0` VNĐ cho quỹ tự nguyện | Có bản ghi đóng góp riêng, không tạo nợ bắt buộc |
| Xuất công khai | Bật chế độ công khai trong báo cáo quỹ | Số CCCD và số điện thoại được ẩn khỏi dữ liệu xuất |

![Thông báo khi tài khoản truy cập sai quyền](../04_final_report/figures/ch09/ch09-09-loi-phan-quyen-403.png){#fig:guide-loi-phan-quyen-403 width=80%}

Kết thúc phiên trình diễn bằng cách đăng xuất khỏi tài khoản hiện tại và đóng trình duyệt. Nếu cần chạy lại từ đầu, khôi phục cơ sở dữ liệu mẫu theo Phần 1, không tự ý sửa hoặc xóa trực tiếp trên môi trường đang dùng chung.
