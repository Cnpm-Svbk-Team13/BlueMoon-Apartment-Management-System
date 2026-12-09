-- BlueMoon BFMS - Migration 002: Sprint 2-3-4 schema expansion (7 -> 14 tables), PostgreSQL 16/17.
-- Traceability: US-002..US-011 (RAW-003..028), DB-234-01 (#P08).
-- EXISTING SPRINT 1 DATABASE ONLY. Do NOT use on an empty database (use database/schema.sql instead).
-- No DROP/TRUNCATE. Run once as schema owner after Sprint 1 bootstrap:
-- psql --set=ON_ERROR_STOP=1 --file=database/migrations/002_sprint2_3_4_schema.sql.

BEGIN;

-- 1. Extend persons with optional national ID issue metadata (US-002 AC 1).
ALTER TABLE persons
    ADD COLUMN national_id_issue_date DATE,
    ADD COLUMN national_id_issue_place VARCHAR(150),
    ADD CONSTRAINT chk_persons_national_id_issue_place CHECK (
        national_id_issue_place IS NULL OR (
            national_id_issue_place = btrim(national_id_issue_place)
            AND national_id_issue_place <> ''
        )
    );

-- 8. Resident supporting documents metadata (US-002 AC 4).
-- Binary payloads are stored outside the database using randomized filenames.
CREATE TABLE resident_documents (
    id BIGSERIAL PRIMARY KEY,
    resident_id BIGINT NOT NULL REFERENCES residents(id) ON DELETE RESTRICT,
    document_type VARCHAR(30) NOT NULL CHECK (
        document_type IN ('CCCD_FRONT', 'CCCD_BACK', 'RENTAL_CONTRACT', 'OTHER')
    ),
    original_filename VARCHAR(255) NOT NULL CHECK (
        original_filename = btrim(original_filename) AND original_filename <> ''
    ),
    stored_filename VARCHAR(255) NOT NULL UNIQUE CHECK (
        stored_filename = btrim(stored_filename)
        AND stored_filename <> ''
        AND stored_filename !~ '[/\\]'
    ),
    content_type VARCHAR(100) NOT NULL CHECK (
        content_type IN ('image/jpeg', 'image/png', 'image/webp', 'application/pdf')
    ),
    file_size_bytes BIGINT NOT NULL CHECK (file_size_bytes BETWEEN 1 AND 5242880),
    uploaded_by_user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE RESTRICT,
    uploaded_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 9. Mandatory fee schedules per usable square meter (US-005, Circular 02/2016/TT-BXD).
CREATE TABLE fee_types (
    id BIGSERIAL PRIMARY KEY,
    fee_code VARCHAR(30) NOT NULL UNIQUE CHECK (
        fee_code = upper(btrim(fee_code)) AND fee_code <> ''
    ),
    fee_name VARCHAR(150) NOT NULL CHECK (
        fee_name = btrim(fee_name) AND fee_name <> ''
    ),
    category VARCHAR(30) NOT NULL CHECK (
        category IN ('SERVICE_MANDATORY', 'MANAGEMENT_MANDATORY')
    ),
    unit_price DECIMAL(12, 2) NOT NULL,
    calculation_unit VARCHAR(30) NOT NULL DEFAULT 'VND_PER_SQM_MONTH' CHECK (
        calculation_unit IN ('VND_PER_SQM_MONTH')
    ),
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    description TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_fee_types_unit_price_bounds CHECK (
        (category = 'SERVICE_MANDATORY' AND unit_price BETWEEN 2500.00 AND 16500.00)
        OR (category = 'MANAGEMENT_MANDATORY' AND unit_price >= 7000.00)
    )
);

-- 10. Monthly mandatory fee invoices with optimistic locking @Version (US-006, US-007, US-011).
CREATE TABLE invoices (
    id BIGSERIAL PRIMARY KEY,
    invoice_code VARCHAR(50) NOT NULL UNIQUE CHECK (
        invoice_code = upper(btrim(invoice_code)) AND invoice_code <> ''
    ),
    apartment_id BIGINT NOT NULL REFERENCES apartments(id) ON DELETE RESTRICT,
    period_month INTEGER NOT NULL CHECK (period_month BETWEEN 1 AND 12),
    period_year INTEGER NOT NULL CHECK (period_year BETWEEN 2020 AND 2100),
    area_sqm_snapshot DECIMAL(12, 2) NOT NULL CHECK (area_sqm_snapshot > 0),
    total_amount DECIMAL(12, 2) NOT NULL CHECK (total_amount >= 0),
    payment_status VARCHAR(20) NOT NULL DEFAULT 'UNPAID' CHECK (
        payment_status IN ('UNPAID', 'PAID')
    ),
    due_date DATE NOT NULL,
    paid_at TIMESTAMPTZ,
    paid_by_user_id BIGINT REFERENCES users(id) ON DELETE RESTRICT,
    version BIGINT NOT NULL DEFAULT 0 CHECK (version >= 0),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_invoices_apartment_period UNIQUE (apartment_id, period_month, period_year),
    CONSTRAINT chk_invoices_payment_consistency CHECK (
        (payment_status = 'UNPAID' AND paid_at IS NULL AND paid_by_user_id IS NULL)
        OR (payment_status = 'PAID' AND paid_at IS NOT NULL AND paid_by_user_id IS NOT NULL)
    )
);

-- 11. Line items of mandatory monthly invoices (US-006).
CREATE TABLE invoice_items (
    id BIGSERIAL PRIMARY KEY,
    invoice_id BIGINT NOT NULL REFERENCES invoices(id) ON DELETE RESTRICT,
    fee_type_id BIGINT NOT NULL REFERENCES fee_types(id) ON DELETE RESTRICT,
    item_name VARCHAR(150) NOT NULL CHECK (
        item_name = btrim(item_name) AND item_name <> ''
    ),
    quantity DECIMAL(12, 2) NOT NULL CHECK (quantity > 0),
    unit_price DECIMAL(12, 2) NOT NULL CHECK (unit_price > 0),
    amount DECIMAL(12, 2) NOT NULL CHECK (amount = ROUND(quantity * unit_price, 2)),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_invoice_items_invoice_fee UNIQUE (invoice_id, fee_type_id)
);

-- 12. Voluntary fundraising campaigns (US-008, Decree 93/2021/ND-CP).
CREATE TABLE campaign_funds (
    id BIGSERIAL PRIMARY KEY,
    fund_code VARCHAR(30) NOT NULL UNIQUE CHECK (
        fund_code = upper(btrim(fund_code)) AND fund_code <> ''
    ),
    fund_name VARCHAR(150) NOT NULL CHECK (
        fund_name = btrim(fund_name) AND fund_name <> ''
    ),
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    purpose TEXT,
    recipient_organization VARCHAR(200),
    target_amount DECIMAL(12, 2) CHECK (target_amount IS NULL OR target_amount >= 0),
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'CLOSED')),
    created_by_user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE RESTRICT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_campaign_funds_dates CHECK (end_date >= start_date)
);

