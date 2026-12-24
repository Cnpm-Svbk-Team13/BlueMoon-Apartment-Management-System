# BlueMoon BFMS

**BlueMoon BFMS** (BlueMoon Facility Management System) là phần mềm web hỗ trợ quản lý thu phí và vận hành chung cư, phục vụ Ban quản trị, bộ phận Kế toán và cư dân.

> **Trạng thái dự án (`v1.0` — `24/12/2026`):** Đã hoàn thiện trọn vẹn **13/13 User Stories v1.0** (`US-SEC-01`, `US-SEC-02`, `US-001` → `US-011`) trên nền tảng **Java 25 LTS**, **Spring Boot 3.5.16**, **Thymeleaf** và **PostgreSQL 17 (14 bảng)** — QA tự động đạt **`537/537` PASS** (JaCoCo `service+controller` **`93.02%`**, [FINAL_TEST_REPORT.md](docs/sprints/sprint-2-3-4/FINAL_TEST_REPORT.md)), Final UAT đạt **`18/18` PASS** (`0` lỗi, [FINAL_UAT_REPORT.md](docs/sprints/sprint-2-3-4/FINAL_UAT_REPORT.md)); sẵn sàng nghiệm thu chốt phát hành **`v1.0.0`**.

## Mục tiêu

- Cung cấp **Trang Quản trị** để quản lý căn hộ, cư dân, khoản phí, hóa đơn và báo cáo.
- Định hướng v2.0: cung cấp **Cổng Cư dân** để tra cứu công nợ/hóa đơn và gửi phản ánh (ticket).
- Tập trung nghiệp vụ và dữ liệu trong một ứng dụng web có phân tầng rõ ràng (Controller → Service → Repository).

## Công nghệ nền tảng

| Thành phần | Công nghệ |
|---|---|
| Ngôn ngữ | Java 25 LTS |
| Framework Backend | Spring Boot 3.5.16, Spring MVC |
| Giao diện máy chủ | Thymeleaf |
| Xác thực & Bảo mật | Spring Security (RBAC, BCrypt) |
| Persistence | Spring Data JPA / Hibernate |
| Cơ sở dữ liệu | PostgreSQL 17 (Google Cloud Platform / Docker) |
| Kiểm thử | JUnit 5, Mockito, H2 In-Memory Database |
| Build & Quản lý thư viện | Maven Wrapper (Apache Maven 3.9.9) |

## Kiến trúc Hệ thống

```text
Admin Panel ───────┐
                   ├── HTTP/HTTPS ──► Spring Boot / Spring MVC
Cổng Cư dân ───────┘                            │
                                                ▼
                                          Service (nghiệp vụ)
                                                │
                                                ▼
                                        Repository / JPA
                                                │
                                                ▼
                                 PostgreSQL (Google Cloud / Local)
```

Ứng dụng theo **Pure Web Architecture** và **Layered Architecture**. Trình duyệt chỉ giao tiếp với Spring Boot; không truy cập database trực tiếp. Chi tiết kiến trúc xem trong [BLUEMOON.md](./BLUEMOON.md).

## Trạng thái triển khai

- [x] Thống nhất công nghệ nền tảng (Java 25 LTS, Spring Boot 3.5.16, PostgreSQL 17).
- [x] Tạo cấu trúc Maven chuẩn, Maven Wrapper và Spring Boot application scaffold.
- [x] Cấu hình DataSource linh hoạt hỗ trợ biến môi trường Google Cloud và Docker Compose.
- [x] Tích hợp cấu hình kiểm thử độc lập với H2 In-Memory Database.
- [x] Mở rộng CSDL lên **14 bảng chuẩn hóa** (`database/schema.sql`, `permissions.sql`, `seed_data.sql` và migration `002`) kèm role ít quyền `bluemoon_app`, ràng buộc `XOR` trên `receipts` và trigger `append-only`.
- [x] Hoàn thiện xác thực BCrypt/Spring Security, khóa đăng nhập 15 phút sau 5 lần sai, quản lý tài khoản BQT (`US-SEC-01`, `US-SEC-02`) và CRUD căn hộ/chủ hộ kèm lịch sử bất biến (`US-001`).
- [x] Hoàn thiện quản lý nhân khẩu, biến động cư trú, đính kèm giấy tờ `<= 5 MB` và xuất báo cáo nhân khẩu học Excel/PDF (`US-002` → `US-004`, `v0.2.0`).
- [x] Hoàn thiện cấu hình biểu phí Thông tư `02/2016/TT-BXD`, lập bảng kê tháng `BigDecimal`, quầy thu ngân `@Version` và Phiếu thu PDF (`US-005` → `US-007`, `v0.3.0`).
- [x] Hoàn thiện Quỹ đóng góp tự nguyện Nghị định `93/2021` (`>= 0 VNĐ`), Báo cáo Quỹ kèm **Public Mode** Nghị định `13/2023` ẩn hoàn toàn CCCD/SĐT và Báo cáo Nợ phí bắt buộc (`US-008` → `US-011`).
- [x] Hoàn thiện kiểm thử tự động (`537/537` PASS, JaCoCo `93.02%`), Final UAT `v1.0` (`18/18` PASS, `0` lỗi), [Hướng dẫn sử dụng v1.0](docs/03_operations_and_guides/USER_GUIDE_V1.md), [Kịch bản Demo](docs/sprints/sprint-2-3-4/DEMO_SCRIPT_V1.md), [Biên bản Retrospective](docs/sprints/sprint-2-3-4/RETROSPECTIVE_FINAL.md) và [CHANGELOG.md](CHANGELOG.md). *(Phí gửi xe, thu hộ điện/nước/internet, VietQR và Portal cư dân thuộc lộ trình `v2.0`.)*

