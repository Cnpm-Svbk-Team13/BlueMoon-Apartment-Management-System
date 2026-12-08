-- BlueMoon BFMS - Full v1.0 application privileges (14 tables), PostgreSQL 16/17.
-- Run as the database/schema owner AFTER schema.sql.
-- The DBA must create bluemoon_app separately and supply its password outside Git.
-- For upgrading an existing Sprint 1 database, use database/migrations/002_sprint2_3_4_permissions.sql.
-- psql --set=ON_ERROR_STOP=1 --file=database/permissions.sql.

BEGIN;

DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'bluemoon_app') THEN
        RAISE EXCEPTION 'Role bluemoon_app does not exist; create it outside Git first';
    END IF;
END;
$$;

REVOKE CREATE ON SCHEMA public FROM PUBLIC;
REVOKE CREATE ON SCHEMA public FROM bluemoon_app;
GRANT USAGE ON SCHEMA public TO bluemoon_app;

REVOKE ALL ON ALL TABLES IN SCHEMA public FROM bluemoon_app;
-- Least privilege (Option 1): bluemoon_app has NO DELETE on any table.
GRANT SELECT, INSERT, UPDATE
    ON persons, users, apartments, households, residents,
       fee_types, invoices, campaign_funds
    TO bluemoon_app;
GRANT SELECT, INSERT
    ON household_head_history, audit_logs,
       resident_documents, invoice_items, fund_contributions, receipts
    TO bluemoon_app;

REVOKE ALL ON ALL SEQUENCES IN SCHEMA public FROM bluemoon_app;
GRANT USAGE, SELECT ON ALL SEQUENCES IN SCHEMA public TO bluemoon_app;

REVOKE EXECUTE ON ALL FUNCTIONS IN SCHEMA public FROM PUBLIC;
GRANT EXECUTE ON ALL FUNCTIONS IN SCHEMA public TO bluemoon_app;
ALTER DEFAULT PRIVILEGES IN SCHEMA public REVOKE EXECUTE ON FUNCTIONS FROM PUBLIC;
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT EXECUTE ON FUNCTIONS TO bluemoon_app;

COMMIT;
