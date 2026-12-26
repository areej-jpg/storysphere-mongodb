package com.storysphere.application.service;

import com.storysphere.application.port.in.GetCatalogDetailUseCase;
import com.storysphere.domain.exception.ResourceNotFoundException;
import com.storysphere.domain.model.BookDetail;
import com.storysphere.domain.model.MovieDetail;
import com.storysphere.domain.repository.CatalogDetailRepository;
import org.springframework.stereotype.Service;

@Service
public class CatalogDetailService implements GetCatalogDetailUseCase {

    private final CatalogDetailRepository catalogDetailRepository;

    public CatalogDetailService(CatalogDetailRepository catalogDetailRepository) {
        this.catalogDetailRepository = catalogDetailRepository;
    }

    @Override
    public BookDetail getBook(Long bookId) {
        return catalogDetailRepository.findBookDetail(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Book", bookId));
    }

    @Override
    public MovieDetail getMovie(Long movieId) {
        return catalogDetailRepository.findMovieDetail(movieId)
                .orElseThrow(() -> new ResourceNotFoundException("Movie", movieId));
    }
}
