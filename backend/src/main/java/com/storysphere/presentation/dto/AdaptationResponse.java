package com.storysphere.presentation.dto;

public record AdaptationResponse(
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
