package com.collabnotes.service;

import com.collabnotes.dto.WorkspaceRequests.AddMemberRequest;
import com.collabnotes.dto.WorkspaceRequests.UpdateMemberRoleRequest;
import com.collabnotes.entity.User;
import com.collabnotes.entity.Workspace;
import com.collabnotes.entity.WorkspaceMember;
import com.collabnotes.entity.WorkspaceRole;
import com.collabnotes.exception.BadRequestException;
import com.collabnotes.exception.ConflictException;
import com.collabnotes.repository.UserRepository;
import com.collabnotes.repository.WorkspaceMemberRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WorkspaceMemberServiceTest {
    @Mock WorkspaceMemberRepository memberRepository;
    @Mock UserRepository userRepository;
    @Mock WorkspaceAccessService accessService;
    @InjectMocks WorkspaceMemberService memberService;

    @Test
    void ownerCanAddExistingEditorButOwnerRoleIsRejected() {
        User owner = new User("Owner", "owner@example.com", "hash");
        User member = new User("Member", "member@example.com", "hash");
        Workspace workspace = new Workspace("Team", null, owner);
        WorkspaceMember ownerMembership = new WorkspaceMember(workspace, owner, WorkspaceRole.OWNER);
        when(accessService.requireOwner(workspace.getId(), owner.getId())).thenReturn(ownerMembership);
        when(userRepository.findByEmail("member@example.com")).thenReturn(Optional.of(member));
        when(memberRepository.existsByWorkspaceIdAndUserId(workspace.getId(), member.getId())).thenReturn(false);
        when(memberRepository.save(any(WorkspaceMember.class))).thenAnswer(invocation -> invocation.getArgument(0));

        memberService.add(workspace.getId(), owner.getId(), new AddMemberRequest("member@example.com", "EDITOR"));

        verify(memberRepository).save(any(WorkspaceMember.class));
        assertThatThrownBy(() -> memberService.add(workspace.getId(), owner.getId(),
                new AddMemberRequest("member@example.com", "OWNER")))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    void duplicateMembershipIsRejected() {
        User owner = new User("Owner", "owner@example.com", "hash");
        User member = new User("Member", "member@example.com", "hash");
        Workspace workspace = new Workspace("Team", null, owner);
        when(accessService.requireOwner(any(), any())).thenReturn(new WorkspaceMember(workspace, owner, WorkspaceRole.OWNER));
        when(userRepository.findByEmail("member@example.com")).thenReturn(Optional.of(member));
        when(memberRepository.existsByWorkspaceIdAndUserId(workspace.getId(), member.getId())).thenReturn(true);

        assertThatThrownBy(() -> memberService.add(workspace.getId(), owner.getId(),
                new AddMemberRequest("member@example.com", "VIEWER")))
                .isInstanceOf(ConflictException.class);
        verify(memberRepository, never()).save(any());
    }

    @Test
    void updateUsesWorkspaceScopedMemberLookup() {
        User owner = new User("Owner", "owner@example.com", "hash");
        User memberUser = new User("Member", "member@example.com", "hash");
        Workspace workspace = new Workspace("Team", null, owner);
        WorkspaceMember ownerMembership = new WorkspaceMember(workspace, owner, WorkspaceRole.OWNER);
        WorkspaceMember member = new WorkspaceMember(workspace, memberUser, WorkspaceRole.EDITOR);
        when(accessService.requireOwner(workspace.getId(), owner.getId())).thenReturn(ownerMembership);
        when(memberRepository.findByIdAndWorkspaceId(member.getId(), workspace.getId())).thenReturn(Optional.of(member));

        memberService.updateRole(workspace.getId(), owner.getId(), member.getId(),
                new UpdateMemberRoleRequest("VIEWER"));

        verify(memberRepository).findByIdAndWorkspaceId(member.getId(), workspace.getId());
        verify(memberRepository, never()).findById(any());
    }

    @Test
    void ownerCannotLeaveWorkspace() {
        User owner = new User("Owner", "owner@example.com", "hash");
        Workspace workspace = new Workspace("Team", null, owner);
        WorkspaceMember ownerMembership = new WorkspaceMember(workspace, owner, WorkspaceRole.OWNER);
        when(accessService.requireMembership(workspace.getId(), owner.getId())).thenReturn(ownerMembership);

        assertThatThrownBy(() -> memberService.leave(workspace.getId(), owner.getId()))
                .isInstanceOf(ConflictException.class);
        verify(memberRepository, never()).delete(any(WorkspaceMember.class));
    }
}
