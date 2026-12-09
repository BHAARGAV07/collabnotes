package com.collabnotes.service;

import com.collabnotes.dto.WorkspaceRequests.CreateWorkspaceRequest;
import com.collabnotes.dto.WorkspaceRequests.UpdateWorkspaceRequest;
import com.collabnotes.entity.User;
import com.collabnotes.entity.Workspace;
import com.collabnotes.entity.WorkspaceMember;
import com.collabnotes.entity.WorkspaceRole;
import com.collabnotes.repository.UserRepository;
import com.collabnotes.repository.WorkspaceMemberRepository;
import com.collabnotes.repository.WorkspaceRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WorkspaceServiceTest {
    @Mock WorkspaceRepository workspaceRepository;
    @Mock WorkspaceMemberRepository memberRepository;
    @Mock UserRepository userRepository;
    @Mock WorkspaceAccessService accessService;
    @InjectMocks WorkspaceService workspaceService;

    @Test
    void createMakesCreatorTheOwnerInTheSameServiceOperation() {
        User creator = new User("Owner", "owner@example.com", "hash");
        when(userRepository.findById(creator.getId())).thenReturn(Optional.of(creator));
        when(workspaceRepository.save(any(Workspace.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(memberRepository.save(any(WorkspaceMember.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = workspaceService.create(creator.getId(), new CreateWorkspaceRequest(" Team ", " Description "));

        assertThat(response.name()).isEqualTo("Team");
        assertThat(response.currentUserRole()).isEqualTo(WorkspaceRole.OWNER);
        var member = ArgumentCaptor.forClass(WorkspaceMember.class);
        verify(memberRepository).save(member.capture());
        assertThat(member.getValue().getRole()).isEqualTo(WorkspaceRole.OWNER);
        assertThat(member.getValue().getUser()).isSameAs(creator);
    }

    @Test
    void ownerCanUpdateWorkspaceDetails() {
        User owner = new User("Owner", "owner@example.com", "hash");
        Workspace workspace = new Workspace("Old", "Old description", owner);
        WorkspaceMember membership = new WorkspaceMember(workspace, owner, WorkspaceRole.OWNER);
        when(accessService.requireOwner(workspace.getId(), owner.getId())).thenReturn(membership);

        var response = workspaceService.update(workspace.getId(), owner.getId(),
                new UpdateWorkspaceRequest("New", "New description"));

        assertThat(response.name()).isEqualTo("New");
        assertThat(response.description()).isEqualTo("New description");
        verify(accessService).requireOwner(workspace.getId(), owner.getId());
    }
}
