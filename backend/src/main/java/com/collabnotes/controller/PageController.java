package com.collabnotes.controller;

import com.collabnotes.dto.PageRequests.CreatePageRequest;
import com.collabnotes.dto.PageRequests.MovePageRequest;
import com.collabnotes.dto.PageRequests.RenamePageRequest;
import com.collabnotes.dto.PageRequests.UpdatePageContentRequest;
import com.collabnotes.dto.PageResponse;
import com.collabnotes.dto.PageSummaryResponse;
import com.collabnotes.security.AuthenticatedUserId;
import com.collabnotes.service.PageService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/workspaces/{workspaceId}/pages")
public class PageController {
    private final PageService pageService;

    public PageController(PageService pageService) {
        this.pageService = pageService;
    }

    @PostMapping
    public ResponseEntity<PageResponse> createRoot(@PathVariable UUID workspaceId,
                                                   Authentication authentication,
                                                   @Valid @RequestBody(required = false) CreatePageRequest request) {
        return ResponseEntity.status(201).body(pageService.createRoot(workspaceId,
                AuthenticatedUserId.from(authentication), request));
    }

    @GetMapping
    public ResponseEntity<List<PageSummaryResponse>> list(@PathVariable UUID workspaceId,
                                                          Authentication authentication) {
        return ResponseEntity.ok(pageService.list(workspaceId, AuthenticatedUserId.from(authentication)));
    }

    @GetMapping("/{pageId}")
    public ResponseEntity<PageResponse> get(@PathVariable UUID workspaceId,
                                            @PathVariable UUID pageId,
                                            Authentication authentication) {
        return ResponseEntity.ok(pageService.get(workspaceId, pageId, AuthenticatedUserId.from(authentication)));
    }

    @PatchMapping("/{pageId}")
    public ResponseEntity<PageResponse> rename(@PathVariable UUID workspaceId,
                                               @PathVariable UUID pageId,
                                               Authentication authentication,
                                               @Valid @RequestBody RenamePageRequest request) {
        return ResponseEntity.ok(pageService.rename(workspaceId, pageId,
                AuthenticatedUserId.from(authentication), request));
    }

    @org.springframework.web.bind.annotation.PutMapping("/{pageId}/content")
    public ResponseEntity<PageResponse> updateContent(@PathVariable UUID workspaceId,
                                                      @PathVariable UUID pageId,
                                                      Authentication authentication,
                                                      @Valid @RequestBody UpdatePageContentRequest request) {
        return ResponseEntity.ok(pageService.updateContent(workspaceId, pageId,
                AuthenticatedUserId.from(authentication), request));
    }

    @PostMapping("/{parentPageId}/children")
    public ResponseEntity<PageResponse> createChild(@PathVariable UUID workspaceId,
                                                    @PathVariable UUID parentPageId,
                                                    Authentication authentication,
                                                    @Valid @RequestBody(required = false) CreatePageRequest request) {
        return ResponseEntity.status(201).body(pageService.createChild(workspaceId, parentPageId,
                AuthenticatedUserId.from(authentication), request));
    }

    @PatchMapping("/{pageId}/move")
    public ResponseEntity<PageResponse> move(@PathVariable UUID workspaceId,
                                             @PathVariable UUID pageId,
                                             Authentication authentication,
                                             @Valid @RequestBody MovePageRequest request) {
        return ResponseEntity.ok(pageService.move(workspaceId, pageId,
                AuthenticatedUserId.from(authentication), request));
    }

    @DeleteMapping("/{pageId}")
    public ResponseEntity<Void> delete(@PathVariable UUID workspaceId,
                                       @PathVariable UUID pageId,
                                       Authentication authentication) {
        pageService.delete(workspaceId, pageId, AuthenticatedUserId.from(authentication));
        return ResponseEntity.noContent().build();
    }
}
