package com.storysphere.application.service;

import com.storysphere.application.dto.GlobalSearchResult;
import com.storysphere.application.dto.SearchCatalogQuery;
import com.storysphere.application.port.in.SearchCatalogUseCase;
import com.storysphere.domain.model.SearchPage;
import com.storysphere.domain.repository.SearchRepository;
import org.springframework.stereotype.Service;

@Service
public class SearchCatalogService implements SearchCatalogUseCase {

    private final SearchRepository searchRepository;

    public SearchCatalogService(SearchRepository searchRepository) {
        this.searchRepository = searchRepository;
    }

    @Override
    public GlobalSearchResult search(SearchCatalogQuery query) {
        String q = query.query();
        int size = query.size();

        if (q.isBlank()) {
            return new GlobalSearchResult(
                    q,
                    size,
                    SearchPage.empty(query.booksPage(), size),
                    SearchPage.empty(query.moviesPage(), size),
                    SearchPage.empty(query.authorsPage(), size),
                    SearchPage.empty(query.directorsPage(), size)
            );
        }

        return new GlobalSearchResult(
                q,
                size,
                searchRepository.searchBooks(q, query.booksPage(), size),
                searchRepository.searchMovies(q, query.moviesPage(), size),
                searchRepository.searchAuthors(q, query.authorsPage(), size),
                searchRepository.searchDirectors(q, query.directorsPage(), size)
        );
    }
}
