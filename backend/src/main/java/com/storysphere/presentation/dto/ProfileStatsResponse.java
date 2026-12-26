package com.storysphere.presentation.dto;

public record ProfileStatsResponse(
        long booksRated,
        long moviesRated,
        long reviewsWritten,
        long listsCount,
        long followersCount,
        long followingCount
) {
}
