# Báo cáo Kiểm thử Tổng hợp Phát hành v1.0 (Sprint 1 – Sprint 4) — BlueMoon BFMS (Team 13)

> **Phạm vi:** Báo cáo kiểm thử tổng hợp cho toàn bộ phát hành **BlueMoon BFMS v1.0** xuyên suốt 4 Sprint (`US-001` → `US-011`, `US-SEC-01`, `US-SEC-02`, `NFR-02`, `NFR-03`).
> **Thời điểm chạy tổng hợp cuối:** `2026-12-23 13:52:19 +07:00` (JDK `25.0.5+8-LTS`, Spring Boot `3.5.16`, Windows 11).
> **Kết quả Quality Gate cuối (`-Psprint1-quality` + PostgreSQL thật):**
> - **Surefire toàn bộ mã nguồn v1.0:** **539 / 539 PASS** (`0 Failures`, `0 Errors`, `0 Skipped` trên **44** lớp kiểm thử, gồm **531/531 PASS** trên H2/Mockito/MockMvc và **8/8 PASS** trên PostgreSQL thật).
> - **JaCoCo (`target/site/jacoco/jacoco.csv`, 44 lớp `service` + `controller`):** **`93.10%`** (`2,579 / 2,770` dòng — **ĐẠT chuẩn `>= 85%`**).
>   - `com.bluemoon.bfms.service` (32 lớp): **`95.87%`** (`2,017 / 2,104` dòng).
>   - `com.bluemoon.bfms.controller` (12 lớp): **`84.38%`** (`562 / 666` dòng).

---

## Mục lục

