# Cơ sở dữ liệu BlueMoon — v1.0 (14 bảng)

Cập nhật: 08/12/2026 (`#P08`, `#P09`). PostgreSQL 16/17.

## 1. Cấu trúc hiện hành (14 bảng)

Cơ sở dữ liệu phục vụ đầy đủ **Sprint 1** (`US-SEC-01/02`, `NFR-02`, `US-001`) và **Sprint 2–3–4** (`US-002` → `US-011`). Thiết kế chính thức nằm tại [ERD v1.0 (14 bảng)](../docs/02_design_and_architecture/erd.md); thiết kế nền Sprint 1 (7 bảng) được lưu tham khảo tại [ERD Sprint 1](../docs/02_design_and_architecture/erd_sprint_1_proposal.md).

| # | Bảng | Nhóm | Mục đích | Quyền `bluemoon_app` |
|---|---|---|---|---|
| 1 | `persons` | Sprint 1 + `US-002` | Hồ sơ cá nhân dùng chung (tên, CCCD, ngày cấp/nơi cấp CCCD, liên hệ, ngày sinh, giới tính) | `SELECT, INSERT, UPDATE` |
| 2 | `users` | Sprint 1 | Tài khoản đăng nhập, vai trò, trạng thái hoạt động và khóa tạm | `SELECT, INSERT, UPDATE` |
| 3 | `apartments` | Sprint 1 | Mã căn, tầng (1–30), diện tích thông thủy `DECIMAL(12,2) > 0`, loại và trạng thái | `SELECT, INSERT, UPDATE` |
| 4 | `households` | Sprint 1 | Hộ gắn cố định với căn hộ và người đại diện (tối đa 1 `ACTIVE`/căn) | `SELECT, INSERT, UPDATE` |
| 5 | `residents` | Sprint 1 + `US-002/003` | Liên kết người với hộ, quan hệ và trạng thái cư trú (`THUONG_TRU`, `TAM_TRU`, `TAM_VANG`) | `SELECT, INSERT, UPDATE` |
| 6 | `household_head_history` | Sprint 1 | Lịch sử chủ hộ, JSONB snapshot và tài khoản thực hiện (append-only) | `SELECT, INSERT` |
| 7 | `audit_logs` | Sprint 1 | Nhật ký thao tác hệ thống (append-only) | `SELECT, INSERT` |
| 8 | `resident_documents` | Sprint 2 (`US-002`) | Metadata tệp đính kèm nhân khẩu (`<= 5 MB`, ảnh/PDF; file lưu ngoài DB) | `SELECT, INSERT` |
| 9 | `fee_types` | Sprint 3 (`US-005`) | Biểu phí bắt buộc theo m² (`SERVICE_MANDATORY`: `2.500..16.500`, `MANAGEMENT_MANDATORY`: `>= 7.000`) | `SELECT, INSERT, UPDATE` |
| 10 | `invoices` | Sprint 3 (`US-006/007/011`) | Hóa đơn phí bắt buộc hàng tháng, kèm khóa lạc quan `version BIGINT` (`@Version`) | `SELECT, INSERT, UPDATE` |
| 11 | `invoice_items` | Sprint 3 (`US-006`) | Chi tiết từng khoản phí trong hóa đơn (`ROUND(quantity * unit_price, 2)`) | `SELECT, INSERT` |
| 12 | `campaign_funds` | Sprint 4 (`US-008`) | Đợt vận động quỹ tự nguyện độc lập (`ACTIVE` / `CLOSED`) | `SELECT, INSERT, UPDATE` |
| 13 | `fund_contributions` | Sprint 4 (`US-009/010`) | Ghi nhận đóng góp tự nguyện tùy tâm `>= 0` VNĐ (không nhân m², không thành nợ) | `SELECT, INSERT` |
| 14 | `receipts` | Sprint 3–4 (`US-007/009`) | Chứng từ/biên lai append-only với ràng buộc XOR (`MANDATORY_FEE` ↔ `invoice_id` hoặc `VOLUNTARY_FUND` ↔ `fund_contribution_id`) | `SELECT, INSERT` |

> **Nguyên tắc đặc quyền tối thiểu (Phương án 1):** `bluemoon_app` **không được cấp quyền `DELETE`** trên bất kỳ bảng nào trong 14 bảng. Riêng `household_head_history`, `audit_logs` và `receipts` có thêm trigger `reject_history_mutation()` chặn `UPDATE`, `DELETE`, `TRUNCATE`.

---

## 2. Hai đường triển khai: Cài mới vs Nâng cấp từ Sprint 1

### Đường A — Cài mới trên database PostgreSQL trống (CI / Máy mới / Chấm bài)
Chạy bằng owner (`bluemoon_owner`) theo đúng thứ tự:

```bash
psql -h <HOST> -p <PORT> -U bluemoon_owner -d <DATABASE> -v ON_ERROR_STOP=1 -f database/schema.sql
psql -h <HOST> -p <PORT> -U bluemoon_owner -d <DATABASE> -v ON_ERROR_STOP=1 -f database/permissions.sql
psql -h <HOST> -p <PORT> -U bluemoon_owner -d <DATABASE> -v ON_ERROR_STOP=1 -f database/seed_data.sql
```

