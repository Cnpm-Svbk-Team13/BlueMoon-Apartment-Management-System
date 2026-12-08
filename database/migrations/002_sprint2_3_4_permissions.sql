-- BlueMoon BFMS - Migration 002: Sprint 2-3-4 application privileges, PostgreSQL 16/17.
-- Run as database/schema owner AFTER 002_sprint2_3_4_schema.sql.
-- Least privilege (Option 1): bluemoon_app has NO DELETE on any of the 14 tables.
-- psql --set=ON_ERROR_STOP=1 --file=database/migrations/002_sprint2_3_4_permissions.sql.

BEGIN;

DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'bluemoon_app') THEN
        RAISE EXCEPTION 'Role bluemoon_app does not exist; create it outside Git first';
    END IF;
END;
$$;

REVOKE ALL ON resident_documents, fee_types, invoices, invoice_items,
    campaign_funds, fund_contributions, receipts FROM bluemoon_app;

GRANT SELECT, INSERT, UPDATE
    ON fee_types, invoices, campaign_funds
    TO bluemoon_app;

GRANT SELECT, INSERT
    ON resident_documents, invoice_items, fund_contributions, receipts
    TO bluemoon_app;

REVOKE ALL ON ALL SEQUENCES IN SCHEMA public FROM bluemoon_app;
GRANT USAGE, SELECT ON ALL SEQUENCES IN SCHEMA public TO bluemoon_app;

COMMIT;
