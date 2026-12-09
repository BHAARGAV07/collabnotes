package com.collabnotes.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public final class WorkspaceRequests {
    private WorkspaceRequests() {
    }

    public record CreateWorkspaceRequest(
            @NotBlank @Size(max = 120) String name,
            @Size(max = 500) String description) {
    }

    public record UpdateWorkspaceRequest(
            @NotBlank @Size(max = 120) String name,
            @Size(max = 500) String description) {
    }

    public record AddMemberRequest(
            @NotBlank @Email @Size(max = 320) String email,
            @NotBlank String role) {
    }

    public record UpdateMemberRoleRequest(@NotBlank String role) {
    }
}
