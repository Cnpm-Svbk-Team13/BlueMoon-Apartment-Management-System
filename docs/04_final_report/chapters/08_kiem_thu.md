<!--
Người viết: Nguyễn Hợp Huy | Rà soát: Phạm Nam Khánh | Hạn: 24/12 18:00 (8.1–8.3 xong 23/12) | Đầu vào: C3, C4, C2, C6 | Đầu ra: Ch8
Nguồn tái sử dụng trong repo:
  - docs/sprints/sprint-1/kiem_thu_hoc_thuat_cfg_decision_table.md
  - docs/sprints/sprint-1/SPRINT_1_TEST_REPORT.md
  - docs/sprints/sprint-1/UAT_SCENARIOS_SPRINT_1.md
  - docs/sprints/sprint-1/UAT_REPORT_SPRINT_1.md
  - docs/sprints/sprint-2-3-4/UAT_SCENARIOS_SPRINT_2.md
  - docs/sprints/sprint-2-3-4/UAT_REPORT_SPRINT_2.md
  - docs/sprints/sprint-2-3-4/FINAL_TEST_REPORT.md (sắp có, #P38)
  - docs/sprints/sprint-2-3-4/FINAL_UAT_REPORT.md (sắp có, #P39)
  - src/test/
  - database/tests/
Hướng dẫn của template:
  - Dung lượng gợi ý: 7-9 trang. Kết quả mong đợi lấy từ đặc tả, không lấy từ cách phần mềm đang chạy. Ghi lại cả test case không đạt.
Trạng thái: Chưa bắt đầu
-->

# KIỂM THỬ {#sec:ch8}

<!-- Hướng dẫn mục: Dung lượng gợi ý: 7-9 trang. Kết quả mong đợi lấy từ đặc tả, không lấy từ cách phần mềm đang chạy. Ghi lại cả test case không đạt. -->

## Kế hoạch kiểm thử

<!-- Hướng dẫn mục: Tiêu chí kết thúc phải kiểm tra được bằng có hoặc không. Người viết test case không nên là người viết chức năng đó. -->

: Kế hoạch kiểm thử {#tbl:ch8-ke-hoach-kiem-thu}

| Nội dung | Mô tả |
|---|---|
|  |  |

## Dữ liệu kiểm thử

<!-- Hướng dẫn mục: Dữ liệu khôi phục được về trạng thái ban đầu, có trường hợp đặc biệt, không dùng thông tin người thật. -->

: Các bộ dữ liệu kiểm thử {#tbl:ch8-cac-bo-du-lieu-kiem-thu}

| Tên bộ dữ liệu | Nội dung | Dùng cho | Cách tạo và khôi phục | Vị trí |
|---|---|---|---|---|
|  |  |  |  |  |

## Thiết kế test case

### Kỹ thuật thiết kế

<!-- Hướng dẫn mục: Nêu kỹ thuật kèm phần áp dụng cụ thể, không chỉ liệt kê tên. -->

### Test case chi tiết

<!-- Hướng dẫn mục: Mỗi test case kiểm tra một điều, có dữ liệu cụ thể và dẫn về tiêu chí chấp nhận hoặc nhánh trong đặc tả. Khi dùng AI viết test, cung cấp đặc tả, không cung cấp mã nguồn. -->

: Test case của use case [mã] {#tbl:ch8-test-case-cua-use-case-ma}

| Mã, loại | Căn cứ | Điều kiện ban đầu | Các bước và dữ liệu | Kết quả mong đợi | Kết quả lần chạy cuối |
|---|---|---|---|---|---|
|  |  |  |  |  |  |

| Nhánh trong đặc tả | Test case |
|---|---|
|  |  |

### Kịch bản kiểm thử

<!-- Hướng dẫn mục: Mỗi luồng nghiệp vụ chính có ít nhất một kịch bản, nêu kết quả mong đợi ở từng bước quan trọng. -->

: Kịch bản kiểm thử liên chức năng {#tbl:ch8-kich-ban-kiem-thu-lien-chuc-nang}

| Mã | Mục đích | Use case liên quan | Các bước chính | Kết quả mong đợi | Kết quả |
|---|---|---|---|---|---|
|  |  |  |  |  |  |

## Kiểm thử phi chức năng

<!-- Hướng dẫn mục: Ghi số đo cụ thể và điều kiện đo. Nếu không đạt, nêu cách khắc phục và kết quả đo lại. Chưa đo thì ghi "Chưa đo". -->

: Kết quả kiểm thử phi chức năng {#tbl:ch8-ket-qua-kiem-thu-phi-chuc-nang}

| Mã | Mức cần đạt | Cách đo, điều kiện đo | Kết quả | Kết luận | Minh chứng |
|---|---|---|---|---|---|
|  |  |  |  |  |  |

## Kết quả kiểm thử

<!-- Hướng dẫn mục: Lấy từ lần chạy cuối trên phiên bản nộp, đếm theo test case. Đối chiếu với tiêu chí kết thúc ở Bảng 8.1. -->

: Tổng hợp kết quả kiểm thử {#tbl:ch8-tong-hop-ket-qua-kiem-thu}

| Loại kiểm thử | Cách chạy | Tổng số | Đạt | Không đạt | Bị chặn | Chưa chạy |
|---|---|---|---|---|---|---|
|  |  |  |  |  |  |  |

## Báo cáo lỗi

<!-- Hướng dẫn mục: Nêu đủ bước để tái hiện và nguyên nhân gốc. Nếu lỗi từ mã do AI sinh, giải thích vì sao bước rà soát không phát hiện ra. -->

: Danh sách lỗi {#tbl:ch8-danh-sach-loi}

| Mã | Mô tả, cách tái hiện | Phát hiện bởi | Mức nghiêm trọng | Nguyên nhân | Cách xử lý | Trạng thái |
|---|---|---|---|---|---|---|
|  |  |  |  |  |  |  |

## Kiểm thử hồi quy

<!-- Hướng dẫn mục: Gồm các chức năng cốt lõi và test case của mọi lỗi đã sửa. -->

: Danh mục kiểm thử hồi quy {#tbl:ch8-danh-muc-kiem-thu-hoi-quy}

| STT | Nội dung cần kiểm tra lại | Test case, kịch bản | Thời điểm chạy | Kết quả lần cuối, phiên bản |
|---|---|---|---|---|
|  |  |  |  |  |

## Đóng góp và sử dụng AI trong chương

<!-- Hướng dẫn mục: Tách việc thiết kế test case với việc viết mã kiểm thử tự động. -->

: Đóng góp và sử dụng AI trong Chương 8 {#tbl:ch8-dong-gop-va-su-dung-ai-trong-chuong-8}

| Sản phẩm | Người thực hiện | Người rà soát | Mức AI | Mã nhật ký | Minh chứng |
|---|---|---|---|---|---|
|  |  |  |  |  |  |
