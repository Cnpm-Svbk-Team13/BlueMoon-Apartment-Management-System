<!--
Người viết: Nguyễn Hợp Huy | Rà soát: Nguyễn Xuân Sơn | Hạn: 24/12 18:00 | Đầu vào: C2, C6, Ch8 | Đầu ra: PL C
Nguồn tái sử dụng trong repo:
  - src/test/
  - docs/sprints/sprint-2-3-4/FINAL_TEST_REPORT.md (#P38)
  - docs/sprints/sprint-2-3-4/FINAL_UAT_REPORT.md (#P39)
  - docs/sprints/sprint-1/kiem_thu_hoc_thuat_cfg_decision_table.md
  - docs/sprints/sprint-1/SPRINT_1_TEST_REPORT.md
  - docs/04_final_report/chapters/04a_tac_nhan_uc_khanh.md
  - docs/04_final_report/chapters/04b_dac_ta_uc_huy.md
  - docs/04_final_report/chapters/04c_dac_ta_uc_qt_nfr_hoa.md
  - docs/04_final_report/chapters/08_kiem_thu.md
  - docs/04_final_report/appendices/pl_b_01_hoa.md
  - docs/04_final_report/appendices/pl_b_02_huy.md
Ghi chú đồng bộ C1, C3, C4, C6, Ch8:
  - Đã đối soát 100% tổng 567 ca kiểm thử khớp tuyệt đối với Bảng \ref{tbl:ch8-tong-hop-ket-qua-kiem-thu} tại Chương 8 (thực thi ngày 23/12/2026 trên nền mã ứng dụng tại commit 5152711, đồng bộ mốc phát hành tag v1.0.0 tại commit ef62ee9 ngày 24/12/2026; chưa chạy lại sau thời điểm gắn tag; đã đăng ký đủ 16 dải TC gồm 124 mã vào 00_so_ma_dinh_danh.md).
  - Đã phủ đầy đủ 16 use case chính thức (UC-01 đến UC-13 và UC-B01 đến UC-B03) cùng bộ test case chi tiết và bảng ánh xạ độ phủ nhánh cho 10 use case chưa trình bày chi tiết tại Chương 8.
Hướng dẫn của template:
  - Tổng số khớp với Bảng tổng hợp kết quả kiểm thử ở Chương 8. Use case chưa có test case vẫn được liệt kê, kèm lý do.
Trạng thái: Chờ rà soát
-->

# Bộ test case đầy đủ {#sec:pl-c}

Phụ lục này tổng hợp toàn bộ 567 ca kiểm thử đã thực thi cho hệ thống Quản lý Chung cư BlueMoon (BlueMoon BFMS) phiên bản v1.0 theo từng use case, bảo đảm khớp tuyệt đối với Bảng \ref{tbl:ch8-tong-hop-ket-qua-kiem-thu} tại Chương \ref{sec:ch8}. Đồng thời, phụ lục trình bày bộ ca kiểm thử chi tiết cùng bảng ánh xạ độ phủ nhánh cho mười use case chưa mô tả bảng chi tiết trong Chương \ref{sec:ch8}, gồm `UC-02`, `UC-06`, `UC-07`, `UC-08`, `UC-10`, `UC-11`, `UC-13`, `UC-B01`, `UC-B02` và `UC-B03`.

## Tổng hợp test case theo use case

Để tránh đếm trùng khi một lớp kiểm thử tự động bao phủ nhiều use case liền kề, nhóm áp dụng nguyên tắc phân bổ đơn trị một chiều cho toàn bộ 567 ca kiểm thử. Trong tổng số 58 tệp nguồn kiểm thử Java của dự án, 44 lớp Maven Surefire thực thi ngày 23/12/2026 gồm 539 ca, chia thành 314 ca đơn vị, 217 ca tích hợp H2 cùng MockMvc và 8 ca PostgreSQL thật; mỗi ca được quy về đúng một use case chủ đạo hoặc nhóm hạ tầng nền. Mười ca kiểm thử lược đồ và quyền PostgreSQL trong hồ sơ Testcontainers `-Ppostgres-it` được chạy xác minh riêng ở chặng trước, không thuộc lượt chạy `-Psprint1-quality` ngày 23/12/2026, cùng 18 kịch bản kiểm thử chấp nhận người dùng cuối (Final UAT v1.0) mang tính liên chức năng, được tách thành hai dòng riêng để phép cộng cột luôn khớp chính xác 567 ca. Riêng `UC-B01` không có lớp kiểm thử đơn vị tách rời mà được kiểm chứng qua các ca tích hợp web H2, ca hoàn tác giao dịch khi ghi nhật ký lỗi và kiểm thử UAT. Kết quả tổng hợp 16 use case chính thức được trình bày tại Bảng \ref{tbl:pl-c-tong-hop-test-case-theo-use-case}.

: Tổng hợp test case theo use case {#tbl:pl-c-tong-hop-test-case-theo-use-case}

| Use case | Số test case | Đạt | Không đạt | Bị chặn | Chưa chạy | Người thiết kế | Vị trí |
|---|---:|---:|---:|---:|---:|---|---|
| `UC-01` Thêm mới và cập nhật thông tin căn hộ | 40 | 40 | 0 | 0 | 0 | Nguyễn Hợp Huy | `src/test/.../service/ApartmentServiceTest.java` (26), `web/ApartmentControllerTest.java` (12), `service/ApartmentCreationTransactionTest.java` (1), `service/Sprint1PostgresTest.java` (1); chi tiết tại Bảng \ref{tbl:ch8-tc-uc-01} Chương \ref{sec:ch8} |
| `UC-02` Gán và thay đổi chủ hộ của căn hộ | 23 | 23 | 0 | 0 | 0 | Nguyễn Hợp Huy | `src/test/.../web/HouseholdHeadWebTest.java` (20), `service/ApartmentCreationTransactionTest.java` (2), `service/Sprint1PostgresTest.java` (1); chi tiết tại Bảng \ref{tbl:pl-c-tc-uc-02} |
| `UC-03` Thêm mới nhân khẩu và quản lý biến động cư trú | 30 | 30 | 0 | 0 | 0 | Nguyễn Hợp Huy | `src/test/.../service/ResidentServiceTest.java` (12), `controller/ResidentControllerTest.java` (5), `web/ResidentWebTest.java` (8), `web/ResidentSecurityWebTest.java` (5); chi tiết tại Bảng \ref{tbl:ch8-tc-uc-03} Chương \ref{sec:ch8} |
| `UC-04` Thu tiền, gạch nợ hóa đơn bắt buộc và in phiếu thu PDF | 73 | 73 | 0 | 0 | 0 | Nguyễn Hợp Huy | `src/test/.../service/PaymentServiceTest.java` (32), `service/ReceiptPdfServiceTest.java` (10), `controller/CashierControllerTest.java` (24), `controller/CashierPaymentViewTest.java` (1), `web/CashierControllerTest.java` (2), `service/PaymentConcurrencyPostgresTest.java` (4); chi tiết tại Bảng \ref{tbl:ch8-tc-uc-04} Chương \ref{sec:ch8} |
| `UC-05` Tổng hợp và xuất báo cáo quỹ tự nguyện công khai | 31 | 31 | 0 | 0 | 0 | Nguyễn Hợp Huy | `src/test/.../service/FinancialReportServiceTest.java` (18), `controller/ReportControllerTest.java` (12), `web/ReportControllerTest.java` (1); chi tiết tại Bảng \ref{tbl:ch8-tc-uc-05} Chương \ref{sec:ch8} |
| `UC-06` Tra cứu lịch sử thanh toán và xuất báo cáo nợ phí bắt buộc | 20 | 20 | 0 | 0 | 0 | Nguyễn Hợp Huy | `src/test/.../service/FinancialReportServiceTest.java` (6), `controller/ReportControllerTest.java` (11), `web/ReportControllerTest.java` (3); chi tiết tại Bảng \ref{tbl:pl-c-tc-uc-06} |
| `UC-07` Quản lý tài khoản Ban Quản trị | 27 | 27 | 0 | 0 | 0 | Nguyễn Hợp Huy | `src/test/.../service/UserServiceTest.java` (6), `controller/AdminControllerTest.java` (5), `web/SecurityControllerTest.java` (16); chi tiết tại Bảng \ref{tbl:pl-c-tc-uc-07} |
| `UC-08` Xuất báo cáo cư dân | 9 | 9 | 0 | 0 | 0 | Nguyễn Hợp Huy | `src/test/.../service/ResidentReportServiceTest.java` (4), `controller/ResidentControllerTest.java` (3), `web/ResidentWebTest.java` (2); chi tiết tại Bảng \ref{tbl:pl-c-tc-uc-08} |
| `UC-09` Cấu hình biểu phí bắt buộc | 44 | 44 | 0 | 0 | 0 | Nguyễn Hợp Huy | `src/test/.../service/FeeTypeServiceTest.java` (40), `model/MandatoryFeeModelValidationTest.java` (4); chi tiết tại Bảng \ref{tbl:ch8-tc-uc-09} Chương \ref{sec:ch8} |
| `UC-10` Lập hóa đơn phí bắt buộc theo tháng | 35 | 35 | 0 | 0 | 0 | Nguyễn Hợp Huy | `src/test/.../service/BillingServiceTest.java` (31), `service/BillingConcurrencyTest.java` (1), `web/BillingControllerTest.java` (2), `repository/MandatoryFeeRepositoryTest.java` (1); chi tiết tại Bảng \ref{tbl:pl-c-tc-uc-10} |
| `UC-11` Quản lý đợt vận động tự nguyện | 33 | 33 | 0 | 0 | 0 | Nguyễn Hợp Huy | `src/test/.../service/CampaignFundServiceTest.java` (12), `controller/FundControllerTest.java` (20), `web/FundWorkflowTest.java` (1); chi tiết tại Bảng \ref{tbl:pl-c-tc-uc-11} |
| `UC-12` Ghi nhận đóng góp tự nguyện và xuất phiếu xác nhận | 86 | 86 | 0 | 0 | 0 | Nguyễn Hợp Huy | `src/test/.../service/FundContributionServiceTest.java` (54), `controller/FundControllerTest.java` (24), `web/FundWorkflowTest.java` (1), `service/VoluntaryFundInvariantTest.java` (3), `service/VoluntaryFundTransactionRollbackTest.java` (2), `service/VoluntaryFundPostgresTest.java` (2); chi tiết tại Bảng \ref{tbl:ch8-tc-uc-12} Chương \ref{sec:ch8} |
| `UC-13` Đăng nhập và đổi mật khẩu | 46 | 46 | 0 | 0 | 0 | Nguyễn Hợp Huy | `src/test/.../service/AuthServiceBasisPathTest.java` (21), `service/AuthServiceTest.java` (7), `service/ApartmentCreationTransactionTest.java` (1), `web/SecurityControllerTest.java` (17); chi tiết tại Bảng \ref{tbl:pl-c-tc-uc-13} |
| `UC-B01` Cập nhật hồ sơ chủ hộ dùng chung *(kiểm chứng qua tích hợp H2 và UAT, không có lớp unit test tách riêng)* | 4 | 4 | 0 | 0 | 0 | Nguyễn Hợp Huy | `src/test/.../web/HouseholdHeadWebTest.java` (3), `service/ApartmentCreationTransactionTest.java` (1); chi tiết tại Bảng \ref{tbl:pl-c-tc-uc-b01} |
| `UC-B02` Quản lý giấy tờ đính kèm hồ sơ nhân khẩu | 13 | 13 | 0 | 0 | 0 | Nguyễn Hợp Huy | `src/test/.../service/ResidentDocumentServiceTest.java` (6), `controller/ResidentControllerTest.java` (4), `web/ResidentWebTest.java` (2), `web/ResidentUploadLimitWebTest.java` (1); chi tiết tại Bảng \ref{tbl:pl-c-tc-uc-b02} |
| `UC-B03` Tra cứu nhanh và lọc danh sách nhân khẩu | 7 | 7 | 0 | 0 | 0 | Nguyễn Hợp Huy | `src/test/.../service/ResidentServiceTest.java` (1), `controller/ResidentControllerTest.java` (2), `web/ResidentWebTest.java` (4); chi tiết tại Bảng \ref{tbl:pl-c-tc-uc-b03} |
| Hạ tầng nền, fixture H2 và lược đồ PostgreSQL (`FixtureSmokeIT`) | 28 | 28 | 0 | 0 | 0 | Nguyễn Hợp Huy | `src/test/.../BlueMoonBfmsApplicationTest.java` (1), `TestEnvironmentSmokeTest.java` (3), `fixture/H2FixturesTest.java` (9), `model/ModelValidationTest.java` (2), `controller/CurrentUserModelAdviceTest.java` (3), `fixture/FixtureSmokeIT.java` (10 ca `-Ppostgres-it`, xác minh riêng ở chặng trước) |
| Kiểm thử chấp nhận người dùng cuối liên chức năng (Final UAT v1.0) | 18 | 18 | 0 | 0 | 0 | Phạm Nam Khánh | `docs/sprints/sprint-2-3-4/FINAL_UAT_REPORT.md` (`UAT-V1-01` đến `UAT-V1-18`, thực thi trên Chrome và PostgreSQL 17) |
| **Tổng cộng** | **567** | **567** | **0** | **0** | **0** | **Nguyễn Hợp Huy, Phạm Nam Khánh** | **Khớp 100% Bảng \ref{tbl:ch8-tong-hop-ket-qua-kiem-thu}: 539 Surefire (314 Unit + 217 H2/MockMvc + 8 PostgreSQL thật) + 10 Testcontainers + 18 Final UAT v1.0** |

Ghi chú đối chiếu nhanh phép cộng không trùng lặp: tổng 16 dòng use case bằng 521 ca Surefire; cộng 18 ca hạ tầng Surefire trong dòng hạ tầng nền đạt đúng 539 ca Surefire; cộng tiếp 10 ca Testcontainers và 18 ca Final UAT v1.0 đạt đúng 567 ca. Lớp kiểm thử dựng phiếu PDF `ReceiptPdfServiceTest` với 10 ca kiểm tra cả phiếu thu phí bắt buộc lẫn phiếu xác nhận quỹ tự nguyện và bất biến loại trừ chéo được ghi nhận một lần duy nhất tại `UC-04`. Một ca tổng hợp vòng đời chủ hộ trong `HouseholdHeadWebTest` đồng thời đi qua gán chủ hộ, thay chủ hộ và cập nhật hồ sơ được tính một lần tại `UC-02`.

## Bộ test case chi tiết cho mười use case bổ sung

Mục này trình bày cặp bảng test case chi tiết và bảng ánh xạ độ phủ nhánh cho mười use case còn lại ngoài sáu use case trọng tâm đã trình bày tại Chương \ref{sec:ch8}. Toàn bộ kết quả mong đợi được dẫn trực tiếp từ tài liệu đặc tả tại Chương \ref{sec:ch4} và Phụ lục \ref{sec:pl-b}. Các ca từng không đạt ở UAT các Sprint trước khi vá lỗi được ghi nhận trung thực kèm mã lỗi và kết quả xác minh đạt tại lần chạy cuối ngày 23/12/2026.

### UC-02: Gán và thay đổi chủ hộ của căn hộ

Bảng \ref{tbl:pl-c-tc-uc-02} và Bảng \ref{tbl:pl-c-nhanh-uc-02} kiểm chứng đặc tả `UC-02` (Bảng \ref{tbl:ch4-uc-gan-thay-chu-ho}), tập trung vào quy tắc CCCD 12 chữ số duy nhất (`QT-07`), bản chụp lịch sử chủ hộ bất biến, đồng bộ quan hệ cư trú, hoàn tác giao dịch khi ghi nhật ký lỗi và tranh chấp đồng thời trên PostgreSQL thật.

: Test case của use case UC-02 {#tbl:pl-c-tc-uc-02}

| Mã, loại | Căn cứ | Điều kiện ban đầu | Các bước và dữ liệu | Kết quả mong đợi | Kết quả lần chạy cuối |
|---|---|---|---|---|---|
| `TC-02-01`, Hợp lệ | `UC-02` luồng chính, `US-001` AC 3–4, `QT-07` | Đăng nhập Quản trị viên BQT hoặc Kế toán BQT; căn hộ đã tồn tại và chưa có hộ hoạt động. | Gán chủ hộ lần đầu với họ tên có khoảng trắng thừa, CCCD `00000000xxxx`, SĐT `0912345678`, email chữ hoa và ngày chuyển vào `01/11/2026`; tiếp theo thay sang chủ hộ mới khác CCCD kèm quan hệ mới cho chủ hộ cũ đang cư trú. | Chuẩn hóa họ tên và email chữ thường, tạo đúng 1 hộ hoạt động, cập nhật quan hệ cả hai nhân khẩu, lưu bản chụp bất biến trong lịch sử chủ hộ mà không ghi đè bản chụp trước và ghi nhật ký kiểm toán. | Đạt (23/12/2026) |
| `TC-02-02`, Bảo mật | `UC-02` nhánh `2a`, `NFR-02` | Đăng nhập tài khoản Thủ quỹ bị hạn chế quyền, hoặc mở mã căn hộ `99999` không tồn tại bằng Quản trị viên BQT. | Thủ quỹ truy cập màn hình quản lý chủ hộ; Quản trị viên mở đường dẫn quản lý chủ hộ của mã căn `99999`. | Chặn Thủ quỹ với mã HTTP 403 trên trang tiếng Việt; báo lỗi không tìm thấy căn hộ với mã không tồn tại. | Đạt (23/12/2026) |
| `TC-02-03`, Biên lỗi | `UC-02` nhánh `4a`, `QT-07` | Đang mở màn hình quản lý chủ hộ của căn hộ hợp lệ. | Nhập số CCCD `123` hoặc chuỗi 11 chữ số rồi kích hoạt nút tra cứu hồ sơ cá nhân. | Báo lỗi định dạng CCCD phải gồm đúng 12 chữ số ngay tại trường nhập và không thực hiện tra cứu. | Đạt (23/12/2026) |
| `TC-02-04`, Tái sử dụng | `UC-02` nhánh `4b`, `US-001` AC 3, `QT-07` | Đã có một hồ sơ cá nhân trong danh mục dùng chung chưa cư trú tại hộ khác. | Tra cứu số CCCD của hồ sơ có sẵn, chọn xác nhận dùng hồ sơ đó và nhập ngày chuyển vào `01/11/2026`, nhấn Lưu dù tên gửi kèm khác tên gốc. | Hệ thống hiển thị hồ sơ khớp để xác nhận, liên kết đúng bản ghi cá nhân có sẵn làm chủ hộ mà không ghi đè họ tên gốc trong danh mục cá nhân. | Đạt (23/12/2026) |
| `TC-02-05`, Biên lỗi | `UC-02` nhánh `6a`, `US-001` AC 3, `QT-07` | Căn hộ chưa có hộ hoạt động; đang mở biểu mẫu gán chủ hộ. | Gửi lần lượt các ca lỗi: họ tên rỗng, CCCD 11 hoặc 13 chữ số hay chứa chữ cái, SĐT 9 hoặc 11 chữ số hay chứa chữ cái, email `not-an-email` và bỏ trống ngày chuyển vào. | Chặn lưu, hiển thị thông báo lỗi cụ thể cạnh từng trường vi phạm và không sinh bản ghi hộ hay lịch sử chủ hộ. | Đạt (23/12/2026) |
| `TC-02-06`, Đồng thời | `UC-02` nhánh `6b`, `NFR-03` | Căn hộ đã vừa được một phiên khác gán chủ hộ lần đầu trong khi biểu mẫu hiện tại vẫn giữ mã chủ hộ dự kiến rỗng. | Gửi yêu cầu gán chủ hộ mới từ biểu mẫu phiên cũ. | Chặn ghi đè dữ liệu phiên cũ, yêu cầu tải lại trang và không tạo thêm bản ghi cá nhân hay lịch sử mới. | Đạt (23/12/2026) |
| `TC-02-07`, Toàn vẹn | `UC-02` nhánh `7a`, `QT-07` | Tồn tại hồ sơ cá nhân khớp CCCD nhưng tác nhân chưa xác nhận dùng lại, hoặc gửi mã xác nhận không khớp CCCD. | Gửi yêu cầu gán chủ hộ với số CCCD đã tồn tại mà bỏ trống hoặc làm sai lệch mã hồ sơ đã xác nhận. | Từ chối lưu nhằm tránh gắn nhầm danh tính và nhắc tra cứu cùng xác nhận hồ sơ đã tồn tại trước khi lưu. | Đạt (23/12/2026) |
| `TC-02-08`, Ngoại lệ | `UC-02` nhánh `7b`, `US-001` | Căn hộ đã có chủ hộ hiện hành là ông Nguyễn Văn A. | Chọn lại chính ông Nguyễn Văn A kèm mã xác nhận và mã chủ hộ dự kiến để thay chủ hộ. | Từ chối thao tác, thông báo người này hiện đã là chủ hộ của căn hộ và giữ nguyên số dòng lịch sử. | Đạt (23/12/2026) |
| `TC-02-09`, Toàn vẹn | `UC-02` nhánh `7c`, `US-001` | Cá nhân B hiện đang cư trú trong một hộ gia đình hoạt động của căn hộ khác. | Tra cứu, xác nhận cá nhân B và gán làm chủ hộ cho căn hộ hiện tại. | Chặn gán chủ hộ và thông báo người được chọn đang cư trú tại một hộ gia đình khác. | Đạt (23/12/2026) |
| `TC-02-10`, Toàn vẹn | `UC-02` nhánh `7d`, `US-001` | Chủ hộ cũ đang có bản ghi nhân khẩu cư trú tại hộ với quan hệ Chủ hộ. | Thay sang chủ hộ mới nhưng bỏ trống mối quan hệ mới cho chủ hộ cũ hoặc vẫn chọn quan hệ Chủ hộ. | Chặn lưu, yêu cầu chọn mối quan hệ thay thế khác Chủ hộ cho chủ hộ cũ và giữ nguyên chủ hộ hiện hành. | Đạt (23/12/2026) |
| `TC-02-11`, Nguyên tử & PG | `UC-02` nhánh `8a`, `NFR-03` | Mô phỏng ngoại lệ khi ghi `audit_logs` ở cả luồng gán mới và thay chủ hộ; đồng thời kiểm tra hai luồng đua gán và thay chủ hộ trên PostgreSQL thật qua `CountDownLatch`. | Kích hoạt lỗi ghi nhật ký trong luồng gán và thay chủ hộ; chạy hai luồng đồng thời trên cùng căn hộ tại `Sprint1PostgresTest`. | Hoàn tác toàn bộ bản ghi cá nhân, hộ, quan hệ nhân khẩu và lịch sử khi ghi nhật ký lỗi; trên PostgreSQL thật bảo đảm chỉ tồn tại đúng 1 hộ hoạt động kèm lịch sử hợp lệ. | Đạt cả H2 và PostgreSQL thật (23/12/2026) |

: Ánh xạ độ phủ nhánh đặc tả của UC-02 {#tbl:pl-c-nhanh-uc-02}

| Nhánh trong đặc tả | Test case |
|---|---|
| Luồng chính (Bước 1 đến Bước 8) | `TC-02-01` |
| Nhánh `2a` (Không đủ quyền hoặc mã căn hộ không tồn tại) | `TC-02-02` |
| Nhánh `4a` (Số CCCD tra cứu không đúng 12 chữ số) | `TC-02-03` |
| Nhánh `4b` (Số CCCD khớp hồ sơ cá nhân có sẵn yêu cầu xác nhận) | `TC-02-04` |
| Nhánh `6a` (Sai định dạng họ tên, CCCD, SĐT, email hoặc thiếu ngày chuyển vào) | `TC-02-05` |
| Nhánh `6b` (Mã chủ hộ dự kiến lệch do phiên khác vừa cập nhật) | `TC-02-06` |
| Nhánh `7a` (Hồ sơ trùng CCCD chưa xác nhận hoặc sai mã xác nhận) | `TC-02-07` |
| Nhánh `7b` (Chọn lại chính chủ hộ hiện hành của căn hộ) | `TC-02-08` |
| Nhánh `7c` (Người được chọn đang cư trú tại một hộ khác) | `TC-02-09` |
| Nhánh `7d` (Thay chủ hộ nhưng thiếu quan hệ mới khác Chủ hộ cho chủ hộ cũ) | `TC-02-10` |
| Nhánh `8a` (Lỗi cơ sở dữ liệu khi ghi hộ, lịch sử, nhật ký và đua đồng thời) | `TC-02-11` |

### UC-06: Tra cứu lịch sử thanh toán và xuất báo cáo nợ phí bắt buộc

Các ca kiểm thử của `UC-06` tại Bảng \ref{tbl:pl-c-tc-uc-06} và độ phủ nhánh tại Bảng \ref{tbl:pl-c-nhanh-uc-06} đối chiếu đặc tả ở Bảng \ref{tbl:ch4-uc-lich-su-bao-cao-no-phi}, xác minh tách biệt quỹ tự nguyện khỏi công nợ bắt buộc (`QT-05`), phân loại Quá hạn và Chưa đến hạn, tra cứu chính xác mã căn, kiểm soát biên kỳ thu và xuất tệp Excel hai trang tính cùng PDF khổ A4 ngang.

: Test case của use case UC-06 {#tbl:pl-c-tc-uc-06}

| Mã, loại | Căn cứ | Điều kiện ban đầu | Các bước và dữ liệu | Kết quả mong đợi | Kết quả lần chạy cuối |
|---|---|---|---|---|---|
| `TC-06-01`, Hợp lệ | `UC-06` luồng chính, `US-011` AC 1–2, `QT-05` | Đăng nhập Quản trị viên BQT hoặc Kế toán BQT; kỳ `11/2026` có hóa đơn đã nộp `P.602`, hóa đơn quá hạn `P.1204` và căn đã đóng quỹ tự nguyện `0` VNĐ cùng `200,000` VNĐ. | Mở Báo cáo nợ phí kỳ `11/2026`, tra cứu chính xác mã căn `P.602` và `P.1204` (có căn `P.12040` để kiểm tra chống khớp nhầm tiền tố), rồi tải tệp Excel và PDF. | Tính đúng tổng phải thu, đã thu, còn nợ, tỷ lệ thu làm tròn 2 chữ số thập phân; phân loại đúng Quá hạn và Chưa đến hạn; tuyệt đối không gộp bất kỳ khoản quỹ tự nguyện nào; tra cứu `P.1204` không lẫn `P.12040`; Excel đủ 2 trang tính và PDF A4 ngang rõ dấu tiếng Việt kèm 2 ô chữ ký. | Đạt (23/12/2026) |
| `TC-06-02`, Bảo mật | `UC-06` nhánh `2a`, `NFR-02` | Đăng nhập Thủ quỹ (`thuquy`), Cư dân, tài khoản bị khóa hoặc phiên Kế toán vừa bị hạ quyền trên máy chủ. | Truy cập màn hình Báo cáo nợ phí và các đường dẫn tải tệp Excel, PDF nợ phí. | Chặn toàn bộ với mã HTTP 403 trên trang tiếng Việt và không trả dữ liệu công nợ. | Đạt (23/12/2026) |
| `TC-06-03`, Biên lỗi | `UC-06` nhánh `4a`, `US-011` AC 1 | Đang mở màn hình Báo cáo nợ phí bắt buộc. | Gửi lần lượt kỳ sai biên: tháng `0`, tháng `13`, năm `2019`, năm `2101` và giá trị không phải số `abc`. | Chặn truy vấn, hiển thị lỗi kỳ báo cáo không hợp lệ, trả danh sách nợ và lịch sử rỗng mà không hiển thị tiêu đề chứa `null` hay thông báo không có nợ gây hiểu nhầm. | Đạt (23/12/2026) |
| `TC-06-04`, Biên rỗng | `UC-06` nhánh `5a`, `US-011` AC 1 | Kỳ thu `01/2025` chưa phát sinh hóa đơn, hoặc toàn bộ hóa đơn trong kỳ đã thanh toán đủ. | Mở Báo cáo nợ phí của kỳ chưa có hóa đơn và kỳ đã thu đủ, sau đó xuất PDF. | Hiển thị tổng nợ `0` VNĐ, tỷ lệ thu `0.00%` khi chưa có hóa đơn không lỗi chia cho 0 hoặc `100.00%` khi thu đủ, và hiện thông báo không có căn hộ còn nợ phí trong kỳ. | Đạt (23/12/2026) |
| `TC-06-05`, Luồng phụ | `UC-06` nhánh `6a`, `US-011` AC 2 | Kỳ `12/2026` có sẵn hóa đơn phí bắt buộc. | Để trống ô mã căn tra cứu lịch sử, xem màn hình và xuất cả tệp Excel cùng PDF. | Giao diện và tệp PDF ẩn bảng lịch sử riêng; trang tính Lịch sử thanh toán trong tệp Excel tự động xuất toàn bộ bảng kê hóa đơn của kỳ đang chọn. | Đạt (23/12/2026) |
| `TC-06-06`, Biên tìm kiếm | `UC-06` nhánh `6b`, `US-011` AC 2 | Kỳ `12/2026` có hóa đơn các căn hiện hữu. | Nhập mã căn không tồn tại `P.9999` và các ký tự đại diện SQL `%`, `_` vào ô tra cứu lịch sử. | Giữ nguyên số liệu tổng hợp và danh sách nợ của kỳ; xử lý `%` và `_` theo nghĩa đen nên trả lịch sử rỗng và thông báo không tìm thấy hóa đơn cho mã căn đã nhập. | Đạt (23/12/2026) |
| `TC-06-07`, Ngoại lệ xuất | `UC-06` nhánh `7a`, `US-011` | Đã đăng nhập quyền Quản trị viên BQT hoặc Kế toán BQT. | Gọi trực tiếp đường dẫn tải Excel và PDF kèm `periodMonth=0`, `periodYear=2019` hoặc `periodYear=2101`. | Trả mã HTTP 400 Bad Request và không sinh tệp tải về. | Đạt (23/12/2026) |
| `TC-06-08`, Chính xác số & lỗi xuất | `UC-06` nhánh `7b`, `US-011`, `NFR-03` | Có hóa đơn tổng tiền lẻ thập phân `1,170,250.50` VNĐ và hóa đơn số nguyên `500,000.00` VNĐ; kiểm tra kèm giả lập lỗi IO khi kết xuất. | Xuất Excel và PDF đối soát phần thập phân và kiểm tra xử lý khi thư viện xuất tệp gặp sự cố. | Excel và PDF bảo toàn chính xác phần thập phân `1,170,250.50` VNĐ không lệch đối soát và giữ nguyên dữ liệu gốc nếu bước kết xuất gặp lỗi kỹ thuật. | Đạt phần đối soát số thập phân (23/12/2026); nhánh lỗi IO tầng hạ tầng kiểm chứng qua thiết kế xử lý ngoại lệ |

: Ánh xạ độ phủ nhánh đặc tả của UC-06 {#tbl:pl-c-nhanh-uc-06}

| Nhánh trong đặc tả | Test case |
|---|---|
| Luồng chính (Bước 1 đến Bước 7) | `TC-06-01` |
| Nhánh `2a` (Không đủ quyền hoặc tài khoản bị khóa) | `TC-06-02` |
| Nhánh `4a` (Tháng ngoài 1–12 hoặc năm ngoài 2020–2100) | `TC-06-03` |
| Nhánh `5a` (Kỳ chưa có hóa đơn hoặc đã thanh toán đủ) | `TC-06-04` |
| Nhánh `6a` (Bỏ trống mã căn tra cứu lịch sử) | `TC-06-05` |
| Nhánh `6b` (Mã căn tra cứu không có hóa đơn khớp hoặc ký tự đặc biệt) | `TC-06-06` |
| Nhánh `7a` (Tham số kỳ báo cáo sai biên khi xuất Excel/PDF) | `TC-06-07` |
| Nhánh `7b` (Bảo toàn số liệu và xử lý sự cố kỹ thuật khi xuất tệp) | `TC-06-08` |

### UC-07: Quản lý tài khoản Ban Quản trị

Đối chiếu đặc tả `UC-07` tại Bảng \ref{tbl:ch4-uc-quan-ly-tai-khoan} và quy tắc `QT-09`, Bảng \ref{tbl:pl-c-tc-uc-07} cùng Bảng \ref{tbl:pl-c-nhanh-uc-07} bao phủ vòng đời tạo mới, cập nhật vai trò, cấp lại mật khẩu BCrypt hệ số 10, vô hiệu hóa tài khoản và phân quyền riêng cho Quản trị viên BQT.

: Test case của use case UC-07 {#tbl:pl-c-tc-uc-07}

| Mã, loại | Căn cứ | Điều kiện ban đầu | Các bước và dữ liệu | Kết quả mong đợi | Kết quả lần chạy cuối |
|---|---|---|---|---|---|
| `TC-07-01`, Hợp lệ | `UC-07` luồng chính, `US-SEC-01`, `QT-09` | Đăng nhập Quản trị viên BQT (`admin`); tên đăng nhập `cashier01` chưa tồn tại. | Tạo tài khoản với tên đăng nhập có khoảng trắng và chữ hoa ` Cashier01 `, họ tên, email chữ hoa, SĐT `0912345678`, vai trò Thủ quỹ và mật khẩu hợp lệ. | Chuẩn hóa tên đăng nhập thành `cashier01` và email chữ thường, băm mật khẩu bằng BCrypt hệ số 10 (`$2a$10$`), lưu trạng thái hoạt động, không trả chuỗi băm ra giao diện và ghi nhật ký `CREATE_USER`. | Đạt (23/12/2026) |
| `TC-07-02`, Vòng đời | `UC-07` luồng chính, `US-SEC-01`, `QT-09` | Đã có tài khoản Kế toán đang hoạt động (có thể từng có số lần sai đăng nhập trước đó). | Cập nhật họ tên, vai trò, cấp lại mật khẩu mới bằng BCrypt, sau đó vô hiệu hóa tài khoản qua nút trạng thái hoặc bỏ chọn ô Kích hoạt khi sửa, rồi kích hoạt lại. | Lưu đúng thông tin mới mà không làm mất trường cá nhân khác, xóa trạng thái khóa đăng nhập cũ khi cấp lại mật khẩu, chặn đăng nhập khi vô hiệu hóa và ghi đủ nhật ký cập nhật cùng cấp lại mật khẩu. | Đạt (23/12/2026) |
| `TC-07-03`, Bảo mật | `UC-07` nhánh `2a`, `US-SEC-01`, `QT-09`, `NFR-02` | Đăng nhập lần lượt Kế toán BQT (`ketoan`), Thủ quỹ (`thuquy`) và Cư dân. | Kiểm tra mục Quản lý tài khoản trên thanh bên và truy cập trực tiếp đường dẫn quản trị tài khoản cùng thao tác tạo mới. | Thanh bên của Kế toán không hiển thị mục Quản lý tài khoản; mọi yêu cầu trái quyền đều bị chặn HTTP 403 trên trang lỗi tiếng Việt. | Không đạt ở UAT Sprint 1 (`BUG-001` trang 403 tiếng Anh, `BUG-006` lộ link sidebar); Đạt sau vá (23/12/2026) |
| `TC-07-04`, Biên lỗi | `UC-07` nhánh `4a`, `US-SEC-01` | Đăng nhập Quản trị viên BQT; mã tài khoản `99999` không tồn tại. | Tạo tài khoản với hai mật khẩu không khớp hoặc SĐT sai định dạng; mở sửa và đổi trạng thái cho mã `99999`; kiểm tra thuộc tính `id`, `name` của ô tìm tài khoản. | Báo lỗi tiếng Việt tương ứng (hai mật khẩu chưa khớp hoặc không tìm thấy tài khoản), giữ nguyên dữ liệu đã lưu và bảo đảm ô tìm kiếm hợp lệ trên giao diện. | Không đạt ở UAT Sprint 1 (`BUG-003` thông báo tiếng Anh, `BUG-005` thiếu thuộc tính ô tìm); Đạt sau vá (23/12/2026) |
| `TC-07-05`, Ngoại lệ | `UC-07` nhánh `4b`, `US-SEC-01` | Tài khoản `accountant_test` với email đã đăng ký sẵn trong cơ sở dữ liệu. | Gửi yêu cầu tạo tài khoản mới trùng tên đăng nhập `accountant_test` (không phân biệt hoa thường) và một lần khác trùng email đã dùng. | Chặn lưu trước khi tạo hồ sơ cá nhân hay nhật ký kiểm toán và hiển thị thông báo trùng tên đăng nhập hoặc trùng email bằng tiếng Việt. | Đạt (23/12/2026) |
| `TC-07-06`, Toàn vẹn phiên | `UC-07` bước 5, `NFR-02`, `NFR-03` | Quản trị viên `id=501` đang đăng nhập. | Đổi tên đăng nhập của chính mình, gán tên đăng nhập cũ đó cho tài khoản `id=502`, rồi tạo thêm một tài khoản mới trong cùng phiên làm việc. | Bản ghi nhật ký kiểm toán `CREATE_USER` vẫn ghi chính xác mã định danh `501` của người thực hiện gốc, không bị tráo sang tài khoản `502`. | Đạt (23/12/2026) |

: Ánh xạ độ phủ nhánh đặc tả của UC-07 {#tbl:pl-c-nhanh-uc-07}

| Nhánh trong đặc tả | Test case |
|---|---|
| Luồng chính (Bước 1 đến Bước 5) | `TC-07-01`, `TC-07-02`, `TC-07-06` |
| Nhánh `2a` (Tài khoản không có quyền quản trị) | `TC-07-03` |
| Nhánh `4a` (Thiếu trường, sai định dạng, lệch mật khẩu hoặc mã không tồn tại) | `TC-07-04` |
| Nhánh `4b` (Tên đăng nhập hoặc email đã tồn tại) | `TC-07-05` |

### UC-08: Xuất báo cáo cư dân

Bảng \ref{tbl:pl-c-tc-uc-08} và Bảng \ref{tbl:pl-c-nhanh-uc-08} kiểm chứng đặc tả `UC-08` (Bảng \ref{tbl:ch4-uc-xuat-bao-cao-cu-dan}) và ngưỡng dưới 3 giây của `US-004` cho tệp Excel 6 cột hành chính, mẫu PDF có quốc hiệu, tiêu ngữ, ô chữ ký và phân quyền bảo vệ dữ liệu cá nhân.

: Test case của use case UC-08 {#tbl:pl-c-tc-uc-08}

| Mã, loại | Căn cứ | Điều kiện ban đầu | Các bước và dữ liệu | Kết quả mong đợi | Kết quả lần chạy cuối |
|---|---|---|---|---|---|
| `TC-08-01`, Hợp lệ | `UC-08` luồng chính, `US-004` AC 2 | Đăng nhập Quản trị viên BQT hoặc Kế toán BQT; có nhân khẩu tại `P.1204` ở trạng thái Tạm trú kèm đầy đủ ngày sinh và CCCD. | Lọc tầng `6` đến `12` và chọn xuất tệp Excel báo cáo cư dân. | Tải thành công tệp `.xlsx` với đúng thứ tự 6 cột gồm Mã căn, Họ tên, Ngày sinh, CCCD, Quan hệ, Trạng thái; giữ nguyên dấu tiếng Việt và không làm thay đổi hồ sơ cư dân. | Đạt (23/12/2026) |
| `TC-08-02`, Biên rỗng | `UC-08` bước 4–5, `US-004` AC 2 | Bộ lọc trả danh sách rỗng và có thêm trường hợp trẻ em tại `P.602` chưa khai báo ngày sinh và CCCD. | Xuất cả tệp Excel và PDF với bộ lọc rỗng, bộ lọc không khớp dữ liệu và bộ lọc chứa trẻ em thiếu ngày sinh, CCCD. | Sinh tệp Excel và PDF hợp lệ không phát sinh ngoại lệ rỗng; ô Ngày sinh và CCCD của trẻ em để trống sạch, cột Quan hệ và Trạng thái hiển thị đúng tiếng Việt. | Đạt (23/12/2026) |
| `TC-08-03`, Bảo mật | `UC-08` nhánh `2a`, `NFR-02` | Đăng nhập Thủ quỹ, Cư dân, tài khoản bị khóa hoặc chưa đăng nhập. | Gọi trực tiếp đường dẫn xuất Excel và xuất PDF danh sách cư dân. | Chặn người dùng không đủ quyền với mã HTTP 403 và chuyển hướng người chưa đăng nhập về trang đăng nhập, tuyệt đối không trả dữ liệu cá nhân. | Đạt (23/12/2026) |
| `TC-08-04`, Biên lỗi | `UC-08` nhánh `2b`, `US-004` AC 1 | Đăng nhập Quản trị viên BQT hoặc Kế toán BQT. | Gửi yêu cầu xuất Excel và PDF kèm khoảng tầng ngược `minFloor=12, maxFloor=6` hoặc tầng ngoài biên `minFloor=50`. | Từ chối yêu cầu với mã HTTP 400 Bad Request, thông báo bộ lọc không hợp lệ và không gọi dịch vụ tạo tệp. | Đạt (23/12/2026) |
| `TC-08-05`, PDF & Hiệu năng | `UC-08` nhánh `4a`, `US-004` AC 3, `NFR-01` | Đăng nhập Quản trị viên BQT; nhập bộ lọc có từ khóa tìm kiếm Đạt. | Chọn xuất báo cáo cư dân định dạng PDF và đo thời gian phản hồi cùng kiểm tra trực quan nội dung PDF. | Tải tệp PDF khổ A4 ngang đúng mẫu hành chính có quốc hiệu, tiêu ngữ, dòng tóm tắt bộ lọc gồm cả từ khóa, bảng danh sách rõ dấu tiếng Việt, ô chữ ký và thời gian tạo dưới 3 giây (thực đo 19.5 đến 21.8 ms). | Không đạt phần tóm tắt từ khóa ở UAT Sprint 2 (`BUG-010`); Đạt sau vá (23/12/2026) |

: Ánh xạ độ phủ nhánh đặc tả của UC-08 {#tbl:pl-c-nhanh-uc-08}

| Nhánh trong đặc tả | Test case |
|---|---|
| Luồng chính (Bước 1 đến Bước 5, xuất Excel) | `TC-08-01`, `TC-08-02` |
| Nhánh `2a` (Thiếu quyền xuất hoặc phiên không hợp lệ) | `TC-08-03` |
| Nhánh `2b` (Bộ lọc sai biên tầng) | `TC-08-04` |
| Nhánh `4a` (Xuất PDF mẫu hành chính dưới 3 giây) | `TC-08-05` |

### UC-10: Lập hóa đơn phí bắt buộc theo tháng

Từ đặc tả `UC-10` tại Bảng \ref{tbl:ch4-uc-lap-hoa-don-thang} cùng `QT-02`, `QT-03`, Bảng \ref{tbl:pl-c-tc-uc-10} và Bảng \ref{tbl:pl-c-nhanh-uc-10} xác minh phép tính `BigDecimal` làm tròn `HALF_UP`, hạn nộp cuối tháng thường và năm nhuận, chống lập trùng cùng kỳ, cảnh báo diện tích không dương và tính nguyên tử giao dịch.

: Test case của use case UC-10 {#tbl:pl-c-tc-uc-10}

| Mã, loại | Căn cứ | Điều kiện ban đầu | Các bước và dữ liệu | Kết quả mong đợi | Kết quả lần chạy cuối |
|---|---|---|---|---|---|
| `TC-10-01`, Hợp lệ | `UC-10` luồng chính, `US-006` AC 1, `QT-02` | Đăng nhập Quản trị viên BQT hoặc Kế toán BQT; có 2 biểu phí bắt buộc đang bật (dịch vụ `5,000` VNĐ và quản lý `7,000` VNĐ/m²) và căn hộ `80.00` m². | Chọn kỳ `12/2026`, hạn nộp `31/12/2026` và xác nhận lập bảng kê; kiểm tra thêm trường hợp diện tích lẻ `75.33` m² và biên nhỏ nhất `0.01` m². | Tự động nhân diện tích thông thủy bằng `BigDecimal` làm tròn `HALF_UP` 2 chữ số thập phân (căn 80 m² ra `960,000` VNĐ), chỉ áp dụng biểu phí đang bật, tạo hóa đơn Chưa thanh toán và ghi nhật ký `GENERATE_MONTHLY`. | Đạt (23/12/2026) |
| `TC-10-02`, Biên lịch & bất biến | `UC-10` bước 4–5, `US-006` AC 2, `QT-02` | Có căn hộ hợp lệ và biểu phí đang bật. | Lập bảng kê không truyền hạn nộp cho tháng 2 năm thường `2026`, tháng 2 năm nhuận `2028` và tháng `4/2026`; sau khi lập hóa đơn, sửa đơn giá biểu phí rồi mở lại hóa đơn đã lập. | Hạn nộp mặc định lần lượt là `28/02/2026`, `29/02/2028` và `30/04/2026`; số tiền trên hóa đơn đã lập giữ nguyên bất biến theo bản chụp đơn giá tại thời điểm lập. | Đạt (23/12/2026) |
| `TC-10-03`, Ngoại lệ | `UC-10` nhánh `2a`, `US-006` | Hệ thống không có biểu phí bắt buộc nào đang bật, hoặc tác nhân gửi kỳ thu sai biên (`month=0`, `month=13`, `year=2019`, `actorId <= 0`). | Gọi lập bảng kê trong điều kiện thiếu biểu phí hoạt động và với từng tham số kỳ thu sai biên. | Dừng lập bảng kê ngay trước khi truy vấn căn hộ, báo thông tin cần bổ sung hoặc kỳ thu không hợp lệ và không tạo hóa đơn. | Đạt (23/12/2026) |
| `TC-10-04`, Bảo mật | `UC-10` bước 2, `NFR-02` | Đăng nhập tài khoản Thủ quỹ (`thuquy`) hoặc Cư dân. | Truy cập trang lập bảng kê tháng và gửi yêu cầu sinh hóa đơn. | Chặn truy cập với mã HTTP 403 và không phát sinh hóa đơn mới. | Đạt (23/12/2026) |
| `TC-10-05`, Biên dữ liệu | `UC-10` nhánh `3a`, `US-006` AC 3, `QT-02` | Trong tòa nhà có căn diện tích `null`, `0.00` m², `-10.00` m², căn vượt trần `DECIMAL(12,2)` và căn hợp lệ `50.00` m². | Thực hiện lập bảng kê cho kỳ `12/2026`. | Ghi cảnh báo cụ thể mã từng căn thiếu diện tích hợp lệ hoặc tràn giá trị, không lập hóa đơn cho các căn lỗi nhưng vẫn lập thành công hóa đơn cho căn hợp lệ. | Đạt (23/12/2026) |
| `TC-10-06`, Chống trùng kỳ | `UC-10` nhánh `3b`, `US-006` AC 2, `QT-03` | Kỳ `12/2026` đã lập hóa đơn cho 7 căn hộ. | Chạy lập bảng kê lần thứ hai cho chính kỳ `12/2026`, sau đó chạy lập bảng kê cho kỳ mới `01/2027`. | Lần lặp `12/2026` tạo `0` hóa đơn mới và bỏ qua đúng `7` căn đã có (lũy đẳng); kỳ `01/2027` lập bình thường cho cùng các căn hộ đó. | Đạt (23/12/2026) |
| `TC-10-07`, Nguyên tử & Đồng thời | `UC-10` nhánh `4a`, `QT-03`, `NFR-03` | Hai luồng song song cùng lập bảng kê một kỳ trên H2 (`BillingConcurrencyTest`), và tình huống lỗi khi ghi giao dịch lập bảng kê. | Kích hoạt hai luồng lập bảng kê đồng thời cùng kỳ và kiểm tra tổng số hóa đơn sinh ra trên mỗi căn hộ. | Giao dịch lỗi bị hoàn tác sạch; cơ chế đồng bộ bảo đảm mỗi căn hộ chỉ có tối đa đúng 1 hóa đơn bắt buộc cho cùng một kỳ thu. | Đạt (23/12/2026) |

: Ánh xạ độ phủ nhánh đặc tả của UC-10 {#tbl:pl-c-nhanh-uc-10}

| Nhánh trong đặc tả | Test case |
|---|---|
| Luồng chính (Bước 1 đến Bước 5) | `TC-10-01`, `TC-10-02`, `TC-10-04` |
| Nhánh `2a` (Kỳ thu không hợp lệ hoặc thiếu biểu phí đang bật) | `TC-10-03` |
| Nhánh `3a` (Căn thiếu diện tích, diện tích không dương hoặc tràn giới hạn) | `TC-10-05` |
| Nhánh `3b` (Căn hộ đã có hóa đơn cùng kỳ) | `TC-10-06` |
| Nhánh `4a` (Lỗi giao dịch hoặc tranh chấp đồng thời khi lập bảng kê) | `TC-10-07` |

### UC-11: Quản lý đợt vận động tự nguyện

Bảng \ref{tbl:pl-c-tc-uc-11} và Bảng \ref{tbl:pl-c-nhanh-uc-11} kiểm tra các luồng của `UC-11` (Bảng \ref{tbl:ch4-uc-quan-ly-dot-van-dong}) và `QT-04`, gồm sự độc lập của đợt vận động với biểu phí bắt buộc, khoảng ngày hiệu lực, gắn cờ quá hạn, đóng mở trạng thái cùng bảo mật RBAC và CSRF.

: Test case của use case UC-11 {#tbl:pl-c-tc-uc-11}

| Mã, loại | Căn cứ | Điều kiện ban đầu | Các bước và dữ liệu | Kết quả mong đợi | Kết quả lần chạy cuối |
|---|---|---|---|---|---|
| `TC-11-01`, Hợp lệ | `UC-11` luồng chính, `US-008` AC 1, `QT-04` | Đăng nhập Quản trị viên BQT hoặc Kế toán BQT. | Tạo đợt vận động Quỹ Khuyến học BlueMoon 2026 từ `01/12/2026` đến `31/12/2026`, mục tiêu `15,000,000` VNĐ; chỉnh sửa mục đích; tạo thêm đợt kết thúc trong ngày hôm nay và đợt quá ngày kết thúc. | Lưu đợt độc lập khỏi bảng biểu phí, tự sinh mã đợt, hiển thị tại danh sách quầy thu quỹ; chỉ gắn cảnh báo quá hạn cho đợt đang mở có ngày kết thúc trước ngày hôm nay, không cảnh báo khi kết thúc đúng hôm nay. | Đạt (23/12/2026) |
| `TC-11-02`, Bảo mật | `UC-11` nhánh `2a`, `US-SEC-01`, `NFR-02` | Đăng nhập Thủ quỹ (`thuquy`), Cư dân, tài khoản bị khóa hoặc phiên Kế toán bị hạ quyền; kiểm tra thêm gửi yêu cầu thiếu CSRF. | Truy cập danh sách, biểu mẫu tạo mới, sửa và chuyển trạng thái đợt vận động. | Từ chối toàn bộ thao tác trái quyền hoặc thiếu CSRF với mã HTTP 403 (kể cả khi gửi biểu mẫu thiếu dữ liệu) và không thay đổi dữ liệu quỹ. | Đạt (23/12/2026) |
| `TC-11-03`, Biên lỗi | `UC-11` nhánh `4a`, `US-008` AC 2, `QT-04` | Đang mở biểu mẫu tạo mới hoặc chỉnh sửa đợt vận động. | Gửi lần lượt dữ liệu sai: tên trống, tên chỉ gồm khoảng trắng Unicode, tên vượt 150 ký tự, thiếu ngày bắt đầu hoặc kết thúc, ngày kết thúc `09/12/2026` trước ngày bắt đầu `10/12/2026`, mục tiêu `-0.01` VNĐ và tổ chức tiếp nhận quá 200 ký tự. | Báo lỗi cụ thể tại từng trường vi phạm, giữ nguyên biểu mẫu và tuyệt đối không lưu đợt vận động sai biên vào cơ sở dữ liệu. | Đạt (23/12/2026) |
| `TC-11-04`, Chuyển trạng thái | `UC-11` nhánh `5a`, `US-008` AC 3, `QT-04` | Tồn tại đợt vận động đang mở (`ACTIVE`). | Chuyển đợt sang trạng thái Đã đóng (`CLOSED`), kiểm tra danh sách đợt tại quầy thu quỹ, sửa tên đợt khi đang đóng, sau đó mở lại (`ACTIVE`) và thử gửi lặp lại trạng thái hiện tại. | Đợt đã đóng giữ nguyên lịch sử và biến mất khỏi danh sách nhận đóng góp tại quầy; sửa thông tin đợt đã đóng vẫn giữ nguyên mã đợt và trạng thái Đã đóng; mở lại cho phép thu tiếp; gọi lặp cùng trạng thái bỏ qua ghi nhật ký thừa. | Đạt (23/12/2026) |
| `TC-11-05`, Ngoại lệ | `UC-11` bước 3–5, `US-008` | Đăng nhập Quản trị viên BQT. | Gửi yêu cầu sửa hoặc đổi trạng thái với mã đợt không tồn tại `999999`, trạng thái rỗng hoặc giá trị không thuộc danh mục `INVALID_STATUS`. | Trả mã lỗi HTTP 404 với mã đợt không tồn tại và HTTP 400 với giá trị trạng thái sai định dạng. | Đạt (23/12/2026) |
| `TC-11-06`, Bảo mật hiển thị | `UC-11` bước 5, `NFR-02` | Tạo đợt vận động chứa chuỗi mã kịch bản `<script>alert('xss')</script>` trong tên và mục đích; kiểm tra thêm trạng thái danh sách rỗng. | Mở màn hình danh sách và màn hình chỉnh sửa đợt vận động. | Thoát ký tự HTML an toàn không thực thi mã kịch bản và hiển thị thông báo rỗng thân thiện khi chưa có đợt vận động nào. | Đạt (23/12/2026) |

: Ánh xạ độ phủ nhánh đặc tả của UC-11 {#tbl:pl-c-nhanh-uc-11}

| Nhánh trong đặc tả | Test case |
|---|---|
| Luồng chính (Bước 1 đến Bước 5) | `TC-11-01`, `TC-11-05`, `TC-11-06` |
| Nhánh `2a` (Không có quyền quản lý đợt vận động) | `TC-11-02` |
| Nhánh `4a` (Tên trống, sai khoảng ngày hoặc mục tiêu âm) | `TC-11-03` |
| Nhánh `5a` (Chuyển đợt sang Đã đóng loại khỏi quầy thu và giữ nguyên lịch sử) | `TC-11-04` |

### UC-13: Đăng nhập và đổi mật khẩu

Đối chiếu đặc tả `UC-13` tại Bảng \ref{tbl:ch4-uc-xac-thuc-doi-mat-khau} thuộc Phụ lục \ref{sec:pl-b} cùng `QT-09`, `QT-10`, Bảng \ref{tbl:pl-c-tc-uc-13} và Bảng \ref{tbl:pl-c-nhanh-uc-13} ánh xạ đủ 9 đường cơ sở `BP1`–`BP9`, đường ngắn mạch `SC-D7a` của đồ thị CFG `AuthService.authenticate` và các ca biên quanh ngưỡng khóa 15 phút dùng đồng hồ cố định `Clock.fixed`.

: Test case của use case UC-13 {#tbl:pl-c-tc-uc-13}

| Mã, loại | Căn cứ | Điều kiện ban đầu | Các bước và dữ liệu | Kết quả mong đợi | Kết quả lần chạy cuối |
|---|---|---|---|---|---|
| `TC-13-01`, Hợp lệ (`BP1`) | `UC-13` luồng chính bước 1–3, `US-SEC-02`, `QT-10` | Có đủ 4 tài khoản đang hoạt động (`admin`, `ketoan`, `thuquy`, `resident`) kèm CSRF hợp lệ. | Đăng nhập đúng mật khẩu cho từng vai trò, kiểm tra trang đích sau đăng nhập và thực hiện đăng xuất. | Đặt lại bộ đếm sai về 0, ghi `LOGIN_SUCCESS`, chuyển hướng đúng trang đích theo vai trò (Thủ quỹ vào thẳng quầy thu có thanh đầu trang), đăng xuất về trang đăng nhập và chỉ sinh 1 thẻ ẩn `_csrf`. | Không đạt giao diện ở UAT Sprint 1 (`BUG-004` thiếu thanh đầu trang `/portal`, `BUG-005` lặp `_csrf`); Đạt sau vá (23/12/2026) |
| `TC-13-02`, Hộp trắng CFG (`BP2`, `BP3`, `BP4`) | `UC-13` nhánh `2a`, `US-SEC-02`, `NFR-02` | Hệ thống dùng `Clock.fixed`; tài khoản `unknown_test` không tồn tại. | Gửi lần lượt tên đăng nhập `null`, rỗng `""`, khoảng trắng `"   "`, ký tự tab, tên không tồn tại và tình huống bản ghi biến mất sau khi chiếm khóa ghi. | Trả trạng thái nội bộ `USER_NOT_FOUND`, ghi nhật ký thất bại không làm lộ tồn tại tài khoản và hiển thị thông báo thất bại chung trên giao diện. | Đạt (23/12/2026) |
| `TC-13-03`, Hộp trắng CFG (`BP8`, `SC-D7a`) | `UC-13` nhánh `2a`, `US-SEC-02`, `QT-10` | Tài khoản hoạt động có `failedAttempts = 0` đến `3`. | Gửi mật khẩu sai từ lần 1 đến lần 4 và trường hợp mật khẩu `null`; sau khi sai lần thứ 4, gửi đúng mật khẩu ở lần kế tiếp. | Lần sai thứ 1 đến thứ 4 tăng bộ đếm nhưng chưa khóa (`lockedUntil = null`); mật khẩu `null` không gọi BCrypt `matches`; nhập đúng sau 4 lần sai cho đăng nhập thành công và đặt lại bộ đếm về 0. | Đạt (23/12/2026) |
| `TC-13-04`, Hộp trắng CFG (`BP9`) | `UC-13` nhánh `2b`, `US-SEC-02`, `QT-10` | Tài khoản đang hoạt động đã sai liên tiếp 4 lần; mốc thời gian `Clock.fixed` là `04:30:00Z`. | Gửi mật khẩu sai lần thứ 5 liên tiếp (kiểm chứng cả trên unit test lẫn giao dịch lưu H2). | Chuyển trạng thái `LOCKED_NOW`, tăng bộ đếm lên 5, đặt `lockedUntil` bằng thời điểm hiện tại cộng 15 phút, ghi nhật ký thất bại và chỉ trả thông báo lỗi chung. | Đạt (23/12/2026) |
| `TC-13-05`, Hộp trắng CFG (`BP5`) | `UC-13` nhánh `2c`, `QT-09`, `NFR-02` | Tài khoản ở trạng thái vô hiệu hóa (`isActive = false`), gồm cả trường hợp đồng thời đang mang mốc `lockedUntil`. | Gửi đăng nhập bằng đúng mật khẩu của tài khoản bị vô hiệu hóa. | Ưu tiên kiểm tra và trả `DISABLED` trước khi xét hạn khóa hay gọi BCrypt `matches`, giữ nguyên `lockedUntil`, ghi nhật ký thất bại và chặn đăng nhập. | Đạt (23/12/2026) |
| `TC-13-06`, Biên khóa (`BP6`) | `UC-13` nhánh `2c`, `US-SEC-02`, `QT-10` | Tài khoản đang hoạt động bị khóa đến `lockedUntil`; mốc `Clock.fixed` ở giữa hạn khóa và đúng trước hạn khóa 1 giây (`lockedUntil - 1s`). | Gửi đúng mật khẩu khi còn trong hạn khóa và khi còn cách hạn mở khóa đúng 1 giây. | Chặn cả mật khẩu đúng với trạng thái `ACCOUNT_LOCKED`, giữ nguyên hạn khóa, không tăng hoặc xóa bộ đếm và ghi nhật ký thất bại. | Đạt (23/12/2026) |
| `TC-13-07`, Biên hết khóa (`BP7`) | `UC-13` nhánh `2d`, `US-SEC-02`, `QT-10` | Tài khoản bị khóa đến `lockedUntil`; thử tại đúng mốc `now == lockedUntil` và sau mốc khóa 1 giây (`lockedUntil + 1s`). | Tại hai mốc biên, thử hai kịch bản: gửi đúng mật khẩu và gửi sai mật khẩu. | Tự động xóa khóa và đặt bộ đếm về 0 trước khi kiểm tra: đúng mật khẩu thì đăng nhập thành công (`SUCCESS`), sai mật khẩu thì đếm lại từ `1` (`BAD_CREDENTIALS`). | Đạt (23/12/2026) |
| `TC-13-08`, Bảo mật & Biên IP | `UC-13` bước 1–2, `NFR-02` | Chưa đăng nhập; địa chỉ IP thử nghiệm dài 50 và 51 ký tự. | Gửi `POST /login` thiếu token CSRF; gọi xác thực với IP 51 ký tự và IP đúng 50 ký tự. | Chặn thiếu CSRF bằng mã HTTP 403; từ chối IP 51 ký tự trước khi chạm cơ sở dữ liệu và chấp nhận IP 50 ký tự. | Đạt (23/12/2026) |
| `TC-13-09`, Hợp lệ | `UC-13` luồng chính bước 4–5, `US-SEC-02`, `QT-10` | Người dùng đã đăng nhập (kiểm tra trên cả Quản trị viên và Thủ quỹ). | Mở màn hình đổi mật khẩu, nhập đúng mật khẩu hiện tại, mật khẩu mới `Changed@123` (từ 8 ký tự trở lên) và xác nhận khớp. | Băm mật khẩu mới bằng BCrypt, lưu thay đổi, ghi nhật ký kiểm toán và chuyển hướng thành công. | Đạt (23/12/2026) |
| `TC-13-10`, Ngoại lệ | `UC-13` nhánh `5a`, `US-SEC-02`, `QT-10` | Người dùng đã đăng nhập đang mở màn hình đổi mật khẩu. | Gửi lần lượt mật khẩu hiện tại sai, mật khẩu mới dưới 8 ký tự và xác nhận mật khẩu mới không khớp. | Hiển thị thông báo lỗi tiếng Việt (mật khẩu hiện tại không đúng hoặc độ dài không đạt) và giữ nguyên mật khẩu cũ. | Đạt (23/12/2026) |

: Ánh xạ độ phủ nhánh đặc tả và CFG của UC-13 {#tbl:pl-c-nhanh-uc-13}

| Nhánh trong đặc tả | Test case |
|---|---|
| Luồng chính đăng nhập (`BP1`, Bước 1 đến Bước 3) và đổi mật khẩu (Bước 4 đến Bước 5) | `TC-13-01`, `TC-13-08`, `TC-13-09` |
| Nhánh `2a`: sai mật khẩu lần 1–4, mật khẩu rỗng hoặc tài khoản không tồn tại (`BP2`–`BP4`, `BP8`, `SC-D7a`) | `TC-13-02`, `TC-13-03` |
| Nhánh `2b` (Sai mật khẩu lần thứ 5 liên tiếp khóa 15 phút; `BP9`) | `TC-13-04` |
| Nhánh `2c` (Tài khoản vô hiệu hóa hoặc còn trong hạn khóa; `BP5`, `BP6`) | `TC-13-05`, `TC-13-06` |
| Nhánh `2d` (Đã tới hoặc qua hạn khóa 15 phút; `BP7`) | `TC-13-07` |
| Nhánh `5a` (Sai mật khẩu hiện tại, dưới 8 ký tự hoặc không khớp) | `TC-13-10` |

### UC-B01: Cập nhật hồ sơ chủ hộ dùng chung

Các ca kiểm thử của `UC-B01` tại Bảng \ref{tbl:pl-c-tc-uc-b01} và ánh xạ nhánh tại Bảng \ref{tbl:pl-c-nhanh-uc-b01} đối chiếu Bảng \ref{tbl:pl-b-uc-cap-nhat-ho-so-chu-ho} thuộc Phụ lục \ref{sec:pl-b}, kiểm tra cập nhật hồ sơ dùng chung, ghi đồng bộ lịch sử bất biến, bỏ qua lịch sử khi dữ liệu không đổi, chặn trùng CCCD (`QT-07`) và chống ghi đè phiên cũ.

: Test case của use case UC-B01 {#tbl:pl-c-tc-uc-b01}

| Mã, loại | Căn cứ | Điều kiện ban đầu | Các bước và dữ liệu | Kết quả mong đợi | Kết quả lần chạy cuối |
|---|---|---|---|---|---|
| `TC-B01-01`, Hợp lệ | `UC-B01` luồng chính, `US-001` AC 3–4, `QT-07` | Đăng nhập Quản trị viên BQT hoặc Kế toán BQT; căn hộ đã có hộ hoạt động gắn chủ hộ hiện tại. | Mở biểu mẫu sửa hồ sơ chủ hộ, cập nhật họ tên mới kèm chuẩn hóa khoảng trắng và email chữ thường, giữ đúng mã chủ hộ dự kiến và nhấn Lưu. | Cập nhật hồ sơ cá nhân dùng chung, thêm bản ghi lịch sử loại `PROFILE_UPDATED` chứa bản chụp trước và sau cho mọi hộ tham chiếu cùng chủ hộ, giữ nguyên các bản chụp cũ và ghi nhật ký kiểm toán. | Đạt (23/12/2026) |
| `TC-B01-02`, Bảo mật & Ngoại lệ | `UC-B01` nhánh `2a`, `2b`, `NFR-02` | Đăng nhập Thủ quỹ hoặc tài khoản bị khóa; ngoài ra thử mở mã căn hộ `99999` không tồn tại bằng Quản trị viên. | Gửi yêu cầu mở và lưu sửa hồ sơ chủ hộ bằng quyền Thủ quỹ và với mã căn không tồn tại. | Chặn Thủ quỹ với mã HTTP 403; báo lỗi không tìm thấy căn hộ với mã không tồn tại và giữ nguyên dữ liệu. | Đạt (23/12/2026) |
| `TC-B01-03`, Biên lỗi | `UC-B01` nhánh `4a`, `QT-07` | Đang mở biểu mẫu sửa hồ sơ chủ hộ của căn hộ có hộ hoạt động. | Gửi họ tên trống, CCCD không đủ 12 chữ số, SĐT không đủ 10 chữ số hoặc email sai định dạng. | Chặn lưu, giữ dữ liệu đang nhập và hiển thị thông báo lỗi cụ thể cạnh từng trường vi phạm. | Đạt (23/12/2026) |
| `TC-B01-04`, Ngoại lệ | `UC-B01` nhánh `5a`, `US-001` | Căn hộ đã tồn tại nhưng chưa có hộ gia đình đang hoạt động. | Gửi yêu cầu cập nhật hồ sơ chủ hộ tới đường dẫn sửa hồ sơ của căn hộ đó. | Chặn lưu, hoàn tác giao dịch và hiển thị thông báo căn hộ chưa có hộ gia đình đang hoạt động. | Đạt (23/12/2026) |
| `TC-B01-05`, Đồng thời | `UC-B01` nhánh `5b`, `NFR-03` | Phiên khác vừa thay chủ hộ khiến mã chủ hộ dự kiến trong biểu mẫu không còn khớp chủ hộ hiện hành. | Gửi yêu cầu cập nhật hồ sơ chủ hộ kèm mã chủ hộ dự kiến cũ. | Chặn ghi đè dữ liệu từ phiên cũ, hoàn tác giao dịch và yêu cầu tải lại trang trước khi thao tác lại. | Đạt (23/12/2026) |
| `TC-B01-06`, Toàn vẹn | `UC-B01` nhánh `6a`, `QT-07` | Tồn tại một cá nhân khác trong hệ thống đang mang số CCCD `00000000xxxx`. | Cập nhật số CCCD của chủ hộ hiện hành sang đúng số CCCD của cá nhân khác đó. | Chặn lưu, hoàn tác giao dịch, thông báo số CCCD đã thuộc về một hồ sơ khác và giữ nguyên CCCD cũ. | Đạt (23/12/2026) |
| `TC-B01-07`, Tối ưu lịch sử | `UC-B01` nhánh `6b`, `US-001` AC 4 | Căn hộ có chủ hộ hiện hành với 1 bản ghi lịch sử ban đầu. | Gửi yêu cầu sửa hồ sơ chủ hộ với toàn bộ thông tin giống hệt bản chụp hiện tại sau khi cắt khoảng trắng thừa. | Chuyển hướng thành công nhưng bỏ qua việc chèn bản ghi lịch sử và nhật ký kiểm toán dư thừa (số dòng lịch sử giữ nguyên bằng 1). | Đạt (23/12/2026) |
| `TC-B01-08`, Nguyên tử | `UC-B01` nhánh `7a`, `NFR-03` | Mô phỏng lỗi ngoại lệ khi ghi `audit_logs` trong luồng `updateProfile` (và ràng buộc email khi chủ hộ gắn tài khoản). | Gửi cập nhật hợp lệ cho chủ hộ trong điều kiện bước ghi nhật ký kiểm toán ném ngoại lệ. | Hoàn tác toàn bộ giao dịch, khôi phục nguyên vẹn họ tên, CCCD, SĐT, email cũ của chủ hộ và không thêm bản ghi lịch sử. | Đạt (23/12/2026) |

: Ánh xạ độ phủ nhánh đặc tả của UC-B01 {#tbl:pl-c-nhanh-uc-b01}

| Nhánh trong đặc tả | Test case |
|---|---|
| Luồng chính (Bước 1 đến Bước 8) | `TC-B01-01` |
| Nhánh `2a`, `2b` (Không đủ quyền hoặc mã căn hộ không tồn tại) | `TC-B01-02` |
| Nhánh `4a` (Thiếu trường hoặc sai định dạng họ tên, CCCD, SĐT, email) | `TC-B01-03` |
| Nhánh `5a` (Căn hộ chưa có hộ gia đình đang hoạt động) | `TC-B01-04` |
| Nhánh `5b` (Mã chủ hộ dự kiến lệch do phiên khác vừa thay đổi chủ hộ) | `TC-B01-05` |
| Nhánh `6a` (Số CCCD mới trùng với hồ sơ cá nhân khác) | `TC-B01-06` |
| Nhánh `6b` (Dữ liệu sau chuẩn hóa không đổi nên bỏ qua ghi lịch sử) | `TC-B01-07` |
| Nhánh `7a` (Vi phạm ràng buộc tài khoản hoặc lỗi giao dịch hoàn tác toàn bộ) | `TC-B01-08` |

### UC-B02: Quản lý giấy tờ đính kèm hồ sơ nhân khẩu

Bảng \ref{tbl:pl-c-tc-uc-b02} và Bảng \ref{tbl:pl-c-nhanh-uc-b02} kiểm chứng đặc tả `UC-B02` tại Bảng \ref{tbl:pl-b-uc-giay-to-dinh-kem-nhan-khau} thuộc Phụ lục \ref{sec:pl-b} về biên dung lượng 5 MB (5,242,880 byte), chữ ký nhị phân cho JPEG, PNG, WEBP và PDF, làm sạch đường dẫn, dọn tệp rác khi lỗi cơ sở dữ liệu và chống truy cập chéo (IDOR).

: Test case của use case UC-B02 {#tbl:pl-c-tc-uc-b02}

| Mã, loại | Căn cứ | Điều kiện ban đầu | Các bước và dữ liệu | Kết quả mong đợi | Kết quả lần chạy cuối |
|---|---|---|---|---|---|
| `TC-B02-01`, Hợp lệ & Biên 5 MB | `UC-B02` luồng chính, `US-002` AC 4 | Đăng nhập Quản trị viên BQT hoặc Kế toán BQT; hồ sơ nhân khẩu đã tồn tại. | Tải lên lần lượt tệp PDF đúng biên 5,242,880 byte (5 MB), ảnh JPEG (cả `image/jpg`), PNG (79 byte) và WEBP đúng chữ ký nhị phân; mở xem trước trực tiếp (`inline`) và tải xuống (`attachment`). | Lưu tệp bằng tên ngẫu nhiên UUID, ghi metadata cùng `UPLOAD_RESIDENT_DOCUMENT`, hiển thị dung lượng tệp nhỏ gọn dưới dạng `< 1 KB` (không hiện `0 KB`), xem trước và tải xuống đúng nội dung cùng kiểu MIME. | Không đạt hiển thị tệp nhỏ ở UAT Sprint 2 (`BUG-010`, hiện `0 KB`); Đạt sau vá (23/12/2026) |
| `TC-B02-02`, Bảo mật | `UC-B02` nhánh `2a`, `NFR-02` | Đăng nhập Thủ quỹ, Cư dân, tài khoản bị khóa hoặc gửi biểu mẫu tải tệp thiếu CSRF. | Truy cập danh sách, tải lên, xem trước và tải xuống giấy tờ đính kèm trái quyền hoặc thiếu CSRF. | Chặn truy cập với mã HTTP 403 và không ghi tệp hay tiết lộ tài liệu đính kèm. | Đạt (23/12/2026) |
| `TC-B02-03`, Ngoại lệ | `UC-B02` nhánh `2b`, `US-002` | Đăng nhập Quản trị viên BQT; mã nhân khẩu `999` không tồn tại. | Gọi tải danh sách giấy tờ hoặc tải tệp lên cho mã nhân khẩu `999`. | Báo lỗi không tìm thấy hồ sơ nhân khẩu và không ghi tệp. | Đạt (23/12/2026) |
| `TC-B02-04`, Biên quá cỡ | `UC-B02` nhánh `4a`, `US-002` AC 4 | Đang mở hồ sơ nhân khẩu; chuẩn bị tệp PDF vượt ngưỡng 5,242,881 byte và tệp 5.3 MB bỏ qua kiểm tra trình duyệt. | Gửi yêu cầu tải lên tệp vượt quá 5 MB qua cả tầng dịch vụ và bộ lọc multipart trước CSRF. | Chặn tải lên sớm, chuyển hướng về trang sửa nhân khẩu kèm thông báo flash tiếng Việt vượt quá 5 MB (không trả HTTP 413 thô) và không tạo bản ghi. | Không đạt ở UAT Sprint 2 (`BUG-010`, trả HTTP 413 thô); Đạt sau thêm bộ lọc sớm (23/12/2026) |
| `TC-B02-05`, Biên lỗi | `UC-B02` nhánh `4b`, `US-002` AC 4 | Đang mở hồ sơ nhân khẩu hợp lệ. | Gửi yêu cầu tải lên khi chưa chọn loại giấy tờ (`null`) hoặc đính kèm tệp rỗng `0` byte. | Chặn tải lên và thông báo yêu cầu chọn đầy đủ loại giấy tờ cùng tệp không rỗng. | Đạt (23/12/2026) |
| `TC-B02-06`, Bảo mật chữ ký | `UC-B02` nhánh `5a`, `US-002` AC 4, `NFR-02` | Chuẩn bị tệp `.exe`, tệp `.txt` và tệp HTML giả mạo đuôi `.pdf` (`<html>not-pdf</html>`). | Gửi tải lên từng tệp không thuộc danh sách MIME cho phép hoặc có chữ ký nhị phân sai định dạng. | Từ chối tệp giả mạo, không ghi xuống ổ đĩa, không lưu metadata và báo lỗi định dạng hoặc nội dung tệp không hợp lệ. | Đạt (23/12/2026) |
| `TC-B02-07`, An toàn đường dẫn | `UC-B02` nhánh `6a`, `NFR-02` | Chuẩn bị tệp PDF hợp lệ mang tên gốc chứa chuỗi vượt đường dẫn `../../hop-dong-thue.pdf`. | Tải tệp lên hồ sơ nhân khẩu và kiểm tra tên gốc đã lưu cùng tên tệp vật lý trên đĩa. | Tự động loại bỏ phần đường dẫn thành `hop-dong-thue.pdf`, lưu trên đĩa bằng tên ngẫu nhiên dạng UUID nằm trong thư mục quy định. | Đạt (23/12/2026) |
| `TC-B02-08`, Dọn tệp & Rollback | `UC-B02` nhánh `6b`, `7a`, `NFR-03` | Mô phỏng lỗi cơ sở dữ liệu khi lưu `resident_documents` sau khi đã ghi tệp PNG hợp lệ xuống thư mục tạm `@TempDir`. | Gọi tải lên giấy tờ hợp lệ trong điều kiện bước lưu metadata ném ngoại lệ; kiểm tra thêm IP vượt 50 ký tự. | Tự động xóa sạch tệp vật lý vừa ghi trong khối xử lý ngoại lệ (0 tệp rác trên đĩa), hoàn tác giao dịch và báo lỗi tải tệp thất bại. | Đạt (23/12/2026) |
| `TC-B02-09`, Chống IDOR & Mất tệp | `UC-B02` nhánh `8a`, `8b`, `NFR-02` | Nhân khẩu A sở hữu tài liệu `docId=101`; nhân khẩu B không sở hữu; ngoài ra có metadata trỏ tới tệp vật lý bị xóa khỏi đĩa. | Gọi tải xuống `docId=101` qua đường dẫn của nhân khẩu B, và gọi tải tài liệu đã mất tệp vật lý. | Chặn truy cập chéo IDOR với lỗi HTTP 400 và báo lỗi không tìm thấy tệp khi tệp vật lý không còn tồn tại trên máy chủ. | Đạt (23/12/2026) |

: Ánh xạ độ phủ nhánh đặc tả của UC-B02 {#tbl:pl-c-nhanh-uc-b02}

| Nhánh trong đặc tả | Test case |
|---|---|
| Luồng chính (Bước 1 đến Bước 8) | `TC-B02-01` |
| Nhánh `2a` (Không đủ quyền hoặc thiếu CSRF) | `TC-B02-02` |
| Nhánh `2b` (Mã nhân khẩu không tồn tại) | `TC-B02-03` |
| Nhánh `4a` (Dung lượng tệp vượt 5 MB tại bộ lọc sớm và tầng dịch vụ) | `TC-B02-04` |
| Nhánh `4b` (Thiếu loại giấy tờ hoặc tệp rỗng 0 byte) | `TC-B02-05` |
| Nhánh `5a` (Sai kiểu MIME hoặc giả mạo chữ ký nhị phân đầu tệp) | `TC-B02-06` |
| Nhánh `6a` (Tên tệp gốc chứa ký tự vượt đường dẫn hoặc ký tự điều khiển) | `TC-B02-07` |
| Nhánh `6b`, `7a` (Lỗi đĩa hoặc lỗi lưu cơ sở dữ liệu kèm tự động xóa tệp rác) | `TC-B02-08` |
| Nhánh `8a`, `8b` (Chống truy cập chéo IDOR và tệp vật lý không còn khả dụng) | `TC-B02-09` |

### UC-B03: Tra cứu nhanh và lọc danh sách nhân khẩu

Đối chiếu đặc tả `UC-B03` tại Bảng \ref{tbl:pl-b-uc-tra-cuu-loc-nhan-khau} thuộc Phụ lục \ref{sec:pl-b}, Bảng \ref{tbl:pl-c-tc-uc-b03} và Bảng \ref{tbl:pl-c-nhanh-uc-b03} xác minh lọc đa tiêu chí, phân loại trạng thái cư trú (`QT-06`), biên khoảng tầng, tự động tính tuổi cùng phân nhóm tuổi và đếm số giấy tờ đính kèm theo lô.

: Test case của use case UC-B03 {#tbl:pl-c-tc-uc-b03}

| Mã, loại | Căn cứ | Điều kiện ban đầu | Các bước và dữ liệu | Kết quả mong đợi | Kết quả lần chạy cuối |
|---|---|---|---|---|---|
| `TC-B03-01`, Hợp lệ | `UC-B03` luồng chính, `US-004` AC 1, `QT-06` | Đăng nhập Quản trị viên BQT hoặc Kế toán BQT; có cư dân tầng 12 ở trạng thái Tạm trú và cư dân tầng 20 ở trạng thái Thường trú kèm giấy tờ đính kèm. | Nhập bộ lọc kết hợp tầng `10` đến `15`, mã căn nhập chữ thường có khoảng trắng, trạng thái Tạm trú và từ khóa Hoàng Nam, sau đó chọn Lọc danh sách. | Chuẩn hóa mã căn chữ hoa, trả đúng nhân khẩu khớp mọi tiêu chí, hiển thị tóm tắt bộ lọc cùng cột Độ tuổi kèm phân nhóm tuổi tự động và tổng hợp số giấy tờ bằng một truy vấn đếm gộp theo lô. | Không đạt hiển thị tuổi ở UAT Sprint 2 (`BUG-009`, thiếu cột Độ tuổi); Đạt sau vá (23/12/2026) |
| `TC-B03-02`, Bảo mật | `UC-B03` nhánh `2a`, `NFR-02` | Đăng nhập Thủ quỹ, Cư dân, tài khoản Quản trị viên bị vô hiệu hóa hoặc chưa đăng nhập. | Truy cập màn hình danh sách và tìm kiếm nhân khẩu. | Chặn tài khoản không đủ quyền hoặc bị khóa bằng mã HTTP 403 và chuyển hướng người chưa đăng nhập về trang đăng nhập. | Đạt (23/12/2026) |
| `TC-B03-03`, Mặc định | `UC-B03` nhánh `3a`, `US-004` AC 1 | Đang ở màn hình Quản lý nhân khẩu đã áp dụng bộ lọc trước đó. | Để trống toàn bộ tiêu chí lọc hoặc bấm nút Xóa bộ lọc. | Khôi phục bộ lọc mặc định, nạp toàn bộ danh sách nhân khẩu sắp xếp theo tầng, mã căn, mã nhân khẩu và hiển thị nhãn Tất cả căn hộ. | Đạt (23/12/2026) |
| `TC-B03-04`, Biên lỗi | `UC-B03` nhánh `4a`, `US-004` AC 1 | Đang mở màn hình lọc danh sách nhân khẩu. | Gửi tầng ngoài khoảng `1` đến `30`, mã căn vượt 20 ký tự, từ khóa vượt 100 ký tự hoặc giá trị trạng thái cư trú không hợp lệ. | Không gọi truy vấn tìm kiếm xuống tầng dịch vụ, trả danh sách rỗng và hiển thị cảnh báo dữ liệu lọc không hợp lệ ngay trên biểu mẫu. | Đạt (23/12/2026) |
| `TC-B03-05`, Biên ngược | `UC-B03` nhánh `5a`, `US-004` AC 1 | Đang mở màn hình lọc danh sách nhân khẩu. | Nhập tầng bắt đầu lớn hơn tầng kết thúc (`minFloor=12, maxFloor=6` hoặc `20 > 10`) và bấm Lọc danh sách. | Chặn truy vấn tại tầng dịch vụ, trả danh sách kết quả rỗng và hiển thị rõ khối thông báo lỗi toàn cục Dữ liệu lọc không hợp lệ trên giao diện. | Không đạt giao diện ở UAT Sprint 2 (`BUG-007`, thiếu khối lỗi toàn cục); Đạt sau vá (23/12/2026) |
| `TC-B03-06`, Biên rỗng | `UC-B03` nhánh `6a`, `US-004` AC 1 | Bộ lọc hợp lệ với từ khóa `KHONG_TON_TAI_999` không khớp nhân khẩu nào. | Áp dụng bộ lọc và kiểm tra màn hình kết quả cùng truy vấn đếm tệp theo lô. | Bỏ qua truy vấn đếm giấy tờ theo lô, hiển thị tổng `0` nhân khẩu và trạng thái rỗng kèm tùy chọn xem toàn bộ nhân khẩu. | Đạt (23/12/2026) |
| `TC-B03-07`, Biên ngày sinh | `UC-B03` nhánh `7a`, `US-002`, `US-004` | Có nhân khẩu chưa khai báo ngày sinh (`null`) cùng các nhân khẩu thuộc nhóm dưới 15 tuổi, 15 đến 59 tuổi và từ 60 tuổi trở lên. | Mở danh sách nhân khẩu và kiểm tra cột số tuổi cùng nhãn phân nhóm tuổi. | Tự động phân đúng ba nhóm Trẻ em, Độ tuổi lao động, Người cao tuổi theo múi giờ Việt Nam; hồ sơ thiếu ngày sinh hiển thị ký hiệu trống và nhóm tuổi Chưa rõ không làm gián đoạn danh sách. | Đạt (23/12/2026) |

: Ánh xạ độ phủ nhánh đặc tả của UC-B03 {#tbl:pl-c-nhanh-uc-b03}

| Nhánh trong đặc tả | Test case |
|---|---|
| Luồng chính (Bước 1 đến Bước 7) | `TC-B03-01` |
| Nhánh `2a` (Không đủ quyền hoặc tài khoản bị khóa) | `TC-B03-02` |
| Nhánh `3a` (Để trống bộ lọc hoặc chọn Xóa bộ lọc) | `TC-B03-03` |
| Nhánh `4a` (Tầng ngoài 1–30, mã căn hoặc từ khóa quá dài, trạng thái sai) | `TC-B03-04` |
| Nhánh `5a` (Tầng bắt đầu lớn hơn tầng kết thúc) | `TC-B03-05` |
| Nhánh `6a` (Không có nhân khẩu khớp bộ lọc) | `TC-B03-06` |
| Nhánh `7a` (Hồ sơ chưa có ngày sinh hoặc ngày sinh không hợp lệ gán nhóm Chưa rõ) | `TC-B03-07` |
