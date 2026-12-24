<!--
Người viết: Phạm Nam Khánh | Rà soát: Phạm Thái Hoà | Hạn: 24/12 18:00 | Đầu vào: Ch3.1–3.6 | Đầu ra: Ch3.7
Nguồn tái sử dụng trong repo:
  - docs/01_requirements_and_planning/09_ke_hoach_du_an_chi_tiet.md
  - docs/01_requirements_and_planning/10_ke_hoach_quan_ly_rui_ro_toan_dien.md
  - docs/KE_HOACH_TRIEN_KHAI_SPRINT_2_3_4.md
Hướng dẫn của template:
  - Minh chứng của kế hoạch nên là ảnh chụp bảng công việc tại ngày bắt đầu sprint.
Trạng thái: Chờ rà soát
-->

## Đóng góp và sử dụng AI trong chương

Bảng \ref{tbl:ch3-dong-gop-va-su-dung-ai-trong-chuong-3} tổng hợp phân công xây dựng kế hoạch dự án, tổ chức kho mã nguồn, quản lý rủi ro và quy ước sử dụng AI trong Chương 3.

: Đóng góp và sử dụng AI trong Chương 3 {#tbl:ch3-dong-gop-va-su-dung-ai-trong-chuong-3}

| Sản phẩm | Người thực hiện | Người rà soát | Mức AI | Mã nhật ký | Minh chứng |
|---|---|---|---|---|---|
| Phân công tổ chức nhóm, cấu trúc WBS, kế hoạch bốn Sprint và danh mục quản lý rủi ro (`RSK-01` đến `RSK-14`) | Phạm Nam Khánh | Phạm Thái Hoà, Nguyễn Xuân Sơn | 1 | Ghi nhận mức hỗ trợ nhỏ (Bảng A.2) | Kế hoạch dự án chi tiết, kế hoạch quản lý rủi ro và bảng GitHub Projects |
| Điều chỉnh backlog gói vá lỗi UAT `#P42` đến `#P44` và lập chiến lược phát hành SemVer (`v0.1.0` đến `v1.0.0`) | Phạm Nam Khánh | Nguyễn Xuân Sơn | 2 | `AI-023`, `AI-025` | PR `#152`, commit `6cf6cfa` và các tag `v0.1.0`, `v0.2.0`, `v0.3.0`, `v1.0.0` |
| Quy ước tổ chức kho mã nguồn, quy trình nhánh, Pull Request và quy ước sử dụng AI của nhóm (mục 3.4 và 3.6) | Phạm Thái Hoà | Phạm Nam Khánh | 2 | Đối chiếu Phụ lục A (Phạm Thái Hoà) | Quy ước dự án, hướng dẫn quy trình làm việc và sơ đồ cấu trúc kho mã nguồn |

Các mốc kế hoạch cốt lõi gồm phạm vi bốn Sprint, nguyên tắc rà soát chéo không tự duyệt và ranh giới không giao cho AI đều do năm thành viên trực tiếp thảo luận và thống nhất trước khi bước vào cài đặt. Phần hỗ trợ của AI trong khâu điều phối chỉ tập trung vào rà soát đối chiếu danh sách lỗi UAT với backlog để tách nhánh tránh xung đột và so sánh phương án gắn nhãn phiên bản tuyến tính.
