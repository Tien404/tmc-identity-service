-- Apply to an existing database before starting this version.
-- Existing employees have no login until a password hash is assigned.
ALTER TABLE employees ADD COLUMN IF NOT EXISTS password_hash text;
