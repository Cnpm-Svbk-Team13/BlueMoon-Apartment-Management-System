[🏠 Trang chủ Docs](../README.md) > [Giai đoạn 2: Thiết kế Hệ thống](./README.md) > **architecture.md**

---

# TÀI LIỆU KIẾN TRÚC HỆ THỐNG (SYSTEM ARCHITECTURE)
## Dự án: Phần mềm Quản lý Chung cư BlueMoon (BlueMoon BFMS)

---

## 1. Phong cách Kiến trúc Tổng thể (Architectural Style)

Hệ thống BlueMoon BFMS được thiết kế theo mô hình **Pure Web Architecture (3-Tier Deployment)** kết hợp **4-Layer Application Architecture (Kiến trúc phân tầng bên trong máy chủ ứng dụng)**:
- **Phân tách 3 Tier vật lý & tin cậy:** Trình duyệt người dùng (**Client Tier**) chỉ nhận HTML/CSS/JS và gửi HTTP/HTTPS request; tuyệt đối không kết nối trực tiếp đến Cơ sở dữ liệu (**Database Tier**). Mọi yêu cầu phải đi qua **Application Server (Spring Boot)**.
- **Phân tách trách nhiệm 4 Layer logic bên trong Spring Boot:** Bảo mật (`Security`) $\rightarrow$ Trình diễn (`Controller` & `Thymeleaf`) $\rightarrow$ Nghiệp vụ (`Service`) $\rightarrow$ Truy cập dữ liệu (`Repository` / JPA) độc lập với nhau; các cấu trúc dữ liệu (`Model/Entity`, `DTO`) và ngoại lệ (`Exception`) được chuẩn hóa thành gói riêng dùng xuyên tầng.

---

## 2. Sơ đồ Kiến trúc 3 Tier & 4 Layer Chi tiết

```mermaid
flowchart TD
    subgraph ClientTier["TIER 1: Tầng Trình duyệt (Client Tier)"]
        UI_Admin["Trang Quản trị & Quầy thu (Admin / Kế toán / Thủ quỹ)"]
        UI_Portal["Cổng Cư dân / Portal (Khung dự phòng Roadmap v2.0)"]
    end

    subgraph AppServer["TIER 2: Máy chủ Ứng dụng Spring Boot (Application Server)"]
        subgraph SecurityLayer["1. Tầng Bảo mật (Security Layer — config, security)"]
            Sec_Config["SecurityConfig (SecurityFilterChain, CSRF, Session, BCrypt, RBAC 4 vai trò)"]
            Sec_Filter["ResidentUploadLimitFilter (Chặn vượt 5 MB) & AuthenticatedPrincipal"]
        end

        subgraph PresentationLayer["2. Tầng Trình diễn (Presentation / Web Layer — controller, templates)"]
            Ctrl_Core["AuthController, AdminController, PortalController, CurrentUserModelAdvice"]
            Ctrl_Res["ApartmentController, HouseholdHeadController, ResidentController"]
            Ctrl_Fin["FeeTypeController, BillingController, CashierController, FundController, ReportController"]
            ThymeleafView["Thymeleaf Engine (23 templates HTML5 / CSS3 / JS, error/403.html)"]
        end

        subgraph ServiceLayer["3. Tầng Nghiệp vụ (Business Logic Layer — service)"]
            Srv_Core["AuthService, UserService, ApartmentAccessService"]
            Srv_Res["ApartmentService, HouseholdHeadService, HouseholdDetailsService, ResidentService, ResidentDocumentService, ResidentReportService"]
            Srv_Fin["FeeTypeService, BillingService, PaymentService, ReceiptPdfService, CampaignFundService, FundContributionService, FinancialReportService"]
        end

        subgraph PersistenceLayer["4. Tầng Truy cập Dữ liệu (Persistence Layer — repository, model)"]
            Repo["15 Spring Data JPA Repositories & HouseholdWriteLock"]
            Entity["14 JPA Entities & 14 Enums (Ánh xạ 1-1 với 14 bảng CSDL)"]
        end
    end

    subgraph DatabaseTier["TIER 3: Tầng Cơ sở Dữ liệu (Database Tier)"]
        DB_Postgres["PostgreSQL 16/17 (14 bảng, role bluemoon_app, trigger append-only)"]
        DB_Test["H2 In-Memory Database (Chỉ kích hoạt khi chạy Unit/MockMvc Test)"]
    end

    ClientTier -->|"HTTP / HTTPS Request"| SecurityLayer
    SecurityLayer -->|"Đã xác thực & đủ quyền RBAC"| PresentationLayer
    PresentationLayer -->|"Gọi nghiệp vụ qua DTO"| ServiceLayer
    ServiceLayer -->|"Transaction ACID & Lock"| PersistenceLayer
    PersistenceLayer -->|"JDBC / Hibernate ORM"| DatabaseTier
```

