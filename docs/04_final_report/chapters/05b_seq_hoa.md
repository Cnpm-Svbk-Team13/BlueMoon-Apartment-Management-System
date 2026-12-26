<!--
Người viết: Phạm Thái Hoà | Rà soát: Nguyễn Xuân Sơn | Hạn: 23/12 17:00 | Đầu vào: C3, Ch4.3b | Đầu ra: Ch5.2b (Sequence phân hệ Hoà)
Nguồn tái sử dụng trong repo:
  - docs/01_requirements_and_planning/05_chi_tiet_us_va_acceptance_criteria.md
  - docs/02_design_and_architecture/erd.md
  - docs/02_design_and_architecture/workflows.md
  - docs/02_design_and_architecture/SRS.md
Hướng dẫn của template:
  - Thể hiện luồng chính và ít nhất một nhánh thay thế. Lớp biên không làm việc trực tiếp với lớp thực thể. Đối chiếu từng bước với Bảng 4.3.
Trạng thái: Chờ rà soát
-->

### Biểu đồ trình tự của phân hệ tài khoản, biểu phí và quỹ

Các biểu đồ mô tả tương tác ở mức phân tích theo đặc tả yêu cầu. Lớp biên nhận thao tác của người dùng và chuyển yêu cầu cho lớp điều khiển. Lớp điều khiển kiểm tra quyền, áp dụng quy tắc nghiệp vụ và làm việc với các thực thể liên quan.

Hình \ref{fig:ch5-seq-quan-ly-tai-khoan} mô tả cách quyền quản trị và tính duy nhất của tên đăng nhập được kiểm tra khi cập nhật tài khoản, theo US-SEC-01.

![Quản lý tài khoản](../figures/ch05/seq_quan_ly_tai_khoan.png){#fig:ch5-seq-quan-ly-tai-khoan width=90%}

Hình \ref{fig:ch5-seq-xuat-bao-cao-cu-dan} mô tả bước kiểm tra quyền và bộ lọc trước khi xuất báo cáo cư dân theo US-004. Tệp Excel và PDF dùng chung danh sách đã lọc và có cách trình bày riêng theo đặc tả.

![Xuất báo cáo cư dân](../figures/ch05/seq_xuat_bao_cao_cu_dan.png){#fig:ch5-seq-xuat-bao-cao-cu-dan width=90%}

Hình \ref{fig:ch5-seq-cau-hinh-bieu-phi} trình bày cách kiểm tra đơn giá theo từng loại phí và ghi vết thay đổi theo US-005.

![Cấu hình biểu phí bắt buộc](../figures/ch05/seq_cau_hinh_bieu_phi.png){#fig:ch5-seq-cau-hinh-bieu-phi width=90%}

Hình \ref{fig:ch5-seq-lap-hoa-don-thang} mô tả cách xét từng căn, tính tiền theo diện tích thông thủy và lập hóa đơn ban đầu ở trạng thái Chưa thanh toán theo US-006.

![Lập hóa đơn phí bắt buộc theo tháng](../figures/ch05/seq_lap_hoa_don_thang.png){#fig:ch5-seq-lap-hoa-don-thang width=85%}

Hình \ref{fig:ch5-seq-quan-ly-dot-van-dong} mô tả việc tạo, sửa và đóng đợt vận động theo US-008. Trạng thái của đợt xác định đợt đó có thể được chọn khi ghi nhận đóng góp tại quầy hay không.

![Quản lý đợt vận động tự nguyện](../figures/ch05/seq_quan_ly_dot_van_dong.png){#fig:ch5-seq-quan-ly-dot-van-dong width=90%}

Hình \ref{fig:ch5-seq-ghi-nhan-dong-gop} mô tả cách xác nhận đợt đang mở, chấp nhận mức đóng từ 0 VNĐ và xuất phiếu xác nhận riêng theo US-009. Khoản đóng góp giữ nguyên công nợ phí bắt buộc của căn hộ.

![Ghi nhận đóng góp và xuất phiếu xác nhận](../figures/ch05/seq_ghi_nhan_dong_gop.png){#fig:ch5-seq-ghi-nhan-dong-gop width=90%}
