package com.storysphere.presentation.dto;

import java.util.List;

public record SearchPageResponse(
        List<SearchHitResponse> items,
        int page,
        int size,
        long totalElements,
        int totalPages
) {
}
