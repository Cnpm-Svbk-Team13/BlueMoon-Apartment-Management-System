# Phản biện ERD hiện hành — 04/11/2026

Phạm vi: ERD 7 bảng, schema, seed, US/AC, quy chuẩn, ánh xạ và bộ kiểm tra hiện hành. US-001 / RAW-001/002 / DB-01/02 / BE-02/03; US-SEC-01/02 / NFR-02 / BE-01; nền US-002/003; NFR-01; QA-05. Đây là audit, không sửa mô hình nghiệp vụ hoặc nghiệm thu Sprint.

## Kết luận chuẩn hóa

Hai phụ thuộc bắc cầu cũ đã được loại bỏ theo các quy tắc mới: loại độc lập tầng, lịch sử chỉ tham chiếu hộ và hộ cố định căn. Không thấy thêm vi phạm 3NF trong các thuộc tính quan hệ theo phụ thuộc đã khai báo. JSONB snapshot được giữ như tài liệu lịch sử có chủ đích; không chứng nhận cấu trúc nội bộ đạt 1NF–3NF. Loại độc lập tầng là thay đổi giả định nghiệp vụ, không chỉ là biến đổi kỹ thuật; cần giữ quyết định này nhất quán với mô tả tòa nhà trong AGENTS.md.

## Phát hiện và phản ví dụ

1. **Ưu tiên cao — khóa ghi không bảo vệ bước đọc trước đó.** `schema.sql:261` lấy advisory lock khi ghi. Hai lượt cùng đọc failed_attempts=0 rồi lần lượt ghi 1 đều được chấp nhận, cuối cùng là 1 thay vì 2. Đã tái hiện lịch xen kẽ đọc A, đọc B, ghi A, ghi B bằng các kết nối riêng. Đây là khoảng trống hợp đồng triển khai US-SEC-02, chưa phải lỗi Java đã triển khai. Service phải khóa trước khi đọc trạng thái để quyết định hoặc dùng cập nhật nguyên tử/kiểm tra version và xử lý xung đột. Chốt thứ tự advisory lock và row lock; SELECT FOR UPDATE trước advisory lock có thể gây đảo thứ tự khóa.

2. **Ưu tiên cao — tài khoản được đổi người mà nhật ký cũ vẫn trỏ cùng user.** `schema.sql:39` chỉ kiểm tra FK/UNIQUE, không bất biến person_id. Probe đổi admin sang người An thành công; truy audit cũ qua users/persons trả về An. Nên cố định danh tính người của tài khoản sau khi tạo; trường hợp sửa gán nhầm phải có quy trình và chứng cứ riêng. Không dùng tái gán tài khoản như bàn giao quyền cho nhân viên mới. Truy vết US-SEC-01 / NFR-02, BE-01.

3. **Ưu tiên cao trước nghiệm thu US-001 — lịch sử có thể thiếu hoặc sai.** Đổi chủ Lan sang An và đổi HEAD thành OTHER được chấp nhận cuối transaction, số sự kiện vẫn là 4. Snapshot có đủ tên khóa nhưng mọi giá trị JSON null cũng được chấp nhận (`schema.sql:121`). DDL đã công khai giao tính đúng của lịch sử cho Service; đây là phần chưa hoàn thành, không phải phát hiện trái tài liệu. Cần test tích hợp mọi luồng đổi chủ/sửa hồ sơ dùng chung, cập nhật nhiều hộ khi cùng người đại diện, kiểm chứng before/after và rollback. Trigger append-only chỉ bảo vệ bản ghi đã tồn tại, không chứng minh lịch sử đầy đủ hoặc đúng.

4. **Ưu tiên vừa — hồ sơ cư trú hiện tại vẫn thuộc hộ đã kết thúc.** `schema.sql:75`, `:89`, `:323` không ràng buộc trạng thái hộ với cư trú. Probe chuyển HK-BM-00601 sang MOVED_OUT vẫn giữ 2 residents. Cần chốt quy trình chuyển đi: chuyển/xóa hồ sơ hiện tại kèm lịch sử, hay mô hình hóa các đợt cư trú. Không suy TAM_VANG là chuyển đi vĩnh viễn. Trước US-002/003 cần xác định báo cáo cư dân hiện tại lọc và xử lý trường hợp này thế nào.

5. **Ưu tiên vừa — khóa toàn cục và quét toàn tập trong trigger theo từng dòng.** `schema.sql:268` tuần tự hóa mọi ghi persons/users/households/residents, gồm cả tăng failed_attempts. `:297–339` quét tập tài khoản hoặc cư trú ở mỗi deferred row event, ngay cả thay đổi không liên quan email/HEAD. Import M dòng có thể gây M lượt kiểm tra toàn tập; đăng nhập có thể phải đợi transaction nhập cư dân. Đây là phân tích cấu trúc, chưa đo thời gian chịu tải. Giảm phạm vi kiểm tra theo ID bị tác động, tránh kích hoạt ở cột không liên quan, dùng khóa theo bất biến và thứ tự thống nhất; chỉ thay sau khi có test tranh chấp. Cần đo NFR-01 với dữ liệu đại diện.

## Phần đã làm tốt và giới hạn

FK và chỉ mục cho đường truy cập chính đã có; partial unique bảo vệ một hộ ACTIVE; CCCD, điện thoại, diện tích và khoảng ngày có CHECK; HEAD được kiểm tra cuối transaction; hộ cố định căn bảo toàn đường truy lịch sử; snapshot và audit chống sửa/xóa. Chưa có căn cứ đề xuất thêm index hàng loạt khi chưa có query thực tế/EXPLAIN.

US-002 còn ngày/nơi cấp CCCD và attachment; US-003 còn chính sách lưu lịch sử cư trú. Phân hệ tài chính và Public Mode không có trong bootstrap hiện tại. Đây là phạm vi chưa triển khai, không đánh giá đạt toàn v1.0. Các thông số luật chỉ được đối chiếu như yêu cầu nội bộ, không thực hiện thẩm định pháp lý hiện hành.

## Bằng chứng thực chạy

- `python database/tests/verify_erd_revision.py`: PostgreSQL 17.11, 60/60 đạt, gồm 6 kịch bản hai kết nối; không suy rộng thành kiểm thử UAT.
- `python -X utf8 database/tests/review_counterexamples.py`: exit 0; tái hiện 5 phản ví dụ nêu trên. Các probe thành công nghĩa là DB cho phép tình huống, không phải nghiệp vụ đạt. Bốn probe dùng SET CONSTRAINTS ALL IMMEDIATE trước ROLLBACK; probe bộ đếm ghi vào container riêng rồi dọn toàn container.
- Hai lần thử probe trước bị lỗi in tiếng Việt và gặp PostgreSQL đang khởi động lại sau init; lần cuối dùng UTF-8 và chờ cổng TCP sẵn sàng, hoàn thành tất cả probe.
- Container riêng tên ngẫu nhiên, network none, không publish cổng/volume; tự dọn trong finally. Không tác động VM.
- Không sửa schema/seed/Java; chỉ thêm probe và báo cáo. Không chạy Maven do phạm vi audit SQL. Chưa kiểm tra PostgreSQL 16, tải lớn, quyền DB ứng dụng hay tích hợp Service.

Trạng thái: thiết kế/DDL đã tồn tại; baseline và phản ví dụ đã thực chạy; còn các khoảng trống trên, chưa nghiệm thu nghiệp vụ. Kết thúc audit không có nghĩa các phát hiện đã được sửa.
