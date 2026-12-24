<!--
Người viết: Phạm Nam Khánh | Rà soát: Nguyễn Hợp Huy | Hạn: 23/12 10:00 (C3) | Đầu vào: C1 | Đầu ra: C3, Ch4.1–4.2
Nguồn tái sử dụng trong repo:
  - docs/02_design_and_architecture/SRS.md
  - docs/01_requirements_and_planning/05_chi_tiet_us_va_acceptance_criteria.md
  - docs/04_final_report/chapters/04b_dac_ta_uc_huy.md
  - docs/04_final_report/chapters/04c_dac_ta_uc_qt_nfr_hoa.md
  - docs/04_final_report/appendices/pl_b_01_hoa.md
  - docs/04_final_report/appendices/pl_b_02_huy.md
Hướng dẫn của template:
  - Dung lượng gợi ý: 8-10 trang. Mô tả hệ thống làm gì, chưa nói làm bằng cách nào. Use case ngoài nghiệp vụ chính đặt ở Phụ lục B.
Trạng thái: Chờ rà soát
-->

# ĐẶC TẢ YÊU CẦU {#sec:ch4}

Chương này đặc tả các tác nhân tương tác trực tiếp với hệ thống quản lý chung cư BlueMoon, danh mục use case ở phạm vi phát hành `v1.0`, biểu đồ use case tổng quan và biểu đồ phân rã nghiệp vụ tài chính. Nội dung tập trung mô tả những gì hệ thống cần thực hiện theo các yêu cầu nghiệp vụ và quy định pháp lý đã chuẩn hóa, chưa đi vào chi tiết cài đặt kỹ thuật.

## Tác nhân và use case

Hệ thống áp dụng cơ chế kiểm soát truy cập theo vai trò với bốn tác nhân tương tác trực tiếp, phản ánh đúng cơ cấu vận hành của Ban Quản trị (BQT) chung cư BlueMoon tại ngã tư Văn Phú. Toàn bộ chức năng nghiệp vụ trong phiên bản `v1.0` phục vụ ba vai trò cán bộ quản lý nội bộ; vai trò cư dân hiện chỉ dừng ở mức cổng thông tin đăng nhập, đổi mật khẩu cá nhân và đăng xuất, làm tiền đề cho giai đoạn mở rộng ở phiên bản `v2.0`. Danh sách tác nhân và mục đích sử dụng hệ thống được trình bày tại Bảng \ref{tbl:ch4-danh-sach-tac-nhan}.

