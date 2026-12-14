package com.collabnotes.dto;

import com.collabnotes.repository.PageSummaryProjection;
import java.time.Instant;
import java.util.UUID;

public record PageSummaryResponse(
        UUID id,
        String title,
        UUID parentId,
        UUID createdBy,
        int position,
        long version,
        Instant createdAt,
        Instant updatedAt) {

    public static PageSummaryResponse from(PageSummaryProjection page) {
        return new PageSummaryResponse(page.getId(), page.getTitle(), page.getParentId(), page.getCreatedById(),
                page.getPosition(), page.getVersion(), page.getCreatedAt(), page.getUpdatedAt());
    }
}
