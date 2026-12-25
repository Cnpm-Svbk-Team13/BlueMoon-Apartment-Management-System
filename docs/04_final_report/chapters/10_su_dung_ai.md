<!--
Người viết: Nguyễn Hợp Huy | Rà soát: Phạm Nam Khánh | Hạn: 24/12 18:00 | Đầu vào: C8 (nhật ký AI cả nhóm) | Đầu ra: Ch10
Nguồn tái sử dụng trong repo:
  - docs/04_final_report/chapters/03d_quy_uoc_ai_hoa.md
  - docs/04_final_report/appendices/pl_a_00_tong_hop_huy.md
  - docs/04_final_report/appendices/pl_a_01_son.md
  - docs/04_final_report/appendices/pl_a_02_khanh.md
  - docs/04_final_report/appendices/pl_a_03_hoa.md
  - docs/04_final_report/appendices/pl_a_04_ducanh.md
  - docs/04_final_report/appendices/pl_a_05_huy.md
Ghi chú đồng bộ C8:
  - Phạm vi thống kê phủ đủ 5/5 thành viên đã nộp nhật ký (49 lượt AI-001..011, AI-021..028, AI-041..050, AI-061..072, AI-081..088 và 16 nhóm sử dụng nhỏ).
Hướng dẫn của template:
  - Dung lượng gợi ý: 4-6 trang. Phân tích từ nhật ký ở Phụ lục A, không chép lại. Mỗi nhận định dẫn một mã AI-xxx. Nhóm không dùng AI chỉ viết mục 10.1.
Trạng thái: Chờ rà soát
-->

# SỬ DỤNG AI TRONG DỰ ÁN {#sec:ch10}

Chương này tổng hợp, phân tích và đánh giá thực tế việc sử dụng công cụ AI trong quá trình phát triển mã nguồn, xây dựng kiểm thử tự động, soạn kịch bản và tổng hợp báo cáo kiểm thử chấp nhận người dùng (UAT), quản lý phát hành và đồng bộ tài liệu kỹ thuật của hệ thống BlueMoon BFMS. Toàn bộ số liệu và nhận định đều được tổng hợp trực tiếp từ nhật ký có dấu vết kiểm chứng tại Phụ lục \ref{sec:pl-a} và đối chiếu với quy ước sử dụng AI đã thống nhất tại Chương \ref{sec:ch3}.

Phạm vi thống kê bao gồm đầy đủ dữ liệu có dấu vết của cả 5 thành viên: Nghiêm Đức Anh với dải `AI-001`–`AI-011`, Phạm Nam Khánh với dải `AI-021`–`AI-028`, Nguyễn Xuân Sơn với dải `AI-041`–`AI-050`, Phạm Thái Hoà với dải `AI-061`–`AI-072` và Nguyễn Hợp Huy với dải `AI-081`–`AI-088`, tương ứng 49 lượt sử dụng có ảnh hưởng đến sản phẩm và 16 nhóm sử dụng nhỏ.

## Công cụ AI đã sử dụng

Nhóm sử dụng nhiều công cụ AI khác nhau tùy công đoạn. Các công cụ trò chuyện trực tuyến hỗ trợ dựng khung giao diện, lược đồ cơ sở dữ liệu và hạ tầng kiểm thử ban đầu, trong khi tiện ích tích hợp IDE và tác nhân lập trình xử lý các thay đổi mã nguồn nhiều tệp; riêng công đoạn soạn kịch bản UAT, kế hoạch phát hành và tổng hợp báo cáo kết hợp tác nhân lập trình cùng công cụ dựng sơ đồ. Danh mục các công cụ trong nhật ký của 5 thành viên được tổng hợp tại Bảng \ref{tbl:ch10-cong-cu-ai}.

