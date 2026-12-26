<!--
Người viết: Phạm Nam Khánh | Rà soát: Nguyễn Xuân Sơn | Hạn: 23/12 17:00 | Đầu vào: C1 | Đầu ra: Ch2.1–2.2
Nguồn tái sử dụng trong repo:
  - docs/01_requirements_and_planning/01_phac_thao_va_ke_hoach_phan_cong.md
  - docs/01_requirements_and_planning/02_ke_hoach_chi_tiet_khai_pha.md
  - docs/01_requirements_and_planning/04_ke_hoach_du_an_va_user_story_map.md
  - docs/01_requirements_and_planning/05_chi_tiet_us_va_acceptance_criteria.md
  - docs/01_requirements_and_planning/06_client_wishlist_as_is_to_be_nfr.md
  - docs/01_requirements_and_planning/07_traceability_matrix_va_quan_ly_rui_ro.md
Hướng dẫn của template:
  - Dung lượng gợi ý: 6-8 trang. Kết quả của mục trước là đầu vào của mục sau. User story ngoài nghiệp vụ chính đặt ở Phụ lục B.
Trạng thái: Chờ rà soát
-->

# KHAI PHÁ YÊU CẦU {#sec:ch2}

Quá trình khai phá yêu cầu của dự án BlueMoon BFMS được thực hiện theo chuỗi kế thừa chặt chẽ. Dữ liệu từ các hoạt động khảo sát và phân tích tài liệu làm đầu vào cho danh sách yêu cầu thô, từ đó hình thành kịch bản hiện trạng và viễn cảnh, mô hình hóa quy trình nghiệp vụ, chuẩn hóa thành Epic, Feature, User Story cùng Product Backlog, cuối cùng kiểm tra đối chiếu hai chiều qua ma trận truy vết.

## Nguồn và phương pháp khai phá

Trong bối cảnh đồ án học phần Công nghệ phần mềm, nhóm không có quyền tiếp cận trực tiếp sổ sách hay phỏng vấn nhân sự của một chung cư thương mại đang vận hành. Do đó, nhóm kết hợp phân tích đề bài gốc, tra cứu văn bản pháp lý hiện hành, đóng vai theo kịch bản phỏng vấn bán cấu trúc, khảo sát mô phỏng qua biểu mẫu trực tuyến và kiểm chứng lặp qua các đợt kiểm thử chấp nhận người dùng (UAT). Các hoạt động khai phá cụ thể được tổng hợp trong Bảng \ref{tbl:ch2-cac-hoat-dong-khai-pha-yeu-cau}.

