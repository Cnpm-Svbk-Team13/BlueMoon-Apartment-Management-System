"""Isolated PostgreSQL 17 verification for Sprint 2-3-4 14-table schema & migration 002.

Covers #P08 (DB-234-01) and #P09 (DB-234-02):
1. Path A (fresh bootstrap): database/schema.sql + permissions.sql + seed_data.sql
2. Path B (Sprint 1 upgrade): Sprint 1 files at 12fd69f + migrations/002_sprint2_3_4_*.sql
3. Verifies 100% structural equivalence (tables, columns, constraints, indexes, triggers, privileges)
4. Runs database/tests/sprint2_3_4_schema_checks.sql against both databases.

Uses only Python stdlib + Docker. Never connects to a shared database.
"""
import argparse
import json
from pathlib import Path
import subprocess
import time
import uuid

ROOT = Path(__file__).resolve().parents[2]
SPRINT1_COMMIT = "12fd69f"
PARSER = argparse.ArgumentParser(description="Verify BlueMoon v1.0 14-table DDL and Migration 002 on isolated PostgreSQL")
PARSER.add_argument("--image", default="postgres:17-alpine", help="Docker PostgreSQL image")
ARGS = PARSER.parse_args()
IMAGE = ARGS.image
NAME = "bluemoon-v1-db-" + uuid.uuid4().hex[:10]
RESULTS = []


def docker(*args, **kwargs):
    return subprocess.run(
        ["docker", *args],
        text=True,
        encoding="utf-8",
        capture_output=True,
        timeout=90,
        **kwargs,
    )


def git_show(spec):
    r = subprocess.run(
        ["git", "show", spec],
        cwd=ROOT,
        text=True,
        encoding="utf-8",
        capture_output=True,
        timeout=30,
    )
    if r.returncode != 0:
        raise RuntimeError(f"git show {spec} failed: {r.stderr}")
    return r.stdout


def sql(statement, database="postgres"):
    return docker(
        "exec", "-i", NAME, "psql", "-X", "-U", "postgres", "-d", database,
        "-v", "ON_ERROR_STOP=1", "-v", "VERBOSITY=verbose", "-At",
        input=statement,
    )


def check(name, statement, database="postgres", state=None, value=None):
    r = sql(statement, database=database)
    ok = (r.returncode == 0) if state is None else (r.returncode != 0 and state in r.stderr)
    if value is not None:
        ok = ok and value in r.stdout.splitlines()
    RESULTS.append({"name": name, "passed": ok})
    print(("PASS " if ok else "FAIL ") + name, flush=True)
    if not ok:
        raise AssertionError(f"{name}\nSTDOUT:\n{r.stdout}\nSTDERR:\n{r.stderr}")
    return r.stdout


def snapshot_metadata(database):
    queries = {
        "tables": """
            SELECT tablename
            FROM pg_tables
            WHERE schemaname = 'public'
            ORDER BY tablename;
        """,
        "columns": """
            SELECT table_name || '|' || ordinal_position || '|' || column_name || '|' ||
                   data_type || '|' || COALESCE(character_maximum_length::text, '') || '|' ||
                   COALESCE(numeric_precision::text, '') || '|' ||
                   COALESCE(numeric_scale::text, '') || '|' || is_nullable || '|' ||
                   COALESCE(column_default, '')
            FROM information_schema.columns
            WHERE table_schema = 'public'
            ORDER BY table_name, ordinal_position;
        """,
        "constraints": """
            SELECT cls.relname::text || '|' || con.conname::text || '|' || con.contype::text || '|' ||
                   pg_get_constraintdef(con.oid, true)
            FROM pg_constraint con
            JOIN pg_class cls ON cls.oid = con.conrelid
            JOIN pg_namespace ns ON ns.oid = cls.relnamespace
            WHERE ns.nspname = 'public'
            ORDER BY cls.relname, con.conname;
        """,
        "indexes": """
            SELECT tablename || '|' || indexname || '|' || indexdef
            FROM pg_indexes
            WHERE schemaname = 'public'
            ORDER BY tablename, indexname;
        """,
        "triggers": """
            SELECT cls.relname || '|' || tg.tgname || '|' || pg_get_triggerdef(tg.oid, true)
            FROM pg_trigger tg
            JOIN pg_class cls ON cls.oid = tg.tgrelid
            JOIN pg_namespace ns ON ns.oid = cls.relnamespace
            WHERE ns.nspname = 'public' AND NOT tg.tgisinternal
            ORDER BY cls.relname, tg.tgname;
        """,
        "privileges": """
            SELECT table_name || '|' || privilege_type
            FROM information_schema.role_table_grants
            WHERE grantee = 'bluemoon_app' AND table_schema = 'public'
            ORDER BY table_name, privilege_type;
        """,
        "counts": """
            SELECT table_name || ':' ||
                   (xpath('/row/cnt/text()', xml_forest))[1]::text
            FROM (
                SELECT tablename AS table_name,
                       query_to_xml(format('SELECT count(*) AS cnt FROM %I', tablename), false, true, '') AS xml_forest
                FROM pg_tables
                WHERE schemaname = 'public'
            ) t
            ORDER BY table_name;
        """,
    }
    snapshot = {}
    for key, query in queries.items():
        r = sql(query, database=database)
        if r.returncode != 0:
            raise AssertionError(f"Metadata query {key} failed on {database}: {r.stderr}")
        snapshot[key] = r.stdout.splitlines()
    return snapshot


