<!--
Người viết: Nguyễn Hợp Huy | Rà soát: Phạm Nam Khánh | Hạn: 24/12 18:00 | Đầu vào: C8 (5 file pl_a_01..05) | Đầu ra: PL A tổng hợp & Bảng A.2
Nguồn tái sử dụng trong repo:
  - docs/04_final_report/appendices/pl_a_01_son.md
  - docs/04_final_report/appendices/pl_a_02_khanh.md
  - docs/04_final_report/appendices/pl_a_03_hoa.md
  - docs/04_final_report/appendices/pl_a_04_ducanh.md
  - docs/04_final_report/appendices/pl_a_05_huy.md
Ghi chú đồng bộ C8:
  - Đã tổng hợp đầy đủ 16 nhóm sử dụng AI nhỏ (17 lượt) và 49 lượt sử dụng AI chính từ đủ 5/5 thành viên gồm Nghiêm Đức Anh, Phạm Nam Khánh, Nguyễn Xuân Sơn, Phạm Thái Hoà và Nguyễn Hợp Huy.
Hướng dẫn của template:
  - Ghi ngay trong ngày. Bảng A.1 cho các lần có ảnh hưởng tới sản phẩm nộp; Bảng A.2 gộp các lần dùng nhỏ. Cột quan trọng nhất là giữ, sửa, bỏ và lý do.
Trạng thái: Chờ rà soát
-->

# Nhật ký sử dụng AI {#sec:pl-a}

Phụ lục này lưu trữ nhật ký sử dụng công cụ AI có dấu vết kiểm chứng trong quá trình phát triển mã nguồn, viết kiểm thử tự động, soạn kịch bản và tổng hợp báo cáo kiểm thử chấp nhận người dùng (UAT), quản lý phát hành và đồng bộ tài liệu kỹ thuật của BlueMoon BFMS. Nhật ký ghi nhận đầy đủ dữ liệu từ 5 thành viên gồm Nghiêm Đức Anh với dải `AI-001`–`AI-011`, Phạm Nam Khánh với dải `AI-021`–`AI-028`, Nguyễn Xuân Sơn với dải `AI-041`–`AI-050`, Phạm Thái Hoà với dải `AI-061`–`AI-072` và Nguyễn Hợp Huy với dải `AI-081`–`AI-088`. Tổng cộng có 49 lượt sử dụng có ảnh hưởng đến sản phẩm trình bày ở các bảng chi tiết bên dưới và 16 nhóm sử dụng nhỏ gộp theo Sprint tại Bảng \ref{tbl:pl-a-su-dung-nho}.

