<!--
Người viết: Nguyễn Xuân Sơn | Rà soát: Phạm Nam Khánh | Hạn: 23/12 17:00 | Đầu vào: C1 | Đầu ra: Ch1
Nguồn tái sử dụng trong repo:
  - docs/01_requirements_and_planning/00_tong_quan_proposal.md
  - docs/01_requirements_and_planning/03_tuyen_ngon_du_an.md
  - docs/02_design_and_architecture/DE_BAI_GOC.md
Hướng dẫn của template:
  - Dung lượng gợi ý: 2-3 trang. Phân biệt rõ dữ kiện có trong đề bài, suy luận của nhóm và giả định.
Trạng thái: Chờ rà soát
-->

# TỔNG QUAN DỰ ÁN {#sec:ch1}

## Bối cảnh và bài toán

Chung cư **BlueMoon** tọa lạc tại ngã tư Văn Phú (quận Hà Đông, TP. Hà Nội), khởi công năm 2021 và đưa vào vận hành từ năm 2023. Tòa nhà có diện tích mặt bằng $450\text{ m}^2$ với quy mô 30 tầng nổi gồm: tầng 1 bố trí ki-ốt thương mại dịch vụ; các tầng 2–5 là khối đế kinh doanh, dịch vụ và kỹ thuật; các tầng 6–29 là 24 tầng căn hộ sinh sống; tầng 30 là khu căn hộ cao cấp Penthouse. Toàn bộ hoạt động quản lý nhân khẩu và thu các khoản phí hàng tháng do **Ban Quản trị ** — tổ chức đại diện hợp pháp do cư dân bầu ra — trực tiếp vận hành.

Hiện trạng quản lý tại chung cư vẫn dựa vào sổ tay ghi chép viết tay kết hợp các tệp bảng tính Microsoft Excel rời rạc. Từ việc phân tích mẫu sổ thu tiền viết tay cùng các phiên khai phá yêu cầu, nhóm xác định bốn nhóm khó khăn cốt lõi đang ảnh hưởng trực tiếp tới hiệu quả vận hành:

1. **Sai sót và tốn công sức tính toán công nợ:** Phí dịch vụ (từ 2.500 đến 16.500 VNĐ/$\text{m}^2$/tháng) và phí quản lý (từ 7.000 VNĐ/$\text{m}^2$/tháng) phải nhân theo diện tích từng căn hộ. Việc tra cứu thủ công trên hàng trăm dòng Excel khiến thủ quỹ dễ nhập nhầm diện tích, bỏ sót hộ chưa nộp hoặc mất nhiều ngày đối soát cuối tháng (căn cứ: đề bài gốc và biên bản phân tích hiện trạng As-Is).
2. **Rủi ro xung đột pháp lý giữa phí bắt buộc và quỹ tự nguyện:** Trên mẫu sổ giấy hiện hành, các khoản phí bắt buộc (dịch vụ, quản lý) và nhiều quỹ đóng góp tự nguyện (Quỹ vì người nghèo, Quỹ biển đảo, Quỹ khuyến học, Quỹ đền ơn đáp nghĩa...) được kẻ chung trên một bảng kê. Từ quy định của Thông tư 02/2016/TT-BXD và Nghị định 93/2021/NĐ-CP, nhóm suy luận rằng nếu gộp chung hai loại khoản thu này vào công nợ hàng tháng sẽ dẫn tới tính nợ xấu sai quy định và gây phản ứng từ cư dân.
3. **Thiếu kiểm soát truy cập, dấu vết và chuẩn hóa cư trú:** Tệp Excel không có cơ chế phân quyền theo vai trò giữa Trưởng BQT, Kế toán và Thủ quỹ; không lưu lịch sử thay đổi chủ hộ hay lịch sử gạch nợ; và rất khó trích xuất nhanh danh sách thường trú, tạm trú, tạm vắng theo Luật Cư trú 2020 khi Công an phường hoặc Tổ dân phố yêu cầu.
4. **Nguy cơ lộ lọt dữ liệu cá nhân khi công khai quỹ:** Khi niêm yết danh sách đóng góp tự nguyện tại sảnh tòa nhà để bảo đảm minh bạch, việc in nguyên bảng tính chứa số CCCD và số điện thoại dễ vi phạm Nghị định 13/2023/NĐ-CP về bảo vệ dữ liệu cá nhân (suy luận pháp lý của nhóm từ yêu cầu công khai danh sách ủng hộ).

