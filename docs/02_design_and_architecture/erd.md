[🏠 Trang chủ Docs](../README.md) > [Giai đoạn 2: Thiết kế Hệ thống](./README.md) > **erd.md**

---

# MÔ HÌNH THỰC THỂ LIÊN KẾT CHÍNH THỨC (ERD v1.0 — 14 BẢNG)
## Dự án: Hệ thống Quản lý Thu phí và Dân cư Chung cư BlueMoon (BlueMoon BFMS)

**Cập nhật:** 08/12/2026 (`#P08`, `#P09`)  
**Truy vết:** `US-SEC-01/02`, `NFR-02`, `US-001` → `US-011` (`RAW-001` → `RAW-028`)  
**Nguồn DDL chuẩn:** [schema.sql](../../database/schema.sql) | **Migration nâng cấp Sprint 1:** [002_sprint2_3_4_schema.sql](../../database/migrations/002_sprint2_3_4_schema.sql) | **Mốc nền Sprint 1 (7 bảng):** [erd_sprint_1_proposal.md](./erd_sprint_1_proposal.md)

---

## 1. Sơ đồ Quan hệ Thực thể Tổng thể (14 bảng v1.0)

```mermaid
erDiagram
    PERSONS {
        bigserial id PK
        varchar full_name
        varchar national_id UK "12 digits, nullable"
        varchar phone "10 digits, nullable"
        varchar email "lowercase, nullable"
        date date_of_birth
        varchar gender "MALE|FEMALE|OTHER"
        timestamptz created_at
        timestamptz updated_at
        date national_id_issue_date "US-002 AC 1"
        varchar national_id_issue_place "US-002 AC 1"
    }

    USERS {
        bigserial id PK
        varchar username UK "lowercase"
        varchar password_hash "BCrypt"
        bigint person_id FK,UK
        varchar role "ROLE_ADMIN|ACCOUNTANT|CASHIER|RESIDENT"
        integer failed_attempts
        timestamptz locked_until
        boolean is_active
        timestamptz created_at
        timestamptz updated_at
    }

    APARTMENTS {
        bigserial id PK
        varchar room_number UK "uppercase"
        integer floor_number "1..30"
        decimal area_sqm "DECIMAL(12,2) > 0"
        varchar apartment_type "KIOT|COMMERCIAL|RESIDENTIAL|PENTHOUSE"
        varchar status "VACANT|OCCUPIED"
        text description
        timestamptz created_at
        timestamptz updated_at
    }

    HOUSEHOLDS {
        bigserial id PK
        bigint apartment_id FK "Partial UK where ACTIVE"
        bigint head_person_id FK
        varchar registration_code UK "uppercase"
        date moved_in_date
        date moved_out_date
        varchar status "ACTIVE|MOVED_OUT|TRANSFERRED"
        timestamptz created_at
        timestamptz updated_at
    }

    RESIDENTS {
        bigserial id PK
        bigint person_id FK,UK
        bigint household_id FK
        varchar relationship_with_head "HEAD|SPOUSE|CHILD|PARENT|TENANT|OTHER"
        varchar residence_status "THUONG_TRU|TAM_TRU|TAM_VANG"
        date start_date
        date end_date
        text notes
        timestamptz created_at
        timestamptz updated_at
    }

    HOUSEHOLD_HEAD_HISTORY {
        bigserial id PK
        bigint household_id FK
        bigint previous_head_person_id FK
        bigint new_head_person_id FK
        jsonb previous_snapshot
        jsonb new_snapshot
        timestamptz changed_at
        bigint changed_by_user_id FK
    }

    AUDIT_LOGS {
        bigserial id PK
        bigint user_id FK
        varchar action
        varchar entity_name
        bigint entity_id
        text details
        varchar ip_address
        timestamptz created_at
    }

    RESIDENT_DOCUMENTS {
        bigserial id PK
        bigint resident_id FK
        varchar document_type "CCCD_FRONT|CCCD_BACK|RENTAL_CONTRACT|OTHER"
        varchar original_filename
        varchar stored_filename UK "UUID filename"
        varchar content_type "jpeg|png|webp|pdf"
        bigint file_size_bytes "1..5242880 (<=5MB)"
        bigint uploaded_by_user_id FK
        timestamptz uploaded_at
    }

    FEE_TYPES {
        bigserial id PK
        varchar fee_code UK "uppercase"
        varchar fee_name
        varchar category "SERVICE_MANDATORY|MANAGEMENT_MANDATORY"
        decimal unit_price "TT 02/2016 bounds"
        varchar calculation_unit "VND_PER_SQM_MONTH"
        boolean is_active
        text description
        timestamptz created_at
        timestamptz updated_at
    }

    INVOICES {
        bigserial id PK
        varchar invoice_code UK "uppercase"
        bigint apartment_id FK "UQ(apt,month,year)"
        integer period_month "1..12"
        integer period_year "2020..2100"
        decimal area_sqm_snapshot "DECIMAL(12,2) > 0"
        decimal total_amount "DECIMAL(12,2) >= 0"
        varchar payment_status "UNPAID|PAID"
        date due_date
        timestamptz paid_at
        bigint paid_by_user_id FK
        bigint version "Optimistic lock @Version"
        timestamptz created_at
        timestamptz updated_at
    }

    INVOICE_ITEMS {
        bigserial id PK
        bigint invoice_id FK "UQ(invoice,fee_type)"
        bigint fee_type_id FK
        varchar item_name
        decimal quantity "DECIMAL(12,2) > 0"
        decimal unit_price "DECIMAL(12,2) > 0"
        decimal amount "ROUND(qty*price,2)"
        timestamptz created_at
    }

    CAMPAIGN_FUNDS {
        bigserial id PK
        varchar fund_code UK "uppercase"
        varchar fund_name
        date start_date
        date end_date ">= start_date"
        text purpose
        varchar recipient_organization
        decimal target_amount ">= 0, nullable"
        varchar status "ACTIVE|CLOSED"
        bigint created_by_user_id FK
        timestamptz created_at
        timestamptz updated_at
    }

    FUND_CONTRIBUTIONS {
        bigserial id PK
        bigint fund_id FK
        bigint apartment_id FK
        varchar contributor_name
        decimal amount "DECIMAL(12,2) >= 0"
        varchar payment_method "CASH|BANK_TRANSFER"
        text notes
        bigint recorded_by_user_id FK
        timestamptz contributed_at
        timestamptz created_at
    }

    RECEIPTS {
        bigserial id PK
        varchar receipt_code UK "uppercase"
        varchar receipt_type "MANDATORY_FEE|VOLUNTARY_FUND"
        bigint invoice_id FK,UK "XOR with fund_contribution_id"
        bigint fund_contribution_id FK,UK "XOR with invoice_id"
        varchar payer_name
        decimal total_amount "DECIMAL(12,2) >= 0"
        varchar payment_method "CASH|BANK_TRANSFER"
        bigint issued_by_user_id FK
        timestamptz issued_at
        timestamptz created_at
    }

    PERSONS ||--o| USERS : "có tài khoản"
    PERSONS ||--o| RESIDENTS : "cư trú hiện tại"
    PERSONS ||--o{ HOUSEHOLDS : "là chủ hộ"
    PERSONS o|--o{ HOUSEHOLD_HEAD_HISTORY : "chủ trước"
    PERSONS ||--o{ HOUSEHOLD_HEAD_HISTORY : "chủ sau"

    APARTMENTS ||--o{ HOUSEHOLDS : "gắn hộ"
    APARTMENTS ||--o{ INVOICES : "phát sinh hóa đơn"
    APARTMENTS ||--o{ FUND_CONTRIBUTIONS : "đóng góp quỹ"

    HOUSEHOLDS ||--o{ RESIDENTS : "có nhân khẩu"
    HOUSEHOLDS ||--o{ HOUSEHOLD_HEAD_HISTORY : "lưu lịch sử"

    RESIDENTS ||--o{ RESIDENT_DOCUMENTS : "đính kèm giấy tờ"

    FEE_TYPES ||--o{ INVOICE_ITEMS : "định nghĩa khoản"
    INVOICES ||--|{ INVOICE_ITEMS : "bao gồm chi tiết"
    INVOICES ||--o| RECEIPTS : "gạch nợ sinh biên lai (XOR)"

    CAMPAIGN_FUNDS ||--o{ FUND_CONTRIBUTIONS : "tiếp nhận ủng hộ"
    FUND_CONTRIBUTIONS ||--o| RECEIPTS : "xác nhận sinh biên lai (XOR)"

    USERS ||--o{ HOUSEHOLD_HEAD_HISTORY : "thực hiện"
    USERS o|--o{ AUDIT_LOGS : "ghi nhận"
    USERS ||--o{ RESIDENT_DOCUMENTS : "tải lên"
    USERS o|--o{ INVOICES : "thu tiền"
    USERS ||--o{ CAMPAIGN_FUNDS : "khởi tạo"
    USERS ||--o{ FUND_CONTRIBUTIONS : "ghi nhận"
    USERS ||--o{ RECEIPTS : "lập chứng từ"
```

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
| 11 | `invoice_items` | Sprint 3 | `US-006` | `UNIQUE (invoice_id, fee_type_id)`; `amount = ROUND(quantity * unit_price, 2)`; mọi số tiền dùng `DECIMAL(12,2)` | `SELECT, INSERT` |
| 12 | `campaign_funds` | Sprint 4 | `US-008` | `fund_code` uppercase `UNIQUE`; `end_date >= start_date`; `status IN ('ACTIVE', 'CLOSED')`; tách biệt hoàn toàn với `fee_types` | `SELECT, INSERT, UPDATE` |
| 13 | `fund_contributions` | Sprint 4 | `US-009`, `US-010` | `amount DECIMAL(12,2) >= 0` (chấp nhận `0.00` VNĐ — Nghị định 93/2021/NĐ-CP); tuyệt đối không nhân `m²`, không cộng vào `invoices` | `SELECT, INSERT` |
| 14 | `receipts` | Sprint 3–4 | `US-007`, `US-009` | **CHECK XOR bắt buộc** giữa `invoice_id` (`MANDATORY_FEE`) và `fund_contribution_id` (`VOLUNTARY_FUND`); trigger `trg_receipts_append_only` chặn `UPDATE/DELETE/TRUNCATE` | `SELECT, INSERT` |