: Các hoạt động khai phá yêu cầu {#tbl:ch2-cac-hoat-dong-khai-pha-yeu-cau}

| STT | Hoạt động | Hình thức | Thời gian | Người tham gia | Kết quả chính | Minh chứng |
|---|---|---|---|---|---|---|
| 1 | Phân tích đề bài gốc và mẫu sổ thu tiền viết tay | Phân tích tài liệu | 01/10/2026 – 04/10/2026 | Cả 5 thành viên Nhóm 13 | Xác định quy mô 30 tầng, bốn luồng vận hành cốt lõi của BQT, mức sàn phí dịch vụ, phí quản lý và danh mục các khoản quỹ đóng góp. | Đề bài gốc học phần, tài liệu tổng quan đề xuất |
| 2 | Tra cứu hành lang pháp lý quản lý chung cư và cư trú | Nghiên cứu tài liệu pháp quy | 04/10/2026 – 06/10/2026 | Khánh, Sơn, Hoà | Chốt bốn bất biến pháp lý theo Thông tư 02/2016/TT-BXD, Nghị định 93/2021/NĐ-CP, Luật Cư trú 2020 và Nghị định 13/2023/NĐ-CP. | Phụ lục tuân thủ pháp lý, quy ước dự án |
| 3 | Mô phỏng phỏng vấn Trưởng BQT, Kế toán và Thủ quỹ | Đóng vai theo kịch bản bán cấu trúc | 06/10/2026 – 08/10/2026 | Khánh, Hoà, Đức Anh, Sơn | Ghi nhận 24 mong muốn vận hành nội bộ về quản lý căn hộ, nhân khẩu, lập bảng kê tự động, gạch nợ tại quầy và xuất phiếu PDF. | Kế hoạch khai phá chi tiết, danh sách mong muốn khách hàng |
| 4 | Khảo sát mô phỏng nhu cầu cư dân và Tổ dân phố | Biểu mẫu trực tuyến mô phỏng | 07/10/2026 – 09/10/2026 | Sơn, Khánh, Huy | Ghi nhận 8 mong muốn phía cư dân và Tổ dân phố gồm lọc độ tuổi, tách biệt quỹ tự nguyện, ẩn CCCD khi công khai và 4 nhu cầu lộ trình `v2.0`. | Bảng tổng hợp khảo sát, danh sách yêu cầu thô |
| 5 | Thảo luận giải quyết xung đột phí bắt buộc và quỹ tự nguyện | Hội thảo nội bộ nhóm BA | 09/10/2026 – 10/10/2026 | Cả 5 thành viên Nhóm 13 | Thống nhất giải pháp tách biệt hoàn toàn khoản phí bắt buộc và quỹ tự nguyện trên giao diện, cơ sở dữ liệu và mẫu phiếu xác nhận độc lập. | Biên bản giải quyết xung đột nghiệp vụ |
| 6 | Rà soát, tinh chỉnh yêu cầu theo phản hồi giảng viên và dữ liệu thực thi | Họp rà soát và thực thi UAT | 04/11/2026 – 23/12/2026 | Cả 5 thành viên Nhóm 13 | Chốt loại mặt bằng độc lập số tầng, tách bảng hồ sơ chung cho người dùng và chủ hộ, chốt cơ chế ẩn hoàn toàn CCCD, SĐT ở chế độ công khai. | Quyết định đồng bộ 04/11/2026, báo cáo UAT Sprint 1 đến Sprint 4 |

Mỗi hoạt động khai phá đều bổ sung ràng buộc cụ thể thay vì lặp lại mô tả chung của đề bài. Đáng chú ý nhất, bước nghiên cứu pháp lý và hội thảo giải quyết xung đột đã phát hiện rủi ro gộp quỹ tự nguyện vào bảng công nợ bắt buộc, đồng thời xác định yêu cầu ẩn thông tin cá nhân trên danh sách niêm yết tại sảnh tòa nhà.

## Yêu cầu thô

### Danh sách mong muốn của khách hàng

Toàn bộ yêu cầu thu thập từ các vai trò đại diện được chuẩn hóa thành 32 yêu cầu thô từ `RAW-001` đến `RAW-032`, giữ nguyên cách diễn đạt theo góc nhìn người dùng nghiệp vụ. Các yêu cầu vượt phạm vi phiên bản đầu tiên vẫn được lưu giữ đầy đủ kèm lý do hoãn để bảo đảm tính minh bạch khi rà soát phạm vi, như trình bày tại Bảng \ref{tbl:ch2-danh-sach-yeu-cau-tho-client-s-wish-list}.

: Danh sách yêu cầu thô (Client's Wish List) {#tbl:ch2-danh-sach-yeu-cau-tho-client-s-wish-list}

| Mã | Mong muốn của khách hàng | Nguồn | Trạng thái | Ghi chú |
|---|---|---|---|---|
| `RAW-001` | Lưu thông tin cơ bản của căn hộ gồm mã căn, tầng, diện tích và loại mặt bằng để làm cơ sở nhân đơn giá chuẩn. | Đóng vai Kế toán BQT | Chấp nhận (`v1.0`) | Diện tích tính theo diện tích thông thủy lớn hơn 0. |
| `RAW-002` | Khai báo hồ sơ chủ hộ gồm họ tên, số điện thoại, CCCD và email để BQT liên hệ khi cần. | Đóng vai Trưởng BQT | Chấp nhận (`v1.0`) | Bổ sung lưu lịch sử thay đổi chủ hộ bất biến. |
| `RAW-003` | Thêm danh sách những người đang thực tế sinh sống trong từng căn hộ. | Đóng vai Trưởng BQT | Chấp nhận (`v1.0`) | Gắn vào hộ gia đình đang hoạt động của căn hộ. |
| `RAW-004` | Chọn mối quan hệ của nhân khẩu với chủ hộ như vợ chồng, con cái hay người thuê nhà. | Đóng vai Trưởng BQT | Chấp nhận (`v1.0`) | Khóa danh mục chọn cố định, không cho gõ tự do. |
| `RAW-005` | Nhập số thẻ CCCD, ngày cấp và nơi cấp cho những cư dân đã đủ tuổi làm căn cước. | Đóng vai Trưởng BQT | Chấp nhận (`v1.0`) | Kiểm tra 12 chữ số và chặn trùng toàn tòa nhà. |
| `RAW-006` | Theo dõi trạng thái thường trú, tạm trú, tạm vắng kèm thời hạn từ ngày đến ngày cho công an kiểm tra. | Đóng vai Kế toán BQT | Chấp nhận (`v1.0`) | Tuân thủ Luật Cư trú 2020, ghi nhật ký thay đổi. |
| `RAW-007` | Tự động phân loại trẻ em và người cao tuổi theo ngày sinh phục vụ công tác Tổ dân phố. | Khảo sát mô phỏng Tổ dân phố | Chấp nhận (`v1.0`) | Hiển thị độ tuổi và nhóm tuổi trên danh sách cư dân. |
| `RAW-008` | Đính kèm ảnh chụp CCCD hoặc hợp đồng thuê nhà trực tiếp vào hồ sơ cư dân. | Đóng vai Kế toán BQT | Chấp nhận (`v1.0`) | Giới hạn tối đa 5 MB mỗi tệp, kiểm tra định dạng thật. |
| `RAW-009` | Xuất danh sách cư dân theo tầng hoặc toàn tòa nhà ra Excel hoặc PDF để nộp Công an phường. | Đóng vai Trưởng BQT | Chấp nhận (`v1.0`) | Hỗ trợ khổ A4 ngang, có quốc hiệu và ô chữ ký. |
| `RAW-010` | Có thanh tìm kiếm nhanh theo tên hoặc số điện thoại để tra cứu ngay số căn hộ. | Đóng vai Kế toán BQT | Chấp nhận (`v1.0`) | Kết hợp bộ lọc tầng, mã căn và trạng thái cư trú. |
| `RAW-011` | Nhập và lưu danh mục khoản phí bắt buộc gồm phí dịch vụ và phí quản lý chung cư. | Đóng vai Thủ quỹ BQT | Chấp nhận (`v1.0`) | Tách riêng khỏi danh mục quỹ tự nguyện. |
| `RAW-012` | Tự động lấy diện tích căn hộ nhân đơn giá để tính phí dịch vụ và phí quản lý. | Đóng vai Thủ quỹ BQT | Chấp nhận (`v1.0`) | Tính bằng kiểu số thập phân chính xác `BigDecimal`. |
| `RAW-013` | Thiết lập linh hoạt đơn giá phí dịch vụ theo loại mặt bằng hoặc theo từng đợt áp dụng. | Đóng vai Trưởng BQT | Chấp nhận (`v1.0`) | Ràng buộc khung 2,500 – 16,500 VNĐ/m²/tháng. |
| `RAW-014` | Điều chỉnh đơn giá phí quản lý khi Hội nghị nhà chung cư thay đổi quyết định. | Đóng vai Thủ quỹ BQT | Chấp nhận (`v1.0`) | Ràng buộc mức tối thiểu từ 7,000 VNĐ/m²/tháng. |
| `RAW-015` | Đầu tháng tự động tổng hợp và lập bảng kê tổng tiền phí dịch vụ, phí quản lý từng căn hộ. | Đóng vai Thủ quỹ BQT | Chấp nhận (`v1.0`) | Chụp diện tích thông thủy và chặn lập trùng kỳ. |
| `RAW-016` | Khi cư dân lên nộp tiền phí thì bấm gạch nợ và đổi trạng thái sang đã nộp. | Đóng vai Thủ quỹ BQT | Chấp nhận (`v1.0`) | Dùng giao dịch ACID và khóa lạc quan chống thu trùng. |
| `RAW-017` | Gõ số phòng để tra cứu ngay lịch sử các tháng đã nộp phí và ngày nộp tiền. | Đóng vai Trưởng BQT | Chấp nhận (`v1.0`) | Lưu kèm người thực hiện thu và mã biên lai. |
| `RAW-018` | Cuối tháng xuất báo cáo tổng doanh thu phí dịch vụ và phí quản lý thực tế thu được. | Đóng vai Trưởng BQT | Chấp nhận (`v1.0`) | Tính tỷ lệ thu theo dòng tiền thực tế trên tổng phải thu. |
| `RAW-019` | Xem danh sách các căn hộ còn nợ phí hàng tháng để BQT gửi nhắc nợ. | Đóng vai Trưởng BQT | Chấp nhận (`v1.0`) | Lọc theo kỳ thu, xuất Excel và PDF riêng biệt. |
| `RAW-020` | Sau khi thu tiền phí thì in phiếu thu hoặc biên lai xác nhận giao cho cư dân. | Đóng vai Thủ quỹ BQT | Chấp nhận (`v1.0`) | Xuất PDF tiếng Việt, biên lai bất biến không sửa xóa. |
| `RAW-021` | Tạo linh hoạt từng đợt vận động quyên góp mới gồm tên quỹ, thời gian và mục đích. | Đóng vai BQT và Tổ dân phố | Chấp nhận (`v1.0`) | Độc lập hoàn toàn với cấu hình biểu phí bắt buộc. |
| `RAW-022` | Khoản đóng góp từ thiện là tùy tâm, không áp mức tối thiểu hay công thức nhân diện tích. | Khảo sát mô phỏng cư dân | Chấp nhận (`v1.0`) | Cho phép nhập số tiền từ 0 VNĐ trở lên. |
| `RAW-023` | Ghi nhận nhanh tiền ủng hộ theo căn hộ, hình thức nộp và in phiếu xác nhận ủng hộ. | Đóng vai Kế toán, Thủ quỹ | Chấp nhận (`v1.0`) | Phát hành phiếu xác nhận riêng biệt theo quy tắc XOR. |
| `RAW-024` | Tách riêng khoản phí bắt buộc và khoản ủng hộ tự nguyện, không gộp vào tổng nợ bắt buộc. | Hội thảo giải quyết xung đột | Chấp nhận (`v1.0`) | Bất biến pháp lý theo Nghị định 93/2021/NĐ-CP. |
| `RAW-025` | Hộ không đóng quỹ tự nguyện không bị tính nợ xấu, không nhắc nợ hay phạt chậm nộp. | Khảo sát mô phỏng cư dân | Chấp nhận (`v1.0`) | Không liên kết bảng quỹ vào bảng công nợ hóa đơn. |
| `RAW-026` | Xuất danh sách tổng kết từng đợt quyên góp chi tiết theo hộ và tổng tiền để công khai. | Khảo sát mô phỏng Tổ dân phố | Chấp nhận (`v1.0`) | Xuất Excel và PDF có ô chữ ký bàn giao BQT, Tổ dân phố. |
| `RAW-027` | Lọc thống kê thu quỹ theo từng tầng, đợt vận động và khoảng thời gian để đối soát. | Đóng vai Kế toán BQT | Chấp nhận (`v1.0`) | Phục vụ đối soát tiền mặt và chuyển khoản cuối đợt. |
| `RAW-028` | Ẩn số CCCD và thông tin cá nhân nhạy cảm trên danh sách công khai tại sảnh tòa nhà. | Khảo sát mô phỏng cư dân | Chấp nhận (`v1.0`) | Chế độ công khai ẩn hoàn toàn CCCD, SĐT và dòng 0 VNĐ. |
| `RAW-029` | Quản lý phương tiện tầng hầm và tính tự động phí gửi xe máy 70,000 VNĐ, ô tô 1,200,000 VNĐ mỗi tháng. | Khảo sát mô phỏng cư dân, BQT | Hoãn sang `v2.0` | Ngoài phạm vi `v1.0` do ưu tiên hoàn thiện bốn luồng cốt lõi. |
| `RAW-030` | Nhập tệp đối soát thu hộ tiền điện, nước, internet từ đơn vị cung cấp bên thứ ba. | Đóng vai Kế toán BQT | Hoãn sang `v2.0` | Phụ thuộc chuẩn dữ liệu đối tác ngoài phạm vi đồ án. |
| `RAW-031` | Quét mã VietQR chuyển khoản và tự động gạch nợ không cần đối soát sao kê thủ công. | Khảo sát mô phỏng cư dân, BQT | Hoãn sang `v2.0` | Đòi hỏi tích hợp cổng ngân hàng thương mại ngoài học phần. |
| `RAW-032` | Cung cấp ứng dụng di động hoặc cổng trực tuyến để cư dân tự tra cứu phí và quỹ. | Khảo sát mô phỏng cư dân | Hoãn sang `v2.0` | Phiên bản `v1.0` tập trung vận hành nội bộ BQT. |

Bên cạnh 32 mong muốn nghiệp vụ từ các bên liên quan, đề bài gốc và yêu cầu phi chức năng về bảo mật (`NFR-02`) đặt ra luồng quản trị tài khoản BQT, phân quyền theo vai trò và xác thực an toàn phiên làm việc. Hai yêu cầu nền tảng này được theo dõi trực tiếp bằng cặp mã `US-SEC-01` và `US-SEC-02` trong bước chuẩn hóa yêu cầu.

### Kịch bản hiện trạng và kịch bản viễn cảnh

Để làm rõ giá trị chuyển đổi của phần mềm trên cùng một chu trình nghiệp vụ hàng tháng tại chung cư BlueMoon, nhóm đối chiếu kịch bản hiện trạng theo sổ giấy, bảng tính rời rạc với kịch bản viễn cảnh khi vận hành BlueMoon BFMS phiên bản đầu tiên. Kịch bản hiện trạng chỉ mô tả các bất cập có căn cứ trực tiếp từ đề bài gốc, mẫu sổ thu tiền thủ công và phân tích quy trình kế toán nội bộ, như trình bày tại Bảng \ref{tbl:ch2-so-sanh-hien-trang-va-vien-canh}.

: So sánh hiện trạng và viễn cảnh {#tbl:ch2-so-sanh-hien-trang-va-vien-canh}

| Bước công việc | Hiện trạng | Viễn cảnh | Yêu cầu liên quan |
|---|---|---|---|
| Quản lý căn hộ và chủ hộ | Lưu diện tích và tên chủ hộ trên bảng tính rời; khi đổi chủ hộ thường ghi đè trực tiếp làm mất lịch sử đối soát. | Quản lý tập trung danh mục 30 tầng theo diện tích thông thủy lớn hơn 0; mọi lần đổi chủ hộ tự động lưu bản chụp lịch sử bất biến. | `RAW-001`, `RAW-002`, `US-001` |
| Cập nhật nhân khẩu và biến động cư trú | Ghi sổ tay và nhập lại vào tệp cục bộ; khi cư dân chuyển đi dễ xóa dòng; theo dõi hạn tạm trú, tạm vắng thủ công bằng mắt. | Nhập một lần trên web, tự động chặn trùng CCCD 12 chữ số toàn tòa nhà, bắt buộc khoảng ngày cho tạm trú hoặc tạm vắng, lưu đính kèm dưới 5 MB và ghi nhật ký thao tác. | `RAW-003` đến `RAW-008`, `US-002`, `US-003` |
| Báo cáo nhân khẩu cho cơ quan chức năng | Lọc thủ công từng dòng trên bảng tính, sao chép sang tệp mới rồi căn chỉnh in mất nhiều giờ và dễ sót dữ liệu. | Tra cứu nhanh theo tên, CCCD, tầng hoặc trạng thái cư trú; xuất trực tiếp tệp Excel 6 cột hoặc PDF khổ A4 ngang chuẩn hành chính trong vài giây. | `RAW-009`, `RAW-010`, `US-004` |
| Cấu hình biểu phí và lập bảng kê tháng | Mở bảng tính cũ, tra cứu diện tích từng phòng rồi nhân tay với đơn giá dịch vụ và quản lý, dễ lệch công thức. | Cấu hình đơn giá có kiểm tra khung pháp lý Thông tư 02/2016/TT-BXD; lập bảng kê toàn tòa nhà hàng loạt bằng `BigDecimal`, chống lập trùng kỳ. | `RAW-011` đến `RAW-015`, `US-005`, `US-006` |
| Thu tiền, gạch nợ và cấp chứng từ tại quầy | Tra tên trên sổ giấy, viết biên lai tay, cuối ngày mới tổng hợp lại vào bảng tính nên dễ nhầm hộ hoặc gạch nợ trùng khi hai người cùng thu. | Tìm nhanh theo mã căn, xác nhận gạch nợ trong giao dịch ACID có khóa lạc quan chống thu trùng và xuất ngay phiếu thu PDF tiếng Việt bất biến. | `RAW-016`, `RAW-017`, `RAW-020`, `US-007` |
| Vận động và ghi nhận đóng góp tự nguyện | Kẻ chung các quỹ xã hội lên cùng sổ thu phí bắt buộc hoặc đi gõ cửa từng căn hộ buổi tối, gây bức xúc vì nhập nhằng công nợ. | Khởi tạo đợt vận động độc lập, ghi nhận số tiền tùy tâm từ 0 VNĐ trở lên và xuất phiếu xác nhận ủng hộ riêng, tách tuyệt đối khỏi nợ phí bắt buộc. | `RAW-021` đến `RAW-025`, `US-008`, `US-009` |
| Đối soát công nợ và công khai danh sách quỹ | Cộng sổ tay bằng máy tính bỏ túi, mất nhiều ngày lập bảng dán sảnh; nguy cơ lộ số CCCD và số điện thoại cư dân khi niêm yết. | Tổng hợp báo cáo nợ phí và quỹ tự nguyện theo thời gian thực; bật chế độ công khai để ẩn hoàn toàn CCCD, SĐT, mã phiếu và dòng 0 VNĐ trước khi xuất Excel hoặc PDF. | `RAW-018`, `RAW-019`, `RAW-026` đến `RAW-028`, `US-010`, `US-011` |
