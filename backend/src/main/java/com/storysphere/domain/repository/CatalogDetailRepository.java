package com.storysphere.domain.repository;

import com.storysphere.domain.model.BookDetail;
import com.storysphere.domain.model.MovieDetail;

import java.util.Optional;

public interface CatalogDetailRepository {

    Optional<BookDetail> findBookDetail(Long bookId);

    Optional<MovieDetail> findMovieDetail(Long movieId);
}
