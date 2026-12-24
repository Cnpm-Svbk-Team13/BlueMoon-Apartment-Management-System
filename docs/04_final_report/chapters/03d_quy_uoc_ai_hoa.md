<!--
Người viết: Phạm Thái Hoà | Rà soát: Phạm Nam Khánh | Hạn: 23/12 17:00 | Đầu vào: C1 | Đầu ra: Ch3.6
Nguồn tái sử dụng trong repo:
  - AGENTS.md
  - docs/KE_HOACH_TRIEN_KHAI_SPRINT_2_3_4.md
Hướng dẫn của template:
  - Thống nhất trước sprint 1: dùng AI vào việc gì, việc gì do con người quyết định, ai kiểm tra, ghi lại ra sao. Không hợp nhất phần mà người thực hiện không giải thích được.
Trạng thái: Chờ rà soát
-->

## Quy ước sử dụng AI của nhóm

Nhóm sử dụng AI để hỗ trợ phân tích, tạo bản nháp và rà lỗi. Thành viên phụ trách chịu trách nhiệm về quyết định chuyên môn, cách kiểm chứng và nội dung đưa vào sản phẩm. Khi trao đổi với công cụ AI, thành viên dùng dữ liệu giả lập thay cho hồ sơ cư dân và loại bỏ thông tin kết nối, mật khẩu và khóa truy cập.

: Quy ước sử dụng AI theo loại công việc {#tbl:ch3-quy-uoc-su-dung-ai-theo-loai-cong-viec}

| Loại công việc | Được dùng AI để | Không giao cho AI | Cách rà soát bắt buộc |
|---|---|---|---|
| Yêu cầu và thiết kế | Tóm tắt yêu cầu, phát hiện điểm thiếu, gợi ý phương án. | Chốt phạm vi, kiến trúc hoặc quy tắc nghiệp vụ. | Thành viên phụ trách đối chiếu đề xuất với đặc tả và tiêu chí chấp nhận đã thống nhất. |
| Lập trình và rà soát | Gợi ý hoặc tạo khung mã, chỉ ra điểm cần kiểm tra. | Quyết định cách xử lý nghiệp vụ hoặc phê duyệt Pull Request. | Tác giả giải thích phần mã sử dụng và chạy kiểm tra liên quan. Người được phân công rà soát thay đổi theo quy ước của nhóm. |
| Kiểm thử | Gợi ý ca biên, kịch bản và dữ liệu giả lập. | Xác định kết quả mong đợi hoặc kết luận ca kiểm thử đạt. | Người kiểm thử lấy kết quả mong đợi từ tiêu chí chấp nhận, chạy ca kiểm thử và ghi kết quả thực tế. |
| Tài liệu | Lập dàn ý, gợi ý cách diễn đạt, rà lỗi trình bày. | Xác nhận số liệu, minh chứng hoặc trạng thái hoàn thành. | Người viết đối chiếu nội dung với lịch sử Git, báo cáo kiểm thử hoặc biên bản nghiệm thu tương ứng. |

Nhóm chỉ hợp nhất phần có AI hỗ trợ khi giải thích được nội dung và đã kiểm chứng kết quả.
