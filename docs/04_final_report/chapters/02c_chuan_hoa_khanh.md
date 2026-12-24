<!--
Người viết: Phạm Nam Khánh | Rà soát: Nguyễn Xuân Sơn | Hạn: 23/12 17:00 | Đầu vào: C1, Ch2.1–2.3 | Đầu ra: Ch2.4–2.7
Nguồn tái sử dụng trong repo:
  - docs/01_requirements_and_planning/01_phac_thao_va_ke_hoach_phan_cong.md
  - docs/01_requirements_and_planning/02_ke_hoach_chi_tiet_khai_pha.md
  - docs/01_requirements_and_planning/04_ke_hoach_du_an_va_user_story_map.md
  - docs/01_requirements_and_planning/05_chi_tiet_us_va_acceptance_criteria.md
  - docs/01_requirements_and_planning/06_client_wishlist_as_is_to_be_nfr.md
  - docs/01_requirements_and_planning/07_traceability_matrix_va_quan_ly_rui_ro.md
Hướng dẫn của template:
  - Chia theo nghiệp vụ, không chia theo tầng kỹ thuật. Danh sách bao phủ mọi nhóm chức năng trong phạm vi.
  - Mẫu: Là [vai trò], tôi muốn [việc] để [lợi ích]. Tiêu chí chấp nhận viết theo Given-When-Then, có số liệu cụ thể và có cả trường hợp ngoại lệ.
Trạng thái: Chờ rà soát
-->

## Chuẩn hóa yêu cầu

Từ danh sách 32 yêu cầu thô, yêu cầu bảo mật nền tảng `NFR-02` và hai quy trình nghiệp vụ cốt lõi đã mô hình hóa tại Hình \ref{fig:ch2-act-thu-phi-bat-buoc} và Hình \ref{fig:ch2-act-dong-gop-tu-nguyen}, nhóm phân rã yêu cầu theo các miền nghiệp vụ độc lập thành hệ thống Epic, Feature và User Story có tiêu chí chấp nhận kiểm chứng được.

### Epic và feature

Hệ thống yêu cầu được tổ chức thành 7 Epic từ `EP-00` đến `EP-06` và 14 Feature từ `FE-01` đến `FE-14`, khớp hoàn toàn với Sổ mã định danh dự án. Trong đợt chuẩn hóa cuối ngày 24/12/2026, chức năng trích xuất báo cáo nhân khẩu học hành chính (`FE-06`, `US-004`) được chuyển từ `EP-01` trong bản phác thảo ban đầu sang `EP-06` để gom trọn nhóm quản lý nhân khẩu, cư trú và báo cáo hành chính vào cùng một miền nghiệp vụ. Toàn bộ cấu trúc phân rã được trình bày tại Bảng \ref{tbl:ch2-danh-sach-epic-va-feature}.

