package com.storysphere.application.port.in;

import com.storysphere.domain.model.BookDetail;
import com.storysphere.domain.model.MovieDetail;

public interface GetCatalogDetailUseCase {

    BookDetail getBook(Long bookId);

    MovieDetail getMovie(Long movieId);
}
