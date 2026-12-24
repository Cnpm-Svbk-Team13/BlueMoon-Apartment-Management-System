<!--
Người viết: Phạm Thái Hoà | Rà soát: Phạm Nam Khánh | Hạn: 24/12 18:00 | Đầu vào: C2 (tag v1.0.0) | Đầu ra: PL D
Nguồn tái sử dụng trong repo:
  - Lịch sử pull request và phê duyệt trên GitHub
  - Lịch sử Git của nhánh main
  - Phụ lục A
Hướng dẫn của template:
  - Sắp xếp theo thời gian. Người tạo và người rà soát phải khác nhau. PR không dùng AI ghi mức 0.
Trạng thái: Chờ rà soát
-->

# Nhật ký commit và pull request {#sec:pl-d}

Nhật ký ghi nhận 55 pull request (PR) liên quan đến mã nguồn, cấu hình chạy, kiểm thử và tài liệu kỹ thuật của sản phẩm, đối chiếu đến commit `d0857c2` trên nhánh `main` ngày 23/12/2026. Mỗi PR có một dòng theo thời điểm hợp nhất, tính theo giờ Việt Nam. PR hợp nhất vào nhánh kiểm thử được ghi cùng đường đưa thay đổi vào `main`.

Cột người rà soát ghi người có lượt phê duyệt trước thời điểm hợp nhất và khác người tạo. Trường hợp chưa có đủ dữ liệu được đánh dấu “Chưa xác minh”. Mức AI lấy từ Phụ lục A khi đối chiếu được với thay đổi trong PR. Mức 0 dành cho PR đã xác nhận không dùng AI. Các trường hợp còn thiếu xác nhận được ghi rõ trong bảng.

