<!--
Người viết: Nguyễn Hợp Huy | Rà soát: Phạm Nam Khánh | Hạn: 24/12 18:00 | Đầu vào: Ch4.3a | Đầu ra: PL B (phân hệ Sơn)
Nguồn tái sử dụng trong repo:
<<<<<<< HEAD
  - (không có)
Hướng dẫn của template:
  - Dùng cùng mẫu với bảng được dẫn. Nội dung chưa thực hiện ghi rõ "Chưa có".
Trạng thái: Chưa bắt đầu
-->

<!-- Bổ sung đặc tả UC/màn hình còn lại thuộc phân hệ Sơn (dùng cùng mẫu Bảng 4.3/4.4) -->
=======
  - docs/04_final_report/chapters/04b_dac_ta_uc_huy.md
  - docs/01_requirements_and_planning/05_chi_tiet_us_va_acceptance_criteria.md
  - database/schema.sql
  - Mã nguồn Service, Controller, Filter, Repository và DTO phân hệ Sơn
Ghi chú đồng bộ C3:
  - Tại thời điểm soạn thảo, tệp 04a_tac_nhan_uc_khanh.md và mục 9 của 00_so_ma_dinh_danh.md (C3) chưa chốt danh sách mã UC chính thức; tài liệu tạm dùng mã UC-B01, UC-B02 và UC-B03 (nối tiếp nhóm UC-01 đến UC-06 tại 04b_dac_ta_uc_huy.md) và cần đồng bộ mã cùng tên tác nhân sau khi C3 hoàn tất.
Hướng dẫn của template:
  - Dùng cùng mẫu với bảng được dẫn. Nội dung chưa thực hiện ghi rõ "Chưa có".
Trạng thái: Chờ rà soát
-->

## Đặc tả use case bổ trợ phân hệ quản lý căn hộ, cư dân và báo cáo tài chính

Mục này bổ sung đặc tả chi tiết cho ba use case bổ trợ còn lại thuộc phân hệ quản lý căn hộ, hộ gia đình, cư dân và báo cáo tài chính, nhằm hoàn thiện bức tranh nghiệp vụ nối tiếp sáu use case cốt lõi (`UC-01` đến `UC-06`) đã trình bày tại Chương \ref{sec:ch4}. Các use case bổ trợ bao gồm cập nhật hồ sơ chủ hộ dùng chung, quản lý giấy tờ đính kèm hồ sơ nhân khẩu và tra cứu nhanh kèm lọc danh sách nhân khẩu. Toàn bộ đặc tả tuân thủ thống nhất cấu trúc hai bảng và quy ước đánh mã nhánh theo bước phát sinh để ánh xạ trực tiếp sang bộ ca kiểm thử của hệ thống.

### UC-B01: Cập nhật hồ sơ chủ hộ dùng chung

Use case cho phép chỉnh sửa thông tin cá nhân dùng chung của chủ hộ hiện tại thuộc một căn hộ đã có hộ gia đình đang hoạt động, đồng thời bảo toàn lịch sử chủ hộ dạng bản chụp bất biến cho mọi hộ gia đình tham chiếu cùng cá nhân đó. Luồng xử lý và dữ liệu đầu vào được đặc tả tại Bảng \ref{tbl:pl-b-uc-cap-nhat-ho-so-chu-ho} và Bảng \ref{tbl:pl-b-dau-vao-cap-nhat-ho-so-chu-ho}.

