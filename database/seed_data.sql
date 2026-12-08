-- BlueMoon BFMS - Synthetic v1.0 seed (14 tables), PostgreSQL 16/17.
-- US-SEC-01/02, NFR-02 -> DB-01, BE-01;
-- US-001..US-011, RAW-001..028 -> DB-02, DB-234-02.
-- Run AFTER schema.sql, ONLY when all fourteen tables are empty and the app is stopped.
-- For upgrading an existing Sprint 1 database, use database/migrations/002_sprint2_3_4_seed.sql.
-- Demo accounts: admin, ketoan, thuquy (active), bqt_inactive (disabled).
-- Demo password: Password@123; BCrypt cost 10, verified with Spring Security.
-- All identities and contacts are synthetic. Do not use on a live resident DB.
-- One-time seed: refuse repeat/partial seed; never reset existing data/passwords.
-- psql --set=ON_ERROR_STOP=1 --file=database/seed_data.sql.

BEGIN;
SET LOCAL TIME ZONE 'UTC';
SET LOCAL lock_timeout = '2s';

-- Maintenance-only seed. Fail fast if any writer is still active, then reject
-- nonempty tables atomically. Lock order follows table dependencies.
LOCK TABLE persons, users, apartments, households, residents,
    household_head_history, audit_logs,
    resident_documents, fee_types, invoices, invoice_items,
    campaign_funds, fund_contributions, receipts IN SHARE ROW EXCLUSIVE MODE;

DO $$
BEGIN
    IF EXISTS (
        SELECT 1 FROM users UNION ALL SELECT 1 FROM persons
        UNION ALL SELECT 1 FROM apartments UNION ALL SELECT 1 FROM households
        UNION ALL SELECT 1 FROM residents
        UNION ALL SELECT 1 FROM household_head_history
        UNION ALL SELECT 1 FROM audit_logs
        UNION ALL SELECT 1 FROM resident_documents
        UNION ALL SELECT 1 FROM fee_types
        UNION ALL SELECT 1 FROM invoices
        UNION ALL SELECT 1 FROM invoice_items
        UNION ALL SELECT 1 FROM campaign_funds
        UNION ALL SELECT 1 FROM fund_contributions
        UNION ALL SELECT 1 FROM receipts
    ) THEN
        RAISE EXCEPTION 'Seed requires all fourteen tables to be empty; no data was inserted';
    END IF;
END;
$$;

-- 1. Staff profiles and their accounts; staff need not be residents.
INSERT INTO persons (full_name, email, phone) VALUES
    ('Quản trị mẫu', 'admin@example.test', '0900000101'),
    ('Kế toán mẫu', 'ketoan@example.test', '0900000102'),
    ('Thủ quỹ mẫu', 'thuquy@example.test', '0900000103'),
    ('Tài khoản vô hiệu hóa mẫu', 'inactive@example.test', '0900000104');
INSERT INTO users (username, password_hash, person_id, role, is_active)
SELECT sample.username, '$2a$10$ljvESH1dmbST9gRG0Gr1tOKvvvsfcVe3FbO4nV8jFqPsgrxNYXVXu',
    p.id, sample.role, sample.active
FROM (VALUES
    ('admin', 'admin@example.test', 'ROLE_ADMIN', TRUE),
    ('ketoan', 'ketoan@example.test', 'ROLE_ACCOUNTANT', TRUE),
    ('thuquy', 'thuquy@example.test', 'ROLE_CASHIER', TRUE),
    ('bqt_inactive', 'inactive@example.test', 'ROLE_ACCOUNTANT', FALSE)
) AS sample(username, email, role, active)
JOIN persons p ON p.email = sample.email;

-- 2. Shared identities. The child intentionally has no national ID or phone.
INSERT INTO persons
    (full_name, national_id, phone, email, date_of_birth, gender, created_at)