: Danh sách pull request {#tbl:pl-d-danh-sach-pull-request}

| PR | Ngày hợp nhất | Mã commit hợp nhất | Tiêu đề, nhánh | Người tạo | Người rà soát | Công việc liên quan | Mức AI, mã nhật ký |
| --- | --- | --- | --- | --- | --- | --- | --- |
| [#1](https://github.com/Cnpm-Svbk-Team13/BlueMoon-BFMS/pull/1) | 29/10/2026 | `8db8848` | Khởi tạo cơ sở dữ liệu và môi trường chạy, `Son` | Sơn | Chưa xác minh | Nền tảng Sprint 1 | Chưa xác nhận |
| [#2](https://github.com/Cnpm-Svbk-Team13/BlueMoon-BFMS/pull/2) | 30/10/2026 | `1a82901` | Cập nhật lược đồ và dữ liệu khởi tạo, `Son` | Sơn | Chưa xác minh | Nền tảng Sprint 1 | Chưa xác nhận |
| [#4](https://github.com/Cnpm-Svbk-Team13/BlueMoon-BFMS/pull/4) | 31/10/2026 | `98a1978` | Thiết lập quy trình kiểm tra tự động, `Son` | Sơn | Chưa xác minh | CI, Sprint 1 | Chưa xác nhận |
| [#6](https://github.com/Cnpm-Svbk-Team13/BlueMoon-BFMS/pull/6) | 02/11/2026 | `1d7c5e3` | Cập nhật mô hình dữ liệu căn hộ và chủ hộ, `Son` | Sơn | Chưa xác minh | US-001 | Chưa xác nhận |
| [#7](https://github.com/Cnpm-Svbk-Team13/BlueMoon-BFMS/pull/7) | 02/11/2026 | `c994c5c` | Bổ sung lệnh chạy cục bộ, `Son` | Sơn | Chưa xác minh | Môi trường chạy | Chưa xác nhận |
| [#9](https://github.com/Cnpm-Svbk-Team13/BlueMoon-BFMS/pull/9) | 07/11/2026 | `c90355b` | Quản lý căn hộ và chủ hộ, `feature/be-01-jpa` | Sơn | Hoà | US-001, NFR-02 | Chưa xác nhận |
| [#10](https://github.com/Cnpm-Svbk-Team13/BlueMoon-BFMS/pull/10) | 08/11/2026 | `db4826a` | Đồng bộ cấu hình và hướng dẫn chạy, `feature/be-01-jpa` | Sơn | Chưa xác minh danh tính | Môi trường chạy Sprint 1 | Chưa xác nhận |
| [#72](https://github.com/Cnpm-Svbk-Team13/BlueMoon-BFMS/pull/72) | 13/11/2026 | `16ad322` | Bố cục giao diện và thông báo dùng chung, `feature/issue-11-master-layout-thymeleaf` | Đức Anh | Sơn | Issue #21 | 2, AI-001 |
| [#73](https://github.com/Cnpm-Svbk-Team13/BlueMoon-BFMS/pull/73) | 13/11/2026 | `67c602a` | Mô hình dữ liệu và truy cập tài khoản, `feature/model` | Hoà | Sơn | US-SEC-01, Issue #55 | Chưa xác nhận |
| [#74](https://github.com/Cnpm-Svbk-Team13/BlueMoon-BFMS/pull/74) | 18/11/2026 | `aef3543` | Dịch vụ tài khoản và bảo mật, `feature/service_01` | Hoà | Sơn | US-SEC-01, US-SEC-02 | Chưa xác nhận |
| [#75](https://github.com/Cnpm-Svbk-Team13/BlueMoon-BFMS/pull/75) | 21/11/2026 | `7120844` | Giao diện đăng nhập và kết nối xác thực, `feat/fe-02-login-ui-#22` | Đức Anh | Sơn | US-SEC-02, Issue #22 | 2, AI-002 |
| [#76](https://github.com/Cnpm-Svbk-Team13/BlueMoon-BFMS/pull/76) | 21/11/2026 | `47f70b7` | Giao diện quản lý tài khoản, `feat/fe-03-admin-accounts-ui-#23` | Đức Anh | Sơn | US-SEC-01, Issue #23 | 2, AI-003 |
| [#80](https://github.com/Cnpm-Svbk-Team13/BlueMoon-BFMS/pull/80) | 25/11/2026 | `1aa248b` | Tổng quan và giao diện quản lý căn hộ, `feat/fe-04-dashboard-apartments-24` | Đức Anh | Sơn | US-001, Issue #24 | 2, AI-004 |
| [#79](https://github.com/Cnpm-Svbk-Team13/BlueMoon-BFMS/pull/79) | 30/11/2026 | `f3801f6` | Xác thực và biểu mẫu Thymeleaf, `feature/controller_dto` | Hoà | Sơn | US-SEC-01, US-SEC-02 | Chưa xác nhận |
| [#81](https://github.com/Cnpm-Svbk-Team13/BlueMoon-BFMS/pull/81) | 02/12/2026 | `51ee505` | Biểu mẫu và lịch sử thay đổi chủ hộ, `feat/fe-05-household-head-history-31` | Đức Anh | Sơn | US-001, Issue #31 | 2, AI-005 |
| [#83](https://github.com/Cnpm-Svbk-Team13/BlueMoon-BFMS/pull/83) | 08/12/2026 | `2f51066` | Tổng quan, thông báo lỗi và đổi mật khẩu, `fix/sprint1-dashboard-and-flash-errors` | Sơn | Hoà | P04, P05, US-SEC-02 | Chưa xác nhận |
| [#84](https://github.com/Cnpm-Svbk-Team13/BlueMoon-BFMS/pull/84) | 09/12/2026 | `1dc4903` | Mở rộng lược đồ và bản di trú 002, `feat/db-234-expand-14-tables-migration-002` | Sơn | Hoà | P08, P09, NFR-02, NFR-03 | Chưa xác nhận |
| [#128](https://github.com/Cnpm-Svbk-Team13/BlueMoon-BFMS/pull/128) | 11/12/2026 | `a052a33` | Tích hợp thư viện xuất Excel và PDF, `feat/tv3-P10` | Hoà | Sơn | P10, Issue #94 | Chưa xác nhận |
| [#131](https://github.com/Cnpm-Svbk-Team13/BlueMoon-BFMS/pull/131) | 12/12/2026 | `6ee0c97` | Xuất báo cáo cư dân và đồng bộ giao diện, `feat/be-q14` | Hoà | Sơn | P14, US-004, Issue #99 | 3, AI-061, AI-062 |
| [#129](https://github.com/Cnpm-Svbk-Team13/BlueMoon-BFMS/pull/129) | 12/12/2026 | `b1b4371` | Danh sách cư dân, bộ lọc và xuất báo cáo, `feat/fe-s2-01-100` | Đức Anh | Sơn | US-002, US-004, Issue #100 | 2, AI-006 |
| [#133](https://github.com/Cnpm-Svbk-Team13/BlueMoon-BFMS/pull/133) | 12/12/2026 | `bfd61cd` | Kiểm thử PostgreSQL và báo cáo Sprint 1, `feature/sprint1-QA-91` | Huy | Hoà | US-001, Issue #91 | Chưa xác nhận |
| [#132](https://github.com/Cnpm-Svbk-Team13/BlueMoon-BFMS/pull/132) | 12/12/2026 | `5fb2db4` | Kiểm thử đăng nhập và quản lý căn hộ, `feature/sprint1-QA-90` | Huy | Hoà | US-SEC-02, US-001, Issue #90 | Chưa xác nhận |
| [#134](https://github.com/Cnpm-Svbk-Team13/BlueMoon-BFMS/pull/134) | 12/12/2026 | `adbd4ad` | Ghi nhận người tải giấy tờ cư dân, `fix/resident-document-uploaded-by` | Sơn | Hoà | P13, US-003, Issue #97 | Chưa xác nhận |
| [#135](https://github.com/Cnpm-Svbk-Team13/BlueMoon-BFMS/pull/135) | 13/12/2026 | `f579841` | Mô hình dữ liệu biểu phí và hóa đơn, `feat/sprint3-mandatory-fee-entities-p19` | Sơn | Hoà | P19, US-005, US-006, US-007 | Chưa xác nhận |
| [#136](https://github.com/Cnpm-Svbk-Team13/BlueMoon-BFMS/pull/136) | 14/12/2026 | `3f7117e` | Cấu hình biểu phí và lập bảng kê tháng, `feat/be-fee&bill` | Hoà | Sơn | P20, P21, US-005, US-006 | 3, AI-063, AI-064 |
| [#137](https://github.com/Cnpm-Svbk-Team13/BlueMoon-BFMS/pull/137) | 15/12/2026 | `1b9de19` | Kiểm thử phân hệ cư dân, `feature/sprint2-QA-102` | Huy | Hoà | US-002, US-003, US-004, Issue #102 | Chưa xác nhận |
| [#138](https://github.com/Cnpm-Svbk-Team13/BlueMoon-BFMS/pull/138) | 15/12/2026 | `6229c80` | Kịch bản kiểm thử chấp nhận Sprint 1, `docs/p02-uat-scenarios-sprint-1` | Khánh | Sơn | P02, UAT Sprint 1 | Chưa xác nhận |
| [#140](https://github.com/Cnpm-Svbk-Team13/BlueMoon-BFMS/pull/140) | 16/12/2026 | `0d55ec1` | Thanh toán tại quầy và phiếu thu, `feat/be-pay&pdf` | Hoà | Sơn | P22, P23, US-007 | 3, AI-065. 2, AI-066 |
| [#150](https://github.com/Cnpm-Svbk-Team13/BlueMoon-BFMS/pull/150) | 17/12/2026 | `20cddd3` | Sửa kiểm tra tài khoản và kiểm thử biểu phí, `fix/fee-bug` | Hoà | Chưa xác minh | US-005, Issue #147, thay đổi liên quan vào `main` qua #145 | 3, AI-067 |
| [#141](https://github.com/Cnpm-Svbk-Team13/BlueMoon-BFMS/pull/141) | 17/12/2026 | `2c0e49a` | Báo cáo nợ và lịch sử thanh toán, `feat/sprint4-debt-report-p34` | Sơn | Hoà | P34, US-011, Issue #119 | Chưa xác nhận |
| [#146](https://github.com/Cnpm-Svbk-Team13/BlueMoon-BFMS/pull/146) | 17/12/2026 | `c573794` | Giao diện cấu hình biểu phí, `feat/p24-fees-ui-109` | Đức Anh | Sơn | P24, US-005, Issue #109 | 2, AI-007 |
| [#145](https://github.com/Cnpm-Svbk-Team13/BlueMoon-BFMS/pull/145) | 17/12/2026 | `fd8a9fc` | Kiểm thử biểu phí và độ chính xác tính phí, `feature/QA-S3-01` | Huy | Hoà | P27, US-005, US-006, Issue #112 | 3, AI-067, phần thay đổi từ #150 |
| [#151](https://github.com/Cnpm-Svbk-Team13/BlueMoon-BFMS/pull/151) | 17/12/2026 | `39bd023` | Việt hóa thông báo tài khoản và xác thực, `fix/iss-144` | Hoà | Sơn | US-SEC-01, US-SEC-02, Issue #144 | 3, AI-068 |
| [#153](https://github.com/Cnpm-Svbk-Team13/BlueMoon-BFMS/pull/153) | 17/12/2026 | `3e2d03f` | Báo cáo kiểm thử chấp nhận phân hệ cư dân, `docs/p18-uat-sprint-2` | Khánh | Hoà | P18, UAT Sprint 2 | Chưa xác nhận |
| [#154](https://github.com/Cnpm-Svbk-Team13/BlueMoon-BFMS/pull/154) | 18/12/2026 | `37ecdd0` | Đợt vận động, ghi nhận đóng góp và phiếu thu, `task/tv3-sprint-4` | Hoà | Sơn | P30–P32, US-008, US-009 | 3, AI-069 |
| [#158](https://github.com/Cnpm-Svbk-Team13/BlueMoon-BFMS/pull/158) | 18/12/2026 | `7119b0b` | Việt hóa thông báo quản lý căn hộ và chủ hộ, `fix/sprint1-i18n-apartment-household-p43` | Sơn | Khánh | P43, US-001, NFR-04 | Chưa xác nhận |
| [#156](https://github.com/Cnpm-Svbk-Team13/BlueMoon-BFMS/pull/156) | 18/12/2026 | `7d269d3` | Sửa lỗi giao diện Sprint 1 và bổ sung trang 403, `fix/p42-tablet-403-142` | Đức Anh | Sơn | P42, Issue #142 | Chưa xác nhận |
| [#159](https://github.com/Cnpm-Svbk-Team13/BlueMoon-BFMS/pull/159) | 18/12/2026 | `240be5c` | Báo cáo quỹ và chế độ công khai, `feat/sprint4-fund-report-p33` | Sơn | Hoà | P33, US-010, Issue #118 | Chưa xác nhận |
| [#155](https://github.com/Cnpm-Svbk-Team13/BlueMoon-BFMS/pull/155) | 18/12/2026 | `5a20a6e` | Kiểm thử gạch nợ, quyền thu ngân và thanh toán đồng thời, `feature/QA-S3-02` | Huy | Hoà | US-007, NFR-02 | Chưa xác nhận |
| [#164](https://github.com/Cnpm-Svbk-Team13/BlueMoon-BFMS/pull/164) | 19/12/2026 | `c1c246e` | Sửa dữ liệu mẫu biên lai quỹ trong kiểm thử, `fix/cashier-test-voluntary-receipt-fk` | Huy | Hoà | P30, US-007, US-009 | Chưa xác nhận |
| [#163](https://github.com/Cnpm-Svbk-Team13/BlueMoon-BFMS/pull/163) | 19/12/2026 | `7642a1d` | Sửa lỗi kiểm thử chấp nhận phân hệ cư dân, `fix/be-bug-04` | Hoà | Huy | P45b, BUG-S2-02, BUG-S2-04b, BUG-S2-04d | 2, AI-070 |
| [#165](https://github.com/Cnpm-Svbk-Team13/BlueMoon-BFMS/pull/165) | 21/12/2026 | `4efa814` | Giao diện bảng kê, hóa đơn và quầy thu, `feat/p25-invoices-ui-110` | Đức Anh | Sơn, Hoà | P25, US-006, US-007, Issue #110, #111, #157 | 2, AI-008, AI-010. 3, AI-009 |
| [#170](https://github.com/Cnpm-Svbk-Team13/BlueMoon-BFMS/pull/170) | 21/12/2026 | `0534429` | Đổi nhãn kỹ thuật thành thuật ngữ nghiệp vụ, `refactor/ui-vietnamese-labels` | Đức Anh | Sơn | US-006, US-009 | Chưa xác nhận |
| [#168](https://github.com/Cnpm-Svbk-Team13/BlueMoon-BFMS/pull/168) | 22/12/2026 | `d047410` | Giao diện đợt vận động và thu đóng góp, `feat/fe-s4-01-120` | Đức Anh | Sơn | US-008, US-009, Issue #120 | 2, AI-011 |
| [#169](https://github.com/Cnpm-Svbk-Team13/BlueMoon-BFMS/pull/169) | 22/12/2026 | `9bbd08b` | Giao diện báo cáo quỹ và công nợ, `feat/fe-s4-02-121` | Đức Anh | Sơn | US-010, US-011, Issue #121 | 2, AI-011 |
| [#182](https://github.com/Cnpm-Svbk-Team13/BlueMoon-BFMS/pull/182) | 22/12/2026 | `5d894ab` | Chuyển hướng thu ngân sau đăng nhập, `fix/bug-be-maybe` | Hoà | Khánh | US-SEC-02, Issue #178 | 2, AI-071 |
| [#181](https://github.com/Cnpm-Svbk-Team13/BlueMoon-BFMS/pull/181) | 22/12/2026 | `e6feef3` | Giới hạn menu theo vai trò, `fix/p46b-sidebar-rbac-179` | Đức Anh | Khánh | P46b, US-SEC-01, Issue #179 | Chưa xác nhận |
| [#184](https://github.com/Cnpm-Svbk-Team13/BlueMoon-BFMS/pull/184) | 22/12/2026 | `b3052b8` | Báo cáo kiểm thử chấp nhận phân hệ thu phí, `docs/p29-uat-sprint-3` | Khánh | Hoà | P29, UAT Sprint 3, Issue #114 | Chưa xác nhận |
| [#180](https://github.com/Cnpm-Svbk-Team13/BlueMoon-BFMS/pull/180) | 22/12/2026 | `0e47b92` | Đồng bộ tài liệu kiến trúc với mã nguồn, `docs/sync-architecture-with-code` | Khánh | Hoà | Tài liệu kỹ thuật | Chưa xác nhận |
| [#183](https://github.com/Cnpm-Svbk-Team13/BlueMoon-BFMS/pull/183) | 22/12/2026 | `98a5d59` | Kiểm tra dữ liệu ghi đóng góp và xuất phiếu thu, `fix/bug-qa-04` | Hoà | Huy | US-009, Issue #174, vào `main` qua #171 | 3, AI-072 |
| [#187](https://github.com/Cnpm-Svbk-Team13/BlueMoon-BFMS/pull/187) | 22/12/2026 | `391b5be` | Hiển thị thời gian theo múi giờ Việt Nam, `fix/p47a-timezone-185` | Đức Anh | Hoà | P47a, BUG-S3-01, Issue #185 | Có hỗ trợ, mục dùng nhỏ của Đức Anh |
| [#171](https://github.com/Cnpm-Svbk-Team13/BlueMoon-BFMS/pull/171) | 22/12/2026 | `3c449a0` | Kiểm thử quỹ tự nguyện và chế độ công khai, `feature/QA-S4-01` | Huy | Hoà | P37, US-009, US-010, Issue #122 | 3, AI-072, phần thay đổi từ #183 |
| [#191](https://github.com/Cnpm-Svbk-Team13/BlueMoon-BFMS/pull/191) | 23/12/2026 | `5152711` | Xử lý xung đột tại quầy và sửa phiếu PDF, `fix/sprint3-cashier-409-and-receipt-pdf-186` | Sơn | Hoà | P47b, BUG-S3-02, BUG-S3-03, Issue #186 | Chưa xác nhận |
| [#189](https://github.com/Cnpm-Svbk-Team13/BlueMoon-BFMS/pull/189) | 23/12/2026 | `70616f2` | Kiểm thử bộ điều khiển quỹ và báo cáo kiểm thử cuối kỳ, `feature/QA-S4-02` | Huy | Hoà | P38, US-008, US-009, US-010 | Chưa xác nhận |
| [#193](https://github.com/Cnpm-Svbk-Team13/BlueMoon-BFMS/pull/193) | 23/12/2026 | `d0857c2` | Báo cáo kiểm thử chấp nhận cuối kỳ, `docs/p39-final-uat-v1` | Khánh | Sơn | P39, UAT cuối kỳ | Chưa xác nhận |

## Các commit trực tiếp quan trọng

Các commit trực tiếp dưới đây ghi nhận thay đổi nền tảng về cấu trúc ứng dụng, cơ sở dữ liệu và cấu hình chạy.

: Các commit trực tiếp quan trọng trên nhánh main {#tbl:pl-d-commit-truc-tiep}

| Mã commit | Ngày ghi nhận | Thay đổi | Tác giả | Công việc liên quan | Mức AI, mã nhật ký |
| --- | --- | --- | --- | --- | --- |
| [ebb8268](https://github.com/Cnpm-Svbk-Team13/BlueMoon-BFMS/commit/ebb8268760686796e5e31e7c13d08b5ec25df2e4) | 25/10/2026 | Khởi tạo cấu trúc ứng dụng Spring Boot và Maven Wrapper | Hoà | Nền tảng kỹ thuật | Chưa xác nhận |
| [f98507e](https://github.com/Cnpm-Svbk-Team13/BlueMoon-BFMS/commit/f98507e0ff68578a5cf3f82fdad3ea5283a8d458) | 04/11/2026 | Điều chỉnh mô hình dữ liệu và bổ sung kiểm tra lược đồ | Sơn | Lược đồ và dữ liệu Sprint 1 | Chưa xác nhận |
| [e40c1cb](https://github.com/Cnpm-Svbk-Team13/BlueMoon-BFMS/commit/e40c1cbeaf33fadd7d7be99a28a8da053e2758f1) | 04/11/2026 | Cập nhật lược đồ, quyền cơ sở dữ liệu và môi trường chạy | Sơn | Môi trường chạy và cấu hình dữ liệu Sprint 1 | Chưa xác nhận |
