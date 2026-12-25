<!--
Người viết: Phạm Nam Khánh | Rà soát: Nguyễn Xuân Sơn | Hạn: 24/12 18:00 | Đầu vào: C2, 5 phiếu 11.3 | Đầu ra: Ch11.4–11.6
Nguồn tái sử dụng trong repo:
  - docs/04_final_report/chapters/11c_phieu_01_son.md .. 11c_phieu_05_huy.md
  - docs/04_final_report/appendices/pl_a_00_tong_hop_huy.md .. pl_a_05_huy.md
  - docs/04_final_report/appendices/pl_d_commit_pr_hoa.md
  - docs/sprints/sprint-2-3-4/RETROSPECTIVE_FINAL.md
  - git shortlog -sn --no-merges v1.0.0
Hướng dẫn của template:
  - Năm dòng đầu ghi sản phẩm tiêu biểu. Số commit và số PR chỉ để tham khảo, không dùng để xếp hạng.
  - Đánh giá độc lập trước, họp thống nhất sau. Mọi cách chia, kể cả chia đều, đều cần căn cứ. Ghi lại ý kiến khác nếu có.
  - Tổng hợp từ biên bản rút kinh nghiệm. Đối chiếu đủ các rủi ro ở Bảng 3.6.
Trạng thái: Chờ rà soát
-->

## Tổng hợp đóng góp

Bảng \ref{tbl:ch11-tong-hop-dong-gop-cua-nhom} tổng hợp sản phẩm tiêu biểu, thống kê sử dụng AI từ Phụ lục \ref{sec:pl-a} và dữ liệu lịch sử Git tại phiên bản phát hành `v1.0.0`, gồm 113 commit không tính commit hợp nhất và 55 Pull Request kỹ thuật tại Phụ lục \ref{sec:pl-d} cùng 3 Pull Request đóng gói cuối kỳ. Các chỉ số commit và Pull Request chỉ mang tính tham khảo minh bạch, không dùng để xếp hạng thành viên do đặc thù khác nhau giữa lập trình, kiểm thử và điều phối nghiệp vụ.

