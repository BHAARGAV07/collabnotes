package com.collabnotes.repository;

import com.collabnotes.entity.Workspace;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface WorkspaceRepository extends JpaRepository<Workspace, UUID> {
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
