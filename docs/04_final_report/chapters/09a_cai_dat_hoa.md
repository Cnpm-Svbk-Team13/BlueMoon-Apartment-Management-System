<!--
Người viết: Phạm Thái Hoà | Rà soát: Nguyễn Hợp Huy (cài thử từ đầu) | Hạn: 23/12 17:00 | Đầu vào: tag v1.0.0 | Đầu ra: Ch9.1–9.3
Nguồn tái sử dụng trong repo:
  - docs/03_operations_and_guides/local-development.md
  - docs/03_operations_and_guides/USER_GUIDE_V1.md
  - database/README.md
  - docs/sprints/sprint-2-3-4/FINAL_TEST_REPORT.md
  - docs/sprints/sprint-2-3-4/FINAL_UAT_REPORT.md
Hướng dẫn của template:
  - Dung lượng gợi ý: 3-4 trang. Người khác phải cài đặt và sử dụng được mà không cần hỏi nhóm.
Trạng thái: Chờ rà soát
-->

# TRIỂN KHAI VÀ HƯỚNG DẪN SỬ DỤNG {#sec:ch9}

Chương này giới thiệu gói bàn giao BlueMoon BFMS và quy trình cài đặt ứng dụng trên localhost. Bản cài mẫu sử dụng PostgreSQL trong Docker và dữ liệu giả lập để người đọc có thể tự chạy thử các chức năng đã bàn giao.

## Gói bàn giao

**Phiên bản** `v1.0.0` · **Commit** `ef62ee9` · **Ngày phát hành** 24/12/2026.