- [Báo cáo Kiểm thử Tổng hợp Phát hành v1.0 (Sprint 1 – Sprint 4) — BlueMoon BFMS (Team 13)](#báo-cáo-kiểm-thử-tổng-hợp-phát-hành-v10-sprint-1--sprint-4--bluemoon-bfms-team-13)
  - [Mục lục](#mục-lục)
  - [1. Tổng quan phát hành v1.0 \& Đối chiếu tiêu chí chất lượng](#1-tổng-quan-phát-hành-v10--đối-chiếu-tiêu-chí-chất-lượng)
    - [1.1. Đối chiếu tiêu chí kiểm thử phát hành v1.0](#11-đối-chiếu-tiêu-chí-kiểm-thử-phát-hành-v10)
    - [1.2. Tổng hợp kết quả kiểm thử xuyên suốt 4 Sprint](#12-tổng-hợp-kết-quả-kiểm-thử-xuyên-suốt-4-sprint)
  - [2. Kết quả Quality Gate cuối (`-Psprint1-quality`) \& Độ bao phủ JaCoCo v1.0](#2-kết-quả-quality-gate-cuối--psprint1-quality--độ-bao-phủ-jacoco-v10)
    - [2.1. Lệnh kiểm chứng thực thi](#21-lệnh-kiểm-chứng-thực-thi)
    - [2.2. Bảng độ bao phủ JaCoCo toàn bộ mã nguồn v1.0 (`target/site/jacoco/jacoco.csv`)](#22-bảng-độ-bao-phủ-jacoco-toàn-bộ-mã-nguồn-v10-targetsitejacocojacococsv)
  - [3. Kiểm thử tích hợp \& cạnh tranh trên PostgreSQL thật](#3-kiểm-thử-tích-hợp--cạnh-tranh-trên-postgresql-thật)
  - [4. Ma trận truy vết (Traceability) \& Kiểm chứng 4 Bất biến nghiệp vụ](#4-ma-trận-truy-vết-traceability--kiểm-chứng-4-bất-biến-nghiệp-vụ)
    - [4.1. Ma trận truy vết User Stories (`US-001` → `US-011`, `US-SEC-01/02`, `NFR-02`)](#41-ma-trận-truy-vết-user-stories-us-001--us-011-us-sec-0102-nfr-02)
    - [4.2. Xác nhận 4 Bất biến nghiệp vụ bắt buộc](#42-xác-nhận-4-bất-biến-nghiệp-vụ-bắt-buộc)
  - [5. Chi tiết kiểm thử Sprint 1 — Nền tảng, Xác thực, Căn hộ \& Chủ hộ](#5-chi-tiết-kiểm-thử-sprint-1--nền-tảng-xác-thực-căn-hộ--chủ-hộ)
    - [5.1. Danh mục lớp kiểm thử Sprint 1 (15 lớp — 158/158 PASS)](#51-danh-mục-lớp-kiểm-thử-sprint-1-15-lớp--158158-pass)
  - [6. Chi tiết kiểm thử Sprint 2 — Phân hệ Cư dân (`US-002`, `US-003`, `US-004`)](#6-chi-tiết-kiểm-thử-sprint-2--phân-hệ-cư-dân-us-002-us-003-us-004)
    - [6.1. Danh mục lớp kiểm thử Sprint 2 (7 lớp — 59/59 PASS)](#61-danh-mục-lớp-kiểm-thử-sprint-2-7-lớp--5959-pass)
  - [7. Chi tiết kiểm thử Sprint 3 — Biểu phí, Tính phí tự động \& Gạch nợ (`US-005` → `US-007`)](#7-chi-tiết-kiểm-thử-sprint-3--biểu-phí-tính-phí-tự-động--gạch-nợ-us-005--us-007)
    - [7.1. Danh mục lớp kiểm thử Sprint 3 (12 lớp — 150/150 PASS)](#71-danh-mục-lớp-kiểm-thử-sprint-3-12-lớp--150150-pass)
  - [8. Chi tiết kiểm thử Sprint 4 — Quỹ tự nguyện, Báo cáo tài chính \& Public Mode (`US-008` → `US-011`)](#8-chi-tiết-kiểm-thử-sprint-4--quỹ-tự-nguyện-báo-cáo-tài-chính--public-mode-us-008--us-011)
    - [8.1. Danh mục lớp kiểm thử Sprint 4 (10 lớp — 170/170 PASS)](#81-danh-mục-lớp-kiểm-thử-sprint-4-10-lớp--170170-pass)
  - [9. Tách bạch trạng thái nghiệm thu \& Giới hạn kiểm thử](#9-tách-bạch-trạng-thái-nghiệm-thu--giới-hạn-kiểm-thử)

---

## 1. Tổng quan phát hành v1.0 & Đối chiếu tiêu chí chất lượng

### 1.1. Đối chiếu tiêu chí kiểm thử phát hành v1.0

| Tiêu chí chất lượng phát hành v1.0 | Trạng thái cục bộ | Bằng chứng thực thi (`2026-12-23 13:52:19 +07:00`) |
|---|:---:|---|
| Phủ kiểm thử tự động toàn bộ 4 phân hệ nghiệp vụ (`US-001` → `US-011`, `US-SEC-01`, `US-SEC-02`) trên các tầng Unit, Service, Controller/MockMvc và DB. | **Đạt** | **44** lớp kiểm thử với **539 / 539 PASS** (`0 Failures`, `0 Errors`, `0 Skipped`), bao phủ đồng bộ từ hạ tầng, xác thực, cư dân, thu phí bắt buộc đến quỹ tự nguyện và báo cáo tài chính. |
| Chạy `.\mvnw.cmd --batch-mode --no-transfer-progress clean verify -Psprint1-quality` trên toàn bộ mã nguồn v1.0 đạt `BUILD SUCCESS`, JaCoCo `Service + Controller >= 85%`. | **Đạt** | **BUILD SUCCESS**; JaCoCo gộp `Service + Controller` (44 lớp) đạt **`93.10%`** (`2,579 / 2,770` dòng `>= 85%`). |
| Chạy lại toàn bộ bộ kiểm thử trên PostgreSQL thật (`Sprint1PostgresTest`, `PaymentConcurrencyPostgresTest`, `VoluntaryFundPostgresTest`). | **Đạt** | **8 / 8 PASS** trên schema PostgreSQL 14 bảng với role `bluemoon_app`, xác nhận toàn vẹn đồng thời, khóa lạc quan `@Version`, quyền append-only và truy vấn lọc có tham số `null`. |

### 1.2. Tổng hợp kết quả kiểm thử xuyên suốt 4 Sprint

| Chặng | Phạm vi nghiệp vụ & User Stories | Số lớp test | Tổng lượt chạy | Pass | Fail / Error | Skip |
|---|---|---:|---:|---:|---:|---:|
| **Sprint 1** | Hạ tầng H2/PG, Đăng nhập CFG, Căn hộ Decision Table, Bảo mật & Chủ hộ (`US-001`, `US-SEC-01/02`, `NFR-02`) | 15 | 158 | **158** | 0 | 0 |
| **Sprint 2** | Quản lý Cư dân, Luật Cư trú, Tài liệu đính kèm, Lọc & Xuất Excel/PDF (`US-002`, `US-003`, `US-004`, `NFR-02`) | 7 | 59 | **59** | 0 | 0 |
| **Sprint 3** | Biểu phí TT 02/2016, Lập bảng kê `BigDecimal`, Gạch nợ `@Version` & RBAC Thủ quỹ (`US-005`, `US-006`, `US-007`) | 12 | 152 | **152** | 0 | 0 |
| **Sprint 4** | Quỹ tự nguyện `0 VNĐ` (NĐ 93/2021), Báo cáo công nợ & Public Mode (NĐ 13/2023) (`US-008` → `US-011`) | 10 | 170 | **170** | 0 | 0 |
| **Tổng v1.0** | **Toàn bộ hệ thống BlueMoon BFMS v1.0 (H2 + Mockito + MockMvc + PostgreSQL thật)** | **44** | **539** | **539** | **0** | **0** |

> *Ghi chú phân bổ:* Lớp `ReceiptPdfServiceTest` (10/10 PASS) kiểm thử cả phiếu thu phí bắt buộc, phiếu xác nhận ủng hộ tự nguyện / kiểm tra XOR chéo loại và định dạng số tiền thập phân, được tính 1 lần ở dòng Sprint 3 để tổng số lớp và lượt chạy không bị đếm trùng.

---

## 2. Kết quả Quality Gate cuối (`-Psprint1-quality`) & Độ bao phủ JaCoCo v1.0

### 2.1. Lệnh kiểm chứng thực thi

```cmd
.\mvnw.cmd --batch-mode --no-transfer-progress clean verify -Psprint1-quality
```

- **Môi trường:** JDK `25.0.5+8-LTS`, Spring Boot `3.5.16`, Surefire `3.0.2`, kèm biến môi trường `BLUEMOON_PG_TEST_URL` trỏ tới CSDL PostgreSQL cô lập (role `bluemoon_app`) để kích hoạt toàn bộ 3 lớp kiểm thử PostgreSQL trong cùng lượt chạy.
- **Kết quả Surefire:** `Tests run: 539, Failures: 0, Errors: 0, Skipped: 0` trên **44** lớp báo cáo (**BUILD SUCCESS**). *(Khi chạy không cấu hình `BLUEMOON_PG_TEST_URL`, 531 ca pass và đúng 8 ca PostgreSQL được bỏ qua có chủ đích.)*

### 2.2. Bảng độ bao phủ JaCoCo toàn bộ mã nguồn v1.0 (`target/site/jacoco/jacoco.csv`)

| Gói / Lớp trọng tâm | Line Covered / Total | Line Coverage | Branch Covered / Total |
|---|---:|---:|---:|
| **`com.bluemoon.bfms.service` (toàn gói — 32 lớp)** | **2,017 / 2,104** | **95.87%** | **785 / 976** (`80.43%`) |
| — `ApartmentService` *(Sprint 1)* | `96 / 97` | **98.97%** | `52 / 60` (`86.67%`) |
| — `HouseholdHeadService` *(Sprint 1)* | `94 / 98` | **95.92%** | `52 / 62` (`83.87%`) |
| — `AuthService` *(Sprint 1)* | `70 / 74` | **94.59%** | `41 / 48` (`85.42%`) |
| — `HouseholdDetailsService` *(Sprint 1)* | `28 / 30` | **93.33%** | `13 / 16` (`81.25%`) |
| — `UserService` *(Sprint 1)* | `87 / 99` | **87.88%** | `36 / 60` (`60.00%`) |
| — `ApartmentAccessService` *(Sprint 1)* | `9 / 9` | **100.00%** | `0 / 0` |
| — `ResidentService` *(Sprint 2)* | `243 / 251` | **96.81%** | `94 / 124` (`75.81%`) |
| — `ResidentReportService` *(Sprint 2)* | `142 / 152` | **93.42%** | `36 / 47` (`76.60%`) |
| — `ResidentDocumentService` *(Sprint 2)* | `100 / 115` | **86.96%** | `84 / 141` (`59.57%`) |
| — `BillingService` *(Sprint 3)* | `106 / 106` | **100.00%** | `36 / 36` (`100.00%`) |
| — `PaymentService` *(Sprint 3)* | `57 / 57` | **100.00%** | `40 / 40` (`100.00%`) |
| — `FeeTypeService` *(Sprint 3)* | `106 / 108` | **98.15%** | `50 / 50` (`100.00%`) |
| — `ReceiptPdfService` *(Sprint 3 & 4)* | `109 / 117` | **93.16%** | `23 / 24` (`95.83%`) |
| — `CampaignFundService` *(Sprint 4)* | `57 / 57` | **100.00%** | `18 / 18` (`100.00%`) |
| — `FundContributionService` *(Sprint 4)* | `31 / 31` | **100.00%** | `10 / 10` (`100.00%`) |
| — `FinancialReportService` *(Sprint 4)* | `658 / 679` | **96.91%** | `227 / 248` (`91.53%`) |
| **`com.bluemoon.bfms.controller` (toàn gói — 12 lớp)** | **562 / 666** | **84.38%** | **103 / 181** (`56.91%`) |
| — `CurrentUserModelAdvice` *(Dùng chung)* | `27 / 29` | **93.10%** | `13 / 20` (`65.00%`) |
| — `PortalController` *(Dùng chung)* | `8 / 11` | **72.73%** | `5 / 8` (`62.50%`) |
| — `HouseholdHeadController` *(Sprint 1)* | `46 / 50` | **92.00%** | `14 / 16` (`87.50%`) |
| — `AuthController` *(Sprint 1)* | `22 / 24` | **91.67%** | `3 / 6` (`50.00%`) |
| — `ApartmentController` *(Sprint 1)* | `38 / 42` | **90.48%** | `9 / 14` (`64.29%`) |
| — `AdminController` *(Sprint 1)* | `85 / 108` | **78.70%** | `10 / 14` (`71.43%`) |
| — `ResidentController` *(Sprint 2)* | `111 / 113` | **98.23%** | `14 / 16` (`87.50%`) |
| — `CashierController` *(Sprint 3)* | `42 / 42` | **100.00%** | `12 / 16` (`75.00%`) |
| — `BillingController` *(Sprint 3)* | `33 / 56` | **58.93%** | `8 / 26` (`30.77%`) |
| — `FeeTypeController` *(Sprint 3)* | `4 / 45` | **8.89%** | `0 / 8` (`0.00%`) |
| — `FundController` *(Sprint 4)* | `66 / 66` | **100.00%** | `9 / 10` (`90.00%`) |
| — `ReportController` *(Sprint 4)* | `80 / 80` | **100.00%** | `6 / 8` (`75.00%`) |
| **TỔNG GỘP `Service + Controller` (Quality Gate `>= 85%`)** | **2,579 / 2,770** | **93.10%** | **888 / 1,157** (`76.75%`) |

> *Ghi chú phạm vi đo:* Theo quy ước dự án (`pom.xml`, profile `-Psprint1-quality`), ngưỡng nghiệm thu là Line Coverage gộp trên hai gói `com.bluemoon.bfms.service` và `com.bluemoon.bfms.controller` `>= 85%`.

---

## 3. Kiểm thử tích hợp & cạnh tranh trên PostgreSQL thật

Toàn bộ các lớp kiểm thử yêu cầu PostgreSQL thật (kích hoạt qua biến môi trường `BLUEMOON_PG_TEST_URL`, kết nối bằng role `bluemoon_app`, cấu hình `ddl-auto=validate`, không bọc `@Transactional` ở phương thức test để ép transaction độc lập) đều đạt 100% trên schema 14 bảng đầy đủ của v1.0:

| Lớp kiểm thử PostgreSQL | Sprint | Số ca | Kết quả | Thời gian | Nội dung đã xác minh trên PostgreSQL thật |
|---|:---:|---:|:---:|---:|---|
| `Sprint1PostgresTest` | S1 | 2 | **2/2 PASS** | `0.229 s` | (1) Đua tạo trùng số phòng bị chặn bởi `apartments_room_number_key` (`SQLState 23505`), chỉ giữ đúng 1 phòng.<br>(2) Đua gán/thay chủ hộ giữ đúng 1 hộ `ACTIVE` và lịch sử hợp lệ. |
| `PaymentConcurrencyPostgresTest` | S3 | 4 | **4/4 PASS** | `1.771 s` | (1) `CyclicBarrier` ép 2 luồng đua gạch nợ 1 hóa đơn → đúng 1 thắng, 1 `ObjectOptimisticLockingFailureException`, đúng 1 `Receipt`.<br>(2) Lặp đua 5 hóa đơn liên tiếp giữa Thủ quỹ và Kế toán đều nhất quán.<br>(3) Chặn gạch nợ lại hóa đơn `PAID` ở cả version cũ và hiện tại.<br>(4) Xác minh `CHECK` XOR, `DECIMAL(12,2)` và quyền `bluemoon_app` chặn `UPDATE`/`DELETE` trên `receipts` (`SQLState 42501`). |
| `VoluntaryFundPostgresTest` | S4 | 2 | **2/2 PASS** | `0.202 s` | (1) Truy vấn lọc báo cáo quỹ với các tham số `null` chạy sạch trên PostgreSQL + Hibernate 6 (không lỗi typed-null).<br>(2) Xác minh `CHECK (amount >= 0)`, ghi nhận `0.00 VNĐ` không lọt báo cáo nợ `US-011`, `CHECK` XOR `receipts`, và quyền append-only `bluemoon_app`. |
| **Tổng PostgreSQL thật** | — | **8** | **8/8 PASS** | **2.202 s** | **0 Failures, 0 Errors, 0 Skipped** |

> **Phân biệt H2 vs PostgreSQL:** Các bộ kiểm thử H2/Mockito/MockMvc (531 ca) chứng minh logic nghiệp vụ, `SecurityFilterChain`, RBAC, CSRF, binding DTO, Thymeleaf và xuất `.xlsx`/`.pdf` cô lập; còn các ràng buộc DDL, `CHECK`, partial unique index, advisory lock, `@Version` optimistic locking thật, quyền `bluemoon_app` và truy vấn tham số `null` được xác minh riêng bằng 8 ca trên PostgreSQL thật. *(Các kiểm thử Testcontainers `-Ppostgres-it` như `FixtureSmokeIT` 10/10 và `PaymentConcurrencyPostgresIT` 1/1 đã được xác minh riêng ở các chặng trước và không nằm trong lệnh `-Psprint1-quality` mặc định lần này.)*

---

## 4. Ma trận truy vết (Traceability) & Kiểm chứng 4 Bất biến nghiệp vụ

### 4.1. Ma trận truy vết User Stories (`US-001` → `US-011`, `US-SEC-01/02`, `NFR-02`)

| Mã yêu cầu | Sprint | Mô tả ngắn gọn | Các lớp kiểm thử đại diện | Kết quả |
|---|:---:|---|---|:---:|
| `US-SEC-01` / `NFR-02` | S1–S4 | RBAC (Admin, Kế toán, Thủ quỹ, Cư dân), CSRF, chặn tài khoản bị khóa/hạ quyền | `SecurityControllerTest`, `ResidentWebTest`, `CashierControllerTest`, `FundControllerTest`, `ReportControllerTest` | **PASS** |
| `US-SEC-02` / `NFR-02` | S1 | Đăng nhập CFG Basis Path, khóa 15 phút sau 5 lần sai, ưu tiên `DISABLED` | `AuthServiceBasisPathTest`, `AuthServiceTest`, `UserServiceTest`, `AdminControllerTest` | **PASS** |
| `US-001` | S1 | Quản lý căn hộ (Decision Table), diện tích `> 0`, hồ sơ & lịch sử chủ hộ | `ApartmentServiceTest`, `ApartmentControllerTest`, `HouseholdHeadWebTest`, `ApartmentCreationTransactionTest`, `Sprint1PostgresTest` | **PASS** |
| `US-002` | S2 | Quản lý nhân khẩu, chuẩn hóa & kiểm tra CCCD 12 số duy nhất toàn cục | `ResidentServiceTest`, `ResidentWebTest`, `ResidentControllerTest` | **PASS** |
| `US-003` | S2 | Trạng thái cư trú (`Thường trú`/`Tạm trú`/`Tạm vắng`) & tài liệu đính kèm chống IDOR | `ResidentServiceTest`, `ResidentDocumentServiceTest`, `ResidentWebTest`, `ResidentSecurityWebTest` | **PASS** |
| `US-004` | S2 | Lọc cư dân đa tiêu chí & xuất danh sách Excel/PDF | `ResidentReportServiceTest`, `ResidentWebTest`, `ResidentControllerTest` | **PASS** |
| `US-005` | S3 | Cấu hình biểu phí bắt buộc theo TT 02/2016/TT-BXD & `revision` | `FeeTypeServiceTest`, `MandatoryFeeModelValidationTest` | **PASS** |
| `US-006` | S3 | Lập bảng kê tự động `BigDecimal`, chống trùng kỳ & cảnh báo diện tích | `BillingServiceTest`, `BillingConcurrencyTest`, `web.BillingControllerTest`, `MandatoryFeeRepositoryTest` | **PASS** |
| `US-007` | S3 | Thu phí tại quầy, gạch nợ `@Version`, xuất phiếu thu PDF & RBAC Thủ quỹ | `PaymentServiceTest`, `ReceiptPdfServiceTest`, `CashierControllerTest`, `web.CashierControllerTest`, `PaymentConcurrencyPostgresTest` | **PASS** |
| `US-008` | S4 | Quản lý đợt vận động quỹ tự nguyện (tạo, sửa, cảnh báo quá hạn, đóng/mở) | `CampaignFundServiceTest`, `FundControllerTest` | **PASS** |
| `US-009` | S4 | Ghi nhận đóng góp tự nguyện (`>= 0` VNĐ), không nhân `m²`, phiếu xác nhận PDF riêng | `FundContributionServiceTest`, `ReceiptPdfServiceTest`, `FundControllerTest`, `VoluntaryFundInvariantTest`, `VoluntaryFundPostgresTest` | **PASS** |
| `US-010` | S4 | Báo cáo quỹ tự nguyện, Public Mode che PII (NĐ 13/2023) & xuất Excel/PDF | `FinancialReportServiceTest`, `ReportControllerTest`, `web.ReportControllerTest`, `VoluntaryFundInvariantTest`, `VoluntaryFundPostgresTest` | **PASS** |
| `US-011` | S4 | Báo cáo công nợ phí bắt buộc, tra cứu chính xác mã căn, tách biệt quỹ tự nguyện | `FinancialReportServiceTest`, `ReportControllerTest`, `VoluntaryFundInvariantTest` | **PASS** |

### 4.2. Xác nhận 4 Bất biến nghiệp vụ bắt buộc

| # | Bất biến nghiệp vụ & Căn cứ pháp lý | Bằng chứng kiểm thử | Kết quả |
|---:|---|---|:---:|
| **1** | **Tách biệt tuyệt đối Quỹ tự nguyện** *(NĐ 93/2021/NĐ-CP)*: cho phép `0 VNĐ`, không nhân `m²`, không gộp nợ bắt buộc, không phạt, biên lai `VOLUNTARY_FUND` tách biệt (`invoice_id = NULL`). | `FundContributionServiceTest` (54/54), `VoluntaryFundInvariantTest` (3/3), `VoluntaryFundPostgresTest` (2/2), `ReceiptPdfServiceTest` (10/10), `FundControllerTest` (44/44), `ReportControllerTest` (23/23). | **Đạt** |
| **2** | **Phí bắt buộc & Chính xác tài chính** *(TT 02/2016/TT-BXD)*: Phí DV `2,500–16,500`, Phí QL `>= 7,000` VNĐ/`m²`/tháng, diện tích `> 0`, `BigDecimal` `DECIMAL(12,2)`, `@Transactional` + `@Version`. | `FeeTypeServiceTest` (40/40), `BillingServiceTest` (31/31), `PaymentServiceTest` (32/32), `PaymentConcurrencyPostgresTest` (4/4). | **Đạt** |
| **3** | **Tuân thủ Luật Cư trú 2020**: phân loại `Thường trú`/`Tạm trú`/`Tạm vắng`, bắt buộc khoảng ngày hợp lệ cho `Tạm trú`/`Tạm vắng`, CCCD 12 số duy nhất toàn cục. | `ResidentServiceTest` (13/13), `ResidentWebTest` (16/16), `ResidentControllerTest` (14/14). | **Đạt** |
| **4** | **Bảo vệ dữ liệu cá nhân** *(NĐ 13/2023/NĐ-CP)*: Public Mode ẩn CCCD/SĐT/mã phiếu trên HTML, Excel và PDF đa trang (kể cả hộ cũ `MOVED_OUT`, căn trống, `notes` chứa PII), header `Cache-Control: no-store`. | `FinancialReportServiceTest` (24/24), `ReportControllerTest` (23/23), `VoluntaryFundInvariantTest` (3/3). | **Đạt** |

---

## 5. Chi tiết kiểm thử Sprint 1 — Nền tảng, Xác thực, Căn hộ & Chủ hộ

### 5.1. Danh mục lớp kiểm thử Sprint 1 (15 lớp — 158/158 PASS)

| Lớp kiểm thử | Loại / Môi trường | Số ca | Kết quả |
|---|---|---:|:---:|
| `BlueMoonBfmsApplicationTest` | Integration (Spring Boot + H2) | 1 | **1/1 PASS** |
| `TestEnvironmentSmokeTest` | Smoke test (H2) | 3 | **3/3 PASS** |
| `fixture.H2FixturesTest` | Fixture test (H2) | 9 | **9/9 PASS** |
| `model.ModelValidationTest` | Unit validation | 2 | **2/2 PASS** |
| `service.AuthServiceBasisPathTest` | Unit test (Mockito — CFG Basis Path) | 21 | **21/21 PASS** |
| `service.AuthServiceTest` | Unit test (Mockito) | 7 | **7/7 PASS** |
| `service.UserServiceTest` | Unit test (Mockito) | 6 | **6/6 PASS** |
| `service.ApartmentServiceTest` | Unit test (Mockito — Decision Table) | 26 | **26/26 PASS** |
| `service.ApartmentCreationTransactionTest` | Integration (`@Transactional` rollback — H2) | 5 | **5/5 PASS** |
| `controller.AdminControllerTest` | Unit test (Mockito) | 5 | **5/5 PASS** |
| `controller.CurrentUserModelAdviceTest` | Unit test (Mockito) | 3 | **3/3 PASS** |
| `web.SecurityControllerTest` | Integration (MockMvc + Spring Security + H2) | 33 | **33/33 PASS** |
| `web.ApartmentControllerTest` | Integration (MockMvc + H2) | 12 | **12/12 PASS** |
| `web.HouseholdHeadWebTest` | Integration (MockMvc + H2) | 23 | **23/23 PASS** |
| `service.Sprint1PostgresTest` | Concurrency / Integrity (PostgreSQL thật) | 2 | **2/2 PASS** |
| **Tổng Sprint 1** | — | **158** | **158/158 PASS** |

<details>
<summary>Xem chi tiết phạm vi kiểm thử Sprint 1 (158/158 PASS)</summary>

- **Hạ tầng kiểm thử, Validation & Fixture (`BlueMoonBfmsApplicationTest`, `TestEnvironmentSmokeTest`, `H2FixturesTest`, `ModelValidationTest` — 15/15 PASS):** Khởi động Spring context độc lập trên H2 (`MODE=PostgreSQL`), khởi tạo dữ liệu mẫu (`Person`, `User`, `Apartment`, `Household`, `Resident`), kiểm tra ràng buộc model nền và tính cô lập transaction.
- **Đăng nhập theo CFG Basis Path (`AuthServiceBasisPathTest`, `AuthServiceTest` — 28/28 PASS):** Đồ thị CFG chốt từ mã thật của `AuthService.authenticate` ($N=20, E=27, V(G)=9$; mức tách short-circuit $N=22, E=31, V(G)=11$) đạt **100%** line và branch cho `authenticate()`. Phủ đủ 9 Basis Path + 9 ca biên: username rỗng/null, không tồn tại, tài khoản bị vô hiệu hóa (`DISABLED` ưu tiên trước khóa), đang khóa, đúng mốc hết khóa (`now == lockedUntil`), sai 4 lần rồi đúng, sai lần thứ 5 khóa 15 phút, mật khẩu `null`, IP vượt 50 ký tự và đổi mật khẩu.
- **Quản lý căn hộ theo Bảng quyết định (`ApartmentServiceTest`, `ApartmentControllerTest` — 38/38 PASS):** Tham số hóa 13 dòng bảng quyết định kiểm tra mã phòng, tầng `1–30`, diện tích thông thủy `> 0`, loại căn hộ (`KIOT`/`COMMERCIAL`/`RESIDENTIAL`/`PENTHOUSE`), chặn trùng số phòng và chặn binding enum ngoài danh mục ở tầng Controller.
- **Bảo mật, Tài khoản & Chủ hộ (`SecurityControllerTest`, `UserServiceTest`, `AdminControllerTest`, `CurrentUserModelAdviceTest`, `HouseholdHeadWebTest`, `ApartmentCreationTransactionTest`, `Sprint1PostgresTest` — 77/77 PASS):** Phủ login/logout, CSRF, RBAC đa vai trò, nạp thông tin người dùng hiện tại lên view, quản trị tài khoản BQT, gán/thay chủ hộ kèm lưu lịch sử `HouseholdHeadHistory`, rollback giao dịch khi ghi audit lỗi và kiểm thử đua đồng thời trên PostgreSQL thật.

</details>

---

## 6. Chi tiết kiểm thử Sprint 2 — Phân hệ Cư dân (`US-002`, `US-003`, `US-004`)

### 6.1. Danh mục lớp kiểm thử Sprint 2 (7 lớp — 59/59 PASS)

| Lớp kiểm thử | Loại / Môi trường | Số ca | Kết quả |
|---|---|---:|:---:|
| `web.ResidentWebTest` | Integration (MockMvc + H2 + `@TempDir`) | 16 | **16/16 PASS** |
| `web.ResidentSecurityWebTest` | Integration (Spring Security + H2) | 5 | **5/5 PASS** |
| `web.ResidentUploadLimitWebTest` | Integration (Upload Filter + H2) | 1 | **1/1 PASS** |
| `controller.ResidentControllerTest` | Unit test (Mockito) | 14 | **14/14 PASS** |
| `service.ResidentServiceTest` | Unit test (Mockito) | 13 | **13/13 PASS** |
| `service.ResidentDocumentServiceTest` | Unit test (Mockito + `@TempDir`) | 6 | **6/6 PASS** |
| `service.ResidentReportServiceTest` | Unit test (Mockito + POI + OpenPDF) | 4 | **4/4 PASS** |
| **Tổng Sprint 2** | — | **59** | **59/59 PASS** |

<details>
<summary>Xem chi tiết phạm vi kiểm thử Sprint 2 (59/59 PASS)</summary>

- **Luồng web & Bảo mật cư dân (`ResidentWebTest`, `ResidentSecurityWebTest`, `ResidentUploadLimitWebTest`, `ResidentControllerTest` — 36/36 PASS):** RBAC (`ROLE_ADMIN`/`ROLE_ACCOUNTANT` truy cập hợp lệ; `ROLE_CASHIER`/`ROLE_RESIDENT`/tài khoản bị khóa bị chặn `403`; anonymous chuyển hướng `/login`), chặn thiếu CSRF (`403`) trên POST/multipart, tạo/sửa nhân khẩu kèm ghi `AuditLog`, chặn trùng CCCD toàn cục giữa các căn hộ, chặn đổi `apartmentId` trực tiếp, kiểm soát vượt giới hạn upload `5 MiB / 6 MiB` qua `ResidentUploadLimitFilter`, tải về (`attachment`) & xem trước (`inline`) và chặn IDOR chéo cư dân.
- **Nghiệp vụ nhân khẩu & Luật Cư trú (`ResidentServiceTest` — 13/13 PASS):** Tính nhóm tuổi (`CHILDREN`/`WORKING_AGE`/`ELDERLY`), bảo vệ vai trò chủ hộ `HEAD`, cho phép trẻ em chưa có CCCD/SĐT, tái sử dụng `Person` gắn tài khoản, kiểm tra bắt buộc khoảng ngày hợp lệ cho `TAM_TRU`/`TAM_VANG` (chấp nhận cùng ngày, chặn `endDate < startDate`), tự xóa khoảng ngày khi chuyển về `THUONG_TRU`, chuẩn hóa bộ lọc & chặn khoảng tầng ngược.
- **Tệp đính kèm & Xuất báo cáo hành chính (`ResidentDocumentServiceTest`, `ResidentReportServiceTest` — 10/10 PASS):** Upload PDF đúng biên `5,242,880` bytes, làm sạch path traversal, kiểm tra magic bytes JPEG/PNG/WEBP/PDF, chặn `.exe`/PDF giả mạo HTML/`> 5MB`, dọn tệp vật lý khi lưu DB thất bại, chặn IP `> 50` ký tự; xuất Excel 6 cột hành chính và PDF tiếng Việt OpenPDF (kể cả danh sách rỗng và hồ sơ thiếu ngày sinh/CCCD).

</details>

---

## 7. Chi tiết kiểm thử Sprint 3 — Biểu phí, Tính phí tự động & Gạch nợ (`US-005` → `US-007`)

### 7.1. Danh mục lớp kiểm thử Sprint 3 (12 lớp — 152/152 PASS)

| Lớp kiểm thử | Loại / Môi trường | Số ca | Kết quả |
|---|---|---:|:---:|
| `model.MandatoryFeeModelValidationTest` | Unit validation | 4 | **4/4 PASS** |
| `repository.MandatoryFeeRepositoryTest` | Integration (JPA / H2) | 1 | **1/1 PASS** |
| `service.FeeTypeServiceTest` | Unit test (Mockito) | 40 | **40/40 PASS** |
| `service.BillingServiceTest` | Unit test (Mockito) | 31 | **31/31 PASS** |
| `service.BillingConcurrencyTest` | Concurrency (H2) | 1 | **1/1 PASS** |
| `web.BillingControllerTest` | Integration (MockMvc + H2) | 2 | **2/2 PASS** |
| `service.PaymentServiceTest` | Unit test (Mockito) | 32 | **32/32 PASS** |
| `service.ReceiptPdfServiceTest` | Unit test (Mockito + OpenPDF) | 10 | **10/10 PASS** |
| `controller.CashierControllerTest` | Integration (MockMvc + Security + H2) | 24 | **24/24 PASS** |
| `controller.CashierPaymentViewTest` | Integration (MockMvc + Thymeleaf + H2) | 1 | **1/1 PASS** |
| `web.CashierControllerTest` | Integration (MockMvc + H2) | 2 | **2/2 PASS** |
| `service.PaymentConcurrencyPostgresTest` | Concurrency / Integrity (PostgreSQL thật) | 4 | **4/4 PASS** |
| **Tổng Sprint 3** | — | **152** | **152/152 PASS** |

<details>
<summary>Xem chi tiết phạm vi kiểm thử Sprint 3 (152/152 PASS)</summary>

- **Biểu phí bắt buộc (`FeeTypeServiceTest`, `MandatoryFeeModelValidationTest` — 44/44 PASS):** Tham số hóa kiểm tra đầy đủ 6 biên đơn giá TT 02/2016/TT-BXD (`2,499.99`, `2,500.00`, `16,500.00`, `16,500.01` cho Phí dịch vụ; `6,999.99`, `7,000.00` cho Phí quản lý), biên `DECIMAL(12,2)`, `scale > 2`, đơn giá `null`/âm, trùng `feeCode` sau chuẩn hóa, kiểm soát `revision` SHA-256 chống ghi đè cũ, bật/tắt `setActive` và fail-fast `actorId`.
- **Lập bảng kê tự động (`BillingServiceTest`, `BillingConcurrencyTest`, `web.BillingControllerTest`, `MandatoryFeeRepositoryTest` — 35/35 PASS):** Phép nhân `BigDecimal` làm tròn `RoundingMode.HALF_UP` (scale = 2), biên diện tích `0.01 m²`, chỉ tính biểu phí đang hoạt động, chống lập trùng hóa đơn cùng kỳ (idempotent), hạn nộp cuối tháng thường & năm nhuận, cảnh báo căn hộ diện tích `<= 0` hoặc vượt `MAX_INVOICE_AMOUNT`, kiểm tra đồng thời và render màn hình bảng kê.
- **Thu phí tại quầy, Phiếu thu PDF & Cạnh tranh `@Version` (`PaymentServiceTest`, `ReceiptPdfServiceTest`, `CashierControllerTest`, `CashierPaymentViewTest`, `web.CashierControllerTest`, `PaymentConcurrencyPostgresTest` — 73/73 PASS):** Gạch nợ `CASH`/`BANK_TRANSFER`, cập nhật `PAID` + `flush()` trước khi tạo `Receipt(MANDATORY_FEE)`, chặn hóa đơn đã `PAID` hoặc sai `expectedVersion` (`409 Conflict` / `ObjectOptimisticLockingFailureException`), render màn hình quầy thu, xuất PDF phiếu thu bắt buộc & phiếu ủng hộ tự nguyện (gồm định dạng tiền thập phân, khối chữ ký và kiểm tra XOR chéo loại), RBAC `ROLE_CASHIER` bị chặn `403` trên `/admin/users` và toàn bộ `/admin/**`, CSRF, và đua 2 luồng gạch nợ trên PostgreSQL thật.

</details>

---

## 8. Chi tiết kiểm thử Sprint 4 — Quỹ tự nguyện, Báo cáo tài chính & Public Mode (`US-008` → `US-011`)

### 8.1. Danh mục lớp kiểm thử Sprint 4 (10 lớp — 170/170 PASS)

| Lớp kiểm thử | Loại / Môi trường | Số ca | Kết quả |
|---|---|---:|:---:|
| `service.FundContributionServiceTest` | Unit test (Mockito) | 54 | **54/54 PASS** |
| `service.CampaignFundServiceTest` | Unit test (Mockito) | 12 | **12/12 PASS** |
| `service.FinancialReportServiceTest` | Unit test (Mockito + POI + OpenPDF) | 24 | **24/24 PASS** |
| `service.VoluntaryFundInvariantTest` | Integration liên-service (H2) | 3 | **3/3 PASS** |
| `service.VoluntaryFundTransactionRollbackTest` | Integration (`@Transactional` rollback — H2) | 2 | **2/2 PASS** |
| `service.VoluntaryFundPostgresTest` | Integrity / Query (PostgreSQL thật) | 2 | **2/2 PASS** |
| `controller.FundControllerTest` | Integration (MockMvc + Security + CSRF + H2) | 44 | **44/44 PASS** |
| `controller.ReportControllerTest` | Integration (MockMvc + Security + H2) | 23 | **23/23 PASS** |
| `web.FundWorkflowTest` | Integration (MockMvc + H2) | 2 | **2/2 PASS** |
| `web.ReportControllerTest` | Integration (MockMvc + H2) | 4 | **4/4 PASS** |
| **Tổng Sprint 4** | — | **170** | **170/170 PASS** |

<details>
<summary>Xem chi tiết phạm vi kiểm thử Sprint 4 (170/170 PASS)</summary>

- **Quản lý đợt vận động & Ghi nhận đóng góp tự nguyện (`CampaignFundServiceTest`, `FundContributionServiceTest`, `FundControllerTest`, `FundWorkflowTest` — 112/112 PASS):**
  - Vòng đời quỹ (`ADMIN`/`ACCOUNTANT`): tạo, sửa, hiển thị cảnh báo quá hạn, đóng/mở quỹ (`ACTIVE` ↔ `CLOSED`), sửa quỹ `CLOSED` giữ nguyên trạng thái & `fundCode`, idempotency audit khi đổi trạng thái lặp.
  - Bất biến tự nguyện (`0 VNĐ` / `0.00 VNĐ`): ghi nhận hợp lệ trên căn Penthouse `220 m²` không nhân diện tích, hỗ trợ `CASH`/`BANK_TRANSFER`, khóa ghi `PESSIMISTIC_WRITE` trước khi lưu, chặn thu tiền vào quỹ đã `CLOSED`, xuất & tải phiếu xác nhận PDF tách biệt (`Cache-Control: no-store`, không chứa `"m²"` hay `"nợ phí"`).
  - Kiểm soát đầu vào & bảo mật: chặn số tiền âm/`scale > 2`/tràn `DECIMAL(12,2)`, chặn chuỗi khoảng trắng Unicode (`\u2000\u3000\u00A0`), chặn IP `> 50` ký tự, xử lý tìm kiếm ký tự SQL wildcard (`%`, `_`) theo nghĩa đen, hiển thị đầy đủ thông báo lỗi khi từ khóa tra cứu trống/không khớp, chặn CSRF thiếu, escape XSS, ma trận RBAC đầy đủ và chặn `403` với tài khoản bị khóa/hạ quyền kể cả khi gửi form lỗi.
- **Báo cáo tài chính, Công nợ & Public Mode (`FinancialReportServiceTest`, `ReportControllerTest`, `web.ReportControllerTest` — 51/51 PASS):**
  - Public Mode (NĐ 13/2023): xác minh HTML (5 cột tối giản), Excel (`.xlsx`) và PDF đa trang (`>= 45` dòng, quét trang `1..N`) không rò rỉ CCCD, SĐT, mã biên lai từ hộ hiện tại, hộ cũ `MOVED_OUT`, căn trống `VACANT` hay `notes`; link xuất Excel/PDF đồng bộ đủ tham số lọc; mọi phản hồi xuất file gắn `Cache-Control: no-store`.
  - Báo cáo công nợ (`US-011`): tách biệt hoàn toàn quỹ tự nguyện khỏi danh sách nợ bắt buộc, tra cứu chính xác mã căn (không kéo nhầm mã căn tiền tố như `P.1204` vs `P.12040`), phân loại `PAID`/`Quá hạn`/`Chưa đến hạn`, xử lý wildcard `%`/`_`, và không hiển thị thông báo rỗng hay tiêu đề `null` khi kỳ thu sai.
  - Chính xác số học & an toàn dữ liệu: đối soát tổng tiền thập phân (`100,000.40 × 2 = 200,000.80`) khớp 100% trên HTML/Excel/PDF, chống Excel Formula Injection (`=`, `+`, `-`, `@` giữ `CellType.STRING`), xử lý ranh giới múi giờ `+07:00` năm nhuận/cuối năm và báo cáo rỗng không chia cho `0`.
- **Tích hợp xuyên tầng, Rollback ACID & PostgreSQL thật (`VoluntaryFundInvariantTest`, `VoluntaryFundTransactionRollbackTest`, `VoluntaryFundPostgresTest` — 7/7 PASS):** Chứng minh từ ghi nhận `0 VNĐ` đến báo cáo công nợ `US-011` và Public Mode trên cả H2 và PostgreSQL thật, kiểm tra rollback toàn bộ giao dịch khi lưu `Receipt`/`AuditLog` lỗi, cùng truy vấn lọc tham số `null`, `CHECK (amount >= 0)`, `CHECK` XOR `receipts` và quyền append-only của `bluemoon_app`.

</details>

---

## 9. Tách bạch trạng thái nghiệm thu & Giới hạn kiểm thử

1. **Đã thiết kế (`Designed`):** Hoàn tất thiết kế kiểm thử xuyên suốt cả 4 Sprint theo đúng yêu cầu chức năng (`US-001` → `US-011`), yêu cầu bảo mật (`US-SEC-01`, `US-SEC-02`, `NFR-02`) và 4 bất biến nghiệp vụ của hệ thống.
2. **Đã triển khai (`Implemented`):** Hoàn tất **44** lớp kiểm thử tự động trong `src/test/java/com/bluemoon/bfms/**` (Unit Mockito, MockMvc/Spring Security, H2 Transaction/Integration và PostgreSQL Concurrency/Integrity).
3. **Đã thực thi cục bộ (`Executed`):**
   - Lệnh `.\mvnw.cmd --batch-mode --no-transfer-progress clean verify -Psprint1-quality` (có cấu hình `BLUEMOON_PG_TEST_URL` trỏ tới PostgreSQL cô lập): **539 / 539 PASS** (`0 Failures`, `0 Errors`, `0 Skipped` — gồm 531 ca H2/Mockito/MockMvc và 8 ca PostgreSQL thật), JaCoCo gộp `Service + Controller` đạt **`93.10%`** (`2,579 / 2,770` dòng `>= 85%`).
   - Toàn bộ 3 bộ kiểm thử PostgreSQL thật (`Sprint1PostgresTest` `2/2`, `PaymentConcurrencyPostgresTest` `4/4`, `VoluntaryFundPostgresTest` `2/2`) đạt **8 / 8 PASS**.
4. **Chờ nghiệm thu (`Pending Acceptance`):**
   - Chờ **GitHub Actions CI** chạy xanh trên Pull Request — kết quả cục bộ không thay thế bằng chứng CI từ xa.
   - Chờ **review & approve** chéo từ thành viên kỹ thuật theo quy ước repo (không tự phê duyệt).
   - Chờ **tổng hợp bằng chứng UAT thủ công** và xác nhận nghiệm thu nội bộ phát hành v1.0.
5. **Giới hạn & Phạm vi ngoài kiểm thử tự động:**
   - **Ngoài phạm vi v1.0:** Phí gửi xe, thu hộ điện/nước/internet và Cổng cư dân thuộc Roadmap v2.0.
   - **Giới hạn môi trường & thao tác trình duyệt:** Các tình huống giao diện trình duyệt thuần túy (hiển thị trực quan trên trình duyệt thật, thao tác nút Back/Refresh, nhấn gửi lặp nhanh) được kiểm chứng trong pha UAT thủ công; một số nhánh lỗi hiếm tầng hạ tầng (thiếu font đóng gói trong JAR) nằm ngoài cổng tự động.
   - **An toàn dữ liệu:** Toàn bộ dữ liệu kiểm thử là synthetic fixtures; không chứa CCCD/SĐT thật hay thông tin kết nối/mật khẩu CSDL.