---

## 3. Quy tắc Kiến trúc & Toàn vẹn Dữ liệu

1. **Nguyên tắc đặc quyền tối thiểu (Phương án 1):** Tài khoản ứng dụng `bluemoon_app` chỉ được cấp `SELECT, INSERT, UPDATE` trên các bảng nghiệp vụ có vòng đời chỉnh sửa và `SELECT, INSERT` trên các bảng nhật ký/chứng từ/chi tiết/tài liệu; **tuyệt đối không cấp `DELETE`** trên bất kỳ bảng nào trong 14 bảng.
2. **Mọi khóa ngoại dùng `ON DELETE RESTRICT`:** Không cho phép xóa cứng cha khi đã phát sinh dữ liệu phụ thuộc.
3. **Toàn vẹn tiền tệ & diện tích:** Toàn bộ cột diện tích, đơn giá và thành tiền dùng `DECIMAL(12, 2)` trên PostgreSQL và `BigDecimal` trên Java.
4. **Độ tương đương giữa cài mới và nâng cấp:** Khởi tạo mới bằng [schema.sql](../../database/schema.sql) hoặc nâng cấp DB Sprint 1 bằng [002_sprint2_3_4_schema.sql](../../database/migrations/002_sprint2_3_4_schema.sql) cho cấu trúc 14 bảng khớp nhau 100% (đã thiết kế cơ chế đối soát tự động tại `database/tests/verify_sprint2_3_4_db.py`).
