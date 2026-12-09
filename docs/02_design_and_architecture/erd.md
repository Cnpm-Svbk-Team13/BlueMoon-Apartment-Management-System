[🏠 Trang chủ Docs](../README.md) > [Giai đoạn 2: Thiết kế Hệ thống](./README.md) > **erd.md**

---

# MÔ HÌNH THỰC THỂ LIÊN KẾT CHÍNH THỨC (ERD v1.0 — 14 BẢNG)
## Dự án: Hệ thống Quản lý Thu phí và Dân cư Chung cư BlueMoon (BlueMoon BFMS)

**Cập nhật:** 08/12/2026 (`#P08`, `#P09`)  
**Truy vết:** `US-SEC-01/02`, `NFR-02`, `US-001` → `US-011` (`RAW-001` → `RAW-028`)  
**Nguồn DDL chuẩn:** [schema.sql](../../database/schema.sql) | **Migration nâng cấp Sprint 1:** [002_sprint2_3_4_schema.sql](../../database/migrations/002_sprint2_3_4_schema.sql) | **Mốc nền Sprint 1 (7 bảng):** [erd_sprint_1_proposal.md](./erd_sprint_1_proposal.md)

---

## 1. Sơ đồ Quan hệ Thực thể Tổng thể (14 bảng v1.0)

Để dễ quan sát trong VS Code và GitHub, mô hình 14 bảng được tách thành **1 sơ đồ tổng quan kiến trúc** và **2 sơ đồ chi tiết theo phân hệ** (lược các cột `created_at`/`updated_at` lặp lại; danh sách cột đầy đủ xem tại [schema.sql](../../database/schema.sql)).

### 1.1. Tổng quan kiến trúc 14 bảng (Overview)

```mermaid
erDiagram
    PERSONS ||--o| USERS : "tài khoản"
    USERS o|--o{ AUDIT_LOGS : "nhật ký"
    PERSONS ||--o{ HOUSEHOLDS : "chủ hộ"
    PERSONS ||--o| RESIDENTS : "cư trú"

    APARTMENTS ||--o{ HOUSEHOLDS : "gắn hộ"
    HOUSEHOLDS ||--o{ RESIDENTS : "thành viên"
    HOUSEHOLDS ||--o{ HOUSEHOLD_HEAD_HISTORY : "lịch sử chủ hộ"
    RESIDENTS ||--o{ RESIDENT_DOCUMENTS : "giấy tờ"

    APARTMENTS ||--o{ INVOICES : "hóa đơn tháng"
    FEE_TYPES ||--o{ INVOICE_ITEMS : "biểu phí"
    INVOICES ||--o{ INVOICE_ITEMS : "chi tiết"

    APARTMENTS ||--o{ FUND_CONTRIBUTIONS : "ủng hộ quỹ"
    CAMPAIGN_FUNDS ||--o{ FUND_CONTRIBUTIONS : "đợt vận động"

    INVOICES o|--o| RECEIPTS : "phiếu thu (XOR)"
    FUND_CONTRIBUTIONS o|--o| RECEIPTS : "phiếu xác nhận (XOR)"
```

> **Ghi chú:** Các khóa ngoại tác nhân (`*_by_user_id` → `users.id`) và tham chiếu chủ hộ cũ/mới (`previous_head_person_id`, `new_head_person_id` → `persons.id`) được ghi rõ bằng cột `FK` trong hai sơ đồ chi tiết bên dưới để tránh đường nối cắt chéo.

---

### 1.2. Chi tiết Phân hệ Tài khoản, Căn hộ & Nhân khẩu (8 bảng)

