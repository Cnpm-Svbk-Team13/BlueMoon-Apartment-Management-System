-- BlueMoon BFMS - Sprint 2-3-4 PostgreSQL 17 constraint & privilege verification checks.
-- Covers #P08/#P09 (US-002..US-011):
--   * Circular 02/2016 fee bounds (SERVICE_MANDATORY 2500..16500, MANAGEMENT_MANDATORY >= 7000)
--   * Invoice uniqueness, payment consistency, and invoice_items rounding
--   * Campaign fund dates and Decree 93/2021 voluntary contribution >= 0 (accepts 0.00)
--   * Receipt strict XOR separation and append-only trigger (no UPDATE/DELETE/TRUNCATE)
--   * Resident document <= 5MB (5242880 bytes), MIME whitelist, and path-traversal guard
--   * Least-privilege Option 1 for role bluemoon_app (no DELETE anywhere, no UPDATE on immutable tables)
-- Run inside an isolated seeded database via:
--   psql --set=ON_ERROR_STOP=1 --file=database/tests/sprint2_3_4_schema_checks.sql

BEGIN;

-- 1. FeeType bounds (Circular 02/2016/TT-BXD)
DO $$
BEGIN
    INSERT INTO fee_types (fee_code, fee_name, category, unit_price)
    VALUES ('CHK-SVC-LOW', 'Dịch vụ dưới biên', 'SERVICE_MANDATORY', 2499.99);
    RAISE EXCEPTION 'Expected SERVICE_MANDATORY 2499.99 to be rejected';
EXCEPTION
    WHEN check_violation THEN NULL;
END;
$$;

DO $$
BEGIN
    INSERT INTO fee_types (fee_code, fee_name, category, unit_price)
    VALUES ('CHK-SVC-HIGH', 'Dịch vụ vượt biên', 'SERVICE_MANDATORY', 16500.01);
    RAISE EXCEPTION 'Expected SERVICE_MANDATORY 16500.01 to be rejected';
EXCEPTION
    WHEN check_violation THEN NULL;
END;
$$;

DO $$
BEGIN
    INSERT INTO fee_types (fee_code, fee_name, category, unit_price)
    VALUES ('CHK-MGT-LOW', 'Quản lý dưới 7000', 'MANAGEMENT_MANDATORY', 6999.99);
    RAISE EXCEPTION 'Expected MANAGEMENT_MANDATORY 6999.99 to be rejected';
EXCEPTION
    WHEN check_violation THEN NULL;
END;
$$;

INSERT INTO fee_types (fee_code, fee_name, category, unit_price) VALUES
    ('CHK-SVC-MIN', 'Biên dưới dịch vụ', 'SERVICE_MANDATORY', 2500.00),
    ('CHK-SVC-MAX', 'Biên trên dịch vụ', 'SERVICE_MANDATORY', 16500.00),
    ('CHK-MGT-MIN', 'Biên dưới quản lý', 'MANAGEMENT_MANDATORY', 7000.00);

-- 2. Invoices period uniqueness, payment consistency & invoice_items precision
DO $$
BEGIN
    INSERT INTO invoices (
        invoice_code, apartment_id, period_month, period_year,
        area_sqm_snapshot, total_amount, payment_status, due_date
    )
    SELECT 'INV-DUP-P602', id, 11, 2026, area_sqm, 100000.00, 'UNPAID', DATE '2026-11-15'
    FROM apartments WHERE room_number = 'P.602';
    RAISE EXCEPTION 'Expected duplicate (apartment_id, 11, 2026) invoice to be rejected';
EXCEPTION
    WHEN unique_violation THEN NULL;
END;
$$;

DO $$
BEGIN
    INSERT INTO invoices (
        invoice_code, apartment_id, period_month, period_year,
        area_sqm_snapshot, total_amount, payment_status, due_date
    )
    SELECT 'INV-BAD-PAID', id, 12, 2026, area_sqm, 100000.00, 'PAID', DATE '2026-12-15'
    FROM apartments WHERE room_number = 'P.602';
    RAISE EXCEPTION 'Expected PAID invoice without paid_at/paid_by_user_id to be rejected';
EXCEPTION
    WHEN check_violation THEN NULL;
END;
$$;

DO $$
BEGIN
    INSERT INTO invoices (
        invoice_code, apartment_id, period_month, period_year,
        area_sqm_snapshot, total_amount, payment_status, due_date, paid_at
    )
    SELECT 'INV-BAD-UNPAID', id, 12, 2026, area_sqm, 100000.00, 'UNPAID', DATE '2026-12-15', now()
    FROM apartments WHERE room_number = 'P.602';
    RAISE EXCEPTION 'Expected UNPAID invoice with paid_at to be rejected';
EXCEPTION
    WHEN check_violation THEN NULL;
END;
$$;

DO $$
BEGIN
    INSERT INTO invoice_items (invoice_id, fee_type_id, item_name, quantity, unit_price, amount)
    SELECT i.id, f.id, 'Sai tổng tiền', 75.50, 8000.00, 604000.01
    FROM invoices i
    JOIN fee_types f ON f.fee_code = 'CHK-SVC-MIN'
    WHERE i.invoice_code = 'INV-202611-P602';
    RAISE EXCEPTION 'Expected invoice_items amount mismatch to be rejected';
