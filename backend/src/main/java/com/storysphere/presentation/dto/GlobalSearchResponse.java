package com.storysphere.presentation.dto;

public record GlobalSearchResponse(
        String query,
        int size,
        SearchPageResponse books,
        SearchPageResponse movies,
        SearchPageResponse authors,
        SearchPageResponse directors
) {
}