: Tổng hợp đóng góp của nhóm {#tbl:ch11-tong-hop-dong-gop-cua-nhom}

| Nội dung | Sơn | Khánh | Hoà | Đức Anh | Huy |
|---|---|---|---|---|---|
| Yêu cầu, đặc tả | Khai phá quỹ tự nguyện, biên bản giải quyết xung đột, Ch1, Ch2.3 | Chủ trì khai phá, 32 `RAW`, 13 `US`, Backlog, Sổ mã C1, Ch4.1–4.2 | Khai phá cư dân, đặc tả `UC-07` đến `UC-13`, `QT-01` đến `QT-10`, NFR | Khai phá biểu phí và thu phí, đối chiếu luồng giao diện | Chuẩn hóa AC Given–When–Then, đặc tả `UC-01` đến `UC-06`, `UC-B01` đến `UC-B03` |
| Phân tích, thiết kế | Lược đồ 14 bảng PostgreSQL, ERD khái niệm và vật lý, Ch5.1–5.4 | Quy chuẩn đồng bộ kiến trúc và phụ lục pháp lý | Kiến trúc Pure Web 4 lớp, thiết kế tuyến điều khiển, bảo mật RBAC | Bố cục dùng chung Thymeleaf và thiết kế giao diện Ch6.6 | Thiết kế CFG, bảng quyết định 5 quy tắc và ma trận kiểm thử |
| Xây dựng | Căn hộ, chủ hộ, cư dân, báo cáo nợ phí, báo cáo quỹ và Public Mode | Không viết mã nghiệp vụ; sửa cấu hình phát hành `v1.0.0` | Tài khoản, xác thực, xuất báo cáo cư dân, biểu phí, hóa đơn, thu phí, quỹ | Toàn bộ giao diện Thymeleaf 4 Sprint, trang 403, Tablet, múi giờ | Bộ 44 lớp kiểm thử Unit, MockMvc, đồng thời PostgreSQL và hạ tầng test |
| Kiểm thử | Kiểm chứng DDL 14 bảng và 14 ca tích hợp PostgreSQL | Thiết kế và thực thi trọn bộ 4 đợt UAT (18/18 ca cuối kỳ) | Viết kiểm thử đơn vị và tích hợp kèm các PR lõi | Kiểm thử hiển thị giao diện và kiểm thử `CashierPaymentViewTest` | Chủ trì QA, 539/539 ca Surefire, JaCoCo 93.10%, báo cáo kiểm thử |
| Quản lý, tài liệu, triển khai | Nhóm trưởng, nghiệm thu nội bộ `PM-03`, hạ tầng LaTeX và PlantUML | Điều phối Scrum/Kanban, 4 mốc SemVer, HDSD, Demo, Retrospective | Quy ước kho mã nguồn, quy ước AI, Ch9 cài đặt, Phụ lục D và F | Biên tập giao diện hướng dẫn sử dụng, kịch bản trình diễn và PDF | Tổng hợp Chương 10, Phụ lục A và Phụ lục C |
| Số sản phẩm thực hiện / rà soát | 9 tệp báo cáo, 16 gói việc / rà soát 23 PR | 18 tệp báo cáo, 4 đợt UAT, 4 tag / rà soát 10 tệp | 15 tệp báo cáo, 14 gói việc / rà soát 21 PR | 6 tệp báo cáo, 14 gói giao diện / phối hợp rà soát UI | 8 tệp báo cáo, 12 gói QA / rà soát 2 PR và tài liệu |
| Số lần dùng AI mức 1 / 2 / 3 (Bảng A.1 và A.2) | 2 nhỏ / 10 / 0 | 4 nhỏ / 8 / 0 | 4 nhỏ / 3 / 9 | 3 nhỏ / 10 / 1 | 3 nhỏ / 2 / 6 |
| Số commit tại `v1.0.0` (không tính hợp nhất) | 45 | 13 | 26 | 18 | 11 |
| Số PR tạo / rà soát (Phụ lục D và đợt cuối) | 16 / 23 | 7 / 3 | 13 / 21 | 14 / 0 | 8 / 2 |

## Đánh giá chéo

Sau khi hoàn thành năm phiếu đóng góp cá nhân và phát hành phiên bản `v1.0.0`, từng thành viên tự đánh giá độc lập theo bốn tiêu chí trên thang điểm 10, sau đó cả nhóm họp tổng kết ngày 24/12/2026 để thống nhất mức đóng góp tại Bảng \ref{tbl:ch11-danh-gia-cheo-trong-nhom}. Nhóm thống nhất tỷ lệ đóng góp bằng nhau 20% cho mỗi thành viên dựa trên ba căn cứ cụ thể: cả năm vai trò đều hoàn thành 100% hạng mục được giao đúng mốc phát hành ngày 24/12/2026, không có thành viên nào gây đứt gãy đường găng hoặc phải gánh thay phần việc cốt lõi, và khối lượng nỗ lực phân bổ cân bằng giữa năm trụ cột bổ trợ nhau gồm cơ sở dữ liệu cùng nghiệp vụ lõi, bảo mật cùng tài chính, giao diện, kiểm thử tự động và điều phối nghiệp vụ cùng UAT. Cả năm thành viên đều đồng thuận hoàn toàn với kết quả đánh giá, không phát sinh ý kiến bảo lưu khác biệt.

: Đánh giá chéo trong nhóm {#tbl:ch11-danh-gia-cheo-trong-nhom}

| Thành viên được đánh giá | Hoàn thành việc được giao | Chất lượng sản phẩm | Phối hợp | Hiểu sản phẩm | Nhận xét chính | Mức đóng góp thống nhất (%) |
|---|---|---|---|---|---|---|
| Nguyễn Xuân Sơn | 10/10 | 10/10 | 10/10 | 10/10 | Khóa sớm lược đồ 14 bảng, xử lý dứt điểm các lỗi PostgreSQL khó và rà soát kỹ thuật chặt chẽ xuyên suốt bốn Sprint. | 20% |
| Phạm Nam Khánh | 10/10 | 10/10 | 10/10 | 10/10 | Bám sát tiến độ bốn Sprint, phát hiện sớm 13 lỗi UAT, điều phối đóng sạch lỗi và phát hành đủ bốn mốc SemVer chuẩn. | 20% |
| Phạm Thái Hoà | 10/10 | 10/10 | 10/10 | 10/10 | Xây dựng vững tầng bảo mật RBAC, biểu phí, gạch nợ và quỹ tự nguyện, đồng thời rà soát chéo kỹ thuật nghiêm túc. | 20% |
| Nghiêm Đức Anh | 10/10 | 10/10 | 10/10 | 10/10 | Hoàn thành trọn bộ giao diện bốn Sprint, xử lý nhanh các bản vá Tablet, 403, múi giờ và biên tập tốt hướng dẫn sử dụng. | 20% |
| Nguyễn Hợp Huy | 10/10 | 10/10 | 10/10 | 10/10 | Đạt 539/539 ca kiểm thử tự động và độ phủ JaCoCo 93.10%, thiết kế bài bản CFG và kiểm thử đồng thời trên PostgreSQL thật. | 20% |

## Bài học về làm việc nhóm

Từ buổi họp cải tiến cuối kỳ ngày 24/12/2026, nhóm tổng hợp năm bài học thực tiễn có tác động trực tiếp đến tiến độ và chất lượng sản phẩm trong Bảng \ref{tbl:ch11-bai-hoc-kinh-nghiem}.

: Bài học kinh nghiệm {#tbl:ch11-bai-hoc-kinh-nghiem}

| Nội dung | Xảy ra khi nào | Hành động cải tiến | Kết quả |
|---|---|---|---|
| Khóa sớm lược đồ 14 bảng một lần duy nhất kèm kịch bản nâng cấp | Đầu Chặng 0 ngày 08/12/2026 | Thiết kế đầy đủ toàn bộ bảng và ràng buộc pháp lý trước khi chia nhánh Sprint 2 đến Sprint 4. | Loại bỏ hoàn toàn xung đột lược đồ giữa các thành viên và giúp Backend gối đầu trơn tru. |
| Thực thi UAT trên trình duyệt nối PostgreSQL 17 ngay cuối từng chặng | Cuối Sprint 1, 2 và 3 | Mở gói vá lỗi tách theo tầng sở hữu mã nguồn ngay sau mỗi báo cáo UAT thay vì dồn cuối kỳ. | Phát hiện và đóng sạch 13/13 lỗi thực tế (Tablet, 403, múi giờ, 409 HTML, PDF) trước `v1.0.0`. |
| Hợp nhất Controller mới trước khi có kiểm thử khiến độ phủ tụt sát ngưỡng | Giữa Chặng 2 ngày 17/12/2026 | Yêu cầu kiểm tra cổng JaCoCo tối thiểu 85% trước khi hợp nhất thêm nhánh giao diện hoặc điều khiển. | Đưa độ phủ gộp Service và Controller tăng vững từ 85.14% lên 93.10% ở bản `v1.0.0`. |
| Nhãn giao diện tiếng Anh lẫn tiếng Việt và chậm thống nhất quy chuẩn hiển thị | Cuối Sprint 1 và Chặng 2 | Ban hành bộ quy ước Việt hóa, múi giờ `Asia/Ho_Chi_Minh` và định dạng dấu phẩy hàng nghìn chung. | Đồng bộ hoàn toàn HTML, Excel và PDF ở phiên bản `v1.0.0`, không còn lỗi hiển thị. |
| Chậm chốt sổ mã định danh C1 và dải mã AI khi nhiều người cùng viết báo cáo | Đầu đợt viết báo cáo 23/12/2026 | Khóa ngay C1, C3 và phân dải mã cố định theo thành viên kết hợp rà soát chéo trước khi xuất PDF. | Giảm sửa chéo và thống nhất 100% mã `RAW`, `US`, `UC`, `TC`, `AI` trên toàn báo cáo. |

Đối chiếu kết quả ứng phó thực tế đối với toàn bộ sáu rủi ro trọng yếu đã nhận diện tại Bảng \ref{tbl:ch3-rui-ro-va-bien-phap} được tổng kết tại Bảng \ref{tbl:ch11-doi-chieu-rui-ro-thuc-te}.

: Đối chiếu kết quả quản lý rủi ro thực tế {#tbl:ch11-doi-chieu-rui-ro-thuc-te}

| Rủi ro | Có xảy ra không | Cách xử lý và hiệu quả |
|---|---|---|
| `RSK-01`: Nhân sự bị dồn lịch học phần khác hoặc giảm thời gian đột xuất | Có xảy ra cục bộ | Áp dụng gói việc nhỏ 2 đến 4 giờ và hỗ trợ chéo giữa Sơn và Hoà ở tầng máy chủ; tiến độ tổng vẫn giữ trọn phạm vi `v1.0.0`. |
| `RSK-05`: Chậm tiến độ các chặng đầu dồn áp lực về sát hạn nộp | Có xảy ra (trễ 3 đến 4 ngày ở Sprint 1 đến 3) | Áp dụng chiến lược mở rộng CSDL một lần, gối đầu Backend chặng sau và tận dụng hai ngày đệm 23/12 đến 24/12; chốt đúng hạn `v1.0.0` ngày 24/12/2026. |
| `RSK-11`: Gộp nhầm quỹ tự nguyện vào công nợ bắt buộc vi phạm Nghị định 93/2021 | Không xảy ra trên sản phẩm | Phòng ngừa thành công ngay từ tầng CSDL (`CHECK XOR`), bộ kiểm thử bất biến và xác minh PostgreSQL 17 đạt 0 vi phạm. |
| `RSK-12`: Trùng CCCD toàn tòa nhà hoặc lỗi định dạng hồ sơ, tệp đính kèm | Có phát sinh lỗi biên ở Chặng 1 | Bổ sung kiểm tra chữ ký nhị phân, giới hạn 5 MB kèm thông báo tiếng Việt ở PR `#163`; đạt 100% trong hồi quy UAT. |
| `RSK-13`: Hai thủ quỹ gạch nợ đồng thời gây trùng biên lai | Có phát sinh lỗi hiển thị `409` JSON ở Chặng 2 | Cơ chế `@Version` chặn sạch giao dịch trùng (`4/4` test đồng thời PostgreSQL đạt); hoàn thiện thêm cảnh báo flash HTML tiếng Việt ở PR `#191`. |
| `RSK-14`: Lệch quy tắc nghiệp vụ hoặc sai sót khi dùng AI hỗ trợ | Có xảy ra ở vài bản nháp ban đầu | Rà soát PR chéo, đối chiếu mã nguồn và kiểm chứng PostgreSQL giúp loại bỏ kịp thời đề xuất sửa lược đồ thừa (`AI-069`), mô tả sai Public Mode (`AI-026`) và biên kiểm thử sai (`AI-082`); 0 rò rỉ dữ liệu nhạy cảm. |
