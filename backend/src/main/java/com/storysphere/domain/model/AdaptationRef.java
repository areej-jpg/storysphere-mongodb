package com.storysphere.domain.model;

/**
 * A book ↔ movie adaptation link with enough metadata for cross-navigation UI.
 */
public record AdaptationRef(
        Long id,
        Long bookId,
        String bookTitle,
        String bookCoverUrl,
        Integer bookYear,
        Long movieId,
        String movieTitle,
        String moviePosterUrl,
        Integer movieYear,
        String adaptationType,
        String fidelityNotes,
        Integer adaptedYear
) {
}
