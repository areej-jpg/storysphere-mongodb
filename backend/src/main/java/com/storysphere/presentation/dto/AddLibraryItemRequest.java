package com.storysphere.presentation.dto;

public record AddLibraryItemRequest(
        Long bookId,
        Long movieId
) {
}