Từ bối cảnh đó, bài toán đặt ra là xây dựng **Phần mềm Quản lý Thu phí và Dân cư Chung cư BlueMoon (BlueMoon BFMS)** — một hệ thống web tập trung giúp BQT số hóa hồ sơ căn hộ và nhân khẩu, tự động hóa lập bảng kê phí bắt buộc theo diện tích thông thủy, tách biệt tuyệt đối chứng từ quỹ đóng góp tự nguyện và cung cấp báo cáo đối soát minh bạch, an toàn.

## Tầm nhìn và mục tiêu sản phẩm

Tuyên bố tầm nhìn sản phẩm của BlueMoon BFMS được tổng hợp trong Bảng \ref{tbl:ch1-tuyen-bo-tam-nhin-san-pham}, tập trung vào giá trị vận hành và sự minh bạch thay vì liệt kê thuần túy các tính năng kỹ thuật.

: Tuyên bố tầm nhìn sản phẩm {#tbl:ch1-tuyen-bo-tam-nhin-san-pham}

| Thành phần | Nội dung |
|---|---|
| Dành cho (khách hàng, người dùng mục tiêu) | Ban Quản trị (Admin), Kế toán và Thủ quỹ tại chung cư BlueMoon (cư dân là đối tượng thụ hưởng gián tiếp qua biên lai và báo cáo công khai). |
| Những người đang gặp vấn đề hoặc có nhu cầu | Quản lý hàng trăm căn hộ và nhân khẩu bằng Excel/sổ giấy gây chậm đối soát, dễ sai lệch tiền bạc, khó tách bạch quỹ tự nguyện và thiếu minh bạch khi kiểm toán. |
| Sản phẩm là (tên, loại sản phẩm) | **BlueMoon BFMS** — hệ thống ứng dụng web quản lý cư dân, thu phí chung cư và thống kê báo cáo nội bộ. |
| Mang lại giá trị chính | Rút ngắn thời gian lập bảng kê và thu phí tại quầy, đảm bảo chính xác tuyệt đối số liệu tài chính, tuân thủ chặt chẽ quy định pháp lý và minh bạch quỹ đóng góp. |
| Khác với cách làm hoặc sản phẩm hiện có | Thay thế hoàn toàn sổ tay viết tay và tệp Excel phân mảnh không có kiểm soát giao dịch đồng thời, không phân quyền và không lưu dấu vết chỉnh sửa. |
| Điểm nổi bật của sản phẩm | Tách biệt hoàn toàn phí bắt buộc và quỹ tự nguyện ở cả tầng CSDL lẫn chứng từ (ràng buộc XOR biên lai), chống gạch nợ trùng bằng khóa lạc quan và hỗ trợ chế độ công khai ẩn CCCD/SĐT. |

Để làm căn cứ đối chiếu mức độ thành công ở Chương 12 (Kết luận), nhóm xác lập bốn mục tiêu sản phẩm đo lường được trong Bảng \ref{tbl:ch1-muc-tieu-san-pham} (đồng bộ mã `MT-01` đến `MT-04` trong Sổ mã định danh).

: Mục tiêu sản phẩm {#tbl:ch1-muc-tieu-san-pham}

| Mã | Mục tiêu | Cách đo | Mức cần đạt |
|---|---|---|---|
| `MT-01` | Số hóa toàn diện hồ sơ căn hộ, hộ gia đình và biến động cư trú tuân thủ Luật Cư trú 2020 | Kiểm thử chức năng và kiểm tra ràng buộc CSDL trên `US-001`–`US-004` | 100% hộ `ACTIVE` gắn đúng 1 căn hộ có diện tích $> 0\text{ m}^2$; 100% hồ sơ tạm trú/tạm vắng có khoảng ngày hợp lệ; không trùng CCCD 12 chữ số. |
| `MT-02` | Tự động hóa lập bảng kê phí bắt buộc theo diện tích thông thủy và gạch nợ an toàn giao dịch | Kiểm thử đơn vị, kiểm thử tích hợp và kiểm thử đồng thời trên `US-005`–`US-007`, `US-011` | 100% phép tính tiền dùng `BigDecimal` / `DECIMAL(12,2)` không sai số làm tròn; 0 ca thanh toán trùng khi hai phiên cùng gạch nợ một hóa đơn. |
| `MT-03` | Tách biệt tuyệt đối quỹ đóng góp tự nguyện (NĐ 93/2021) và bảo vệ dữ liệu cá nhân công khai (NĐ 13/2023) | Kiểm tra ràng buộc `CHECK XOR` bảng `receipts` và kiểm thử chế độ Public Mode trên `US-008`–`US-010` | 100% khoản ủng hộ $\ge 0$ VNĐ không gộp vào bảng `invoices`; biên lai bắt buộc và phiếu xác nhận quỹ độc lập 100%; ẩn hoàn toàn CCCD, SĐT, thông tin nhạy cảm và dòng đóng góp $0$ VNĐ khi xuất chế độ công khai. |
| `MT-04` | Đảm bảo chất lượng kỹ thuật, bảo mật phân quyền RBAC và khả năng truy vết đầy đủ ở phiên bản `v1.0` | Báo cáo JaCoCo, báo cáo UAT và ma trận truy vết Chương 11 | Đạt độ phủ dòng lệnh $\ge 85\%$ ở tầng Service và Controller; 100% tuyến quản trị được bảo vệ RBAC (`US-SEC-01`, `US-SEC-02`); 100% `RAW-001`–`RAW-028` truy vết được tới mã nguồn và kiểm thử. |

## Phạm vi và phiên bản

Phạm vi sản phẩm được phân chia rõ giữa phiên bản bàn giao `v1.0` (trong khuôn khổ đồ án học phần IT3180) và lộ trình mở rộng `v2.0` như trình bày tại Bảng \ref{tbl:ch1-pham-vi-theo-phien-ban}.

: Phạm vi theo phiên bản {#tbl:ch1-pham-vi-theo-phien-ban}

| Nhóm chức năng | Nội dung chính | Phiên bản | Căn cứ |
|---|---|---|---|
| Quản trị tài khoản & Bảo mật (`US-SEC-01`, `US-SEC-02`) | Đăng nhập phiên bảo mật, phân quyền RBAC (`ROLE_ADMIN`, `ROLE_ACCOUNTANT`, `ROLE_CASHIER`), khóa tạm sau 5 lần sai mật khẩu, đổi mật khẩu, nhật ký thao tác (`audit_logs`). | `v1.0` (Trong phạm vi) | Đề bài gốc (Luồng 1), `NFR-02` |
| Quản lý Căn hộ, Hộ gia đình & Nhân khẩu (`US-001`–`US-004`) | Quản lý danh mục căn hộ theo diện tích thông thủy, hồ sơ chủ hộ & lịch sử đổi chủ hộ, thêm/sửa nhân khẩu, giấy tờ đính kèm ($\le 5$ MB), biến động thường trú/tạm trú/tạm vắng, xuất danh sách cư dân. | `v1.0` (Trong phạm vi) | `RAW-001`–`RAW-010`, Luật Cư trú 2020 |
| Biểu phí & Thu phí bắt buộc (`US-005`–`US-007`, `US-011`) | Cấu hình đơn giá phí dịch vụ và phí quản lý theo $\text{m}^2$, lập bảng kê hóa đơn tháng hàng loạt, thu tiền & gạch nợ tại quầy có khóa lạc quan, in phiếu thu PDF, tra cứu lịch sử và danh sách nợ phí. | `v1.0` (Trong phạm vi) | `RAW-011`–`RAW-020`, Thông tư 02/2016/TT-BXD |
| Quỹ đóng góp tự nguyện & Công khai (`US-008`–`US-010`) | Tạo đợt vận động quyên góp độc lập, ghi nhận đóng góp tùy tâm ($\ge 0$ VNĐ), in phiếu xác nhận ủng hộ riêng, thống kê tổng kết quỹ và xuất danh sách chế độ công khai ẩn hoàn toàn CCCD/SĐT và dòng $0$ VNĐ. | `v1.0` (Trong phạm vi) | `RAW-021`–`RAW-028`, NĐ 93/2021, NĐ 13/2023 |
| Quản lý phí gửi xe định kỳ | Quản lý phương tiện (xe máy 70.000 VNĐ/tháng, ô tô 1.200.000 VNĐ/tháng) và tự động cộng vào bảng kê tháng. | `v2.0` (Ngoài phạm vi `v1.0`) | `RAW-029`; hoãn do giới hạn thời lượng đồ án và ưu tiên hoàn thiện 4 luồng lõi |
| Thu hộ điện, nước, internet | Nhập/đối soát chỉ số và hóa đơn từ đơn vị cung cấp thứ ba (EVN, nước sạch, viễn thông) để thu hộ. | `v2.0` (Ngoài phạm vi `v1.0`) | `RAW-030`; cần chuẩn kết nối đối tác ngoài phạm vi mô phỏng học phần |
| Thanh toán QR tự động & Cổng cư dân | Tích hợp cổng thanh toán QR gạch nợ tự động và ứng dụng web/mobile cho cư dân tự tra cứu. | `v2.0` (Ngoài phạm vi `v1.0`) | `RAW-031`, `RAW-032`; phiên bản `v1.0` tập trung tối ưu vận hành nội bộ BQT |

Do đề bài gốc mô tả bài toán ở mức tổng quan nghiệp vụ và để mở lựa chọn công nghệ, nhóm ghi nhận các giả định kỹ thuật và nghiệp vụ trong Bảng \ref{tbl:ch1-cac-gia-dinh-du-an} nhằm minh bạch hóa cơ sở thiết kế.

: Các giả định của dự án {#tbl:ch1-cac-gia-dinh-du-an}

| STT | Giả định | Vì sao cần giả định | Ảnh hưởng nếu sai | Tình trạng xác nhận |
|---|---|---|---|---|
| 1 | Kiến trúc triển khai `v1.0` là ứng dụng web tập trung (Spring Boot 3.5, Thymeleaf, PostgreSQL) thay cho ứng dụng Desktop Java/MySQL gợi ý ban đầu. | Đề bài nêu rõ không ràng buộc công nghệ; web tập trung cho phép nhiều kế toán/thủ quỹ truy cập đồng thời mà không cần cài đặt client. | Cần xây dựng lại tầng giao diện nếu khách hàng bắt buộc chạy ứng dụng Desktop độc lập. | Đã chốt trong `DE_BAI_GOC.md` và `PROJECT_CONVENTIONS.md` |
| 2 | Diện tích tính phí là **diện tích thông thủy** (`area_sqm > 0`) và được chụp lại (`area_sqm_snapshot`) tại thời điểm phát hành hóa đơn tháng. | Đề bài không nêu rõ quy tắc khi diện tích căn hộ bị chỉnh sửa sau khi đã lập hóa đơn kỳ trước. | Thay đổi diện tích căn hộ có thể làm sai lệch lịch sử công nợ các tháng đã chốt. | Đã xác nhận trong thiết kế CSDL (`database/schema.sql`) |
| 3 | Loại căn hộ (`KIOT`, `COMMERCIAL`, `RESIDENTIAL`, `PENTHOUSE`) lưu độc lập với số tầng (`1..30`) thay vì suy diễn cứng theo số tầng. | Tầng kỹ thuật/thương mại thực tế có thể chuyển đổi công năng theo quyết định BQT. | Ràng buộc cứng theo tầng sẽ gây lỗi khi nhập các căn hộ ngoại lệ. | Đã chốt ngày 04/11/2026 (`database/schema.sql`) |
| 4 | Toàn bộ dữ liệu cư dân sử dụng để phát triển, kiểm thử và minh họa trong báo cáo là **dữ liệu tổng hợp (synthetic fixtures)**, không dùng dữ liệu công dân thật. | Tuân thủ Nghị định 13/2023/NĐ-CP và quy định an toàn thông tin học phần. | Tiềm ẩn rủi ro vi phạm quyền riêng tư nếu đưa dữ liệu thật vào kho mã nguồn công khai. | Đã áp dụng xuyên suốt dự án (`seed_data.sql`) |
| 5 | Trong `v1.0`, người dùng vận hành trực tiếp là nội bộ BQT (`Admin`, `Accountant`, `Cashier`); vai trò `ROLE_RESIDENT` được dự phòng sẵn ở CSDL cho `v2.0`. | Đề bài giới hạn `v1.0` cho BQT đăng nhập vận hành; cư dân chưa có cổng tra cứu trực tuyến. | Cần bổ sung luồng tự đăng ký và màn hình tự phục vụ nếu yêu cầu mở cổng cư dân ngay ở `v1.0`. | Đã thống nhất trong Tuyên ngôn dự án (`03_tuyen_ngon_du_an.md`) |

## Các bên liên quan

Nhóm phân tích năm nhóm bên liên quan chính dựa trên Tuyên ngôn dự án (`03_tuyen_ngon_du_an.md`) và làm rõ phương thức thu thập ý kiến thực tế trong bối cảnh đồ án học phần tại Bảng \ref{tbl:ch1-cac-ben-lien-quan}.

: Các bên liên quan {#tbl:ch1-cac-ben-lien-quan}

| Bên liên quan | Quan hệ với phần mềm | Mối quan tâm chính | Mức ảnh hưởng | Cách thu thập ý kiến |
|---|---|---|---|---|
| **Ban Quản trị (BQT) chung cư BlueMoon** | Chủ đầu tư, đơn vị phê duyệt phạm vi và quản trị tài khoản (`ROLE_ADMIN`) | Minh bạch thu chi, nắm chính xác biến động nhân khẩu, tỷ lệ thu phí hàng tháng và không phát sinh tranh chấp pháp lý. | Cao | Phân tích đề bài gốc, đóng vai (role-play) theo kịch bản phỏng vấn bán cấu trúc trong `03_tuyen_ngon_du_an.md` |
| **Kế toán & Thủ quỹ / Thu ngân** | Người vận hành hàng ngày (`ROLE_ACCOUNTANT`, `ROLE_CASHIER`) | Lập bảng kê nhanh, tìm phòng và gạch nợ không nhầm lẫn, in phiếu thu tức thì, đối soát quỹ cuối ngày chính xác. | Trung bình (quan tâm Cao) | Phân tích mẫu sổ thu tiền thủ công trong đề bài gốc, đóng vai kịch bản thao tác tại quầy và kiểm thử chấp nhận UAT |
| **Chủ hộ & Cư dân chung cư** | Người nộp phí và đối tượng thụ hưởng gián tiếp | Rõ ràng giữa phí bắt buộc và ủng hộ tự nguyện, nhận biên lai minh bạch, không bị lộ CCCD/SĐT khi niêm yết công khai. | Thấp (quan tâm Cao) | Khảo sát mô phỏng qua biểu mẫu Google Forms và phỏng vấn đóng vai đại diện cư dân |
| **Tổ dân phố & Cơ quan chức năng (Công an phường)** | Cơ quan giám sát hành chính và tuân thủ pháp luật | Dữ liệu thường trú, tạm trú, tạm vắng đầy đủ và đúng chuẩn Luật Cư trú 2020; báo cáo nhân khẩu xuất nhanh khi kiểm tra. | Cao | Tra cứu trực tiếp văn bản pháp lý (Luật Cư trú 2020, Thông tư 02/2016/TT-BXD, Nghị định 93/2021 và 13/2023) |
| **Nhóm phát triển (Nhóm 13)** | Đơn vị phân tích, thiết kế, cài đặt và kiểm thử hệ thống | Yêu cầu rõ ràng, có tiêu chí chấp nhận kiểm chứng được, kiến trúc tách lớp dễ bảo trì và đạt chuẩn chất lượng học phần IT3180. | Trung bình | Họp định kỳ nhóm, rà soát backlog và phản hồi từ giảng viên hướng dẫn |

## Đóng góp và sử dụng AI trong chương

Bảng \ref{tbl:ch1-dong-gop-va-su-dung-ai-trong-chuong-1} ghi nhận phân công thực hiện, rà soát và mức độ sử dụng AI trong Chương 1 theo thang 0–3.

: Đóng góp và sử dụng AI trong Chương 1 {#tbl:ch1-dong-gop-va-su-dung-ai-trong-chuong-1}

| Sản phẩm | Người thực hiện | Người rà soát | Mức AI | Mã nhật ký | Minh chứng |
|---|---|---|---|---|---|
| Toàn bộ Chương 1 (`01_tong_quan.md`) và đăng ký `MT-01`–`MT-04` (`00_so_ma_dinh_danh.md`) | Nguyễn Xuân Sơn | Phạm Nam Khánh | 2 | `AI-041` | Nhánh `docs/final-report`, tệp `chapters/01_tong_quan.md` và `00_so_ma_dinh_danh.md` |

*Nhận xét kiểm chứng AI:* Khi AI tạo bản nháp bảng các bên liên quan, bản nháp ban đầu ghi cách thu thập ý kiến là "phỏng vấn trực tiếp Ban Quản trị và thu ngân thực tế". Nhóm đã rà soát và **chỉnh sửa lại thành "phân tích đề bài gốc, mẫu sổ thu tiền thủ công và đóng vai theo kịch bản phỏng vấn"** để phản ánh trung thực bối cảnh triển khai đồ án học phần, đồng thời bổ sung ranh giới rõ ràng giữa dữ kiện đề bài, suy luận pháp lý và giả định thiết kế.
