package com.collabnotes.dto;

import com.collabnotes.entity.Page;
import com.fasterxml.jackson.databind.JsonNode;
import java.time.Instant;
import java.util.UUID;

public record PageResponse(
        UUID id,
        UUID workspaceId,
        UUID parentId,
        String title,
        JsonNode content,
        UUID createdBy,
        int position,
        long version,
        Instant createdAt,
        Instant updatedAt) {

    public static PageResponse from(Page page) {
        return new PageResponse(page.getId(), page.getWorkspace().getId(), page.getParentId(), page.getTitle(),
                page.getContent(), page.getCreatedBy().getId(), page.getPosition(), page.getVersion(),
                page.getCreatedAt(), page.getUpdatedAt());
    }
}
