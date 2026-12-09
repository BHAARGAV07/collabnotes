package com.collabnotes.repository;

import com.collabnotes.entity.WorkspaceRole;
import java.time.Instant;
import java.util.UUID;

public interface WorkspaceSummaryProjection {
    UUID getId();
    String getName();
    String getDescription();
    UUID getCreatedById();
    WorkspaceRole getCurrentRole();
    Instant getCreatedAt();
    Instant getUpdatedAt();
}
