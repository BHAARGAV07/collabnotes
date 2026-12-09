package com.collabnotes.repository;

import com.collabnotes.entity.WorkspaceMember;
import com.collabnotes.entity.WorkspaceRole;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WorkspaceMemberRepository extends JpaRepository<WorkspaceMember, UUID> {
    Optional<WorkspaceMember> findByWorkspaceIdAndUserId(UUID workspaceId, UUID userId);

    Optional<WorkspaceMember> findByIdAndWorkspaceId(UUID memberId, UUID workspaceId);

    boolean existsByWorkspaceIdAndUserId(UUID workspaceId, UUID userId);

    long countByWorkspaceIdAndRole(UUID workspaceId, WorkspaceRole role);

    @EntityGraph(attributePaths = "user")
    List<WorkspaceMember> findAllByWorkspaceIdOrderByJoinedAtAsc(UUID workspaceId);
}
