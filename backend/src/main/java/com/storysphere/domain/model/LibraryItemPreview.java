package com.storysphere.domain.model;

public record LibraryItemPreview(
        Long workId,
        String kind,
        String title,
        String imageUrl
) {
}
