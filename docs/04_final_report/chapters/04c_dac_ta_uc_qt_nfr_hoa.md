<!--
Người viết: Phạm Thái Hoà | Rà soát: Nguyễn Hợp Huy | Hạn: 23/12 17:00 (C4) | Đầu vào: C1, C3 | Đầu ra: C4, Ch4.3b (Phân hệ Hoà: Tài khoản, Đăng nhập, Xuất BC cư dân, Phí, Hóa đơn, Quỹ), Ch4.4–4.6
Nguồn tái sử dụng trong repo:
  - docs/02_design_and_architecture/SRS.md
  - docs/01_requirements_and_planning/05_chi_tiet_us_va_acceptance_criteria.md
  - docs/01_requirements_and_planning/08_phu_luc_tuan_thu_phap_ly.md
  - docs/PROJECT_CONVENTIONS.md
Hướng dẫn của template:
  - Chọn nghiệp vụ cốt lõi, không chọn "Đăng nhập". Đánh mã nhánh theo bước phát sinh, ví dụ 6a, 6b. Mỗi nhánh sẽ ứng với ít nhất một test case. Sao chép bộ bảng cho từng use case.
  - Mỗi quy tắc có nguồn và một ví dụ bằng số. Bảng phân quyền chú ý dữ liệu cá nhân và thao tác liên quan đến tiền.
  - Bốn đến sáu yêu cầu, mỗi yêu cầu có chỉ số đo được và cách kiểm tra. Kết quả đo báo cáo ở mục 8.4.
Trạng thái: Chờ rà soát
-->

Mục này đặc tả các use case từ UC-07 đến UC-12 theo danh mục của Chương 4. Mỗi mã nhánh xác định một tình huống để đối chiếu với ca kiểm thử tương ứng.

### UC-07 Quản lý tài khoản Ban Quản trị

