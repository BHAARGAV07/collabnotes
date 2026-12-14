package com.collabnotes.repository;

import com.collabnotes.entity.Page;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PageRepository extends JpaRepository<Page, UUID> {
    List<Page> findAllByWorkspaceIdAndParentIdIsNullOrderByPositionAsc(UUID workspaceId);

    List<Page> findAllByWorkspaceIdAndParentIdOrderByPositionAsc(UUID workspaceId, UUID parentId);

    Optional<Page> findByIdAndWorkspaceId(UUID pageId, UUID workspaceId);

    List<Page> findAllByWorkspaceIdOrderByParentIdAscPositionAsc(UUID workspaceId);

    boolean existsByIdAndWorkspaceId(UUID pageId, UUID workspaceId);

    @Query("""
            select p.id as id, p.title as title, p.parentId as parentId,
                   p.createdBy.id as createdById, p.position as position,
                   p.version as version, p.createdAt as createdAt, p.updatedAt as updatedAt
            from Page p
            where p.workspace.id = :workspaceId
            order by p.parentId asc, p.position asc, p.id asc
            """)
    List<PageSummaryProjection> findSummariesByWorkspaceId(@Param("workspaceId") UUID workspaceId);

    @Query("select coalesce(max(p.position), -1) from Page p where p.workspace.id = :workspaceId and p.parentId is null")
    int findMaxRootPosition(@Param("workspaceId") UUID workspaceId);
}
