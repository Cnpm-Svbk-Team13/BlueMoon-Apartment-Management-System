<!--
Người viết: Nguyễn Xuân Sơn | Rà soát: Phạm Nam Khánh | Hạn: 24/12 18:00 | Đầu vào: C2, C6 | Đầu ra: Ch11.2
Nguồn tái sử dụng trong repo:
  - docs/01_requirements_and_planning/07_traceability_matrix_va_quan_ly_rui_ro.md
  - docs/04_final_report/00_so_ma_dinh_danh.md
  - docs/04_final_report/chapters/02c_chuan_hoa_khanh.md
  - docs/04_final_report/chapters/08_kiem_thu.md
  - docs/04_final_report/chapters/11a_ke_hoach_khanh.md
Hướng dẫn của template:
  - Hoàn thành nghĩa là đạt mọi tiêu chí chấp nhận và định nghĩa hoàn thành. Ma trận truy vết đi được theo cả hai chiều.
Trạng thái: Chờ rà soát
-->

## Mức độ hoàn thành yêu cầu

Mức độ hoàn thành từng hạng mục Product Backlog tại phiên bản nộp chính thức `v1.0.0` được đánh giá theo hai điều kiện đồng thời: đạt toàn bộ tiêu chí chấp nhận tương ứng và vượt qua kiểm thử tự động cùng kiểm thử chấp nhận UAT trên PostgreSQL 17 (Bảng \ref{tbl:ch11-muc-do-hoan-thanh-theo-sprint}).