: Công cụ AI {#tbl:ch10-cong-cu-ai}

| Công cụ | Mô hình hoặc phiên bản | Hình thức sử dụng | Thành viên sử dụng | Mục đích chính | Thời gian sử dụng |
|---|---|---|---|---|---|
| ChatGPT | Phiên bản web | Trò chuyện trực tuyến | Nghiêm Đức Anh, Nguyễn Hợp Huy, Nguyễn Xuân Sơn | Dựng khung bố cục giao diện, trang đăng nhập, biểu phí, thanh đầu trang, khung DDL 7 bảng ban đầu, hạ tầng H2 và tra cứu lỗi Pull Request. | 02/11/2026 đến 22/12/2026 |
| Claude | Phiên bản web | Trò chuyện trực tuyến | Nguyễn Hợp Huy | Thiết lập cấu hình H2 tương thích PostgreSQL, bộ dữ liệu mẫu dùng chung và khung kiểm thử lược đồ Testcontainers. | 05/11/2026 đến 21/11/2026 |
| GitHub Copilot | Copilot Chat và `gpt-6-luna` | Tiện ích tích hợp trong IDE | Nghiêm Đức Anh, Phạm Thái Hoà, Nguyễn Xuân Sơn | Xây dựng giao diện tài khoản, bảng điều khiển, căn hộ, chủ hộ, cư dân; hỗ trợ tầng thực thể, dịch vụ cư dân, báo cáo tài chính và rà soát luồng truy cập theo vai trò. | 02/11/2026 đến 23/12/2026 |
| Codex | `gpt-5.6-sol` và `gpt-6.2-sol` | Tác nhân lập trình trong VS Code | Phạm Thái Hoà, Nghiêm Đức Anh, Nguyễn Xuân Sơn | Cài đặt dịch vụ và bộ điều khiển máy chủ cho cư dân, biểu phí, hóa đơn, gạch nợ, quỹ tự nguyện, báo cáo công nợ và quỹ công khai, vá lỗi UAT và giao diện bảng kê, quầy thu, báo cáo. | 08/12/2026 đến 23/12/2026 |
| Antigravity | `Gemini` | Tác nhân lập trình trong IDE | Phạm Nam Khánh, Nguyễn Hợp Huy, Nguyễn Xuân Sơn | Soạn khung kịch bản và tổng hợp báo cáo bốn đợt UAT, đối chiếu lỗi với backlog, lập kế hoạch phát hành, đồng bộ kiến trúc; viết mã kiểm thử CFG, bảng quyết định, Unit, MockMvc, bất biến pháp lý và cạnh tranh PostgreSQL; dựng biểu đồ PlantUML và hoàn thiện báo cáo LaTeX. | 21/11/2026 đến 25/12/2026 |

## Tổng hợp theo công đoạn

Quá trình áp dụng AI trong dự án tuân theo nguyên tắc phân định ranh giới rõ ràng giữa phần tăng tốc tạo khung lặp mẫu và phần quyết định nghiệp vụ, kỹ thuật của con người. Bên cạnh 49 lượt có AI tham gia ở mức 2 và mức 3, nhiều công đoạn cốt lõi được thành viên chủ động thực hiện hoàn toàn không dùng AI ở mức 0, gồm chốt phạm vi 13 câu chuyện người dùng cùng 4 bất biến pháp lý, tự tính lại độ phức tạp đồ thị luồng điều khiển trên mã thật, thực hiện cài đặt thử độc lập bản phát hành tại Chương \ref{sec:ch9} và rà soát phê duyệt chéo mọi Pull Request. Sự phân chia chi tiết theo từng công đoạn được trình bày tại Bảng \ref{tbl:ch10-phan-chia-cong-viec-giua-thanh-vien-va-a}, trong đó mỗi mã nhật ký xuất hiện đúng một lần.

: Phân chia công việc giữa thành viên và AI {#tbl:ch10-phan-chia-cong-viec-giua-thanh-vien-va-a}

| Công đoạn | Việc AI đã làm | Việc thành viên đã làm và quyết định | Mức AI | Mã nhật ký |
|---|---|---|---|---|
| Chốt nghiệp vụ, cài đặt thử độc lập và phê duyệt PR | Không sử dụng AI. | Thành viên tự chốt phạm vi và 4 bất biến pháp lý, tự tính độ phức tạp đồ thị luồng điều khiển, tự cài đặt thử bản phát hành `v1.0.0` tại Chương \ref{sec:ch9} và thực hiện phê duyệt chéo toàn bộ Pull Request. | 0 | Không phát sinh mã AI |
| Giao diện Thymeleaf, biểu mẫu và thanh đầu trang | Tạo khung bố cục chung, giao diện đăng nhập, quản lý tài khoản, bảng điều khiển, căn hộ, chủ hộ, cư dân, biểu phí, lập bảng kê, quỹ tự nguyện, báo cáo công nợ và lớp nạp thông tin người dùng. | Xóa màn hình AI sinh dư ngoài yêu cầu, bỏ chế độ xem trước và thẻ ẩn `_csrf` thừa, sửa thẻ biểu mẫu cùng lỗi tra cứu CCCD, chuẩn hóa nhãn tiếng Việt, bổ sung bộ lọc kỳ thu và kiểm chứng qua kiểm thử giao diện. | 2 | `AI-001`, `AI-002`, `AI-003`, `AI-004`, `AI-005`, `AI-006`, `AI-007`, `AI-008`, `AI-010`, `AI-011` |
| Giao diện quầy thu tiền và gạch nợ tại quầy | Tạo trọn giao diện quầy thu ngân hỗ trợ tìm kiếm nhanh, gạch nợ hóa đơn và liên kết tải phiếu thu PDF. | Đặt yêu cầu khớp luồng nghiệp vụ quầy thu, rà soát cấu trúc giao diện và chạy xác minh kiểm thử hiển thị `CashierPaymentViewTest`. | 3 | `AI-009` |
| Máy chủ tra cứu chứng từ, vá lỗi UAT và điều hướng thu ngân | Bổ sung truy vấn hóa đơn đã nộp cùng tải lại phiếu thu, vá ba lỗi UAT phân hệ cư dân và điều chỉnh điểm vào sau đăng nhập cho Thủ quỹ. | Giữ nguyên tắc tải lại biên lai không tạo giao dịch mới, kiểm chứng từng bản vá qua các lớp kiểm thử web cư dân, báo cáo và phân quyền chuyển hướng. | 2 | `AI-066`, `AI-070`, `AI-071` |
| Máy chủ dịch vụ cư dân, thu phí bắt buộc và quỹ tự nguyện | Xây dựng khung dịch vụ, bộ điều khiển, truy vấn và kiểm thử luồng chính cho xuất báo cáo cư dân, biểu phí, lập bảng kê, gạch nợ, phiếu thu, quỹ tự nguyện, Việt hóa thông báo và kiểm tra đầu vào đóng góp. | Chốt quy tắc nghiệp vụ, hoàn tác thay đổi lược đồ thừa, tách đề xuất chống ghi lặp sang kế hoạch mở rộng, rà soát giao dịch đồng thời và phối hợp xử lý nhánh kiểm thử biểu phí. | 3 | `AI-061`, `AI-062`, `AI-063`, `AI-064`, `AI-065`, `AI-067`, `AI-068`, `AI-069`, `AI-072` |
| Hạ tầng kiểm thử H2, Testcontainers và kiểm thử học thuật | Sinh khung cấu hình H2 tương thích PostgreSQL, dữ liệu mẫu dùng chung, kiểm thử lược đồ Testcontainers, khung đường cơ sở đăng nhập và bảng quyết định căn hộ. | Sửa bí danh khóa giao dịch H2, bỏ nạp trigger PostgreSQL trên H2, bác bỏ thông số cũ $V(G)=7$ và biên `-50`, tự tính lại $V(G)=9$ và mức ngắn mạch 11, tách kiểm tra kiểu liệt kê sang tầng bộ điều khiển. | 2 | `AI-081`, `AI-082` |
| Bộ kiểm thử tự động Unit, MockMvc, bất biến và PostgreSQL | Sinh phần lớn mã kiểm thử chủ hộ, hoàn tác giao dịch, phân hệ cư dân, biên đơn giá Thông tư 02/2016, cạnh tranh `@Version`, bất biến quỹ 0 VNĐ, chế độ công khai và bộ điều khiển Chặng 3. | Tự cấu hình biến môi trường PostgreSQL cô lập, sửa lỗi khóa ngoại dữ liệu mẫu biên lai, bổ sung ca biên 5 MB, quét PDF đa trang, chống tiêm công thức Excel, đồng bộ assertion sau hợp nhất và chạy cổng JaCoCo. | 3 | `AI-083`, `AI-084`, `AI-085`, `AI-086`, `AI-087`, `AI-088` |
| Soạn kịch bản, báo cáo UAT, phát hành và đồng bộ kiến trúc | Soạn khung kịch bản và tổng hợp báo cáo UAT bốn chặng, đối chiếu nhật ký lỗi với backlog, đề xuất lộ trình phát hành và soát lệch tài liệu kiến trúc. | Tự thực thi toàn bộ kịch bản UAT trên trình duyệt Chrome và truy vấn PostgreSQL 17, đối chiếu từng tiêu chí chấp nhận, giải nén đối soát tệp Excel, xem trực quan ảnh PDF, tự chốt mức độ lỗi, chạy cổng chất lượng trước khi gắn tag và giới hạn phạm vi sửa tài liệu pháp lý. | 2 | `AI-021`, `AI-022`, `AI-023`, `AI-024`, `AI-025`, `AI-026`, `AI-027`, `AI-028` |
| Thiết kế CSDL 14 bảng, máy chủ Cư dân, Báo cáo tài chính và vá lỗi UAT | Tạo khung DDL 7 và 14 bảng, kịch bản nâng cấp `002`, khung dịch vụ cư dân, tải tệp 5 MB, ánh xạ biểu phí, báo cáo công nợ, báo cáo quỹ công khai xuất Excel/PDF và xử lý xung đột `@Version`. | Chốt tách bảng `persons`, ràng buộc `CHECK XOR`, cột `apartment_type` độc lập tầng, thay JPQL null bằng JPA `Specification`, giữ chữ số thập phân tiền tệ, ẩn hoàn toàn 5 thông tin và dòng 0 VNĐ ở Public Mode và chạy kiểm chứng trên PostgreSQL 17. | 2 | `AI-045`, `AI-046`, `AI-047`, `AI-048`, `AI-049`, `AI-050` |
| Soạn thảo báo cáo kỹ thuật và dựng biểu đồ PlantUML | Dựng khung Chương 1, Ch2.3, Ch5.1–5.4, Ch6.4 cùng mã PlantUML cho biểu đồ hoạt động, sáu biểu đồ trình tự, biểu đồ lớp phân tích và ERD khái niệm, vật lý. | Sửa lỗi làn swimlane, đổi quan hệ căn hộ với hộ gia đình để lưu lịch sử, thêm ràng buộc `XOR` tại `Receipt`, chuẩn hóa 14 lớp tiếng Anh khớp mã nguồn, bỏ ví dụ che dấu sao và chạy kiểm tra `lint_report.ps1`. | 2 | `AI-041`, `AI-042`, `AI-043`, `AI-044` |

Tổng hợp phân bố 49 lượt sử dụng AI theo bốn mức từ 0 đến 3 trên đầy đủ 5 trên 5 thành viên được trình bày tại Bảng \ref{tbl:ch10-thong-ke-muc-ai}.

: Thống kê số lượt sử dụng AI theo mức độ {#tbl:ch10-thong-ke-muc-ai}

| Mức AI | Số lần sử dụng trong nhật ký | Sản phẩm tiêu biểu |
|---|---:|---|
| 0 (Không sử dụng) | 0 | Chốt phạm vi và 4 bất biến pháp lý, tự tính đồ thị CFG trên mã thật, cài đặt thử độc lập bản `v1.0.0` tại Chương \ref{sec:ch9} và phê duyệt chéo toàn bộ Pull Request. |
| 1 (AI hỗ trợ) | 0 | Không phát sinh mã riêng trong bảng chính; 16 nhóm tra cứu, giải thích ngắn tương đương mức hỗ trợ được ghi gộp tại Bảng \ref{tbl:pl-a-su-dung-nho} thuộc Phụ lục \ref{sec:pl-a}. |
| 2 (Cùng thực hiện) | 33 | Giao diện Thymeleaf và thanh đầu trang (`AI-001`–`AI-008`, `AI-010`, `AI-011`), kịch bản, báo cáo bốn đợt UAT và quản lý phát hành (`AI-021`–`AI-028`), thiết kế CSDL, máy chủ cư dân, báo cáo tài chính và báo cáo kỹ thuật (`AI-041`–`AI-050`), vá lỗi và tra cứu chứng từ máy chủ (`AI-066`, `AI-070`, `AI-071`), hạ tầng kiểm thử và CFG (`AI-081`, `AI-082`). |
| 3 (AI thực hiện chính) | 16 | Giao diện quầy thu tiền (`AI-009`), dịch vụ máy chủ các phân hệ cư dân, phí bắt buộc và quỹ tự nguyện (`AI-061`–`AI-065`, `AI-067`–`AI-069`, `AI-072`), bộ kiểm thử tự động Unit, MockMvc và PostgreSQL thật (`AI-083`–`AI-088`). |
| **Tổng cộng (5/5 thành viên)** | **49** | **Nghiêm Đức Anh 11 lượt, Phạm Nam Khánh 8 lượt, Nguyễn Xuân Sơn 10 lượt, Phạm Thái Hoà 12 lượt và Nguyễn Hợp Huy 8 lượt.** |

Số liệu tại Bảng \ref{tbl:ch10-thong-ke-muc-ai} cho thấy mức 2 chiếm tỷ trọng cao nhất với 33 trên 49 lượt, tương đương 67.35%. Mức này tập trung ở công đoạn xây dựng giao diện Thymeleaf, thiết kế cơ sở dữ liệu, báo cáo tài chính, soạn kịch bản và báo cáo UAT cùng dựng biểu đồ kỹ thuật, nơi sản phẩm cần chỉnh sửa liên tục để khớp tiếng Việt hành chính, dữ liệu mẫu PostgreSQL và tiêu chuẩn học phần. Mức 3 chiếm 16 trên 49 lượt, tương đương 32.65%, chủ yếu rơi vào giai đoạn mở rộng nhanh mã nguồn máy chủ theo khung kiến trúc đã định hình từ Sprint 1 và sinh bộ ca kiểm thử lặp cấu trúc khi tiêu chí chấp nhận đã chốt rõ ràng. Dù ở mức 2 hay mức 3, không có lượt sử dụng nào được hợp nhất mà bỏ qua bước chạy kiểm thử và rà soát chéo.

## Tình huống điển hình

Mục này phân tích ba tình huống có dấu vết trong nhật ký dự án khi kết quả AI tạo ra lệch phạm vi, sai thông số học thuật hoặc không khớp kiến trúc hiện có. Mỗi tình huống tập trung vào cách nhóm phát hiện lỗi, xử lý và điều chỉnh quy trình làm việc sau đó.

: Phân tích tình huống 1: Sinh dư màn hình, lặp thẻ ẩn CSRF và lệch chuỗi Việt hóa trên giao diện {#tbl:ch10-phan-tich-tinh-huong-so-ten-tinh-huong}

| Nội dung | Mô tả |
|---|---|
| Bối cảnh và mã nhật ký | Giai đoạn dựng bố cục dùng chung, giao diện căn hộ, chủ hộ và biểu phí bằng ChatGPT và Copilot Chat tại `AI-001`, `AI-004`, `AI-005`, `AI-007`, liên quan trực tiếp đến lỗi UAT Sprint 1 `BUG-005`. |
| Vấn đề AI tạo ra | Khi chỉ yêu cầu tạo bố cục dùng chung và thông báo flash, AI tự ý sinh thêm cả trang quản lý căn hộ cùng biểu mẫu chủ hộ ngoài phạm vi (`AI-001`). Ở giao diện căn hộ và chủ hộ, nhãn tiếng Việt do AI tạo lệch với chuỗi tiếng Anh trong bộ kiểm thử và phát sinh lỗi tra cứu CCCD (`AI-004`, `AI-005`). Đến màn hình biểu phí, AI tự bổ sung chế độ xem trước không có trong đặc tả và chèn thủ công thẻ ẩn `_csrf` bên trong biểu mẫu vốn đã dùng `th:action` (`AI-007`), dẫn tới tình trạng lặp hai thẻ `_csrf` giống lỗi `BUG-005` tại các biểu mẫu đăng xuất và sửa nhân khẩu. |
| Cách phát hiện | Thành viên phát hiện màn hình thừa và chế độ xem trước qua rà soát từng tệp giao diện trước khi commit (`AI-001`, `AI-007`); lệch chuỗi và lỗi tra cứu CCCD lộ ra khi chạy kiểm thử `HouseholdHeadWebTest` (`AI-004`, `AI-005`); lỗi lặp thẻ ẩn `_csrf` được phát hiện khi kiểm tra trực tiếp cây DOM trên trình duyệt trong đợt UAT Sprint 1 (`BUG-005`). |
| Cách xử lý | Xóa toàn bộ tệp giao diện tự sinh ngoài phạm vi và chế độ xem trước, sửa logic tra cứu CCCD, đồng bộ chuỗi tiếng Việt giữa giao diện với kiểm thử và loại bỏ các thẻ ẩn `_csrf` khai báo thủ công (PR `#156`, `#162`). |
| Điều chỉnh quy trình sau sự cố | Nhóm thiết lập thói quen giới hạn phạm vi tệp rõ ràng trong câu lệnh gợi ý cho giao diện, kiểm tra sạch cây DOM cho mọi biểu mẫu `th:action` nhằm chặn lặp `_csrf`, đồng thời yêu cầu rà soát nhãn tiếng Việt khớp với cả đặc tả lẫn lớp kiểm thử web trước khi mở Pull Request. |

: Phân tích tình huống 2: Sai lệch đồ thị luồng điều khiển và xung đột dữ liệu mẫu khóa ngoại trong kiểm thử {#tbl:ch10-phan-tich-tinh-huong-so-ten-tinh-huong-2}

| Nội dung | Mô tả |
|---|---|
| Bối cảnh và mã nhật ký | Giai đoạn xây dựng bộ kiểm thử đường cơ sở CFG, bảng quyết định căn hộ và tích hợp kiểm thử thu phí, quỹ tự nguyện tại `AI-082`, `AI-067` và `AI-086`. |
| Vấn đề AI tạo ra | Tại `AI-082`, AI đề xuất khung kiểm thử đăng nhập theo độ phức tạp đồ thị luồng điều khiển cũ $V(G)=7$ và sử dụng giá trị biên diện tích `-50` không khớp cấu trúc nhánh và tập biên thực tế trong mã nguồn `AuthService` cùng `ApartmentService`. Sau đó, khi tích hợp bản sửa biểu phí (`AI-067`) và phân hệ quỹ tự nguyện `#P30` (`AI-086`), ca kiểm thử biểu phí cũ bị lệch giao diện gọi hàm và dữ liệu mẫu khởi tạo biên lai quỹ trong `CashierControllerTest` vi phạm ràng buộc khóa ngoại mới của bảng biên lai. |
| Cách phát hiện | Sai lệch đồ thị CFG và bảng quyết định bị phát hiện khi thành viên đọc trực tiếp từng nhánh câu lệnh trong mã nguồn thật để tự đếm số nút và cạnh, xác định độ phức tạp thật là $V(G)=9$ và mức tách điều kiện ngắn mạch bằng 11. Xung đột khóa ngoại và ca kiểm thử lệch được phát hiện ngay khi chạy cổng chất lượng Maven trên H2 và PostgreSQL thật sau khi hợp nhất mã mới. |
| Cách xử lý | Bác bỏ hoàn toàn bộ thông số $V(G)=7$ và biên `-50`, viết lại 9 đường cơ sở cùng 9 ca biên dùng đồng hồ cố định `Clock.fixed` và tách phần kiểm tra giá trị liệt kê sai sang `ApartmentControllerTest` (`AI-082`). Phối hợp gỡ tạm ca biểu phí lệch trên nhánh sửa để QA tái cấu trúc trọn vẹn 40 ca tham số hóa (`AI-067`, `AI-085`), đồng thời tạo PR `#164` sửa sạch dữ liệu mẫu biên lai quỹ trong `CashierControllerTest` (`AI-086`). |
| Điều chỉnh quy trình sau sự cố | Nhóm quy định mọi thông số phân tích hộp trắng như nút, cạnh và độ phức tạp CFG bắt buộc do thành viên tự tính từ mã nguồn thật trước khi nhờ AI sinh khung mã, đồng thời chạy lại toàn bộ bộ kiểm thử liên phân hệ trên cả H2 và PostgreSQL ngay sau mỗi đợt hợp nhất nhánh lớn. |

: Phân tích tình huống 3: Đề xuất thay đổi lược đồ vượt phạm vi và lỗ hổng xác thực biên ở tầng máy chủ {#tbl:ch10-phan-tich-tinh-huong-3}

| Nội dung | Mô tả |
|---|---|
| Bối cảnh và mã nhật ký | Giai đoạn triển khai phân hệ quỹ tự nguyện, sửa lỗi UAT phân hệ cư dân và kiểm chứng chấp nhận trên trình duyệt nối PostgreSQL 17 tại `AI-069`, `AI-070`, `AI-072`, `AI-024` và `AI-028`. |
| Vấn đề AI tạo ra | Khi sinh mã máy chủ cho chiến dịch quỹ và ghi nhận đóng góp ở `AI-069`, AI đề xuất chỉnh sửa lược đồ cơ sở dữ liệu cùng cơ chế chống ghi lặp nằm ngoài thiết kế 14 bảng chuẩn đã khóa từ đầu Sprint 2. Ở chiều ngược lại, các bản sinh máy chủ ban đầu bỏ sót một số chi tiết biên như chưa tách nhật ký chuyển trạng thái cư trú riêng, thiếu dòng tóm tắt từ khóa lọc trên báo cáo PDF, thiếu chuẩn hóa khoảng trắng tên người nộp và chưa chặn địa chỉ IP vượt giới hạn cột nhật ký (`AI-070`, `AI-072`). |
| Cách phát hiện | Thay đổi lược đồ thừa được phát hiện ngay ở bước tác giả tự rà soát thay đổi đối chiếu với lược đồ chuẩn trước khi hợp nhất PR `#154` (`AI-069`). Các lỗi hiển thị PDF, tải tệp vượt 5 MB và thiếu nhật ký cư trú bị bắt trong đợt UAT Chặng 1 trên Chrome nối PostgreSQL 17 (`AI-024`), còn các khe hở xác thực dữ liệu ghi đóng góp bị phát hiện qua rà soát nhánh kiểm thử QA (`AI-072`) và xác nhận đóng sạch trong Final UAT (`AI-028`). |
| Cách xử lý | Hoàn tác ngay phần thay đổi lược đồ không cần thiết, ghi nhận riêng đề xuất chống ghi lặp vào kế hoạch mở rộng thay vì phá vỡ cấu trúc bảng chuẩn (`AI-069`). Triển khai các bản vá kèm kiểm thử hồi quy cho từng lỗi ở tầng máy chủ tại PR `#163` và PR `#183` (`AI-070`, `AI-072`), sau đó xác minh lại toàn phần bằng kiểm thử tự động và UAT trên PostgreSQL 17 (`AI-028`). |
| Điều chỉnh quy trình sau sự cố | Nhóm siết chặt quy tắc cấm AI tự ý sửa lược đồ cơ sở dữ liệu đã đóng băng khi lập trình chức năng nghiệp vụ, đồng thời duy trì kiểm chứng hai lớp gồm kiểm thử biên tự động ở tầng dịch vụ kết hợp UAT trực quan trên tệp PDF, Excel và truy vấn PostgreSQL thật. |

## Kiểm chứng kết quả của AI

Nhóm thống nhất nguyên tắc không coi việc hỏi lại AI là hoạt động kiểm chứng. Mọi đầu ra có AI hỗ trợ đều phải đi qua ít nhất một cơ chế kiểm chứng khách quan gồm chạy bộ kiểm thử tự động, đối chiếu trực tiếp với cơ sở dữ liệu PostgreSQL thật, kiểm tra tệp kết xuất Excel và PDF hoặc rà soát chéo trên Pull Request bởi thành viên khác. Các biện pháp kiểm chứng cụ thể theo từng loại sản phẩm được tổng hợp tại Bảng \ref{tbl:ch10-bien-phap-kiem-chung-theo-loai-san-pham}.

: Biện pháp kiểm chứng theo loại sản phẩm {#tbl:ch10-bien-phap-kiem-chung-theo-loai-san-pham}

| Loại sản phẩm | Rủi ro chính | Biện pháp kiểm chứng | Người thực hiện | Vấn đề đã phát hiện, mã nhật ký |
|---|---|---|---|---|
| Giao diện Thymeleaf và biểu mẫu | Sinh dư màn hình, lặp thẻ ẩn `_csrf`, vỡ bố cục trên máy tính bảng, lệch chuỗi tiếng Việt hoặc hiển thị sai tên liệt kê. | Rà soát mã nguồn từng tệp trước commit, chạy kiểm thử giao diện và MockMvc, kiểm tra DOM và độ phân giải 768x1024 trên Chrome trong 4 đợt UAT. | Nghiêm Đức Anh, Phạm Nam Khánh, Nguyễn Xuân Sơn | Sinh dư trang căn hộ (`AI-001`), bỏ nút thừa trang đăng nhập (`AI-002`), lệch chuỗi kiểm thử (`AI-004`, `AI-005`), thừa chế độ xem trước và `_csrf` (`AI-007`), lỗi hiển thị enum (`AI-011`). |
| Mã nguồn máy chủ và bảo mật | Đổi lược đồ trái thiết kế, sai giao dịch đồng thời, sót xác thực biên, lệch múi giờ hoặc chưa đồng bộ đường dẫn với giao diện. | Chạy kiểm thử đơn vị, kiểm thử tích hợp H2, kiểm thử cạnh tranh `@Version` trên PostgreSQL thật, đối chiếu lược đồ chuẩn và rà soát PR chéo. | Phạm Thái Hoà, Nguyễn Xuân Sơn, Nguyễn Hợp Huy | Thay đổi lược đồ thừa ở phân hệ quỹ (`AI-069`), lệch dữ liệu bộ lọc và tải tệp khi ghép giao diện (`AI-062`), sót kiểm tra tên người nộp và độ dài IP (`AI-072`), thiếu luồng chuyển hướng Thủ quỹ (`AI-071`). |
| Mã kiểm thử tự động Unit, MockMvc và PostgreSQL | Số nhánh CFG sai mã thật, chạy sai môi trường H2 so với PostgreSQL, dữ liệu mẫu vi phạm khóa ngoại hoặc assertion lệch sau hợp nhất. | Đối chiếu từng nhánh trên mã nguồn thật, tách chạy riêng trên PostgreSQL thật và Testcontainers, chạy cổng chất lượng JaCoCo và kiểm tra chéo PR. | Nguyễn Hợp Huy, Phạm Thái Hoà, Nguyễn Xuân Sơn | Sai số nhánh $V(G)=7$ và biên `-50` (`AI-082`), xung đột trigger và bí danh khóa trên H2 (`AI-081`), lỗi khóa ngoại dữ liệu mẫu biên lai (`AI-086`), lệch assertion sau hợp nhất `main` (`AI-088`). |
| Kịch bản UAT, kế hoạch phát hành và tài liệu kiến trúc | Kịch bản lệch dữ liệu mẫu, báo cáo bỏ sót lỗi hiển thị PDF hay Excel, tài liệu mô tả sai công nghệ thực tế. | Đối chiếu trực tiếp tiêu chí chấp nhận, truy vấn `psql` trên PostgreSQL 17, giải nén kiểm tra XML của `.xlsx`, mở ảnh dựng từng tệp `.pdf` và đối chiếu lệnh tìm lớp thực tế. | Phạm Nam Khánh, Phạm Thái Hoà, Nguyễn Xuân Sơn | Điều chỉnh ca biên khớp dữ liệu mẫu (`AI-021`), tự thực thi toàn bộ kịch bản trên Chrome và kiểm tra tải tệp qua `curl` (`AI-024`), loại bỏ mô tả Virtual Threads chưa cài đặt (`AI-026`), sửa tham số `expectedVersion` khi kiểm chứng xung đột (`AI-028`). |

Đối chiếu thực tế vận hành qua bốn Sprint với bốn nhóm quy ước sử dụng AI tại Bảng \ref{tbl:ch3-quy-uoc-su-dung-ai-theo-loai-cong-viec} của Chương \ref{sec:ch3} cho thấy nhóm giữ đúng nguyên tắc phân quyền quyết định và bảo mật dữ liệu, nhưng vẫn có những khâu rà soát chưa đủ chặt ở các Sprint đầu và phải siết lại qua các đợt sửa lỗi. Kết quả đối chiếu theo bốn nhóm quy ước được trình bày tại Bảng \ref{tbl:ch10-doi-chieu-quy-uoc-ai}.

: Đối chiếu thực hiện quy ước sử dụng AI của nhóm {#tbl:ch10-doi-chieu-quy-uoc-ai}

| Quy ước | Thực hiện | Giải thích, điều chỉnh |
|---|---|---|
| Yêu cầu và thiết kế theo Bảng \ref{tbl:ch3-quy-uoc-su-dung-ai-theo-loai-cong-viec} | Đạt | Thành viên tự chốt phạm vi, 4 bất biến pháp lý và lược đồ 14 bảng. Khi AI tự đề xuất thay đổi lược đồ ở `AI-069` hoặc thêm chế độ xem trước ở `AI-007`, tác giả đã đối chiếu đặc tả và loại bỏ trước khi hợp nhất; việc đồng bộ tài liệu kiến trúc tại `AI-026` được giới hạn đúng phạm vi và đối chiếu với số lớp thực tế. |
| Lập trình và rà soát theo Bảng \ref{tbl:ch3-quy-uoc-su-dung-ai-theo-loai-cong-viec} | Đạt sau điều chỉnh | Toàn bộ Pull Request đều có thành viên khác rà soát chéo và không giao AI phê duyệt. Tuy vậy, ở các Sprint đầu, khâu rà soát mẫu Thymeleaf và kiểm thử MockMvc chưa kiểm tra cấu trúc thẻ ẩn `_csrf` trùng lặp (`AI-007`, `BUG-005`), thiếu khối hiển thị lỗi toàn cục (`BUG-007`) và hiển thị thời gian theo UTC thay vì GMT+7 (`BUG-011`). Nhóm đã điều chỉnh bằng cách bổ sung kiểm thử nội dung hiển thị, múi giờ Việt Nam và bắt buộc soát DOM trong UAT. |
| Kiểm thử theo Bảng \ref{tbl:ch3-quy-uoc-su-dung-ai-theo-loai-cong-viec} | Đạt sau điều chỉnh | Kết quả mong đợi được dẫn từ đặc tả và tiêu chí chấp nhận; số liệu CFG sai của AI tại `AI-082` được bác bỏ và cổng chất lượng cuối đạt 539 trên 539 ca cùng 93.10% độ bao phủ dòng. Một ngoại lệ thực tế xảy ra tại `AI-067` khi nhánh sửa lỗi biểu phí tạm bỏ ca kiểm thử đang lỗi để không chặn tích hợp rồi chuyển QA hoàn thiện lại ở `AI-085`; nhóm rút kinh nghiệm đồng bộ sớm bộ kiểm thử giữa các nhánh liên quan. |
| Tài liệu và bảo mật dữ liệu theo Bảng \ref{tbl:ch3-quy-uoc-su-dung-ai-theo-loai-cong-viec} | Đạt | Mọi số liệu hiệu năng, tỷ lệ đạt và ghi chú phát hành tại `AI-022`, `AI-025`, `AI-027`, `AI-028` đều đối chiếu trực tiếp từ lịch sử Git, báo cáo Surefire, JaCoCo và PostgreSQL 17. Toàn bộ dữ liệu trao đổi với AI chỉ dùng dữ liệu tổng hợp giả lập, không ghi nhận rò rỉ mật khẩu, chuỗi kết nối hay CCCD thật. |

## Đánh giá và bài học

Từ 49 lượt sử dụng có dấu vết và 16 nhóm sử dụng nhỏ trên đầy đủ 5 thành viên, nhóm đúc kết ranh giới thực tế giữa những đầu việc phát huy hiệu quả khi giao AI hỗ trợ và những quyết định bắt buộc phải do con người nắm quyền kiểm soát tại Bảng \ref{tbl:ch10-nen-giao-khong-nen-giao}.

: Tổng kết việc nên giao và không nên giao cho AI {#tbl:ch10-nen-giao-khong-nen-giao}

| Nên giao | Không nên giao | Căn cứ từ dự án |
|---|---|---|
| Dựng khung giao diện lặp mẫu, bảng danh sách và biểu mẫu CRUD khi đã có đặc tả rõ. | Chốt phạm vi màn hình, kiểm soát thẻ bảo mật `_csrf` hay quyết định nhãn nghiệp vụ tiếng Việt mà không soát DOM. | AI tăng tốc dựng giao diện tốt tại `AI-003`, `AI-006`, `AI-009`, nhưng từng sinh dư màn hình (`AI-001`), thêm chế độ xem trước thừa và lặp thẻ `_csrf` (`AI-007`, `BUG-005`). |
| Tạo khung mã dịch vụ, bộ điều khiển và bộ chuyển đổi theo kiến trúc phân tầng đã cố định. | Thay đổi lược đồ cơ sở dữ liệu, quyết định phạm vi giao dịch hoặc chốt quy tắc nghiệp vụ pháp lý. | AI hoàn thành nhanh khung máy chủ nhiều phân hệ (`AI-061`–`AI-065`), nhưng từng đề xuất đổi lược đồ không cần thiết tại `AI-069` và bỏ sót xác thực biên tại `AI-072`. |
| Sinh khung ca kiểm thử tham số hóa quy mô lớn, ma trận phân quyền RBAC và dữ liệu mẫu tổng hợp. | Tính độ phức tạp đồ thị CFG, xác định kết quả mong đợi hoặc kết luận ca kiểm thử đạt khi chưa chạy trên môi trường thật. | AI hỗ trợ phủ rộng 44 lớp kiểm thử (`AI-083`–`AI-088`), nhưng từng đưa số nhánh sai $V(G)=7$ (`AI-082`) và dữ liệu mẫu vi phạm khóa ngoại (`AI-086`). |
| Lập dàn ý kịch bản UAT, tổng hợp nhật ký lỗi và đối chiếu nhanh danh mục tài liệu với mã nguồn. | Đánh giá mức độ nghiêm trọng của lỗi, xác nhận hiển thị trực quan PDF hay kết luận nghiệm thu phiên bản. | AI hỗ trợ cấu trúc hóa bốn đợt UAT và soát tài liệu (`AI-021`, `AI-023`, `AI-026`), song chất lượng PDF, Excel và toàn vẹn PostgreSQL 17 chỉ được bảo đảm nhờ thành viên kiểm tra trực tiếp (`AI-024`, `AI-027`, `AI-028`). |
| Tra cứu nhanh thao tác Git phức tạp, giải thích thông báo lỗi CI hoặc nguyên nhân sai khác assertion. | Tự ý sửa cấu hình build, bỏ qua kiểm thử đang lỗi dài hạn hoặc phê duyệt hợp nhất Pull Request. | Các lượt tra cứu nhỏ giúp xử lý nhanh xung đột PR `#15`, nhận diện lỗi `HTTP 429` trên CI và sửa kiểm thử múi giờ tại Phụ lục \ref{sec:pl-a}, trong khi quyền quyết định hợp nhất luôn thuộc thành viên rà soát. |

Việc sử dụng AI ở mức 3 trong nhiều tác vụ lập trình máy chủ và viết kiểm thử tự động (`AI-061`–`AI-069`, `AI-083`–`AI-088`) giúp nhóm kịp tiến độ bốn Sprint, nhưng cũng để lại khoảng trống nhất định về kỹ năng thực hành thuần túy. Một số thành viên chưa thực sự thuần thục khi phải tự viết từ đầu cấu hình bảo mật Spring Security, tự kiểm tra hành vi ngầm của mẫu Thymeleaf kết hợp CSRF như ở `BUG-005` và `BUG-007`, xử lý chuyển đổi múi giờ giữa tầng lưu trữ và hiển thị như ở `BUG-011`, hoặc tự dựng bộ kiểm thử MockMvc phức tạp mà không có khung gợi ý ban đầu. Ngoài ra, tâm lý tin vào bản mã biên dịch sạch dễ làm giảm sự chú ý tới các chi tiết nhỏ chỉ lộ ra khi chạy trên trình duyệt và cơ sở dữ liệu PostgreSQL thật.

Kinh nghiệm rút ra là chỉ nên dùng AI sau khi đã tự nắm chắc mô hình dữ liệu, quy tắc pháp lý và ranh giới thay đổi của từng phần việc. Trong các dự án sau, nhóm cần tự phác thảo luồng xử lý cùng tiêu chí kiểm chứng trước khi đặt câu lệnh cho AI, đọc kỹ từng thay đổi trước khi commit và chủ động tự lập trình các phần nhạy cảm về giao dịch, bảo mật và cấu trúc dữ liệu.
