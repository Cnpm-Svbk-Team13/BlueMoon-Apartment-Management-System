<!--
Người viết: Nguyễn Hợp Huy | Rà soát: Nguyễn Xuân Sơn | Hạn: 23/12 17:00 | Đầu vào: C1, C3 | Đầu ra: Ch4.3a (Phân hệ Sơn: Căn hộ, Hộ, Cư dân, Thu tiền, Báo cáo)
Nguồn tái sử dụng trong repo:
  - docs/02_design_and_architecture/SRS.md
  - docs/01_requirements_and_planning/05_chi_tiet_us_va_acceptance_criteria.md
<<<<<<< HEAD
Hướng dẫn của template:
  - Chọn nghiệp vụ cốt lõi, không chọn "Đăng nhập". Đánh mã nhánh theo bước phát sinh, ví dụ 6a, 6b. Mỗi nhánh sẽ ứng với ít nhất một test case. Sao chép bộ bảng cho từng use case.
Trạng thái: Chưa bắt đầu
=======
  - database/schema.sql
  - Mã nguồn Service, Controller, DTO phân hệ Sơn
Ghi chú đồng bộ C3:
  - Tại thời điểm soạn thảo, tệp 04a_tac_nhan_uc_khanh.md và mục 9 của 00_so_ma_dinh_danh.md (C3) chưa chốt danh sách mã UC chính thức; tài liệu tạm dùng mã UC-01 đến UC-06 và cần đồng bộ mã cùng tên tác nhân sau khi C3 hoàn tất.
Hướng dẫn của template:
  - Chọn nghiệp vụ cốt lõi, không chọn "Đăng nhập". Đánh mã nhánh theo bước phát sinh, ví dụ 6a, 6b. Mỗi nhánh sẽ ứng với ít nhất một test case. Sao chép bộ bảng cho từng use case.
Trạng thái: Chờ rà soát
>>>>>>> e39f771defe7e8cde9aa4f4a84101c0e346824ba
-->

## Đặc tả use case

<<<<<<< HEAD
<!-- Hướng dẫn mục: Chọn nghiệp vụ cốt lõi, không chọn "Đăng nhập". Đánh mã nhánh theo bước phát sinh, ví dụ 6a, 6b. Mỗi nhánh sẽ ứng với ít nhất một test case. Sao chép bộ bảng cho từng use case. -->