: Thành phần bàn giao {#tbl:ch9-thanh-phan-ban-giao}

| STT | Thành phần | Vị trí | Mô tả |
|---|---|---|---|
| 1 | Mã nguồn | [Kho mã tại tag v1.0.0](https://github.com/Cnpm-Svbk-Team13/BlueMoon-BFMS/tree/v1.0.0) | Ứng dụng Spring Boot, giao diện Thymeleaf và Maven Wrapper. |
| 2 | Bản đóng gói | `target/bluemoon-bfms-1.0.0.jar` | Tệp JAR tạo bằng lệnh đóng gói ở bước 4. |
| 3 | Tập lệnh tạo cơ sở dữ liệu và dữ liệu thử | `database/` | Tạo lược đồ, cấp quyền và nạp dữ liệu giả lập. |
| 4 | Tệp cấu hình mẫu | `docker-compose.yml`, `.env.example` | Cấu hình PostgreSQL và ứng dụng trên localhost. |
| 5 | Tài liệu | [Cài đặt cục bộ](https://github.com/Cnpm-Svbk-Team13/BlueMoon-BFMS/blob/v1.0.0/docs/03_operations_and_guides/local-development.md) và [hướng dẫn sử dụng](https://github.com/Cnpm-Svbk-Team13/BlueMoon-BFMS/blob/v1.0.0/docs/03_operations_and_guides/USER_GUIDE_V1.md) | Cài đặt và thao tác theo vai trò. |

**Chức năng có trong phiên bản** gồm quản lý tài khoản và phân quyền, quản lý căn hộ, chủ hộ và cư dân, cấu hình biểu phí và lập hóa đơn, thu phí tại quầy và in phiếu, quản lý quỹ tự nguyện, xuất báo cáo cư dân, công nợ và quỹ.

**Hạn chế đã biết.** Kiểm thử chấp nhận cuối kỳ theo P39 ghi nhận 18/18 kịch bản đạt và không phát sinh lỗi mới. Phí gửi xe, thu hộ điện nước và Internet, thanh toán QR tự động gạch nợ và cổng tra cứu cư dân thuộc lộ trình v2.0, tương ứng RAW-029 đến RAW-032.

## Yêu cầu môi trường

: Yêu cầu môi trường {#tbl:ch9-yeu-cau-moi-truong}

| Thành phần | Yêu cầu tối thiểu | Môi trường nhóm đã thử | Ghi chú |
|---|---|---|---|
| Hệ điều hành | Hỗ trợ JDK 25 và Docker | Windows 11 | Các lệnh mẫu dùng PowerShell. |
| Phần cứng | Đủ tài nguyên để chạy JDK và một container PostgreSQL | Chưa có số đo CPU, RAM và dung lượng đĩa trong hồ sơ kiểm thử | Nhóm chưa xác định ngưỡng phần cứng tối thiểu. |
| Phần mềm nền | Git, JDK 25, Docker Engine và Docker Compose | JDK 25.0.5, Maven Wrapper 3.9.9 và Docker | Maven Wrapper đi kèm mã nguồn. |
| Cơ sở dữ liệu | PostgreSQL 17 theo cấu hình bàn giao | PostgreSQL 17.12 trong Docker | Dùng dữ liệu mẫu khi cài thử. |
| Mạng, cổng kết nối | Hai cổng TCP cục bộ còn trống. Lần đầu cần mạng để lấy mã, thư viện và ảnh PostgreSQL. | HTTP `8080`, PostgreSQL `5432` theo cấu hình mẫu | Có thể đổi cổng trong `.env`. |
| Phía người dùng | Trình duyệt web có JavaScript | Google Chrome trên kích thước màn hình máy tính và máy tính bảng | Mở trang đăng nhập trên máy chạy ứng dụng. |

## Cài đặt và cấu hình

Quy trình cài mới dùng dữ liệu giả lập. Chạy các lệnh trong thư mục gốc của phiên bản bàn giao.

: Các bước cài đặt {#tbl:ch9-cac-buoc-cai-dat}

| Bước | Thực hiện | Dấu hiệu thành công | Lỗi thường gặp và cách xử lý |
|---|---|---|---|
| 1 | Lấy kho mã tại tag `v1.0.0` và kiểm tra JDK. | Commit hiện là `ef62ee9`. Lệnh `java -version` hiển thị JDK 25. | Nếu terminal dùng JDK khác, kiểm tra `JAVA_HOME` và thứ tự trong `PATH`. |
| 2 | Tạo `.env` từ mẫu, đặt cấu hình cục bộ và chạy Docker Compose. | `docker compose config --quiet` kết thúc thành công. PostgreSQL báo sẵn sàng nhận kết nối. | Nếu Docker Engine chưa chạy, khởi động Docker. Nếu cổng PostgreSQL đã được dùng, sửa cùng cổng ở `POSTGRES_LOCAL_PORT` và `DB_URL`. |
| 3 | Tạo tài khoản ứng dụng, nạp lược đồ, quyền và dữ liệu mẫu theo thứ tự. | Ba lệnh `psql` kết thúc thành công. Kết nối TCP bằng `bluemoon_app` đọc được dữ liệu căn hộ mẫu. | Nếu xác thực thất bại, đối chiếu tên tài khoản và mật khẩu với volume đang dùng. Với volume đã có dữ liệu, áp dụng hướng dẫn nâng cấp của dự án. |
| 4 | Đóng gói bằng Maven Wrapper và khởi chạy tệp JAR. | Xuất hiện tệp JAR trong `target/` và ứng dụng mở trang đăng nhập ở cổng đã cấu hình. | Nếu Hibernate báo lỗi xác thực lược đồ, kiểm tra `DB_URL`, quyền tài khoản và phiên bản lược đồ. Nếu cổng HTTP bị chiếm, đổi `PORT`. |
| 5 | Mở trang đăng nhập bằng trình duyệt và thử tài khoản mẫu theo vai trò. | Trang đăng nhập tải được. Sau khi đăng nhập, giao diện mở khu vực phù hợp với vai trò đã cấp. | Nếu gặp lỗi 403, kiểm tra vai trò của tài khoản và chức năng đang truy cập. Sau năm lần nhập sai liên tiếp, tài khoản bị khóa tạm 15 phút. |

### Lấy mã nguồn và cấu hình cục bộ

~~~powershell
git clone --branch v1.0.0 --single-branch https://github.com/Cnpm-Svbk-Team13/BlueMoon-BFMS.git BlueMoon-BFMS
Set-Location BlueMoon-BFMS
git rev-parse --short HEAD
java -version
Copy-Item .env.example .env
~~~

Nếu đã có `.env`, giữ cấu hình hiện tại và đối chiếu các khóa với tệp mẫu. Trên Linux hoặc macOS, dùng `cd BlueMoon-BFMS` và `cp .env.example .env`.

- Giữ tên tài khoản owner mặc định `bluemoon_owner` và tài khoản ứng dụng `bluemoon_app` cho quy trình cài mới. Tự đặt hai mật khẩu khác nhau tại các khóa `POSTGRES_OWNER_PASSWORD` và `DB_PASSWORD`.
- Kiểm tra `POSTGRES_LOCAL_PORT` và `DB_URL` dùng cùng cổng PostgreSQL. Giữ `server.address` ở `127.0.0.1` và `JPA_DDL_AUTO` ở `validate`.
- Lưu các giá trị riêng trong `.env` cục bộ đã được Git bỏ qua.

### Khởi tạo PostgreSQL và nạp dữ liệu mẫu

Khởi động PostgreSQL rồi kiểm tra trạng thái. Thực hiện tiếp khi `pg_isready` báo nhận kết nối.

~~~powershell
docker compose config --quiet
docker compose up -d
docker compose ps
docker compose exec postgres pg_isready -h 127.0.0.1 -U bluemoon_owner -d bluemoon
~~~

Với cơ sở dữ liệu trống, tạo tài khoản ứng dụng trước khi cấp quyền. Tại lời nhắc của `createuser`, nhập giá trị đã đặt cho `DB_PASSWORD`. Chạy từng lệnh theo thứ tự và chỉ tiếp tục sau khi lệnh trước thành công.

~~~powershell
docker compose exec postgres createuser -U bluemoon_owner --login --pwprompt bluemoon_app
docker compose cp database/schema.sql postgres:/tmp/bluemoon-schema.sql
docker compose cp database/permissions.sql postgres:/tmp/bluemoon-permissions.sql
docker compose cp database/seed_data.sql postgres:/tmp/bluemoon-seed.sql
docker compose exec -T postgres psql -X -U bluemoon_owner -d bluemoon -v ON_ERROR_STOP=1 -f /tmp/bluemoon-schema.sql
docker compose exec -T postgres psql -X -U bluemoon_owner -d bluemoon -v ON_ERROR_STOP=1 -f /tmp/bluemoon-permissions.sql
docker compose exec -T postgres psql -X -U bluemoon_owner -d bluemoon -v ON_ERROR_STOP=1 -f /tmp/bluemoon-seed.sql
~~~

Kiểm tra kết nối qua TCP bằng tài khoản ứng dụng. Nhập mật khẩu ứng dụng tại lời nhắc. Kết quả với dữ liệu mẫu mới có tài khoản `bluemoon_app` và 7 căn hộ.

~~~powershell
docker compose exec postgres psql -X -h 127.0.0.1 -U bluemoon_app -d bluemoon -W -v ON_ERROR_STOP=1 -c "SELECT current_user, count(*) FROM apartments;"
~~~

`schema.sql` dành cho cơ sở dữ liệu trống. Chỉ nạp `seed_data.sql` khi ứng dụng đã dừng và cả 14 bảng chưa có bản ghi. Với cơ sở dữ liệu Sprint 1 đã khởi tạo, dùng quy trình di trú 002 trong [hướng dẫn cơ sở dữ liệu](https://github.com/Cnpm-Svbk-Team13/BlueMoon-BFMS/blob/v1.0.0/database/README.md).

### Đóng gói, khởi chạy và kiểm tra ban đầu

Trên Windows, đóng gói và chạy ứng dụng từ thư mục gốc để ứng dụng đọc được `.env`.

~~~powershell
.\mvnw.cmd --batch-mode --no-transfer-progress -DskipTests package
java -jar target/bluemoon-bfms-1.0.0.jar
~~~

Trên Linux hoặc macOS, dùng `sh ./mvnw --batch-mode --no-transfer-progress -DskipTests package` rồi chạy cùng lệnh `java -jar`.

Mở [trang đăng nhập cục bộ](http://127.0.0.1:8080/login). Nếu đã đổi `PORT`, dùng cổng vừa cấu hình. Sử dụng thông tin tài khoản mẫu trong hướng dẫn chạy cục bộ và kiểm tra giao diện theo vai trò. Khi kết thúc, dừng ứng dụng bằng Ctrl+C, sau đó chạy `docker compose stop postgres` để dừng PostgreSQL và giữ lại volume.

Kiểm tra trên bản sao riêng của tag `v1.0.0` đã nạp được dữ liệu mẫu, tạo được tệp JAR và nhận HTTP 200 tại trang đăng nhập.

### Kết quả cài đặt thử trên máy khác

| Nội dung | Kết quả |
|---|---|
| Kết quả cài đặt | Thành công. |
| Người cài thử độc lập | Nguyễn Hợp Huy, theo phân công của nhóm. |
| Môi trường tham chiếu | Máy hiện tại dùng Windows x64, JDK 25.0.5, Docker 29.10.2 và Docker Compose 5.8.1.  |
| Thời gian hoàn thành |  10–20 phút từ lúc lấy mã đến khi mở được trang đăng nhập, với JDK và Docker đã cài sẵn. Thời gian phụ thuộc vào việc tải ảnh PostgreSQL và thư viện Maven. |
| Vướng mắc dự kiến và cách xử lý | Docker Engine chưa khởi động hoặc trùng cổng cục bộ. Bước 2 hướng dẫn kiểm tra Docker và đồng bộ cổng trong `POSTGRES_LOCAL_PORT` với `DB_URL`. |
