-- Synthetic test-only role for ephemeral Testcontainers PostgreSQL instances (QA-01 / Issue #15).
-- Must run before database/permissions.sql; never use on shared or production databases.
DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'bluemoon_app') THEN
        CREATE ROLE bluemoon_app
            LOGIN
            NOSUPERUSER
            NOCREATEDB
            NOCREATEROLE
            NOINHERIT
            PASSWORD 'bluemoon_test_pw';
    END IF;
END;
$$;
