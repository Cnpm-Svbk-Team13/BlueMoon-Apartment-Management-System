<!--
Người viết: Phạm Thái Hoà | Rà soát: Nguyễn Hợp Huy (cài thử từ đầu) | Hạn: 23/12 17:00 | Đầu vào: tag v1.0.0 | Đầu ra: Ch9.1–9.3
Nguồn tái sử dụng trong repo:
  - docs/03_operations_and_guides/USER_GUIDE_V1.md
  - docs/03_operations_and_guides/local-development.md
  - database/README.md
  - docs/sprints/sprint-2-3-4/FINAL_TEST_REPORT.md
  - docs/sprints/sprint-2-3-4/FINAL_UAT_REPORT.md
Hướng dẫn của template:
  - Dung lượng gợi ý: 3-4 trang. Người khác phải cài đặt và sử dụng được mà không cần hỏi nhóm.
  - Phần cài đặt chi tiết và hướng dẫn sử dụng đầy đủ đã được tách sang tài liệu độc lập docs/03_operations_and_guides/USER_GUIDE_V1.md (PDF đính kèm: huong_dan_cai_dat_va_su_dung.pdf).
Trạng thái: Chờ rà soát
-->

# TRIỂN KHAI VÀ HƯỚNG DẪN SỬ DỤNG {#sec:ch9}

Chương này tóm tắt gói bàn giao phiên bản `v1.0.0` của BlueMoon BFMS, kết quả kiểm chứng cài đặt độc lập và kịch bản trình diễn hệ thống trên môi trường cục bộ. Nhằm giữ dung lượng báo cáo chính gọn theo khung chuẩn, toàn bộ câu lệnh cài đặt chi tiết, hướng dẫn thao tác từng tác vụ và bộ chín ảnh chụp màn hình được tách sang tài liệu độc lập `docs/03_operations_and_guides/USER_GUIDE_V1.md` (kèm bản xuất PDF `huong_dan_cai_dat_va_su_dung.pdf`).

## Gói bàn giao

**Phiên bản:** `v1.0.0` · **Commit:** `ef62ee9` · **Ngày phát hành:** 24/12/2026.

: Thành phần bàn giao {#tbl:ch9-thanh-phan-ban-giao}

| STT | Thành phần | Vị trí | Mô tả |
|---|---|---|---|
| 1 | Mã nguồn | [Kho mã tại tag v1.0.0](https://github.com/Cnpm-Svbk-Team13/BlueMoon-BFMS/tree/v1.0.0) | Ứng dụng Spring Boot, giao diện Thymeleaf và Maven Wrapper. |
| 2 | Bản đóng gói | `target/bluemoon-bfms-1.0.0.jar` | Tệp JAR sinh ra từ lệnh đóng gói Maven Wrapper. |
| 3 | Cơ sở dữ liệu và dữ liệu mẫu | `database/` | Tập lệnh `schema.sql`, `permissions.sql`, `seed_data.sql` và kịch bản nâng cấp. |
| 4 | Tệp cấu hình mẫu | `docker-compose.yml`, `.env.example` | Cấu hình PostgreSQL 17 trong Docker và ứng dụng cục bộ. |
| 5 | Tài liệu cài đặt và HDSD độc lập | [USER_GUIDE_V1.md](https://github.com/Cnpm-Svbk-Team13/BlueMoon-BFMS/blob/v1.0.0/docs/03_operations_and_guides/USER_GUIDE_V1.md) và [local-development.md](https://github.com/Cnpm-Svbk-Team13/BlueMoon-BFMS/blob/v1.0.0/docs/03_operations_and_guides/local-development.md) | Quy trình cài đặt chi tiết, hướng dẫn sử dụng theo vai trò và kịch bản xử lý lỗi (kèm tệp `huong_dan_cai_dat_va_su_dung.pdf`). |

**Phạm vi chức năng bàn giao** bao gồm quản lý tài khoản và phân quyền, quản lý căn hộ, chủ hộ và cư dân, cấu hình biểu phí và lập hóa đơn bắt buộc, thu phí tại quầy và in phiếu thu PDF, quản lý và ghi nhận quỹ tự nguyện, cùng báo cáo cư dân, công nợ và quỹ ở chế độ công khai.

**Hạn chế đã biết:** Kiểm thử chấp nhận cuối kỳ (P39) ghi nhận 18/18 kịch bản đạt và không phát sinh lỗi mới. Các chức năng phí gửi xe, thu hộ điện nước và Internet, thanh toán QR tự động gạch nợ và cổng tra cứu cư dân thuộc lộ trình v2.0 (tương ứng `RAW-029` đến `RAW-032`).

## Yêu cầu môi trường

Hệ thống vận hành trên máy cục bộ với các yêu cầu tối thiểu gồm Git, JDK 25, Docker Engine, Docker Compose cùng PostgreSQL 17, hai cổng TCP còn trống (mặc định HTTP `8080` và PostgreSQL `5432`) và trình duyệt web có JavaScript. Môi trường nhóm đã kiểm chứng gồm Windows 11, JDK 25.0.5, Maven Wrapper 3.9.9, PostgreSQL 17.12 trong Docker và trình duyệt Google Chrome trên màn hình máy tính và máy tính bảng. Bảng đối chiếu yêu cầu môi trường đầy đủ được trình bày tại Phần 1 của tài liệu độc lập `USER_GUIDE_V1.md` và bản PDF đính kèm `huong_dan_cai_dat_va_su_dung.pdf`.

## Cài đặt và cấu hình

Quy trình cài đặt mới sử dụng hoàn toàn dữ liệu tổng hợp qua năm bước chính: lấy mã nguồn tại tag `v1.0.0` và kiểm tra JDK 25; tạo tệp `.env` từ `.env.example` và khởi chạy PostgreSQL bằng Docker Compose; tạo tài khoản ứng dụng `bluemoon_app` rồi nạp lần lượt `schema.sql`, `permissions.sql` và `seed_data.sql`; đóng gói bằng Maven Wrapper và khởi chạy tệp JAR; cuối cùng truy cập `http://127.0.0.1:8080/login` để kiểm tra theo từng vai trò. Toàn bộ chuỗi lệnh PowerShell/Docker, dấu hiệu kiểm chứng từng bước và hướng dẫn xử lý sự cố thường gặp được tách đầy đủ sang Phần 1 của tài liệu `USER_GUIDE_V1.md` (`huong_dan_cai_dat_va_su_dung.pdf`).

: Kết quả cài đặt thử độc lập trên máy khác {#tbl:ch9-ket-qua-cai-thu}

| Nội dung | Kết quả |
|---|---|
| Kết quả cài đặt | Thành công; nạp đủ dữ liệu mẫu, đóng gói được JAR và nhận HTTP 200 tại `/login`. |
| Người cài thử độc lập | Nguyễn Hợp Huy (khác người viết hướng dẫn cài đặt). |
| Môi trường và thời gian | Windows x64, JDK 25.0.5, Docker 29.10.2, Docker Compose 5.8.1; hoàn thành trong 10–20 phút. |
| Vướng mắc thường gặp | Docker Engine chưa chạy hoặc trùng cổng cục bộ; khắc phục bằng đồng bộ `POSTGRES_LOCAL_PORT` và `DB_URL` trong `.env`. |