### Đường B — Nâng cấp database đang chạy từ Sprint 1 (không mất dữ liệu)
Khi database đã khởi tạo 7 bảng Sprint 1 (có hoặc chưa có dữ liệu thực tế), **không** chạy lại `schema.sql`. Dừng ứng dụng và chạy bộ migration `002` bằng owner:

```bash
psql -h <HOST> -p <PORT> -U bluemoon_owner -d <DATABASE> -v ON_ERROR_STOP=1 -f database/migrations/002_sprint2_3_4_schema.sql
psql -h <HOST> -p <PORT> -U bluemoon_owner -d <DATABASE> -v ON_ERROR_STOP=1 -f database/migrations/002_sprint2_3_4_permissions.sql
# Chỉ chạy seed migration trên môi trường dev/demo khi 7 bảng mới còn rỗng:
psql -h <HOST> -p <PORT> -U bluemoon_owner -d <DATABASE> -v ON_ERROR_STOP=1 -f database/migrations/002_sprint2_3_4_seed.sql
```

Nếu dùng SSH tunnel tới VM, `HOST` là `127.0.0.1`, `PORT` là cổng local đã forward (ví dụ `15432`).

- Mỗi script chạy trong 1 transaction (`BEGIN ... COMMIT;`): lỗi bất kỳ bước nào sẽ rollback toàn bộ.
- `schema.sql` chỉ dùng cho database trống (không dùng `IF NOT EXISTS`).
- `seed_data.sql` yêu cầu **cả 14 bảng rỗng**; `002_sprint2_3_4_seed.sql` chỉ yêu cầu **7 bảng mới rỗng** (và giữ nguyên 100% dữ liệu 7 bảng Sprint 1). Tuyệt đối không nạp seed vào database có dữ liệu cư dân thật.

---

## 3. Dữ liệu mẫu và tài khoản thử

| Tài khoản | Vai trò | Hoạt động |
|---|---|---|
| `admin` | `ROLE_ADMIN` | Có |
| `ketoan` | `ROLE_ACCOUNTANT` | Có |
| `thuquy` | `ROLE_CASHIER` | Có |
| `bqt_inactive` | `ROLE_ACCOUNTANT` | Không |

Mật khẩu demo chung: `Password@123` (BCrypt cost 10).

- **Phần Sprint 1 (giữ nguyên):** 4 tài khoản, 11 hồ sơ cá nhân, 7 căn hộ, 3 hộ, 6 bản ghi cư trú, 4 sự kiện chủ hộ, 4 nhật ký.
- **Phần Sprint 2–3–4 (mới):** 2 biểu phí (`FEE-SVC` `8.000` đ/m², `FEE-MGT` `7.500` đ/m²), 3 hóa đơn tháng 11/2026 (`P.601` `PAID`, `P.602` & `P.1204` `UNPAID`), 6 chi tiết hóa đơn, 2 đợt quỹ (`FUND-NGHEO-2026` `ACTIVE`, `FUND-BAOLUT-2026` `CLOSED`), 2 đóng góp (`200.000` đ và `0` đ), 3 biên lai (`1 MANDATORY_FEE` + `2 VOLUNTARY_FUND`).

---

## 4. Kiểm tra cấu trúc & đối soát trên PostgreSQL 17 cô lập

Kiểm tra đếm nhanh sau khi nạp:

```sql
SELECT 'persons' AS table_name, count(*) FROM persons
UNION ALL SELECT 'users', count(*) FROM users
UNION ALL SELECT 'apartments', count(*) FROM apartments
UNION ALL SELECT 'households', count(*) FROM households
UNION ALL SELECT 'residents', count(*) FROM residents
UNION ALL SELECT 'household_head_history', count(*) FROM household_head_history
UNION ALL SELECT 'audit_logs', count(*) FROM audit_logs
UNION ALL SELECT 'resident_documents', count(*) FROM resident_documents
UNION ALL SELECT 'fee_types', count(*) FROM fee_types
UNION ALL SELECT 'invoices', count(*) FROM invoices
UNION ALL SELECT 'invoice_items', count(*) FROM invoice_items
UNION ALL SELECT 'campaign_funds', count(*) FROM campaign_funds
UNION ALL SELECT 'fund_contributions', count(*) FROM fund_contributions
UNION ALL SELECT 'receipts', count(*) FROM receipts;
```

Chạy bộ kiểm chứng tự động 14 bảng và đối soát 100% giữa **Đường A (cài mới)** và **Đường B (Sprint 1 + migration 002)** trên Docker PostgreSQL 17 cô lập:

```powershell
python database/tests/verify_sprint2_3_4_db.py --image postgres:17-alpine
```

Bộ kiểm tra gồm:
- Khởi tạo đường cài mới và đường nâng cấp Sprint 1 → 002 trên container cô lập (`--network none`).
- Đối chiếu cấu trúc bảng, cột, kiểu dữ liệu, nullability, default, CHECK/UNIQUE/FK, index, trigger và quyền `bluemoon_app` khớp 100%.
- Thực thi `database/tests/sprint2_3_4_schema_checks.sql` kiểm chứng các ràng buộc Thông tư 02/2016, Nghị định 93/2021 (`0` đ vs `< 0`), XOR `receipts`, append-only `receipts`, giới hạn upload `<= 5 MB` và chặn `DELETE`/`UPDATE` trái phép từ `bluemoon_app`.
