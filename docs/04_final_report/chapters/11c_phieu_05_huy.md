<!--
Người viết: Nguyễn Hợp Huy | Rà soát: Phạm Nam Khánh | Hạn: 24/12 18:00 | Đầu vào: C2, C8 | Đầu ra: Ch11.3 (Nguyễn Hợp Huy)
Nguồn tái sử dụng trong repo:
  - git log cá nhân
  - src/test/
  - docs/04_final_report/appendices/pl_a_05_huy.md
Hướng dẫn của template:
  - Từng thành viên tự viết phiếu của mình, không quá một trang. Tách rõ phần tự làm và phần có AI hỗ trợ. Sao chép bảng cho mỗi thành viên.
Trạng thái: Chờ rà soát
-->

: Phiếu đóng góp cá nhân - Nguyễn Hợp Huy {#tbl:ch11-phieu-huy}

| Nội dung | Thành viên tự điền |
|---|---|
| Họ tên, MSSV, vai trò | Nguyễn Hợp Huy. MSSV 202416233. Thành viên phụ trách Kiểm thử và Đảm bảo chất lượng (QA). |
| Sản phẩm phụ trách chính | Hạ tầng kiểm thử H2 và Testcontainers (`QA-01`), bộ 44 lớp kiểm thử tự động Unit, MockMvc, H2 và PostgreSQL thật xuyên suốt 4 Sprint gồm `QA-02` đến `QA-05`, `#P06`, `#P07`, `#P17`, `#P27`, `#P28`, `#P37`, `#P38` và cổng chất lượng JaCoCo. |
| Phần tự thực hiện | Tự phân tích đồ thị luồng điều khiển (CFG) của `AuthService.authenticate` tính lại $V(G)=9$ và mức ngắn mạch bằng 11, chốt bảng quyết định 5 quy tắc cho căn hộ, xác định các mốc biên pháp lý theo Thông tư 02/2016/TT-BXD, Luật Cư trú 2020, Nghị định 93/2021/NĐ-CP và Nghị định 13/2023/NĐ-CP. Tự cấu hình môi trường PostgreSQL cô lập `BLUEMOON_PG_TEST_URL`, rà soát và sửa các lỗi assertion cùng lỗi khóa ngoại fixture sau khi hợp nhất mã nguồn, trực tiếp chạy toàn bộ cổng chất lượng Maven và JaCoCo. |
| Phần có AI hỗ trợ | Sử dụng Claude và ChatGPT cho hạ tầng kiểm thử H2 cùng Testcontainers (`AI-081`, mức 2); sử dụng Antigravity Gemini cho mã kiểm thử CFG và bảng quyết định (`AI-082`, mức 2), bộ mã kiểm thử Unit, MockMvc và PostgreSQL thật (`AI-083` đến `AI-088`, mức 3) cùng 3 lần tra cứu xử lý PR tại Phụ lục \ref{sec:pl-a}. |
| Cách kiểm chứng phần có AI | Đối chiếu mã kiểm thử do AI sinh với User Story, quy tắc nghiệp vụ và mã nguồn thật; bác bỏ các biên sai như $V(G)=7$ hay diện tích `-50`; chạy thực thi độc lập qua `clean verify -Psprint1-quality` và `-Ppostgres-it` đạt 539/539 Surefire (gồm 8/8 PostgreSQL thật), 10/10 `FixtureSmokeIT` và đối soát `jacoco.csv` đạt 93.10% độ bao phủ dòng. |
| Khó khăn đã giải quyết | Xử lý khác biệt giữa H2 và PostgreSQL thật bằng bí danh `PG_ADVISORY_XACT_LOCK` trên H2 kết hợp bộ kiểm thử riêng trên PostgreSQL thật cho khóa lạc quan `@Version`, quyền `bluemoon_app` và tham số lọc `null`; sửa lỗi khởi tạo biên lai quỹ vi phạm khóa ngoại trong `CashierControllerTest` sau `#P30`; đồng bộ nhanh các assertion bị lệch sau khi hợp nhất `main` ở Sprint 4. |
| Đóng góp cho người khác | Đảm bảo kiểm thử độc lập cho mã nguồn của Nguyễn Xuân Sơn, Phạm Thái Hoà và Nghiêm Đức Anh, phát hiện sớm các lỗi rò rỉ dữ liệu cá nhân, tiêm công thức Excel, khóa ngoại và đồng bộ phiên bản; phối hợp rà soát chéo dữ liệu kiểm thử với Phạm Nam Khánh. |
| Minh chứng | Các commit trên `src/test/`: `4394ce9`, `6e58f6d`, `f372d4f`, `b774a3e`, `c8e49e2`, `d2143ab`, `50f7764`, `ae4150f`, `39e0e6a`, `56c732b`, `0684d6e`, `efa8756`, `a8264a2`; kết quả 539/539 Surefire, 10/10 `FixtureSmokeIT` và JaCoCo 93.10%. |
| Điểm chưa làm tốt | Độ bao phủ dòng của `FeeTypeController` còn ở mức thấp (8.89%) do dồn kiểm thử sâu xuống `FeeTypeService` (98.15% dòng, 100% nhánh); các ca MockMvc ban đầu chưa kiểm tra kỹ cấu trúc HTML trùng thẻ `_csrf` và hiển thị múi giờ GMT+7 nên một số lỗi giao diện chỉ lộ ra ở giai đoạn UAT trên trình duyệt. |
| Phần sẵn sàng trình bày khi vấn đáp | Trình bày cách xây dựng đồ thị CFG $V(G)=9$ và chứng minh 100% bao phủ nhánh `AuthService.authenticate` bằng `Clock.fixed`, kỹ thuật kiểm thử đua đa luồng `@Version` bằng `CyclicBarrier` trên PostgreSQL thật, cách chứng minh 4 bất biến pháp lý tự động và quy trình kiểm soát chất lượng JaCoCo đạt 93.10%. |