: Mức độ hoàn thành theo sprint {#tbl:ch11-muc-do-hoan-thanh-theo-sprint}

| Sprint | User story, PBI | Nội dung | MoSCoW | Trạng thái | Tiêu chí chấp nhận đạt | Ghi chú |
|---|---|---|---|---|---|---|
| Sprint 1 | `US-SEC-01`, `PBI-001` | Quản lý tài khoản BQT và phân quyền RBAC | Must | Hoàn thành | 100% | Đạt Unit, MockMvc (`TC-07-01`–`TC-07-06`), Final UAT; đã đóng `BUG-001`, `BUG-006`. |
| Sprint 1 | `US-SEC-02`, `PBI-002` | Xác thực đăng nhập, khóa 15 phút và đổi mật khẩu | Must | Hoàn thành | 100% | Đạt kiểm thử CFG Basis Path (`TC-13-01`–`TC-13-10`); đã đóng `BUG-004`, `BUG-005`. |
| Sprint 1 | `US-001`, `PBI-003` | Quản lý căn hộ 30 tầng và chủ hộ kèm lịch sử | Must | Hoàn thành | 100% | Đạt bảng quyết định căn hộ và lịch sử chủ hộ (`TC-01`, `TC-02`, `TC-B01`); đã đóng `BUG-003`. |
| Sprint 2 | `US-002`, `PBI-004` | Quản lý nhân khẩu, chặn trùng CCCD và đính kèm 5 MB | Must | Hoàn thành | 100% | Đạt kiểm thử CCCD duy nhất và chữ ký nhị phân tệp (`TC-03`, `TC-B02`); đã đóng `BUG-009`, `BUG-010`. |
| Sprint 2 | `US-003`, `PBI-005` | Quản lý trạng thái và thời hạn cư trú | Should | Hoàn thành | 100% | Đạt kiểm thử chuyển đổi Thường trú, Tạm trú, Tạm vắng (`TC-03-01`–`TC-03-10`); đã đóng `BUG-008`. |
| Sprint 2 | `US-004`, `PBI-006` | Lọc nhân khẩu đa tiêu chí và xuất Excel, PDF | Should | Hoàn thành | 100% | Đạt xuất Excel 6 cột và PDF A4 ngang dưới 3 giây (`TC-08`, `TC-B03`); đã đóng `BUG-007`, `BUG-010`. |
| Sprint 3 | `US-005`, `PBI-007` | Cấu hình biểu phí dịch vụ và quản lý bắt buộc | Must | Hoàn thành | 100% | Đạt kiểm thử biên Thông tư 02/2016/TT-BXD và `BigDecimal` (`TC-09-01`–`TC-09-05`). |
| Sprint 3 | `US-006`, `PBI-008` | Tính phí tự động hàng tháng và lập bảng kê | Must | Hoàn thành | 100% | Đạt chụp diện tích thông thủy và chống lập trùng hóa đơn (`TC-10-01`–`TC-10-07`). |
| Sprint 3 | `US-007`, `PBI-009` | Thu tiền, gạch nợ khóa lạc quan và in phiếu PDF | Must | Hoàn thành | 100% | Đạt kiểm thử cạnh tranh `@Version` trên PostgreSQL 17 (`TC-04-01`–`TC-04-09`); đã đóng `BUG-011`–`BUG-013`. |
| Sprint 4 | `US-008`, `PBI-010` | Tạo, sửa và đóng mở đợt vận động quyên góp | Must | Hoàn thành | 100% | Đạt vòng đời mở/đóng đợt quỹ độc lập (`TC-11-01`–`TC-11-06`). |
| Sprint 4 | `US-009`, `PBI-011` | Ghi nhận đóng góp từ 0 VNĐ và phiếu xác nhận PDF | Must | Hoàn thành | 100% | Đạt bất biến Nghị định 93/2021 và ràng buộc `CHECK XOR` (`TC-12-01`–`TC-12-05`). |
| Sprint 4 | `US-010`, `PBI-012` | Báo cáo tổng kết quỹ và chế độ công khai sảnh | Should | Hoàn thành | 100% | Đạt Public Mode ẩn hoàn toàn CCCD, SĐT, mã phiếu và dòng 0 VNĐ (`TC-05-01`–`TC-05-08`). |
| Sprint 4 | `US-011`, `PBI-013` | Tra cứu lịch sử thanh toán và báo cáo nợ phí | Should | Hoàn thành | 100% | Đạt đối soát công nợ tách biệt hoàn toàn quỹ tự nguyện (`TC-06-01`–`TC-06-08`). |
| Lộ trình `v2.0` | `FE-14` (`RAW-029`–`RAW-032`) | Phí gửi xe, thu hộ điện nước, VietQR và cổng cư dân | Won't (`v1.0`) | Ngoài phạm vi `v1.0` | Không áp dụng | Chủ động hoãn theo tuyên ngôn phạm vi để tập trung hoàn thiện 4 luồng cốt lõi. |

Tổng hợp kết quả theo phân loại ưu tiên MoSCoW được trình bày tại Bảng \ref{tbl:ch11-tong-hop-moscow}, cho thấy 100% hạng mục thuộc phạm vi `v1.0` (9/9 mức Must và 4/4 mức Should) đều hoàn thành trọn vẹn, không có hạng mục dang dở.

: Tổng hợp mức độ hoàn thành theo phân loại MoSCoW {#tbl:ch11-tong-hop-moscow}

| MoSCoW | Tổng số | Hoàn thành | Một phần | Chưa thực hiện |
|---|---:|---:|---:|---:|
| Must (`v1.0`) | 9 | 9 | 0 | 0 |
| Should (`v1.0`) | 4 | 4 | 0 | 0 |
| Could (`v1.0`) | 0 | 0 | 0 | 0 |
| Won't (hoãn sang `v2.0`) | 4 nhóm (`RAW-029`–`RAW-032`) | 0 | 0 | 4 nhóm (ngoài phạm vi `v1.0`) |

Bảng \ref{tbl:ch11-ma-tran-truy-vet-day-du} thể hiện ma trận truy vết hai chiều đầy đủ từ yêu cầu thô `RAW-001` đến `RAW-032` cùng `NFR-02`, đi qua User Story, Use Case, thành phần thiết kế, mã nguồn tầng máy chủ và cơ sở dữ liệu tới bộ ca kiểm thử `TC` và kịch bản liên chức năng `KB`. Đọc từ trái sang phải xác nhận 28/28 yêu cầu trong phạm vi đều đã cài đặt và kiểm chứng; đọc từ phải sang trái xác nhận mọi lớp mã nguồn và 124 ca kiểm thử đều bám sát yêu cầu gốc, không phát sinh tính năng dư thừa.

: Ma trận truy vết đầy đủ {#tbl:ch11-ma-tran-truy-vet-day-du}

| Yêu cầu thô | User story | Use case | Thiết kế | Mã nguồn | Kiểm thử | Tình trạng |
|---|---|---|---|---|---|---|
| `NFR-02` (Luồng 1) | `US-SEC-01` | `UC-07` | Ch5.2b, Ch6.3, bảng `users`, `persons`, `audit_logs` | `AdminController`, `UserService`, `SecurityConfig` | `TC-07-01`–`TC-07-06`, `KB-01` | Hoàn thành |
| `NFR-02` (Luồng 1) | `US-SEC-02` | `UC-13` | Ch5.2b, Ch6.3, bảng `users`, `audit_logs` | `AuthController`, `AuthService`, `CustomUserDetailsService` | `TC-13-01`–`TC-13-10`, `KB-01` | Hoàn thành |
| `RAW-001`, `RAW-002` | `US-001` | `UC-01`, `UC-02`, `UC-B01` | Ch5.2a, Ch5.3–5.4, bảng `apartments`, `households`, `household_head_history` | `ApartmentController`, `HouseholdHeadController`, `ApartmentService`, `HouseholdHeadService` | `TC-01-01`–`TC-01-10`, `TC-02-01`–`TC-02-11`, `TC-B01-01`–`TC-B01-08`, `KB-02` | Hoàn thành |
| `RAW-003`–`RAW-005`, `RAW-007`, `RAW-008` | `US-002` | `UC-03`, `UC-B02` | Ch5.2a, Ch6.4, bảng `residents`, `resident_documents` | `ResidentController`, `ResidentService`, `ResidentDocumentService` | `TC-03-01`–`TC-03-10`, `TC-B02-01`–`TC-B02-09`, `KB-02` | Hoàn thành |
| `RAW-006` | `US-003` | `UC-03` | Ch5.2a, Ch6.4, ràng buộc ngày cư trú bảng `residents` | `ResidentController`, `ResidentService` | `TC-03-01`–`TC-03-10`, `KB-02` | Hoàn thành |
| `RAW-009`, `RAW-010` | `US-004` | `UC-08`, `UC-B03` | Ch5.2b, Ch6.3, `ResidentReportService` | `ResidentController`, `ResidentReportService` | `TC-08-01`–`TC-08-05`, `TC-B03-01`–`TC-B03-07`, `KB-02` | Hoàn thành |
| `RAW-011`, `RAW-013`, `RAW-014` | `US-005` | `UC-09` | Ch5.2b, Ch6.4, bảng `fee_types` | `FeeTypeController`, `FeeTypeService` | `TC-09-01`–`TC-09-05`, `KB-03` | Hoàn thành |
| `RAW-012`, `RAW-015` | `US-006` | `UC-10` | Ch2.3, Ch5.2b, Ch6.4, bảng `invoices`, `invoice_items` | `BillingController`, `BillingService` | `TC-10-01`–`TC-10-07`, `KB-03` | Hoàn thành |
| `RAW-016`, `RAW-017`, `RAW-020` | `US-007` | `UC-04` | Ch2.3, Ch5.2a, Ch6.4, `@Version` và `CHECK XOR` bảng `receipts` | `CashierController`, `PaymentService`, `ReceiptPdfService` | `TC-04-01`–`TC-04-09`, `KB-03`, `KB-04` | Hoàn thành |
| `RAW-021` | `US-008` | `UC-11` | Ch2.3, Ch5.2b, Ch6.4, bảng `campaign_funds` | `FundController`, `CampaignFundService` | `TC-11-01`–`TC-11-06`, `KB-05` | Hoàn thành |
| `RAW-022`–`RAW-025` | `US-009` | `UC-12` | Ch2.3, Ch5.2b, Ch6.4, bảng `fund_contributions`, `receipts` | `FundController`, `FundContributionService`, `ReceiptPdfService` | `TC-12-01`–`TC-12-05`, `KB-05` | Hoàn thành |
| `RAW-026`–`RAW-028` | `US-010` | `UC-05` | Ch2.3, Ch5.2a, Ch6.4, chế độ công khai `publicMode` | `ReportController`, `FinancialReportService` | `TC-05-01`–`TC-05-08`, `KB-06` | Hoàn thành |
| `RAW-017`–`RAW-019` | `US-011` | `UC-06` | Ch5.2a, Ch6.3, đối soát công nợ tách quỹ tự nguyện | `ReportController`, `FinancialReportService` | `TC-06-01`–`TC-06-08`, `KB-06` | Hoàn thành |
| `RAW-029`–`RAW-032` | `FE-14` (`v2.0`) | Ngoài `v1.0` | Dự phòng vai trò `ROLE_RESIDENT` ở CSDL | Chưa cài đặt ở `v1.0` | Ngoài phạm vi `v1.0` | Hoãn sang `v2.0` |