## Bắt đầu phát triển

Cài JDK 25 và Docker Desktop. Dùng [hướng dẫn chạy local](docs/03_operations_and_guides/local-development.md) để tạo `.env`, khởi tạo PostgreSQL mẫu và chạy Spring Boot từ thư mục gốc.

```powershell
.\mvnw.cmd spring-boot:run
```

Mở [trang đăng nhập](http://127.0.0.1:8080/login) và đăng nhập bằng tài khoản mẫu trong `database/seed_data.sql` (`admin`, `ketoan` hoặc `thuquy` với mật khẩu `Password@123`). Trên Linux/macOS, dùng `sh ./mvnw spring-boot:run`. Nếu nhóm cấp môi trường cloud, xem [hướng dẫn kết nối Google Cloud](docs/03_operations_and_guides/google-cloud-database-guide.md).

## Tài liệu Dự án

Hệ thống tài liệu được tổ chức chuẩn mực theo 3 giai đoạn của vòng đời phần mềm (xem chi tiết tại **[docs/README.md](./docs/README.md)**):
- **[docs/README.md](./docs/README.md)** — **Cổng Điều Hướng Trung Tâm** (Master Navigation Hub tra cứu toàn bộ hồ sơ đồ án).
- **[docs/01_requirements_and_planning/](./docs/01_requirements_and_planning/README.md)** — Hồ sơ đề xuất, khai phá yêu cầu, 32 RAWs, 11 User Stories (AC Given-When-Then), WBS & Kế hoạch quản lý rủi ro chuẩn SoICT.
- **[docs/02_design_and_architecture/](./docs/02_design_and_architecture/README.md)** — Đề bài gốc, Đặc tả SRS, Kiến trúc phân tầng, ERD Sprint 1 (`erd_sprint_1_proposal.md`), ERD khái niệm (`erd.md`) và 4 luồng nghiệp vụ Sequence.
- **[docs/03_operations_and_guides/USER_GUIDE_V1.md](./docs/03_operations_and_guides/USER_GUIDE_V1.md)** — **Hướng dẫn cài đặt & sử dụng hoàn chỉnh `v1.0`** (4 luồng nghiệp vụ, ma trận RBAC, Public Mode, xuất Excel/PDF).
- **[docs/03_operations_and_guides/](./docs/03_operations_and_guides/README.md)** — Hướng dẫn cài đặt local (`local-development.md`), kết nối PostgreSQL trên Google Cloud Console, Docker và chạy test độc lập.
- **[docs/sprints/sprint-2-3-4/DEMO_SCRIPT_V1.md](./docs/sprints/sprint-2-3-4/DEMO_SCRIPT_V1.md)** & **[RETROSPECTIVE_FINAL.md](./docs/sprints/sprint-2-3-4/RETROSPECTIVE_FINAL.md)** — Kịch bản Demo bảo vệ 4 luồng và Biên bản tổng kết cuối kỳ (`#P40`).
- **[CHANGELOG.md](./CHANGELOG.md)** — Lịch sử thay đổi chuẩn SemVer (`v0.1.0` → `v0.2.0` → `v0.3.0` → `v1.0.0`).
- **[docs/03_operations_and_guides/google-cloud-database-guide.md](./docs/03_operations_and_guides/google-cloud-database-guide.md)** — Cẩm nang chi tiết triển khai và vận hành PostgreSQL trên Google Cloud.
- **[BLUEMOON.md](./BLUEMOON.md)** — Tổng quan kỹ thuật, phân tầng trách nhiệm và coding guidelines cho dev & AI agents.
- **[database/README.md](./database/README.md)** — Quy trình quản lý CSDL (Database as Code), scripts DDL schema và dữ liệu mẫu.

## Đóng góp và Quy ước

Trước khi triển khai tính năng, hãy đọc [BLUEMOON.md](./BLUEMOON.md), tuân thủ phân tầng Controller → Service → Repository và cập nhật tests/tài liệu liên quan.

## Quy chuẩn và lộ trình triển khai

Xem [quy chuẩn hiện hành](docs/PROJECT_CONVENTIONS.md) về vai trò, truy vết, review chéo Sơn/Hoà, CI, coverage và ba skill chia sẻ. Smoke test H2 không chứng minh hoàn thành chức năng. Nghiệm thu Sprint chạy `verify -Psprint1-quality`, có >=85% line coverage Service/Controller và UAT.

## Bắt đầu công việc giai đoạn tiếp theo

Xem [kế hoạch triển khai Sprint 2–3–4](docs/KE_HOACH_TRIEN_KHAI_SPRINT_2_3_4.md) và [danh mục backlog 2–4h](docs/sprints/sprint-2-3-4/github_issues_backlog.md). Tài liệu vận hành Sprint 1 nằm tại [WORKFLOW_GUIDE.md](docs/sprints/sprint-1/WORKFLOW_GUIDE.md); hồ sơ lịch sử đã thay thế được gom tại [docs/archive/](docs/archive/README.md).
