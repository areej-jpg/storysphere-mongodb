package com.storysphere.domain.model;

import java.util.List;

public record LibrarySummary(
        Long id,
        String name,
        String description,
        boolean isPublic,
        long itemCount,
        List<LibraryItemPreview> previewItems
) {
}