EXCEPTION
    WHEN check_violation THEN NULL;
END;
$$;

-- 3. Campaign funds date range & Decree 93/2021 voluntary contributions (>= 0, allows 0.00)
DO $$
BEGIN
    INSERT INTO campaign_funds (fund_code, fund_name, start_date, end_date, created_by_user_id)
    SELECT 'FUND-BAD-DATE', 'Quỹ sai ngày', DATE '2026-12-10', DATE '2026-12-09', id
    FROM users WHERE username = 'admin';
    RAISE EXCEPTION 'Expected campaign_funds end_date < start_date to be rejected';
EXCEPTION
    WHEN check_violation THEN NULL;
END;
$$;

DO $$
BEGIN
    INSERT INTO fund_contributions (
        fund_id, apartment_id, contributor_name, amount, payment_method, recorded_by_user_id
    )
    SELECT cf.id, a.id, 'Người nộp âm', -0.01, 'CASH', u.id
    FROM campaign_funds cf, apartments a, users u
    WHERE cf.fund_code = 'FUND-NGHEO-2026' AND a.room_number = 'P.1204' AND u.username = 'thuquy';
    RAISE EXCEPTION 'Expected negative fund contribution (-0.01) to be rejected';
EXCEPTION
    WHEN check_violation THEN NULL;
END;
$$;

INSERT INTO fund_contributions (
    fund_id, apartment_id, contributor_name, amount, payment_method, recorded_by_user_id
)
SELECT cf.id, a.id, 'Hoàng Cường Mẫu', 0.00, 'BANK_TRANSFER', u.id
FROM campaign_funds cf, apartments a, users u
WHERE cf.fund_code = 'FUND-NGHEO-2026' AND a.room_number = 'P.1204' AND u.username = 'thuquy';

-- 4. Receipts strict XOR & append-only immutability
DO $$
BEGIN
    INSERT INTO receipts (
        receipt_code, receipt_type, invoice_id, fund_contribution_id,
        payer_name, total_amount, payment_method, issued_by_user_id
    )
    SELECT 'RCP-BAD-NONE', 'MANDATORY_FEE', NULL, NULL, 'Test', 100.00, 'CASH', id
    FROM users WHERE username = 'thuquy';
    RAISE EXCEPTION 'Expected receipt with both XOR links NULL to be rejected';
EXCEPTION
    WHEN check_violation THEN NULL;
END;
$$;

DO $$
BEGIN
    INSERT INTO receipts (
        receipt_code, receipt_type, invoice_id, fund_contribution_id,
        payer_name, total_amount, payment_method, issued_by_user_id
    )
    SELECT 'RCP-BAD-BOTH', 'MANDATORY_FEE', i.id, fc.id, 'Test', 100.00, 'CASH', u.id
    FROM invoices i, fund_contributions fc, users u
    WHERE i.invoice_code = 'INV-202611-P602'
      AND fc.contributor_name = 'Hoàng Cường Mẫu'
      AND u.username = 'thuquy'
    LIMIT 1;
    RAISE EXCEPTION 'Expected receipt with both XOR links populated to be rejected';
EXCEPTION
    WHEN check_violation THEN NULL;
END;
$$;

DO $$
BEGIN
    INSERT INTO receipts (
        receipt_code, receipt_type, invoice_id, fund_contribution_id,
        payer_name, total_amount, payment_method, issued_by_user_id
    )
    SELECT 'RCP-BAD-MISMATCH', 'MANDATORY_FEE', NULL, fc.id, 'Test', 0.00, 'CASH', u.id
    FROM fund_contributions fc, users u
    WHERE fc.contributor_name = 'Hoàng Cường Mẫu' AND u.username = 'thuquy'
    LIMIT 1;
    RAISE EXCEPTION 'Expected MANDATORY_FEE receipt pointing to fund_contribution_id to be rejected';
EXCEPTION
    WHEN check_violation THEN NULL;
END;
$$;

DO $$
BEGIN
    UPDATE receipts SET total_amount = 0.00 WHERE receipt_code = 'RCP-FEE-202611-0001';
    RAISE EXCEPTION 'Expected UPDATE on receipts to be rejected by append-only trigger';
EXCEPTION
    WHEN check_violation THEN NULL;
END;
$$;

DO $$
BEGIN
    DELETE FROM receipts WHERE receipt_code = 'RCP-FEE-202611-0001';
    RAISE EXCEPTION 'Expected DELETE on receipts to be rejected by append-only trigger';
EXCEPTION
    WHEN check_violation THEN NULL;
END;
$$;

DO $$
BEGIN
    EXECUTE 'TRUNCATE TABLE receipts';
    RAISE EXCEPTION 'Expected TRUNCATE on receipts to be rejected by append-only trigger';
EXCEPTION
    WHEN check_violation THEN NULL;
END;
$$;

