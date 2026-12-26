package com.storysphere.application.port.in;

import com.storysphere.application.dto.GlobalSearchResult;
import com.storysphere.application.dto.SearchCatalogQuery;

/**
 * Searches books, movies, authors, and directors in one request.
 */
public interface SearchCatalogUseCase {

    GlobalSearchResult search(SearchCatalogQuery query);
}
