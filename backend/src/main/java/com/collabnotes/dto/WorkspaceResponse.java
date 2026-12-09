package com.collabnotes.dto;

import com.collabnotes.entity.Workspace;
import com.collabnotes.entity.WorkspaceRole;
import com.collabnotes.repository.WorkspaceSummaryProjection;
import java.time.Instant;
import java.util.UUID;

public record WorkspaceResponse(
        UUID id,
        String name,
        String description,
        UUID createdBy,
        WorkspaceRole currentUserRole,
        Instant createdAt,
        Instant updatedAt) {

    public static WorkspaceResponse from(Workspace workspace, WorkspaceRole role) {
        return new WorkspaceResponse(workspace.getId(), workspace.getName(), workspace.getDescription(),
                workspace.getCreatedBy().getId(), role, workspace.getCreatedAt(), workspace.getUpdatedAt());
    }

    public static WorkspaceResponse from(WorkspaceSummaryProjection projection) {
        return new WorkspaceResponse(projection.getId(), projection.getName(), projection.getDescription(),
                projection.getCreatedById(), projection.getCurrentRole(), projection.getCreatedAt(), projection.getUpdatedAt());
    }
}
