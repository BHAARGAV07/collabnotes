package com.collabnotes.service;

import com.collabnotes.entity.Workspace;
import com.collabnotes.entity.WorkspaceMember;
import com.collabnotes.entity.WorkspaceRole;
import com.collabnotes.exception.ForbiddenException;
import com.collabnotes.exception.NotFoundException;
import com.collabnotes.repository.WorkspaceMemberRepository;
import com.collabnotes.repository.WorkspaceRepository;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class WorkspaceAccessService {
    private final WorkspaceRepository workspaceRepository;
    private final WorkspaceMemberRepository memberRepository;

    public WorkspaceAccessService(WorkspaceRepository workspaceRepository,
                                  WorkspaceMemberRepository memberRepository) {
        this.workspaceRepository = workspaceRepository;
        this.memberRepository = memberRepository;
    }

    public Workspace requireWorkspace(UUID workspaceId) {
        return workspaceRepository.findById(workspaceId)
                .orElseThrow(() -> new NotFoundException("Workspace not found"));
    }

    public WorkspaceMember requireMembership(UUID workspaceId, UUID userId) {
        requireWorkspace(workspaceId);
        return memberRepository.findByWorkspaceIdAndUserId(workspaceId, userId)
                .orElseThrow(() -> new ForbiddenException("You are not a member of this workspace"));
    }

    public WorkspaceMember requireOwner(UUID workspaceId, UUID userId) {
        WorkspaceMember membership = requireMembership(workspaceId, userId);
        if (membership.getRole() != WorkspaceRole.OWNER) {
            throw new ForbiddenException("Only the workspace owner can perform this action");
        }
        return membership;
    }

    public WorkspaceMember requireEditor(UUID workspaceId, UUID userId) {
        WorkspaceMember membership = requireMembership(workspaceId, userId);
        if (membership.getRole() == WorkspaceRole.VIEWER) {
            throw new ForbiddenException("Viewers cannot modify workspace pages");
        }
        return membership;
    }

    /** Acquires the workspace write lock before a hierarchy mutation. */
    public WorkspaceMember requireEditorForMutation(UUID workspaceId, UUID userId) {
        Workspace workspace = workspaceRepository.findByIdForUpdate(workspaceId)
                .orElseThrow(() -> new NotFoundException("Workspace not found"));
        WorkspaceMember membership = memberRepository.findByWorkspaceIdAndUserId(workspace.getId(), userId)
                .orElseThrow(() -> new ForbiddenException("You are not a member of this workspace"));
        if (membership.getRole() == WorkspaceRole.VIEWER) {
            throw new ForbiddenException("Viewers cannot modify workspace pages");
        }
        return membership;
    }
}