-- 5. Resident documents <= 5 MB, MIME whitelist & path traversal guard
DO $$
BEGIN
    INSERT INTO resident_documents (
        resident_id, document_type, original_filename, stored_filename,
        content_type, file_size_bytes, uploaded_by_user_id
    )
    SELECT r.id, 'CCCD_FRONT', 'too-big.pdf', 'uuid-too-big.pdf', 'application/pdf', 5242881, u.id
    FROM residents r, users u WHERE u.username = 'admin' LIMIT 1;
    RAISE EXCEPTION 'Expected resident_documents file_size_bytes > 5242880 to be rejected';
EXCEPTION
    WHEN check_violation THEN NULL;
END;
$$;

DO $$
BEGIN
    INSERT INTO resident_documents (
        resident_id, document_type, original_filename, stored_filename,
        content_type, file_size_bytes, uploaded_by_user_id
    )
    SELECT r.id, 'OTHER', 'zero.pdf', 'uuid-zero.pdf', 'application/pdf', 0, u.id
    FROM residents r, users u WHERE u.username = 'admin' LIMIT 1;
    RAISE EXCEPTION 'Expected resident_documents file_size_bytes = 0 to be rejected';
EXCEPTION
    WHEN check_violation THEN NULL;
END;
$$;

DO $$
BEGIN
    INSERT INTO resident_documents (
        resident_id, document_type, original_filename, stored_filename,
        content_type, file_size_bytes, uploaded_by_user_id
    )
    SELECT r.id, 'OTHER', 'bad.exe', 'uuid-bad.exe', 'application/x-msdownload', 1024, u.id
    FROM residents r, users u WHERE u.username = 'admin' LIMIT 1;
    RAISE EXCEPTION 'Expected disallowed MIME type to be rejected';
EXCEPTION
    WHEN check_violation THEN NULL;
END;
$$;

DO $$
BEGIN
    INSERT INTO resident_documents (
        resident_id, document_type, original_filename, stored_filename,
        content_type, file_size_bytes, uploaded_by_user_id
    )
    SELECT r.id, 'CCCD_FRONT', 'cccd.png', '../escape.png', 'image/png', 1024, u.id
    FROM residents r, users u WHERE u.username = 'admin' LIMIT 1;
    RAISE EXCEPTION 'Expected stored_filename with slash to be rejected';
EXCEPTION
    WHEN check_violation THEN NULL;
END;
$$;

-- 6. Least-privilege Option 1 checks for bluemoon_app (NO DELETE anywhere; NO UPDATE on immutable tables)
SET LOCAL ROLE bluemoon_app;

INSERT INTO resident_documents (
    resident_id, document_type, original_filename, stored_filename,
    content_type, file_size_bytes, uploaded_by_user_id
)
SELECT r.id, 'RENTAL_CONTRACT', 'hop-dong-5mb.pdf', 'e1e7b8f0-valid-5mb.pdf',
    'application/pdf', 5242880, u.id
FROM residents r, users u WHERE u.username = 'admin' LIMIT 1;

DO $$
BEGIN
    DELETE FROM resident_documents;
    RAISE EXCEPTION 'Expected bluemoon_app DELETE on resident_documents to be denied';
EXCEPTION
    WHEN insufficient_privilege THEN NULL;
END;
$$;

DO $$
BEGIN
    UPDATE resident_documents SET original_filename = 'tampered.pdf';
    RAISE EXCEPTION 'Expected bluemoon_app UPDATE on resident_documents to be denied';
EXCEPTION
    WHEN insufficient_privilege THEN NULL;
END;
$$;

DO $$
BEGIN
    DELETE FROM invoices;
    RAISE EXCEPTION 'Expected bluemoon_app DELETE on invoices to be denied';
EXCEPTION
    WHEN insufficient_privilege THEN NULL;
END;
$$;

DO $$
BEGIN
    UPDATE receipts SET payer_name = 'Tampered';
    RAISE EXCEPTION 'Expected bluemoon_app UPDATE on receipts to be denied';
EXCEPTION
    WHEN insufficient_privilege THEN NULL;
END;
$$;

DO $$
BEGIN
    UPDATE fund_contributions SET amount = 0.00;
    RAISE EXCEPTION 'Expected bluemoon_app UPDATE on fund_contributions to be denied';
EXCEPTION
    WHEN insufficient_privilege THEN NULL;
END;
$$;

DO $$
BEGIN
    UPDATE invoice_items SET amount = 0.00;
    RAISE EXCEPTION 'Expected bluemoon_app UPDATE on invoice_items to be denied';
EXCEPTION
    WHEN insufficient_privilege THEN NULL;
END;
$$;

RESET ROLE;

-- 7. Verify persons national_id_issue_date & national_id_issue_place columns work and reject blank place
DO $$
BEGIN
    UPDATE persons SET national_id_issue_place = '   ' WHERE national_id = '000000000001';
    RAISE EXCEPTION 'Expected blank national_id_issue_place to be rejected';
EXCEPTION
    WHEN check_violation THEN NULL;
END;
$$;

UPDATE persons
SET national_id_issue_date = DATE '2021-05-10',
    national_id_issue_place = 'Cục Cảnh sát QLHC về TTXH'
WHERE national_id = '000000000001';

ROLLBACK;