---

## 3. Trách nhiệm Từng Tầng & Cấu trúc Gói Mã nguồn

Phần này ánh xạ trực tiếp **4 Layer xử lý** ở Sơ đồ Phần 2 với cấu trúc gói Java thực tế trong `src/main/java/com/bluemoon/bfms/` và tài nguyên giao diện trong `src/main/resources/`.

### 3.1. Các Tầng xử lý bên trong Application Server (khớp 1-1 với Phần 2)

| Tầng (theo Phần 2) | Gói Java / Tài nguyên | Thành phần tiêu biểu | Trách nhiệm chính | Quy tắc bất biến |
|---|---|---|---|---|
| **1. Tầng Bảo mật (`Security`)** | `com.bluemoon.bfms.config`<br>`com.bluemoon.bfms.security` | `SecurityConfig`, `AuthenticatedPrincipal`, `ResidentUploadLimitFilter` | Cấu hình `SecurityFilterChain`, mã hóa mật khẩu BCrypt, bảo vệ CSRF, quản lý phiên, phân quyền RBAC 4 vai trò (`ROLE_ADMIN`, `ROLE_ACCOUNTANT`, `ROLE_CASHIER`, `ROLE_RESIDENT`), chặn tệp upload vượt `5 MB` trước `CsrfFilter`. | Chặn truy cập trái phép trước khi vào Controller; định danh người thao tác luôn lấy từ `AuthenticatedPrincipal` phía server, không tin ID gửi từ client. |
| **2. Tầng Trình diễn (`Presentation / Web`)** | `com.bluemoon.bfms.controller`<br>`src/main/resources/templates/`<br>`src/main/resources/static/` | `11` MVC Controllers (`Auth`, `Admin`, `Portal`, `Apartment`, `HouseholdHead`, `Resident`, `FeeType`, `Billing`, `Cashier`, `Fund`, `Report`), `CurrentUserModelAdvice`, `23` Thymeleaf templates | Tiếp nhận HTTP request, kiểm tra hợp lệ dữ liệu đầu vào (`@Valid`), điều hướng, đổ dữ liệu `Model` cho Thymeleaf render HTML (tự động chèn `_csrf` qua `th:action`) hoặc trả tệp tải về `.xlsx`/`.pdf`. | **Không** chứa logic tính tiền, quy tắc pháp lý hoặc câu lệnh SQL/JPA trực tiếp trong Controller hay template Thymeleaf. |
| **3. Tầng Nghiệp vụ (`Business Logic`)** | `com.bluemoon.bfms.service` | `16` Service classes (`Auth`, `User`, `ApartmentAccess`, `Apartment`, `HouseholdHead`, `HouseholdDetails`, `Resident`, `ResidentDocument`, `ResidentReport`, `FeeType`, `Billing`, `Payment`, `ReceiptPdf`, `CampaignFund`, `FundContribution`, `FinancialReport`) | Thực thi toàn bộ quy tắc nghiệp vụ & pháp lý: khóa tạm 15 phút sau 5 lần sai, chặn trùng CCCD toàn cục, kiểm tra đơn giá Thông tư 02/2016, tính phí theo $m^2$, gạch nợ tiền mặt chống thu trùng, tách biệt quỹ tự nguyện Nghị định 93/2021, che thông tin Public Mode Nghị định 13/2023, kết xuất Excel/PDF và ghi `audit_logs`. | Mọi thao tác ghi bọc trong `@Transactional(rollbackFor = Exception.class)`; toàn bộ tiền tệ và diện tích sử dụng `BigDecimal` (tuyệt đối không dùng `float`/`double`). |
| **4. Tầng Truy cập Dữ liệu (`Persistence`)** | `com.bluemoon.bfms.repository` | `15` JPA Repositories (`ApartmentRepository`, `ResidentRepository`, `InvoiceRepository`, `ReceiptRepository`, ...) và `HouseholdWriteLock` | Giao tiếp với PostgreSQL thông qua Spring Data JPA, JPQL/Native SQL có tham số và advisory lock (`HouseholdWriteLock`) để tránh xung đột ghi đồng thời. | Không chứa logic nghiệp vụ; không ghép chuỗi SQL động (chống SQL Injection). |

### 3.2. Các Gói Dữ liệu & Hỗ trợ dùng Xuyên tầng (Cross-cutting / Data Carriers)

Các gói dưới đây không phải là tầng xử lý ngang hàng mà là thành phần dữ liệu và xử lý lỗi dùng chung giữa các tầng:

