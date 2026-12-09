package com.collabnotes.dto;

import com.collabnotes.entity.WorkspaceMember;
import com.collabnotes.entity.WorkspaceRole;
import java.time.Instant;
import java.util.UUID;

public record WorkspaceMemberResponse(
        UUID id,
        UUID userId,
        String fullName,
        String email,
        WorkspaceRole role,
        Instant joinedAt) {

    public static WorkspaceMemberResponse from(WorkspaceMember member) {
        return new WorkspaceMemberResponse(member.getId(), member.getUser().getId(), member.getUser().getFullName(),
                member.getUser().getEmail(), member.getRole(), member.getJoinedAt());
    }
}
