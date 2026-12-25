<!--
Người viết: Phạm Thái Hoà | Rà soát: Nguyễn Xuân Sơn | Hạn: 24/12 18:00 | Đầu vào: Ch6.1–6.6 | Đầu ra: Ch6.7–6.8
Nguồn tái sử dụng trong repo:
  - docs/02_design_and_architecture/architecture.md
  - docs/sprints/sprint-2-3-4/FINAL_UAT_REPORT.md
  - docker-compose.yml
  - Phụ lục A và các phần thiết kế trong Chương 6
Hướng dẫn của template:
  - Vẽ đúng môi trường nhóm đã triển khai. Không ghi mật khẩu, khóa truy cập.
  - Quyết định về công nghệ và kiến trúc phải do nhóm đưa ra. Nêu một điểm thiết kế của AI trái với yêu cầu mà nhóm đã sửa.
Trạng thái: Chờ rà soát
-->

## Thiết kế triển khai

BlueMoon BFMS được chạy cục bộ để phát triển và kiểm thử chấp nhận. Trong đợt kiểm thử cuối, Google Chrome truy cập ứng dụng Spring Boot tại `127.0.0.1:8080`. Ứng dụng kết nối qua JDBC tới PostgreSQL 17.12 chạy trong Docker trên cùng máy. Tại thời điểm báo cáo, nhóm chưa triển khai sản phẩm lên môi trường vận hành chính thức.

Hình \ref{fig:ch6-bieu-do-trien-khai} mô tả các tiến trình và kết nối trong môi trường kiểm thử cuối. Cổng `5432` là cổng PostgreSQL bên trong container. Cổng ánh xạ trên máy chủ có thể cấu hình. Báo cáo kiểm thử ghi nhận cổng của ứng dụng Web, còn cổng ánh xạ cơ sở dữ liệu của lần chạy được để theo cấu hình môi trường.

![Môi trường chạy cục bộ của BlueMoon BFMS](../figures/ch06/trien_khai_localhost.png){#fig:ch6-bieu-do-trien-khai width=78%}

: Thành phần chạy trên máy kiểm thử cục bộ {#tbl:ch6-nut-trien-khai-cuc-bo}

| Nút | Phần mềm, phiên bản | Vai trò | Kết nối và cổng |
|---|---|---|---|
| Trình duyệt | Google Chrome | Hiển thị giao diện, gửi biểu mẫu và tải báo cáo. | HTTP đến `127.0.0.1:8080`. |
| Tiến trình ứng dụng | Java 25, Spring Boot 3.5.16, Tomcat nhúng | Xác thực, xử lý nghiệp vụ và kết xuất trang hoặc tệp. | Nhận HTTP tại cổng `8080`, kết nối PostgreSQL qua JDBC. |
| Container cơ sở dữ liệu | Docker, PostgreSQL 17.12 | Lưu dữ liệu kiểm thử tổng hợp và kiểm tra các ràng buộc dữ liệu. | PostgreSQL nghe ở cổng `5432` trong container. Cổng máy chủ theo cấu hình cục bộ. |

## Đóng góp và sử dụng AI trong chương

Nhóm quyết định kiến trúc, công nghệ và phạm vi chức năng. AI hỗ trợ tạo bản thảo và rà các phương án trình bày. Một ví dụ trong nhật ký của Đức Anh là bản nháp màn hình đăng nhập có thêm chức năng quên mật khẩu và tự tạo tài khoản. Đức Anh đã bỏ hai chức năng này để giữ luồng đăng nhập bằng tài khoản được cấp theo US-SEC-01 và US-SEC-02, rồi kiểm tra lại giao diện. Trường hợp này được ghi tại Phụ lục A với mã AI-002 và commit `45a5e63`.

: Đóng góp và sử dụng AI trong Chương 6 {#tbl:ch6-dong-gop-va-su-dung-ai-trong-chuong-6}

| Sản phẩm | Người thực hiện | Người rà soát | Mức AI | Mã nhật ký | Minh chứng |
|---|---|---|---|---|---|
| Kiến trúc, thiết kế lớp, route và triển khai cục bộ | Hoà | Sơn | 2 | `AI-061`–`AI-072` | Thiết kế kiến trúc, sơ đồ lớp, bảng route và báo cáo Final UAT |
| Thiết kế cơ sở dữ liệu | Sơn | Hoà | 2 | `AI-042`, `AI-045`–`AI-050` | ERD vật lý và đặc tả lược đồ |
| Thiết kế giao diện | Đức Anh | Huy | 2 cho ví dụ đăng nhập | AI-002 | Phụ lục A, commit `45a5e63` |
