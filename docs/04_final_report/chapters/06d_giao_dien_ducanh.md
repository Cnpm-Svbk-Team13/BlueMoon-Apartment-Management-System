<!--
Người viết: Nghiêm Đức Anh | Rà soát: Nguyễn Hợp Huy | Hạn: 23/12 17:00 | Đầu vào: C3 | Đầu ra: Ch6.6
Nguồn tái sử dụng trong repo:
  - src/main/resources/templates/
  - src/main/resources/static/css/app.css
  - src/main/resources/static/js/app.js
  - docs/02_design_and_architecture/architecture.md
Hướng dẫn của template:
  - Đặt bản phác thảo trước khi lập trình; ảnh sản phẩm thật để ở mục 7.3.
  - Đặc tả nêu cả trạng thái lỗi và điều kiện để nút hoạt động.
-->

## Thiết kế giao diện người dùng

### Mục tiêu thiết kế

Giao diện BlueMoon BFMS được thiết kế cho cán bộ Ban Quản trị và nhân viên thu phí, là các nhóm người dùng thường xuyên thao tác với hồ sơ cư dân, khoản thu, hóa đơn và báo cáo. Thiết kế ưu tiên tiếng Việt, bố cục thống nhất, thao tác theo quy trình nghiệp vụ và khả năng nhận biết trạng thái của dữ liệu.

Phần giao diện được tổ chức theo mô hình bố cục dùng chung. Thanh điều hướng bên trái cung cấp các nhóm chức năng theo vai trò. Thanh đầu trang hiển thị người dùng đang đăng nhập, vai trò và thao tác tài khoản. Khu vực nội dung trung tâm hiển thị danh sách, biểu mẫu hoặc báo cáo. Thông báo thành công và lỗi được hiển thị bằng các thông báo tạm thời để người dùng biết kết quả của thao tác vừa thực hiện.

### Luồng chuyển màn hình

