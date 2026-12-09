package com.collabnotes.controller;

import com.collabnotes.dto.MessageResponse;
import com.collabnotes.dto.WorkspaceMemberResponse;
import com.collabnotes.dto.WorkspaceRequests.AddMemberRequest;
import com.collabnotes.dto.WorkspaceRequests.UpdateMemberRoleRequest;
import com.collabnotes.security.AuthenticatedUserId;
import com.collabnotes.service.WorkspaceMemberService;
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
@RequestMapping("/api/v1/workspaces/{workspaceId}/members")
public class WorkspaceMemberController {
    private final WorkspaceMemberService memberService;

    public WorkspaceMemberController(WorkspaceMemberService memberService) {
        this.memberService = memberService;
    }

    @GetMapping
    public ResponseEntity<List<WorkspaceMemberResponse>> list(@PathVariable UUID workspaceId,
                                                              Authentication authentication) {
        return ResponseEntity.ok(memberService.list(workspaceId, AuthenticatedUserId.from(authentication)));
    }

    @PostMapping
    public ResponseEntity<WorkspaceMemberResponse> add(@PathVariable UUID workspaceId,
                                                       Authentication authentication,
                                                       @Valid @RequestBody AddMemberRequest request) {
        return ResponseEntity.status(201).body(memberService.add(workspaceId,
                AuthenticatedUserId.from(authentication), request));
    }

    @PatchMapping("/{memberId}")
    public ResponseEntity<WorkspaceMemberResponse> updateRole(@PathVariable UUID workspaceId,
                                                              @PathVariable UUID memberId,
                                                              Authentication authentication,
                                                              @Valid @RequestBody UpdateMemberRoleRequest request) {
        return ResponseEntity.ok(memberService.updateRole(workspaceId, AuthenticatedUserId.from(authentication),
                memberId, request));
    }

    @DeleteMapping("/{memberId}")
    public ResponseEntity<Void> remove(@PathVariable UUID workspaceId,
                                       @PathVariable UUID memberId,
                                       Authentication authentication) {
        memberService.remove(workspaceId, AuthenticatedUserId.from(authentication), memberId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/me")
    public ResponseEntity<MessageResponse> leave(@PathVariable UUID workspaceId,
                                                 Authentication authentication) {
        memberService.leave(workspaceId, AuthenticatedUserId.from(authentication));
        return ResponseEntity.ok(new MessageResponse("Left workspace successfully"));
    }
}
