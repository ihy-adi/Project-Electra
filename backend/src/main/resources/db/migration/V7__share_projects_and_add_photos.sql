-- The secret part of a project's share link. Empty means the project is not shared.
ALTER TABLE projects ADD COLUMN share_token TEXT UNIQUE;

-- The pictures are files; the table only knows their names.
CREATE TABLE project_photos (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    project_id  BIGINT      NOT NULL REFERENCES projects (id) ON DELETE CASCADE,
    storage_key TEXT        NOT NULL UNIQUE,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX project_photos_project_id ON project_photos (project_id);
