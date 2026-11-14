-- Assign the demo password 1 only to demo accounts without a password.
-- Existing password hashes are preserved.
UPDATE employees SET password_hash = '$2a$10$DY3YxrYaA7E7UCQRlwAF3e2EU86aU4Nf38uXIlX/EHFhGwYQ.iEHy'
WHERE password_hash IS NULL
  AND ((id = 1 AND name = 'Alex Morgan')
    OR (id = 2 AND name = 'Jordan Lee')
    OR (id = 3 AND name = 'Casey Taylor'));
