package com.collabnotes.service;

import com.collabnotes.dto.WorkspaceMemberResponse;
import com.collabnotes.dto.WorkspaceRequests.AddMemberRequest;
import com.collabnotes.dto.WorkspaceRequests.UpdateMemberRoleRequest;
import com.collabnotes.entity.User;
import com.collabnotes.entity.WorkspaceMember;
import com.collabnotes.entity.WorkspaceRole;
import com.collabnotes.exception.BadRequestException;
import com.collabnotes.exception.ConflictException;
import com.collabnotes.exception.NotFoundException;
import com.collabnotes.repository.UserRepository;
import com.collabnotes.repository.WorkspaceMemberRepository;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WorkspaceMemberService {
    private final WorkspaceMemberRepository memberRepository;
    private final UserRepository userRepository;
    private final WorkspaceAccessService accessService;

    public WorkspaceMemberService(WorkspaceMemberRepository memberRepository,
                                  UserRepository userRepository,
                                  WorkspaceAccessService accessService) {
        this.memberRepository = memberRepository;
        this.userRepository = userRepository;
        this.accessService = accessService;
    }

    @Transactional(readOnly = true)
    public List<WorkspaceMemberResponse> list(UUID workspaceId, UUID userId) {
        accessService.requireMembership(workspaceId, userId);
        return memberRepository.findAllByWorkspaceIdOrderByJoinedAtAsc(workspaceId).stream()
                .map(WorkspaceMemberResponse::from)
                .toList();
    }

    @Transactional
    public WorkspaceMemberResponse add(UUID workspaceId, UUID ownerId, AddMemberRequest request) {
        var owner = accessService.requireOwner(workspaceId, ownerId);
        User user = userRepository.findByEmail(normalizeEmail(request.email()))
                .orElseThrow(() -> new NotFoundException("Registered user not found"));
        WorkspaceRole role = parseAssignableRole(request.role());
        if (memberRepository.existsByWorkspaceIdAndUserId(workspaceId, user.getId())) {
            throw new ConflictException("This user is already a workspace member");
        }
        try {
            return WorkspaceMemberResponse.from(memberRepository.save(
                    new WorkspaceMember(owner.getWorkspace(), user, role)));
        } catch (DataIntegrityViolationException exception) {
            throw new ConflictException("This user is already a workspace member");
        }
    }

    @Transactional
    public WorkspaceMemberResponse updateRole(UUID workspaceId, UUID ownerId, UUID memberId,
                                              UpdateMemberRoleRequest request) {
        accessService.requireOwner(workspaceId, ownerId);
        WorkspaceMember member = memberRepository.findByIdAndWorkspaceId(memberId, workspaceId)
                .orElseThrow(() -> new NotFoundException("Workspace member not found"));
        if (member.getRole() == WorkspaceRole.OWNER) {
            throw new BadRequestException("The workspace owner cannot be demoted");
        }
        member.changeRole(parseAssignableRole(request.role()));
        return WorkspaceMemberResponse.from(member);
    }

    @Transactional
    public void remove(UUID workspaceId, UUID ownerId, UUID memberId) {
        accessService.requireOwner(workspaceId, ownerId);
        WorkspaceMember member = memberRepository.findByIdAndWorkspaceId(memberId, workspaceId)
                .orElseThrow(() -> new NotFoundException("Workspace member not found"));
        if (member.getRole() == WorkspaceRole.OWNER) {
            throw new BadRequestException("The workspace owner cannot be removed");
        }
        memberRepository.delete(member);
    }

    @Transactional
    public void leave(UUID workspaceId, UUID userId) {
        WorkspaceMember member = accessService.requireMembership(workspaceId, userId);
        if (member.getRole() == WorkspaceRole.OWNER) {
            throw new ConflictException("The only workspace owner cannot leave");
        }
        memberRepository.delete(member);
    }

    private WorkspaceRole parseAssignableRole(String role) {
        try {
            WorkspaceRole parsed = WorkspaceRole.valueOf(role.trim().toUpperCase(Locale.ROOT));
            if (parsed == WorkspaceRole.OWNER) {
                throw new BadRequestException("OWNER cannot be assigned through member management");
            }
            return parsed;
        } catch (IllegalArgumentException exception) {
            throw new BadRequestException("Role must be EDITOR or VIEWER");
        }
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
