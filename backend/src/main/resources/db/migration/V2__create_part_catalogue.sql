-- pg_trgm compares groups of three letters, so "ledd" still finds "LED".
CREATE EXTENSION IF NOT EXISTS pg_trgm;

-- A group of similar parts. Picking "ESP boards" makes the app ask which one.
CREATE TABLE part_families (
    id         BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name       TEXT        NOT NULL CHECK (name <> ''),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE UNIQUE INDEX part_families_name_unique ON part_families (lower(name));

-- One exact kind of part, such as "ESP32-CAM".
CREATE TABLE part_types (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    family_id   BIGINT REFERENCES part_families (id),
    name        TEXT        NOT NULL CHECK (name <> ''),
    category    TEXT        NOT NULL CHECK (category <> ''),
    description TEXT        NOT NULL DEFAULT '',
    created_at  TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE UNIQUE INDEX part_types_name_unique ON part_types (lower(name));
CREATE INDEX part_types_family_id ON part_types (family_id);

-- Other names people type. One alias may fit several parts.
CREATE TABLE part_aliases (
    id           BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    part_type_id BIGINT      NOT NULL REFERENCES part_types (id) ON DELETE CASCADE,
    alias        TEXT        NOT NULL CHECK (alias <> ''),
    created_at   TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE UNIQUE INDEX part_aliases_unique ON part_aliases (part_type_id, lower(alias));

-- These make "contains" and typo searches fast.
CREATE INDEX part_families_name_search ON part_families USING gin (lower(name) gin_trgm_ops);
CREATE INDEX part_types_name_search ON part_types USING gin (lower(name) gin_trgm_ops);
CREATE INDEX part_aliases_alias_search ON part_aliases USING gin (lower(alias) gin_trgm_ops);