: Đặc tả use case [mã] [tên use case] {#tbl:ch4-dac-ta-use-case-ma-ten-use-case}

| Mục | Nội dung |
|---|---|
|  |  |

| Bước | Thực hiện bởi | Hành động |
|---|---|---|
|  |  |  |

| Mã nhánh | Điều kiện | Xử lý của hệ thống | Tiếp tục tại |
|---|---|---|---|
|  |  |  |  |

: Dữ liệu đầu vào của use case [mã] {#tbl:ch4-du-lieu-dau-vao-cua-use-case-ma}

| STT | Trường dữ liệu | Mô tả | Bắt buộc | Điều kiện hợp lệ | Ví dụ |
|---|---|---|---|---|---|
|  |  |  |  |  |  |
=======
Mục này trình bày đặc tả chi tiết sáu use case cốt lõi thuộc phân hệ quản lý căn hộ, hộ gia đình, cư dân, thu tiền tại quầy và báo cáo tài chính của hệ thống BlueMoon. Phạm vi bao phủ quy trình tạo và cập nhật căn hộ, gán và thay đổi chủ hộ, quản lý nhân khẩu cùng biến động cư trú, gạch nợ hóa đơn bắt buộc kèm in phiếu thu PDF, tổng hợp báo cáo quỹ tự nguyện công khai và báo cáo công nợ phí bắt buộc do Ban Quản trị (BQT) và bộ phận thu ngân vận hành. Các use case bổ trợ như cập nhật hồ sơ chủ hộ dùng chung và quản lý giấy tờ đính kèm nhân khẩu được đặt tại Phụ lục B để giữ dung lượng chương chính tập trung vào luồng nghiệp vụ trọng tâm.

### UC-01: Thêm mới và cập nhật thông tin căn hộ

Use case quản lý danh mục căn hộ làm nền tảng diện tích thông thủy cho toàn bộ quy trình tính phí và quản lý cư trú. Luồng xử lý và dữ liệu đầu vào được đặc tả tại Bảng \ref{tbl:ch4-uc-them-sua-can-ho} và Bảng \ref{tbl:ch4-dau-vao-them-sua-can-ho}.

: Đặc tả use case UC-01 Thêm mới và cập nhật thông tin căn hộ {#tbl:ch4-uc-them-sua-can-ho}

| Mục | Nội dung |
|---|---|
| Mã use case | `UC-01` |
| Tên use case | Thêm mới và cập nhật thông tin căn hộ |
| Truy vết | `US-001`, `RAW-001`, `NFR-02`, `NFR-03` |
| Tác nhân chính | Quản trị viên BQT, Kế toán BQT |
| Tiền điều kiện | Tác nhân đã đăng nhập bằng tài khoản đang hoạt động thuộc vai trò Quản trị viên BQT hoặc Kế toán BQT. Với thao tác cập nhật, bản ghi căn hộ đã tồn tại trong cơ sở dữ liệu. |
| Hậu điều kiện | Thành công: Căn hộ mới được lưu với trạng thái mặc định Còn trống, hoặc căn hộ hiện có được cập nhật đầy đủ; một bản ghi nhật ký kiểm toán được ghi trong cùng giao dịch nguyên tử. Thất bại: Giao dịch bị hoàn tác, dữ liệu căn hộ và nhật ký không thay đổi. |
| Quy tắc nghiệp vụ liên quan | Mã căn hộ chuẩn hóa chữ hoa, cắt khoảng trắng hai đầu, tối đa 20 ký tự và duy nhất toàn tòa nhà. Số tầng từ 1 đến 30. Diện tích thông thủy dương lớn hơn 0, tối đa 10 chữ số phần nguyên và 2 chữ số thập phân. Loại mặt bằng độc lập số tầng. Trạng thái chỉ nhận Còn trống hoặc Đang sử dụng. |

| Bước | Thực hiện bởi | Hành động |
|---|---|---|
| 1 | Tác nhân | Truy cập danh mục quản lý căn hộ, tùy chọn lọc theo tầng từ 1 đến 30, rồi chọn chức năng thêm căn hộ mới hoặc chỉnh sửa một căn hộ hiện có. |
| 2 | Hệ thống | Xác thực lại trạng thái hoạt động và quyền thao tác của tài khoản từ phiên đăng nhập phía máy chủ, sau đó hiển thị biểu mẫu nhập liệu cùng danh mục loại mặt bằng và trạng thái khai thác khi cập nhật. |
| 3 | Tác nhân | Nhập mã căn hộ, số tầng, diện tích thông thủy, loại mặt bằng, trạng thái khai thác khi cập nhật và ghi chú tùy chọn, sau đó xác nhận lưu. |
| 4 | Hệ thống | Kiểm tra định dạng đầu vào, chuẩn hóa mã căn sang chữ hoa, cắt khoảng trắng thừa và chuyển ghi chú trống thành giá trị rỗng. |
| 5 | Hệ thống | Kiểm tra tính duy nhất của mã căn hộ trong cơ sở dữ liệu; với thao tác cập nhật, xác minh bản ghi căn hộ tồn tại và kiểm tra trùng mã nếu mã căn thay đổi. |
| 6 | Hệ thống | Mở giao dịch nguyên tử, lưu bản ghi căn hộ và ghi đồng thời nhật ký kiểm toán kèm mã tài khoản thực hiện, hành động tạo mới hoặc cập nhật và địa chỉ IP nguồn. |
| 7 | Hệ thống | Xác nhận giao dịch, chuyển hướng về màn hình danh sách căn hộ và hiển thị thông báo thành công. |

| Mã nhánh | Điều kiện | Xử lý của hệ thống | Tiếp tục tại |
|---|---|---|---|
| 1a | Tham số lọc tầng nằm ngoài khoảng 1 đến 30. | Từ chối yêu cầu với lỗi dữ liệu không hợp lệ và thông báo số tầng phải từ 1 đến 30. | Kết thúc luồng lọc |
| 2a | Tài khoản bị khóa, không tồn tại hoặc không thuộc vai trò Quản trị viên BQT hay Kế toán BQT. | Từ chối truy cập với mã lỗi không đủ quyền và không hiển thị biểu mẫu. | Kết thúc use case |
| 2b | Tác nhân mở chỉnh sửa một mã định danh căn hộ không tồn tại. | Báo lỗi không tìm thấy căn hộ và giữ nguyên trạng thái dữ liệu. | Kết thúc use case |
| 4a | Thiếu trường bắt buộc, mã căn vượt quá 20 ký tự, số tầng ngoài khoảng 1 đến 30, chưa chọn loại mặt bằng hoặc thiếu trạng thái khi cập nhật. | Chặn lưu, giữ nguyên các giá trị đã nhập và hiển thị thông báo lỗi cạnh từng trường vi phạm. | Bước 3 |
| 4b | Diện tích thông thủy nhỏ hơn hoặc bằng 0, vượt quá 2 chữ số thập phân hoặc vượt giới hạn lưu trữ. | Cảnh báo lỗi diện tích thông thủy không hợp lệ và chặn lưu nhằm bảo đảm tính chính xác khi tính phí. | Bước 3 |
| 5a | Mã căn hộ sau khi chuẩn hóa chữ hoa đã tồn tại ở một căn hộ khác. | Chặn lưu và hiển thị cảnh báo trùng mã căn ngay tại trường mã căn hộ. | Bước 3 |
| 6a | Hai phiên làm việc lưu cùng một mã căn đồng thời gây vi phạm ràng buộc duy nhất dưới cơ sở dữ liệu. | Bắt lỗi ràng buộc duy nhất, hoàn tác giao dịch và hiển thị thông báo trùng mã căn hộ. | Bước 3 |
| 6b | Phát sinh lỗi kết nối hoặc lưu trữ cơ sở dữ liệu khi ghi căn hộ hoặc nhật ký kiểm toán. | Hoàn tác toàn bộ giao dịch để bảo đảm căn hộ và nhật ký không lệch nhau, hiển thị thông báo lưu thất bại. | Bước 3 |

: Dữ liệu đầu vào của use case UC-01 {#tbl:ch4-dau-vao-them-sua-can-ho}

| STT | Trường dữ liệu | Mô tả | Bắt buộc | Điều kiện hợp lệ | Ví dụ |
|---|---|---|---|---|---|
| 1 | Mã căn hộ | Mã định danh duy nhất của căn hộ trong tòa nhà | Có | Chuỗi không trống, tối đa 20 ký tự, chuẩn hóa chữ hoa, duy nhất | P1204 |
| 2 | Số tầng | Tầng tọa lạc của căn hộ | Có | Số nguyên từ 1 đến 30 | 12 |
| 3 | Diện tích thông thủy | Diện tích sử dụng tính bằng m² làm cơ sở tính phí | Có | Số thập phân lớn hơn 0, tối đa 10 chữ số nguyên và 2 chữ số thập phân | 82.50 |
| 4 | Loại mặt bằng | Phân loại không gian độc lập với số tầng | Có | Chọn từ danh mục: Kiot, Thương mại, Căn hộ ở, Penthouse | Căn hộ ở |
| 5 | Trạng thái khai thác | Tình trạng sử dụng hiện tại của căn hộ | Có khi cập nhật | Chọn từ danh mục: Còn trống, Đang sử dụng; tạo mới mặc định Còn trống | Đang sử dụng |
| 6 | Ghi chú | Thông tin mô tả bổ sung về căn hộ | Không | Chuỗi văn bản tùy chọn; chuỗi toàn khoảng trắng được lưu rỗng | Căn góc hướng Đông Nam |

### UC-02: Gán và thay đổi chủ hộ của căn hộ

Use case gắn kết mỗi căn hộ với tối đa một hộ gia đình đang hoạt động và bảo toàn lịch sử chủ hộ dạng bản chụp bất biến để phục vụ đối soát. Chi tiết đặc tả và dữ liệu đầu vào được trình bày tại Bảng \ref{tbl:ch4-uc-gan-thay-chu-ho} và Bảng \ref{tbl:ch4-dau-vao-gan-thay-chu-ho}.

: Đặc tả use case UC-02 Gán và thay đổi chủ hộ của căn hộ {#tbl:ch4-uc-gan-thay-chu-ho}

| Mục | Nội dung |
|---|---|
| Mã use case | `UC-02` |
| Tên use case | Gán và thay đổi chủ hộ của căn hộ |
| Truy vết | `US-001`, `RAW-002`, `NFR-02`, `NFR-03` |
| Tác nhân chính | Quản trị viên BQT, Kế toán BQT |
| Tiền điều kiện | Tác nhân đã đăng nhập bằng tài khoản đang hoạt động thuộc vai trò Quản trị viên BQT hoặc Kế toán BQT; căn hộ mục tiêu đã tồn tại trong hệ thống. |
| Hậu điều kiện | Thành công: Căn hộ có đúng một hộ gia đình đang hoạt động gắn với chủ hộ mới; quan hệ cư trú của chủ hộ cũ và mới được đồng bộ; lịch sử chủ hộ dạng bản chụp bất biến và nhật ký kiểm toán được lưu trong cùng giao dịch. Thất bại: Giao dịch bị hoàn tác, dữ liệu hộ và lịch sử không thay đổi. |
| Quy tắc nghiệp vụ liên quan | Mỗi căn hộ có tối đa một hộ đang hoạt động và hộ gắn cố định với căn hộ. Chủ hộ bắt buộc có họ tên, Căn cước công dân (CCCD) đúng 12 chữ số và số điện thoại 10 chữ số. Hồ sơ trùng CCCD có sẵn bắt buộc phải tra cứu và xác nhận trước khi lưu. Một cá nhân không cư trú đồng thời ở hai hộ. Lịch sử chủ hộ chỉ cho phép thêm mới. |

| Bước | Thực hiện bởi | Hành động |
|---|---|---|
| 1 | Tác nhân | Mở màn hình quản lý chủ hộ của một căn hộ cụ thể từ danh sách căn hộ. |
| 2 | Hệ thống | Xác thực quyền thao tác, tải thông tin căn hộ, chủ hộ hiện tại, trạng thái cư trú của chủ hộ tại căn hộ, lịch sử chủ hộ sắp xếp mới nhất trước và nhúng mã chủ hộ dự kiến vào biểu mẫu. |
| 3 | Tác nhân | Nhập số CCCD gồm 12 chữ số của người dự kiến làm chủ hộ và kích hoạt tra cứu hồ sơ cá nhân hiện có. |
| 4 | Hệ thống | Kiểm tra định dạng CCCD và tra cứu trong danh mục cá nhân dùng chung; nếu chưa có thì thông báo cho phép khai báo hồ sơ mới, nếu đã có thì nạp thông tin hồ sơ khớp để tác nhân xác nhận. |
| 5 | Tác nhân | Hoàn thiện hoặc xác nhận thông tin chủ hộ gồm họ tên, CCCD, số điện thoại, email tùy chọn; nhập ngày chuyển vào nếu gán lần đầu, hoặc chọn mối quan hệ mới cho chủ hộ cũ nếu thay chủ hộ đang cư trú tại hộ, rồi xác nhận lưu. |
| 6 | Hệ thống | Kiểm tra hợp lệ dữ liệu biểu mẫu, mở giao dịch cô lập mức đọc đã cam kết và chiếm khóa ghi hộ gia đình; xác minh căn hộ tồn tại và đối chiếu mã chủ hộ dự kiến khớp với chủ hộ hiện tại trong cơ sở dữ liệu. |
| 7 | Hệ thống | Xác định bản ghi cá nhân của chủ hộ mới, kiểm tra người được chọn không trùng chủ hộ hiện tại và không cư trú tại hộ khác; khởi tạo hộ mới kèm mã hộ tự sinh nếu chưa có hộ hoạt động, hoặc cập nhật quan hệ của chủ hộ cũ và chủ hộ mới rồi đổi chủ hộ. |
| 8 | Hệ thống | Lưu bản ghi lịch sử chủ hộ chứa bản chụp bất biến trước và sau thay đổi cùng tài khoản thực hiện, ghi nhật ký kiểm toán, xác nhận giao dịch và chuyển hướng về trang chi tiết chủ hộ kèm thông báo thành công. |

| Mã nhánh | Điều kiện | Xử lý của hệ thống | Tiếp tục tại |
|---|---|---|---|
| 2a | Tài khoản không đủ quyền hoặc mã căn hộ không tồn tại. | Từ chối truy cập với mã lỗi không đủ quyền hoặc báo lỗi không tìm thấy căn hộ. | Kết thúc use case |
| 4a | Số CCCD nhập để tra cứu không gồm đúng 12 chữ số. | Báo lỗi định dạng ngay tại trường CCCD và không thực hiện tra cứu. | Bước 3 |
| 4b | Số CCCD khớp với một hồ sơ cá nhân đã tồn tại trong hệ thống. | Hiển thị thông tin hồ sơ tìm thấy và yêu cầu tác nhân xác nhận dùng hồ sơ này trước khi lưu. | Bước 5 |
| 6a | Thiếu họ tên, CCCD sai 12 chữ số, số điện thoại sai 10 chữ số, email sai định dạng hoặc thiếu ngày chuyển vào khi tạo hộ mới. | Chặn lưu và hiển thị thông báo lỗi cụ thể trên biểu mẫu. | Bước 5 |
| 6b | Mã chủ hộ dự kiến khác với chủ hộ hiện hành trong cơ sở dữ liệu do phiên khác đã cập nhật trước đó. | Chặn ghi đè dữ liệu phiên cũ và yêu cầu tác nhân tải lại trang trước khi thao tác lại. | Bước 1 |
| 7a | Số CCCD thuộc hồ sơ có sẵn nhưng chưa xác nhận, hoặc mã xác nhận không còn khớp CCCD, hoặc hồ sơ có sẵn thiếu số điện thoại. | Từ chối lưu nhằm tránh gắn nhầm danh tính và thông báo nguyên nhân tương ứng. | Bước 3 |
| 7b | Người được chọn hiện đã là chủ hộ của chính căn hộ đó. | Từ chối thao tác và thông báo người này hiện đã đứng tên chủ hộ. | Bước 5 |
| 7c | Người được chọn đang có hồ sơ cư trú tại một hộ gia đình khác. | Chặn gán chủ hộ để bảo đảm một cá nhân không cư trú đồng thời tại hai hộ khác nhau. | Bước 5 |
| 7d | Thay chủ hộ nhưng chủ hộ cũ đang cư trú tại hộ mà tác nhân chưa chọn quan hệ thay thế hoặc vẫn giữ quan hệ Chủ hộ. | Chặn lưu và yêu cầu chọn mối quan hệ mới khác Chủ hộ cho chủ hộ cũ. | Bước 5 |
| 8a | Phát sinh lỗi cơ sở dữ liệu hoặc lỗi giao dịch trong quá trình ghi hộ, lịch sử hay nhật ký. | Hoàn tác toàn bộ giao dịch để bảo toàn tính nhất quán liên bảng và hiển thị thông báo lưu thất bại. | Bước 5 |

: Dữ liệu đầu vào của use case UC-02 {#tbl:ch4-dau-vao-gan-thay-chu-ho}

| STT | Trường dữ liệu | Mô tả | Bắt buộc | Điều kiện hợp lệ | Ví dụ |
|---|---|---|---|---|---|
| 1 | Họ và tên chủ hộ | Họ tên đầy đủ của chủ hộ | Có | Chuỗi không trống, tối đa 100 ký tự, cắt khoảng trắng thừa | Nguyễn Văn An |
| 2 | Số CCCD | Số căn cước công dân định danh cá nhân | Có | Đúng 12 chữ số từ 0 đến 9, duy nhất toàn hệ thống | 00120000xxxx |
| 3 | Số điện thoại | Số điện thoại liên hệ của chủ hộ | Có | Đúng 10 chữ số từ 0 đến 9 | 0912345678 |
| 4 | Email | Thư điện tử liên hệ của chủ hộ | Không | Đúng định dạng email, tối đa 255 ký tự, lưu chữ thường | an@example.com |
| 5 | Ngày chuyển vào | Ngày hộ bắt đầu sinh sống tại căn hộ | Có khi tạo hộ mới | Ngày hợp lệ định dạng `dd/MM/yyyy` | 01/11/2026 |
| 6 | Quan hệ mới chủ hộ cũ | Mối quan hệ cư trú mới của chủ hộ cũ sau khi thay thế | Có khi chủ hộ cũ cư trú tại hộ | Chọn từ: Vợ/Chồng, Con, Bố/Mẹ, Khách thuê, Khác; khác Chủ hộ | Vợ/Chồng |
| 7 | Mã hồ sơ đã xác nhận | Xác nhận tái sử dụng hồ sơ cá nhân khớp CCCD | Có khi CCCD đã tồn tại | Số nguyên dương khớp bản ghi cá nhân có cùng số CCCD | 15 |
| 8 | Mã chủ hộ dự kiến | Mã chủ hộ hiện hành lúc mở biểu mẫu để phát hiện phiên cũ | Hệ thống tự điền | Rỗng nếu chưa có chủ hộ, hoặc mã chủ hộ hiện tại của hộ | 12 |

### UC-03: Thêm mới nhân khẩu và quản lý biến động cư trú

Use case quản lý đầy đủ danh sách nhân khẩu sinh sống thực tế trong từng căn hộ và theo dõi biến động cư trú tuân thủ Luật Cư trú 2020. Đặc tả quy trình và dữ liệu đầu vào được trình bày tại Bảng \ref{tbl:ch4-uc-nhan-khau-bien-dong-cu-tru} và Bảng \ref{tbl:ch4-dau-vao-nhan-khau-bien-dong-cu-tru}.

: Đặc tả use case UC-03 Thêm mới nhân khẩu và quản lý biến động cư trú {#tbl:ch4-uc-nhan-khau-bien-dong-cu-tru}

| Mục | Nội dung |
|---|---|
| Mã use case | `UC-03` |
| Tên use case | Thêm mới nhân khẩu và quản lý biến động cư trú |
| Truy vết | `US-002`, `US-003`, `RAW-003`, `RAW-004`, `RAW-005`, `RAW-006`, `RAW-007`, `NFR-02`, `NFR-03` |
| Tác nhân chính | Quản trị viên BQT, Kế toán BQT |
| Tiền điều kiện | Tác nhân đã đăng nhập bằng tài khoản đang hoạt động thuộc vai trò Quản trị viên BQT hoặc Kế toán BQT. Với thao tác thêm mới, căn hộ đã có hộ đang hoạt động; với thao tác sửa hoặc đổi trạng thái, hồ sơ nhân khẩu đã tồn tại. |
| Hậu điều kiện | Thành công: Hồ sơ nhân khẩu và thông tin cá nhân được lưu đồng bộ; trạng thái cư trú cùng khoảng ngày hiệu lực tuân thủ Luật Cư trú 2020; nhóm tuổi được tự động tính từ ngày sinh; nhật ký kiểm toán được ghi đầy đủ trong cùng giao dịch. Thất bại: Giao dịch bị hoàn tác, dữ liệu không thay đổi. |
| Quy tắc nghiệp vụ liên quan | Căn hộ phải có hộ đang hoạt động trước khi thêm nhân khẩu. Quét trùng lặp CCCD toàn cục; trẻ em được phép để trống CCCD. Mối quan hệ chọn từ danh mục chuẩn hóa và nhất quán với chủ hộ. Thường trú tự động xóa ngày hiệu lực; Tạm trú và Tạm vắng bắt buộc có ngày bắt đầu và kết thúc hợp lệ. Phân nhóm tuổi tự động dưới 15 tuổi, 15 đến 59 tuổi và từ 60 tuổi trở lên. |

| Bước | Thực hiện bởi | Hành động |
|---|---|---|
| 1 | Tác nhân | Truy cập phân hệ quản lý nhân khẩu, chọn thêm nhân khẩu mới hoặc mở trang chỉnh sửa một nhân khẩu hiện có để cập nhật thông tin hay thay đổi trạng thái cư trú. |
| 2 | Hệ thống | Xác thực quyền thao tác, tải danh mục căn hộ, giới tính, mối quan hệ chuẩn hóa và trạng thái cư trú; với chế độ sửa, điền sẵn dữ liệu hiện hành cùng danh sách giấy tờ đính kèm. |
| 3 | Tác nhân | Nhập hoặc chỉnh sửa thông tin nhân khẩu gồm căn hộ, họ tên, ngày sinh, giới tính, CCCD cùng ngày cấp và nơi cấp tùy chọn, số điện thoại, email, mối quan hệ với chủ hộ, trạng thái cư trú kèm thời hạn nếu là Tạm trú hoặc Tạm vắng và ghi chú, rồi xác nhận lưu. |
| 4 | Hệ thống | Xác thực dữ liệu biểu mẫu gồm các trường bắt buộc, định dạng CCCD, số điện thoại, email, ràng buộc ngày sinh và ngày cấp không ở tương lai cùng khoảng ngày hiệu lực cư trú. |
| 5 | Hệ thống | Mở giao dịch cô lập mức đọc đã cam kết và chiếm khóa ghi hộ gia đình; xác minh căn hộ có hộ đang hoạt động khi thêm mới hoặc bản ghi nhân khẩu tồn tại khi cập nhật. |
| 6 | Hệ thống | Chuẩn hóa chuỗi văn bản, tự động đưa ngày bắt đầu và ngày kết thúc về rỗng nếu trạng thái là Thường trú, quét trùng lặp CCCD toàn cục và kiểm tra ràng buộc quan hệ Chủ hộ cùng trường bắt buộc của chủ hộ và tài khoản hệ thống. |
| 7 | Hệ thống | Lưu hoặc cập nhật đồng thời bản ghi cá nhân và bản ghi nhân khẩu; tự động tính số tuổi nguyên và phân loại nhóm tuổi theo múi giờ Việt Nam. |
| 8 | Hệ thống | Ghi nhật ký kiểm toán thao tác tạo hoặc cập nhật nhân khẩu và ghi nhận riêng sự kiện biến động trạng thái cư trú nếu trạng thái thay đổi; xác nhận giao dịch và hiển thị thông báo thành công. |

| Mã nhánh | Điều kiện | Xử lý của hệ thống | Tiếp tục tại |
|---|---|---|---|
| 1a | Tác nhân thực hiện đổi riêng trạng thái cư trú trên biểu mẫu biến động cư trú của nhân khẩu hiện có. | Xác thực trạng thái mới và khoảng thời gian hiệu lực, cập nhật trực tiếp trạng thái cùng ghi chú tùy chọn, ghi nhật ký đổi trạng thái và quay về trang chi tiết nhân khẩu. | Kết thúc use case |
| 2a | Tài khoản không đủ quyền hoặc mã nhân khẩu cần sửa không tồn tại. | Từ chối truy cập hoặc báo lỗi không tìm thấy nhân khẩu. | Kết thúc use case |
| 4a | Thiếu trường bắt buộc, CCCD sai 12 chữ số, số điện thoại sai 10 chữ số, email sai định dạng, hoặc ngày sinh và ngày cấp ở tương lai. | Chặn lưu, giữ dữ liệu đã nhập và hiển thị thông báo lỗi tương ứng tại biểu mẫu. | Bước 3 |
| 4b | Chọn Tạm trú hoặc Tạm vắng nhưng thiếu ngày bắt đầu, thiếu ngày kết thúc, hoặc ngày kết thúc trước ngày bắt đầu. | Chặn lưu và yêu cầu nhập đủ khoảng thời gian hợp lệ theo Luật Cư trú 2020. | Bước 3 |
| 5a | Căn hộ được chọn khi thêm mới chưa có hộ gia đình đang hoạt động. | Từ chối lưu và thông báo cần gán chủ hộ cho căn hộ trước khi thêm nhân khẩu. | Bước 3 |
| 5b | Khi cập nhật, căn hộ gửi lên khác với căn hộ hiện tại của nhân khẩu đang cư trú. | Từ chối lưu và thông báo không được đổi căn hộ trực tiếp trên hồ sơ nhân khẩu đang cư trú. | Bước 3 |
| 6a | Số CCCD đã tồn tại trên nhân khẩu thuộc cùng hộ hoặc đang cư trú tại một căn hộ khác. | Hiển thị cảnh báo trùng lặp CCCD toàn cục kèm mã căn hộ bị trùng và chặn lưu. | Bước 3 |
| 6b | Khi thêm mới, số CCCD khớp hồ sơ cá nhân có sẵn nhưng người đó chưa cư trú tại hộ nào. | Kiểm tra ràng buộc quan hệ và tài khoản, tái sử dụng và cập nhật hồ sơ cá nhân đó rồi tạo liên kết nhân khẩu vào hộ hiện tại. | Bước 7 |
| 6c | Gán quan hệ Chủ hộ cho người không phải chủ hộ, hoặc đổi quan hệ của người đang là chủ hộ sang giá trị khác. | Từ chối lưu và hướng dẫn sử dụng chức năng gán hoặc thay đổi chủ hộ riêng biệt. | Bước 3 |
| 6d | Cập nhật hồ sơ chủ hộ làm mất CCCD hoặc số điện thoại, hoặc cập nhật người có tài khoản làm mất email, số điện thoại hay trùng email tài khoản khác. | Chặn lưu nhằm bảo toàn ràng buộc toàn vẹn liên bảng và thông báo cụ thể trường bị thiếu hoặc trùng. | Bước 3 |

: Dữ liệu đầu vào của use case UC-03 {#tbl:ch4-dau-vao-nhan-khau-bien-dong-cu-tru}

| STT | Trường dữ liệu | Mô tả | Bắt buộc | Điều kiện hợp lệ | Ví dụ |
|---|---|---|---|---|---|
| 1 | Căn hộ | Căn hộ tiếp nhận nhân khẩu | Có | Mã căn hộ có hộ đang hoạt động; không đổi trực tiếp khi sửa | P1204 |
| 2 | Họ và tên | Họ tên đầy đủ của nhân khẩu | Có | Chuỗi không trống, tối đa 100 ký tự | Trần Thị Bình |
| 3 | Ngày sinh | Ngày sinh dùng tính tuổi và phân nhóm tuổi | Không | Định dạng `dd/MM/yyyy`, nhỏ hơn hoặc bằng ngày hiện tại | 15/05/1995 |
| 4 | Giới tính | Giới tính của nhân khẩu | Không | Chọn từ danh mục: Nam, Nữ, Khác | Nữ |
| 5 | Số CCCD | Số căn cước công dân của cư dân đủ tuổi | Không | Đúng 12 chữ số nếu nhập, duy nhất toàn hệ thống | 00119500xxxx |
| 6 | Ngày cấp CCCD | Ngày cấp thẻ căn cước công dân | Không | Định dạng `dd/MM/yyyy`, nhỏ hơn hoặc bằng ngày hiện tại | 20/08/2021 |
| 7 | Nơi cấp CCCD | Cơ quan cấp thẻ căn cước công dân | Không | Chuỗi tối đa 150 ký tự | Cục Cảnh sát QLHC về TTXH |
| 8 | Số điện thoại | Số điện thoại liên hệ | Không | Đúng 10 chữ số nếu nhập; bắt buộc với chủ hộ hoặc chủ tài khoản | 0987654321 |
| 9 | Email | Địa chỉ thư điện tử | Không | Đúng định dạng email, tối đa 255 ký tự, lưu chữ thường | binh@example.com |
| 10 | Quan hệ với chủ hộ | Quan hệ với chủ hộ trong hộ gia đình | Có | Danh mục cố định: Chủ hộ, Vợ/Chồng, Con, Bố/Mẹ, Khách thuê, Khác | Vợ/Chồng |
| 11 | Trạng thái cư trú | Trạng thái cư trú theo Luật Cư trú 2020 | Có | Danh mục cố định: Thường trú, Tạm trú, Tạm vắng; mặc định Thường trú | Tạm trú |
| 12 | Thời hạn từ ngày | Ngày bắt đầu Tạm trú hoặc Tạm vắng | Có khi Tạm trú hoặc Tạm vắng | Định dạng `dd/MM/yyyy`; tự động xóa rỗng nếu Thường trú | 01/11/2026 |
| 13 | Thời hạn đến ngày | Ngày kết thúc Tạm trú hoặc Tạm vắng | Có khi Tạm trú hoặc Tạm vắng | Định dạng `dd/MM/yyyy`, lớn hơn hoặc bằng ngày bắt đầu | 30/04/2027 |
| 14 | Ghi chú | Ghi chú hành chính hoặc lý do biến động | Không | Chuỗi tối đa 1,000 ký tự | Đăng ký tạm trú dài hạn |

### UC-04: Thu tiền, gạch nợ hóa đơn bắt buộc và in phiếu thu PDF

Use case thực hiện tác nghiệp thu ngân tại quầy cho các khoản phí dịch vụ và phí quản lý bắt buộc, bảo đảm an toàn giao dịch đồng thời và cấp chứng từ PDF cho cư dân. Nội dung đặc tả và dữ liệu đầu vào được trình bày tại Bảng \ref{tbl:ch4-uc-thu-tien-gach-no-pdf} và Bảng \ref{tbl:ch4-dau-vao-thu-tien-gach-no-pdf}.

: Đặc tả use case UC-04 Thu tiền, gạch nợ hóa đơn bắt buộc và in phiếu thu PDF {#tbl:ch4-uc-thu-tien-gach-no-pdf}

| Mục | Nội dung |
|---|---|
| Mã use case | `UC-04` |
| Tên use case | Thu tiền, gạch nợ hóa đơn bắt buộc và in phiếu thu PDF |
| Truy vết | `US-007`, `RAW-016`, `RAW-017`, `RAW-020`, `NFR-02`, `NFR-03` |
| Tác nhân chính | Thủ quỹ (cùng Kế toán BQT và Quản trị viên BQT khi thao tác tại quầy) |
| Tiền điều kiện | Tác nhân đã đăng nhập bằng tài khoản đang hoạt động thuộc vai trò Thủ quỹ, Kế toán BQT hoặc Quản trị viên BQT; căn hộ đã có hóa đơn phí bắt buộc ở trạng thái Chưa nộp. |
| Hậu điều kiện | Thành công: Hóa đơn chuyển sang trạng thái Đã nộp kèm thời điểm thu, người thu và phiên bản mới; một phiếu thu loại phí bắt buộc duy nhất được tạo với mã tự sinh; nhật ký kiểm toán được lưu trong cùng giao dịch nguyên tử; tệp PDF phiếu thu tiếng Việt được kết xuất để in giao cư dân. Thất bại: Toàn bộ giao dịch hoàn tác, trạng thái hóa đơn và sổ quỹ không thay đổi. |
| Quy tắc nghiệp vụ liên quan | Phiếu thu bắt buộc tách biệt tuyệt đối với quỹ tự nguyện bằng ràng buộc loại trừ lẫn nhau theo Nghị định 93/2021/NĐ-CP. Kiểm soát đồng thời bằng khóa lạc quan trên phiên bản hóa đơn để chặn gạch nợ trùng. Gạch nợ, sinh phiếu thu và ghi kiểm toán chạy trong một giao dịch nguyên tử. Sau khi gạch nợ thành công, hệ thống chuyển hướng về màn hình quầy thu kèm nút tải hoặc in phiếu thu PDF tách riêng nhằm chống gửi trùng giao dịch và cho phép tải lại khi dựng PDF gặp sự cố. Bảng phiếu thu chỉ cho phép thêm mới, cấm sửa hoặc xóa. |

| Bước | Thực hiện bởi | Hành động |
|---|---|---|
| 1 | Tác nhân | Mở màn hình thu tiền tại quầy và nhập mã căn hộ hoặc một phần mã căn vào ô tìm kiếm. |
| 2 | Hệ thống | Xác thực tài khoản đang hoạt động có quyền quầy thu, truy vấn danh sách hóa đơn khớp mã căn sắp xếp theo kỳ mới nhất, phân tách hóa đơn chưa nộp và đã nộp, cộng tổng nợ từng căn hộ và truyền mã phiên bản hiện tại của từng hóa đơn chưa nộp. |
| 3 | Tác nhân | Chọn hóa đơn chưa nộp cần thu tiền, nhập họ tên người trực tiếp nộp, chọn hình thức thanh toán tiền mặt hoặc chuyển khoản và xác nhận gạch nợ. |
| 4 | Hệ thống | Xác thực đầu vào gồm mã hóa đơn dương, số phiên bản không âm, hình thức thanh toán hợp lệ và họ tên người nộp không trống tối đa 100 ký tự. |
| 5 | Hệ thống | Mở giao dịch nguyên tử, nạp hóa đơn từ cơ sở dữ liệu, đối chiếu số phiên bản từ biểu mẫu khớp với số phiên bản hiện hành và xác nhận hóa đơn đang ở trạng thái Chưa nộp. |
| 6 | Hệ thống | Cập nhật hóa đơn sang Đã nộp kèm tài khoản thu và thời điểm thanh toán, đẩy thay đổi xuống cơ sở dữ liệu để kiểm chứng khóa lạc quan, tạo phiếu thu loại phí bắt buộc gắn duy nhất với hóa đơn và ghi nhật ký kiểm toán. |
| 7 | Hệ thống | Xác nhận giao dịch, chuyển hướng về màn hình quầy thu kèm mã phiếu thu vừa tạo và thông báo thanh toán thành công. |
| 8 | Tác nhân và Hệ thống | Tác nhân chọn tải hoặc in phiếu thu PDF; Hệ thống xác thực quyền quầy thu, truy vấn phiếu thu loại phí bắt buộc cùng chi tiết khoản phí và tên chủ hộ hiện tại, dựng tệp PDF khổ A4 tiếng Việt trả về cho trình duyệt. |

| Mã nhánh | Điều kiện | Xử lý của hệ thống | Tiếp tục tại |
|---|---|---|---|
| 1a | Ô tìm kiếm mã căn để trống hoặc không có hóa đơn nào khớp từ khóa. | Hiển thị danh sách hóa đơn rỗng và tổng nợ 0 VNĐ mà không phát sinh lỗi. | Bước 1 |
| 2a | Tài khoản bị khóa hoặc thuộc vai trò Cư dân không có quyền quầy thu. | Từ chối truy cập với mã lỗi không đủ quyền. | Kết thúc use case |
| 4a | Thiếu tên người nộp, tên vượt quá 100 ký tự, thiếu hình thức thanh toán hoặc thiếu số phiên bản hóa đơn. | Từ chối yêu cầu với mã lỗi dữ liệu không hợp lệ và giữ nguyên hóa đơn. | Bước 3 |
| 5a | Mã hóa đơn không tồn tại trong cơ sở dữ liệu. | Hoàn tác giao dịch và trả mã lỗi không tìm thấy hóa đơn. | Kết thúc use case |
| 5b | Hai thu ngân cùng gạch nợ một hóa đơn khiến phiên bản không khớp, hoặc hóa đơn đã chuyển sang Đã nộp trước đó. | Kích hoạt lỗi xung đột khóa lạc quan, hoàn tác giao dịch, thông báo hóa đơn đã thay đổi hoặc đã thanh toán và không tạo phiếu thu trùng. | Bước 1 |
| 6a | Phát sinh lỗi cơ sở dữ liệu khi lưu phiếu thu hoặc nhật ký kiểm toán sau bước cập nhật hóa đơn. | Hoàn tác toàn bộ giao dịch, khôi phục hóa đơn về trạng thái Chưa nộp để bảo đảm tính nguyên tử. | Bước 3 |
| 8a | Mã phiếu thu cần tải PDF không tồn tại hoặc là phiếu xác nhận quỹ tự nguyện chứ không phải phiếu thu bắt buộc. | Trả lỗi không tìm thấy phiếu thu bắt buộc và không kết xuất tệp. | Kết thúc use case |
| 8b | Quá trình nạp phông chữ Unicode hoặc dựng tài liệu PDF phát sinh sự cố kỹ thuật. | Thông báo lỗi tạo tệp PDF và hướng dẫn tải lại; dữ liệu gạch nợ và phiếu thu đã lưu vẫn được bảo toàn. | Bước 8 |

: Dữ liệu đầu vào của use case UC-04 {#tbl:ch4-dau-vao-thu-tien-gach-no-pdf}

| STT | Trường dữ liệu | Mô tả | Bắt buộc | Điều kiện hợp lệ | Ví dụ |
|---|---|---|---|---|---|
| 1 | Từ khóa mã căn | Mã căn hoặc một phần mã căn để tra cứu công nợ | Không | Chuỗi ký tự bất kỳ, tìm không phân biệt hoa thường | P1204 |
| 2 | Mã hóa đơn | Định danh hóa đơn phí bắt buộc cần gạch nợ | Có | Số nguyên dương khớp hóa đơn đang ở trạng thái Chưa nộp | 105 |
| 3 | Phiên bản hóa đơn | Số phiên bản khóa lạc quan đọc từ giao diện | Có (trường ẩn) | Số nguyên lớn hơn hoặc bằng 0, khớp phiên bản hiện hành | 0 |
| 4 | Họ tên người nộp | Họ tên người trực tiếp nộp tiền tại quầy | Có | Chuỗi không trống, cắt khoảng trắng thừa, tối đa 100 ký tự | Nguyễn Văn An |
| 5 | Hình thức thanh toán | Phương thức tiếp nhận khoản thu | Có | Chọn từ danh mục: Tiền mặt, Chuyển khoản | Tiền mặt |

### UC-05: Tổng hợp và xuất báo cáo quỹ tự nguyện công khai

Use case phục vụ đối soát nội bộ và niêm yết công khai kết quả vận động các quỹ xã hội, đáp ứng yêu cầu bảo vệ dữ liệu cá nhân theo Nghị định 13/2023/NĐ-CP và nguyên tắc tự nguyện theo Nghị định 93/2021/NĐ-CP. Chi tiết đặc tả và dữ liệu đầu vào được trình bày tại Bảng \ref{tbl:ch4-uc-bao-cao-quy-tu-nguyen} và Bảng \ref{tbl:ch4-dau-vao-bao-cao-quy-tu-nguyen}.

: Đặc tả use case UC-05 Tổng hợp và xuất báo cáo quỹ tự nguyện công khai {#tbl:ch4-uc-bao-cao-quy-tu-nguyen}

| Mục | Nội dung |
|---|---|
| Mã use case | `UC-05` |
| Tên use case | Tổng hợp và xuất báo cáo quỹ tự nguyện công khai |
| Truy vết | `US-010`, `RAW-026`, `RAW-027`, `RAW-028`, `NFR-02`, `NFR-03` |
| Tác nhân chính | Quản trị viên BQT, Kế toán BQT |
| Tiền điều kiện | Tác nhân đã đăng nhập bằng tài khoản đang hoạt động thuộc vai trò Quản trị viên BQT hoặc Kế toán BQT; hệ thống đã có danh mục căn hộ và dữ liệu đợt vận động quỹ tự nguyện. |
| Hậu điều kiện | Thành công: Hiển thị đầy đủ chỉ số tổng hợp và danh sách đóng góp theo bộ lọc; xuất thành công tệp Excel hoặc PDF. Khi bật Chế độ công khai sảnh, CCCD và số điện thoại bị ẩn hoàn toàn ngay từ tầng dịch vụ và các dòng đóng góp 0 VNĐ bị loại khỏi danh sách công khai. Thất bại: Báo lỗi bộ lọc không hợp lệ và không thay đổi dữ liệu. |
| Quy tắc nghiệp vụ liên quan | Bật Chế độ công khai sảnh ẩn hoàn toàn CCCD, số điện thoại, hình thức nộp và mã biên lai theo Nghị định 13/2023/NĐ-CP, đồng thời ẩn dòng đóng góp 0 VNĐ theo Nghị định 93/2021/NĐ-CP. Chỉ căn hộ đóng lớn hơn 0 VNĐ mới tính vào số căn hộ tham gia; tỷ lệ tham gia làm tròn 2 chữ số thập phân trên tổng số căn toàn tòa nhà. Tệp PDF có khu vực chữ ký Đại diện Tổ dân phố và BQT; Tổ dân phố là bên tiếp nhận báo cáo công khai và đồng ký biên bản bàn giao, không thao tác trực tiếp trên hệ thống ở phiên bản v1.0. |

| Bước | Thực hiện bởi | Hành động |
|---|---|---|
| 1 | Tác nhân | Truy cập màn hình Báo cáo quỹ tự nguyện trong phân hệ báo cáo quản trị. |
| 2 | Hệ thống | Xác thực quyền Quản trị viên BQT hoặc Kế toán BQT, nạp danh sách các đợt vận động sắp xếp mới nhất trước và hiển thị số liệu mặc định ở chế độ đối soát nội bộ. |
| 3 | Tác nhân | Chọn các tiêu chí lọc gồm đợt vận động, khoảng thời gian từ ngày đến ngày, khoảng tầng từ tầng bắt đầu đến tầng kết thúc và tùy chọn bật hoặc tắt Chế độ công khai sảnh, rồi áp dụng lọc. |
| 4 | Hệ thống | Xác thực toàn bộ tham số lọc gồm sự tồn tại của đợt vận động, tính hợp lệ của khoảng ngày và biên số tầng từ 1 đến 30. |
| 5 | Hệ thống | Truy vấn danh sách giao dịch đóng góp thỏa điều kiện lọc, nạp hồ sơ chủ hộ đang hoạt động theo lô và tính tổng số tiền đã thu, số lượt đóng góp, số căn hộ tham gia và tỷ lệ tham gia toàn tòa nhà. |
| 6 | Hệ thống | Áp dụng quy tắc hiển thị theo Chế độ công khai sảnh, ẩn hoàn toàn CCCD, số điện thoại cùng các dòng 0 VNĐ khi chế độ công khai bật, rồi hiển thị kết quả tổng hợp và bảng chi tiết trên màn hình. |
| 7 | Tác nhân và Hệ thống | Tác nhân chọn xuất Excel hoặc xuất PDF; Hệ thống kiểm tra lại bộ lọc, kết xuất tệp Excel hai trang tính hoặc tệp PDF chuẩn A4 kèm khu vực chữ ký Đại diện Tổ dân phố và BQT, giữ nguyên chính xác trạng thái Chế độ công khai sảnh và trả tệp tải về. |

| Mã nhánh | Điều kiện | Xử lý của hệ thống | Tiếp tục tại |
|---|---|---|---|
| 2a | Tài khoản bị khóa hoặc không thuộc vai trò Quản trị viên BQT hay Kế toán BQT. | Từ chối truy cập với mã lỗi không đủ quyền. | Kết thúc use case |
| 4a | Ngày bắt đầu lớn hơn ngày kết thúc trong bộ lọc thời gian. | Chặn truy vấn, hiển thị lỗi ngày bắt đầu không được sau ngày kết thúc và trả danh sách rỗng. | Bước 3 |
| 4b | Tầng bắt đầu hoặc tầng kết thúc nằm ngoài khoảng 1 đến 30, hoặc tầng bắt đầu lớn hơn tầng kết thúc. | Chặn truy vấn và thông báo lỗi phạm vi tầng hợp lệ. | Bước 3 |
| 4c | Mã đợt vận động không hợp lệ hoặc không tồn tại trong cơ sở dữ liệu. | Chặn truy vấn và báo lỗi không tìm thấy đợt vận động đã chọn. | Bước 3 |
| 5a | Không có giao dịch đóng góp khớp bộ lọc hoặc tòa nhà chưa có căn hộ. | Hiển thị tổng tiền 0 VNĐ, tỷ lệ tham gia 0.00% và ghi nhận thông báo không có dữ liệu phù hợp trong bảng và tệp xuất. | Bước 7 |
| 6a | Tác nhân bật Chế độ công khai sảnh. | Xóa rỗng CCCD, số điện thoại, hình thức nộp và mã biên lai ngay trong dữ liệu đầu ra; lọc bỏ các dòng đóng góp 0 VNĐ; rút gọn tệp Excel và PDF còn 5 cột công khai trên khổ A4 dọc kèm ghi chú Nghị định 13/2023/NĐ-CP. | Bước 7 |
| 7a | Tham số lọc kèm theo yêu cầu tải tệp Excel hoặc PDF không hợp lệ. | Trả mã lỗi dữ liệu không hợp lệ và không sinh tệp tải xuống. | Bước 3 |
| 7b | Quá trình tạo workbook Excel hoặc dựng tệp PDF tiếng Việt phát sinh sự cố kỹ thuật. | Thông báo lỗi kỹ thuật khi kết xuất báo cáo mà không làm thay đổi dữ liệu gốc. | Bước 7 |

: Dữ liệu đầu vào của use case UC-05 {#tbl:ch4-dau-vao-bao-cao-quy-tu-nguyen}

| STT | Trường dữ liệu | Mô tả | Bắt buộc | Điều kiện hợp lệ | Ví dụ |
|---|---|---|---|---|---|
| 1 | Đợt vận động | Đợt vận động quỹ tự nguyện cần tổng hợp | Không | Số nguyên dương khớp đợt vận động tồn tại; bỏ trống lấy tất cả | Quỹ Vì người nghèo 2026 |
| 2 | Từ ngày | Ngày bắt đầu khoảng thời gian đóng góp | Không | Định dạng `dd/MM/yyyy`, nhỏ hơn hoặc bằng Đến ngày | 01/11/2026 |
| 3 | Đến ngày | Ngày kết thúc khoảng thời gian đóng góp | Không | Định dạng `dd/MM/yyyy`, lớn hơn hoặc bằng Từ ngày | 30/11/2026 |
| 4 | Từ tầng | Giới hạn dưới của khoảng tầng cần thống kê | Không | Số nguyên từ 1 đến 30, nhỏ hơn hoặc bằng Đến tầng | 6 |
| 5 | Đến tầng | Giới hạn trên của khoảng tầng cần thống kê | Không | Số nguyên từ 1 đến 30, lớn hơn hoặc bằng Từ tầng | 29 |
| 6 | Chế độ công khai sảnh | Tùy chọn ẩn CCCD, số điện thoại và dòng 0 VNĐ để niêm yết | Không | Giá trị đúng hoặc sai; mặc định là sai cho chế độ đối soát nội bộ | Bật |

### UC-06: Tra cứu lịch sử thanh toán và xuất báo cáo nợ phí bắt buộc

Use case hỗ trợ BQT và kế toán theo dõi tỷ lệ thu phí định kỳ, tổng hợp danh sách căn hộ còn nợ hoặc quá hạn phí bắt buộc và tra cứu lịch sử đóng phí chi tiết theo mã căn. Đặc tả chi tiết và dữ liệu đầu vào được trình bày tại Bảng \ref{tbl:ch4-uc-lich-su-bao-cao-no-phi} và Bảng \ref{tbl:ch4-dau-vao-lich-su-bao-cao-no-phi}.

: Đặc tả use case UC-06 Tra cứu lịch sử thanh toán và xuất báo cáo nợ phí bắt buộc {#tbl:ch4-uc-lich-su-bao-cao-no-phi}

| Mục | Nội dung |
|---|---|
| Mã use case | `UC-06` |
| Tên use case | Tra cứu lịch sử thanh toán và xuất báo cáo nợ phí bắt buộc |
| Truy vết | `US-011`, `RAW-017`, `RAW-018`, `RAW-019`, `NFR-02`, `NFR-03` |
| Tác nhân chính | Quản trị viên BQT, Kế toán BQT |
| Tiền điều kiện | Tác nhân đã đăng nhập bằng tài khoản đang hoạt động thuộc vai trò Quản trị viên BQT hoặc Kế toán BQT; hệ thống đã có dữ liệu hóa đơn phí bắt buộc của các kỳ thu tương ứng. |
| Hậu điều kiện | Thành công: Hiển thị đầy đủ chỉ số tổng hợp kỳ thu, danh sách căn hộ còn nợ hoặc quá hạn và lịch sử đóng phí theo mã căn nếu có tra cứu; tải thành công tệp Excel hai trang tính hoặc tệp PDF khổ A4 ngang tiếng Việt. Thất bại: Hiển thị thông báo lỗi kỳ báo cáo và không làm thay đổi dữ liệu. |
| Quy tắc nghiệp vụ liên quan | Chỉ tổng hợp hóa đơn phí dịch vụ và phí quản lý bắt buộc cùng phiếu thu loại phí bắt buộc; tuyệt đối không gộp quỹ tự nguyện theo Nghị định 93/2021/NĐ-CP. Phạm vi phiên bản v1.0 chỉ tổng hợp số tiền phải thu, đã thu và còn nợ của phí bắt buộc, chưa quản lý khoản chi vận hành. Kỳ báo cáo hợp lệ gồm tháng 1 đến 12 và năm 2020 đến 2100; nếu bỏ trống tự lấy kỳ hiện tại. Hóa đơn chưa nộp có hạn nộp nhỏ hơn ngày hiện tại được đánh dấu Quá hạn. Tỷ lệ thu tính bằng tổng đã thu chia tổng phải thu nhân 100, làm tròn 2 chữ số thập phân và bằng 0.00% khi tổng phải thu bằng 0. |

| Bước | Thực hiện bởi | Hành động |
|---|---|---|
| 1 | Tác nhân | Truy cập màn hình Báo cáo nợ phí bắt buộc hoặc mở trang mặc định của phân hệ báo cáo. |
| 2 | Hệ thống | Xác thực quyền Quản trị viên BQT hoặc Kế toán BQT, xác định kỳ mặc định theo tháng và năm hiện tại múi giờ Việt Nam và hiển thị số liệu tổng hợp ban đầu. |
| 3 | Tác nhân | Chọn tháng và năm kỳ thu cần đối soát, tùy chọn nhập mã căn hộ hoặc một phần mã căn để tra cứu lịch sử đóng phí, rồi thực hiện lọc. |
| 4 | Hệ thống | Chuẩn hóa và kiểm tra biên hợp lệ của tháng từ 1 đến 12 và năm từ 2020 đến 2100; cắt khoảng trắng thừa của từ khóa mã căn. |
| 5 | Hệ thống | Truy vấn toàn bộ hóa đơn phí bắt buộc trong kỳ sắp xếp theo mã căn, tổng hợp tổng số hóa đơn, số căn đã nộp, số căn còn nợ, tổng phải thu, tổng đã thu, tổng còn nợ và tỷ lệ thu. |
| 6 | Hệ thống | Lọc danh sách căn hộ chưa nộp kèm tên chủ hộ hiện tại, diện tích và phân loại Quá hạn hoặc Chưa nộp; nếu có nhập mã căn, truy vấn lịch sử hóa đơn nhiều kỳ kèm mã biên lai bắt buộc sắp xếp kỳ mới nhất trước và hiển thị lên giao diện. |
| 7 | Tác nhân và Hệ thống | Tác nhân chọn xuất Excel hoặc xuất PDF; Hệ thống xác thực lại kỳ báo cáo, kết xuất tệp Excel hai trang tính hoặc tệp PDF khổ A4 ngang kèm khu vực chữ ký Người lập biểu và BQT, rồi trả tệp tải về mang tên kỳ báo cáo. |

| Mã nhánh | Điều kiện | Xử lý của hệ thống | Tiếp tục tại |
|---|---|---|---|
| 2a | Tài khoản bị khóa hoặc không thuộc vai trò Quản trị viên BQT hay Kế toán BQT. | Từ chối truy cập với mã lỗi không đủ quyền. | Kết thúc use case |
| 4a | Tháng nằm ngoài khoảng 1 đến 12 hoặc năm nằm ngoài khoảng 2020 đến 2100. | Chặn truy vấn, hiển thị lỗi kỳ báo cáo không hợp lệ và trả danh sách nợ cùng lịch sử rỗng. | Bước 3 |
| 5a | Kỳ thu chưa có hóa đơn hoặc toàn bộ hóa đơn trong kỳ đã thanh toán đủ. | Hiển thị tổng nợ 0 VNĐ, tỷ lệ thu 0.00% khi chưa có hóa đơn hoặc 100.00% khi thu đủ, và thông báo không có căn hộ còn nợ phí trong kỳ. | Bước 7 |
| 6a | Tác nhân để trống ô mã căn tra cứu lịch sử. | Không hiển thị bảng lịch sử riêng trên giao diện và tệp PDF; khi xuất Excel, trang tính Lịch sử thanh toán tự động xuất toàn bộ bảng kê hóa đơn của kỳ đang chọn. | Bước 7 |
| 6b | Tác nhân nhập mã căn tra cứu nhưng không có hóa đơn nào khớp. | Giữ nguyên số liệu tổng hợp và danh sách nợ kỳ thu, đồng thời thông báo không tìm thấy lịch sử hóa đơn cho mã căn đã nhập. | Bước 7 |
| 7a | Tham số tháng hoặc năm gửi kèm yêu cầu tải tệp Excel hoặc PDF nằm ngoài biên hợp lệ. | Trả mã lỗi dữ liệu không hợp lệ và không tạo tệp tải xuống. | Bước 3 |
| 7b | Quá trình dựng tệp Excel hoặc kết xuất tệp PDF tiếng Việt gặp sự cố kỹ thuật. | Thông báo lỗi kỹ thuật khi tạo báo cáo mà không ảnh hưởng dữ liệu hóa đơn và chứng từ. | Bước 7 |

: Dữ liệu đầu vào của use case UC-06 {#tbl:ch4-dau-vao-lich-su-bao-cao-no-phi}

| STT | Trường dữ liệu | Mô tả | Bắt buộc | Điều kiện hợp lệ | Ví dụ |
|---|---|---|---|---|---|
| 1 | Tháng kỳ thu | Tháng của kỳ thu phí bắt buộc cần đối soát | Không | Số nguyên từ 1 đến 12; mặc định tháng hiện tại nếu bỏ trống | 11 |
| 2 | Năm kỳ thu | Năm của kỳ thu phí bắt buộc cần đối soát | Không | Số nguyên từ 2020 đến 2100; mặc định năm hiện tại nếu bỏ trống | 2026 |
| 3 | Mã căn tra cứu | Mã căn hộ hoặc một phần mã căn để xem lịch sử nộp phí | Không | Chuỗi ký tự bất kỳ, tìm không phân biệt hoa thường; bỏ trống nếu chỉ xem kỳ | P1204 |
>>>>>>> e39f771defe7e8cde9aa4f4a84101c0e346824ba
