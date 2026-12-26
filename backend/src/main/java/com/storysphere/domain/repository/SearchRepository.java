package com.storysphere.domain.repository;

import com.storysphere.domain.model.SearchPage;

/**
 * Persistence port for catalog-wide text search.
 */
public interface SearchRepository {

    SearchPage searchBooks(String query, int page, int size);

    SearchPage searchMovies(String query, int page, int size);

    SearchPage searchAuthors(String query, int page, int size);

    SearchPage searchDirectors(String query, int page, int size);
}
