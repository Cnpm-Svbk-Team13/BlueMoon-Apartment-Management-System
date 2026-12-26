<!--
Người viết: Nghiêm Đức Anh | Rà soát: Phạm Nam Khánh | Hạn: 24/12 18:00 | Đầu vào: C2, C8 | Đầu ra: Ch11.3
Nguồn tái sử dụng trong repo:
  - git log cá nhân
  - docs/04_final_report/chapters/06d_giao_dien_ducanh.md
  - docs/04_final_report/chapters/07a_cong_cu_ducanh.md
  - docs/04_final_report/chapters/07d_chuc_nang_kl_ducanh.md
  - docs/04_final_report/chapters/09b_hdsd_demo_ducanh.md
Hướng dẫn của template:
  - Từng thành viên tự viết phiếu của mình, không quá một trang.
  - Tách rõ phần tự làm và phần có AI hỗ trợ.
  - Minh chứng phải liên kết được với commit, tài liệu hoặc kiểm thử cụ thể.
-->

: Phiếu đóng góp cá nhân - Nghiêm Đức Anh {#tbl:ch11-phieu-ducanh}

| Nội dung | Thành viên tự điền |
|---|---|
| Họ tên, MSSV, vai trò | Nghiêm Đức Anh. MSSV 202400027. Thành viên phụ trách giao diện và tài liệu hướng dẫn. |
| Sản phẩm phụ trách chính | Thiết kế giao diện ở Chương 6.6, trình bày công cụ và quy ước ở Chương 7, mô tả chức năng ở Chương 7.2 và viết hướng dẫn sử dụng, kịch bản demo ở Chương 9.4–9.5. |
| Phần tự thực hiện | Xem xét và điều chỉnh mã giao diện do AI hỗ trợ tạo ra, thay đổi bố cục, màu sắc, cách hiển thị dữ liệu, biểu mẫu và các thành phần tương tác để phù hợp với từng chức năng. Điều chỉnh dữ liệu hiển thị theo vai trò người dùng, kiểm tra hoạt động trên trình duyệt và sửa các lỗi phát sinh. |
| Phần có AI hỗ trợ |  AI hỗ trợ xây dựng giao diện ban đầu cho các màn hình của dự án, sử dụng AI để tham khảo cách xử lý một số thành phần giao diện và tìm hướng khắc phục lỗi trong quá trình triển khai, dùng AI để tạo test |
| Cách kiểm chứng phần có AI | Đối chiếu nội dung với User Story và quy tắc nghiệp vụ. Kiểm tra lại route, template, service và schema liên quan. Sau đó chạy các test MockMvc hoặc unit test phù hợp, kiểm tra giao diện trên Chrome theo kịch bản UAT và chạy lint đối với tài liệu báo cáo. |
| Khó khăn đã giải quyết | Trong quá trình làm gặp một số vấn đề như hiển thị menu theo đúng quyền của từng vai trò, xử lý thời gian UTC sang `Asia/Ho_Chi_Minh`, hiển thị trang lỗi khi người dùng không đủ quyền và phân biệt khoản đóng góp tự nguyện với phí bắt buộc. |
| Đóng góp cho người khác | Xây dựng layout và các thành phần giao diện dùng chung để những phần khác có thể tái sử dụng. Phối hợp với Sơn và Hoà trong quá trình kết nối giao diện với service và controller, đồng thời bổ sung kịch bản UAT và ảnh demo cho các chức năng thu phí, quản lý quỹ và báo cáo. |
| Minh chứng | Các commit `45a5e63`, `149d7fe`, `a4eeffa`, `dbddd3e`, `d604e3e`, `f1dc0b3`, `610c750`, `471b18e`, `d1da004`, `f015018`, `3621b69`, `850140b`. Tài liệu gồm [06d_giao_dien_ducanh.md](./06d_giao_dien_ducanh.md), [07a_cong_cu_ducanh.md](./07a_cong_cu_ducanh.md), [07d_chuc_nang_kl_ducanh.md](./07d_chuc_nang_kl_ducanh.md), [09b_hdsd_demo_ducanh.md](./09b_hdsd_demo_ducanh.md) và kiểm thử `CashierPaymentViewTest`. |
| Điểm chưa làm tốt | Một số thông báo lỗi trên giao diện chưa được thống nhất hoàn toàn. Báo cáo UAT vẫn ghi nhận ba vấn đề Minor liên quan đến hiển thị giờ, phản hồi lỗi `409` và định dạng tiền trong PDF. |
| Phần sẵn sàng trình bày khi vấn đáp | Cách tổ chức layout, giải thích việc hiển thị menu theo vai trò và mô tả quy trình từ cấu hình khoản thu đến lập hóa đơn, thu tiền và tạo phiếu thu. Cách `@Version` giúp ngăn thanh toán trùng. |
