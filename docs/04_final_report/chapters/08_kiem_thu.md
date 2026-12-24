<!--
Người viết: Nguyễn Hợp Huy | Rà soát: Phạm Nam Khánh | Hạn: 24/12 18:00 (8.1–8.3 xong 23/12) | Đầu vào: C3, C4, C2, C6 | Đầu ra: Ch8
Nguồn tái sử dụng trong repo:
  - docs/sprints/sprint-1/kiem_thu_hoc_thuat_cfg_decision_table.md
  - docs/sprints/sprint-1/SPRINT_1_TEST_REPORT.md
  - docs/sprints/sprint-1/UAT_SCENARIOS_SPRINT_1.md
  - docs/sprints/sprint-1/UAT_REPORT_SPRINT_1.md
  - docs/sprints/sprint-2-3-4/UAT_SCENARIOS_SPRINT_2.md
  - docs/sprints/sprint-2-3-4/UAT_REPORT_SPRINT_2.md
  - docs/sprints/sprint-2-3-4/UAT_REPORT_SPRINT_3.md
  - docs/sprints/sprint-2-3-4/FINAL_TEST_REPORT.md (#P38)
  - docs/sprints/sprint-2-3-4/FINAL_UAT_REPORT.md (#P39)
  - docs/04_final_report/chapters/04a_tac_nhan_uc_khanh.md
  - docs/04_final_report/chapters/04b_dac_ta_uc_huy.md
  - docs/04_final_report/chapters/04c_dac_ta_uc_qt_nfr_hoa.md
  - docs/04_final_report/appendices/pl_a_02_khanh.md
  - docs/04_final_report/appendices/pl_b_01_hoa.md
  - src/test/
  - database/tests/
Ghi chú đồng bộ C1, C2, C3, C4, C8:
  - Đã đồng bộ hoàn toàn bộ 16 mã Use Case (UC-01..UC-13, UC-B01..UC-B03) theo C1/C3, bộ 10 quy tắc nghiệp vụ (QT-01..QT-10) và ngưỡng NFR-01..NFR-05 theo C4, mã nhật ký AI của Khánh (AI-021, AI-022, AI-024, AI-027, AI-028, mức 2) theo pl_a_02_khanh.md, mã nhật ký AI của Huy (AI-081..AI-088) theo pl_a_05_huy.md và tổng 567 ca khớp pl_c_test_case_huy.md.
  - Đã hoàn tất đăng ký đầy đủ KB-01..KB-06, 16 dải TC (124 mã), BUG-001..BUG-013 và AI-081..AI-088 vào 00_so_ma_dinh_danh.md.
  - Đã đồng bộ mốc phát hành tag v1.0.0 (commit ef62ee9, ngày 24/12/2026 theo 09a_cai_dat_hoa.md): bộ số liệu 567 ca kiểm thử và JaCoCo 93.10% được thực thi ngày 23/12/2026 trên nền mã ứng dụng hoàn thiện tại commit 5152711 (PR #191), khớp giai đoạn đóng băng mã ứng dụng của bản phát hành v1.0.0 (chưa chạy lại sau thời điểm gắn tag).
Hướng dẫn của template:
  - Dung lượng gợi ý: 7-9 trang. Kết quả mong đợi lấy từ đặc tả, không lấy từ cách phần mềm đang chạy. Ghi lại cả test case không đạt.
Trạng thái: Chờ rà soát
-->

# KIỂM THỬ {#sec:ch8}

Chương này trình bày toàn bộ hoạt động đảm bảo chất lượng cho hệ thống Quản lý Chung cư BlueMoon (BlueMoon BFMS) phiên bản v1.0 xuyên suốt bốn Sprint. Nội dung bao phủ kế hoạch kiểm thử, thiết kế dữ liệu tổng hợp, kỹ thuật sinh ca kiểm thử bám sát đặc tả, đánh giá các yêu cầu phi chức năng, tổng hợp kết quả chạy cuối, nhật ký lỗi cùng danh mục kiểm thử hồi quy. Mọi kết quả mong đợi đều được dẫn trực tiếp từ tài liệu đặc tả yêu cầu và bốn bất biến pháp lý của dự án, đồng thời tách bạch rõ giữa kiểm thử tự động trên môi trường giả lập H2, kiểm thử tích hợp cạnh tranh trên PostgreSQL thật và kiểm thử chấp nhận người dùng (UAT) trên trình duyệt.

## Kế hoạch kiểm thử

Hoạt động kiểm thử được tổ chức song hành với quá trình phát triển tăng trưởng qua bốn Sprint, bảo đảm nguyên tắc độc lập giữa người phát triển chức năng và người thiết kế ca kiểm thử. Kế hoạch chi tiết về phạm vi, phân công, môi trường và tiêu chí kết thúc đo lường được bằng Có hoặc Không được tổng hợp tại Bảng \ref{tbl:ch8-ke-hoach-kiem-thu}.

: Kế hoạch kiểm thử {#tbl:ch8-ke-hoach-kiem-thu}

| Nội dung | Mô tả |
|---|---|
| Phạm vi kiểm thử | Toàn bộ 13 câu chuyện người dùng phiên bản v1.0 (`US-SEC-01`, `US-SEC-02`, `US-001` đến `US-011`), 28 yêu cầu thô trong phạm vi (`RAW-001` đến `RAW-028`), 5 nhóm yêu cầu phi chức năng (`NFR-01` đến `NFR-05`) và 4 bất biến nghiệp vụ pháp lý. Các yêu cầu thuộc lộ trình v2.0 (`RAW-029` đến `RAW-032`) nằm ngoài phạm vi kiểm thử. |
| Mục tiêu kiểm thử | Xác minh hệ thống vận hành đúng đặc tả, đạt độ bao phủ dòng gộp tầng Service và Controller từ 85% trở lên, không phát sinh sai lệch tiền tệ hay lỗ hổng phân quyền, và bảo đảm dữ liệu cá nhân được che ẩn đúng Nghị định 13/2023/NĐ-CP. |
| Chiến lược và mức kiểm thử | Kết hợp bốn tầng: kiểm thử đơn vị tầng Service và Controller bằng JUnit 5 và Mockito; kiểm thử tích hợp web, bảo mật và CSRF bằng MockMvc trên H2; kiểm thử ràng buộc lược đồ, khóa lạc quan `@Version` và cạnh tranh đa luồng trên PostgreSQL thật; kiểm thử UAT thủ công trên Google Chrome kèm đối soát tệp Excel, PDF và cơ sở dữ liệu. |
| Phân công độc lập | Người viết test case không đồng thời là người cài đặt chức năng. Nguyễn Hợp Huy phụ trách thiết kế và viết bộ kiểm thử tự động độc lập cho mã nguồn của Nguyễn Xuân Sơn, Phạm Thái Hoà và Nghiêm Đức Anh; Phạm Nam Khánh thực thi độc lập bốn đợt UAT trên trình duyệt; Nguyễn Xuân Sơn rà soát bằng chứng nghiệm thu nội bộ (`PM-03`). |
| Môi trường và công cụ | Java 25 LTS, Spring Boot 3.5.16, Maven Surefire, JaCoCo, JUnit 5, Mockito, MockMvc, H2 in-memory chế độ tương thích PostgreSQL, PostgreSQL 17.12 trong Docker kết nối qua tài khoản ít quyền `bluemoon_app`, trình duyệt Google Chrome với Chrome DevTools ở độ phân giải 1440x900 và 768x1024. |
| Lịch trình theo chặng | Sprint 1 kiểm thử nền tảng, đăng nhập, căn hộ, chủ hộ và UAT đợt 1 (14/12/2026); Sprint 2 kiểm thử nhân khẩu, cư trú, tệp đính kèm, xuất báo cáo và UAT đợt 2 (17/12/2026); Sprint 3 kiểm thử biểu phí, bảng kê tự động, gạch nợ và UAT đợt 3 (22/12/2026); Sprint 4 kiểm thử quỹ tự nguyện, báo cáo công khai, công nợ, chạy cổng chất lượng và Final UAT v1.0 (23/12/2026). |
| Tiêu chí bắt đầu | Mã nguồn phân hệ biên dịch thành công, lược đồ 14 bảng khớp chế độ xác thực `validate`, tài liệu đặc tả Use Case cùng tiêu chí chấp nhận đã chốt và các nhánh phụ thuộc đã hợp nhất vào nhánh chính. |
| Tiêu chí tạm dừng và tiếp tục | Tạm dừng khi xuất hiện lỗi chặn luồng chính (Blocker) làm ứng dụng không khởi động, lỗi lược đồ cơ sở dữ liệu hoặc lỗi đăng nhập diện rộng; tiếp tục sau khi bản vá hợp nhất và bộ kiểm thử khói đạt 100%. |
| Tiêu chí kết thúc (Có/Không) | (1) Toàn bộ 100% ca kiểm thử tự động trong cổng chất lượng Maven và PostgreSQL thật đạt, không có ca lỗi hay bỏ qua ngoài dự kiến (Có/Không). (2) Độ bao phủ dòng gộp tầng Service và Controller do JaCoCo đo đạt tối thiểu 85% (Có/Không). (3) Toàn bộ 100% kịch bản Final UAT v1.0 đạt và không có vi phạm ở 4 bất biến pháp lý (Có/Không). (4) Số lỗi mức Nghiêm trọng và Cao còn mở bằng 0, toàn bộ lỗi UAT đã ghi nhận được xác minh đóng (Có/Không). (5) Không có rò rỉ mật khẩu, chuỗi kết nối hay CCCD thật trong mã nguồn, nhật ký và tệp xuất công khai (Có/Không). |

## Dữ liệu kiểm thử

Toàn bộ dữ liệu dùng trong kiểm thử tự động và UAT đều là dữ liệu tổng hợp hoàn toàn, tuân thủ Nghị định 13/2023/NĐ-CP và tuyệt đối không sử dụng họ tên, số điện thoại hay số Căn cước công dân (CCCD) của cư dân thật. Các bộ dữ liệu được thiết kế để khôi phục sạch về trạng thái ban đầu sau mỗi lần chạy và phủ đầy đủ trường hợp đặc biệt như trẻ em chưa có CCCD, khoản ủng hộ tự nguyện 0 VNĐ, biên diện tích 0.01 m², tệp đúng ngưỡng 5 MB, ký tự đại diện SQL và chuỗi phòng chống tiêm công thức bảng tính. Danh mục chi tiết được trình bày tại Bảng \ref{tbl:ch8-cac-bo-du-lieu-kiem-thu}.

: Các bộ dữ liệu kiểm thử {#tbl:ch8-cac-bo-du-lieu-kiem-thu}

| Tên bộ dữ liệu | Nội dung | Dùng cho | Cách tạo và khôi phục | Vị trí |
|---|---|---|---|---|
| Dữ liệu mẫu khởi tạo (`seed_data`) | 4 tài khoản mẫu (`admin`, `ketoan`, `thuquy`, `bqt_inactive`), 11 cá nhân mang hậu tố Mẫu, 7 căn hộ đủ 4 loại mặt bằng trên nhiều tầng (`K.101`, `TM.201`, `P.601`, `P.602`, `P.701`, `P.1204`, `PH.3001`), 3 hộ hoạt động, 6 nhân khẩu đủ 3 trạng thái cư trú, 2 biểu phí, 3 hóa đơn kỳ 11/2026 và 2 đợt vận động quỹ. | UAT các Sprint, Final UAT v1.0 và kiểm thử tích hợp PostgreSQL. | Khởi tạo sạch container PostgreSQL 17 bằng bộ kịch bản lược đồ, phân quyền và dữ liệu mẫu; tạo lại container để khôi phục trạng thái gốc. | `database/seed_data.sql` |
| Bộ fixture H2 dùng chung (`H2Fixtures`) | Các hàm dựng đối tượng `Person`, `User`, `Apartment`, `Household`, `Resident`, `FeeType`, `Invoice`, `CampaignFund` với định danh duy nhất, đồng hồ cố định `Clock.fixed` và bí danh khóa giao dịch mô phỏng PostgreSQL. | Kiểm thử tích hợp Spring Boot, MockMvc, phân quyền RBAC, CSRF và rollback giao dịch trên H2. | Khởi tạo động trong từng lớp kiểm thử; tự động khôi phục nhờ `@Transactional` rollback và chế độ `create-drop`. | `src/test/java/com/bluemoon/bfms/fixture/` |
| Dữ liệu biên và dữ liệu đặc biệt | Biên tầng `-1`, `0`, `1`, `30`, `31`; biên diện tích `-75.50`, `0.00`, `0.01` m²; biên đơn giá Thông tư 02/2016 gồm 2,499.99, 2,500.00, 16,500.00, 16,500.01, 6,999.99 và 7,000.00 VNĐ; đóng góp 0.00 VNĐ và số âm; khoảng trắng Unicode; ký tự `%`, `_`; tiền tố công thức `=`, `+`, `-`, `@`; tập 45 dòng cho PDF đa trang; hộ `MOVED_OUT` và mốc quanh hạn khóa 15 phút. | Kiểm thử đơn vị Mockito, đồ thị CFG, Bảng quyết định và xác minh 4 bất biến nghiệp vụ. | Sinh trực tiếp trong bộ nhớ ở từng phương thức kiểm thử tham số hóa; không để lại trạng thái tồn dư. | `src/test/java/com/bluemoon/bfms/service/` |
| Bộ tệp đính kèm thử nghiệm | Tệp ảnh PNG/JPEG/WEBP và PDF hợp lệ, tệp PDF đúng biên 5,242,880 byte (5 MB), tệp vượt ngưỡng 5.3 MB, tệp văn bản `.txt`, tệp giả mạo chữ ký nhị phân (văn bản đổi đuôi `.jpg`, HTML đổi đuôi `.pdf`) và tên tệp chứa ký tự vượt đường dẫn. | Kiểm thử tải lên, xem trước, tải xuống, kiểm tra chữ ký nhị phân và chống truy cập chéo IDOR (`US-002`). | Sinh tự động trong thư mục tạm `@TempDir` của JUnit 5 và tự xóa sau mỗi ca; bản UAT lưu ở thư mục tạm ngoài kho mã và dọn sau phiên. | `src/test/java/com/bluemoon/bfms/service/ResidentDocumentServiceTest.java` |
| Dữ liệu cạnh tranh PostgreSQL cô lập | Bản ghi căn hộ, hộ gia đình, hóa đơn chưa nộp, phiếu thu bắt buộc và phiếu ủng hộ tự nguyện tạo riêng theo mã phiên trong cơ sở dữ liệu PostgreSQL cô lập (`bluemoon_app`) và hai container Testcontainers (`PLAIN`, `SEEDED`). | Kiểm thử đua đa luồng (`CountDownLatch`, `CyclicBarrier`), khóa `@Version`, ràng buộc XOR và quyền chỉ thêm mới. | Tạo bản ghi cô lập theo mã phiên kiểm thử và dọn sau khi hoàn tất; container Testcontainers tự hủy khi kết thúc. | `src/test/resources/db/`, `*PostgresTest.java` |

## Thiết kế test case

### Kỹ thuật thiết kế

Nhóm kết hợp năm kỹ thuật thiết kế ca kiểm thử phù hợp với đặc thù nghiệp vụ và mức độ rủi ro của từng phân hệ trong BlueMoon BFMS.

**Đồ thị luồng điều khiển (CFG) và đường cơ sở:** Đối với luồng xác thực đăng nhập `UC-13` tại Bảng \ref{tbl:ch4-uc-xac-thuc-doi-mat-khau}, nhóm dựng đồ thị CFG trực tiếp trên phương thức `authenticate` của dịch vụ xác thực theo `US-SEC-02`, `QT-09`, `QT-10` và `NFR-02`. Đồ thị gồm $N = 20$ nút và $E = 27$ cạnh, cho độ phức tạp tuần hoàn $V(G) = E - N + 2 = 9$ ứng với 8 nút quyết định từ `D1` đến `D8`. Khi tách tiếp các điều kiện ghép ngắn mạch theo bytecode, đồ thị có $N = 22$, $E = 31$ và độ phức tạp bằng 11; loại trừ một tổ hợp bất khả thi về ngữ nghĩa còn đúng 10 đường thực thi độc lập khả thi. Toàn bộ 9 đường cơ sở cùng 9 ca biên quanh hạn khóa 15 phút được cài đặt bằng đồng hồ cố định, không dùng lệnh chờ thời gian, giúp phương thức xác thực đạt 100% độ bao phủ dòng với 35 trên 35 dòng và 100% độ bao phủ nhánh với 20 trên 20 nhánh.

**Bảng quyết định hộp đen:** Nghiệp vụ thêm mới căn hộ ở `UC-01`, `US-001` và `QT-02` được mô hình hóa theo bốn điều kiện đầu vào gồm tính duy nhất của mã căn hộ, số tầng từ 1 đến 30, diện tích thông thủy lớn hơn 0 và loại mặt bằng hợp lệ. Sau khi chuẩn hóa quy tắc loại mặt bằng độc lập với số tầng, bảng quyết định gồm năm quy tắc chính là `R1` đến `R4` và `R6`, được ánh xạ thành 13 ca kiểm thử tham số hóa tại tầng dịch vụ kết hợp kiểm thử ép kiểu giá trị liệt kê tại tầng bộ điều khiển.

**Phân vùng tương đương và phân tích giá trị biên:** Toàn bộ trường số học và ràng buộc pháp lý đều có ca kiểm thử tại các mốc biên. Cụ thể gồm sáu mốc biên đơn giá tại `UC-09` và `QT-01` theo Thông tư 02/2016/TT-BXD là 2,499.99, 2,500.00, 16,500.00, 16,500.01 VNĐ/m²/tháng cho phí dịch vụ và 6,999.99, 7,000.00 VNĐ/m²/tháng cho phí quản lý; biên diện tích 0.00 và 0.01 m² ở `UC-01` và `UC-10`; cùng biên đóng góp tự nguyện âm, 0.00 VNĐ và biên tràn kiểu `DECIMAL(12,2)` ở `UC-12` và `QT-05`. Bộ kiểm thử cũng phủ các biên ngày cư trú ở `UC-03` và `QT-06`, biên dung lượng tệp đính kèm đúng 5,242,880 byte và vượt 5 MB ở `UC-B02`, cùng biên kỳ báo cáo tại các tháng 0, 1, 12, 13 và các năm 2019, 2020, 2100 ở `UC-06`.

**Chuyển trạng thái và tranh chấp đồng thời:** Nhóm kiểm thử các chuyển đổi trạng thái nhạy cảm gồm vòng đời hóa đơn từ Chưa nộp sang Đã nộp kèm tăng `@Version` tại `UC-04` và `QT-03`, vòng đời đợt vận động quỹ giữa Đang mở và Đã đóng tại `UC-11` và `QT-04`, biến động ba trạng thái cư trú tại `UC-03` và vòng đời hồ sơ chủ hộ tại `UC-02`. Các kịch bản đua đa luồng được tạo lập chủ động bằng `CountDownLatch` và `CyclicBarrier` trên PostgreSQL thật để kiểm chứng khóa ghi và khóa lạc quan, bảo đảm hai thu ngân gạch nợ cùng lúc một hóa đơn chỉ sinh đúng một phiếu thu duy nhất.

**Bảo mật, bất biến pháp lý và kiểm soát độc lập khi dùng AI:** Ma trận phân quyền trên bốn vai trò khớp Bảng \ref{tbl:ch4-ma-tran-phan-quyen} được kiểm tra xuyên suốt `UC-07`, `UC-08`, `UC-04`, `UC-05` và `UC-12`, kết hợp chặn thiếu CSRF, chống truy cập chéo tệp đính kèm theo mã định danh (IDOR) tại `UC-B02`, chống tiêm công thức khi xuất Excel và xác minh Chế độ công khai sảnh theo `QT-08` không rò rỉ dữ liệu cá nhân trên HTML, Excel và PDF đa trang. Ở các bước có AI hỗ trợ rà soát kịch bản kiểm thử, nhóm chỉ cung cấp đặc tả Use Case và tiêu chí chấp nhận, không cung cấp mã nguồn cài đặt, để tránh thiên lệch theo hành vi hiện có của phần mềm.

### Test case chi tiết

Mục này trình bày chi tiết ca kiểm thử cho sáu Use Case nghiệp vụ trọng tâm trải đều trên cả hai phân hệ chính của hệ thống, gồm quản lý căn hộ `UC-01`, quản lý nhân khẩu và biến động cư trú `UC-03`, cấu hình biểu phí bắt buộc `UC-09`, thu tiền gạch nợ kèm in phiếu thu PDF `UC-04`, ghi nhận đóng góp tự nguyện `UC-12` và tổng hợp báo cáo quỹ tự nguyện công khai `UC-05`. Bộ ca kiểm thử đầy đủ cho các Use Case còn lại cùng bảng tổng hợp theo từng Use Case được trình bày tại Phụ lục \ref{sec:pl-c}. Kết quả mong đợi dưới đây được trích xuất từ đặc tả tại Chương \ref{sec:ch4}, đồng thời ghi nhận đầy đủ cả những ca từng không đạt ở các đợt UAT trước khi khắc phục.

#### Bộ test case cho UC-01: Thêm mới và cập nhật thông tin căn hộ

Bộ ca kiểm thử cho `UC-01` bao phủ luồng chuẩn và toàn bộ tám nhánh ngoại lệ đã đặc tả, được trình bày tại Bảng \ref{tbl:ch8-tc-uc-01} và ánh xạ độ phủ nhánh tại Bảng \ref{tbl:ch8-nhanh-uc-01}.

: Test case của use case UC-01 {#tbl:ch8-tc-uc-01}

| Mã, loại | Căn cứ | Điều kiện ban đầu | Các bước và dữ liệu | Kết quả mong đợi | Kết quả lần chạy cuối |
|---|---|---|---|---|---|
| `TC-01-01`, Hợp lệ | `UC-01` luồng chính, `US-001` AC 1, `QT-02` | Đăng nhập vai trò Quản trị viên BQT hoặc Kế toán BQT; mã căn `P.702` chưa tồn tại. | Mở biểu mẫu thêm căn hộ; nhập mã `p.702`, tầng `7`, diện tích `85.50`, loại Căn hộ ở, ghi chú Căn góc; nhấn Lưu. | Hệ thống chuẩn hóa mã thành `P.702`, lưu trạng thái mặc định Còn trống, ghi nhật ký kiểm toán cùng giao dịch và hiện thông báo thành công. | Đạt (23/12/2026) |
| `TC-01-02`, Biên hợp lệ | `UC-01` bước 3–7, `US-001` AC 1, `QT-02` | Đăng nhập Quản trị viên BQT; mã `PH.101` và `C.701` chưa tồn tại. | Thêm căn `PH.101` tại tầng `1`, diện tích `110.00`, loại Penthouse; thêm căn `C.701` tại tầng `7`, diện tích `0.01`, loại Thương mại. | Cả hai căn hộ lưu thành công, xác nhận loại mặt bằng độc lập số tầng và chấp nhận biên diện tích `0.01` m². | Đạt (23/12/2026) |
| `TC-01-03`, Ngoại lệ | `UC-01` nhánh `1a`, `US-001` | Đã đăng nhập vai trò Quản trị viên BQT. | Truy cập danh mục căn hộ kèm tham số lọc tầng `0` và tầng `31`. | Từ chối yêu cầu lọc với thông báo số tầng hợp lệ phải từ 1 đến 30. | Đạt (23/12/2026) |
| `TC-01-04`, Bảo mật | `UC-01` nhánh `2a`, `NFR-02` | Đăng nhập tài khoản Thủ quỹ (`thuquy`) hoặc tài khoản bị vô hiệu hóa. | Truy cập danh sách căn hộ và gửi yêu cầu thêm căn hộ mới. | Chặn truy cập với mã HTTP 403 trên trang tiếng Việt và không hiển thị biểu mẫu. | Không đạt ở UAT Sprint 1 (`BUG-001`, trang 403 mặc định); Đạt sau bản vá (23/12/2026) |
| `TC-01-05`, Ngoại lệ | `UC-01` nhánh `2b`, `US-001` | Đăng nhập Quản trị viên BQT; mã định danh `99999` không tồn tại. | Mở đường dẫn chỉnh sửa căn hộ có mã định danh `99999`. | Báo lỗi không tìm thấy căn hộ và giữ nguyên dữ liệu hiện có. | Đạt (23/12/2026) |
| `TC-01-06`, Biên lỗi | `UC-01` nhánh `4a`, `US-001` AC 2 | Đang mở biểu mẫu thêm căn hộ với quyền Kế toán BQT. | Gửi lần lượt dữ liệu sai: tầng `0`, tầng `31`, tầng `-1`, thiếu loại mặt bằng hoặc gửi chuỗi loại không thuộc danh mục. | Chặn lưu, giữ dữ liệu đã nhập và báo lỗi từng trường vi phạm bằng tiếng Việt. | Không đạt phần ngôn ngữ ở UAT Sprint 1 (`BUG-003`); Đạt sau Việt hóa (23/12/2026) |
| `TC-01-07`, Biên lỗi | `UC-01` nhánh `4b`, `US-001` AC 2, `QT-02` | Đang mở biểu mẫu thêm căn hộ với quyền Kế toán BQT. | Nhập diện tích `0.00`, `-75.50` và `50.123` (quá 2 chữ số thập phân); nhấn Lưu. | Cảnh báo diện tích thông thủy phải lớn hơn 0 và tối đa 2 chữ số thập phân; không lưu bản ghi. | Đạt (23/12/2026) |
| `TC-01-08`, Ngoại lệ | `UC-01` nhánh `5a`, `US-001` AC 2 | Căn hộ `P.601` đã tồn tại trong cơ sở dữ liệu. | Nhập mã căn `  p.601  ` (có khoảng trắng và chữ thường), tầng `6`, diện tích `85.50`, loại Căn hộ ở; nhấn Lưu. | Hệ thống chuẩn hóa sang `P.601`, phát hiện trùng mã, chặn lưu và giữ nguyên diện tích cũ của `P.601`. | Đạt (23/12/2026) |
| `TC-01-09`, Đồng thời | `UC-01` nhánh `6a`, `NFR-03` | Cơ sở dữ liệu PostgreSQL thật; mã căn kiểm thử chưa tồn tại. | Hai luồng song song đồng bộ qua `CountDownLatch` cùng tạo chung một mã căn hộ. | Ràng buộc duy nhất dưới PostgreSQL (`SQLState 23505`) chặn luồng thứ hai, hoàn tác giao dịch và chỉ giữ đúng 1 căn hộ. | Đạt trên PostgreSQL thật (23/12/2026) |
| `TC-01-10`, Nguyên tử | `UC-01` nhánh `6b`, `NFR-03` | Mô phỏng lỗi ngoại lệ cơ sở dữ liệu khi ghi `audit_logs` sau bước lưu căn hộ. | Gọi tạo căn hộ mới hợp lệ trong điều kiện bước ghi nhật ký kiểm toán phát sinh ngoại lệ. | Toàn bộ giao dịch hoàn tác, bản ghi căn hộ mới không tồn tại trong cơ sở dữ liệu. | Đạt (23/12/2026) |

: Ánh xạ độ phủ nhánh đặc tả của UC-01 {#tbl:ch8-nhanh-uc-01}

| Nhánh trong đặc tả | Test case |
|---|---|
| Luồng chính (Bước 1 đến Bước 7) | `TC-01-01`, `TC-01-02` |
| Nhánh `1a` (Lọc tầng ngoài khoảng 1–30) | `TC-01-03` |
| Nhánh `2a` (Tài khoản không đủ quyền hoặc bị khóa) | `TC-01-04` |
| Nhánh `2b` (Chỉnh sửa mã định danh căn hộ không tồn tại) | `TC-01-05` |
| Nhánh `4a` (Thiếu trường, tầng ngoài 1–30, loại mặt bằng không hợp lệ) | `TC-01-06` |
| Nhánh `4b` (Diện tích $\le 0$ hoặc sai chữ số thập phân) | `TC-01-07` |
| Nhánh `5a` (Trùng mã căn hộ sau chuẩn hóa) | `TC-01-08` |
| Nhánh `6a` (Đua tạo trùng mã căn đồng thời) | `TC-01-09` |
| Nhánh `6b` (Lỗi cơ sở dữ liệu khi ghi căn hộ hoặc nhật ký) | `TC-01-10` |

#### Bộ test case cho UC-03: Thêm mới nhân khẩu và quản lý biến động cư trú

Bộ ca kiểm thử cho `UC-03` xác minh tuân thủ Luật Cư trú 2020, quét trùng lặp CCCD toàn cục và bảo vệ ràng buộc chủ hộ, được trình bày tại Bảng \ref{tbl:ch8-tc-uc-03} và Bảng \ref{tbl:ch8-nhanh-uc-03}.

: Test case của use case UC-03 {#tbl:ch8-tc-uc-03}

| Mã, loại | Căn cứ | Điều kiện ban đầu | Các bước và dữ liệu | Kết quả mong đợi | Kết quả lần chạy cuối |
|---|---|---|---|---|---|
| `TC-03-01`, Hợp lệ | `UC-03` luồng chính, `US-002` AC 1 | Căn `P.601` đã có hộ hoạt động; đăng nhập Quản trị viên BQT. | Thêm nhân khẩu Nguyễn Minh UAT, CCCD tổng hợp `00000000xxxx`, quan hệ Vợ/Chồng, trạng thái Thường trú; thêm trẻ em Bé An UAT để trống CCCD. | Lưu thành công cả hai hồ sơ, tự tính tuổi và phân nhóm tuổi theo múi giờ Việt Nam, ghi nhật ký kiểm toán cùng giao dịch. | Đạt (23/12/2026) |
| `TC-03-02`, Trạng thái | `UC-03` nhánh `1a`, `US-003` AC 1–3, `QT-06` | Nhân khẩu đã tồn tại tại `P.601` ở trạng thái Thường trú. | Chuyển sang Tạm vắng từ `18/12/2026` đến `18/01/2027`, sau đó chuyển lại về Thường trú qua chức năng đổi trạng thái cư trú. | Cập nhật đúng trạng thái, tự động xóa rỗng ngày bắt đầu và ngày kết thúc khi về Thường trú, ghi sự kiện biến động cư trú. | Không đạt ở UAT Sprint 2 (`BUG-008`, thiếu form đổi trạng thái riêng); Đạt sau vá (23/12/2026) |
| `TC-03-03`, Bảo mật | `UC-03` nhánh `2a`, `NFR-02` | Đăng nhập vai trò Thủ quỹ (`thuquy`), hoặc mở mã nhân khẩu `99999` bằng quyền Quản trị viên. | Thủ quỹ truy cập màn hình quản lý nhân khẩu; Quản trị viên mở sửa mã nhân khẩu không tồn tại. | Chặn Thủ quỹ với mã HTTP 403; báo lỗi không tìm thấy nhân khẩu với mã không tồn tại. | Đạt (23/12/2026) |
| `TC-03-04`, Biên lỗi | `UC-03` nhánh `4a`, `US-002` AC 1, `QT-07` | Đang mở biểu mẫu thêm nhân khẩu. | Nhập CCCD 5 chữ số (`12345`), SĐT 4 chữ số (`0912`), ngày sinh hoặc ngày cấp ở tương lai; nhấn Lưu. | Chặn lưu, giữ dữ liệu đã nhập và hiển thị thông báo lỗi định dạng cụ thể tại từng trường. | Đạt (23/12/2026) |
| `TC-03-05`, Luật Cư trú | `UC-03` nhánh `4b`, `US-003` AC 2, `QT-06` | Đang mở biểu mẫu nhân khẩu và chọn trạng thái Tạm trú hoặc Tạm vắng. | Để trống ngày bắt đầu hoặc ngày kết thúc, sau đó nhập ngày bắt đầu `20/12/2026` lớn hơn ngày kết thúc `10/12/2026`. | Chặn lưu ở cả trình duyệt và máy chủ, yêu cầu khoảng thời gian hợp lệ theo Luật Cư trú 2020. | Đạt (23/12/2026) |
| `TC-03-06`, Ngoại lệ | `UC-03` nhánh `5a`, `US-002` AC 1 | Căn `P.701` chưa có hộ gia đình hoạt động. | Chọn căn hộ `P.701` khi thêm mới nhân khẩu hợp lệ và nhấn Lưu. | Từ chối lưu với cảnh báo cần gán chủ hộ cho căn hộ trước khi thêm nhân khẩu. | Đạt (23/12/2026) |
| `TC-03-07`, Ngoại lệ | `UC-03` nhánh `5b`, `US-002` AC 1 | Nhân khẩu đang cư trú tại `P.601`. | Gửi yêu cầu cập nhật hồ sơ kèm mã căn hộ khác (`P.602`). | Từ chối lưu và thông báo không được đổi căn hộ trực tiếp trên hồ sơ đang cư trú. | Đạt (23/12/2026) |
| `TC-03-08`, Toàn vẹn | `UC-03` nhánh `6a`, `US-002` AC 2, `QT-07` | Cư dân Trần Lan Mẫu tại `P.601` đã đăng ký một số CCCD hợp lệ. | Nhập đúng số CCCD đó để thêm nhân khẩu vào căn hộ `P.602` và vào chính `P.601`. | Chặn lưu và hiển thị cảnh báo trùng lặp CCCD toàn cục kèm mã căn hộ `P.601` đang sử dụng. | Đạt (23/12/2026) |
| `TC-03-09`, Tái sử dụng | `UC-03` nhánh `6b`, `US-002` | Đã có hồ sơ cá nhân trong danh mục dùng chung nhưng chưa cư trú tại hộ nào. | Thêm nhân khẩu vào `P.601` nhập số CCCD khớp hồ sơ cá nhân đó. | Tái sử dụng bản ghi cá nhân có sẵn, cập nhật thông tin và liên kết nhân khẩu vào hộ của `P.601`. | Đạt (23/12/2026) |
| `TC-03-10`, Toàn vẹn | `UC-03` nhánh `6c`, `6d`, `US-002` AC 3 | Hồ sơ Trần Lan Mẫu đang giữ quan hệ Chủ hộ tại `P.601`; một nhân khẩu khác gắn tài khoản hệ thống. | Thử đổi quan hệ Chủ hộ sang Vợ/Chồng, gán Chủ hộ cho nhân khẩu mới, hoặc xóa trống CCCD/SĐT của chủ hộ và email của người có tài khoản. | Chặn mọi thao tác vi phạm, bảo toàn ràng buộc chủ hộ và toàn vẹn liên bảng tài khoản. | Đạt (23/12/2026) |

: Ánh xạ độ phủ nhánh đặc tả của UC-03 {#tbl:ch8-nhanh-uc-03}

| Nhánh trong đặc tả | Test case |
|---|---|
| Luồng chính (Bước 1 đến Bước 8) | `TC-03-01` |
| Nhánh `1a` (Đổi riêng trạng thái cư trú) | `TC-03-02` |
| Nhánh `2a` (Không đủ quyền hoặc nhân khẩu không tồn tại) | `TC-03-03` |
| Nhánh `4a` (Sai định dạng CCCD, SĐT, email hoặc ngày ở tương lai) | `TC-03-04` |
| Nhánh `4b` (Thiếu hoặc ngược khoảng ngày Tạm trú, Tạm vắng) | `TC-03-05` |
| Nhánh `5a` (Căn hộ chưa có hộ đang hoạt động) | `TC-03-06` |
| Nhánh `5b` (Đổi căn hộ trực tiếp khi cập nhật nhân khẩu) | `TC-03-07` |
| Nhánh `6a` (Trùng CCCD toàn cục trong cùng hộ hoặc khác căn) | `TC-03-08` |
| Nhánh `6b` (Tái sử dụng hồ sơ cá nhân chưa cư trú tại hộ nào) | `TC-03-09` |
| Nhánh `6c`, `6d` (Bảo vệ quan hệ Chủ hộ và trường bắt buộc liên bảng) | `TC-03-10` |

#### Bộ test case cho UC-09: Cấu hình biểu phí bắt buộc

Bộ ca kiểm thử cho `UC-09` xác minh việc áp dụng khung đơn giá theo Thông tư 02/2016/TT-BXD (`QT-01`), tính duy nhất của mã biểu phí và kiểm soát phân quyền, được trình bày tại Bảng \ref{tbl:ch8-tc-uc-09} và ánh xạ nhánh tại Bảng \ref{tbl:ch8-nhanh-uc-09}.

: Test case của use case UC-09 {#tbl:ch8-tc-uc-09}

| Mã, loại | Căn cứ | Điều kiện ban đầu | Các bước và dữ liệu | Kết quả mong đợi | Kết quả lần chạy cuối |
|---|---|---|---|---|---|
| `TC-09-01`, Hợp lệ | `UC-09` luồng chính, `US-005` AC 1, `QT-01` | Đăng nhập Quản trị viên BQT hoặc Kế toán BQT; mã `FEE-SVC-UAT` chưa tồn tại. | Tạo biểu phí dịch vụ `fee-svc-uat` đơn giá 2,500.00 VNĐ/m²/tháng, cập nhật lên 16,500.00 VNĐ/m²/tháng; tạo phí quản lý 7,000.00 VNĐ/m²/tháng; bật rồi tắt trạng thái áp dụng. | Chuẩn hóa mã thành `FEE-SVC-UAT`, lưu đơn giá hợp lệ ở các mốc biên, khóa sửa mã biểu phí khi cập nhật và ghi đầy đủ nhật ký kiểm toán. | Đạt (23/12/2026) |
| `TC-09-02`, Bảo mật | `UC-09` nhánh `2a`, `NFR-02` | Đăng nhập tài khoản Thủ quỹ (`thuquy`) hoặc tài khoản bị vô hiệu hóa. | Truy cập danh mục biểu phí bắt buộc và gửi yêu cầu tạo hoặc sửa biểu phí. | Chặn truy cập với mã HTTP 403 trên trang tiếng Việt và không thay đổi dữ liệu biểu phí. | Đạt (23/12/2026) |
| `TC-09-03`, Biên lỗi | `UC-09` nhánh `4a`, `US-005` AC 2, `QT-01` | Đang mở biểu mẫu cấu hình biểu phí dịch vụ bắt buộc. | Nhập lần lượt các đơn giá `2,499.99`, `16,500.01`, `0`, `-1,000` và `5,000.123` (quá 2 chữ số thập phân); nhấn Lưu. | Chặn lưu, thông báo phí dịch vụ phải từ 2,500 đến 16,500 VNĐ/m²/tháng và tối đa 2 chữ số thập phân. | Đạt (23/12/2026) |
| `TC-09-04`, Biên lỗi | `UC-09` nhánh `4b`, `US-005` AC 2, `QT-01` | Đang mở biểu mẫu cấu hình biểu phí quản lý bắt buộc. | Nhập đơn giá `6,999.99` VNĐ/m²/tháng và nhấn Lưu. | Chặn lưu và thông báo phí quản lý tối thiểu là 7,000 VNĐ/m²/tháng. | Đạt (23/12/2026) |
| `TC-09-05`, Ngoại lệ | `UC-09` bước 4–5, `US-005` AC 1, `NFR-03` | Biểu phí `FEE-SVC` đã tồn tại; một phiên khác vừa cập nhật biểu phí trước đó. | Tạo mới trùng mã `fee-svc`, và thử cập nhật biểu phí bằng mã phiên bản (`revision`) cũ. | Chặn lưu do trùng mã biểu phí và từ chối ghi đè dữ liệu từ phiên lỗi thời. | Đạt (23/12/2026) |

: Ánh xạ độ phủ nhánh đặc tả của UC-09 {#tbl:ch8-nhanh-uc-09}

| Nhánh trong đặc tả | Test case |
|---|---|
| Luồng chính (Bước 1 đến Bước 5) | `TC-09-01`, `TC-09-05` |
| Nhánh `2a` (Không có quyền cấu hình biểu phí) | `TC-09-02` |
| Nhánh `4a` (Phí dịch vụ ngoài dải 2,500 đến 16,500 VNĐ/m²/tháng) | `TC-09-03` |
| Nhánh `4b` (Phí quản lý dưới 7,000 VNĐ/m²/tháng) | `TC-09-04` |

#### Bộ test case cho UC-04: Thu tiền, gạch nợ hóa đơn bắt buộc và in phiếu thu PDF

Bộ ca kiểm thử cho `UC-04` tập trung vào tính nguyên tử giao dịch, chống gạch nợ trùng bằng khóa lạc quan `@Version`, tách biệt biên lai theo Nghị định 93/2021/NĐ-CP và kết xuất phiếu thu PDF tiếng Việt, được trình bày tại Bảng \ref{tbl:ch8-tc-uc-04} và Bảng \ref{tbl:ch8-nhanh-uc-04}.

: Test case của use case UC-04 {#tbl:ch8-tc-uc-04}

| Mã, loại | Căn cứ | Điều kiện ban đầu | Các bước và dữ liệu | Kết quả mong đợi | Kết quả lần chạy cuối |
|---|---|---|---|---|---|
| `TC-04-01`, Hợp lệ | `UC-04` luồng chính, `US-007` AC 1–3, `QT-03`, `QT-05` | Đăng nhập Thủ quỹ (`thuquy`); căn `P.602` có hóa đơn kỳ 11/2026 trạng thái Chưa nộp (1,317,500 VNĐ, phiên bản `0`). | Tra cứu `P.602`, chọn hóa đơn 11/2026, nhập người nộp Lê Bình Mẫu, chọn Tiền mặt, xác nhận gạch nợ rồi tải phiếu thu PDF. | Hóa đơn chuyển Đã nộp kèm giờ Việt Nam GMT+7, sinh 1 phiếu thu bắt buộc `REC-INV-2`, tải tệp PDF A4 sắc nét đủ 2 ô chữ ký và định dạng tiền rõ ràng. | Không đạt thẩm mỹ ở UAT Sprint 3 (`BUG-011`, `BUG-013`); Đạt hoàn toàn ở Final UAT (23/12/2026) |
| `TC-04-02`, Biên rỗng | `UC-04` nhánh `1a`, `US-007` AC 1 | Đăng nhập Thủ quỹ tại màn hình quầy thu. | Để trống ô tìm kiếm hoặc nhập mã không tồn tại `P.9999`. | Hiển thị danh sách rỗng và tổng nợ 0 VNĐ, không phát sinh ngoại lệ. | Đạt (23/12/2026) |
| `TC-04-03`, Bảo mật | `UC-04` nhánh `2a`, `NFR-02` | Đăng nhập tài khoản Cư dân hoặc tài khoản Thủ quỹ bị khóa. | Truy cập màn hình quầy thu và gửi yêu cầu gạch nợ. | Từ chối truy cập với mã HTTP 403 và không thay đổi dữ liệu hóa đơn. | Đạt (23/12/2026) |
| `TC-04-04`, Biên lỗi | `UC-04` nhánh `4a`, `US-007` AC 2 | Đăng nhập Thủ quỹ; mở hóa đơn Chưa nộp hợp lệ. | Gửi yêu cầu gạch nợ thiếu tên người nộp, tên dài quá 100 ký tự, thiếu hình thức thanh toán hoặc thiếu `expectedVersion`. | Từ chối yêu cầu với lỗi dữ liệu không hợp lệ, hóa đơn giữ nguyên Chưa nộp. | Đạt (23/12/2026) |
| `TC-04-05`, Ngoại lệ | `UC-04` nhánh `5a`, `US-007` | Đăng nhập Thủ quỹ. | Gửi yêu cầu gạch nợ với mã hóa đơn `99999` không tồn tại. | Hoàn tác giao dịch và trả lỗi không tìm thấy hóa đơn. | Đạt (23/12/2026) |
| `TC-04-06`, Đồng thời | `UC-04` nhánh `5b`, `US-007` AC 2, `QT-03`, `NFR-03` | Hóa đơn chưa nộp ở phiên bản `0` trên PostgreSQL thật. | Hai luồng đua gạch nợ đồng thời qua `CyclicBarrier`, hoặc gửi lại `expectedVersion=0` trên hóa đơn đã Đã nộp với header HTML và JSON. | Đúng 1 luồng thắng và tạo 1 biên lai; luồng thua bị chặn bởi khóa lạc quan `@Version`, trả chuyển hướng flash tiếng Việt (HTML) hoặc HTTP 409 (JSON). | Không đạt phần giao diện HTML ở UAT Sprint 3 (`BUG-012`); Đạt cả PostgreSQL và Final UAT (23/12/2026) |
| `TC-04-07`, Nguyên tử | `UC-04` nhánh `6a`, `QT-03`, `NFR-03` | Mô phỏng lỗi cơ sở dữ liệu ở bước lưu phiếu thu hoặc nhật ký kiểm toán. | Gọi gạch nợ hóa đơn Chưa nộp trong điều kiện bước ghi phiếu thu phát sinh ngoại lệ. | Toàn bộ giao dịch hoàn tác, trạng thái hóa đơn khôi phục về Chưa nộp. | Đạt (23/12/2026) |
| `TC-04-08`, Bất biến XOR | `UC-04` nhánh `8a`, `QT-05`, `NFR-02`, NĐ 93/2021 | Tồn tại phiếu xác nhận quỹ tự nguyện `REC-FUND-3` và mã phiếu không tồn tại. | Gọi tải PDF phiếu thu bắt buộc bằng mã của phiếu quỹ tự nguyện `REC-FUND-3` và mã không tồn tại. | Chặn truy cập chéo loại biên lai với mã HTTP 404, không kết xuất tệp. | Đạt (23/12/2026) |
| `TC-04-09`, Sự cố PDF | `UC-04` nhánh `8b`, `US-007` | Hóa đơn đã gạch nợ và phiếu thu đã lưu thành công; mô phỏng lỗi khi dựng PDF. | Kích hoạt lỗi kỹ thuật trong tầng dựng tệp PDF khi tải biên lai. | Báo lỗi tạo PDF để cho phép tải lại; dữ liệu gạch nợ và phiếu thu trong cơ sở dữ liệu vẫn bảo toàn nguyên vẹn. | Đạt trên mô phỏng Mockito (23/12/2026); nhánh lỗi thiếu phông chữ trong JAR chưa thử thủ công |

: Ánh xạ độ phủ nhánh đặc tả của UC-04 {#tbl:ch8-nhanh-uc-04}

| Nhánh trong đặc tả | Test case |
|---|---|
| Luồng chính (Bước 1 đến Bước 8) | `TC-04-01` |
| Nhánh `1a` (Từ khóa tìm kiếm trống hoặc không khớp) | `TC-04-02` |
| Nhánh `2a` (Tài khoản không đủ quyền quầy thu hoặc bị khóa) | `TC-04-03` |
| Nhánh `4a` (Thiếu hoặc sai định dạng người nộp, hình thức, phiên bản) | `TC-04-04` |
| Nhánh `5a` (Mã hóa đơn không tồn tại) | `TC-04-05` |
| Nhánh `5b` (Xung đột khóa lạc quan `@Version` hoặc hóa đơn đã nộp) | `TC-04-06` |
| Nhánh `6a` (Lỗi ghi phiếu thu hoặc nhật ký khiến giao dịch hoàn tác) | `TC-04-07` |
| Nhánh `8a` (Mã phiếu không tồn tại hoặc gọi chéo phiếu quỹ tự nguyện) | `TC-04-08` |
| Nhánh `8b` (Sự cố kỹ thuật khi kết xuất PDF không làm mất dữ liệu gạch nợ) | `TC-04-09` |

#### Bộ test case cho UC-12: Ghi nhận đóng góp tự nguyện và xuất phiếu xác nhận

Bộ ca kiểm thử cho `UC-12` xác minh trực tiếp bất biến tách biệt quỹ tự nguyện theo Nghị định 93/2021/NĐ-CP (`QT-04`, `QT-05`), gồm khả năng chấp nhận mức 0 VNĐ không nhân diện tích và cấp phiếu xác nhận PDF độc lập, được trình bày tại Bảng \ref{tbl:ch8-tc-uc-12} và Bảng \ref{tbl:ch8-nhanh-uc-12}.

: Test case của use case UC-12 {#tbl:ch8-tc-uc-12}

| Mã, loại | Căn cứ | Điều kiện ban đầu | Các bước và dữ liệu | Kết quả mong đợi | Kết quả lần chạy cuối |
|---|---|---|---|---|---|
| `TC-12-01`, Hợp lệ | `UC-12` luồng chính, `US-009` AC 1–2, `QT-05` | Đăng nhập Thủ quỹ (`thuquy`); đợt vận động Quỹ Khuyến học đang mở; căn `P.1204` tồn tại. | Tra cứu `P.1204`, chọn đợt đang mở, nhập 250,000 VNĐ, người nộp Hoàng Cường Mẫu, hình thức Chuyển khoản, lưu rồi tải phiếu xác nhận PDF. | Lưu đóng góp độc lập khỏi bảng hóa đơn bắt buộc, sinh phiếu `REC-FUND-3` loại `VOLUNTARY_FUND`, tải PDF có tiêu đề xác nhận ủng hộ và 2 ô chữ ký. | Đạt (23/12/2026) |
| `TC-12-02`, Ngoại lệ | `UC-12` nhánh `3a`, `US-009`, `QT-04` | Đợt `FUND-BAOLUT-2026` đang ở trạng thái Đã đóng; mã căn hộ `99999` không tồn tại. | Kiểm tra danh sách đợt tại quầy thu quỹ và gửi yêu cầu ghi nhận đóng góp trực tiếp vào đợt đã đóng hoặc căn hộ không tồn tại. | Đợt đã đóng bị ẩn khỏi danh sách chọn tại quầy; yêu cầu gửi trực tiếp vào đợt đã đóng hoặc căn không tồn tại bị từ chối. | Đạt (23/12/2026) |
| `TC-12-03`, Biên lỗi | `UC-12` nhánh `3b`, `US-009`, `QT-05` | Đang mở màn hình ghi nhận đóng góp cho đợt đang mở. | Nhập số tiền `-50,000` VNĐ, số có 3 chữ số thập phân và số vượt giới hạn `DECIMAL(12,2)`; nhấn Lưu. | Thông báo số tiền đóng góp không hợp lệ hoặc không được âm và chặn lưu. | Đạt (23/12/2026) |
| `TC-12-04`, Bất biến NĐ 93 | `UC-12` nhánh `3c`, `US-009` AC 1, `QT-05` | Căn `P.602` và căn Penthouse 220 m² đang có sẵn; đợt vận động đang mở. | Ghi nhận mức đóng góp `0` VNĐ (`0.00` VNĐ) cho `P.602` bằng Tiền mặt và kiểm tra lại Báo cáo nợ phí bắt buộc `UC-06`. | Chấp nhận giá trị 0 VNĐ không nhân diện tích m², cấp phiếu xác nhận riêng `REC-FUND-4` và tuyệt đối không phát sinh nợ phí hay phạt trên `UC-06`. | Đạt cả H2 và PostgreSQL thật (23/12/2026) |
| `TC-12-05`, Nguyên tử & XOR | `UC-12` bước 4–5, `QT-05`, `NFR-03` | Tồn tại phiếu `REC-INV-2` thuộc phí bắt buộc; mô phỏng lỗi cơ sở dữ liệu khi ghi biên lai quỹ. | Gọi tải PDF quỹ tự nguyện bằng mã `REC-INV-2`, và kích hoạt lỗi lưu biên lai khi ghi nhận đóng góp. | Chặn truy cập chéo loại phiếu với mã HTTP 404; khi lưu biên lai gặp lỗi thì toàn bộ giao dịch ghi nhận đóng góp bị hoàn tác. | Đạt (23/12/2026) |

: Ánh xạ độ phủ nhánh đặc tả của UC-12 {#tbl:ch8-nhanh-uc-12}

| Nhánh trong đặc tả | Test case |
|---|---|
| Luồng chính (Bước 1 đến Bước 5) | `TC-12-01`, `TC-12-05` |
| Nhánh `3a` (Đợt đã đóng hoặc căn hộ không hợp lệ) | `TC-12-02` |
| Nhánh `3b` (Số tiền đóng góp âm hoặc vượt định dạng) | `TC-12-03` |
| Nhánh `3c` (Số tiền đóng góp bằng 0 VNĐ không phát sinh nợ) | `TC-12-04` |

#### Bộ test case cho UC-05: Tổng hợp và xuất báo cáo quỹ tự nguyện công khai

Bộ ca kiểm thử cho `UC-05` tập trung vào Chế độ công khai sảnh theo Nghị định 13/2023/NĐ-CP và nguyên tắc ẩn hộ đóng góp 0 VNĐ theo Nghị định 93/2021/NĐ-CP trên cả ba đầu ra HTML, Excel và PDF, được trình bày tại Bảng \ref{tbl:ch8-tc-uc-05} và Bảng \ref{tbl:ch8-nhanh-uc-05}.

: Test case của use case UC-05 {#tbl:ch8-tc-uc-05}

| Mã, loại | Căn cứ | Điều kiện ban đầu | Các bước và dữ liệu | Kết quả mong đợi | Kết quả lần chạy cuối |
|---|---|---|---|---|---|
| `TC-05-01`, Hợp lệ | `UC-05` luồng chính, `US-010` AC 1–2, `QT-05` | Đăng nhập Quản trị viên BQT hoặc Kế toán BQT; có 4 giao dịch quỹ (gồm hộ `P.601` 200,000 VNĐ, `P.1204` 250,000 VNĐ và 2 lượt 0 VNĐ). | Mở Báo cáo quỹ ở chế độ quản trị (`publicMode=false`), kiểm tra chỉ số tổng hợp rồi xuất Excel và PDF. | Hiển thị tổng 450,000 VNĐ, 2 trên 7 căn tham gia (28.57%), 4 lượt đóng góp, bảng đủ 9 cột quản trị và tải thành công Excel cùng PDF đối soát. | Đạt (23/12/2026) |
| `TC-05-02`, Bảo mật | `UC-05` nhánh `2a`, `NFR-02` | Đăng nhập tài khoản Thủ quỹ (`thuquy`) hoặc tài khoản bị khóa. | Truy cập màn hình Báo cáo quỹ tự nguyện và đường dẫn xuất Excel/PDF. | Từ chối truy cập với mã HTTP 403 trên trang tiếng Việt. | Đạt (23/12/2026) |
| `TC-05-03`, Biên lỗi | `UC-05` nhánh `4a`, `US-010` | Đang mở Báo cáo quỹ tự nguyện. | Nhập ngày bắt đầu `30/11/2026` lớn hơn ngày kết thúc `01/11/2026` và nhấn Lọc. | Chặn truy vấn, hiển thị lỗi ngày bắt đầu không được sau ngày kết thúc và trả bảng rỗng. | Đạt (23/12/2026) |
| `TC-05-04`, Biên lỗi | `UC-05` nhánh `4b`, `US-010` | Đang mở Báo cáo quỹ tự nguyện. | Nhập tầng bắt đầu `15` lớn hơn tầng kết thúc `6`, hoặc tầng ngoài khoảng `1` đến `30`. | Chặn truy vấn và hiển thị thông báo phạm vi tầng không hợp lệ. | Đạt (23/12/2026) |
| `TC-05-05`, Ngoại lệ | `UC-05` nhánh `4c`, `US-010` | Đang mở Báo cáo quỹ tự nguyện. | Gửi mã đợt vận động `99999` không tồn tại. | Chặn truy vấn và thông báo không tìm thấy đợt vận động đã chọn. | Đạt (23/12/2026) |
| `TC-05-06`, Biên rỗng | `UC-05` nhánh `5a`, `US-010` | Bộ lọc không có giao dịch nào khớp hoặc hệ thống chưa có căn hộ. | Lọc theo khoảng tầng không có giao dịch đóng góp và kiểm tra chỉ số tỷ lệ. | Hiển thị tổng tiền 0 VNĐ, tỷ lệ tham gia 0.00% (không lỗi chia cho 0) và thông báo không có dữ liệu phù hợp. | Đạt (23/12/2026) |
| `TC-05-07`, Quyền riêng tư | `UC-05` nhánh `6a`, `US-010` AC 3, `QT-05`, `QT-08` | Có dữ liệu đóng góp gồm CCCD, SĐT, ghi chú nhạy cảm, hộ `MOVED_OUT`, căn trống và giao dịch 0 VNĐ; kiểm tra cả tập 45 dòng đa trang. | Bật Chế độ công khai sảnh (`publicMode=true`), kiểm tra HTML, giải nén tệp Excel và quét toàn bộ trang của tệp PDF. | Ẩn hoàn toàn CCCD, SĐT, hình thức nộp, mã biên lai và dòng 0 VNĐ ngay từ tầng dịch vụ; rút gọn còn 5 cột công khai; PDF có 2 ô chữ ký Tổ dân phố và BQT; phản hồi gắn `Cache-Control: no-store`. | Đạt (23/12/2026) |
| `TC-05-08`, Ngoại lệ xuất | `UC-05` nhánh `7a`, `7b`, `US-010` | Gửi yêu cầu xuất Excel/PDF kèm tham số tầng sai biên (`minFloor=15, maxFloor=6`), và mô phỏng lỗi kết xuất IO/PDF. | Kiểm tra phản hồi xuất tệp khi bộ lọc sai và khi thư viện xuất tệp phát sinh ngoại lệ. | Từ chối tạo tệp khi tham số sai; thông báo lỗi kỹ thuật khi kết xuất thất bại mà không ảnh hưởng dữ liệu gốc. | Đạt (23/12/2026) |

: Ánh xạ độ phủ nhánh đặc tả của UC-05 {#tbl:ch8-nhanh-uc-05}

| Nhánh trong đặc tả | Test case |
|---|---|
| Luồng chính (Bước 1 đến Bước 7) | `TC-05-01` |
| Nhánh `2a` (Không đủ quyền hoặc tài khoản bị khóa) | `TC-05-02` |
| Nhánh `4a` (Ngày bắt đầu lớn hơn ngày kết thúc) | `TC-05-03` |
| Nhánh `4b` (Khoảng tầng ngoài 1–30 hoặc tầng bắt đầu lớn hơn tầng kết thúc) | `TC-05-04` |
| Nhánh `4c` (Mã đợt vận động không tồn tại) | `TC-05-05` |
| Nhánh `5a` (Không có giao dịch khớp hoặc chưa có căn hộ) | `TC-05-06` |
| Nhánh `6a` (Bật Chế độ công khai sảnh che dữ liệu cá nhân và ẩn 0 VNĐ) | `TC-05-07` |
| Nhánh `7a`, `7b` (Tham số xuất tệp sai biên hoặc sự cố kỹ thuật khi kết xuất) | `TC-05-08` |

### Kịch bản kiểm thử

Bên cạnh các ca kiểm thử theo từng Use Case đơn lẻ, nhóm thiết kế sáu kịch bản kiểm thử liên chức năng (`KB-01` đến `KB-06`) phủ trọn bốn luồng nghiệp vụ cốt lõi và bốn bất biến pháp lý của hệ thống. Mỗi kịch bản xác minh dòng chảy dữ liệu xuyên suốt nhiều màn hình, tầng dịch vụ và cơ sở dữ liệu PostgreSQL thật như trình bày tại Bảng \ref{tbl:ch8-kich-ban-kiem-thu-lien-chuc-nang}.

: Kịch bản kiểm thử liên chức năng {#tbl:ch8-kich-ban-kiem-thu-lien-chuc-nang}

| Mã | Mục đích | Use case liên quan | Các bước chính | Kết quả mong đợi | Kết quả |
|---|---|---|---|---|---|
| `KB-01` | Xác minh vòng đời tài khoản, khóa tạm 15 phút và ma trận RBAC 4 vai trò. | `UC-07`, `UC-13` | (1) Quản trị viên tạo tài khoản Kế toán mới và vô hiệu hóa thử. (2) Đăng nhập sai 5 lần liên tiếp trên tài khoản hợp lệ. (3) Đăng nhập lần lượt bằng `thuquy`, `ketoan`, `admin` để kiểm tra điều hướng, sidebar và chặn đường dẫn trái quyền. | Bước 1 chặn đăng nhập tài khoản bị khóa; Bước 2 khóa đúng 15 phút và chỉ hiện lỗi chung; Bước 3 `thuquy` đáp thẳng quầy thu và bị chặn HTTP 403 khi vào các phân hệ quản trị, `ketoan` bị chặn quản lý tài khoản, `admin` truy cập đủ 11 mục. | Đạt (`UAT-V1-01`, `SecurityControllerTest`) |
| `KB-02` | Xác minh chuỗi hồ sơ căn hộ 30 tầng, chủ hộ, nhân khẩu, cư trú và báo cáo hành chính. | `UC-01`, `UC-02`, `UC-03`, `UC-08`, `UC-B01`, `UC-B02`, `UC-B03` | (1) Tạo căn hộ mới ở tầng 1 loại Penthouse. (2) Gán chủ hộ lần đầu rồi thay chủ hộ, kiểm tra bản chụp lịch sử. (3) Thêm nhân khẩu, thử trùng CCCD ở căn khác, chuyển Tạm vắng về Thường trú và đính kèm ảnh/PDF. (4) Lọc đa tiêu chí và xuất Excel/PDF. | Bước 1–2 lưu căn hộ và giữ bất biến lịch sử chủ hộ; Bước 3 chặn trùng CCCD toàn cục, tự xóa ngày khi về Thường trú và lưu tệp tên UUID; Bước 4 xuất đúng 6 cột hành chính tiếng Việt không vỡ dấu. | Đạt (`UAT-V1-02`, `UAT-S2-04..13`) |
| `KB-03` | Xác minh trọn chu trình phí bắt buộc từ cấu hình biểu phí đến in phiếu thu PDF. | `UC-09`, `UC-10`, `UC-04` | (1) Kế toán cấu hình biểu phí dịch vụ và quản lý theo Thông tư 02/2016. (2) Lập bảng kê tháng 12/2026 cho toàn bộ 7 căn và chạy lặp lần 2. (3) Đổi đơn giá phí dịch vụ và kiểm tra hóa đơn đã lập. (4) Thủ quỹ gạch nợ `P.602` và tải phiếu thu PDF. | Bước 2 sinh đúng 7 hóa đơn bằng `BigDecimal` (tổng 11,904,000 VNĐ) và lần 2 bỏ qua 7 hóa đơn trùng; Bước 3 hóa đơn cũ giữ nguyên tiền; Bước 4 gạch nợ hiển thị đúng giờ GMT+7 và xuất PDF đủ 2 ô chữ ký. | Đạt (`UAT-V1-03`, `UAT-S3-02..13`) |
| `KB-04` | Xác minh chống gạch nợ trùng đồng thời bằng `@Version` và tính nguyên tử giao dịch. | `UC-04` | (1) Mở cùng một hóa đơn `UNPAID` phiên bản `0` trên hai phiên song song. (2) Cả hai gửi yêu cầu gạch nợ đồng thời trên PostgreSQL thật. (3) Gửi lại yêu cầu phiên bản cũ bằng header HTML và JSON. (4) Kiểm tra bảng `invoices`, `receipts` và `audit_logs`. | Chỉ 1 phiên thành công tăng phiên bản lên `1` và tạo đúng 1 biên lai `MANDATORY_FEE`; phiên còn lại nhận flash tiếng Việt (HTML) hoặc HTTP 409 (JSON); không tồn tại biên lai trùng. | Đạt (`UAT-V1-04`, `PaymentConcurrencyPostgresTest`) |
| `KB-05` | Xác minh bất biến tách biệt quỹ tự nguyện theo Nghị định 93/2021/NĐ-CP. | `UC-11`, `UC-12`, `UC-06` | (1) Tạo đợt vận động mới, thử đóng rồi mở lại quỹ. (2) Thủ quỹ ghi nhận 250,000 VNĐ cho `P.1204` và 0 VNĐ cho `P.602`, thử số tiền âm. (3) Tải phiếu xác nhận PDF và thử gọi chéo mã phiếu sang quầy phí bắt buộc. (4) Mở Báo cáo nợ phí bắt buộc `UC-06`. | Bước 2 chặn số âm và chấp nhận 0 VNĐ không nhân m²; Bước 3 xuất phiếu xác nhận riêng và chặn gọi chéo HTTP 404; Bước 4 hộ đóng 0 VNĐ hay chưa đóng quỹ tuyệt đối không xuất hiện trong danh sách nợ phí. | Đạt (`UAT-V1-05..09`, `UAT-V1-14`, `VoluntaryFundInvariantTest`) |
| `KB-06` | Xác minh Chế độ công khai sảnh (Nghị định 13/2023) và đối soát toàn vẹn PostgreSQL 17. | `UC-05`, `UC-06` | (1) Mở Báo cáo quỹ ở chế độ quản trị rồi bật Chế độ công khai sảnh. (2) Tải và giải nén Excel, kiểm tra trực quan PDF công khai và PDF công nợ. (3) Chạy lệnh `UPDATE` và `DELETE` trực tiếp bằng `bluemoon_app` trên `receipts` và `audit_logs`. | Bước 1–2 chế độ công khai ẩn sạch CCCD, SĐT, mã phiếu và dòng 0 VNĐ trên HTML, Excel và PDF; Bước 3 PostgreSQL từ chối cả 4 lệnh sửa/xóa (`permission denied`), 0 vi phạm XOR và 0 rò rỉ bí mật trong nhật ký. | Đạt (`UAT-V1-10..13`, `UAT-V1-16`, `UAT-V1-18`) |

## Kiểm thử phi chức năng

Các yêu cầu phi chức năng từ `NFR-01` đến `NFR-05` được đánh giá thông qua số đo trực tiếp từ Chrome DevTools, báo cáo độ bao phủ JaCoCo, bộ kiểm thử cạnh tranh trên PostgreSQL 17.12 và rà soát bảo mật. Các chỉ tiêu phụ thuộc hạ tầng sản phẩm dài hạn chưa có điều kiện thiết lập trong phạm vi học phần được ghi nhận trung thực là Chưa đo, tránh suy diễn số liệu. Chi tiết kết quả được trình bày tại Bảng \ref{tbl:ch8-ket-qua-kiem-thu-phi-chuc-nang}.

: Kết quả kiểm thử phi chức năng {#tbl:ch8-ket-qua-kiem-thu-phi-chuc-nang}

| Mã | Mức cần đạt | Cách đo, điều kiện đo | Kết quả | Kết luận | Minh chứng |
|---|---|---|---|---|---|
| `NFR-01` (Phản hồi & xuất tệp) | Chuyển trang và tra cứu $\le 3$ giây; xuất PDF cư dân hành chính `US-004` dưới 3 giây; kết xuất báo cáo Excel/PDF khác $\le 10$ giây. | Chrome DevTools Performance Trace trên Tomcat cục bộ và PostgreSQL 17.12 Docker (7 căn hộ mẫu, 10 hóa đơn, 4 lượt đóng quỹ). | TTFB 19–89 ms, LCP 130–244 ms, CLS 0.00 trên các trang quỹ và nợ phí (Sprint 1: LCP 493–1,400 ms); PDF hành chính `US-004` đạt 19.5–21.8 ms; các tệp Excel/PDF khác đạt 11.6–774.5 ms. | Đạt trên dữ liệu mẫu | `UAT-S2-13`, `UAT-V1-17`, `FINAL_UAT_REPORT.md` |
| `NFR-01` (Chịu tải đồng thời) | Hỗ trợ $\ge 200$ người dùng đồng thời; lập kỳ thu $\le 30$ giây trên quy mô $\ge 500$ hộ (5 năm dữ liệu). | Chưa dựng môi trường sinh tải JMeter/k6 và tập dữ liệu 5 năm trên máy chủ độc lập. | Chưa đo. | Chưa đo | `FINAL_TEST_REPORT.md` mục 9 |
| `NFR-02` (Bảo mật & pháp lý) | BCrypt, khóa 15 phút sau 5 lần sai, RBAC chặn 403, CSRF, Public Mode ẩn CCCD/SĐT theo NĐ 13/2023, không lộ bí mật trong nhật ký; kết nối CSDL mã hóa TLS. | Kiểm thử MockMvc/Spring Security, `AuthServiceBasisPathTest`, quét DOM/Excel/PDF đa trang và truy vấn `audit_logs` trên PostgreSQL 17. | 100% ca RBAC, CSRF và khóa tài khoản đạt; 0 rò rỉ CCCD/SĐT/mã phiếu trên HTML, Excel và PDF đa trang; 0 dòng lộ bí mật trong `audit_logs`. Kết nối TLS trên hạ tầng triển khai thực tế: Chưa đo (chạy cục bộ localhost). | Đạt tầng ứng dụng và pháp lý; TLS triển khai Chưa đo | `FINAL_TEST_REPORT.md`, `UAT-V1-01`, `UAT-V1-11..12`, `UAT-V1-18` |
| `NFR-03` (Toàn vẹn & chính xác) | 100% tính phí dùng `BigDecimal` và `DECIMAL(12,2)`, rollback nguyên tử, chặn gạch nợ trùng bằng `@Version`, 0 vi phạm XOR, chặn `UPDATE`/`DELETE` trên `receipts` và `audit_logs`. | Kiểm thử đơn vị `BigDecimal`, rollback H2, 8 ca cạnh tranh/toàn vẹn trên PostgreSQL thật và chạy thử 4 lệnh `UPDATE`/`DELETE` bằng `bluemoon_app`. | 8 trên 8 ca PostgreSQL thật đạt; đua 2 luồng gạch nợ tạo đúng 1 biên lai; 0 vi phạm XOR trên bảng `receipts`; cả 4 lệnh sửa/xóa bị từ chối với lỗi không đủ quyền (`SQLState 42501`). | Đạt | `FINAL_TEST_REPORT.md` mục 3, `UAT-V1-18` |
| `NFR-04` (Khả dụng & UI/UX) | Giao diện thuần Việt, cỡ chữ $\ge 12$ pt, tương thích 1440x900 và 768x1024 không lỗi Console JS; ghi nhận nộp phí $\le 3$ lượt bấm; người mới tự thao tác sau $\le 30$ phút hướng dẫn; điểm SUS $\ge 70$. | Kiểm tra trực quan trên Chrome ở 1440x900 và 768x1024 qua 4 đợt UAT, đếm thao tác quầy thu và đo lại sau khi vá lỗi giao diện. | Sprint 1–2 không đạt một phần do tràn ngang ở 768x1024 (`BUG-002`) và sót chuỗi tiếng Anh (`BUG-003`). Sau khi vá tại PR `#156` và `#158`, đo lại ở Sprint 3 và Final UAT đạt 0 tràn ngang, cỡ chữ đạt chuẩn, luồng gạch nợ hoàn tất trong 3 lượt bấm, 0 lỗi Console JS, 100% tiếng Việt. Thời gian hướng dẫn người mới và điểm khảo sát SUS ngoài nhóm: Chưa đo. | Đạt UI/UX và thao tác quầy sau khắc phục; hướng dẫn và điểm SUS Chưa đo | `UAT_REPORT_SPRINT_1..3.md`, `UAT-V1-17` |
| `NFR-05` (Tin cậy & bảo trì) | Kiến trúc Pure Web phân tầng, độ bao phủ dòng Service + Controller $\ge 85\%$, khởi động sạch với `validate`; tính sẵn sàng $\ge 99\%$ giờ hành chính, sao lưu hằng ngày, phục hồi thử $\le 1$ giờ và mất tối đa 24 giờ dữ liệu. | Chạy cổng chất lượng Maven kèm JaCoCo (`-Psprint1-quality`) và khởi chạy ứng dụng trên Java 25 LTS cùng PostgreSQL 17.12. | JaCoCo gộp Service + Controller đạt 93.10% (2,579 trên 2,770 dòng); ứng dụng khởi động trong 2.307 giây, khớp 14 bảng ở chế độ `validate`. Tính sẵn sàng dài hạn, sao lưu hằng ngày và diễn tập phục hồi trên máy chủ vận hành: Chưa đo. | Đạt chất lượng mã và kiến trúc; vận hành dài hạn Chưa đo | `FINAL_TEST_REPORT.md` mục 2, `FINAL_UAT_REPORT.md` mục 1 |

## Kết quả kiểm thử

Bộ 539 ca kiểm thử Maven Surefire cùng 18 kịch bản Final UAT v1.0 được thực thi ngày 23/12/2026 trên nền mã ứng dụng tại commit `5152711`. Trong tổng số 58 tệp nguồn kiểm thử Java của dự án, 44 lớp thực thi trực tiếp trên Surefire; phần còn lại là các lớp nền, bộ dữ liệu mẫu và kiểm thử tích hợp tách riêng. Nền mã `5152711` khớp phiên bản phát hành `v1.0.0` tại commit `ef62ee9` ngày 24/12/2026 do các hợp nhất sau đó chỉ bổ sung mã kiểm thử, báo cáo kiểm chứng và tài liệu bàn giao. Riêng 10 ca `FixtureSmokeIT` thuộc hồ sơ Testcontainers `-Ppostgres-it` được chạy xác minh độc lập ở chặng trước để kiểm tra lược đồ và quyền PostgreSQL, không nằm trong lệnh `-Psprint1-quality` ngày 23/12/2026. Mỗi ca được đếm một lần duy nhất và tổng hợp tại Bảng \ref{tbl:ch8-tong-hop-ket-qua-kiem-thu}.

: Tổng hợp kết quả kiểm thử {#tbl:ch8-tong-hop-ket-qua-kiem-thu}

| Loại kiểm thử | Cách chạy | Tổng số | Đạt | Không đạt | Bị chặn | Chưa chạy |
|---|---|---:|---:|---:|---:|---:|
| Kiểm thử đơn vị Service, Controller và Validation (20 lớp) | Tự động (Maven Surefire, JUnit 5, Mockito) | 314 | 314 | 0 | 0 | 0 |
| Kiểm thử tích hợp Web, MockMvc, Bảo mật và H2 (21 lớp) | Tự động (Maven Surefire, Spring Boot Test + H2) | 217 | 217 | 0 | 0 | 0 |
| Kiểm thử tích hợp và cạnh tranh trên PostgreSQL thật (3 lớp) | Tự động (Maven Surefire kèm `BLUEMOON_PG_TEST_URL`) | 8 | 8 | 0 | 0 | 0 |
| Kiểm thử lược đồ và quyền PostgreSQL trên Testcontainers (1 lớp) | Tự động (Maven Failsafe, hồ sơ `-Ppostgres-it`, xác minh riêng ở chặng trước) | 10 | 10 | 0 | 0 | 0 |
| Kiểm thử chấp nhận người dùng cuối (Final UAT v1.0) | Thủ công (Google Chrome + đối soát Excel, PDF, PostgreSQL 17) | 18 | 18 | 0 | 0 | 0 |
| **Tổng cộng trên bản v1.0** | **Kết hợp tự động và thủ công** | **567** | **567** | **0** | **0** | **0** |

Trong các đợt UAT trung gian trước khi hoàn thiện bản v1.0, kết quả ghi nhận có sự cải thiện liên tục qua từng chặng: UAT Sprint 1 đạt 21 trên 22 kịch bản (1 ca không đạt một phần ở hạng mục phi chức năng), UAT Sprint 2 đạt 14 trên 16 kịch bản (2 ca không đạt do lỗi hiển thị bộ lọc và giao diện máy tính bảng), UAT Sprint 3 đạt 16 trên 16 kịch bản sau khi khắc phục toàn bộ lỗi nền Sprint 1 và 2, và Final UAT v1.0 đạt trọn vẹn 18 trên 18 kịch bản.

Về độ bao phủ mã nguồn, báo cáo JaCoCo từ lần chạy cổng chất lượng cuối đạt tổng gộp 93.10% độ bao phủ dòng với 2,579 trên 2,770 dòng và 76.75% độ bao phủ nhánh với 888 trên 1,157 nhánh trên toàn bộ 44 lớp thuộc hai gói dịch vụ và bộ điều khiển, vượt ngưỡng yêu cầu 85%. Trong đó, gói `com.bluemoon.bfms.service` gồm 32 lớp đạt 95.87% độ bao phủ dòng; các dịch vụ nghiệp vụ trọng yếu như `BillingService`, `PaymentService`, `CampaignFundService` và `FundContributionService` đều đạt 100%. Gói `com.bluemoon.bfms.controller` gồm 12 lớp đạt 84.38% độ bao phủ dòng. Hai giới hạn đã biết ở tầng điều khiển là `FeeTypeController` đạt 8.89% dòng và `BillingController` đạt 58.93% dòng cùng 30.77% nhánh, do nhóm tập trung kiểm thử sâu vào `FeeTypeService` với 98.15% dòng và 100% nhánh cùng `BillingService` với 100% dòng và nhánh, đồng thời bù đắp phần giao diện bằng UAT trên trình duyệt.

Đối chiếu với Bảng \ref{tbl:ch8-ke-hoach-kiem-thu}, cả năm tiêu chí kết thúc đều đạt trạng thái **Có**: toàn bộ 539 ca Surefire và 10 ca Testcontainers đạt 100%, JaCoCo đạt 93.10%, Final UAT đạt 18 trên 18 kịch bản với 0 vi phạm bất biến pháp lý, toàn bộ 13 lỗi UAT đã đóng và không phát hiện rò rỉ dữ liệu cá nhân hay bí mật cấu hình. Nhóm tách bạch rõ mốc thực thi và mốc phát hành: bộ số liệu kiểm thử tự động và Final UAT được chạy ngày 23/12/2026 trên nền mã `5152711` khớp bản `v1.0.0` (commit `ef62ee9`) và chưa chạy lại sau thời điểm gắn tag ngày 24/12/2026. Kết quả nghiệm thu nội bộ và tổng hợp đóng gói phiên bản `v1.0.0` được đối chiếu đồng bộ tại Chương \ref{sec:ch11}.

## Báo cáo lỗi

Trong suốt quá trình thực hiện dự án, bốn đợt UAT đã phát hiện tổng cộng 13 lỗi thực tế gồm 2 lỗi mức Cao và 11 lỗi mức Nhỏ, không phát sinh lỗi mức Nghiêm trọng hay Chặn luồng. Toàn bộ 13 lỗi đều đã được phân tích nguyên nhân gốc, khắc phục qua các Pull Request vá lỗi từ `#P42` đến `#P47b` và xác minh đóng hoàn toàn trong đợt Final UAT ngày 23/12/2026. Danh sách chi tiết được tổng hợp tại Bảng \ref{tbl:ch8-danh-sach-loi}.

: Danh sách lỗi {#tbl:ch8-danh-sach-loi}

| Mã | Mô tả, cách tái hiện | Phát hiện bởi | Mức nghiêm trọng | Nguyên nhân | Cách xử lý | Trạng thái |
|---|---|---|---|---|---|---|
| `BUG-001` (`BUG-01`) | Đăng nhập `thuquy` rồi mở `/admin/users`: máy chủ chặn đúng HTTP 403 nhưng hiển thị trang lỗi mặc định tiếng Anh. | UAT Sprint 1 (`UAT-S1-07`) | Nhỏ | Chưa xây dựng trang giao diện lỗi phân quyền tùy chỉnh cho HTTP 403. | Bổ sung trang lỗi phân quyền tiếng Việt có nút quay lại trang chính (PR `#151`). | Đã đóng |
| `BUG-002` (`BUG-02`) | Mở `/admin/dashboard`, `/admin/apartments` hoặc `/admin/residents` ở độ phân giải 768x1024: thanh bên không thu gọn làm bảng tràn ngang và ẩn nút menu. | UAT Sprint 1 (`UAT-S1-NFR-02`) | Cao | Điểm ngắt giao diện CSS và kịch bản thu gọn đặt tại `max-width: 700px` thay vì bao phủ mốc 768px. | Nâng điểm ngắt responsive lên tối thiểu 768px và hiển thị nút đóng mở thanh bên (PR `#156`). | Đã đóng |
| `BUG-003` (`BUG-03`) | Tạo căn trùng mã `P.601` hoặc mở `/admin/users/99999/edit`: thông báo lỗi hiện tiếng Anh và bảng căn hộ hiện mã `KIOT`, `RESIDENTIAL`. | UAT Sprint 1 (`UAT-S1-09`, `13`) | Cao | Một số ngoại lệ ở tầng dịch vụ trả chuỗi tiếng Anh thô và mẫu giao diện in trực tiếp tên hằng liệt kê. | Việt hóa toàn bộ thông báo flash, lỗi xác thực và ánh xạ nhãn tiếng Việt cho loại căn hộ (PR `#158`). | Đã đóng |
| `BUG-004` (`BUG-04`) | Đăng nhập `thuquy` ở Sprint 1 đáp vào trang khung `/portal`: không có thanh đầu trang nên thiếu nút Đổi mật khẩu và Đăng xuất. | UAT Sprint 1 (`UAT-S1-01`, `06`) | Nhỏ | Trang khung cổng thu ngân chưa kế thừa bố cục chung của hệ thống. | Chuyển luồng đăng nhập Thủ quỹ thẳng vào `/cashier/payments` dùng chung bố cục chuẩn (PR `#181`, `#182`). | Đã đóng |
| `BUG-005` (`BUG-05`) | Kiểm tra mã HTML các biểu mẫu đăng xuất và sửa nhân khẩu: tồn tại 2 thẻ ẩn `_csrf` trùng lặp; ô tìm tài khoản thiếu `id` và `name`. | UAT Sprint 1 (`UAT-S1-NFR-02`) | Nhỏ | Khai báo thủ công thẻ ẩn `_csrf` bên trong biểu mẫu vốn đã dùng `th:action` tự chèn token. | Xóa các thẻ ẩn `_csrf` thừa và bổ sung thuộc tính định danh cho ô tìm kiếm (PR `#156`, `#162`). | Đã đóng |
| `BUG-006` (`BUG-06`) | Đăng nhập `ketoan`: thanh bên vẫn hiện mục Quản lý tài khoản dù bấm vào bị máy chủ chặn HTTP 403. | UAT Sprint 1 (`UAT-S1-07`) | Nhỏ | Mẫu bố cục thanh bên chưa gắn điều kiện ẩn mục theo vai trò `ROLE_ADMIN`. | Gắn biểu thức kiểm tra quyền hiển thị từng mục điều hướng cho từng vai trò (PR `#182`). | Đã đóng |
| `BUG-007` (`BUG-S2-01`) | Tại `/admin/residents`, lọc `minFloor=12` và `maxFloor=6`: giao diện chỉ hiện trạng thái rỗng mà không hiện cảnh báo lỗi. | UAT Sprint 2 (`UAT-S2-03`) | Nhỏ | Bộ điều khiển ghi lỗi toàn cục qua `errors.reject`, nhưng mẫu giao diện chỉ kiểm tra lỗi từng trường mà thiếu `#fields.hasGlobalErrors()`. | Bổ sung khối hiển thị lỗi toàn cục trên giao diện danh sách nhân khẩu (PR `#162`). | Đã đóng |
| `BUG-008` (`BUG-S2-02`) | Đổi trạng thái cư trú của nhân khẩu từ Tạm vắng về Thường trú trên giao diện sửa: bảng `audit_logs` chỉ ghi `UPDATE_RESIDENT`. | UAT Sprint 2 (`UAT-S2-09`) | Nhỏ | Giao diện sửa hồ sơ chưa tách thao tác gọi điểm cuối đổi trạng thái chuyên biệt `CHANGE_RESIDENCE_STATUS`. | Bổ sung biểu mẫu đổi trạng thái cư trú riêng gọi đúng điểm cuối ghi sự kiện chuyển trạng thái (PR `#163`). | Đã đóng |
| `BUG-009` (`BUG-S2-03`) | Mở danh sách nhân khẩu tại `/admin/residents`: bảng chỉ hiện Ngày sinh, chưa hiển thị tuổi và phân nhóm tuổi. | UAT Sprint 2 (`UAT-S2-02`) | Nhỏ | Tầng dịch vụ đã tính sẵn tuổi và nhóm tuổi nhưng giao diện bảng chưa bổ sung cột hiển thị tương ứng. | Thêm cột Độ tuổi hiển thị số tuổi và nhãn nhóm tuổi trên bảng danh sách (PR `#162`). | Đã đóng |
| `BUG-010` (`BUG-S2-04`) | Lọc từ khóa nhân khẩu xuất PDF thiếu dòng tóm tắt từ khóa; tệp 79 byte hiện `0 KB`; gửi tệp 5.3 MB bỏ qua JS trả HTTP 413 thô. | UAT Sprint 2 (`UAT-S2-02`, `11`, `13`) | Nhỏ | Thiếu hiển thị từ khóa trong chuỗi tóm tắt, phép chia nguyên KB làm tròn về 0 và chưa có bộ lọc chuyển hướng trước ngoại lệ kích thước. | Hiển thị đủ bộ lọc hiện tại, định dạng byte cho tệp nhỏ và thêm bộ lọc kiểm soát dung lượng sớm trả flash tiếng Việt (PR `#162`, `#163`). | Đã đóng |
| `BUG-011` (`BUG-S3-01`) | Sau khi Thủ quỹ gạch nợ `P.602`, bảng Đã thanh toán hiện `09:01` (UTC) trong khi phiếu thu PDF in `16:01` (GMT+7). | UAT Sprint 3 (`UAT-S3-11`) | Nhỏ | Mẫu giao diện định dạng trực tiếp giá trị `Instant` theo múi giờ UTC thay vì chuyển đổi sang `Asia/Ho_Chi_Minh`. | Chuyển đổi múi giờ GMT+7 nhất quán trước khi hiển thị thời gian thanh toán trên giao diện (PR `#187`). | Đã đóng |
| `BUG-012` (`BUG-S3-02`) | Gửi lại yêu cầu gạch nợ với `expectedVersion=0` trên hóa đơn đã nộp: máy chủ chặn đúng nhưng trả JSON 409 thô lên trình duyệt. | UAT Sprint 3 (`UAT-S3-12`) | Nhỏ | Bộ điều khiển quầy thu xử lý ngoại lệ khóa lạc quan trả trực tiếp `ResponseEntity` JSON cho mọi loại yêu cầu. | Phân tách theo header `Accept`: chuyển hướng kèm flash tiếng Việt cho trình duyệt HTML và giữ HTTP 409 JSON cho yêu cầu API (PR `#191`). | Đã đóng |
| `BUG-013` (`BUG-S3-03`) | Tải phiếu thu PDF sau khi gạch nợ: số tiền in thô `1317500.00` VNĐ không phân cách hàng nghìn và thiếu 2 ô ký tên. | UAT Sprint 3 (`UAT-S3-13`) | Nhỏ | Dịch vụ dựng PDF in thẳng chuỗi `BigDecimal` và chưa dựng bảng chữ ký cuối trang. | Định dạng phân cách hàng nghìn chuẩn và bổ sung khu vực chữ ký Người nộp tiền và Thủ quỹ (PR `#191`). | Đã đóng |

Phân tích nguyên nhân các lỗi liên quan đến mã giao diện và bộ điều khiển do AI hỗ trợ sinh bản nháp như `BUG-005` lặp thẻ ẩn `_csrf`, `BUG-007` thiếu khối lỗi toàn cục và `BUG-011` hiển thị múi giờ UTC cho thấy bước rà soát mã nguồn và kiểm thử tự động ban đầu chưa phát hiện ra do ba nguyên nhân. Thứ nhất, các ca kiểm thử MockMvc chỉ kiểm tra mã trạng thái HTTP và thuộc tính mô hình trả về chứ chưa kiểm tra cấu trúc thẻ HTML trùng lặp hay sự hiện diện của thông báo lỗi toàn cục trên trang kết xuất. Thứ hai, các bộ kiểm thử đơn vị sử dụng múi giờ UTC cố định trên đồng hồ giả lập nên không làm lộ chênh lệch hiển thị 7 giờ so với giờ Việt Nam. Thứ ba, khi rà soát mẫu Thymeleaf, người rà soát tập trung vào luồng nghiệp vụ chính mà bỏ qua hành vi tự động sinh trường ẩn của `th:action`. Từ bài học này, nhóm đã bổ sung các ca kiểm thử kiểm tra nội dung giao diện kết xuất cùng bước UAT bắt buộc trên trình duyệt thật ở mọi độ phân giải trước khi đóng Sprint.

## Kiểm thử hồi quy

Danh mục kiểm thử hồi quy được xây dựng để bảo vệ toàn bộ bốn luồng nghiệp vụ cốt lõi, bốn bất biến pháp lý và mọi ca tái hiện của 13 lỗi đã sửa. Bộ kiểm thử tự động được chạy lại toàn phần sau mỗi lần hợp nhất bản vá, còn bộ kịch bản hồi quy trên trình duyệt và PostgreSQL 17 được chạy lại đầy đủ trong đợt Final UAT ngày 23/12/2026 trên nền mã `5152711` khớp bản phát hành `v1.0.0` tại commit `ef62ee9`, như trình bày tại Bảng \ref{tbl:ch8-danh-muc-kiem-thu-hoi-quy}.

: Danh mục kiểm thử hồi quy {#tbl:ch8-danh-muc-kiem-thu-hoi-quy}

| STT | Nội dung cần kiểm tra lại | Test case, kịch bản | Thời điểm chạy | Kết quả lần cuối, phiên bản |
|---|---|---|---|---|
| 1 | Xác thực đăng nhập CFG, khóa 15 phút, RBAC 4 vai trò và vá lỗi trang 403, sidebar, cổng thu ngân (`BUG-001`, `BUG-004`, `BUG-006`) | `AuthServiceBasisPathTest`, `SecurityControllerTest`, `KB-01`, `UAT-V1-01` | Mỗi lần mở PR và trước chốt phát hành | Đạt (54 ca tự động + `UAT-V1-01`, 23/12/2026, commit `5152711`) |
| 2 | Quản lý căn hộ 30 tầng, bảng quyết định, lịch sử chủ hộ bất biến và vá lỗi Việt hóa, responsive, CSRF (`BUG-002`, `BUG-003`, `BUG-005`) | `ApartmentServiceTest`, `ApartmentControllerTest`, `HouseholdHeadWebTest`, `Sprint1PostgresTest`, `KB-02`, `UAT-V1-02`, `UAT-V1-17` | Sau khi vá Sprint 1–2 và tại Final UAT v1.0 | Đạt (63 ca tự động + `UAT-V1-02`, `UAT-V1-17`, 23/12/2026, commit `5152711`) |
| 3 | Quản lý nhân khẩu, chặn trùng CCCD toàn cục, Luật Cư trú 2020, tải tệp đính kèm và vá lỗi hiển thị (`BUG-007` đến `BUG-010`) | `ResidentServiceTest`, `ResidentControllerTest`, `ResidentDocumentServiceTest`, `ResidentWebTest`, `ResidentSecurityWebTest`, `ResidentUploadLimitWebTest`, `ResidentReportServiceTest`, `UAT-V1-02` | Sau khi hợp nhất `#P45a`, `#P45b` và tại Final UAT v1.0 | Đạt (59 ca tự động + `UAT-V1-02`, 23/12/2026, commit `5152711`) |
| 4 | Cấu hình biểu phí Thông tư 02/2016/TT-BXD và lập bảng kê tự động chính xác `BigDecimal`, chống lập trùng kỳ | `FeeTypeServiceTest`, `MandatoryFeeModelValidationTest`, `BillingServiceTest`, `BillingConcurrencyTest`, `web.BillingControllerTest`, `MandatoryFeeRepositoryTest`, `KB-03`, `UAT-V1-03` | Sau khi hợp nhất phân hệ Sprint 3 và tại Final UAT v1.0 | Đạt (79 ca tự động + `UAT-V1-03`, 23/12/2026, commit `5152711`) |
| 5 | Gạch nợ tại quầy, khóa lạc quan `@Version`, phiếu thu PDF và vá lỗi GMT+7, flash 409, định dạng PDF (`BUG-011` đến `BUG-013`) | `PaymentServiceTest`, `ReceiptPdfServiceTest`, `CashierControllerTest`, `CashierPaymentViewTest`, `web.CashierControllerTest`, `PaymentConcurrencyPostgresTest`, `KB-04`, `UAT-V1-03`, `UAT-V1-04` | Sau khi hợp nhất `#P47a`, `#P47b` và tại Final UAT v1.0 | Đạt (73 ca tự động + `UAT-V1-03..04`, 23/12/2026, commit `5152711`) |
| 6 | Đợt vận động quỹ tự nguyện, ghi nhận 0 VNĐ, phiếu xác nhận tách biệt và bất biến Nghị định 93/2021 | `CampaignFundServiceTest`, `FundContributionServiceTest`, `FundControllerTest`, `web.FundWorkflowTest`, `VoluntaryFundInvariantTest`, `VoluntaryFundTransactionRollbackTest`, `VoluntaryFundPostgresTest`, `KB-05`, `UAT-V1-05..09` | Sau khi hợp nhất Sprint 4 và tại Final UAT v1.0 | Đạt (119 ca tự động + `UAT-V1-05..09`, 23/12/2026, commit `5152711`) |
| 7 | Báo cáo quỹ công khai (Nghị định 13/2023), báo cáo công nợ bắt buộc và xuất Excel/PDF an toàn | `FinancialReportServiceTest`, `ReportControllerTest`, `web.ReportControllerTest`, `VoluntaryFundInvariantTest`, `KB-06`, `UAT-V1-10..16` | Sau khi hợp nhất Sprint 4 và tại Final UAT v1.0 | Đạt (54 ca tự động + `UAT-V1-10..16`, 23/12/2026, commit `5152711`) |
| 8 | Toàn vẹn 14 bảng lược đồ, ràng buộc XOR biên lai và quyền chỉ thêm mới của `bluemoon_app` trên PostgreSQL 17 | `FixtureSmokeIT` (`-Ppostgres-it`), `Sprint1PostgresTest`, `PaymentConcurrencyPostgresTest`, `VoluntaryFundPostgresTest`, `UAT-V1-18` | Sau mỗi thay đổi lược đồ và tại Final UAT v1.0 | Đạt (18 ca PostgreSQL + `UAT-V1-18`, 23/12/2026, commit `5152711`) |

## Đóng góp và sử dụng AI trong chương

Để bảo đảm tính minh bạch theo quy ước học thuật của nhóm, bảng tổng hợp đóng góp dưới đây tách riêng công đoạn thiết lập hạ tầng cùng mã kiểm thử học thuật, công đoạn cài đặt mã kiểm thử tự động các phân hệ và phần thực thi UAT độc lập. Chi tiết được trình bày tại Bảng \ref{tbl:ch8-dong-gop-va-su-dung-ai-trong-chuong-8}.

: Đóng góp và sử dụng AI trong Chương 8 {#tbl:ch8-dong-gop-va-su-dung-ai-trong-chuong-8}

| Sản phẩm | Người thực hiện | Người rà soát | Mức AI | Mã nhật ký | Minh chứng |
|---|---|---|---|---|---|
| Thiết lập hạ tầng kiểm thử H2, Testcontainers và cài đặt mã kiểm thử CFG, Bảng quyết định | Nguyễn Hợp Huy | Nguyễn Xuân Sơn, Phạm Thái Hoà | 2 | `AI-081`, `AI-082` | `src/test/`; commits `4394ce9`, `6e58f6d`, `f372d4f`, `b774a3e` |
| Cài đặt và bảo trì bộ mã kiểm thử tự động Unit, MockMvc, H2 và PostgreSQL thật (44 lớp) | Nguyễn Hợp Huy | Nguyễn Xuân Sơn, Phạm Thái Hoà | 3 | `AI-083`–`AI-088` | `src/test/`; commits `c8e49e2`, `d2143ab`, `50f7764`, `ae4150f`, `39e0e6a`, `56c732b`, `0684d6e`, `efa8756`, `a8264a2` |
| Thiết kế kịch bản UAT, thực thi kiểm thử chấp nhận 4 chặng và lập nhật ký 13 lỗi | Phạm Nam Khánh | Nguyễn Xuân Sơn | 2 | `AI-021`, `AI-022`, `AI-024`, `AI-027`, `AI-028` | `docs/sprints/sprint-1/UAT_REPORT_SPRINT_1.md`, `docs/sprints/sprint-2-3-4/FINAL_UAT_REPORT.md`; Phụ lục \ref{sec:pl-a} |