: Luồng điều hướng giao diện chính {#tbl:ch6-luong-chuyen-man-hinh}

| Màn hình bắt đầu | Thao tác | Màn hình đích | Điều kiện hoặc trạng thái |
|---|---|---|---|
| Đăng nhập | Xác thực hợp lệ | Trang chủ theo vai trò | Tài khoản hoạt động và thông tin xác thực đúng |
| Đăng nhập | Xác thực không hợp lệ | Đăng nhập | Hiển thị thông báo chung, không tiết lộ trạng thái tài khoản |
| Trang quản trị | Chọn Tài khoản | Danh sách tài khoản | Chỉ hiển thị các thao tác được phép theo vai trò |
| Trang quản trị | Chọn Căn hộ | Danh sách căn hộ | Có thể chuyển sang tạo mới hoặc chỉnh sửa căn hộ |
| Danh sách căn hộ | Chọn Chủ hộ | Hồ sơ và lịch sử chủ hộ | Căn hộ phải tồn tại, dữ liệu lịch sử được tải từ hệ thống |
| Trang quản trị | Chọn Cư dân | Danh sách cư dân | Cho phép lọc, xem, sửa và xuất báo cáo theo quyền |
| Trang quản trị | Chọn Khoản thu | Danh sách khoản thu | Cho phép tạo, sửa và thay đổi trạng thái khoản thu |
| Khoản thu | Chọn Tạo hóa đơn | Danh sách hóa đơn | Hệ thống tạo hóa đơn theo kỳ và dữ liệu diện tích hợp lệ |
| Hóa đơn | Chọn Thu tại quầy | Màn hình thu phí | Hóa đơn chưa thanh toán và người dùng có quyền thu phí |
| Màn hình thu phí | Xác nhận gạch nợ | Màn hình thu phí | Thanh toán thành công thì hiển thị biên lai PDF |
| Trang quản trị | Chọn Quỹ hoặc Báo cáo | Màn hình quỹ, công nợ hoặc báo cáo | Dữ liệu hiển thị theo bộ lọc và chế độ công khai nếu có |

### Bố cục dùng chung

: Thành phần bố cục giao diện dùng chung {#tbl:ch6-bo-cuc-dung-chung}

| Thành phần | Vai trò | Hành vi và ràng buộc |
|---|---|---|
| Thanh điều hướng | Mở các nhóm chức năng của hệ thống | Menu được lọc theo vai trò, người dùng không được cấp quyền không nhìn thấy thao tác tương ứng |
| Thanh đầu trang | Hiển thị người dùng hiện tại và thao tác tài khoản | Có liên kết đổi mật khẩu và đăng xuất, thông tin được lấy từ phiên đăng nhập |
| Vùng nội dung | Hiển thị danh sách, form hoặc báo cáo | Tiêu đề và nút thao tác thay đổi theo màn hình hiện tại |
| Thông báo trạng thái | Phản hồi kết quả thao tác | Thông báo thành công, lỗi nghiệp vụ và lỗi quyền được tách biệt |
| Form nhập liệu | Nhận dữ liệu từ người dùng | Có nhãn rõ ràng, giữ lại dữ liệu hợp lệ khi có lỗi và hiển thị lỗi cạnh trường liên quan |
| Nút thao tác | Gửi yêu cầu hoặc chuyển màn hình | Nút chỉ được hiển thị hoặc kích hoạt khi người dùng có quyền và dữ liệu đáp ứng điều kiện |
| Thành phần thích ứng | Hỗ trợ màn hình nhỏ | Bố cục co giãn, bảng có thể cuộn ngang và các nhóm form được sắp xếp lại trên màn hình hẹp |

### Nhóm màn hình xác thực và quản trị tài khoản

Nhóm màn hình này hỗ trợ đăng nhập, đổi mật khẩu và quản trị tài khoản theo phân quyền vai trò. Mọi thông báo lỗi xác thực đều dùng nội dung chung để tránh tiết lộ trạng thái tài khoản, còn quyền thao tác thực tế do lớp bảo mật và controller quyết định.

: Đặc tả nhóm màn hình xác thực và quản trị tài khoản {#tbl:ch6-dac-ta-tai-khoan}

| Thành phần | Loại | Dữ liệu | Hành vi và ràng buộc | Bước trong use case |
|---|---|---|---|---|
| Tên đăng nhập và mật khẩu | Ô nhập liệu | Username, password | Không để trống, thông báo lỗi đăng nhập dùng nội dung chung | Đăng nhập |
| Nút đăng nhập | Nút gửi form | Dữ liệu xác thực | Gửi yêu cầu khi đủ dữ liệu, chuyển trang theo vai trò khi thành công | Xác thực người dùng |
| Danh sách tài khoản | Bảng dữ liệu | Username, vai trò, trạng thái | Hiển thị các thao tác phù hợp với quyền quản trị | Xem tài khoản |
| Form tài khoản | Biểu mẫu | Username, vai trò, trạng thái hoạt động | Kiểm tra dữ liệu trước khi tạo hoặc cập nhật | Tạo hoặc sửa tài khoản |
| Nút kích hoạt/vô hiệu hóa | Nút hành động | Trạng thái tài khoản | Chỉ hiện với người có quyền, yêu cầu xác nhận trước khi thay đổi | Đổi trạng thái tài khoản |
| Form đổi mật khẩu | Biểu mẫu | Mật khẩu hiện tại, mật khẩu mới, xác nhận | Không hiển thị mật khẩu đã lưu, hiển thị lỗi khi xác nhận không khớp | Đổi mật khẩu |

### Nhóm màn hình căn hộ, hộ gia đình và cư dân

Nhóm màn hình này phục vụ quản lý thông tin căn hộ, hồ sơ và lịch sử thay đổi chủ hộ, cùng hồ sơ cư trú và tài liệu đính kèm. Giao diện tự động phân biệt chế độ tạo mới với chỉnh sửa và ẩn hiện nhóm trường ngày theo trạng thái cư trú.

: Đặc tả nhóm màn hình căn hộ và cư dân {#tbl:ch6-dac-ta-can-ho-cu-dan}

| Thành phần | Loại | Dữ liệu | Hành vi và ràng buộc | Bước trong use case |
|---|---|---|---|---|
| Bộ lọc cư dân | Nhóm ô nhập liệu | Căn hộ, tầng, trạng thái, từ khóa | Có thể kết hợp nhiều điều kiện, danh sách rỗng phải có thông báo rõ ràng | Tra cứu cư dân |
| Form căn hộ | Biểu mẫu | Mã căn, tầng, loại, diện tích, trạng thái | Diện tích phải dương, các trường bắt buộc hiển thị lỗi tại chỗ | Tạo hoặc sửa căn hộ |
| Danh sách căn hộ | Bảng dữ liệu | Mã căn, tầng, diện tích, trạng thái | Có liên kết tới chỉnh sửa và hồ sơ chủ hộ | Xem căn hộ |
| Trạng thái cư trú | Danh sách chọn | Thường trú, Tạm trú, Tạm vắng | Khi chọn Tạm trú hoặc Tạm vắng thì phải nhập khoảng ngày hợp lệ | Tạo hoặc sửa cư dân |
| Khu vực tài liệu | Khu vực tải tệp | Loại tài liệu, tên tệp, kích thước | Chỉ nhận tệp đúng loại và giới hạn, hỗ trợ xem trước hoặc tải xuống theo quyền | Quản lý tài liệu cư dân |
| Lỗi biểu mẫu | Thông báo trạng thái | Nội dung lỗi theo trường | Giữ dữ liệu hợp lệ và yêu cầu sửa trường không hợp lệ | Xử lý dữ liệu sai |

### Nhóm màn hình biểu phí, hóa đơn và thu phí

Nhóm màn hình này phục vụ cấu hình biểu phí bắt buộc, theo dõi hóa đơn theo kỳ và thu phí tại quầy. Giao diện tách biệt rõ khoản phí bắt buộc với quỹ tự nguyện và gửi kèm `expectedVersion` để ngăn xung đột khi gạch nợ đồng thời.

: Đặc tả nhóm màn hình khoản thu, hóa đơn và thu phí {#tbl:ch6-dac-ta-thu-phi}

| Thành phần | Loại | Dữ liệu | Hành vi và ràng buộc | Bước trong use case |
|---|---|---|---|---|
| Danh sách khoản thu | Bảng dữ liệu | Mã, tên, loại, đơn giá, đơn vị tính, trạng thái | Tách khoản phí bắt buộc khỏi quỹ tự nguyện | Xem khoản thu |
| Form khoản thu | Biểu mẫu | Tên, loại, đơn giá, đơn vị tính | Đơn giá và loại khoản thu phải hợp lệ trước khi lưu | Tạo hoặc sửa khoản thu |
| Bộ lọc hóa đơn | Ô nhập liệu | Căn hộ, kỳ thu, trạng thái | Cho phép tra cứu hóa đơn theo căn hộ hoặc kỳ thu | Tra cứu hóa đơn |
| Chi tiết hóa đơn | Thẻ hoặc bảng | Mã hóa đơn, kỳ thu, diện tích, tổng tiền, hạn thanh toán | Hiển thị trạng thái chưa thanh toán hoặc đã thanh toán | Xem hóa đơn |
| Form thu phí | Biểu mẫu | Người nộp, phương thức, `expectedVersion` | Chỉ xác nhận khi hóa đơn chưa thanh toán và phiên bản còn hiệu lực | Thu tiền tại quầy |
| Nút xác nhận gạch nợ | Nút gửi form | Dữ liệu thanh toán | Khi xảy ra giao dịch cạnh tranh, yêu cầu tải lại dữ liệu | Xác nhận thanh toán |
| Liên kết phiếu thu PDF | Liên kết tải tệp | Mã phiếu thu | Chỉ hiển thị sau khi thanh toán thành công | In hoặc tải phiếu thu |

### Nhóm màn hình quỹ và báo cáo

Nhóm màn hình này quản lý đợt vận động quỹ tự nguyện, thu đóng góp tại quầy và xuất các báo cáo công nợ, báo cáo quỹ. Luồng thu đóng góp được tách riêng khỏi thu phí bắt buộc, đồng thời hỗ trợ chế độ công khai ẩn thông tin định danh nhạy cảm.

: Đặc tả nhóm màn hình quỹ và báo cáo {#tbl:ch6-dac-ta-quy-bao-cao}

| Thành phần | Loại | Dữ liệu | Hành vi và ràng buộc | Bước trong use case |
|---|---|---|---|---|
| Danh sách đợt vận động | Bảng dữ liệu | Mã quỹ, tên quỹ, thời gian, trạng thái | Cho phép xem, sửa hoặc đổi trạng thái theo quyền | Quản lý đợt vận động |
| Form đợt vận động | Biểu mẫu | Tên, mục đích, thời gian, tổ chức nhận | Ngày kết thúc không được trước ngày bắt đầu | Tạo hoặc sửa đợt vận động |
| Form đóng góp tại quầy | Biểu mẫu | Quỹ, căn hộ, người đóng góp, số tiền, phương thức | Số tiền không âm, không gộp vào hóa đơn phí bắt buộc | Ghi nhận đóng góp tự nguyện |
| Phiếu xác nhận đóng góp | Liên kết hoặc nút tải | Mã phiếu, số tiền, thời điểm | Tạo phiếu riêng sau khi ghi nhận thành công | In hoặc tải phiếu xác nhận |
| Bộ lọc báo cáo | Nhóm ô nhập liệu | Thời gian, quỹ, căn hộ, trạng thái | Cập nhật danh sách theo điều kiện lọc | Xem báo cáo |
| Chế độ công khai | Công tắc hoặc tham số | Dữ liệu định danh hiển thị | Ẩn hoàn toàn CCCD và số điện thoại khi xuất hoặc hiển thị công khai | Công khai báo cáo |

### Trạng thái lỗi và phản hồi người dùng

: Các trạng thái giao diện cần xử lý {#tbl:ch6-trang-thai-loi}

| Tình huống | Phản hồi giao diện | Điều kiện tiếp tục |
|---|---|---|
| Thiếu trường bắt buộc | Hiển thị lỗi cạnh trường và giữ dữ liệu đã nhập | Người dùng bổ sung trường còn thiếu |
| Sai định dạng hoặc vượt giới hạn | Hiển thị thông báo mô tả quy tắc | Giá trị được sửa đúng quy tắc nghiệp vụ |
| Khoảng ngày cư trú không hợp lệ | Đánh dấu ngày bắt đầu hoặc kết thúc và yêu cầu sửa | Khoảng ngày hợp lệ, phù hợp với trạng thái cư trú |
| Không có quyền | Chuyển tới trang 403 hoặc từ chối thao tác | Người dùng cần đăng nhập bằng vai trò được cấp quyền |
| Không tìm thấy dữ liệu | Hiển thị trạng thái danh sách rỗng | Người dùng thay đổi bộ lọc hoặc tạo bản ghi mới |
| Giao dịch cạnh tranh | Thông báo dữ liệu đã thay đổi và yêu cầu tải lại | Người dùng kiểm tra lại trạng thái trước khi thao tác |
| Lỗi máy chủ | Hiển thị thông báo lỗi chung, không lộ thông tin nội bộ | Người dùng thử lại hoặc chuyển lỗi cho quản trị viên |

### Truy vết yêu cầu và nguyên tắc thiết kế

: Truy vết giữa nhóm giao diện và yêu cầu {#tbl:ch6-truy-vet-giao-dien}

| Yêu cầu | Biểu hiện trên giao diện |
|---|---|
| `US-SEC-01`, `US-SEC-02`, `NFR-02` | Đăng nhập, đổi mật khẩu, menu theo vai trò, trang 403 và thông báo lỗi xác thực chung |
| `US-001` | Danh sách, form và thao tác quản trị tài khoản |
| `US-002`, `US-003`, `US-004` | Quản lý hồ sơ cư dân, trạng thái cư trú, tài liệu và bộ lọc/xuất báo cáo |
| `US-005` | Danh sách và form cấu hình khoản thu |
| `US-006` | Danh sách hóa đơn và màn hình tạo hóa đơn theo kỳ |
| `US-007` | Tra cứu hóa đơn, thu tại quầy, gạch nợ và phiếu thu PDF |
| `US-008`, `US-009` | Quản lý đợt vận động, thu đóng góp và phiếu xác nhận riêng |
| `US-010` | Báo cáo quỹ, bộ lọc và chế độ công khai |
| `US-011` | Tra cứu lịch sử và báo cáo công nợ |
| `NFR-04` | Bố cục tiếng Việt, phản hồi trạng thái, khả năng dùng trên màn hình hẹp |

Thiết kế giao diện chỉ chịu trách nhiệm trình bày dữ liệu, nhận thao tác và hiển thị phản hồi. Các phép tính tiền, kiểm tra quyền, kiểm tra phiên bản hóa đơn và các quy tắc tách quỹ đều được xử lý ở phía máy chủ. Cách thiết kế này giúp giao diện không trở thành nơi chứa logic nghiệp vụ, đồng thời cho phép cùng một quy tắc ở máy chủ được áp dụng nhất quán khi thao tác từ nhiều màn hình.

### Giới hạn của phần thiết kế

Chương này mô tả cấu trúc và hành vi giao diện dựa trên phiên bản mã nguồn hiện tại. Ảnh chụp màn hình có dữ liệu giả lập, kịch bản demo và kết quả kiểm thử chi tiết được trình bày ở Chương 7, Chương 8 và Chương 9. Việc giao diện hiển thị đúng không thay thế cho kiểm thử nghiệp vụ, kiểm thử PostgreSQL hoặc nghiệm thu người dùng.