: Đặc tả use case UC-B01 Cập nhật hồ sơ chủ hộ dùng chung {#tbl:pl-b-uc-cap-nhat-ho-so-chu-ho}

| Mục | Nội dung |
|---|---|
| Mã use case | `UC-B01` |
| Tên use case | Cập nhật hồ sơ chủ hộ dùng chung |
| Truy vết | `US-001`, `RAW-002`, `NFR-02`, `NFR-03` |
| Tác nhân chính | Quản trị viên BQT, Kế toán BQT |
| Tiền điều kiện | Tác nhân đã đăng nhập bằng tài khoản đang hoạt động thuộc vai trò Quản trị viên BQT hoặc Kế toán BQT; căn hộ mục tiêu đã tồn tại và có một hộ gia đình đang hoạt động gắn với chủ hộ. |
| Hậu điều kiện | Thành công: Hồ sơ cá nhân dùng chung của chủ hộ được cập nhật sau chuẩn hóa; nếu dữ liệu có thay đổi thực tế, bản chụp bất biến trước và sau thay đổi cùng nhật ký kiểm toán được ghi đồng loạt cho mọi hộ gia đình có cùng chủ hộ trong cùng giao dịch nguyên tử; nếu dữ liệu không đổi, hệ thống bỏ qua ghi lịch sử và nhật ký. Thất bại: Toàn bộ giao dịch bị hoàn tác, hồ sơ cá nhân, lịch sử chủ hộ và nhật ký kiểm toán không thay đổi. |
| Quy tắc nghiệp vụ liên quan | Chủ hộ tham chiếu hồ sơ cá nhân dùng chung nên mỗi lần thay đổi thông tin phải lưu bản chụp bất biến cho tất cả các hộ có cùng chủ hộ. Họ tên bắt buộc, cắt khoảng trắng thừa, tối đa 100 ký tự; CCCD đúng 12 chữ số và duy nhất toàn hệ thống; số điện thoại đúng 10 chữ số; email tùy chọn, tối đa 255 ký tự, lưu chữ thường và phải đầy đủ, duy nhất nếu chủ hộ đang gắn tài khoản hệ thống. Thao tác ghi dùng giao dịch mức cô lập đọc đã cam kết kèm khóa ghi hộ gia đình và đối chiếu mã chủ hộ dự kiến. Lịch sử chủ hộ và nhật ký kiểm toán chỉ cho phép thêm mới. |

| Bước | Thực hiện bởi | Hành động |
|---|---|---|
| 1 | Tác nhân | Mở trang quản lý chủ hộ của một căn hộ đã có chủ hộ hiện hành và chọn chức năng sửa hồ sơ chủ hộ. |
| 2 | Hệ thống | Xác thực lại trạng thái hoạt động và quyền Quản trị viên BQT hoặc Kế toán BQT từ phiên đăng nhập phía máy chủ, tải thông tin căn hộ, hồ sơ chủ hộ hiện tại, lịch sử chủ hộ mới nhất trước, điền sẵn biểu mẫu và nhúng mã chủ hộ dự kiến. |
| 3 | Tác nhân | Chỉnh sửa thông tin cá nhân dùng chung của chủ hộ gồm họ tên, số CCCD, số điện thoại và email tùy chọn, sau đó xác nhận lưu thông tin. |
| 4 | Hệ thống | Xác thực định dạng dữ liệu đầu vào gồm các trường bắt buộc, giới hạn độ dài, định dạng CCCD 12 chữ số, số điện thoại 10 chữ số và định dạng email hợp lệ nếu có nhập. |
| 5 | Hệ thống | Mở giao dịch nguyên tử với mức cô lập đọc đã cam kết và chiếm khóa ghi hộ gia đình; truy vấn hộ đang hoạt động của căn hộ và đối chiếu mã chủ hộ dự kiến khớp với chủ hộ hiện hành trong cơ sở dữ liệu. |
| 6 | Hệ thống | Kiểm tra số CCCD không trùng với hồ sơ cá nhân khác, lập bản chụp bất biến trước khi sửa, chuẩn hóa chuỗi cùng email chữ thường rồi cập nhật hồ sơ cá nhân dùng chung và so sánh bản chụp trước với sau khi sửa. |
| 7 | Hệ thống | Nếu hồ sơ sau chuẩn hóa có thay đổi thực tế, ghi đồng loạt bản chụp bất biến vào bảng lịch sử chủ hộ và bản ghi nhật ký kiểm toán cập nhật hồ sơ cho toàn bộ các hộ gia đình tham chiếu cùng chủ hộ đó. |
| 8 | Hệ thống | Xác nhận giao dịch, chuyển hướng về màn hình chi tiết chủ hộ của căn hộ và hiển thị thông báo lưu thông tin chủ hộ thành công. |

| Mã nhánh | Điều kiện | Xử lý của hệ thống | Tiếp tục tại |
|---|---|---|---|
| 2a | Tài khoản bị khóa, không tồn tại hoặc không thuộc vai trò Quản trị viên BQT hay Kế toán BQT. | Từ chối truy cập với mã lỗi không đủ quyền và không hiển thị biểu mẫu sửa hồ sơ. | Kết thúc use case |
| 2b | Mã căn hộ không tồn tại trong cơ sở dữ liệu. | Báo lỗi không tìm thấy căn hộ và giữ nguyên trạng thái dữ liệu. | Kết thúc use case |
| 4a | Thiếu họ tên, CCCD hoặc số điện thoại; họ tên vượt quá 100 ký tự; CCCD sai 12 chữ số; số điện thoại sai 10 chữ số; hoặc email sai định dạng hay vượt quá 255 ký tự. | Chặn lưu, giữ nguyên dữ liệu đã nhập và hiển thị thông báo lỗi tương ứng tại từng trường vi phạm. | Bước 3 |
| 5a | Căn hộ chưa có hộ gia đình đang hoạt động tại thời điểm gửi yêu cầu cập nhật hồ sơ. | Chặn lưu, hoàn tác giao dịch và thông báo căn hộ chưa có hộ gia đình đang hoạt động. | Kết thúc use case |
| 5b | Mã chủ hộ dự kiến không khớp chủ hộ hiện hành do phiên làm việc khác vừa thay đổi chủ hộ trước đó. | Chặn ghi đè dữ liệu từ phiên cũ, hoàn tác giao dịch và yêu cầu tác nhân tải lại trang trước khi thao tác lại. | Bước 1 |
| 6a | Số CCCD mới đã thuộc về một hồ sơ cá nhân khác trong hệ thống. | Chặn lưu, hoàn tác giao dịch và hiển thị thông báo số CCCD đã thuộc về một hồ sơ khác. | Bước 3 |
| 6b | Dữ liệu sau khi cắt khoảng trắng thừa và chuẩn hóa email chữ thường hoàn toàn giống bản chụp trước khi sửa. | Bỏ qua ghi lịch sử chủ hộ và nhật ký kiểm toán để tránh bản ghi dư thừa, hoàn tất giao dịch và quay về trang chi tiết chủ hộ. | Bước 8 |
| 7a | Chủ hộ đang gắn tài khoản hệ thống nhưng email bị xóa rỗng hoặc trùng email tài khoản khác, hoặc phát sinh lỗi cơ sở dữ liệu hay giao dịch. | Bắt lỗi ràng buộc cơ sở dữ liệu hoặc lỗi giao dịch, hoàn tác toàn bộ thay đổi trên hồ sơ cá nhân, lịch sử và nhật ký, đồng thời hiển thị thông báo không thể lưu thay đổi chủ hộ. | Bước 3 |

: Dữ liệu đầu vào của use case UC-B01 {#tbl:pl-b-dau-vao-cap-nhat-ho-so-chu-ho}

| STT | Trường dữ liệu | Mô tả | Bắt buộc | Điều kiện hợp lệ | Ví dụ |
|---|---|---|---|---|---|
| 1 | Họ và tên chủ hộ | Họ tên đầy đủ của chủ hộ dùng chung | Có | Chuỗi không trống, cắt khoảng trắng hai đầu, tối đa 100 ký tự | Nguyễn Văn An |
| 2 | Số CCCD | Số căn cước công dân định danh cá nhân | Có | Đúng 12 chữ số từ 0 đến 9, duy nhất toàn hệ thống | 00120000xxxx |
| 3 | Số điện thoại | Số điện thoại liên hệ của chủ hộ | Có | Đúng 10 chữ số từ 0 đến 9 | 0912345678 |
| 4 | Email | Thư điện tử liên hệ của chủ hộ | Không | Đúng định dạng email, tối đa 255 ký tự, lưu chữ thường; bắt buộc và duy nhất nếu gắn tài khoản | an.nguyen@example.com |
| 5 | Mã chủ hộ dự kiến | Mã chủ hộ hiện hành lúc mở biểu mẫu để phát hiện phiên cũ | Hệ thống tự điền | Số nguyên dương khớp mã chủ hộ hiện tại của hộ đang hoạt động | 12 |

### UC-B02: Quản lý giấy tờ đính kèm hồ sơ nhân khẩu

Use case hỗ trợ đính kèm, xem trước trực tiếp trên trình duyệt và tải xuống các tệp ảnh hoặc tài liệu PDF minh chứng cư trú của từng nhân khẩu, bảo đảm kiểm soát chặt chẽ dung lượng, định dạng thật của tệp và phân quyền sở hữu theo hồ sơ. Chi tiết đặc tả và dữ liệu đầu vào được trình bày tại Bảng \ref{tbl:pl-b-uc-giay-to-dinh-kem-nhan-khau} và Bảng \ref{tbl:pl-b-dau-vao-giay-to-dinh-kem-nhan-khau}.

: Đặc tả use case UC-B02 Quản lý giấy tờ đính kèm hồ sơ nhân khẩu {#tbl:pl-b-uc-giay-to-dinh-kem-nhan-khau}

| Mục | Nội dung |
|---|---|
| Mã use case | `UC-B02` |
| Tên use case | Quản lý giấy tờ đính kèm hồ sơ nhân khẩu |
| Truy vết | `US-002`, `RAW-008`, `NFR-02`, `NFR-03` |
| Tác nhân chính | Quản trị viên BQT, Kế toán BQT |
| Tiền điều kiện | Tác nhân đã đăng nhập bằng tài khoản đang hoạt động thuộc vai trò Quản trị viên BQT hoặc Kế toán BQT; hồ sơ nhân khẩu mục tiêu đã tồn tại. Với thao tác xem trước hoặc tải xuống, bản ghi giấy tờ đã gắn với đúng nhân khẩu đó và tệp vật lý còn khả dụng trên máy chủ. |
| Hậu điều kiện | Thành công khi tải lên: Tệp nhị phân được lưu trên ổ đĩa dưới tên ngẫu nhiên dạng UUID trong thư mục lưu trữ đã chuẩn hóa; metadata tài liệu và nhật ký kiểm toán được thêm mới trong cùng giao dịch nguyên tử; giấy tờ xuất hiện trên danh sách đính kèm. Thành công khi xem trước hoặc tải xuống: Trình duyệt nhận đúng nội dung tệp kèm kiểu MIME, dung lượng và tiêu đề hiển thị trực tiếp hoặc tải về bằng tên gốc đã chuẩn hóa. Thất bại: Yêu cầu bị từ chối kèm thông báo lỗi; nếu thao tác lưu metadata hoặc nhật ký vào cơ sở dữ liệu phát sinh ngoại lệ trong quá trình ghi thì tệp vừa ghi trên ổ đĩa tự động bị xóa và giao dịch được hoàn tác. |
| Quy tắc nghiệp vụ liên quan | Loại giấy tờ chỉ nhận bốn giá trị cố định gồm CCCD mặt trước, CCCD mặt sau, Hợp đồng thuê nhà và Giấy tờ khác. Dung lượng mỗi tệp từ 1 byte đến tối đa 5 MB (5,242,880 byte), được kiểm soát sớm bằng bộ lọc trước bước kiểm tra CSRF và kiểm tra lại tại tầng dịch vụ. Chỉ chấp nhận ảnh JPEG, PNG, WEBP và PDF theo danh sách cho phép kết hợp đối chiếu chữ ký nhị phân đầu tệp để chặn giả mạo phần mở rộng. Tên tệp gốc được làm sạch ký tự điều khiển và đường dẫn, tối đa 255 ký tự; tên tệp lưu trữ sinh ngẫu nhiên dạng UUID chống truy cập đường dẫn trái phép. Metadata chỉ cho phép thêm mới; xem trước và tải xuống bắt buộc khớp đồng thời mã tài liệu với mã nhân khẩu sở hữu. |

| Bước | Thực hiện bởi | Hành động |
|---|---|---|
| 1 | Tác nhân | Mở màn hình chỉnh sửa hồ sơ của một nhân khẩu hiện có và di chuyển tới khu vực tệp đính kèm. |
| 2 | Hệ thống | Xác thực lại quyền Quản trị viên BQT hoặc Kế toán BQT, nạp thông tin nhân khẩu cùng danh sách giấy tờ đính kèm hiện có sắp xếp mới nhất trước. |
| 3 | Tác nhân | Chọn loại giấy tờ trong danh mục cố định, chọn tệp ảnh hoặc PDF từ thiết bị và xác nhận tải tệp lên. |
| 4 | Hệ thống | Kiểm soát sớm giới hạn dung lượng multipart tại bộ lọc trước bước kiểm tra CSRF; sau khi qua bộ lọc, xác thực lại tài khoản thao tác, kiểm tra loại giấy tờ đã chọn, tệp không rỗng và dung lượng trong khoảng 1 byte đến 5 MB. |
| 5 | Hệ thống | Chuẩn hóa kiểu MIME theo danh sách cho phép gồm JPEG, PNG, WEBP và PDF, đọc dữ liệu nhị phân của tệp và đối chiếu chữ ký đầu tệp khớp với định dạng khai báo. |
| 6 | Hệ thống | Xác minh nhân khẩu và tài khoản thao tác tồn tại, chuẩn hóa tên tệp gốc, sinh tên lưu trữ ngẫu nhiên dạng UUID nằm an toàn trong thư mục lưu trữ quy định và ghi tệp nhị phân xuống ổ đĩa. |
| 7 | Hệ thống | Mở giao dịch nguyên tử, thêm mới metadata tài liệu vào cơ sở dữ liệu và ghi nhật ký kiểm toán tải lên giấy tờ, sau đó xác nhận giao dịch, chuyển hướng về trang chỉnh sửa nhân khẩu và hiển thị thông báo thành công. |
| 8 | Tác nhân và Hệ thống | Tác nhân chọn xem trước trực tiếp hoặc tải xuống một giấy tờ trong danh sách; Hệ thống xác thực quyền, đối chiếu mã tài liệu thuộc đúng nhân khẩu yêu cầu, kiểm tra đường dẫn an toàn và tệp vật lý còn khả dụng, rồi trả nội dung tệp kèm tiêu đề hiển thị trực tiếp hoặc tải về bằng tên gốc. |

| Mã nhánh | Điều kiện | Xử lý của hệ thống | Tiếp tục tại |
|---|---|---|---|
| 2a | Tài khoản bị khóa, không tồn tại hoặc không thuộc vai trò Quản trị viên BQT hay Kế toán BQT. | Từ chối truy cập với mã lỗi không đủ quyền và không trả danh sách hay nội dung tệp. | Kết thúc use case |
| 2b | Mã nhân khẩu không hợp lệ hoặc không tồn tại trong hệ thống. | Báo lỗi không tìm thấy hồ sơ nhân khẩu yêu cầu. | Kết thúc use case |
| 4a | Dung lượng tệp vượt quá 5 MB bị phát hiện tại bộ lọc multipart trước bước kiểm tra CSRF hoặc tại tầng dịch vụ. | Chặn tải lên, chuyển hướng về trang chỉnh sửa nhân khẩu và hiển thị thông báo dung lượng tệp vượt quá giới hạn tối đa 5 MB. | Bước 3 |
| 4b | Chưa chọn loại giấy tờ, không có tệp đính kèm hoặc tệp có dung lượng 0 byte. | Chặn tải lên và thông báo yêu cầu chọn đầy đủ loại giấy tờ cùng tệp không rỗng. | Bước 3 |
| 5a | Kiểu MIME không nằm trong danh sách ảnh JPEG, PNG, WEBP và PDF, hoặc chữ ký nhị phân đầu tệp không khớp định dạng khai báo. | Từ chối tệp giả mạo phần mở rộng, không ghi xuống ổ đĩa và thông báo định dạng hoặc nội dung tệp không hợp lệ. | Bước 3 |
| 6a | Tên tệp gốc rỗng, chứa ký tự đường dẫn hoặc ký tự điều khiển. | Tự động loại bỏ phần đường dẫn và ký tự điều khiển, cắt tối đa 255 ký tự hoặc gán tên mặc định an toàn theo phần mở rộng rồi tiếp tục lưu. | Bước 7 |
| 6b | Phát sinh lỗi đọc dữ liệu tệp hoặc lỗi ghi tệp xuống thư mục lưu trữ trên ổ đĩa. | Dừng xử lý, không thêm metadata tài liệu và hiển thị thông báo không thể lưu tệp đính kèm. | Bước 3 |
| 7a | Thao tác lưu metadata giấy tờ hoặc nhật ký kiểm toán vào cơ sở dữ liệu phát sinh ngoại lệ trong quá trình ghi. | Tự động xóa tệp vừa ghi trên ổ đĩa trong khối xử lý ngoại lệ, hoàn tác giao dịch cơ sở dữ liệu và báo lỗi tải tệp thất bại. | Bước 3 |
| 8a | Yêu cầu xem trước hoặc tải xuống gửi mã tài liệu không tồn tại hoặc thuộc về một nhân khẩu khác. | Chặn truy cập chéo trái phép giữa các hồ sơ và báo lỗi không tìm thấy tệp đính kèm yêu cầu. | Kết thúc use case |
| 8b | Metadata tài liệu còn trong cơ sở dữ liệu nhưng tệp vật lý trên máy chủ bị thiếu, không đọc được hoặc tên tệp lưu trữ vi phạm quy tắc đường dẫn an toàn. | Từ chối phục vụ tệp và thông báo tệp đính kèm không còn tồn tại trên máy chủ hoặc đường dẫn không hợp lệ. | Kết thúc use case |

: Dữ liệu đầu vào của use case UC-B02 {#tbl:pl-b-dau-vao-giay-to-dinh-kem-nhan-khau}

| STT | Trường dữ liệu | Mô tả | Bắt buộc | Điều kiện hợp lệ | Ví dụ |
|---|---|---|---|---|---|
| 1 | Mã nhân khẩu | Định danh hồ sơ nhân khẩu sở hữu giấy tờ | Có | Số nguyên dương khớp bản ghi nhân khẩu tồn tại | 24 |
| 2 | Loại giấy tờ | Phân loại giấy tờ đính kèm theo danh mục cố định | Có khi tải lên | Chọn từ: CCCD mặt trước, CCCD mặt sau, Hợp đồng thuê nhà, Giấy tờ khác | CCCD mặt trước |
| 3 | Tệp đính kèm | Tệp ảnh hoặc tài liệu PDF minh chứng cư trú | Có khi tải lên | Dung lượng từ 1 byte đến 5 MB; định dạng JPEG, PNG, WEBP hoặc PDF khớp chữ ký nhị phân | cccd-mat-truoc.jpg |
| 4 | Mã tài liệu | Định danh bản ghi tài liệu cần xem trước hoặc tải xuống | Có khi xem hoặc tải | Số nguyên dương tồn tại và gắn với đúng mã nhân khẩu yêu cầu | 7 |

### UC-B03: Tra cứu nhanh và lọc danh sách nhân khẩu

Use case cung cấp công cụ lọc đa tiêu chí và tìm kiếm nhanh danh sách nhân khẩu toàn tòa nhà, tự động tính tuổi, phân nhóm độ tuổi và đếm số giấy tờ đính kèm theo lô để phục vụ quản trị cư dân hằng ngày. Chức năng kết xuất danh sách nhân khẩu ra tệp Excel và PDF thuộc phạm vi phân hệ quản trị báo cáo nhân khẩu học được đặc tả riêng tại Chương \ref{sec:ch4}. Đặc tả chi tiết và dữ liệu đầu vào của use case được trình bày tại Bảng \ref{tbl:pl-b-uc-tra-cuu-loc-nhan-khau} và Bảng \ref{tbl:pl-b-dau-vao-tra-cuu-loc-nhan-khau}.

: Đặc tả use case UC-B03 Tra cứu nhanh và lọc danh sách nhân khẩu {#tbl:pl-b-uc-tra-cuu-loc-nhan-khau}

| Mục | Nội dung |
|---|---|
| Mã use case | `UC-B03` |
| Tên use case | Tra cứu nhanh và lọc danh sách nhân khẩu |
| Truy vết | `US-004`, `RAW-010`, `NFR-01`, `NFR-02` |
| Tác nhân chính | Quản trị viên BQT, Kế toán BQT |
| Tiền điều kiện | Tác nhân đã đăng nhập bằng tài khoản đang hoạt động thuộc vai trò Quản trị viên BQT hoặc Kế toán BQT; hệ thống đã có dữ liệu căn hộ, hộ gia đình và nhân khẩu cư trú. |
| Hậu điều kiện | Thành công: Hiển thị tổng số nhân khẩu khớp bộ lọc, tóm tắt điều kiện đang áp dụng và danh sách nhân khẩu sắp xếp theo tầng, mã căn và mã nhân khẩu kèm số tuổi, phân nhóm tuổi tự động và số lượng giấy tờ đính kèm theo lô; dữ liệu gốc không thay đổi. Thất bại: Hiển thị thông báo điều kiện lọc không hợp lệ và trả danh sách kết quả rỗng. |
| Quy tắc nghiệp vụ liên quan | Khoảng tầng hợp lệ từ 1 đến 30 và tầng bắt đầu không được lớn hơn tầng kết thúc. Mã căn hộ lọc tối đa 20 ký tự, cắt khoảng trắng thừa và chuẩn hóa chữ hoa để khớp chính xác không phân biệt hoa thường. Trạng thái cư trú chỉ nhận Thường trú, Tạm trú, Tạm vắng hoặc để trống để lấy tất cả. Từ khóa tìm kiếm tối đa 100 ký tự, tìm khớp một phần không phân biệt hoa thường trên họ tên, số CCCD hoặc mã căn hộ. Độ tuổi và phân nhóm tuổi gồm Trẻ em dưới 15 tuổi, Độ tuổi lao động từ 15 đến 59 tuổi, Người cao tuổi từ 60 tuổi trở lên và Chưa rõ được tính tự động theo múi giờ Việt Nam. Số lượng giấy tờ đính kèm được tổng hợp theo lô trong một truy vấn gộp nhằm bảo đảm hiệu năng. |

| Bước | Thực hiện bởi | Hành động |
|---|---|---|
| 1 | Tác nhân | Truy cập màn hình Quản lý nhân khẩu từ thanh điều hướng của hệ thống. |
| 2 | Hệ thống | Xác thực lại tài khoản đang hoạt động có quyền Quản trị viên BQT hoặc Kế toán BQT, nạp danh mục trạng thái cư trú và hiển thị danh sách toàn bộ nhân khẩu mặc định theo thứ tự tầng, mã căn và mã nhân khẩu. |
| 3 | Tác nhân | Nhập một hoặc kết hợp các tiêu chí lọc gồm tầng từ, tầng đến, mã căn hộ, trạng thái cư trú và từ khóa tìm kiếm, sau đó chọn Lọc danh sách. |
| 4 | Hệ thống | Kiểm tra hợp lệ dữ liệu biểu mẫu lọc gồm biên số tầng từ 1 đến 30, độ dài mã căn hộ tối đa 20 ký tự, giá trị trạng thái cư trú hợp lệ và độ dài từ khóa tối đa 100 ký tự. |
| 5 | Hệ thống | Kiểm tra điều kiện tầng bắt đầu nhỏ hơn hoặc bằng tầng kết thúc, chuẩn hóa mã căn sang chữ hoa sau khi cắt khoảng trắng thừa và chuyển từ khóa sang chữ thường dạng mẫu khớp một phần. |
| 6 | Hệ thống | Thực thi truy vấn đọc danh sách nhân khẩu thỏa toàn bộ tiêu chí lọc cùng thông tin cá nhân, hộ và căn hộ theo thứ tự tầng, mã căn và mã nhân khẩu; nếu có kết quả thì chạy một truy vấn đếm gộp số lượng giấy tờ đính kèm theo lô cho toàn bộ danh sách. |
| 7 | Hệ thống | Tính số tuổi nguyên và phân nhóm tuổi tự động theo múi giờ Việt Nam cho từng bản ghi, rồi hiển thị tổng số nhân khẩu, tóm tắt bộ lọc hiện tại và bảng danh sách nhân khẩu lên màn hình. |

| Mã nhánh | Điều kiện | Xử lý của hệ thống | Tiếp tục tại |
|---|---|---|---|
| 2a | Tài khoản bị khóa, không tồn tại hoặc không thuộc vai trò Quản trị viên BQT hay Kế toán BQT. | Từ chối truy cập với mã lỗi không đủ quyền và không hiển thị danh sách nhân khẩu. | Kết thúc use case |
| 3a | Tác nhân để trống toàn bộ tiêu chí lọc hoặc chọn thao tác Xóa bộ lọc. | Khôi phục bộ lọc mặc định, nạp toàn bộ danh sách nhân khẩu trong tòa nhà và hiển thị nhãn bộ lọc Tất cả căn hộ. | Bước 6 |
| 4a | Tầng từ hoặc tầng đến nằm ngoài khoảng 1 đến 30, mã căn vượt quá 20 ký tự, từ khóa vượt quá 100 ký tự hoặc giá trị trạng thái cư trú không hợp lệ. | Không truy vấn cơ sở dữ liệu, trả danh sách kết quả rỗng và hiển thị thông báo dữ liệu lọc không hợp lệ ngay tại biểu mẫu lọc. | Bước 3 |
| 5a | Tầng bắt đầu lớn hơn tầng kết thúc khi tác nhân nhập cả hai đầu mút khoảng tầng. | Chặn truy vấn tại tầng dịch vụ, trả danh sách kết quả rỗng và hiển thị cảnh báo dữ liệu lọc không hợp lệ. | Bước 3 |
| 6a | Không có nhân khẩu nào thỏa mãn tổ hợp điều kiện lọc đã nhập. | Bỏ qua truy vấn đếm giấy tờ theo lô, hiển thị tổng số 0 nhân khẩu và màn hình trạng thái rỗng kèm tùy chọn xem tất cả nhân khẩu. | Bước 3 |
| 7a | Hồ sơ nhân khẩu chưa khai báo ngày sinh hoặc có ngày sinh lớn hơn ngày hiện tại. | Hiển thị ký hiệu trống cho cột số tuổi và tự động gán nhóm tuổi Chưa rõ mà không làm gián đoạn việc hiển thị danh sách. | Kết thúc use case |

: Dữ liệu đầu vào của use case UC-B03 {#tbl:pl-b-dau-vao-tra-cuu-loc-nhan-khau}

| STT | Trường dữ liệu | Mô tả | Bắt buộc | Điều kiện hợp lệ | Ví dụ |
|---|---|---|---|---|---|
| 1 | Tầng từ | Giới hạn dưới của khoảng tầng cần lọc | Không | Số nguyên từ 1 đến 30, nhỏ hơn hoặc bằng Tầng đến nếu nhập cả hai | 6 |
| 2 | Tầng đến | Giới hạn trên của khoảng tầng cần lọc | Không | Số nguyên từ 1 đến 30, lớn hơn hoặc bằng Tầng từ nếu nhập cả hai | 29 |
| 3 | Mã căn hộ | Mã căn hộ cần lọc chính xác | Không | Chuỗi tối đa 20 ký tự, cắt khoảng trắng thừa, chuẩn hóa chữ hoa không phân biệt hoa thường | P1204 |
| 4 | Trạng thái cư trú | Trạng thái cư trú theo Luật Cư trú 2020 | Không | Chọn từ: Thường trú, Tạm trú, Tạm vắng; bỏ trống để lấy tất cả | Tạm trú |
| 5 | Từ khóa tìm kiếm | Từ khóa tra cứu nhanh nhân khẩu | Không | Chuỗi tối đa 100 ký tự, tìm khớp một phần không phân biệt hoa thường theo họ tên, CCCD hoặc mã căn | Nguyễn Văn An |
>>>>>>> e39f771defe7e8cde9aa4f4a84101c0e346824ba
