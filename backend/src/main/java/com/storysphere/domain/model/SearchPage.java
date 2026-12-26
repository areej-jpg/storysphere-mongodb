package com.storysphere.domain.model;

import java.util.List;

/**
 * One page of search hits for a single category.
 */
public record SearchPage(
        List<SearchHit> items,
        int page,
        int size,
        long totalElements,
        int totalPages
) {
    public static SearchPage empty(int page, int size) {
        return new SearchPage(List.of(), page, size, 0, 0);
    }
}
