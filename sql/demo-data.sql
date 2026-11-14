INSERT INTO employees (id, name, factory_id, active)
VALUES (1, 'Alex Morgan', 1, true),
       (2, 'Jordan Lee', 2, true),
       (3, 'Casey Taylor', 1, false)
ON CONFLICT (id) DO NOTHING;
