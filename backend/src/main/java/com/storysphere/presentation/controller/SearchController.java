package com.storysphere.presentation.controller;

import com.storysphere.application.dto.GlobalSearchResult;
import com.storysphere.application.dto.SearchCatalogQuery;
import com.storysphere.application.port.in.SearchCatalogUseCase;
import com.storysphere.domain.model.SearchHit;
import com.storysphere.domain.model.SearchPage;
import com.storysphere.presentation.dto.GlobalSearchResponse;
import com.storysphere.presentation.dto.SearchHitResponse;
import com.storysphere.presentation.dto.SearchPageResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/search")
public class SearchController {

    private final SearchCatalogUseCase searchCatalogUseCase;

    public SearchController(SearchCatalogUseCase searchCatalogUseCase) {
        this.searchCatalogUseCase = searchCatalogUseCase;
    }

    /**
     * Global catalog search across books, movies, authors, and directors.
     * Each category is paginated independently.
     */
    @GetMapping
    public ResponseEntity<GlobalSearchResponse> search(
            @RequestParam(name = "q", defaultValue = "") String query,
            @RequestParam(name = "size", defaultValue = "5") int size,
            @RequestParam(name = "booksPage", defaultValue = "0") int booksPage,
            @RequestParam(name = "moviesPage", defaultValue = "0") int moviesPage,
            @RequestParam(name = "authorsPage", defaultValue = "0") int authorsPage,
            @RequestParam(name = "directorsPage", defaultValue = "0") int directorsPage
    ) {
        GlobalSearchResult result = searchCatalogUseCase.search(new SearchCatalogQuery(
                query,
                booksPage,
                moviesPage,
                authorsPage,
                directorsPage,
                size
        ));
        return ResponseEntity.ok(toResponse(result));
    }

    private static GlobalSearchResponse toResponse(GlobalSearchResult result) {
        return new GlobalSearchResponse(
                result.query(),
                result.size(),
                toPage(result.books()),
                toPage(result.movies()),
                toPage(result.authors()),
                toPage(result.directors())
        );
    }

    private static SearchPageResponse toPage(SearchPage page) {
        return new SearchPageResponse(
                page.items().stream().map(SearchController::toHit).toList(),
                page.page(),
                page.size(),
                page.totalElements(),
                page.totalPages()
        );
    }

    private static SearchHitResponse toHit(SearchHit hit) {
        return new SearchHitResponse(
                hit.id(),
                hit.category().name(),
                hit.title(),
                hit.subtitle(),
                hit.year()
        );
    }
}
