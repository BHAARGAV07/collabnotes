package com.collabnotes.service;

import com.collabnotes.dto.WorkspaceRequests.CreateWorkspaceRequest;
import com.collabnotes.dto.WorkspaceRequests.UpdateWorkspaceRequest;
import com.collabnotes.dto.WorkspaceResponse;
import com.collabnotes.entity.User;
import com.collabnotes.entity.Workspace;
import com.collabnotes.entity.WorkspaceMember;
import com.collabnotes.entity.WorkspaceRole;
import com.collabnotes.exception.NotFoundException;
import com.collabnotes.repository.UserRepository;
import com.collabnotes.repository.WorkspaceMemberRepository;
import com.collabnotes.repository.WorkspaceRepository;
import java.util.List;
import java.util.UUID;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WorkspaceService {
    private final WorkspaceRepository workspaceRepository;
    private final WorkspaceMemberRepository memberRepository;
    private final UserRepository userRepository;
    private final WorkspaceAccessService accessService;

    public WorkspaceService(WorkspaceRepository workspaceRepository,
                            WorkspaceMemberRepository memberRepository,
                            UserRepository userRepository,
                            WorkspaceAccessService accessService) {
        this.workspaceRepository = workspaceRepository;
        this.memberRepository = memberRepository;
        this.userRepository = userRepository;
        this.accessService = accessService;
    }

    @Transactional
    public WorkspaceResponse create(UUID userId, CreateWorkspaceRequest request) {
        User creator = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found"));
        Workspace workspace = workspaceRepository.save(
                new Workspace(request.name().trim(), normalizeDescription(request.description()), creator));
        try {
            memberRepository.save(new WorkspaceMember(workspace, creator, WorkspaceRole.OWNER));
        } catch (DataIntegrityViolationException exception) {
            throw new IllegalStateException("Workspace owner membership could not be created", exception);
        }
        return WorkspaceResponse.from(workspace, WorkspaceRole.OWNER);
    }

    @Transactional(readOnly = true)
    public List<WorkspaceResponse> list(UUID userId) {
        return workspaceRepository.findSummariesForUser(userId).stream()
                .map(WorkspaceResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public WorkspaceResponse get(UUID workspaceId, UUID userId) {
        var membership = accessService.requireMembership(workspaceId, userId);
        return WorkspaceResponse.from(membership.getWorkspace(), membership.getRole());
    }

    @Transactional
    public WorkspaceResponse update(UUID workspaceId, UUID userId, UpdateWorkspaceRequest request) {
        var membership = accessService.requireOwner(workspaceId, userId);
        Workspace workspace = membership.getWorkspace();
        workspace.updateDetails(request.name().trim(), normalizeDescription(request.description()));
        return WorkspaceResponse.from(workspace, WorkspaceRole.OWNER);
    }

    @Transactional
    public void delete(UUID workspaceId, UUID userId) {
        Workspace workspace = accessService.requireOwner(workspaceId, userId).getWorkspace();
        workspaceRepository.delete(workspace);
    }

    private String normalizeDescription(String description) {
        return description == null || description.isBlank() ? null : description.trim();
    }
}
