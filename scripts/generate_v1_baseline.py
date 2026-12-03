#!/usr/bin/env python3
"""Normalize a pg_dump --schema-only export into a Flyway V1__baseline.sql.

Strips pg_dump/psql-specific artifacts that Flyway cannot execute:
  - the header preamble (SET ... statements, pg_dump version comments)
  - psql 18 \\restrict / \\unrestrict meta-command lines
  - the flyway_schema_history table and its constraint (Flyway manages it)
  - trailing "dump complete" marker
Keeps: CREATE TABLE / SEQUENCE / INDEX, ALTER TABLE ADD CONSTRAINT (FKs),
CHECK constraints, defaults, and all schema objects in dependency order.
"""
import sys

SRC = sys.argv[1]
DST = sys.argv[2]

HEADER = """-- ============================================================================
-- Edupack ERP - V1 baseline (generated {generated})
-- ============================================================================
-- Immutable schema baseline produced by:
--   1. Clean boot of the application against an empty PostgreSQL database
--      (spring.jpa.hibernate.ddl-auto: update)
--   2. pg_dump --schema-only --no-owner --no-privileges
--   3. Normalization by scripts/generate_v1_baseline.py
--
-- RULES:
--   * NEVER edit this file once applied. Schema changes after V1 are new
--     V{{n}} migrations.
--   * spring.jpa.hibernate.ddl-auto is 'validate': entity mappings must
--     match this schema exactly.
-- ============================================================================

"""

IN_DUMP = False  # set when inside the flyway_schema_history table block
lines_out = []
with open(SRC, encoding="utf-8", errors="replace") as fh:
    lines = fh.readlines()

i = 0
n = len(lines)
while i < n:
    line = lines[i]
    stripped = line.strip()

    # Drop psql meta-commands (pg_dump 18)
    if stripped.startswith("\\restrict") or stripped.startswith("\\unrestrict"):
        i += 1
        continue

    # Drop the whole preamble: from the first "-- PostgreSQL database dump"
    # through the last "SET row_security" line.
    if "PostgreSQL database dump" in line:
        # skip until we pass the SET block (starts at "SET statement_timeout")
        while i < n and not lines[i].startswith("SET statement_timeout"):
            i += 1
        while i < n and lines[i].startswith("SET "):
            i += 1
        # now at "SET default_tablespace" or "SET default_table_access_method" or "CREATE TABLE"
        continue

    # Drop remaining standalone SET / set_config session lines
    if line.startswith("SET ") or "set_config('search_path'" in line:
        i += 1
        continue

    # Skip ALL flyway_schema_history artifacts (table block, pk, index).
    if "flyway_schema_history" in line:
        # If this is the CREATE TABLE statement start, skip the whole block
        # (multi-line, ends with the closing ');').
        if line.startswith("CREATE TABLE public.flyway_schema_history"):
            while i < n and not stripped.endswith(";"):
                i += 1
                stripped = lines[i].strip()
            i += 1
            continue
        # Any other line mentioning the table (comments, CONSTRAINT, ALTER,
        # CREATE INDEX) is dropped outright.
        i += 1
        continue

    # Drop trailing dump-complete marker
    if "PostgreSQL database dump complete" in line:
        i += 1
        continue

    # Drop the "-- Dumped from/dumped by" version comments (kept inside preamble
    # region already skipped) and stray empty comment delimiters at end.
    if stripped.startswith("-- Dumped from") or stripped.startswith("-- Dumped by"):
        i += 1
        continue

    lines_out.append(line)
    i += 1

# Collapse runs of 3+ blank lines to a single blank line
collapsed = []
blank = 0
for line in lines_out:
    if line.strip() == "":
        blank += 1
        if blank > 2:
            continue
    else:
        blank = 0
    collapsed.append(line)

with open(DST, "w", encoding="utf-8", newline="\n") as fh:
    fh.write(HEADER.format(generated="2026-08-13"))
    fh.writelines(collapsed)

print(f"wrote {DST}")
