CREATE TABLE projects (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    owner_id    BIGINT      NOT NULL REFERENCES users (id),
    title       TEXT        NOT NULL CHECK (title <> ''),
    description TEXT        NOT NULL,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX projects_owner_id ON projects (owner_id);

-- What a project needs. Pointing at the catalogue is what lets us compare it with the parts someone owns.
CREATE TABLE project_parts (
    project_id   BIGINT  NOT NULL REFERENCES projects (id) ON DELETE CASCADE,
    part_type_id BIGINT  NOT NULL REFERENCES part_types (id),
    quantity     INTEGER NOT NULL CHECK (quantity > 0),
    PRIMARY KEY (project_id, part_type_id)
);

CREATE INDEX project_parts_part_type_id ON project_parts (part_type_id);