VALUES
    ('Nguyễn An Mẫu', '000000000001', '0900000001', 'an@example.test', '1980-04-12', 'MALE', '2026-09-01 08:00:00+07'),
    ('Trần Lan Mẫu', '000000000002', '0900000002', 'lan@example.test', '1985-07-20', 'FEMALE', '2026-09-01 08:00:00+07'),
    ('Lê Bình Mẫu', '000000000003', '0900000003', NULL, '1987-06-15', 'FEMALE', '2026-09-01 08:00:00+07'),
    ('Bé Mẫu Không CCCD', NULL, NULL, NULL, '2016-11-05', 'MALE', '2026-09-01 08:00:00+07'),
    ('Phạm Đạt Mẫu', '000000000004', '0900000004', NULL, '1998-03-15', 'MALE', '2026-09-01 08:00:00+07'),
    ('Hoàng Cường Mẫu', '000000000005', '0900000005', 'cuong@example.test', '1975-02-18', 'MALE', '2026-09-01 08:00:00+07'),
    ('Hoàng Đức Mẫu', '000000000006', '0900000006', NULL, '2002-08-10', 'MALE', '2026-09-01 08:00:00+07');

-- 3. Four surface types and two apartment states.
INSERT INTO apartments
    (room_number, floor_number, area_sqm, apartment_type, status, description, created_at)
VALUES
    ('K.101', 1, 120.00, 'KIOT', 'VACANT', 'Kiot mẫu', '2026-09-01 08:00:00+07'),
    ('TM.201', 2, 100.00, 'COMMERCIAL', 'VACANT', 'Thương mại mẫu', '2026-09-01 08:00:00+07'),
    ('P.601', 6, 75.50, 'RESIDENTIAL', 'OCCUPIED', 'Căn có lịch sử thay đại diện', '2026-09-01 08:00:00+07'),
    ('P.602', 6, 85.00, 'COMMERCIAL', 'OCCUPIED', 'Căn có người tạm trú', '2026-09-01 08:00:00+07'),
    ('P.701', 7, 75.50, 'RESIDENTIAL', 'VACANT', 'Căn chưa khai báo hộ', '2026-09-01 08:00:00+07'),
    ('P.1204', 12, 92.00, 'RESIDENTIAL', 'OCCUPIED', 'Căn có người tạm vắng', '2026-09-01 08:00:00+07'),
    ('PH.3001', 30, 220.00, 'PENTHOUSE', 'VACANT', 'Penthouse mẫu', '2026-09-01 08:00:00+07');

-- 4. Current household representatives. P.601 changed from An to Lan on 01/11.
INSERT INTO households
    (apartment_id, head_person_id, registration_code, moved_in_date, created_at)
SELECT a.id, p.id, sample.registration_code, sample.moved_in_date, sample.created_at
FROM (VALUES
    ('P.601', '000000000002', 'HK-BM-00601', DATE '2026-10-01', TIMESTAMPTZ '2026-10-01 08:00:00+07'),
    ('P.602', '000000000003', 'HK-BM-00602', DATE '2026-10-01', TIMESTAMPTZ '2026-10-01 08:30:00+07'),
    ('P.1204', '000000000005', 'HK-BM-01204', DATE '2026-10-01', TIMESTAMPTZ '2026-10-01 09:00:00+07')
) AS sample(room_number, national_id, registration_code, moved_in_date, created_at)
JOIN apartments a ON a.room_number = sample.room_number
JOIN persons p ON p.national_id = sample.national_id;

-- 5. Residence data. Full-name joins below identify only these known seed rows;
-- names are NOT a general identity key for application code.
INSERT INTO residents
    (person_id, household_id, relationship_with_head, residence_status, start_date, end_date)
SELECT p.id, h.id, sample.relationship, sample.status, sample.start_date, sample.end_date
FROM (VALUES
    ('Trần Lan Mẫu', 'HK-BM-00601', 'HEAD', 'THUONG_TRU', NULL::DATE, NULL::DATE),
    ('Bé Mẫu Không CCCD', 'HK-BM-00601', 'CHILD', 'THUONG_TRU', NULL, NULL),
    ('Lê Bình Mẫu', 'HK-BM-00602', 'HEAD', 'THUONG_TRU', NULL, NULL),
    ('Phạm Đạt Mẫu', 'HK-BM-00602', 'TENANT', 'TAM_TRU', DATE '2026-10-01', DATE '2027-09-30'),
    ('Hoàng Cường Mẫu', 'HK-BM-01204', 'HEAD', 'THUONG_TRU', NULL, NULL),
    ('Hoàng Đức Mẫu', 'HK-BM-01204', 'CHILD', 'TAM_VANG', DATE '2026-10-01', DATE '2027-03-31')
) AS sample(full_name, registration_code, relationship, status, start_date, end_date)
JOIN persons p ON p.full_name = sample.full_name
JOIN households h ON h.registration_code = sample.registration_code;

