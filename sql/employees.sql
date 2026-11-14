CREATE TABLE IF NOT EXISTS employees (
    id integer PRIMARY KEY,
    name text NOT NULL,
    factory_id integer NOT NULL CHECK (factory_id > 0),
    active boolean NOT NULL DEFAULT true
);
