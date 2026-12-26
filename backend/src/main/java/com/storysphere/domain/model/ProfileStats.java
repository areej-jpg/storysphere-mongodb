package com.storysphere.domain.model;

public record ProfileStats(
        long booksRated,
        long moviesRated,
        long reviewsWritten,
        long listsCount,
        long followersCount,
        long followingCount
) {
}