: Danh sách epic và feature {#tbl:ch2-danh-sach-epic-va-feature}

| Epic | Feature | Mô tả ngắn | Yêu cầu thô |
|---|---|---|---|
| `EP-00`: Quản trị hệ thống và bảo mật phân quyền | `FE-01`: Quản lý tài khoản BQT và phân quyền | Khởi tạo, chỉnh sửa, kích hoạt hoặc khóa tài khoản BQT theo ba vai trò nội bộ. | `NFR-02` (Luồng 1) |
| `EP-00`: Quản trị hệ thống và bảo mật phân quyền | `FE-02`: Xác thực đăng nhập và đổi mật khẩu | Đăng nhập phiên bảo mật, khóa tạm 15 phút sau 5 lần sai mật khẩu, đổi mật khẩu và ghi nhật ký. | `NFR-02` (Luồng 1) |
| `EP-01`: Quản lý căn hộ 30 tầng và hồ sơ chủ hộ | `FE-03`: Quản lý căn hộ và lịch sử chủ hộ | Quản lý danh mục căn hộ 30 tầng, gán hoặc thay đổi chủ hộ kèm bản chụp lịch sử bất biến. | `RAW-001`, `RAW-002` |
| `EP-06`: Quản lý nhân khẩu, cư trú và báo cáo hành chính | `FE-04`: Quản lý nhân khẩu và giấy tờ đính kèm | Thêm, sửa nhân khẩu theo hộ, chặn trùng CCCD toàn cục, phân loại độ tuổi và đính kèm tệp tối đa 5 MB. | `RAW-003`, `RAW-004`, `RAW-005`, `RAW-007`, `RAW-008` |
| `EP-06`: Quản lý nhân khẩu, cư trú và báo cáo hành chính | `FE-05`: Quản lý trạng thái và thời hạn cư trú | Cập nhật trạng thái Thường trú, Tạm trú, Tạm vắng kèm ràng buộc khoảng ngày và nhật ký kiểm toán. | `RAW-006` |
| `EP-06`: Quản lý nhân khẩu, cư trú và báo cáo hành chính | `FE-06`: Lọc nhân khẩu và xuất báo cáo hành chính | Tìm kiếm nhanh cư dân theo tên, CCCD, tầng, trạng thái và xuất tệp Excel hoặc PDF chuẩn hành chính. | `RAW-009`, `RAW-010` |
| `EP-02`: Quản lý biểu phí và tính phí bắt buộc | `FE-07`: Cấu hình biểu phí bắt buộc | Thiết lập, cập nhật và bật tắt đơn giá phí dịch vụ và phí quản lý theo Thông tư 02/2016/TT-BXD. | `RAW-011`, `RAW-013`, `RAW-014` |
| `EP-02`: Quản lý biểu phí và tính phí bắt buộc | `FE-08`: Lập bảng kê phí tự động hàng tháng | Tính phí bằng `BigDecimal` từ diện tích thông thủy và đơn giá hiệu lực, chống lập trùng kỳ. | `RAW-012`, `RAW-015` |
| `EP-03`: Thu phí bắt buộc, lịch sử và báo cáo nợ phí | `FE-09`: Quầy thu ngân gạch nợ và phiếu thu PDF | Tra cứu nợ theo mã căn, gạch nợ trong giao dịch ACID kèm khóa lạc quan và in phiếu thu PDF. | `RAW-016`, `RAW-017`, `RAW-020` |
| `EP-03`: Thu phí bắt buộc, lịch sử và báo cáo nợ phí | `FE-13`: Tra cứu lịch sử và báo cáo nợ phí | Tra cứu lịch sử đóng phí theo mã căn, thống kê doanh thu, tỷ lệ thu và xuất danh sách nợ phí. | `RAW-017`, `RAW-018`, `RAW-019` |
| `EP-04`: Quản lý quỹ tự nguyện và công khai sảnh | `FE-10`: Quản lý đợt vận động quyên góp | Khởi tạo, chỉnh sửa và đóng mở đợt vận động tự nguyện độc lập với biểu phí bắt buộc. | `RAW-021` |
| `EP-04`: Quản lý quỹ tự nguyện và công khai sảnh | `FE-11`: Ghi nhận đóng góp và phiếu xác nhận riêng | Ghi nhận khoản đóng góp tùy tâm từ 0 VNĐ trở lên, không cộng vào công nợ và in phiếu xác nhận PDF. | `RAW-022`, `RAW-023`, `RAW-024`, `RAW-025` |
| `EP-04`: Quản lý quỹ tự nguyện và công khai sảnh | `FE-12`: Báo cáo tổng kết quỹ và chế độ công khai | Thống kê quỹ theo đợt, tầng, thời gian; bật chế độ công khai ẩn hoàn toàn CCCD, SĐT và dòng 0 VNĐ. | `RAW-026`, `RAW-027`, `RAW-028` |
| `EP-05`: Tiện ích mở rộng tòa nhà (lộ trình `v2.0`) | `FE-14`: Gửi xe, thu hộ, VietQR và cổng cư dân | Phí gửi xe máy 70,000 VNĐ, ô tô 1,200,000 VNĐ mỗi tháng, thu hộ điện nước, VietQR và cổng tra cứu cư dân. | `RAW-029`, `RAW-030`, `RAW-031`, `RAW-032` |

### User story và tiêu chí chấp nhận

Toàn bộ 13 Feature thuộc phạm vi phiên bản `v1.0` được cụ thể hóa thành 13 User Story tương ứng (`US-SEC-01`, `US-SEC-02` và `US-001` đến `US-011`). Mỗi User Story tuân thủ chuẩn vai trò, mục tiêu, lợi ích và đi kèm tiêu chí chấp nhận theo cấu trúc Given, When, Then có ngưỡng số liệu đo lường cùng tình huống ngoại lệ bắt buộc, như tổng hợp tại Bảng \ref{tbl:ch2-user-story-va-tieu-chi-chap-nhan}.

: User story và tiêu chí chấp nhận {#tbl:ch2-user-story-va-tieu-chi-chap-nhan}

| Mã | Feature | User story | Tiêu chí chấp nhận |
|---|---|---|---|
| `US-SEC-01` | `FE-01` | Là Quản trị viên BQT, tôi muốn tạo mới, cập nhật, kích hoạt hoặc khóa tài khoản theo vai trò để kiểm soát quyền truy cập theo nguyên tắc đặc quyền tối thiểu. | Given đã đăng nhập bằng Quản trị viên BQT, When tạo tài khoản có tên đăng nhập duy nhất, số điện thoại 10 chữ số, email hợp lệ và vai trò hợp lệ, Then mật khẩu được băm BCrypt 10 vòng và lưu thành công. Ngoại lệ: tài khoản không phải Quản trị viên truy cập trang quản trị bị chặn HTTP 403; tài khoản bị khóa không thể đăng nhập. |
| `US-SEC-02` | `FE-02` | Là thành viên BQT, tôi muốn đăng nhập an toàn, được bảo vệ trước dò mật khẩu và tự đổi mật khẩu cá nhân để bảo vệ tài khoản vận hành. | Given tài khoản đang hoạt động, When nhập đúng mật khẩu, Then chuyển hướng tới màn hình tương ứng vai trò và ghi nhật ký đăng nhập. Ngoại lệ: nhập sai mật khẩu lần thứ 5 liên tiếp thì khóa ngay 15 phút, chặn cả mật khẩu đúng trong thời hạn khóa và hiển thị thông báo lỗi chung không tiết lộ tên đăng nhập. |
| `US-001` | `FE-03` | Là Kế toán hoặc Quản trị viên BQT, tôi muốn thêm, sửa thông tin căn hộ 30 tầng và gán hoặc thay chủ hộ để làm cơ sở tính phí và quản lý cư dân. | Given dữ liệu căn hộ có mã căn duy nhất, tầng từ 1 đến 30 và diện tích lớn hơn 0, When lưu căn hộ và gán chủ hộ có CCCD 12 chữ số cùng số điện thoại 10 chữ số, Then hệ thống lưu căn hộ và tạo bản chụp lịch sử chủ hộ bất biến khi thay đổi. Ngoại lệ: chặn lưu nếu diện tích nhỏ hơn hoặc bằng 0, mã căn trùng hoặc CCCD sai định dạng. |
| `US-002` | `FE-04` | Là Kế toán hoặc Quản trị viên BQT, tôi muốn thêm, sửa danh sách nhân khẩu, phân loại độ tuổi và đính kèm giấy tờ để nắm chính xác người sinh sống tại từng căn hộ. | Given hộ gia đình đang hoạt động, When thêm nhân khẩu chọn quan hệ từ danh mục cố định và tải lên tệp ảnh hoặc PDF tối đa 5 MB, Then hệ thống lưu nhân khẩu, tự tính độ tuổi và cho phép xem trước hoặc tải xuống tệp. Ngoại lệ: chặn lưu nếu CCCD 12 chữ số đã tồn tại ở căn hộ khác hoặc tệp vượt 5 MB, sai định dạng nhị phân. |
| `US-003` | `FE-05` | Là Kế toán hoặc Quản trị viên BQT, tôi muốn cập nhật trạng thái Thường trú, Tạm trú hoặc Tạm vắng kèm thời hạn để phản ánh đúng biến động cư trú theo Luật Cư trú 2020. | Given hồ sơ nhân khẩu đang quản lý, When đổi trạng thái sang Tạm trú hoặc Tạm vắng với ngày bắt đầu nhỏ hơn hoặc bằng ngày kết thúc, Then hệ thống lưu trạng thái mới và ghi nhật ký thay đổi. Ngoại lệ: chặn lưu nếu thiếu khoảng ngày hoặc ngày kết thúc nhỏ hơn ngày bắt đầu; khi chuyển về Thường trú thì tự xóa mốc ngày tạm thời. |
| `US-004` | `FE-06` | Là Quản trị viên hoặc Kế toán BQT, tôi muốn lọc nhân khẩu theo tầng, mã căn, trạng thái, từ khóa và xuất Excel hoặc PDF để nộp Công an phường kịp thời. | Given dữ liệu nhân khẩu hiện có, When chọn bộ lọc hợp lệ và bấm xuất Excel hoặc PDF, Then tải về tệp Excel đủ 6 cột hoặc tệp PDF khổ A4 ngang có quốc hiệu, tiêu đề và ô chữ ký trong dưới 3 giây. Ngoại lệ: báo lỗi xác thực bằng tiếng Việt và không xuất tệp nếu tầng bắt đầu lớn hơn tầng kết thúc. |
| `US-005` | `FE-07` | Là Quản trị viên hoặc Kế toán BQT, tôi muốn cấu hình và điều chỉnh đơn giá phí dịch vụ và phí quản lý để làm căn cứ tính phí đúng Thông tư 02/2016/TT-BXD. | Given biểu mẫu biểu phí, When nhập đơn giá phí dịch vụ trong khoảng 2,500 đến 16,500 VNĐ/m²/tháng và phí quản lý từ 7,000 VNĐ/m²/tháng trở lên, Then lưu đơn giá bằng `BigDecimal` và ghi vết chỉnh sửa. Ngoại lệ: chặn lưu và hiển thị thông báo tiếng Việt nếu đơn giá nằm ngoài khung pháp lý hoặc tên khoản phí trống. |
| `US-006` | `FE-08` | Là Kế toán hoặc Quản trị viên BQT, tôi muốn lập bảng kê hóa đơn tháng tự động từ diện tích thông thủy và biểu phí hiệu lực để loại bỏ sai sót tính tay. | Given đã có biểu phí hiệu lực và danh mục căn hộ có diện tích lớn hơn 0, When thực hiện lập bảng kê cho kỳ thu tháng, Then tạo hóa đơn trạng thái chưa thanh toán với số tiền tính bằng `BigDecimal`, chụp diện tích thông thủy tại thời điểm phát hành. Ngoại lệ: bỏ qua căn hộ đã có hóa đơn cùng kỳ để chống lập trùng và báo cáo số căn hộ không hợp lệ. |
| `US-007` | `FE-09` | Là Thủ quỹ BQT, tôi muốn tra cứu phòng, gạch nợ hóa đơn và in phiếu thu PDF để hoàn tất giao dịch minh bạch và giao chứng từ cho cư dân. | Given hóa đơn chưa thanh toán của căn hộ, When Thủ quỹ xác nhận thu tiền mặt hoặc chuyển khoản, Then cập nhật trạng thái đã nộp trong giao dịch ACID, tạo biên lai bất biến loại phí bắt buộc và xuất tệp PDF có định dạng dấu phẩy hàng nghìn cùng ô chữ ký. Ngoại lệ: khi hai phiên cùng gạch nợ một hóa đơn, khóa lạc quan chặn phiên đến sau, hoàn tác giao dịch và trả cảnh báo xung đột. |
| `US-008` | `FE-10` | Là Quản trị viên hoặc Kế toán BQT, tôi muốn tạo mới, sửa và đóng mở các đợt vận động quyên góp để phát động ủng hộ độc lập với phí nhà ở. | Given biểu mẫu đợt vận động, When nhập tên quỹ, mục đích, đơn vị tiếp nhận và ngày kết thúc lớn hơn hoặc bằng ngày bắt đầu, Then tạo đợt vận động ở trạng thái đang mở và hiển thị tại quầy thu quỹ. Ngoại lệ: chặn lưu nếu tên đợt trống hoặc ngày kết thúc nhỏ hơn ngày bắt đầu; đợt đã đóng bị ẩn khỏi danh sách thu mới. |
| `US-009` | `FE-11` | Là Thủ quỹ hoặc Kế toán BQT, tôi muốn ghi nhận số tiền ủng hộ tùy tâm và in phiếu xác nhận độc lập để tôn trọng tính tự nguyện của cư dân. | Given đợt vận động đang mở và căn hộ hợp lệ, When nhập số tiền lớn hơn hoặc bằng 0 VNĐ cùng hình thức nộp, Then lưu bản ghi đóng góp độc lập, không cộng vào công nợ hóa đơn và xuất phiếu xác nhận ủng hộ PDF riêng biệt. Ngoại lệ: chặn lưu nếu số tiền nhỏ hơn 0 hoặc đợt vận động đã đóng; hộ đóng 0 VNĐ không bị tính nợ xấu. |
| `US-010` | `FE-12` | Là Quản trị viên hoặc Kế toán BQT, tôi muốn thống kê tổng kết đợt quỹ và xuất danh sách công khai ẩn thông tin nhạy cảm để niêm yết minh bạch tại sảnh. | Given dữ liệu đóng góp của đợt vận động, When lọc theo đợt, tầng, ngày và bật chế độ công khai để xuất Excel hoặc PDF, Then tổng tiền và tỷ lệ hộ tham gia khớp 100%, đồng thời ẩn hoàn toàn CCCD, SĐT, mã phiếu, phương thức nộp và các dòng 0 VNĐ. Ngoại lệ: ở chế độ nội bộ chỉ Quản trị viên và Kế toán được xem đầy đủ để đối soát, Thủ quỹ bị chặn HTTP 403. |
| `US-011` | `FE-13` | Là Quản trị viên hoặc Kế toán BQT, tôi muốn tra cứu lịch sử đóng phí theo căn hộ và xuất danh sách nợ phí bắt buộc để theo dõi dòng tiền và đôn đốc thu nợ. | Given dữ liệu hóa đơn và biên lai phí bắt buộc theo kỳ, When chọn tháng hoặc nhập mã căn hộ để tra cứu và xuất Excel hoặc PDF, Then hiển thị chính xác tổng phải thu, tổng thực thu, tổng còn nợ và tỷ lệ thu mà không trộn lẫn quỹ tự nguyện. Ngoại lệ: kỳ chưa phát hành hóa đơn hiển thị trạng thái rỗng rõ ràng và không phát sinh lỗi hệ thống. |

## Product Backlog

Product Backlog phiên bản `v1.0` gồm 13 hạng mục từ `PBI-001` đến `PBI-013` với tổng ước lượng 57 Story Points, đi kèm nhóm hạng mục mở rộng `v2.0` mã `FE-14` để thể hiện rõ ranh giới loại trừ. Nhóm áp dụng phân loại ưu tiên theo mô hình MoSCoW thực chất gồm 9 hạng mục mức Must, 4 hạng mục mức Should bàn giao ở giai đoạn hoàn thiện nghiệp vụ và báo cáo, cùng 4 nhóm yêu cầu mức Won't nằm ngoài phạm vi phiên bản `v1.0`. Thứ tự triển khai bám chặt quan hệ phụ thuộc dữ liệu từ xác thực, căn hộ, nhân khẩu đến biểu phí, thu tiền và báo cáo, như trình bày tại Bảng \ref{tbl:ch2-product-backlog}.

: Product Backlog {#tbl:ch2-product-backlog}

| Thứ tự | Mã PBI | User story | Nội dung | MoSCoW | Ước lượng | Phụ thuộc | Lý do ưu tiên |
|---|---|---|---|---|---|---|---|
| 1 | `PBI-001` | `US-SEC-01` | Quản lý tài khoản BQT và phân quyền RBAC | Must | 4 SP | Không có | Nền tảng bảo mật kiểm soát mọi tuyến chức năng ngay từ Sprint 1. |
| 2 | `PBI-002` | `US-SEC-02` | Xác thực đăng nhập, khóa 15 phút và đổi mật khẩu | Must | 4 SP | `PBI-001` | Bắt buộc có phiên xác thực và nhật ký người thao tác trước khi vận hành. |
| 3 | `PBI-003` | `US-001` | Quản lý căn hộ 30 tầng và chủ hộ kèm lịch sử | Must | 5 SP | `PBI-002` | Cung cấp diện tích thông thủy và mã căn làm dữ liệu gốc cho mọi phân hệ. |
| 4 | `PBI-004` | `US-002` | Quản lý nhân khẩu, chặn trùng CCCD và đính kèm | Must | 6 SP | `PBI-003` | Giải quyết trực tiếp nhu cầu quản lý cư dân thực tế và chống trùng định danh. |
| 5 | `PBI-005` | `US-003` | Quản lý trạng thái và thời hạn cư trú | Should | 4 SP | `PBI-004` | Cần hoàn thiện sau hồ sơ nhân khẩu cơ bản để tuân thủ Luật Cư trú 2020. |
| 6 | `PBI-006` | `US-004` | Lọc nhân khẩu đa tiêu chí và xuất Excel, PDF | Should | 5 SP | `PBI-003`, `PBI-004`, `PBI-005` | Tính năng kết xuất hành chính phụ thuộc dữ liệu nhân khẩu và cư trú hoàn chỉnh. |
| 7 | `PBI-007` | `US-005` | Cấu hình biểu phí dịch vụ và quản lý bắt buộc | Must | 3 SP | `PBI-002` | Điều kiện tiên quyết để hệ thống tự động tính tiền phí hàng tháng. |
| 8 | `PBI-008` | `US-006` | Tính phí tự động hàng tháng và lập bảng kê | Must | 5 SP | `PBI-003`, `PBI-007` | Giải quyết điểm nghẽn tính tay trên bảng tính và tạo công nợ chuẩn. |
| 9 | `PBI-009` | `US-007` | Thu tiền, gạch nợ khóa lạc quan và in phiếu PDF | Must | 5 SP | `PBI-008` | Chốt khép kín luồng thu phí cốt lõi và bảo đảm an toàn giao dịch đồng thời. |
| 10 | `PBI-010` | `US-008` | Tạo, sửa và đóng mở đợt vận động quyên góp | Must | 3 SP | `PBI-002` | Thiết lập cấu trúc dữ liệu độc lập cho quỹ tự nguyện theo Nghị định 93/2021. |
| 11 | `PBI-011` | `US-009` | Ghi nhận đóng góp từ 0 VNĐ và phiếu xác nhận PDF | Must | 5 SP | `PBI-003`, `PBI-010` | Thực thi bất biến tách biệt tuyệt đối quỹ tự nguyện khỏi nợ phí bắt buộc. |
| 12 | `PBI-012` | `US-010` | Báo cáo tổng kết quỹ và chế độ công khai sảnh | Should | 5 SP | `PBI-011` | Hoàn thiện yêu cầu minh bạch và bảo vệ dữ liệu cá nhân theo Nghị định 13/2023. |
| 13 | `PBI-013` | `US-011` | Tra cứu lịch sử thanh toán và báo cáo nợ phí | Should | 3 SP | `PBI-008`, `PBI-009` | Phục vụ đối soát dòng tiền và đôn đốc công nợ sau khi hoàn tất gạch nợ. |
| 14 | Ngoài `v1.0` (`FE-14`) | Lộ trình `v2.0` | Phí gửi xe, thu hộ tiện ích, VietQR, cổng cư dân | Won't (`v1.0`) | Chưa ước lượng | Sau `v1.0` | Tách sang giai đoạn sau để bảo vệ tiến độ và chất lượng 4 luồng cốt lõi. |

## Truy vết yêu cầu ban đầu

Ma trận truy vết ở Bảng \ref{tbl:ch2-ma-tran-truy-vet-yeu-cau} liên kết đầy đủ mọi yêu cầu đầu vào sang Epic, Feature và User Story tương ứng. Đây là nền tảng để Chương 11 tiếp tục mở rộng truy vết tới mã nguồn, ca kiểm thử và kết quả nghiệm thu phiên bản `v1.0`.

: Ma trận truy vết yêu cầu {#tbl:ch2-ma-tran-truy-vet-yeu-cau}

| Yêu cầu thô | Epic | Feature | User story | Tình trạng |
|---|---|---|---|---|
| `NFR-02` (Luồng 1 đề bài) | `EP-00` | `FE-01`, `FE-02` | `US-SEC-01`, `US-SEC-02` | Đưa vào `v1.0` |
| `RAW-001`, `RAW-002` | `EP-01` | `FE-03` | `US-001` | Đưa vào `v1.0` |
| `RAW-003`, `RAW-004`, `RAW-005`, `RAW-007`, `RAW-008` | `EP-06` | `FE-04` | `US-002` | Đưa vào `v1.0` |
| `RAW-006` | `EP-06` | `FE-05` | `US-003` | Đưa vào `v1.0` |
| `RAW-009`, `RAW-010` | `EP-06` | `FE-06` | `US-004` | Đưa vào `v1.0` |
| `RAW-011`, `RAW-013`, `RAW-014` | `EP-02` | `FE-07` | `US-005` | Đưa vào `v1.0` |
| `RAW-012`, `RAW-015` | `EP-02` | `FE-08` | `US-006` | Đưa vào `v1.0` |
| `RAW-016`, `RAW-017`, `RAW-020` | `EP-03` | `FE-09` | `US-007` | Đưa vào `v1.0` |
| `RAW-017`, `RAW-018`, `RAW-019` | `EP-03` | `FE-13` | `US-011` | Đưa vào `v1.0` |
| `RAW-021` | `EP-04` | `FE-10` | `US-008` | Đưa vào `v1.0` |
| `RAW-022`, `RAW-023`, `RAW-024`, `RAW-025` | `EP-04` | `FE-11` | `US-009` | Đưa vào `v1.0` |
| `RAW-026`, `RAW-027`, `RAW-028` | `EP-04` | `FE-12` | `US-010` | Đưa vào `v1.0` |
| `RAW-029`, `RAW-030`, `RAW-031`, `RAW-032` | `EP-05` | `FE-14` | Lộ trình `v2.0` | Hoãn sang `v2.0` |

Kết quả đối chiếu hai chiều từ yêu cầu gốc sang backlog và ngược lại được chốt trong Bảng \ref{tbl:ch2-ket-qua-kiem-tra-truy-vet-hai-chieu}.

: Kết quả kiểm tra truy vết hai chiều {#tbl:ch2-ket-qua-kiem-tra-truy-vet-hai-chieu}

| Nội dung kiểm tra | Kết quả |
|---|---|
| Truy vết chiều xuôi (yêu cầu thô có bị bỏ quên hay không) | Đạt 100%: 28/28 yêu cầu thô trong phạm vi (`RAW-001` đến `RAW-028`) và yêu cầu bảo mật nền tảng (`NFR-02`) đều ánh xạ đầy đủ tới 13 User Story và 13 PBI của phiên bản `v1.0`; 4/4 yêu cầu ngoài phạm vi (`RAW-029` đến `RAW-032`) được phân loại rõ vào `EP-05`, `FE-14`. |
| Truy vết chiều ngược (có chức năng thừa ngoài yêu cầu hay không) | Không có chức năng thừa: toàn bộ 13 User Story và 13 PBI đều có nguồn gốc rõ ràng từ danh sách mong muốn hoặc luồng bảo mật của đề bài gốc; các đề xuất gửi xe, thu hộ tiện ích, VietQR và cổng cư dân đều được giữ ngoài phạm vi `v1.0`. |
| Xử lý xung đột nghiệp vụ phát sinh trong khai phá | Đã giải quyết triệt để mâu thuẫn gộp quỹ từ thiện vào công nợ tháng (`RAW-024`, `RAW-025`) bằng cơ chế tách hai bảng dữ liệu, hai mẫu phiếu PDF độc lập và chế độ công khai ẩn hoàn toàn thông tin cá nhân (`RAW-028`). |

## Đóng góp và sử dụng AI trong chương

Bảng \ref{tbl:ch2-dong-gop-va-su-dung-ai-trong-chuong-2} tổng hợp phân công thực hiện, rà soát và mức độ sử dụng AI của các thành viên trong giai đoạn khai phá và chuẩn hóa yêu cầu thuộc Chương 2.

: Đóng góp và sử dụng AI trong Chương 2 {#tbl:ch2-dong-gop-va-su-dung-ai-trong-chuong-2}

| Sản phẩm | Người thực hiện | Người rà soát | Mức AI | Mã nhật ký | Minh chứng |
|---|---|---|---|---|---|
| Tổng hợp kế hoạch khai phá, phân loại Product Backlog MoSCoW, `EP-00` (`US-SEC-01`, `US-SEC-02`) và đối soát truy vết hai chiều | Phạm Nam Khánh | Nguyễn Xuân Sơn | 1 | Ghi nhận mức hỗ trợ nhỏ (Bảng A.2) | Tài liệu kế hoạch khai phá, mục 2.1, 2.2 và 2.4 đến 2.7 |
| Khai phá yêu cầu thô `RAW-001` đến `RAW-010` và đặc tả `EP-01`, `EP-06` (`US-001` đến `US-004`) | Phạm Thái Hoà | Phạm Nam Khánh | 1 | Ghi nhận mức hỗ trợ nhỏ (Bảng A.2) | Danh sách mong muốn khách hàng và đặc tả User Story |
| Khai phá yêu cầu thô `RAW-011` đến `RAW-020` và đặc tả `EP-02`, `EP-03` (`US-005` đến `US-007`, `US-011`) | Nghiêm Đức Anh | Phạm Nam Khánh | 1 | Ghi nhận mức hỗ trợ nhỏ (Bảng A.2) | Danh sách mong muốn khách hàng và đặc tả User Story |
| Khai phá yêu cầu thô `RAW-021` đến `RAW-032`, `EP-04`, `EP-05` (`US-008` đến `US-010`), biên bản xử lý xung đột và mục 2.3 (hai sơ đồ hoạt động, bảng IPO) | Nguyễn Xuân Sơn | Phạm Nam Khánh | 1 | Ghi nhận mức hỗ trợ nhỏ (Bảng A.2) | Biên bản giải quyết xung đột, mục 2.3 và hai sơ đồ hoạt động |
| Chuẩn hóa tiêu chí chấp nhận Given, When, Then, yêu cầu phi chức năng thô `NFR-01` đến `NFR-05` và ma trận truy vết 5 tầng | Nguyễn Hợp Huy | Phạm Nam Khánh | 1 | Ghi nhận mức hỗ trợ nhỏ (Bảng A.2) | Bộ tiêu chí chấp nhận và ma trận truy vết yêu cầu |

Trong giai đoạn khai phá yêu cầu, cả năm thành viên chỉ sử dụng AI ở mức 1 để tra cứu giải thích quy định pháp lý, gợi ý góc nhìn kịch bản đóng vai và soát lỗi câu chữ, còn toàn bộ danh sách 32 yêu cầu thô, phân rã Epic, Feature, User Story và biên bản giải quyết xung đột quỹ tự nguyện do nhóm trực tiếp xây dựng, thảo luận và chốt phạm vi. Các đề xuất mở rộng như phí gửi xe, thu hộ tiện ích hay cổng cư dân đều được nhóm chủ động loại khỏi phạm vi phiên bản `v1.0` và chuyển sang lộ trình `v2.0`.
