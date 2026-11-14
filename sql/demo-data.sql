INSERT INTO employees (id, name, factory_id, active, password_hash)
VALUES (1, 'Alex Morgan', 1, true, '$2a$10$DY3YxrYaA7E7UCQRlwAF3e2EU86aU4Nf38uXIlX/EHFhGwYQ.iEHy'),
       (2, 'Jordan Lee', 2, true, '$2a$10$DY3YxrYaA7E7UCQRlwAF3e2EU86aU4Nf38uXIlX/EHFhGwYQ.iEHy'),
       (3, 'Casey Taylor', 1, false, '$2a$10$DY3YxrYaA7E7UCQRlwAF3e2EU86aU4Nf38uXIlX/EHFhGwYQ.iEHy')
ON CONFLICT (id) DO NOTHING;