```mermaid
erDiagram
    PERSONS {
        bigserial id PK
        varchar full_name
        varchar national_id UK "12 số"
        varchar phone "10 số"
        varchar email "lowercase"
        date date_of_birth
        varchar gender
        date national_id_issue_date "US-002"
        varchar national_id_issue_place "US-002"
    }

    USERS {
        bigserial id PK
        varchar username UK "lowercase"
        varchar password_hash "BCrypt"
        bigint person_id FK,UK
        varchar role "4 roles"
        integer failed_attempts
        timestamptz locked_until
        boolean is_active
    }

    AUDIT_LOGS {
        bigserial id PK
        bigint user_id FK
        varchar action
        varchar entity_name
        bigint entity_id
        text details
        varchar ip_address
        timestamptz created_at "append-only"
    }

    APARTMENTS {
        bigserial id PK
        varchar room_number UK "uppercase"
        integer floor_number "1..30"
        decimal area_sqm "> 0"
        varchar apartment_type "4 loại"
        varchar status "VACANT|OCCUPIED"
        text description
    }

    HOUSEHOLDS {
        bigserial id PK
        bigint apartment_id FK "1 ACTIVE/căn"
        bigint head_person_id FK
        varchar registration_code UK "uppercase"
        date moved_in_date
        date moved_out_date
        varchar status
    }

    RESIDENTS {
        bigserial id PK
        bigint person_id FK,UK
        bigint household_id FK
        varchar relationship_with_head "6 mã chuẩn"
        varchar residence_status "3 trạng thái"
        date start_date
        date end_date
        text notes
    }

    RESIDENT_DOCUMENTS {
        bigserial id PK
        bigint resident_id FK
        varchar document_type
        varchar original_filename
        varchar stored_filename UK "UUID"
        varchar content_type "ảnh|PDF"
        bigint file_size_bytes "<= 5MB"
        bigint uploaded_by_user_id FK "users.id"
        timestamptz uploaded_at
    }

    HOUSEHOLD_HEAD_HISTORY {
        bigserial id PK
        bigint household_id FK
        bigint previous_head_person_id FK "persons.id"
        bigint new_head_person_id FK "persons.id"
        jsonb previous_snapshot "JSONB"
        jsonb new_snapshot "JSONB"
        timestamptz changed_at
        bigint changed_by_user_id FK "users.id"
    }

    PERSONS ||--o| USERS : "có tài khoản"
    USERS o|--o{ AUDIT_LOGS : "ghi nhật ký"
    APARTMENTS ||--o{ HOUSEHOLDS : "gắn hộ (1 ACTIVE)"
    PERSONS ||--o{ HOUSEHOLDS : "là chủ hộ"
    HOUSEHOLDS ||--o{ RESIDENTS : "có nhân khẩu"
    PERSONS ||--o| RESIDENTS : "cư trú hiện tại"
    RESIDENTS ||--o{ RESIDENT_DOCUMENTS : "đính kèm <= 5MB"
    HOUSEHOLDS ||--o{ HOUSEHOLD_HEAD_HISTORY : "lịch sử chủ hộ"
```

---

### 1.3. Chi tiết Phân hệ Tài chính: Phí bắt buộc, Quỹ tự nguyện & Biên lai XOR (7 bảng)

```mermaid
erDiagram
    APARTMENTS {
        bigserial id PK
        varchar room_number UK "uppercase"
        integer floor_number "1..30"
        decimal area_sqm "> 0"
    }

    FEE_TYPES {
        bigserial id PK
        varchar fee_code UK "uppercase"
        varchar fee_name
        varchar category "TT 02/2016"
        decimal unit_price "DV 2.5k..16.5k | QL >= 7k"
        varchar calculation_unit
        boolean is_active
        text description
    }

    INVOICES {
        bigserial id PK
        varchar invoice_code UK "uppercase"
        bigint apartment_id FK "UQ(apt,m,y)"
        integer period_month "1..12"
        integer period_year "2020..2100"
        decimal area_sqm_snapshot "> 0"
        decimal total_amount ">= 0"
        varchar payment_status "UNPAID|PAID"
        date due_date
        timestamptz paid_at
        bigint paid_by_user_id FK "users.id"
        bigint version "@Version"
    }

    INVOICE_ITEMS {
        bigserial id PK
        bigint invoice_id FK "UQ(inv,fee)"
        bigint fee_type_id FK
        varchar item_name
        decimal quantity "> 0"
        decimal unit_price "> 0"
        decimal amount "ROUND(qty*price,2)"
    }

    CAMPAIGN_FUNDS {
        bigserial id PK
        varchar fund_code UK "uppercase"
        varchar fund_name
        date start_date
        date end_date ">= start_date"
        text purpose
        varchar recipient_organization
        decimal target_amount ">= 0"
        varchar status "ACTIVE|CLOSED"
        bigint created_by_user_id FK "users.id"
    }

    FUND_CONTRIBUTIONS {
        bigserial id PK
        bigint fund_id FK
        bigint apartment_id FK
        varchar contributor_name
        decimal amount ">= 0 đ (NĐ 93/2021)"
        varchar payment_method
        text notes
        bigint recorded_by_user_id FK "users.id"
        timestamptz contributed_at
    }

    RECEIPTS {
        bigserial id PK
        varchar receipt_code UK "uppercase"
        varchar receipt_type "MANDATORY|VOLUNTARY"
        bigint invoice_id FK,UK "XOR"
        bigint fund_contribution_id FK,UK "XOR"
        varchar payer_name
        decimal total_amount ">= 0"
        varchar payment_method
        bigint issued_by_user_id FK "users.id"
        timestamptz issued_at "append-only"
    }

    APARTMENTS ||--o{ INVOICES : "bảng kê tháng"
    FEE_TYPES ||--o{ INVOICE_ITEMS : "định nghĩa phí"
    INVOICES ||--o{ INVOICE_ITEMS : "chi tiết khoản"
    APARTMENTS ||--o{ FUND_CONTRIBUTIONS : "ủng hộ >= 0 đ"
    CAMPAIGN_FUNDS ||--o{ FUND_CONTRIBUTIONS : "đợt vận động"
    INVOICES o|--o| RECEIPTS : "phiếu thu (XOR)"
    FUND_CONTRIBUTIONS o|--o| RECEIPTS : "phiếu xác nhận (XOR)"
```