-- 6. Synthetic history: actor is a users row; heads are persons rows.
-- Snapshots copy actual fixture fields, preserving SQL NULL email as JSON null.
INSERT INTO household_head_history
    (household_id, previous_head_person_id, new_head_person_id,
     previous_snapshot, new_snapshot, changed_at, changed_by_user_id)
SELECT h.id, previous_head.id, new_head.id,
    CASE WHEN previous_head.id IS NULL THEN NULL ELSE jsonb_build_object(
        'full_name', previous_head.full_name, 'national_id', previous_head.national_id,
        'phone', previous_head.phone, 'email', previous_head.email) END,
    jsonb_build_object('full_name', new_head.full_name, 'national_id', new_head.national_id,
        'phone', new_head.phone, 'email', new_head.email),
    sample.changed_at, actor.id
FROM (VALUES
    ('HK-BM-00601', NULL::VARCHAR, '000000000001', TIMESTAMPTZ '2026-10-01 08:00:00+07'),
    ('HK-BM-00601', '000000000001', '000000000002', TIMESTAMPTZ '2026-11-01 09:00:00+07'),
    ('HK-BM-00602', NULL, '000000000003', TIMESTAMPTZ '2026-10-01 08:30:00+07'),
    ('HK-BM-01204', NULL, '000000000005', TIMESTAMPTZ '2026-10-01 09:00:00+07')
) AS sample(registration_code, previous_id_number, new_id_number, changed_at)
JOIN households h ON h.registration_code = sample.registration_code
LEFT JOIN persons previous_head ON previous_head.national_id = sample.previous_id_number
JOIN persons new_head ON new_head.national_id = sample.new_id_number
JOIN users actor ON actor.username = 'admin';

-- 7. Audit matches the synthetic head events, not evidence of real UAT.
INSERT INTO audit_logs (user_id, action, entity_name, entity_id, details, created_at)
SELECT changed_by_user_id, CASE WHEN previous_head_person_id IS NULL THEN 'ASSIGNED'
    WHEN previous_head_person_id = new_head_person_id THEN 'PROFILE_UPDATED' ELSE 'REPLACED' END,
    'household_head_history', id,
    'Dữ liệu mẫu Sprint 1: sự kiện chủ hộ', changed_at
FROM household_head_history;

-- 8. Mandatory fee schedules (Circular 02/2016/TT-BXD bounds).
INSERT INTO fee_types (fee_code, fee_name, category, unit_price, description) VALUES
    ('FEE-SVC', 'Phí dịch vụ chung cư (mẫu)', 'SERVICE_MANDATORY', 8000.00,
     'Đơn giá mẫu trong khoảng 2.500 - 16.500 VNĐ/m2/tháng'),
    ('FEE-MGT', 'Phí quản lý vận hành (mẫu)', 'MANAGEMENT_MANDATORY', 7500.00,
     'Đơn giá mẫu tối thiểu >= 7.000 VNĐ/m2/tháng');

-- 9. Monthly invoices (period 11/2026): P.601 PAID, P.602 & P.1204 UNPAID.
INSERT INTO invoices (
    invoice_code, apartment_id, period_month, period_year,
    area_sqm_snapshot, total_amount, payment_status, due_date,
    paid_at, paid_by_user_id, version
)
SELECT sample.invoice_code, a.id, 11, 2026,
    a.area_sqm,
    ROUND(a.area_sqm * 8000.00, 2) + ROUND(a.area_sqm * 7500.00, 2),
    sample.payment_status, DATE '2026-11-15',
    sample.paid_at,
    CASE WHEN sample.payment_status = 'PAID' THEN cashier.id ELSE NULL END,
    sample.version
FROM (VALUES
    ('INV-202611-P601', 'P.601', 'PAID', TIMESTAMPTZ '2026-11-05 09:30:00+07', 1::BIGINT),
    ('INV-202611-P602', 'P.602', 'UNPAID', NULL::TIMESTAMPTZ, 0::BIGINT),
    ('INV-202611-P1204', 'P.1204', 'UNPAID', NULL::TIMESTAMPTZ, 0::BIGINT)
) AS sample(invoice_code, room_number, payment_status, paid_at, version)
JOIN apartments a ON a.room_number = sample.room_number
JOIN users cashier ON cashier.username = 'thuquy';