: Các lần sử dụng nhỏ, gộp theo sprint {#tbl:pl-a-su-dung-nho}

| Sprint | Thành viên | Loại sử dụng | Công cụ | Nhận xét |
|---|---|---|---|---|
| Sprint 1 | Nguyễn Hợp Huy | Tra cứu xử lý xung đột nhánh Git (`cherry-pick`) | Antigravity Gemini | Ngày 21/11/2026, tra cứu cách tạo nhánh dự phòng và đưa commit `4394ce9` sang nền `main` mới khi xử lý xung đột PR `#15`; đã tạo nhánh sao lưu, đưa sạch sang `6e58f6d` và chạy lại Maven xác nhận đạt. |
| Sprint 1 | Nghiêm Đức Anh | Giải thích lỗi Pull Request | ChatGPT | Ngày 25/11/2026, tra cứu nguyên nhân lỗi phát sinh trong PR `#81` về biểu mẫu chủ hộ; thành viên đối chiếu mã nguồn và xóa các phần gây lỗi. |
| Sprint 2 | Phạm Nam Khánh | Rà soát tiến độ và danh sách phần việc | Antigravity (Gemini) | Ngày 09/12/2026, rà soát hạn chót các chặng và danh sách 45 phần việc trong backlog Sprint 2 đến Sprint 4; đối chiếu thống nhất với Trưởng nhóm trước khi cập nhật commit `07330c7`. |
| Sprint 2 | Nghiêm Đức Anh | Kiểm tra bổ sung thao tác giao diện | ChatGPT | Ngày 12/12/2026, kiểm tra việc bổ sung nút Thao tác trong PR `#129` của màn hình nhân khẩu; đối chiếu với kiểm thử tự chạy đạt nên giữ lại thay đổi. |
| Sprint 3 | Phạm Thái Hoà | Giải thích trường phiên bản biểu phí | Codex | Ngày 13/12/2026, làm rõ vai trò của trường `revision` trong việc phát hiện biểu phí đã thay đổi trước khi gửi biểu mẫu cập nhật. |
| Sprint 3 | Phạm Thái Hoà | Giải thích luồng thanh toán và tải phiếu thu | Codex | Ngày 15/12/2026, xác định thao tác ghi dữ liệu thanh toán và phạm vi xử lý của yêu cầu `POST` trong issue `#108`. |
| Sprint 3 | Phạm Thái Hoà | Rà soát luồng truy cập theo vai trò (2 lượt) | GitHub Copilot, `gpt-6-luna` | Hai lượt ngày 15/12/2026 xác định Thủ quỹ và Cư dân lúc đó dùng chung trang chính, còn Thủ quỹ có đường dẫn nghiệp vụ riêng; nhận xét dựa trên đọc mã nguồn, chưa chạy kiểm thử. |
| Sprint 3 | Nguyễn Hợp Huy | Rà soát góp ý đánh giá PR `#P27` | Antigravity Gemini | Ngày 17/12/2026, rà soát góp ý kiểm tra sớm `actorId` và biên độ dài trường trong `FeeTypeServiceTest`; tự bổ sung các ca kiểm chứng trước khi đẩy commit `ae4150f`. |
| Sprint 3 | Phạm Nam Khánh | Chẩn đoán lỗi tải công cụ trên CI | Antigravity (Gemini) | Ngày 18/12/2026, kiểm tra nguyên nhân lỗi `HTTP 429` khi tải Maven Wrapper trên GitHub Actions; xác định do giới hạn tần suất Maven Central nên chọn chạy lại tác vụ thay vì sửa cấu hình build. |
| Sprint 3 | Phạm Nam Khánh | Rà soát chéo nhánh sửa lỗi Việt hóa `#P43` | Antigravity (Gemini) | Ngày 20/12/2026, rà soát chất lượng nhánh sửa lỗi Việt hóa phân hệ căn hộ và chủ hộ; chỉ giữ các nhận xét có bằng chứng từ thay đổi thực tế để ghi chú điều phối. |
| Sprint 3 | Phạm Nam Khánh | Kiểm tra nhanh PR `#181` và PR `#182` | Antigravity (Gemini) | Ngày 22/12/2026, đối chiếu nhanh hai bản vá điều hướng Thủ quỹ và thanh bên với tiêu chí chấp nhận trước khi triển khai UAT Chặng 2. |
| Sprint 4 | Phạm Thái Hoà | Rà soát truy vấn quản lý đóng góp | Codex | Ngày 21/12/2026, rà soát các truy vấn trong `FundContributionRepository` và khoanh vùng những điểm cần kiểm tra tiếp. |
| Sprint 4 | Nghiêm Đức Anh | Cập nhật kiểm thử múi giờ giao diện quầy thu | ChatGPT | Ngày 22/12/2026, hỗ trợ sửa `CashierPaymentViewTest.java` để kiểm chứng thời gian theo múi giờ `Asia/Ho_Chi_Minh` trong PR `#187`; chạy kiểm thử đạt nên giữ lại. |
| Sprint 4 | Nguyễn Hợp Huy | Kiểm tra sai khác assertion khi hợp nhất `main` | Antigravity Gemini | Ngày 23/12/2026, kiểm tra nguyên nhân sai khác kiểm chứng khi hợp nhất `origin/main` vào nhánh `feature/QA-S4-02` của PR `#P38`; điều chỉnh kiểm chứng tại commit `a8264a2` và chạy lại đủ 539 ca đạt. |
| Sprint 4 | Nguyễn Xuân Sơn | Chẩn đoán lỗi `Get-FileHash` trên hook `post-merge` khi kéo nhánh từ PowerShell 7 | Antigravity (Gemini) | Ngày 24/12/2026, xác định nguyên nhân biến `PSModulePath` của PowerShell 7 che khuất mô-đun của Windows PowerShell 5.1; chuyển sang dùng lớp `SHA256` của .NET trong `sync_tex.ps1` và chạy thử kéo nhánh thành công. |
| Sprint 4 | Nguyễn Xuân Sơn | Tối ưu dàn trang bảng rộng và cấu hình đầu trang, chân trang LaTeX | Antigravity (Gemini) | Ngày 24–25/12/2026, tinh chỉnh bộ lọc `table-layout.lua`, gói `fancyhdr` và căn ghim hình cục bộ để giảm số trang dư và khớp mẫu báo cáo học phần; biên dịch kiểm chứng XeLaTeX đạt 0 lỗi tham chiếu. |
