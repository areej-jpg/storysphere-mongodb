package com.storysphere.application.dto;

/**
 * Inbound search command with independent per-category pagination.
 */
public record SearchCatalogQuery(
        String query,
        int booksPage,
        int moviesPage,
        int authorsPage,
        int directorsPage,
        int size
) {
    public SearchCatalogQuery {
        if (query == null) {
            query = "";
        }
        query = query.trim();
        booksPage = Math.max(0, booksPage);
        moviesPage = Math.max(0, moviesPage);
        authorsPage = Math.max(0, authorsPage);
        directorsPage = Math.max(0, directorsPage);
        size = size < 1 ? 5 : Math.min(size, 50);
    }
}
