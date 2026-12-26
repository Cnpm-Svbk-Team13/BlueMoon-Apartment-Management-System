<!--
Người viết: Phạm Thái Hoà | Rà soát: Phạm Nam Khánh | Hạn: 23/12 17:00 | Đầu vào: C1 | Đầu ra: Ch3.4
Nguồn tái sử dụng trong repo:
  - docs/PROJECT_CONVENTIONS.md
  - docs/sprints/sprint-1/WORKFLOW_GUIDE.md
  - AGENTS.md
Hướng dẫn của template:
  - Ví dụ trong bảng lấy từ nhánh, commit, PR có thật. Mỗi thành viên commit bằng tài khoản của mình. Không đưa mật khẩu, khóa truy cập lên repository.
Trạng thái: Chờ rà soát
-->

## Tổ chức repository

Nhóm quản lý mã nguồn, lược đồ cơ sở dữ liệu, tài liệu và cấu hình tích hợp liên tục trong một Git repository. Cấu trúc thư mục tách riêng từng loại sản phẩm để thành viên có thể xác định phạm vi thay đổi và người rà soát. Mã nguồn ứng dụng tiếp tục được phân tầng theo kiến trúc Controller → Service → Repository → Entity; tài liệu yêu cầu, thiết kế, vận hành và hồ sơ Sprint được quản lý độc lập với mã nguồn thực thi.

![Cấu trúc repository BlueMoon BFMS](../figures/ch03/cau_truc_repository.png){#fig:ch3-cau-truc-repository width=75%}

Hình \ref{fig:ch3-cau-truc-repository} trình bày các thành phần chính cần thiết để phát triển, kiểm thử và bàn giao hệ thống. Các thư mục sinh trong quá trình build, thiết lập IDE và cấu hình bí mật cục bộ không được đưa vào sơ đồ.

: Quy ước làm việc trên repository {#tbl:ch3-quy-uoc-lam-viec-tren-repository}

| Nội dung | Quy ước của nhóm | Ví dụ từ repository của nhóm |
|---|---|---|
| Bảo vệ nhánh chính | `main` chỉ nhận thay đổi đã qua Pull Request; thành viên phát triển trên nhánh công việc và không đẩy mã chưa rà soát trực tiếp vào nhánh chính. Đây là quy ước của nhóm; cấu hình branch protection trên GitHub phải được thiết lập riêng. | PR #187 và PR #188 được hợp nhất vào `main` |
| Quản lý Issue | Mỗi Issue có một người chịu trách nhiệm chính, truy vết yêu cầu hoặc nhiệm vụ, phạm vi tầng, phụ thuộc, ước lượng và danh sách tiêu chí chấp nhận. Issue thiếu bằng chứng kiểm tra vẫn để mở. | `SEC-04`, `#P38`, `#P41b` |
| Nhánh công việc | Tên nhánh phản ánh loại thay đổi và liên hệ với Issue hoặc nhiệm vụ; không gom nhiều mục tiêu độc lập vào cùng một nhánh. | `feature/QA-S4-01`, `fix/bug-qa-04`, `fix/p47a-timezone-185` |
| Commit | Mỗi thành viên commit bằng tài khoản của mình; tiêu đề commit mô tả hành động và phạm vi thay đổi để hỗ trợ truy vết. | Commit `f0be5d9` hoàn thiện các đầu ra C5 |
| Pull Request và rà soát | Tác giả không tự phê duyệt. PR của Sơn cần Hoà duyệt, PR của Hoà cần Sơn duyệt; PR của thành viên khác cần ít nhất một trong hai người rà soát. | PR #180 đồng bộ kiến trúc, PR #187 sửa múi giờ, PR #188 sửa Public Mode |
| Kiểm tra trước khi hợp nhất | CI chạy Maven Wrapper với Java 25 trên Pull Request; người rà soát kiểm tra truy vết, phân tầng, test liên quan và kết quả CI. CI xanh không thay thế kiểm thử nghiệp vụ hoặc UAT. | `verify.yml`, lệnh `clean verify` |
| Theo dõi công việc | Thành viên tự cập nhật Issue và báo trở ngại cho Khánh; vướng kỹ thuật được chuyển cho Sơn hoặc Hoà, còn thay đổi phạm vi do Sơn chốt sau khi trao đổi nhóm. | Kanban, Daily, Sprint Review và Retrospective |
| Bảo vệ thông tin | Không đưa tệp môi trường cục bộ, bản sao lưu CSDL, dữ liệu cư dân thật hoặc khóa truy cập vào Git. Chỉ mẫu cấu hình không chứa bí mật được phép chia sẻ. | `.env` bị bỏ qua; `.env.example` được phép lưu |
