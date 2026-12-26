package com.storysphere.presentation.controller;

import com.storysphere.application.port.in.GetCatalogDetailUseCase;
import com.storysphere.application.port.in.ListGenresUseCase;
import com.storysphere.domain.model.AdaptationRef;
import com.storysphere.domain.model.BookDetail;
import com.storysphere.domain.model.GenreLabel;
import com.storysphere.domain.model.MovieDetail;
import com.storysphere.domain.model.PersonCredit;
import com.storysphere.domain.model.RatingSummary;
import com.storysphere.domain.model.RelatedWork;
import com.storysphere.domain.model.ReviewItem;
import com.storysphere.presentation.dto.AdaptationResponse;
import com.storysphere.presentation.dto.BookDetailResponse;
import com.storysphere.presentation.dto.GenreResponse;
import com.storysphere.presentation.dto.MovieDetailResponse;
import com.storysphere.presentation.dto.PersonCreditResponse;
import com.storysphere.presentation.dto.RatingSummaryResponse;
import com.storysphere.presentation.dto.RelatedWorkResponse;
import com.storysphere.presentation.dto.ReviewResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class CatalogController {

    private final GetCatalogDetailUseCase getCatalogDetailUseCase;
    private final ListGenresUseCase listGenresUseCase;

    public CatalogController(
            GetCatalogDetailUseCase getCatalogDetailUseCase,
            ListGenresUseCase listGenresUseCase
    ) {
        this.getCatalogDetailUseCase = getCatalogDetailUseCase;
        this.listGenresUseCase = listGenresUseCase;
    }

    @GetMapping("/genres")
    public ResponseEntity<java.util.List<GenreResponse>> listGenres() {
        return ResponseEntity.ok(listGenresUseCase.list().stream()
                .map(CatalogController::toGenre)
                .toList());
    }

    @GetMapping("/books/{id}")
    public ResponseEntity<BookDetailResponse> getBook(@PathVariable Long id) {
        return ResponseEntity.ok(toBookResponse(getCatalogDetailUseCase.getBook(id)));
    }

    @GetMapping("/movies/{id}")
    public ResponseEntity<MovieDetailResponse> getMovie(@PathVariable Long id) {
        return ResponseEntity.ok(toMovieResponse(getCatalogDetailUseCase.getMovie(id)));
    }

    private static BookDetailResponse toBookResponse(BookDetail detail) {
        return new BookDetailResponse(
                detail.id(),
                detail.title(),
                detail.subtitle(),
                detail.synopsis(),
                detail.coverImageUrl(),
                detail.publicationYear(),
                detail.publisher(),
                detail.authors().stream().map(CatalogController::toPerson).toList(),
                detail.genres().stream().map(CatalogController::toGenre).toList(),
                toRating(detail.rating()),
                detail.reviews().stream().map(CatalogController::toReview).toList(),
                detail.adaptations().stream().map(CatalogController::toAdaptation).toList(),
                detail.recommendations().stream().map(CatalogController::toRelated).toList()
        );
    }

    private static MovieDetailResponse toMovieResponse(MovieDetail detail) {
        return new MovieDetailResponse(
                detail.id(),
                detail.title(),
                detail.originalTitle(),
                detail.synopsis(),
                detail.posterImageUrl(),
                detail.releaseYear(),
                detail.runtimeMinutes(),
                detail.directors().stream().map(CatalogController::toPerson).toList(),
                detail.genres().stream().map(CatalogController::toGenre).toList(),
                toRating(detail.rating()),
                detail.reviews().stream().map(CatalogController::toReview).toList(),
                detail.adaptations().stream().map(CatalogController::toAdaptation).toList(),
                detail.recommendations().stream().map(CatalogController::toRelated).toList()
        );
    }

    private static PersonCreditResponse toPerson(PersonCredit credit) {
        return new PersonCreditResponse(credit.id(), credit.name());
    }

    private static GenreResponse toGenre(GenreLabel genre) {
        return new GenreResponse(genre.id(), genre.name());
    }

    private static RatingSummaryResponse toRating(RatingSummary rating) {
        return new RatingSummaryResponse(rating.average(), rating.count());
    }

    private static ReviewResponse toReview(ReviewItem review) {
        return new ReviewResponse(
                review.id(),
                review.reviewerName(),
                review.title(),
                review.body(),
                review.linkedScore(),
                review.createdAt()
        );
    }

    private static AdaptationResponse toAdaptation(AdaptationRef adaptation) {
        return new AdaptationResponse(
                adaptation.id(),
                adaptation.bookId(),
                adaptation.bookTitle(),
                adaptation.bookCoverUrl(),
                adaptation.bookYear(),
                adaptation.movieId(),
                adaptation.movieTitle(),
                adaptation.moviePosterUrl(),
                adaptation.movieYear(),
                adaptation.adaptationType(),
                adaptation.fidelityNotes(),
                adaptation.adaptedYear()
        );
    }

    private static RelatedWorkResponse toRelated(RelatedWork work) {
        return new RelatedWorkResponse(work.id(), work.kind(), work.title(), work.imageUrl(), work.year());
    }
}