try:
    r = docker(
        "run", "-d", "--name", NAME, "--network", "none",
        "-e", "POSTGRES_HOST_AUTH_METHOD=trust", IMAGE,
    )
    if r.returncode != 0:
        raise RuntimeError(r.stderr)
    for _ in range(60):
        if docker("exec", NAME, "pg_isready", "-U", "postgres").returncode == 0:
            break
        time.sleep(0.2)
    else:
        raise RuntimeError("PostgreSQL container never became ready")

    version = sql("SHOW server_version;").stdout.strip()
    check("create role bluemoon_app", "CREATE ROLE bluemoon_app NOLOGIN;")
    check("create db_fresh and db_upgrade", "CREATE DATABASE db_fresh;\nCREATE DATABASE db_upgrade;")

    # --- Path A: Fresh 14-table bootstrap ---
    schema_v1 = (ROOT / "database/schema.sql").read_text(encoding="utf-8")
    perms_v1 = (ROOT / "database/permissions.sql").read_text(encoding="utf-8")
    seed_v1 = (ROOT / "database/seed_data.sql").read_text(encoding="utf-8")

    check("fresh: apply schema.sql", schema_v1, database="db_fresh")
    check("fresh: 14 tables present", "SELECT count(*) FROM pg_tables WHERE schemaname='public';",
          database="db_fresh", value="14")
    check("fresh: repeated schema.sql rejected", schema_v1, database="db_fresh", state="42P07")
    check("fresh: apply permissions.sql", perms_v1, database="db_fresh")
    check("fresh: apply seed_data.sql", seed_v1, database="db_fresh")
    check("fresh: repeated seed_data.sql rejected", seed_v1, database="db_fresh", state="P0001")

    # --- Path B: Sprint 1 baseline + Migration 002 ---
    s1_schema = git_show(f"{SPRINT1_COMMIT}:database/schema.sql")
    s1_perms = git_show(f"{SPRINT1_COMMIT}:database/permissions.sql")
    s1_seed = git_show(f"{SPRINT1_COMMIT}:database/seed_data.sql")

    mig_schema = (ROOT / "database/migrations/002_sprint2_3_4_schema.sql").read_text(encoding="utf-8")
    mig_perms = (ROOT / "database/migrations/002_sprint2_3_4_permissions.sql").read_text(encoding="utf-8")
    mig_seed = (ROOT / "database/migrations/002_sprint2_3_4_seed.sql").read_text(encoding="utf-8")

    check("upgrade: apply Sprint 1 schema.sql", s1_schema, database="db_upgrade")
    check("upgrade: 7 Sprint 1 tables present", "SELECT count(*) FROM pg_tables WHERE schemaname='public';",
          database="db_upgrade", value="7")
    check("upgrade: apply Sprint 1 permissions.sql", s1_perms, database="db_upgrade")
    check("upgrade: apply Sprint 1 seed_data.sql", s1_seed, database="db_upgrade")

    check("upgrade: apply 002_sprint2_3_4_schema.sql", mig_schema, database="db_upgrade")
    check("upgrade: 14 tables present after migration", "SELECT count(*) FROM pg_tables WHERE schemaname='public';",
          database="db_upgrade", value="14")
    check("upgrade: repeated 002_schema rejected", mig_schema, database="db_upgrade", state="42701")
    check("upgrade: apply 002_sprint2_3_4_permissions.sql", mig_perms, database="db_upgrade")
    check("upgrade: apply 002_sprint2_3_4_seed.sql", mig_seed, database="db_upgrade")
    check("upgrade: repeated 002_seed rejected", mig_seed, database="db_upgrade", state="P0001")

    # --- Structural & Data Equivalence (Path A == Path B) ---
    fresh_meta = snapshot_metadata("db_fresh")
    upgrade_meta = snapshot_metadata("db_upgrade")
    for category in ("tables", "columns", "constraints", "indexes", "triggers", "privileges", "counts"):
        ok = fresh_meta[category] == upgrade_meta[category]
        RESULTS.append({"name": f"equivalence: {category}", "passed": ok})
        print(("PASS " if ok else "FAIL ") + f"equivalence: {category}", flush=True)
        if not ok:
            fresh_only = sorted(set(fresh_meta[category]) - set(upgrade_meta[category]))
            upgrade_only = sorted(set(upgrade_meta[category]) - set(fresh_meta[category]))
            raise AssertionError(
                f"Mismatch in {category}:\n"
                f"  Fresh only:   {fresh_only}\n"
                f"  Upgrade only: {upgrade_only}\n"
                f"  Fresh full:   {fresh_meta[category]}\n"
                f"  Upgrade full: {upgrade_meta[category]}"
            )

    # Ensure zero DELETE privileges anywhere for bluemoon_app (Option 1)
    delete_grants = [p for p in fresh_meta["privileges"] if p.endswith("|DELETE")]
    ok = len(delete_grants) == 0
    RESULTS.append({"name": "option 1: zero DELETE grants for bluemoon_app", "passed": ok})
    print(("PASS " if ok else "FAIL ") + "option 1: zero DELETE grants for bluemoon_app", flush=True)
    if not ok:
        raise AssertionError(f"Unexpected DELETE grants: {delete_grants}")

    # --- Run domain & privilege check suite on both DBs ---
    checks_sql = (ROOT / "database/tests/sprint2_3_4_schema_checks.sql").read_text(encoding="utf-8")
    check("fresh: sprint2_3_4_schema_checks.sql", checks_sql, database="db_fresh")
    check("upgrade: sprint2_3_4_schema_checks.sql", checks_sql, database="db_upgrade")

    print(json.dumps({
        "image": IMAGE,
        "postgres": version,
        "passed": len(RESULTS),
        "tables": len(fresh_meta["tables"]),
        "counts": fresh_meta["counts"],
    }, ensure_ascii=False), flush=True)
finally:
    docker("rm", "-f", NAME)