-- 13. Pay-as-you-wish voluntary fund contributions >= 0 VND (US-009, US-010, Decree 93/2021/ND-CP).
CREATE TABLE fund_contributions (
    id BIGSERIAL PRIMARY KEY,
    fund_id BIGINT NOT NULL REFERENCES campaign_funds(id) ON DELETE RESTRICT,
    apartment_id BIGINT NOT NULL REFERENCES apartments(id) ON DELETE RESTRICT,
    contributor_name VARCHAR(100) NOT NULL CHECK (
        contributor_name = btrim(contributor_name) AND contributor_name <> ''
    ),
    amount DECIMAL(12, 2) NOT NULL CHECK (amount >= 0),
    payment_method VARCHAR(20) NOT NULL CHECK (payment_method IN ('CASH', 'BANK_TRANSFER')),
    notes TEXT,
    recorded_by_user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE RESTRICT,
    contributed_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 14. Append-only financial receipts enforcing strict XOR separation (US-007, US-009).
CREATE TABLE receipts (
    id BIGSERIAL PRIMARY KEY,
    receipt_code VARCHAR(50) NOT NULL UNIQUE CHECK (
        receipt_code = upper(btrim(receipt_code)) AND receipt_code <> ''
    ),
    receipt_type VARCHAR(20) NOT NULL CHECK (
        receipt_type IN ('MANDATORY_FEE', 'VOLUNTARY_FUND')
    ),
    invoice_id BIGINT UNIQUE REFERENCES invoices(id) ON DELETE RESTRICT,
    fund_contribution_id BIGINT UNIQUE REFERENCES fund_contributions(id) ON DELETE RESTRICT,
    payer_name VARCHAR(100) NOT NULL CHECK (
        payer_name = btrim(payer_name) AND payer_name <> ''
    ),
    total_amount DECIMAL(12, 2) NOT NULL CHECK (total_amount >= 0),
    payment_method VARCHAR(20) NOT NULL CHECK (payment_method IN ('CASH', 'BANK_TRANSFER')),
    issued_by_user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE RESTRICT,
    issued_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_receipts_xor_source CHECK (
        (receipt_type = 'MANDATORY_FEE' AND invoice_id IS NOT NULL AND fund_contribution_id IS NULL)
        OR (receipt_type = 'VOLUNTARY_FUND' AND invoice_id IS NULL AND fund_contribution_id IS NOT NULL)
    )
);

-- Indexes for Sprint 2-3-4 FK and reporting queries.
CREATE INDEX idx_resident_documents_resident ON resident_documents(resident_id);
CREATE INDEX idx_resident_documents_uploader ON resident_documents(uploaded_by_user_id);
CREATE INDEX idx_invoices_period_status ON invoices(period_year, period_month, payment_status);
CREATE INDEX idx_invoices_paid_by ON invoices(paid_by_user_id);
CREATE INDEX idx_invoice_items_fee_type ON invoice_items(fee_type_id);
CREATE INDEX idx_campaign_funds_status_dates ON campaign_funds(status, start_date, end_date);
CREATE INDEX idx_campaign_funds_creator ON campaign_funds(created_by_user_id);
CREATE INDEX idx_fund_contributions_fund_time ON fund_contributions(fund_id, contributed_at);
CREATE INDEX idx_fund_contributions_apartment ON fund_contributions(apartment_id);
CREATE INDEX idx_fund_contributions_recorder ON fund_contributions(recorded_by_user_id);
CREATE INDEX idx_receipts_type_time ON receipts(receipt_type, issued_at);
CREATE INDEX idx_receipts_issuer ON receipts(issued_by_user_id);

-- Triggers for Sprint 2-3-4 mutable timestamps and append-only receipts.
CREATE TRIGGER trg_fee_types_updated_at
    BEFORE UPDATE ON fee_types
    FOR EACH ROW EXECUTE FUNCTION set_row_updated_at();
CREATE TRIGGER trg_invoices_updated_at
    BEFORE UPDATE ON invoices
    FOR EACH ROW EXECUTE FUNCTION set_row_updated_at();
CREATE TRIGGER trg_campaign_funds_updated_at
    BEFORE UPDATE ON campaign_funds
    FOR EACH ROW EXECUTE FUNCTION set_row_updated_at();
CREATE TRIGGER trg_receipts_append_only
    BEFORE UPDATE OR DELETE OR TRUNCATE ON receipts
    FOR EACH STATEMENT EXECUTE FUNCTION reject_history_mutation();

COMMIT;