: Đặc tả use case quản lý tài khoản {#tbl:ch4-uc-quan-ly-tai-khoan}

| Mục | Nội dung |
|---|---|
| Truy vết | US-SEC-01 / NFR-02 |
| Tác nhân chính | Quản trị viên BQT |
| Tiền điều kiện | Đã đăng nhập với quyền quản trị tài khoản. |
| Hậu điều kiện | Thông tin, vai trò hoặc trạng thái tài khoản được lưu. Mật khẩu khởi tạo và cấp lại được băm bằng BCrypt với hệ số 10. |

| Bước | Hành động |
|---|---|
| 1 | Chọn tạo, sửa, cấp lại mật khẩu hoặc thay đổi trạng thái tài khoản. |
| 2 | Kiểm tra quyền quản trị và hiển thị biểu mẫu phù hợp. |
| 3 | Nhập thông tin cần thiết và xác nhận. |
| 4 | Kiểm tra dữ liệu và tính duy nhất của tên đăng nhập. |
| 5 | Lưu thay đổi và thông báo kết quả. |

| Mã nhánh | Điều kiện kiểm thử | Xử lý mong đợi | Tiếp tục tại |
|---|---|---|---|
| 2a | Tài khoản không có quyền quản trị. | Từ chối truy cập. | Kết thúc |
| 4a | Thiếu trường hoặc sai định dạng. | Thông báo trường cần sửa và giữ nguyên dữ liệu đã lưu. | Bước 3 |
| 4b | Tên đăng nhập đã tồn tại. | Báo trùng và chặn lưu. | Bước 3 |

Các trường dữ liệu đầu vào và điều kiện hợp lệ tương ứng được tổng hợp bên dưới.

: Dữ liệu đầu vào của use case quản lý tài khoản {#tbl:ch4-dau-vao-quan-ly-tai-khoan}

| Nhóm dữ liệu | Trường và điều kiện |
|---|---|
| Dữ liệu tác nghiệp | Tên đăng nhập duy nhất, họ tên, email hợp lệ, số điện thoại 10 chữ số và vai trò. Khi cập nhật hoặc cấp lại, chọn tài khoản cần xử lý. |

### UC-08 Xuất báo cáo cư dân

: Đặc tả use case xuất báo cáo cư dân {#tbl:ch4-uc-xuat-bao-cao-cu-dan}

| Mục | Nội dung |
|---|---|
| Truy vết | US-004 / RAW-009, RAW-010 / NFR-01, NFR-02 |
| Tác nhân chính | Quản trị viên BQT, Kế toán BQT |
| Tiền điều kiện | Đã đăng nhập với quyền xuất báo cáo cư dân. |
| Hậu điều kiện | Tải báo cáo đúng bộ lọc và định dạng. Hồ sơ cư dân giữ nguyên. |

| Bước | Hành động |
|---|---|
| 1 | Mở báo cáo và chọn các bộ lọc cần áp dụng. |
| 2 | Kiểm tra quyền xuất và tính hợp lệ của bộ lọc. |
| 3 | Chọn xuất Excel hoặc PDF. |
| 4 | Tạo tệp từ dữ liệu đã lọc. Excel có các cột Mã căn, Họ tên, Ngày sinh, CCCD, Quan hệ, Trạng thái theo thứ tự. PDF có tiêu đề, bảng, quốc hiệu, tiêu ngữ và ô chữ ký. |
| 5 | Trả tệp cho người yêu cầu. |

| Mã nhánh | Điều kiện kiểm thử | Xử lý mong đợi | Tiếp tục tại |
|---|---|---|---|
| 2a | Thiếu quyền xuất hoặc phiên đăng nhập không hợp lệ. | Từ chối và không trả dữ liệu cá nhân. | Kết thúc |
| 2b | Bộ lọc sai, chẳng hạn tầng đầu lớn hơn tầng cuối. | Thông báo bộ lọc không hợp lệ. | Bước 1 |
| 4a | Chọn PDF. | Dùng mẫu hành chính. Tiêu chí riêng của US-004 là dưới 3 giây. | Bước 5 |

Các trường dữ liệu đầu vào và điều kiện hợp lệ tương ứng được tổng hợp bên dưới.

: Dữ liệu đầu vào của use case xuất báo cáo cư dân {#tbl:ch4-dau-vao-xuat-bao-cao-cu-dan}

| Nhóm dữ liệu | Trường và điều kiện |
|---|---|
| Dữ liệu tác nghiệp | Khoảng tầng, mã căn hộ, trạng thái cư trú và định dạng Excel hoặc PDF. Khoảng tầng hợp lệ từ 1 đến 30, đầu khoảng không lớn hơn cuối khoảng. |

### UC-09 Cấu hình biểu phí bắt buộc

: Đặc tả use case cấu hình biểu phí bắt buộc {#tbl:ch4-uc-cau-hinh-bieu-phi}

| Mục | Nội dung |
|---|---|
| Truy vết | US-005 / RAW-011, RAW-013, RAW-014 / NFR-03 |
| Tác nhân chính | Quản trị viên BQT, Kế toán BQT |
| Tiền điều kiện | Đã đăng nhập với quyền cấu hình biểu phí. |
| Hậu điều kiện | Lưu đơn giá hợp lệ, thời điểm thay đổi và tài khoản thực hiện. |

| Bước | Hành động |
|---|---|
| 1 | Mở danh mục biểu phí và chọn thêm hoặc sửa. |
| 2 | Xác minh quyền thao tác và hiển thị biểu mẫu. |
| 3 | Nhập loại phí, đơn giá và xác nhận. |
| 4 | Kiểm tra đơn giá theo biên của từng loại phí. |
| 5 | Lưu biểu phí và ghi nhật ký thay đổi. |

| Mã nhánh | Điều kiện kiểm thử | Xử lý mong đợi | Tiếp tục tại |
|---|---|---|---|
| 2a | Không có quyền cấu hình. | Từ chối thao tác. | Kết thúc |
| 4a | Phí dịch vụ dưới 2,500 hoặc trên 16,500 VNĐ/m²/tháng. | Thông báo dải giá hợp lệ và chặn lưu. | Bước 3 |
| 4b | Phí quản lý dưới 7,000 VNĐ/m²/tháng. | Thông báo mức tối thiểu và chặn lưu. | Bước 3 |

Các trường dữ liệu đầu vào và điều kiện hợp lệ tương ứng được tổng hợp bên dưới.

: Dữ liệu đầu vào của use case cấu hình biểu phí bắt buộc {#tbl:ch4-dau-vao-cau-hinh-bieu-phi}

| Nhóm dữ liệu | Trường và điều kiện |
|---|---|
| Dữ liệu tác nghiệp | Loại phí và đơn giá theo diện tích thông thủy. Chọn biểu phí hiện có khi cập nhật. |

### UC-10 Lập hóa đơn phí bắt buộc theo tháng

: Đặc tả use case lập hóa đơn phí bắt buộc theo tháng {#tbl:ch4-uc-lap-hoa-don-thang}

| Mục | Nội dung |
|---|---|
| Truy vết | US-006 / RAW-012, RAW-015 / NFR-01, NFR-03 |
| Tác nhân chính | Quản trị viên BQT, Kế toán BQT |
| Tiền điều kiện | Đã có biểu phí bắt buộc và danh mục căn hộ. Tác nhân có quyền lập kỳ thu. |
| Hậu điều kiện | Hóa đơn hợp lệ ở trạng thái Chưa thanh toán. Hệ thống thông báo kết quả lập kỳ và các căn cần kiểm tra. |

| Bước | Hành động |
|---|---|
| 1 | Chọn kỳ thu và xác nhận lập bảng kê. |
| 2 | Kiểm tra quyền, kỳ thu và biểu phí áp dụng. |
| 3 | Đối chiếu dữ liệu diện tích và hóa đơn đã tồn tại theo căn và kỳ. |
| 4 | Tính tiền từng khoản theo diện tích thông thủy nhân đơn giá. Ghi bảng kê trong một giao dịch. |
| 5 | Thông báo kết quả, kèm căn thiếu diện tích hợp lệ nếu có. |

| Mã nhánh | Điều kiện kiểm thử | Xử lý mong đợi | Tiếp tục tại |
|---|---|---|---|
| 2a | Kỳ thu không hợp lệ hoặc thiếu biểu phí cần thiết. | Dừng lập bảng kê và báo thông tin cần bổ sung. | Bước 1 |
| 3a | Căn thiếu diện tích hoặc diện tích không dương. | Cảnh báo căn tương ứng và không tính phí cho căn đó. | Xét căn tiếp theo |
| 3b | Căn đã có hóa đơn cùng kỳ. | Không tạo thêm hóa đơn cho căn đó. | Xét căn tiếp theo |
| 4a | Có lỗi khi ghi giao dịch lập bảng kê. | Hoàn tác giao dịch và báo thất bại. | Kết thúc |

Các trường dữ liệu đầu vào và điều kiện hợp lệ tương ứng được tổng hợp bên dưới.

: Dữ liệu đầu vào của use case lập hóa đơn phí bắt buộc theo tháng {#tbl:ch4-dau-vao-lap-hoa-don-thang}

| Nhóm dữ liệu | Trường và điều kiện |
|---|---|
| Dữ liệu tác nghiệp | Kỳ thu theo tháng và năm. Hệ thống lấy diện tích thông thủy và đơn giá từ dữ liệu đã thiết lập. |

### UC-11 Quản lý đợt vận động tự nguyện

: Đặc tả use case quản lý đợt vận động tự nguyện {#tbl:ch4-uc-quan-ly-dot-van-dong}

| Mục | Nội dung |
|---|---|
| Truy vết | US-008 / RAW-021 / NFR-03 |
| Tác nhân chính | Quản trị viên BQT, Kế toán BQT |
| Tiền điều kiện | Đã đăng nhập với quyền quản lý đợt vận động. |
| Hậu điều kiện | Đợt được lưu độc lập với biểu phí. Đợt đang phát động có trong danh sách lựa chọn tại quầy. |

| Bước | Hành động |
|---|---|
| 1 | Chọn tạo mới hoặc sửa đợt vận động. |
| 2 | Xác minh quyền và hiển thị biểu mẫu. |
| 3 | Nhập thông tin hoặc chọn chuyển trạng thái rồi xác nhận. |
| 4 | Kiểm tra tên và khoảng ngày. |
| 5 | Lưu thông tin. Cập nhật danh sách đợt có thể ghi nhận tại quầy theo trạng thái. |

| Mã nhánh | Điều kiện kiểm thử | Xử lý mong đợi | Tiếp tục tại |
|---|---|---|---|
| 2a | Không có quyền quản lý đợt vận động. | Từ chối thao tác. | Kết thúc |
| 4a | Tên trống hoặc ngày kết thúc trước ngày bắt đầu. | Báo lỗi tại trường liên quan và chặn lưu. | Bước 3 |
| 5a | Đợt được chuyển sang Đã kết thúc. | Giữ lịch sử và loại đợt khỏi danh sách nhận đóng góp mới. | Kết thúc |

Các trường dữ liệu đầu vào và điều kiện hợp lệ tương ứng được tổng hợp bên dưới.

: Dữ liệu đầu vào của use case quản lý đợt vận động tự nguyện {#tbl:ch4-dau-vao-quan-ly-dot-van-dong}

| Nhóm dữ liệu | Trường và điều kiện |
|---|---|
| Dữ liệu tác nghiệp | Tên đợt, ngày bắt đầu, ngày kết thúc, mục đích, đơn vị tiếp nhận và trạng thái. Hệ thống sinh mã đợt. |

### UC-12 Ghi nhận đóng góp tự nguyện và xuất phiếu xác nhận

: Đặc tả use case ghi nhận đóng góp và xuất phiếu xác nhận {#tbl:ch4-uc-ghi-nhan-dong-gop}

| Mục | Nội dung |
|---|---|
| Truy vết | US-009 / RAW-022 đến RAW-025 / NFR-03 |
| Tác nhân chính | Thủ quỹ, Kế toán BQT, Quản trị viên BQT |
| Tiền điều kiện | Đã có căn hộ và đợt vận động đang mở. Tác nhân đã đăng nhập. |
| Hậu điều kiện | Lưu khoản đóng góp và xuất phiếu xác nhận tự nguyện riêng. Số tiền nợ bắt buộc của căn hộ giữ nguyên. |

| Bước | Hành động |
|---|---|
| 1 | Tìm căn hộ và chọn đợt vận động đang mở. |
| 2 | Nhập số tiền, người nộp và hình thức thanh toán rồi xác nhận lưu và in phiếu. |
| 3 | Kiểm tra quyền, trạng thái đợt và dữ liệu nhập. |
| 4 | Lưu khoản đóng góp độc lập với hóa đơn bắt buộc. |
| 5 | Xuất phiếu PDF có logo Ban Quản trị, thông tin căn hộ, số tiền và lời cảm ơn. |

| Mã nhánh | Điều kiện kiểm thử | Xử lý mong đợi | Tiếp tục tại |
|---|---|---|---|
| 3a | Đợt đã đóng hoặc căn hộ không hợp lệ. | Từ chối ghi nhận và yêu cầu chọn lại. | Bước 1 |
| 3b | Số tiền âm. | Thông báo lỗi và chặn lưu. | Bước 2 |
| 3c | Số tiền bằng 0 VNĐ. | Chấp nhận giá trị 0. Hộ không phát sinh nợ hay nghĩa vụ thu. | Bước 4 |

Các trường dữ liệu đầu vào và điều kiện hợp lệ tương ứng được tổng hợp bên dưới.

: Dữ liệu đầu vào của use case ghi nhận đóng góp và xuất phiếu xác nhận {#tbl:ch4-dau-vao-ghi-nhan-dong-gop}

| Nhóm dữ liệu | Trường và điều kiện |
|---|---|
| Dữ liệu tác nghiệp | Mã căn, đợt vận động, số tiền từ 0 VNĐ, tên người nộp và hình thức tiền mặt hoặc chuyển khoản. |

Đăng nhập là tiền điều kiện của các nghiệp vụ cần phân quyền. Đặc tả đăng nhập và đổi mật khẩu được trình bày tại Phụ lục B, Bảng \ref{tbl:ch4-uc-xac-thuc-doi-mat-khau}.

## Quy tắc nghiệp vụ

: Quy tắc nghiệp vụ {#tbl:ch4-quy-tac-nghiep-vu}

| Mã | Quy tắc | Ví dụ áp dụng | Nguồn | Use case liên quan |
|---|---|---|---|---|
| QT-01 | Phí dịch vụ từ 2,500 đến 16,500 VNĐ/m²/tháng. Phí quản lý tối thiểu 7,000 VNĐ/m²/tháng. | 2,500 và 16,500 hợp lệ với phí dịch vụ. Phí quản lý 6,999 bị từ chối. | US-005 | UC-09 |
| QT-02 | Tính phí theo diện tích thông thủy dương. Hóa đơn mới mang trạng thái Chưa thanh toán. | Căn 80 m² với hai đơn giá 2,500 và 7,000 phải nộp 760,000 VNĐ. Diện tích 0 m² phải được cảnh báo. | US-001, US-006 | UC-01, UC-10 |
| QT-03 | Mỗi căn chỉ có một hóa đơn bắt buộc cho một kỳ. Việc lập bảng kê và ghi nhận thanh toán dùng giao dịch có hoàn tác khi lỗi. | Lập lại kỳ 12/2026 không tạo hóa đơn thứ hai cho cùng căn. Hai lần thu đồng thời chỉ được ghi nhận một lần. | US-006, US-007, kế hoạch Sprint 2–4 | UC-04, UC-10 |
| QT-04 | Đợt vận động phải có tên và ngày kết thúc không trước ngày bắt đầu. Chỉ đợt đang phát động được chọn để thu. | Bắt đầu 10/12/2026, kết thúc 09/12/2026 thì không được lưu. | US-008 | UC-11, UC-12 |
| QT-05 | Khoản tự nguyện từ 0 VNĐ, không tính theo diện tích. Phiếu xác nhận tách riêng khỏi phiếu thu bắt buộc. Không tính nợ, phạt hay cưỡng thu khoản tự nguyện. | Hộ đóng 0 VNĐ không phát sinh nợ. Hộ nộp 200,000 VNĐ được cấp phiếu xác nhận riêng. | US-009, US-011, phụ lục tuân thủ pháp lý | UC-05, UC-06, UC-12 |
| QT-06 | Cư trú gồm Thường trú, Tạm trú và Tạm vắng. Hai trạng thái tạm phải có khoảng ngày hợp lệ. | Tạm vắng từ 10/12/2026 đến 12/12/2026 hợp lệ. Thiếu một đầu mút thì không lưu. | US-003, quy chuẩn dự án | UC-03 |
| QT-07 | CCCD có đúng 12 chữ số và duy nhất toàn hệ thống. | Chuỗi 11 chữ số hoặc mã 12 chữ số đã gắn với người khác bị từ chối. | US-001, US-002, quy chuẩn dự án | UC-02, UC-03 |
| QT-08 | Trên giao diện, Excel và PDF ở chế độ công khai sảnh, báo cáo quỹ ẩn hoàn toàn CCCD, số điện thoại, hình thức nộp và mã phiếu, đồng thời loại bỏ các dòng đóng góp 0 VNĐ khỏi danh sách công khai. | Khoản đóng góp 200,000 VNĐ xuất hiện trong danh sách công khai với các trường được phép hiển thị. Khoản đóng góp 0 VNĐ chỉ xuất hiện trong danh sách đối soát nội bộ. | US-010, NFR-02, mục 2.5 của phụ lục tuân thủ pháp lý | UC-05 |
| QT-09 | Chỉ Quản trị viên quản lý tài khoản. Tài khoản vô hiệu hóa luôn bị chặn đăng nhập. Mật khẩu khởi tạo và cấp lại dùng BCrypt với hệ số 10. | Sau khi vô hiệu hóa một tài khoản, một lần nhập đúng mật khẩu vẫn bị từ chối. | US-SEC-01, quy chuẩn dự án | UC-07, UC-13 |
| QT-10 | Sai mật khẩu lần thứ năm liên tiếp khóa 15 phút. Hết hạn thì xóa khóa và đặt bộ đếm về 0. Đổi mật khẩu yêu cầu mật khẩu mới ít nhất 8 ký tự. | Khóa lúc 09:00 thì lần thử lúc 09:14 còn bị chặn. Từ 09:15, hệ thống xét lần thử mới. | US-SEC-02, quy chuẩn dự án | UC-13 |

: Ma trận quyền theo đặc tả và kế hoạch triển khai {#tbl:ch4-ma-tran-phan-quyen}

| Chức năng | Quản trị viên BQT | Kế toán BQT | Thủ quỹ |
|---|---|---|---|
| Quản lý tài khoản, phân vai và đổi trạng thái | Có | Không | Không |
| Đăng nhập và đổi mật khẩu của chính mình | Có | Có | Có |
| Xem và xuất báo cáo cư dân có dữ liệu cá nhân | Có | Có | Không |
| Cấu hình biểu phí và lập hóa đơn tháng | Có | Có | Không |
| Tra cứu để thu tại quầy, gạch nợ và in phiếu thu | Có | Có | Có |
| Quản lý đợt vận động | Có | Có | Không |
| Ghi nhận đóng góp và in phiếu xác nhận | Có | Có | Có |
| Xuất báo cáo quỹ và công nợ | Có | Có | Không |

Quyền thao tác tại quầy giới hạn ở các giao dịch được phân công. Khi xuất báo cáo quỹ để công khai, tác nhân có quyền xuất vẫn phải áp dụng chế độ công khai để bảo vệ dữ liệu cá nhân.

## Yêu cầu phi chức năng

Các ngưỡng trong bảng lấy từ đặc tả yêu cầu và bảng yêu cầu phi chức năng của dự án. Kết quả đo thực tế thuộc phần kiểm thử và nghiệm thu.

: Yêu cầu phi chức năng {#tbl:ch4-yeu-cau-phi-chuc-nang}

| Mã | Nhóm | Yêu cầu | Chỉ số và mức cần đạt | Cách kiểm tra |
|---|---|---|---|---|
| NFR-01 | Hiệu năng | Đáp ứng thao tác tra cứu, lập kỳ và xuất báo cáo giờ cao điểm. | Ít nhất 200 người dùng đồng thời với dữ liệu 5 năm và ít nhất 500 hộ. Tra cứu hoặc chuyển trang tối đa 3 giây, lập kỳ tối đa 30 giây, xuất báo cáo 5 năm tối đa 10 giây. | Chạy kiểm thử tải với dữ liệu giả lập, ghi quy mô và thời gian từng thao tác. Đo riêng PDF hành chính theo ngưỡng dưới 3 giây của US-004. |
| NFR-02 | Bảo mật và riêng tư | Bảo vệ tài khoản, dữ liệu cá nhân và kết nối cơ sở dữ liệu. | Khóa 15 phút sau 5 lần sai liên tiếp. Mật khẩu băm bằng BCrypt. Truy cập sai quyền bị chặn. Chế độ công khai sảnh ẩn hoàn toàn CCCD, số điện thoại, hình thức nộp và mã phiếu, đồng thời loại bỏ các dòng đóng góp 0 VNĐ trên giao diện, Excel và PDF. Kết nối cơ sở dữ liệu dùng TLS. | Dùng mốc thời gian kiểm soát được, thử quyền theo vai trò và đối chiếu bản ghi mật khẩu. Kiểm tra bốn trường bị ẩn và các dòng 0 VNĐ bị loại khỏi danh sách công khai trên HTML, Excel và PDF. Xác nhận TLS trên môi trường nghiệm thu. |
| NFR-03 | Toàn vẹn | Tính tiền chính xác, lưu vết và bảo toàn dữ liệu khi giao dịch lỗi. | 100% ca tính phí trên bộ dữ liệu mẫu khớp số đối soát. Tiền dùng số thập phân chính xác. Có hoàn tác khi giao dịch lỗi và có nhật ký thao tác sửa, xóa. | Đối chiếu phép tính bằng dữ liệu mẫu. Kiểm tra kiểu dữ liệu, hoàn tác, thu đồng thời và nhật ký trên PostgreSQL. |
| NFR-04 | Khả dụng | Giao diện tiếng Việt rõ ràng và phù hợp thao tác tại quầy. | Cỡ chữ tối thiểu 12 pt. Người mới tự thao tác luồng chính sau tối đa 30 phút hướng dẫn. Ghi nhận nộp phí tối đa 3 lần bấm. Điểm SUS từ 70. | Kiểm tra hiển thị và thông báo lỗi. Trong UAT, thống nhất điểm bắt đầu của luồng thu, đếm thao tác, ghi thời gian hướng dẫn và thu phiếu SUS. |
| NFR-05 | Tin cậy | Duy trì vận hành và khả năng khôi phục dữ liệu. | Tính sẵn sàng ít nhất 99% trong giờ hành chính. Sao lưu PostgreSQL hằng ngày. Phục hồi thử tối đa 1 giờ và mất tối đa 24 giờ dữ liệu. | Theo dõi thời gian gián đoạn trong kỳ đo. Kiểm tra lịch sao lưu và phục hồi thử trên môi trường cô lập, ghi thời gian và mốc dữ liệu phục hồi. |

## Đóng góp và sử dụng AI trong chương

: Đóng góp và sử dụng AI trong Chương 4 {#tbl:ch4-dong-gop-va-su-dung-ai-trong-chuong-4}

| Sản phẩm | Người phụ trách soạn | Người rà soát | Mức AI | Mã nhật ký | Minh chứng |
|---|---|---|---|---|---|
| Tác nhân và danh sách use case | Khánh | Huy | 0 | Không phát sinh mã AI | Phân công Chương 4 |
| Đặc tả use case do Huy phụ trách, gồm cả Phụ lục B | Huy | Sơn ở Chương 4, Khánh ở Phụ lục B | 0 | Không phát sinh mã AI | Đặc tả use case và Phụ lục B |
| Đặc tả use case, quy tắc nghiệp vụ, phân quyền và NFR do Hoà phụ trách, gồm cả Phụ lục B | Hoà | Huy ở Chương 4, Khánh ở Phụ lục B | 0 | Không phát sinh mã AI | Đặc tả yêu cầu và Phụ lục B |