> **Ghi chú:** Các cột khóa ngoại tác nhân (`paid_by_user_id`, `created_by_user_id`, `recorded_by_user_id`, `issued_by_user_id`) đều trỏ tới `users.id` với `ON DELETE RESTRICT`; các cột dấu thời gian `created_at`/`updated_at` được lược trên hình để dễ đọc.

---

## 2. Từ điển Dữ liệu & Ràng buộc Cốt lõi (Data Dictionary — 14 Bảng)

| # | Thực thể / Bảng | Phạm vi | Truy vết US | Khóa ngoại, Ràng buộc & Bất biến | Quyền `bluemoon_app` |
|---:|---|---|---|---|---|
| 1 | `persons` | Sprint 1 + 2 | `US-SEC-01`, `US-001`, `US-002` | `national_id` 12 chữ số (`UNIQUE`, nullable); `phone` 10 chữ số; `email` lowercase; bổ sung `national_id_issue_date`, `national_id_issue_place` (trimmed) | `SELECT, INSERT, UPDATE` |
| 2 | `users` | Sprint 1 | `US-SEC-01`, `US-SEC-02` | `username` lowercase `UNIQUE`; `person_id` `FK, UNIQUE`; 4 roles; kiểm tra `email` & `phone` qua deferred trigger | `SELECT, INSERT, UPDATE` |
| 3 | `apartments` | Sprint 1 | `US-001`, `US-006` | `room_number` uppercase `UNIQUE`; `floor_number` `1..30`; `area_sqm DECIMAL(12,2) > 0`; `apartment_type` độc lập tầng | `SELECT, INSERT, UPDATE` |
| 4 | `households` | Sprint 1 | `US-001` | Partial unique index `uq_active_household_per_apt` (tối đa 1 `ACTIVE`/căn); khóa bất biến `apartment_id`; kiểm tra chủ hộ có CCCD/SĐT | `SELECT, INSERT, UPDATE` |
| 5 | `residents` | Sprint 1 + 2 | `US-001`, `US-002`, `US-003` | `person_id` `UNIQUE`; `relationship_with_head` thuộc 6 mã chuẩn (`HEAD` khớp `head_person_id`); `THUONG_TRU` xóa ngày, `TAM_TRU`/`TAM_VANG` bắt buộc `end_date >= start_date` | `SELECT, INSERT, UPDATE` |
| 6 | `household_head_history` | Sprint 1 | `US-001` | Lưu JSONB `previous_snapshot`/`new_snapshot` hợp lệ; trigger `trg_head_history_append_only` chặn `UPDATE/DELETE/TRUNCATE` | `SELECT, INSERT` |
| 7 | `audit_logs` | Sprint 1 | `US-SEC-02`, `US-002..008` | Ghi vết đăng nhập, biến động nhân khẩu/cư trú, đổi biểu phí, gạch nợ; trigger `trg_audit_logs_append_only` | `SELECT, INSERT` |
| 8 | `resident_documents` | Sprint 2 | `US-002` AC 4 | `resident_id` `FK`; `stored_filename` `UNIQUE` cấm `/` và `\`; `content_type` chỉ nhận JPEG/PNG/WEBP/PDF; `file_size_bytes BETWEEN 1 AND 5242880` (`<= 5 MB`) | `SELECT, INSERT` |
| 9 | `fee_types` | Sprint 3 | `US-005` | `fee_code` uppercase `UNIQUE`; `SERVICE_MANDATORY`: `2.500,00..16.500,00`; `MANAGEMENT_MANDATORY`: `>= 7.000,00` (Thông tư 02/2016/TT-BXD) | `SELECT, INSERT, UPDATE` |
| 10 | `invoices` | Sprint 3–4 | `US-006`, `US-007`, `US-011` | `UNIQUE (apartment_id, period_month, period_year)`; `version BIGINT DEFAULT 0` cho `@Version` chống double-payment; đồng bộ `UNPAID` ↔ `paid_at/paid_by IS NULL` | `SELECT, INSERT, UPDATE` |
| 11 | `invoice_items` | Sprint 3 | `US-006` | `UNIQUE (invoice_id, fee_type_id)`; `amount = ROUND(quantity * unit_price, 2)`; mọi số tiền dùng `DECIMAL(12,2)`; quy tắc mỗi hóa đơn có `>= 1` khoản phí do tầng Service (`BillingService`) bảo đảm | `SELECT, INSERT` |
| 12 | `campaign_funds` | Sprint 4 | `US-008` | `fund_code` uppercase `UNIQUE`; `end_date >= start_date`; `status IN ('ACTIVE', 'CLOSED')`; tách biệt hoàn toàn với `fee_types` | `SELECT, INSERT, UPDATE` |
| 13 | `fund_contributions` | Sprint 4 | `US-009`, `US-010` | `amount DECIMAL(12,2) >= 0` (chấp nhận `0.00` VNĐ — Nghị định 93/2021/NĐ-CP); tuyệt đối không nhân `m²`, không cộng vào `invoices` | `SELECT, INSERT` |
| 14 | `receipts` | Sprint 3–4 | `US-007`, `US-009` | **CHECK XOR bắt buộc** giữa `invoice_id` (`MANDATORY_FEE`) và `fund_contribution_id` (`VOLUNTARY_FUND`); trigger `trg_receipts_append_only` chặn `UPDATE/DELETE/TRUNCATE` | `SELECT, INSERT` |

---

## 3. Quy tắc Kiến trúc & Toàn vẹn Dữ liệu

1. **Nguyên tắc đặc quyền tối thiểu (Phương án 1):** Tài khoản ứng dụng `bluemoon_app` chỉ được cấp `SELECT, INSERT, UPDATE` trên các bảng nghiệp vụ có vòng đời chỉnh sửa và `SELECT, INSERT` trên các bảng nhật ký/chứng từ/chi tiết/tài liệu; **tuyệt đối không cấp `DELETE`** trên bất kỳ bảng nào trong 14 bảng.
2. **Mọi khóa ngoại dùng `ON DELETE RESTRICT`:** Không cho phép xóa cứng cha khi đã phát sinh dữ liệu phụ thuộc.
3. **Toàn vẹn tiền tệ & diện tích:** Toàn bộ cột diện tích, đơn giá và thành tiền dùng `DECIMAL(12, 2)` trên PostgreSQL và `BigDecimal` trên Java.
4. **Độ tương đương giữa cài mới và nâng cấp:** Khởi tạo mới bằng [schema.sql](../../database/schema.sql) hoặc nâng cấp DB Sprint 1 bằng [002_sprint2_3_4_schema.sql](../../database/migrations/002_sprint2_3_4_schema.sql) cho cấu trúc 14 bảng khớp nhau 100% (đã thiết kế cơ chế đối soát tự động tại `database/tests/verify_sprint2_3_4_db.py`).
5. **Tách biệt ràng buộc DDL và bất biến tầng Service (`INVOICES` – `INVOICE_ITEMS`):** Trên sơ đồ vật lý, quan hệ giữa `invoices` và `invoice_items` là `||--o{` để phản ánh đúng cấu trúc bảng PostgreSQL; quy tắc nghiệp vụ mỗi hóa đơn lập ra phải có tối thiểu `>= 1` khoản phí (`invoice_items`) được đảm bảo tại tầng Service (`BillingService`) trong cùng `@Transactional(rollbackFor = Exception.class)`.
