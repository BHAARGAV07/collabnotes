package com.collabnotes.controller;

import com.collabnotes.dto.WorkspaceRequests.CreateWorkspaceRequest;
import com.collabnotes.dto.WorkspaceRequests.UpdateWorkspaceRequest;
import com.collabnotes.dto.WorkspaceResponse;
import com.collabnotes.security.AuthenticatedUserId;
import com.collabnotes.service.WorkspaceService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/workspaces")
public class WorkspaceController {
    private final WorkspaceService workspaceService;

    public WorkspaceController(WorkspaceService workspaceService) {
        this.workspaceService = workspaceService;
    }

    @PostMapping
    public ResponseEntity<WorkspaceResponse> create(Authentication authentication,
                                                    @Valid @RequestBody CreateWorkspaceRequest request) {
        return ResponseEntity.status(201)
                .body(workspaceService.create(AuthenticatedUserId.from(authentication), request));
    }

    @GetMapping
    public ResponseEntity<List<WorkspaceResponse>> list(Authentication authentication) {
        return ResponseEntity.ok(workspaceService.list(AuthenticatedUserId.from(authentication)));
    }

    @GetMapping("/{workspaceId}")
    public ResponseEntity<WorkspaceResponse> get(@PathVariable UUID workspaceId,
                                                 Authentication authentication) {
        return ResponseEntity.ok(workspaceService.get(workspaceId, AuthenticatedUserId.from(authentication)));
    }

    @PatchMapping("/{workspaceId}")
    public ResponseEntity<WorkspaceResponse> update(@PathVariable UUID workspaceId,
                                                    Authentication authentication,
                                                    @Valid @RequestBody UpdateWorkspaceRequest request) {
        return ResponseEntity.ok(workspaceService.update(workspaceId, AuthenticatedUserId.from(authentication), request));
    }

    @DeleteMapping("/{workspaceId}")
    public ResponseEntity<Void> delete(@PathVariable UUID workspaceId, Authentication authentication) {
        workspaceService.delete(workspaceId, AuthenticatedUserId.from(authentication));
        return ResponseEntity.noContent().build();
    }
}
