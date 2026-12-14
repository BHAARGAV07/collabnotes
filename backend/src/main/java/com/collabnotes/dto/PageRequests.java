package com.collabnotes.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;
import com.fasterxml.jackson.databind.JsonNode;

public final class PageRequests {
    private PageRequests() {
    }

    public record CreatePageRequest(@Size(max = 200) String title) {
    }

    public record RenamePageRequest(@NotBlank @Size(max = 200) String title) {
    }

    public record MovePageRequest(UUID parentId, @NotNull @Min(0) Integer position) {
    }

    public record UpdatePageContentRequest(@NotNull @Min(0) Long version, @NotNull JsonNode content) {
    }
}
