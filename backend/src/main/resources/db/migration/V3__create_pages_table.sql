CREATE TABLE pages (
    id UUID PRIMARY KEY,
    workspace_id UUID NOT NULL,
    parent_id UUID NULL,
    title VARCHAR(200) NOT NULL,
    content JSONB NOT NULL,
    created_by UUID NOT NULL,
    position INTEGER NOT NULL DEFAULT 0,
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT pages_workspace_fk FOREIGN KEY (workspace_id) REFERENCES workspaces (id) ON DELETE CASCADE,
    CONSTRAINT pages_created_by_fk FOREIGN KEY (created_by) REFERENCES users (id),
    CONSTRAINT pages_id_workspace_unique UNIQUE (id, workspace_id),
    CONSTRAINT pages_parent_same_workspace_fk FOREIGN KEY (parent_id, workspace_id)
        REFERENCES pages (id, workspace_id) ON DELETE CASCADE,
    CONSTRAINT pages_parent_not_self_check CHECK (parent_id IS NULL OR parent_id <> id),
    CONSTRAINT pages_title_not_blank_check CHECK (length(btrim(title)) > 0),
    CONSTRAINT pages_position_nonnegative_check CHECK (position >= 0),
    CONSTRAINT pages_version_nonnegative_check CHECK (version >= 0),
    CONSTRAINT pages_content_document_check CHECK (
        jsonb_typeof(content) = 'object' AND content->>'type' = 'doc'
    )
);

CREATE INDEX pages_workspace_parent_position_idx
    ON pages (workspace_id, parent_id, position);

CREATE INDEX pages_workspace_updated_at_idx
    ON pages (workspace_id, updated_at DESC);

CREATE INDEX pages_parent_id_idx
    ON pages (parent_id);
