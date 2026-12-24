<!--
Người viết: Phạm Nam Khánh | Rà soát: Nguyễn Xuân Sơn | Hạn: 24/12 18:00 | Đầu vào: C1 | Đầu ra: Danh mục thuật ngữ
Nguồn tái sử dụng trong repo:
  - docs/PROJECT_CONVENTIONS.md
Hướng dẫn của template:
  - Chỉ giữ các thuật ngữ có trong báo cáo, bổ sung thuật ngữ nghiệp vụ và công nghệ của nhóm, xếp theo bảng chữ cái.
Trạng thái: Chờ rà soát
-->

# DANH MỤC THUẬT NGỮ VÀ TỪ VIẾT TẮT {.unnumbered}

Bảng \ref{tbl:ch0-danh-muc-thuat-ngu} tổng hợp các thuật ngữ chuyên ngành, từ viết tắt nghiệp vụ và kỹ thuật được sử dụng thống nhất trong toàn bộ báo cáo, sắp xếp theo thứ tự bảng chữ cái.

: Danh mục thuật ngữ và từ viết tắt {#tbl:ch0-danh-muc-thuat-ngu}

| Thuật ngữ, viết tắt | Tên đầy đủ | Nghĩa dùng trong báo cáo |
|---|---|---|
| AC | Acceptance Criteria | Tiêu chí chấp nhận dùng để kiểm chứng mức độ hoàn thành của từng User Story. |
| ACID | Atomicity, Consistency, Isolation, Durability | Bốn tính chất bảo đảm an toàn giao dịch cơ sở dữ liệu khi gạch nợ và ghi nhận đóng góp. |
| BA | Business Analyst | Vai trò phân tích nghiệp vụ, chuẩn hóa yêu cầu và thực thi kiểm thử chấp nhận UAT. |
| BCrypt | Blowfish Cryptographic Hash | Thuật toán băm mật khẩu một chiều có muối ngẫu nhiên với hệ số chi phí 10 vòng. |
| BFMS | BlueMoon Facility Management System | Tên hệ thống Phần mềm Quản lý Thu phí và Dân cư Chung cư BlueMoon. |
| BQT | Ban Quản trị | Tổ chức đại diện do cư dân chung cư BlueMoon bầu ra để trực tiếp vận hành tòa nhà. |
| CCCD | Căn cước công dân | Mã số định danh cá nhân 12 chữ số của cư dân, kiểm tra duy nhất toàn tòa nhà. |
| CFG | Control Flow Graph | Đồ thị luồng điều khiển dùng thiết kế ca kiểm thử theo phương pháp đường cơ sở. |
| CI | Continuous Integration | Quy trình tích hợp liên tục chạy biên dịch và kiểm thử tự động trên mỗi yêu cầu hợp nhất. |
| CRUD | Create, Read, Update, Delete | Bốn thao tác dữ liệu cơ bản gồm thêm mới, tra cứu, cập nhật và xóa bản ghi. |
| CSDL | Cơ sở dữ liệu | Hệ thống lưu trữ dữ liệu có cấu trúc của phần mềm trên PostgreSQL 17. |
| CSRF | Cross-Site Request Forgery | Cơ chế phòng chống giả mạo yêu cầu liên trang trên các biểu mẫu gửi dữ liệu POST. |
| DDL | Data Definition Language | Ngôn ngữ định nghĩa lược đồ bảng, khóa ngoại, chỉ mục và ràng buộc trong SQL. |
| DTO | Data Transfer Object | Đối tượng trung gian mang dữ liệu đã kiểm chứng giữa tầng giao diện và tầng dịch vụ. |
| ERD | Entity-Relationship Diagram | Biểu đồ thực thể liên kết mô tả cấu trúc dữ liệu ở mức khái niệm và vật lý. |
| FK | Foreign Key | Khóa ngoại thiết lập toàn vẹn tham chiếu giữa các bảng trong cơ sở dữ liệu quan hệ. |
| GWT | Given – When – Then | Cấu trúc viết tiêu chí chấp nhận gồm điều kiện đầu vào, hành động và kết quả kỳ vọng. |
| H2 | H2 Database Engine | Hệ quản trị cơ sở dữ liệu trên bộ nhớ dùng cho kiểm thử nhanh tầng dịch vụ và điều khiển. |
| HTTP | Hypertext Transfer Protocol | Giao thức truyền tải siêu văn bản giữa trình duyệt người dùng và máy chủ web. |
| INVEST | Independent, Negotiable, Valuable, Estimable, Small, Testable | Sáu tiêu chí đánh giá chất lượng một User Story trong phát triển phần mềm linh hoạt. |
| IPO | Input – Process – Output | Bảng phân tích đầu vào, quy tắc xử lý và đầu ra cho các nghiệp vụ có tính toán phức tạp. |
| JaCoCo | Java Code Coverage | Công cụ đo tỷ lệ bao phủ dòng lệnh và nhánh mã nguồn Java trong kiểm thử tự động. |
| JPA | Jakarta Persistence API | Chuẩn ánh xạ đối tượng quan hệ giữa lớp thực thể Java và bảng cơ sở dữ liệu. |
| JSON | JavaScript Object Notation | Định dạng trao đổi dữ liệu văn bản cấu trúc dùng cho phản hồi lỗi API và bản chụp lịch sử. |
| MoSCoW | Must, Should, Could, Won't | Phương pháp phân hạng độ ưu tiên các hạng mục trong Product Backlog theo giá trị bàn giao. |
| MVC | Model – View – Controller | Kiến trúc phân tách dữ liệu, giao diện hiển thị Thymeleaf và bộ điều khiển yêu cầu web. |
| NFR | Non-Functional Requirement | Yêu cầu phi chức năng quy định hiệu năng, bảo mật, toàn vẹn dữ liệu và khả năng vận hành. |
| ORM | Object-Relational Mapping | Kỹ thuật ánh xạ hai chiều giữa đối tượng hướng đối tượng và bảng dữ liệu quan hệ. |
| PBI | Product Backlog Item | Hạng mục công việc đã được sắp xếp ưu tiên trong danh sách tồn đọng sản phẩm. |
| PDF | Portable Document Format | Định dạng tệp tài liệu cố định dùng cho phiếu thu, phiếu xác nhận ủng hộ và báo cáo in ấn. |
| PostgreSQL | PostgreSQL Relational Database | Hệ quản trị cơ sở dữ liệu quan hệ nguồn mở triển khai chính thức ở phiên bản 17. |
| PR | Pull Request | Yêu cầu rà soát mã nguồn và tài liệu trước khi hợp nhất nhánh tính năng vào nhánh chính. |
| Public Mode | Chế độ công khai sảnh | Tùy chọn xuất báo cáo quỹ tự nguyện ẩn hoàn toàn CCCD, SĐT, mã phiếu và các dòng 0 VNĐ. |
| QA | Quality Assurance | Vai trò thiết kế bộ kiểm thử tự động, đo độ phủ mã nguồn và kiểm soát chất lượng sản phẩm. |
| RBAC | Role-Based Access Control | Cơ chế kiểm soát quyền truy cập hệ thống theo ba vai trò Quản trị viên, Kế toán và Thủ quỹ. |
| SĐT | Số điện thoại | Số liên hệ 10 chữ số của tài khoản BQT hoặc chủ hộ, được ẩn hoàn toàn ở chế độ công khai. |
| SemVer | Semantic Versioning | Quy ước đánh số phiên bản phần mềm theo cấu trúc ba thành phần chính, phụ và vá lỗi. |
| SP | Story Point | Đơn vị ước lượng tương đối độ phức tạp và khối lượng công việc của mỗi User Story. |
| SQL | Structured Query Language | Ngôn ngữ truy vấn có cấu trúc thao tác trên cơ sở dữ liệu quan hệ PostgreSQL. |
| SRS | Software Requirements Specification | Tài liệu đặc tả yêu cầu phần mềm tổng hợp chức năng, ràng buộc và yêu cầu phi chức năng. |
| TTFB | Time to First Byte | Thời gian phản hồi byte đầu tiên từ máy chủ, dùng đo hiệu năng trang web trong UAT. |
| UAT | User Acceptance Testing | Kiểm thử chấp nhận người dùng cuối trên trình duyệt thực tế kết nối PostgreSQL 17. |
| UC | Use Case | Ca sử dụng mô tả chuỗi tương tác giữa tác nhân và hệ thống để đạt một mục tiêu nghiệp vụ. |
| UI | User Interface | Giao diện người dùng web dựng phía máy chủ bằng Thymeleaf kết hợp CSS và JavaScript. |
| UML | Unified Modeling Language | Ngôn ngữ mô hình hóa thống nhất phiên bản 2.5 dùng vẽ biểu đồ ca sử dụng, lớp và tuần tự. |
| US | User Story | Câu chuyện người dùng mô tả yêu cầu ngắn gọn theo góc nhìn vai trò, hành động và giá trị. |
| UUID | Universally Unique Identifier | Chuỗi định danh duy nhất toàn cầu dùng đặt tên an toàn cho tệp giấy tờ cư dân tải lên. |
| WBS | Work Breakdown Structure | Cấu trúc phân rã công việc theo gói nhiệm vụ và ước lượng giờ cho từng thành viên. |
| XOR | Exclusive OR | Ràng buộc loại trừ tuyệt đối trên bảng biên lai bảo đảm chỉ thuộc phí bắt buộc hoặc quỹ tự nguyện. |
