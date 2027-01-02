ALTER TABLE users ADD COLUMN role TEXT NOT NULL DEFAULT 'user' CHECK (role IN ('user', 'admin'));

-- The parts somebody owns. Ticking a part twice changes the quantity instead of adding a row.
CREATE TABLE user_parts (
    user_id      BIGINT  NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    part_type_id BIGINT  NOT NULL REFERENCES part_types (id),
    quantity     INTEGER NOT NULL CHECK (quantity > 0),
    PRIMARY KEY (user_id, part_type_id)
);

CREATE INDEX user_parts_part_type_id ON user_parts (part_type_id);

-- Parts that users miss in the catalogue. An admin decides; part_type_id is filled in on approval.
CREATE TABLE part_suggestions (
    id           BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id      BIGINT      NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    name         TEXT        NOT NULL CHECK (name <> ''),
    note         TEXT        NOT NULL DEFAULT '',
    status       TEXT        NOT NULL DEFAULT 'pending' CHECK (status IN ('pending', 'approved', 'rejected')),
    part_type_id BIGINT REFERENCES part_types (id),
    created_at   TIMESTAMPTZ NOT NULL DEFAULT now(),
    CHECK ((status = 'approved') = (part_type_id IS NOT NULL))
);

-- One person cannot have the same name waiting twice.
CREATE UNIQUE INDEX part_suggestions_waiting_unique ON part_suggestions (user_id, lower(name)) WHERE status = 'pending';
CREATE INDEX part_suggestions_part_type_id ON part_suggestions (part_type_id);
