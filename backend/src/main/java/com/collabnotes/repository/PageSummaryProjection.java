package com.collabnotes.repository;

import java.time.Instant;
import java.util.UUID;

public interface PageSummaryProjection {
    UUID getId();
    String getTitle();
    UUID getParentId();
    UUID getCreatedById();
    int getPosition();
    long getVersion();
    Instant getCreatedAt();
    Instant getUpdatedAt();
}
