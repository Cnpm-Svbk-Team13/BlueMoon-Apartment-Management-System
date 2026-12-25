<!--
Người viết: Phạm Nam Khánh | Rà soát: Nguyễn Xuân Sơn | Hạn: 25/12 11:00 | Đầu vào: C2, tag v1.0.0 | Đầu ra: Phần đầu báo cáo
Nguồn tái sử dụng trong repo:
  - docs/04_final_report/README.md
  - docs/04_final_report/latex/metadata.yaml
  - docs/04_final_report/chapters/11c_phieu_01_son.md .. 11c_phieu_05_huy.md
Hướng dẫn của template:
  - Phiên bản nộp là một tag hoặc commit cố định. Mở thử mọi link bằng tài khoản ngoài nhóm. Tài khoản dùng thử chỉ truy cập dữ liệu giả lập; nếu báo cáo đặt ở nơi công khai, để trống cột mật khẩu và gửi riêng cho giảng viên.
  - Từng thành viên đọc bản báo cáo cuối cùng trước khi ký, không ký thay. Nội dung phụ trách phải khớp với phiếu đóng góp ở mục 11.3.
Trạng thái: Chờ rà soát
-->

# THÔNG TIN SẢN PHẨM NỘP {.unnumbered}

Bảng \ref{tbl:ch0-thong-tin-san-pham-nop} tổng hợp toàn bộ đầu mối truy cập kho mã nguồn, phiên bản đóng băng phát hành chính thức `v1.0.0` và các hồ sơ bàn giao của Nhóm 13.

