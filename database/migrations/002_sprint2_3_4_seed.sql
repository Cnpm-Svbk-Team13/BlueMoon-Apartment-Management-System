-- BlueMoon BFMS - Migration 002: Synthetic seed for the 7 new Sprint 2-3-4 tables, PostgreSQL 16/17.
-- Run AFTER 002_sprint2_3_4_schema.sql and 002_sprint2_3_4_permissions.sql, ONLY when the 7 new tables are empty.
-- Preserves all existing Sprint 1 records (persons, users, apartments, households, residents, head_history, audit_logs).
-- All identities and amounts are synthetic. Do not use on a live resident database.
-- psql --set=ON_ERROR_STOP=1 --file=database/migrations/002_sprint2_3_4_seed.sql.

BEGIN;
SET LOCAL TIME ZONE 'UTC';
SET LOCAL lock_timeout = '2s';

LOCK TABLE resident_documents, fee_types, invoices, invoice_items,
    campaign_funds, fund_contributions, receipts IN SHARE ROW EXCLUSIVE MODE;

DO $$
BEGIN
    IF EXISTS (
        SELECT 1 FROM resident_documents
        UNION ALL SELECT 1 FROM fee_types
        UNION ALL SELECT 1 FROM invoices
        UNION ALL SELECT 1 FROM invoice_items
        UNION ALL SELECT 1 FROM campaign_funds
        UNION ALL SELECT 1 FROM fund_contributions
        UNION ALL SELECT 1 FROM receipts
    ) THEN
        RAISE EXCEPTION 'Migration 002 seed requires all seven new tables to be empty; no data was inserted';
    END IF;

    IF NOT EXISTS (SELECT 1 FROM users WHERE username = 'admin')
        OR NOT EXISTS (SELECT 1 FROM users WHERE username = 'thuquy')
        OR NOT EXISTS (SELECT 1 FROM apartments WHERE room_number = 'P.601')
        OR NOT EXISTS (SELECT 1 FROM apartments WHERE room_number = 'P.602')
        OR NOT EXISTS (SELECT 1 FROM apartments WHERE room_number = 'P.1204') THEN
        RAISE EXCEPTION 'Migration 002 seed requires existing Sprint 1 anchor rows (admin, thuquy, P.601, P.602, P.1204)';
    END IF;
END;
$$;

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
