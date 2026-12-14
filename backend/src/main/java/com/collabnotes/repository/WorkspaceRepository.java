package com.collabnotes.repository;

import com.collabnotes.entity.Workspace;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;

public interface WorkspaceRepository extends JpaRepository<Workspace, UUID> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select w from Workspace w where w.id = :workspaceId")
    java.util.Optional<Workspace> findByIdForUpdate(@Param("workspaceId") UUID workspaceId);

    @Query("""
            select w.id as id, w.name as name, w.description as description,
                   w.createdBy.id as createdById, wm.role as currentRole,
                   w.createdAt as createdAt, w.updatedAt as updatedAt
            from WorkspaceMember wm join wm.workspace w
            where wm.user.id = :userId
            order by w.updatedAt desc
            """)
    List<WorkspaceSummaryProjection> findSummariesForUser(@Param("userId") UUID userId);
}