INSERT INTO invoice_items (invoice_id, fee_type_id, item_name, quantity, unit_price, amount)
SELECT i.id, f.id, f.fee_name, i.area_sqm_snapshot, f.unit_price,
    ROUND(i.area_sqm_snapshot * f.unit_price, 2)
FROM invoices i
CROSS JOIN fee_types f
WHERE i.period_month = 11 AND i.period_year = 2026;

-- 10. Voluntary fundraising campaigns (Decree 93/2021/ND-CP).
INSERT INTO campaign_funds (
    fund_code, fund_name, start_date, end_date,
    purpose, recipient_organization, target_amount, status, created_by_user_id
)
SELECT sample.fund_code, sample.fund_name, sample.start_date, sample.end_date,
    sample.purpose, sample.recipient_organization, sample.target_amount, sample.status, admin_user.id
FROM (VALUES
    ('FUND-NGHEO-2026', 'Quỹ vì người nghèo 2026 (mẫu)', DATE '2026-11-01', DATE '2026-12-31',
     'Ủng hộ hộ nghèo địa phương cuối năm', 'Ủy ban MTTQ phường Văn Phú', 20000000.00, 'ACTIVE'),
    ('FUND-BAOLUT-2026', 'Quỹ ủng hộ đồng bào bão lụt 2026 (mẫu)', DATE '2026-09-15', DATE '2026-10-15',
     'Hỗ trợ khắc phục hậu quả thiên tai', 'Hội Chữ thập đỏ quận Hà Đông', 30000000.00, 'CLOSED')
) AS sample(fund_code, fund_name, start_date, end_date, purpose, recipient_organization, target_amount, status)
JOIN users admin_user ON admin_user.username = 'admin';

-- 11. Voluntary contributions including 0.00 VND (must never become debt).
INSERT INTO fund_contributions (
    fund_id, apartment_id, contributor_name, amount, payment_method,
    notes, recorded_by_user_id, contributed_at
)
SELECT cf.id, a.id, sample.contributor_name, sample.amount, sample.payment_method,
    sample.notes, cashier.id, sample.contributed_at
FROM (VALUES
    ('FUND-NGHEO-2026', 'P.601', 'Trần Lan Mẫu', 200000.00, 'CASH',
     'Đóng góp tự nguyện mẫu', TIMESTAMPTZ '2026-11-06 10:00:00+07'),
    ('FUND-NGHEO-2026', 'P.602', 'Lê Bình Mẫu', 0.00, 'CASH',
     'Ghi nhận tự nguyện 0 VNĐ (Nghị định 93/2021)', TIMESTAMPTZ '2026-11-06 10:15:00+07')
) AS sample(fund_code, room_number, contributor_name, amount, payment_method, notes, contributed_at)
JOIN campaign_funds cf ON cf.fund_code = sample.fund_code
JOIN apartments a ON a.room_number = sample.room_number
JOIN users cashier ON cashier.username = 'thuquy';

-- 12. Append-only receipts strictly separated by XOR source.
INSERT INTO receipts (
    receipt_code, receipt_type, invoice_id, fund_contribution_id,
    payer_name, total_amount, payment_method, issued_by_user_id, issued_at
)
SELECT 'RCP-FEE-202611-0001', 'MANDATORY_FEE', i.id, NULL,
    'Trần Lan Mẫu', i.total_amount, 'CASH', i.paid_by_user_id, i.paid_at
FROM invoices i
WHERE i.invoice_code = 'INV-202611-P601';

INSERT INTO receipts (
    receipt_code, receipt_type, invoice_id, fund_contribution_id,
    payer_name, total_amount, payment_method, issued_by_user_id, issued_at
)
SELECT CASE WHEN a.room_number = 'P.601' THEN 'RCP-FND-202611-0001' ELSE 'RCP-FND-202611-0002' END,
    'VOLUNTARY_FUND', NULL, fc.id,
    fc.contributor_name, fc.amount, fc.payment_method, fc.recorded_by_user_id, fc.contributed_at
FROM fund_contributions fc
JOIN apartments a ON a.id = fc.apartment_id
JOIN campaign_funds cf ON cf.id = fc.fund_id
WHERE cf.fund_code = 'FUND-NGHEO-2026' AND a.room_number IN ('P.601', 'P.602');

COMMIT;
