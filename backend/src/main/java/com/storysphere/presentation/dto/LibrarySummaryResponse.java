package com.storysphere.presentation.dto;

import java.util.List;

public record LibrarySummaryResponse(
        Long id,
        String name,
        String description,
        boolean isPublic,
        long itemCount,
        List<LibraryItemPreviewResponse> previewItems
) {
}
