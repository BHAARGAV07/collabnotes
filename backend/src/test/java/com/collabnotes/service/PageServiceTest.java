package com.collabnotes.service;

import com.collabnotes.dto.PageRequests.CreatePageRequest;
import com.collabnotes.dto.PageRequests.MovePageRequest;
import com.collabnotes.dto.PageRequests.RenamePageRequest;
import com.collabnotes.entity.Page;
import com.collabnotes.entity.User;
import com.collabnotes.entity.Workspace;
import com.collabnotes.entity.WorkspaceMember;
import com.collabnotes.entity.WorkspaceRole;
import com.collabnotes.exception.ForbiddenException;
import com.collabnotes.exception.ConflictException;
import com.collabnotes.exception.NotFoundException;
import com.collabnotes.repository.PageRepository;
import com.collabnotes.repository.PageSummaryProjection;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PageServiceTest {
    @Mock PageRepository pageRepository;
    @Mock WorkspaceAccessService accessService;
    @Mock TiptapDocumentValidator documentValidator;
    @InjectMocks PageService pageService;

    @Test
    void ownerCanCreateRootPageWithDefaultTitleEmptyDocumentAndNextPosition() {
        User owner = new User("Owner", "owner@example.com", "hash");
        Workspace workspace = new Workspace("Team", null, owner);
        WorkspaceMember membership = new WorkspaceMember(workspace, owner, WorkspaceRole.OWNER);
        when(accessService.requireEditorForMutation(workspace.getId(), owner.getId())).thenReturn(membership);
        when(pageRepository.findAllByWorkspaceIdAndParentIdIsNullOrderByPositionAsc(workspace.getId())).thenReturn(List.of());
        when(pageRepository.save(any(Page.class))).thenAnswer(invocation -> invocation.getArgument(0));

        PageService service = pageService;
        var response = service.createRoot(workspace.getId(), owner.getId(), new CreatePageRequest("  "));

        var page = ArgumentCaptor.forClass(Page.class);
        verify(pageRepository).save(page.capture());
        assertThat(response.title()).isEqualTo("Untitled");
        assertThat(page.getValue().getParentId()).isNull();
        assertThat(page.getValue().getPosition()).isZero();
        assertThat(page.getValue().getVersion()).isZero();
        assertThat(page.getValue().getContent().path("type").asText()).isEqualTo("doc");
        assertThat(page.getValue().getContent().path("content").get(0).path("type").asText()).isEqualTo("paragraph");
        assertThat(page.getValue().getCreatedBy()).isSameAs(owner);
    }

    @Test
    void viewerCannotCreatePage() {
        User viewer = new User("Viewer", "viewer@example.com", "hash");
        Workspace workspace = new Workspace("Team", null, viewer);
        when(accessService.requireEditorForMutation(workspace.getId(), viewer.getId()))
                .thenThrow(new ForbiddenException("Viewers cannot modify workspace pages"));

        assertThatThrownBy(() -> pageService.createRoot(workspace.getId(), viewer.getId(), new CreatePageRequest("Page")))
                .isInstanceOf(ForbiddenException.class);
        verify(pageRepository, never()).save(any());
    }

    @Test
    void listingUsesMetadataProjectionWithoutEditorContent() {
        User owner = new User("Owner", "owner@example.com", "hash");
        Workspace workspace = new Workspace("Team", null, owner);
        WorkspaceMember membership = new WorkspaceMember(workspace, owner, WorkspaceRole.OWNER);
        PageSummaryProjection projection = mock(PageSummaryProjection.class);
        when(accessService.requireMembership(workspace.getId(), owner.getId())).thenReturn(membership);
        when(pageRepository.findSummariesByWorkspaceId(workspace.getId())).thenReturn(List.of(projection));
        when(projection.getTitle()).thenReturn("Root");

        var result = pageService.list(workspace.getId(), owner.getId());

        assertThat(result).hasSize(1);
        assertThat(result.get(0).title()).isEqualTo("Root");
        verify(pageRepository).findSummariesByWorkspaceId(workspace.getId());
    }

    @Test
    void memberCanReadPageButPageMustBelongToRequestedWorkspace() {
        User viewer = new User("Viewer", "viewer@example.com", "hash");
        Workspace workspace = new Workspace("Team", null, viewer);
        WorkspaceMember membership = new WorkspaceMember(workspace, viewer, WorkspaceRole.VIEWER);
        when(accessService.requireMembership(workspace.getId(), viewer.getId())).thenReturn(membership);
        when(pageRepository.findByIdAndWorkspaceId(any(), eq(workspace.getId()))).thenReturn(Optional.empty());

        assertThatThrownBy(() -> pageService.get(workspace.getId(), java.util.UUID.randomUUID(), viewer.getId()))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void editorCanRenameWithoutReplacingContent() {
        User editor = new User("Editor", "editor@example.com", "hash");
        Workspace workspace = new Workspace("Team", null, editor);
        WorkspaceMember membership = new WorkspaceMember(workspace, editor, WorkspaceRole.EDITOR);
        var content = JsonNodeFactory.instance.objectNode().put("type", "doc");
        Page page = new Page(workspace, null, "Old", content, editor, 0);
        when(accessService.requireEditor(workspace.getId(), editor.getId())).thenReturn(membership);
        when(pageRepository.findByIdAndWorkspaceId(page.getId(), workspace.getId())).thenReturn(Optional.of(page));

        var response = pageService.rename(workspace.getId(), page.getId(), editor.getId(),
                new RenamePageRequest(" New title "));

        assertThat(response.title()).isEqualTo("New title");
        assertThat(page.getContent()).isSameAs(content);
    }

    @Test
    void editorCanCreateChildAtNextSiblingPosition() {
        User editor = new User("Editor", "editor@example.com", "hash");
        Workspace workspace = new Workspace("Team", null, editor);
        WorkspaceMember membership = new WorkspaceMember(workspace, editor, WorkspaceRole.EDITOR);
        Page parent = new Page(workspace, null, "Parent", emptyDocument(), editor, 0);
        when(accessService.requireEditorForMutation(workspace.getId(), editor.getId())).thenReturn(membership);
        when(pageRepository.findByIdAndWorkspaceId(parent.getId(), workspace.getId())).thenReturn(Optional.of(parent));
        when(pageRepository.findAllByWorkspaceIdAndParentIdOrderByPositionAsc(workspace.getId(), parent.getId()))
                .thenReturn(List.of());
        when(pageRepository.save(any(Page.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = pageService.createChild(workspace.getId(), parent.getId(), editor.getId(), new CreatePageRequest(null));

        assertThat(response.parentId()).isEqualTo(parent.getId());
        assertThat(response.title()).isEqualTo("Untitled");
        assertThat(response.position()).isZero();
    }

    @Test
    void movingPageUnderItsDescendantIsRejected() {
        User owner = new User("Owner", "owner@example.com", "hash");
        Workspace workspace = new Workspace("Team", null, owner);
        WorkspaceMember membership = new WorkspaceMember(workspace, owner, WorkspaceRole.OWNER);
        Page root = new Page(workspace, null, "Root", emptyDocument(), owner, 0);
        Page child = new Page(workspace, root.getId(), "Child", emptyDocument(), owner, 0);
        Page grandchild = new Page(workspace, child.getId(), "Grandchild", emptyDocument(), owner, 0);
        when(accessService.requireEditorForMutation(workspace.getId(), owner.getId())).thenReturn(membership);
        when(pageRepository.findByIdAndWorkspaceId(root.getId(), workspace.getId())).thenReturn(Optional.of(root));
        when(pageRepository.findByIdAndWorkspaceId(grandchild.getId(), workspace.getId())).thenReturn(Optional.of(grandchild));
        when(pageRepository.findByIdAndWorkspaceId(child.getId(), workspace.getId())).thenReturn(Optional.of(child));

        assertThatThrownBy(() -> pageService.move(workspace.getId(), root.getId(), owner.getId(),
                new MovePageRequest(grandchild.getId(), 0)))
                .isInstanceOf(ConflictException.class);
        verify(pageRepository, never()).saveAll(any());
    }

    @Test
    void movingPageToRootNormalizesDestinationPositions() {
        User editor = new User("Editor", "editor@example.com", "hash");
        Workspace workspace = new Workspace("Team", null, editor);
        WorkspaceMember membership = new WorkspaceMember(workspace, editor, WorkspaceRole.EDITOR);
        Page parent = new Page(workspace, null, "Parent", emptyDocument(), editor, 0);
        Page page = new Page(workspace, parent.getId(), "Child", emptyDocument(), editor, 0);
        Page root = new Page(workspace, null, "Existing root", emptyDocument(), editor, 0);
        when(accessService.requireEditorForMutation(workspace.getId(), editor.getId())).thenReturn(membership);
        when(pageRepository.findByIdAndWorkspaceId(page.getId(), workspace.getId())).thenReturn(Optional.of(page));
        when(pageRepository.findAllByWorkspaceIdAndParentIdOrderByPositionAsc(workspace.getId(), parent.getId()))
                .thenReturn(List.of(page));
        when(pageRepository.findAllByWorkspaceIdAndParentIdIsNullOrderByPositionAsc(workspace.getId()))
                .thenReturn(List.of(root));
        when(pageRepository.saveAll(any())).thenAnswer(invocation -> invocation.getArgument(0));

        pageService.move(workspace.getId(), page.getId(), editor.getId(), new MovePageRequest(null, 1));

        assertThat(page.getParentId()).isNull();
        assertThat(page.getPosition()).isEqualTo(1);
        assertThat(root.getPosition()).isZero();
    }

    @Test
    void deletingPageNormalizesRemainingSiblings() {
        User owner = new User("Owner", "owner@example.com", "hash");
        Workspace workspace = new Workspace("Team", null, owner);
        WorkspaceMember membership = new WorkspaceMember(workspace, owner, WorkspaceRole.OWNER);
        Page deleted = new Page(workspace, null, "Deleted", emptyDocument(), owner, 0);
        Page remaining = new Page(workspace, null, "Remaining", emptyDocument(), owner, 1);
        when(accessService.requireEditorForMutation(workspace.getId(), owner.getId())).thenReturn(membership);
        when(pageRepository.findByIdAndWorkspaceId(deleted.getId(), workspace.getId())).thenReturn(Optional.of(deleted));
        when(pageRepository.findAllByWorkspaceIdAndParentIdIsNullOrderByPositionAsc(workspace.getId()))
                .thenReturn(List.of(deleted, remaining));

        pageService.delete(workspace.getId(), deleted.getId(), owner.getId());

        verify(pageRepository).delete(deleted);
        assertThat(remaining.getPosition()).isZero();
    }

    @Test
    void editorCanUpdateContentWithoutChangingPageMetadata() {
        User editor = new User("Editor", "editor@example.com", "hash");
        Workspace workspace = new Workspace("Team", null, editor);
        WorkspaceMember membership = new WorkspaceMember(workspace, editor, WorkspaceRole.EDITOR);
        var oldContent = emptyDocument();
        var newContent = JsonNodeFactory.instance.objectNode().put("type", "doc");
        Page page = new Page(workspace, null, "Title", oldContent, editor, 2);
        when(accessService.requireEditor(workspace.getId(), editor.getId())).thenReturn(membership);
        when(pageRepository.findByIdAndWorkspaceId(page.getId(), workspace.getId())).thenReturn(Optional.of(page));

        pageService.updateContent(workspace.getId(), page.getId(), editor.getId(),
                new com.collabnotes.dto.PageRequests.UpdatePageContentRequest(0L, newContent));

        verify(documentValidator).validate(newContent);
        verify(pageRepository).saveAndFlush(page);
        assertThat(page.getTitle()).isEqualTo("Title");
        assertThat(page.getParentId()).isNull();
        assertThat(page.getPosition()).isEqualTo(2);
        assertThat(page.getCreatedBy()).isSameAs(editor);
        assertThat(page.getContent()).isSameAs(newContent);
    }

    @Test
    void staleContentVersionIsRejectedBeforePersistence() {
        User editor = new User("Editor", "editor@example.com", "hash");
        Workspace workspace = new Workspace("Team", null, editor);
        WorkspaceMember membership = new WorkspaceMember(workspace, editor, WorkspaceRole.EDITOR);
        Page page = new Page(workspace, null, "Title", emptyDocument(), editor, 0);
        when(accessService.requireEditor(workspace.getId(), editor.getId())).thenReturn(membership);
        when(pageRepository.findByIdAndWorkspaceId(page.getId(), workspace.getId())).thenReturn(Optional.of(page));

        assertThatThrownBy(() -> pageService.updateContent(workspace.getId(), page.getId(), editor.getId(),
                new com.collabnotes.dto.PageRequests.UpdatePageContentRequest(4L, emptyDocument())))
                .isInstanceOf(com.collabnotes.exception.ConflictException.class);
        verify(documentValidator, never()).validate(any());
        verify(pageRepository, never()).saveAndFlush(any());
    }

    private com.fasterxml.jackson.databind.JsonNode emptyDocument() {
        return JsonNodeFactory.instance.objectNode().put("type", "doc");
    }
}
