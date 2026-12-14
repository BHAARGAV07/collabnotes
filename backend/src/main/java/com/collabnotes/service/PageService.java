package com.collabnotes.service;

import com.collabnotes.dto.PageRequests.CreatePageRequest;
import com.collabnotes.dto.PageRequests.MovePageRequest;
import com.collabnotes.dto.PageRequests.RenamePageRequest;
import com.collabnotes.dto.PageRequests.UpdatePageContentRequest;
import com.collabnotes.dto.PageResponse;
import com.collabnotes.dto.PageSummaryResponse;
import com.collabnotes.entity.Page;
import com.collabnotes.entity.WorkspaceMember;
import com.collabnotes.exception.BadRequestException;
import com.collabnotes.exception.ConflictException;
import com.collabnotes.exception.NotFoundException;
import com.collabnotes.repository.PageRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PageService {
    private final PageRepository pageRepository;
    private final WorkspaceAccessService accessService;
    private final TiptapDocumentValidator documentValidator;

    public PageService(PageRepository pageRepository, WorkspaceAccessService accessService,
                       TiptapDocumentValidator documentValidator) {
        this.pageRepository = pageRepository;
        this.accessService = accessService;
        this.documentValidator = documentValidator;
    }

    @Transactional
    public PageResponse createRoot(UUID workspaceId, UUID userId, CreatePageRequest request) {
        WorkspaceMember membership = accessService.requireEditorForMutation(workspaceId, userId);
        List<Page> siblings = siblings(workspaceId, null);
        normalizePositions(siblings, null);
        Page page = new Page(membership.getWorkspace(), null, titleOrUntitled(request), emptyDocument(),
                membership.getUser(), siblings.size());
        return PageResponse.from(pageRepository.save(page));
    }

    @Transactional
    public PageResponse createChild(UUID workspaceId, UUID parentId, UUID userId, CreatePageRequest request) {
        WorkspaceMember membership = accessService.requireEditorForMutation(workspaceId, userId);
        Page parent = pageRepository.findByIdAndWorkspaceId(parentId, workspaceId)
                .orElseThrow(() -> new NotFoundException("Parent page not found"));
        List<Page> siblings = siblings(workspaceId, parent.getId());
        normalizePositions(siblings, parent.getId());
        Page page = new Page(membership.getWorkspace(), parent.getId(), titleOrUntitled(request), emptyDocument(),
                membership.getUser(), siblings.size());
        return PageResponse.from(pageRepository.save(page));
    }

    @Transactional(readOnly = true)
    public List<PageSummaryResponse> list(UUID workspaceId, UUID userId) {
        accessService.requireMembership(workspaceId, userId);
        return pageRepository.findSummariesByWorkspaceId(workspaceId).stream()
                .map(PageSummaryResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public PageResponse get(UUID workspaceId, UUID pageId, UUID userId) {
        accessService.requireMembership(workspaceId, userId);
        return pageRepository.findByIdAndWorkspaceId(pageId, workspaceId)
                .map(PageResponse::from)
                .orElseThrow(() -> new NotFoundException("Page not found"));
    }

    @Transactional
    public PageResponse rename(UUID workspaceId, UUID pageId, UUID userId, RenamePageRequest request) {
        accessService.requireEditor(workspaceId, userId);
        Page page = pageRepository.findByIdAndWorkspaceId(pageId, workspaceId)
                .orElseThrow(() -> new NotFoundException("Page not found"));
        page.rename(request.title().trim());
        return PageResponse.from(page);
    }

    @Transactional
    public PageResponse updateContent(UUID workspaceId, UUID pageId, UUID userId,
                                      UpdatePageContentRequest request) {
        accessService.requireEditor(workspaceId, userId);
        Page page = pageRepository.findByIdAndWorkspaceId(pageId, workspaceId)
                .orElseThrow(() -> new NotFoundException("Page not found"));
        if (page.getVersion() != request.version()) {
            throw new ConflictException("Page content is out of date; reload before saving");
        }
        documentValidator.validate(request.content());
        page.updateContent(request.content());
        pageRepository.saveAndFlush(page);
        return PageResponse.from(page);
    }

    @Transactional
    public PageResponse move(UUID workspaceId, UUID pageId, UUID userId, MovePageRequest request) {
        accessService.requireEditorForMutation(workspaceId, userId);
        Page page = pageRepository.findByIdAndWorkspaceId(pageId, workspaceId)
                .orElseThrow(() -> new NotFoundException("Page not found"));
        UUID newParentId = request.parentId();
        if (newParentId != null) {
            Page parent = pageRepository.findByIdAndWorkspaceId(newParentId, workspaceId)
                    .orElseThrow(() -> new NotFoundException("Destination parent page not found"));
            if (page.getId().equals(parent.getId())) {
                throw new ConflictException("A page cannot be its own parent");
            }
            rejectDescendantParent(workspaceId, page.getId(), parent.getId());
        }

        UUID oldParentId = page.getParentId();
        List<Page> sourceSiblings = siblings(workspaceId, oldParentId);
        sourceSiblings.removeIf(candidate -> candidate.getId().equals(page.getId()));
        boolean sameSiblingGroup = Objects.equals(oldParentId, newParentId);
        List<Page> destinationSiblings = sameSiblingGroup ? sourceSiblings : siblings(workspaceId, newParentId);
        destinationSiblings.removeIf(candidate -> candidate.getId().equals(page.getId()));
        if (request.position() > destinationSiblings.size()) {
            throw new BadRequestException("Position is outside the destination sibling range");
        }

        normalizePositions(sourceSiblings, oldParentId);
        if (!sameSiblingGroup) {
            normalizePositions(destinationSiblings, newParentId);
        }
        destinationSiblings.add(request.position(), page);
        for (int index = 0; index < destinationSiblings.size(); index++) {
            destinationSiblings.get(index).move(newParentId, index);
        }
        pageRepository.saveAll(destinationSiblings);
        return PageResponse.from(page);
    }

    @Transactional
    public void delete(UUID workspaceId, UUID pageId, UUID userId) {
        accessService.requireEditorForMutation(workspaceId, userId);
        Page page = pageRepository.findByIdAndWorkspaceId(pageId, workspaceId)
                .orElseThrow(() -> new NotFoundException("Page not found"));
        List<Page> siblings = siblings(workspaceId, page.getParentId());
        siblings.removeIf(candidate -> candidate.getId().equals(page.getId()));
        normalizePositions(siblings, page.getParentId());
        pageRepository.delete(page);
        pageRepository.saveAll(siblings);
    }

    private String titleOrUntitled(CreatePageRequest request) {
        return request == null || request.title() == null || request.title().isBlank()
                ? "Untitled" : request.title().trim();
    }

    private List<Page> siblings(UUID workspaceId, UUID parentId) {
        return parentId == null
                ? new ArrayList<>(pageRepository.findAllByWorkspaceIdAndParentIdIsNullOrderByPositionAsc(workspaceId))
                : new ArrayList<>(pageRepository.findAllByWorkspaceIdAndParentIdOrderByPositionAsc(workspaceId, parentId));
    }

    private void normalizePositions(List<Page> pages, UUID parentId) {
        for (int index = 0; index < pages.size(); index++) {
            pages.get(index).move(parentId, index);
        }
        if (!pages.isEmpty()) {
            pageRepository.saveAll(pages);
        }
    }

    private void rejectDescendantParent(UUID workspaceId, UUID pageId, UUID proposedParentId) {
        Set<UUID> visited = new HashSet<>();
        UUID currentId = proposedParentId;
        while (currentId != null) {
            if (!visited.add(currentId)) {
                throw new ConflictException("The page hierarchy already contains a circular reference");
            }
            if (pageId.equals(currentId)) {
                throw new ConflictException("A page cannot be moved under its descendant");
            }
            Page current = pageRepository.findByIdAndWorkspaceId(currentId, workspaceId)
                    .orElseThrow(() -> new NotFoundException("Ancestor page not found"));
            currentId = current.getParentId();
        }
    }

    private JsonNode emptyDocument() {
        var document = JsonNodeFactory.instance.objectNode();
        document.put("type", "doc");
        document.putArray("content").add(JsonNodeFactory.instance.objectNode().put("type", "paragraph"));
        return document;
    }
}
