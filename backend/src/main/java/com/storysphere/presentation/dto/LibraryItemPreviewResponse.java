package com.storysphere.presentation.dto;

public record LibraryItemPreviewResponse(
        Long workId,
        String kind,
        String title,
        String imageUrl
) {
}
