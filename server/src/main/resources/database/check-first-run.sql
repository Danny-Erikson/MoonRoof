BEGIN IMMEDIATE;

-- Capture the state before creating tables. Never add sample accounts or restore
-- deleted screens in an existing database, even if all its rows were removed.
CREATE TEMP TABLE FirstRun AS
SELECT 1 WHERE NOT EXISTS (
    SELECT 1 FROM main.sqlite_schema WHERE type = 'table' AND name NOT GLOB 'sqlite_*'
);
