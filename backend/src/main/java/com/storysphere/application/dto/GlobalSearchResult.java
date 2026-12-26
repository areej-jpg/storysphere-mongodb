package com.storysphere.application.dto;

import com.storysphere.domain.model.SearchPage;

/**
 * Categorized global search result.
 */
public record GlobalSearchResult(
        String query,
        int size,
        SearchPage books,
        SearchPage movies,
        SearchPage authors,
        SearchPage directors
) {
}