: Thông tin sản phẩm nộp {#tbl:ch0-thong-tin-san-pham-nop}

| STT | Sản phẩm | Link hoặc vị trí | Ghi chú |
|---|---|---|---|
| 1 | Repository mã nguồn và tài liệu | [https://github.com/Cnpm-Svbk-Team13/BlueMoon-BFMS](https://github.com/Cnpm-Svbk-Team13/BlueMoon-BFMS) | Kho công khai gồm mã nguồn, lược đồ 14 bảng, bộ kiểm thử và toàn bộ tài liệu |
| 2 | Phiên bản nộp | Tag `v1.0.0` (commit `ef62ee9`, ngày 24/12/2026) | Đính kèm gói thực thi `bluemoon-bfms-1.0.0.jar` (78 MB) tại mục Releases |
| 3 | Bản demo | Chạy cục bộ tại `http://127.0.0.1:8080` trên Docker PostgreSQL 17 | Hướng dẫn cài đặt từng bước trình bày tại Chương 9 |
| 4 | Video demo | Trình diễn trực tiếp bốn luồng cốt lõi tại buổi bảo vệ | Bám sát kịch bản trình diễn tại Chương 9 |
| 5 | Slide trình bày | Nộp kèm hồ sơ bảo vệ học phần IT3180 của Nhóm 13 | Phân vai trình bày cho đủ năm thành viên |
| 6 | Checklist sản phẩm | Tệp `20261_IT3180_Nhom_13_Checklist.xlsx` nộp kèm báo cáo PDF | Khớp 100% nội dung Phụ lục F |
| 7 | Bảng quản lý công việc | [https://github.com/Cnpm-Svbk-Team13/BlueMoon-BFMS/issues](https://github.com/Cnpm-Svbk-Team13/BlueMoon-BFMS/issues) | Lưu vết đầy đủ gói việc bốn Sprint và 13 lỗi UAT đã đóng |

Hệ thống sử dụng hoàn toàn dữ liệu tổng hợp giả lập để trình diễn và kiểm thử. Do báo cáo được lưu trên kho công khai, cột mật khẩu dùng thử trong Bảng \ref{tbl:ch0-tai-khoan-dung-thu} được để trống và cung cấp riêng cho giảng viên theo đúng hướng dẫn bảo mật học phần.

: Tài khoản dùng thử dữ liệu giả lập {#tbl:ch0-tai-khoan-dung-thu}

| Vai trò | Tên đăng nhập | Mật khẩu thử | Chức năng nên xem |
|---|---|---|---|
| Quản trị viên BQT (`ROLE_ADMIN`) | `admin` | Cấp riêng cho giảng viên | Toàn bộ phân hệ: quản trị tài khoản, căn hộ, cư dân, biểu phí, lập bảng kê, quỹ tự nguyện và báo cáo công khai |
| Kế toán BQT (`ROLE_ACCOUNTANT`) | `ketoan` | Cấp riêng cho giảng viên | Căn hộ, nhân khẩu, biểu phí, lập hóa đơn tháng, báo cáo quỹ Public Mode, báo cáo nợ phí và chặn HTTP 403 ở trang tài khoản |
| Thủ quỹ BQT (`ROLE_CASHIER`) | `thuquy` | Cấp riêng cho giảng viên | Tự chuyển hướng về quầy gạch nợ `/cashier/payments`, kiểm chứng `@Version`, xuất phiếu thu PDF và ghi nhận quỹ tự nguyện `/cashier/funds` |

# CAM KẾT CỦA NHÓM {.unnumbered}

Chúng tôi, các thành viên nhóm 13, cam kết:

Báo cáo và sản phẩm là kết quả thực hiện project của nhóm. Mã nguồn, tài liệu, hình ảnh và thư viện của người khác đều được ghi rõ nguồn.

Việc sử dụng AI được khai báo đầy đủ, đúng mức độ trong Phụ lục A, các bảng cuối chương và Chương 10.

Số liệu, ảnh chụp và kết quả kiểm thử phản ánh đúng phiên bản nộp. Phần chưa hoàn thành hoặc chưa đạt được ghi rõ.

Mỗi thành viên hiểu và có thể giải thích phần mình phụ trách, kể cả phần có AI hỗ trợ.

Nội dung về đóng góp của từng thành viên ở Chương 11 đã được cả nhóm xem xét. Ý kiến chưa thống nhất, nếu có, được ghi ở mục 11.5.

Báo cáo và repository không chứa dữ liệu cá nhân của người thật, mật khẩu đang sử dụng hay khóa truy cập.

Tình trạng sử dụng AI trong dự án: $\boxtimes$ Có sử dụng \quad $\square$ Không sử dụng

: Xác nhận cam kết của các thành viên Nhóm 13 {#tbl:ch0-xac-nhan-cam-ket}

| STT | Họ và tên | MSSV | Phần phụ trách chính | Ký xác nhận | Ngày ký |
|---|---|---|---|---|---|
| 1 | Nguyễn Xuân Sơn | 202416345 | Nhóm trưởng, thiết kế CSDL 14 bảng, Backend Căn hộ, Cư dân, Báo cáo quỹ và công nợ, nghiệm thu nội bộ `PM-03` |  | 25/12/2026 |
| 2 | Phạm Nam Khánh | 202416240 | Điều phối Sprint, phân tích nghiệp vụ, truy vết C1/C3, thiết kế và thực thi bốn đợt UAT, quản trị phát hành SemVer |  | 25/12/2026 |
| 3 | Phạm Thái Hoà | 202416205 | Dẫn dắt kỹ thuật, bảo mật RBAC, Backend Tài khoản, Biểu phí, Hóa đơn, Gạch nợ, Quỹ tự nguyện và Phụ lục D, F |  | 25/12/2026 |
| 4 | Nghiêm Đức Anh | 202400027 | Thiết kế và phát triển toàn bộ giao diện Thymeleaf bốn Sprint, xử lý responsive, tài liệu hướng dẫn và biên tập PDF |  | 25/12/2026 |
| 5 | Nguyễn Hợp Huy | 202416233 | Chuyên trách QA, hạ tầng kiểm thử H2 và PostgreSQL, 539 ca kiểm thử tự động, JaCoCo 93.10% và tổng hợp Chương 8, 10 |  | 25/12/2026 |