| Thành phần | Gói Java | Số lượng & Thành phần tiêu biểu | Vai trò & Quy tắc |
|---|---|---|---|
| **Model / Entity & Enum** | `com.bluemoon.bfms.model` | `14` JPA Entities (`User`, `Person`, `Apartment`, `Household`, `Resident`, `ResidentDocument`, `HouseholdHeadHistory`, `AuditLog`, `FeeType`, `Invoice`, `InvoiceItem`, `CampaignFund`, `FundContribution`, `Receipt`) + `14` Enums chuẩn hóa (`UserRole`, `ApartmentType`, `ResidenceStatus`, `FeeCategory`, `PaymentStatus`, `ReceiptType`, `AgeGroup`...) | Ánh xạ 1-1 với `14` bảng PostgreSQL (`JPA_DDL_AUTO=validate`), khai báo khóa lạc quan `@Version` trên `Invoice`, khóa ngoại và ràng buộc miền chặt chẽ. |
| **DTO (Form & Read Model)** | `com.bluemoon.bfms.dto` | `28` lớp Form nhập liệu (`*Form`) và Read-model hiển thị (`*View`, `*RowView`) | Đóng gói dữ liệu truyền nhận giữa Presentation và Service kèm Jakarta Bean Validation (`@NotBlank`, `@Pattern`, `@DecimalMin`...); tránh phơi bày trực tiếp JPA Entity nhạy cảm ra giao diện. |
| **Exception & Global Web Error** | `com.bluemoon.bfms.exception` | `GlobalWebExceptionHandler` và `4` ngoại lệ miền (`ApartmentNotFoundException`, `DuplicateRoomNumberException`, `DuplicateNationalIdException`, `ResidentNotFoundException`) | Chuẩn hóa việc ném lỗi nghiệp vụ từ Service và ánh xạ lỗi web tập trung (`@ControllerAdvice`) thành thông báo tiếng Việt thân thiện, không lộ stack trace. |

> **Ghi chú đối soát mã nguồn:** Thư mục `com.bluemoon.bfms.util` hiện chỉ chứa tệp khung `package-info.java` (chưa có lớp tiện ích thực thi), không tham gia luồng xử lý v1.0.

---

## 4. Quyết định Thiết kế Kỹ thuật Then chốt (Key Architectural Decisions)

1. **Nền tảng Ngôn ngữ & Framework:**
   - **Java 25 LTS** cùng **Spring Boot 3.5.16**, **Spring MVC**, **Thymeleaf** (`thymeleaf-extras-springsecurity6`) và **Spring Data JPA / Hibernate 6**: đồng nhất Pure Web, dễ bảo trì và triển khai đóng gói thành một tệp `.jar` độc lập.
2. **Cơ sở dữ liệu & Quản lý Vòng đời (Database as Code):**
   - **PostgreSQL 16/17** triển khai linh hoạt qua **Docker Compose** (môi trường local cô lập) hoặc máy chủ từ xa; kiểm thử đơn vị/MockMvc độc lập với **H2 In-Memory Database**, còn kiểm thử DDL/trigger/đồng thời chạy trên **PostgreSQL thật**.
   - Không dựa vào Hibernate tự sinh bảng (`JPA_DDL_AUTO=validate`). Toàn bộ cấu trúc 14 bảng, phân quyền đặc quyền tối thiểu (`bluemoon_app` không có `DELETE`, trigger `reject_history_mutation()` khóa `audit_logs`, `household_head_history`, `receipts`), dữ liệu mẫu và kịch bản nâng cấp `002_sprint2_3_4_*.sql` được quản lý như mã nguồn tại [`database/`](../../database/).
3. **Bảo mật, Tính toàn vẹn Tài chính & Lưu trữ Tệp:**
   - **Spring Security 6:** BCrypt (cost 10), tự khóa tạm `15 phút` sau 5 lần nhập sai liên tiếp, bật CSRF mặc định cho mọi form `POST` (`th:action`), phân quyền RBAC 4 vai trò kết hợp trang lỗi tiếng Việt `templates/error/403.html`.
   - **Chống thu tiền trùng:** Áp dụng khóa lạc quan `@Version` trên `invoices` trong giao dịch `@Transactional(rollbackFor = Exception.class)` (nếu 2 giao dịch gạch nợ đồng thời, giao dịch sau bị từ chối `409 Conflict`).
   - **Báo cáo & Tệp đính kèm:** Dùng **Apache POI** (`.xlsx`) và **OpenPDF** nhúng font Unicode tiếng Việt `NotoSans-Regular.ttf` (`.pdf`); tệp đính kèm nhân khẩu (`<= 5 MB`) kiểm tra MIME + magic bytes và lưu ngoài `src/` bằng tên UUID chống path traversal.
