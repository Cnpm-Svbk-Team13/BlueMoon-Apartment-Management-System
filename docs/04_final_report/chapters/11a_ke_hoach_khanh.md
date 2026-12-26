<!--
Người viết: Phạm Nam Khánh | Rà soát: Nguyễn Xuân Sơn | Hạn: 24/12 18:00 | Đầu vào: C2, C6 | Đầu ra: Ch11.1
Nguồn tái sử dụng trong repo:
  - docs/sprints/sprint-1/github_issues_backlog.md
  - docs/sprints/sprint-2-3-4/github_issues_backlog.md
  - docs/sprints/sprint-2-3-4/FINAL_TEST_REPORT.md
  - docs/sprints/sprint-2-3-4/FINAL_UAT_REPORT.md
  - docs/sprints/sprint-2-3-4/RETROSPECTIVE_FINAL.md
  - git log, tag v0.1.0, v0.2.0, v0.3.0, v1.0.0
Hướng dẫn của template:
  - Dung lượng gợi ý: 4-6 trang, chưa tính các phiếu cá nhân. Xét kết quả tại phiên bản nộp.
Trạng thái: Chờ rà soát
-->

# TỔNG KẾT DỰ ÁN VÀ ĐÓNG GÓP CỦA THÀNH VIÊN {#sec:ch11}

Chương này đánh giá kết quả triển khai thực tế của phiên bản chính thức `v1.0.0` so với kế hoạch ban đầu ở Chương 3, kiểm chứng mức độ hoàn thành cùng ma trận truy vết đầu cuối, tổng hợp đóng góp cá nhân của năm thành viên và đúc kết bài học kinh nghiệm cho giai đoạn tiếp theo.

## Kết quả so với kế hoạch

Mốc kế hoạch của bốn Sprint được giữ nguyên như đã trình bày tại Bảng \ref{tbl:ch3-ke-hoach-cac-sprint} để đối chiếu khách quan với thời điểm bàn giao và kết quả kiểm chứng thực tế trên nhánh chính tới phiên bản phát hành `v1.0.0` ngày 24/12/2026. Toàn bộ chênh lệch về thời gian, nguyên nhân phát sinh và biện pháp điều chỉnh của nhóm được tổng hợp trong Bảng \ref{tbl:ch11-ke-hoach-va-thuc-te-theo-sprint}.