: Danh sách tác nhân {#tbl:ch4-danh-sach-tac-nhan}

| STT | Tác nhân | Mô tả | Mục đích sử dụng hệ thống |
|---|---|---|---|
| 1 | Quản trị viên BQT (`ROLE_ADMIN`) | Thành viên Ban Quản trị giữ quyền quản trị cao nhất trên hệ thống. | Quản lý tài khoản cán bộ và phân quyền vai trò; thực hiện toàn bộ nghiệp vụ quản lý căn hộ, chủ hộ, nhân khẩu, biểu phí, bảng kê tháng, thu phí tại quầy, quỹ tự nguyện và xem xuất mọi báo cáo quản trị. |
| 2 | Kế toán BQT (`ROLE_ACCOUNTANT`) | Cán bộ kế toán phụ trách dữ liệu hộ dân, công nợ và tổng hợp tài chính. | Quản lý danh mục căn hộ, chủ hộ, nhân khẩu và biến động cư trú; cấu hình biểu phí bắt buộc; lập bảng kê tháng; quản lý đợt vận động quỹ; thu tiền khi kiêm nhiệm tại quầy và kết xuất báo cáo nhân khẩu, nợ phí, quỹ tự nguyện. Không có quyền quản trị tài khoản hệ thống. |
| 3 | Thủ quỹ (`ROLE_CASHIER`) | Cán bộ thu ngân trực tiếp làm việc tại quầy tiếp dân của văn phòng Ban Quản trị. | Tra cứu nhanh hóa đơn bắt buộc theo mã căn, xác nhận thu tiền, gạch nợ và in phiếu thu PDF; tiếp nhận khoản đóng góp quỹ tự nguyện từ 0 VNĐ và cấp phiếu xác nhận ủng hộ PDF độc lập. Không được truy cập màn hình cấu hình và báo cáo quản trị. |
| 4 | Người dùng có tài khoản được cấp (`ROLE_RESIDENT` và cán bộ BQT) | Chủ thể sở hữu tài khoản hợp lệ trên hệ thống, bao gồm cán bộ BQT và tài khoản cư dân ở mức cổng tối thiểu. | Đăng nhập vào đúng khu vực theo vai trò được cấp, tự đổi mật khẩu cá nhân định kỳ và đăng xuất an toàn. |

Từ 13 User Story thuộc phạm vi `v1.0`, hệ thống được chuẩn hóa thành 12 use case nghiệp vụ chính (`UC-01` đến `UC-12`) đặc tả chi tiết trong chương này và 4 use case hỗ trợ, bổ trợ (`UC-13`, `UC-B01` đến `UC-B03`) trình bày tại Phụ lục \ref{sec:pl-b}. Mỗi use case thể hiện một mục đích nghiệp vụ trọn vẹn, gắn với ít nhất một User Story và tuân thủ bốn bất biến nghiệp vụ của dự án. Danh sách đầy đủ các use case được tổng hợp tại Bảng \ref{tbl:ch4-danh-sach-use-case}.

: Danh sách use case {#tbl:ch4-danh-sach-use-case}

| Mã | Tên use case | Mô tả ngắn | Tác nhân chính | User story | Độ phức tạp |
|---|---|---|---|---|---|
| `UC-01` | Thêm mới và cập nhật thông tin căn hộ | Quản lý danh mục căn hộ 30 tầng với diện tích thông thủy dương và chặn trùng mã căn. | Quản trị viên BQT, Kế toán BQT | `US-001` | Trung bình |
| `UC-02` | Gán và thay đổi chủ hộ của căn hộ | Gắn hoặc thay thế chủ hộ đại diện theo CCCD 12 chữ số và lưu bản chụp lịch sử bất biến. | Quản trị viên BQT, Kế toán BQT | `US-001` | Cao |
| `UC-03` | Thêm mới nhân khẩu và quản lý biến động cư trú | Quản lý thành viên cư trú, chặn trùng CCCD toàn tòa nhà và ràng buộc thời hạn Tạm trú, Tạm vắng. | Quản trị viên BQT, Kế toán BQT | `US-002`, `US-003` | Cao |
| `UC-04` | Thu tiền, gạch nợ hóa đơn bắt buộc và in phiếu thu PDF | Tra cứu nợ theo căn hộ, gạch nợ giao dịch có khóa lạc quan chống thu trùng và xuất phiếu thu PDF. | Thủ quỹ, Kế toán BQT, Quản trị viên BQT | `US-007` | Cao |
| `UC-05` | Tổng hợp và xuất báo cáo quỹ tự nguyện công khai | Thống kê thu quỹ tự nguyện và xuất Excel, PDF kèm chế độ công khai sảnh ẩn CCCD và số điện thoại. | Quản trị viên BQT, Kế toán BQT | `US-010` | Cao |
| `UC-06` | Tra cứu lịch sử thanh toán và xuất báo cáo nợ phí bắt buộc | Theo dõi công nợ phí bắt buộc theo kỳ, tra cứu lịch sử theo mã căn và xuất Excel, PDF tách biệt quỹ tự nguyện. | Quản trị viên BQT, Kế toán BQT | `US-011` | Trung bình |
| `UC-07` | Quản lý tài khoản Ban Quản trị | Tạo mới, cập nhật vai trò và kích hoạt hoặc vô hiệu hóa tài khoản cán bộ quản lý. | Quản trị viên BQT | `US-SEC-01` | Trung bình |
| `UC-08` | Xuất báo cáo cư dân | Kết xuất danh sách nhân khẩu theo bộ lọc hiện hành ra tệp Excel và PDF hành chính có dấu tiếng Việt. | Quản trị viên BQT, Kế toán BQT | `US-004` | Trung bình |
| `UC-09` | Cấu hình biểu phí bắt buộc | Thiết lập, sửa đổi và bật tắt đơn giá phí dịch vụ và phí quản lý theo khung Thông tư 02/2016/TT-BXD. | Quản trị viên BQT, Kế toán BQT | `US-005` | Trung bình |
| `UC-10` | Lập hóa đơn phí bắt buộc theo tháng | Tự động nhân diện tích thông thủy với đơn giá đang áp dụng để sinh bảng kê bất biến theo kỳ. | Quản trị viên BQT, Kế toán BQT | `US-006` | Cao |
| `UC-11` | Quản lý đợt vận động tự nguyện | Khởi tạo, chỉnh sửa thông tin và đóng mở trạng thái các đợt quyên góp theo Nghị định 93/2021/NĐ-CP. | Quản trị viên BQT, Kế toán BQT | `US-008` | Thấp |
| `UC-12` | Ghi nhận đóng góp tự nguyện và xuất phiếu xác nhận | Tiếp nhận khoản đóng góp tùy tâm từ 0 VNĐ cho đợt đang mở và cấp phiếu xác nhận PDF tách biệt hóa đơn bắt buộc. | Thủ quỹ, Kế toán BQT, Quản trị viên BQT | `US-009` | Cao |
| `UC-13` | Đăng nhập và đổi mật khẩu | Xác thực phiên theo vai trò, khóa 15 phút sau lần nhập sai thứ 5 liên tiếp và hỗ trợ đổi mật khẩu cá nhân. | Người dùng có tài khoản được cấp | `US-SEC-02` | Trung bình |
| `UC-B01` | Cập nhật hồ sơ chủ hộ dùng chung | Chỉnh sửa thông tin cá nhân dùng chung của chủ hộ và tự động lưu bản chụp lịch sử cho mọi hộ liên quan. | Quản trị viên BQT, Kế toán BQT | `US-001` | Trung bình |
| `UC-B02` | Quản lý giấy tờ đính kèm hồ sơ nhân khẩu | Tải lên, xem trước và tải xuống ảnh hoặc PDF minh chứng cư trú tối đa 5 MB có kiểm tra chữ ký nhị phân. | Quản trị viên BQT, Kế toán BQT | `US-002` | Trung bình |
| `UC-B03` | Tra cứu nhanh và lọc danh sách nhân khẩu | Lọc nhân khẩu theo khoảng tầng, mã căn, trạng thái cư trú, từ khóa kèm tự động phân nhóm độ tuổi. | Quản trị viên BQT, Kế toán BQT | `US-004` | Thấp |

## Biểu đồ use case

### Biểu đồ use case tổng quan

Biểu đồ use case tổng quan tại Hình \ref{fig:ch4-bieu-do-use-case-tong-quan} minh họa ranh giới hệ thống BlueMoon BFMS và phạm vi tương tác hai chiều của từng vai trò theo chuẩn UML 2.5. Toàn bộ bốn tác nhân chính được bố trí bên trái theo chuỗi kế thừa quyền hạn từ Người dùng có tài khoản lên Thủ quỹ, Kế toán BQT và Quản trị viên BQT, song song với năm nhóm chức năng tương ứng bên trong hệ thống để tránh cắt chéo đường nối. Trong nhóm cư trú, chức năng xuất báo cáo cư dân `UC-08` mở rộng trực tiếp từ nghiệp vụ tra cứu và lọc danh sách nhân khẩu `UC-B03`. Đăng nhập và đổi mật khẩu `UC-13` là tiền điều kiện chung cho phiên làm việc nên không nối quan hệ `include` tới từng use case nghiệp vụ.

![Biểu đồ use case tổng quan hệ thống BlueMoon BFMS](../figures/ch04/uc_tong_quan.png){#fig:ch4-bieu-do-use-case-tong-quan width=74%}

### Biểu đồ use case phân rã

Phân hệ thu phí bắt buộc và quỹ đóng góp tự nguyện là cụm nghiệp vụ phức tạp nhất của hệ thống vì vừa đòi hỏi an toàn giao dịch tài chính, vừa phải bảo đảm tách biệt pháp lý tuyệt đối giữa nghĩa vụ bắt buộc theo Thông tư 02/2016/TT-BXD và khoản đóng góp tùy tâm theo Nghị định 93/2021/NĐ-CP cùng yêu cầu bảo vệ dữ liệu cá nhân theo Nghị định 13/2023/NĐ-CP. Hình \ref{fig:ch4-bieu-do-phan-ra-thu-phi-quy} phân rã các mục đích con và quan hệ `include`, `extend` trong hai luồng tài chính song song này:

- **Nhánh phí bắt buộc:** Nghiệp vụ gạch nợ tại quầy `UC-04` luôn bao hàm bước phát hành biên lai phí bắt buộc bất biến trong hệ thống và cho phép mở rộng bước kết xuất bản in phiếu thu giao cư dân. Báo cáo nợ phí `UC-06` chỉ đọc từ nguồn hóa đơn bắt buộc `UC-10`, đồng thời mở rộng tra cứu lịch sử nộp phí theo mã căn hộ và xuất tệp báo cáo.
- **Nhánh quỹ tự nguyện:** Nghiệp vụ ghi nhận đóng góp `UC-12` chỉ tiếp nhận đợt vận động đang mở từ `UC-11` với mức tùy tâm từ 0 VNĐ, luôn bao hàm bước phát hành phiếu xác nhận ủng hộ độc lập khỏi công nợ bắt buộc và mở rộng kết xuất bản in phiếu xác nhận. Báo cáo tổng kết quỹ `UC-05` mở rộng chế độ công khai sảnh để ẩn hoàn toàn thông tin định danh nhạy cảm trước khi xuất tệp niêm yết.

![Biểu đồ phân rã use case phân hệ thu phí bắt buộc và quỹ tự nguyện](../figures/ch04/uc_phan_ra_thu_phi_quy.png){#fig:ch4-bieu-do-phan-ra-thu-phi-quy width=85%}