: Kế hoạch và thực tế theo sprint {#tbl:ch11-ke-hoach-va-thuc-te-theo-sprint}

| Sprint | Kế hoạch | Thực tế | Chênh lệch | Nguyên nhân và điều chỉnh |
|---|---|---|---|---|
| Sprint 1 | 31/10/2026 – 06/11/2026 (khóa sổ 10/12/2026); `PBI-001` đến `PBI-003` (`US-SEC-01`, `US-SEC-02`, `US-001`), 138 giờ, 36 SP, bản dựng `v0.1.0`. | Hoàn thành mã nguồn lõi 7 bảng, kiểm thử 174/174 đạt (JaCoCo 88.99%), UAT 21/22 đạt ngày 14/12/2026, phát hành `v0.1.0` ngày 17/12/2026, ghi nhận 6 lỗi UX và Việt hóa (`BUG-01` đến `BUG-06`). | Trễ 4 ngày ở mốc khóa sổ UAT và phát sinh 6 lỗi không chặn nghiệp vụ chính. | Cần bổ sung quyết định đồng bộ 7 bảng ngày 04/11/2026 về hồ sơ người dùng chung và loại mặt bằng độc lập tầng. Nhóm điều chỉnh bằng cách tách 3 gói vá lỗi riêng (`#P42` đến `#P44`) theo từng tầng mã nguồn để không chặn tiến độ Chặng 1. |
| Sprint 2 (Chặng 1) | 11/12/2026 – 14/12/2026 (sau mở rộng DB 08/12 – 11/12); `PBI-004` đến `PBI-006` (`US-002` đến `US-004`), 35 giờ cùng 31 giờ Chặng 0, bản dựng `v0.2.0`. | Mở rộng đủ 14 bảng và migration `002`, hoàn thành `US-002` đến `US-004` cùng gói vá `#P44`, UAT 14/16 đạt (11/11 ca trọng yếu đạt) ngày 17/12/2026, phát hành `v0.2.0`, ghi nhận 4 lỗi Minor (`BUG-S2-01` đến `BUG-S2-04`). | Trễ 3 ngày so với mốc 14/12/2026 và phát sinh 4 lỗi Minor. | Quá trình đồng bộ kiểm tra chữ ký nhị phân tệp đính kèm 5 MB và xác minh font tiếng Việt trong Excel, PDF tốn nhiều thời gian hơn dự kiến. Nhóm gối đầu ngay Backend Chặng 2 và gom 4 lỗi Minor vào hai gói `#P45a`, `#P45b`. |
| Sprint 3 (Chặng 2) | 14/12/2026 – 18/12/2026; `PBI-007` đến `PBI-009` (`US-005` đến `US-007`), 42 giờ, bản dựng `v0.3.0`. | Hoàn thành biểu phí, bảng kê tự động, quầy thu ngân khóa lạc quan `@Version`, phiếu thu PDF cùng toàn bộ gói vá Sprint 1 và 2 (`#P42` đến `#P45b`) và điều hướng Thủ quỹ (`#P46a`, `#P46b`); UAT 16/16 đạt, JaCoCo 90.56%, phát hành `v0.3.0` ngày 22/12/2026, ghi nhận 3 lỗi Minor (`BUG-S3-01` đến `BUG-S3-03`). | Trễ 4 ngày so với mốc 18/12/2026 và phát sinh 3 lỗi Minor. | Nhóm chủ động hoàn tất dứt điểm toàn bộ lỗi tồn đọng từ hai chặng trước và bổ sung điều hướng riêng cho vai trò Thủ quỹ trước khi cắt `v0.3.0`. Đồng thời Backend và giao diện Chặng 3 được triển khai gối đầu song song để giữ hạn cuối 24/12/2026. |
| Sprint 4 (Chặng 3) | 17/12/2026 – 24/12/2026; `PBI-010` đến `PBI-013` (`US-008` đến `US-011`), 50 giờ kèm 2 ngày đệm UAT và nghiệm thu, phát hành `v1.0.0`. | Hoàn thành quỹ tự nguyện, chế độ công khai sảnh, báo cáo nợ phí và đóng 3 lỗi Minor cuối (`#P47a`, `#P47b`); QA đạt 539/539 ca kiểm thử (JaCoCo 93.10%), Final UAT 18/18 đạt với 0 lỗi ngày 23/12/2026, nghiệm thu nội bộ và phát hành chính thức `v1.0.0` ngày 24/12/2026. | Đạt đúng hạn cuối 24/12/2026, vượt ngưỡng độ phủ 8.10% và đóng sạch 13/13 lỗi UAT. | Chiến lược mở rộng cơ sở dữ liệu một lần ở Chặng 0, gối đầu Backend theo chặng và duy trì cổng kiểm thử tự động liên tục giúp bù toàn bộ độ trễ cục bộ ở các chặng trước mà không cắt giảm phạm vi `v1.0.0`. |

Tại mốc đóng băng phát hành chính thức `v1.0.0` ngày 24/12/2026, các chỉ số tổng hợp về phạm vi, chất lượng và bàn giao của dự án được tóm lược tại Bảng \ref{tbl:ch11-tong-hop-chi-so-phien-ban-nop}.

: Chỉ số tổng hợp tại phiên bản nộp v1.0.0 {#tbl:ch11-tong-hop-chi-so-phien-ban-nop}

| Hạng mục đánh giá | Mục tiêu kế hoạch `v1.0` | Kết quả thực tế tại `v1.0.0` | Đánh giá |
|---|---|---|---|
| Phạm vi User Story | 13/13 User Story (`US-SEC-01`, `US-SEC-02`, `US-001` đến `US-011`) | Hoàn tất 13/13 User Story (100% phạm vi `v1.0`) | Đạt |
| Cơ sở dữ liệu PostgreSQL 17 | 14 bảng chuẩn hóa, vai trò ít quyền, ràng buộc pháp lý | Đủ 14 bảng, kịch bản cài mới và nâng cấp `002` khớp 100%, 0 vi phạm XOR | Đạt |
| Kiểm thử tự động và độ phủ | 0 lỗi, độ phủ JaCoCo Service và Controller tối thiểu 85% | 539/539 ca kiểm thử đạt (8/8 PostgreSQL thật, 14/14 tích hợp); JaCoCo đạt 93.10% (2,579/2,770 dòng) | Vượt mục tiêu |
| Kiểm thử chấp nhận UAT | 0 lỗi Blocker hoặc Critical trên trình duyệt nối PostgreSQL 17 | Final UAT 18/18 kịch bản đạt (100%), 0 lỗi mọi mức độ; đóng 13/13 lỗi UAT tích lũy | Đạt |
| Đóng gói phát hành SemVer | Bốn mốc từ `v0.1.0` đến `v1.0.0` kèm gói thực thi `.jar` | Đã phát hành đủ bốn tag `v0.1.0`, `v0.2.0`, `v0.3.0`, `v1.0.0` kèm tệp đóng gói 78 MB | Đạt |
