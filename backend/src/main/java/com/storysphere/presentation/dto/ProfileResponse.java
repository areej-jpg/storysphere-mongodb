package com.storysphere.presentation.dto;

import java.util.List;

public record ProfileResponse(
        Long id,
        String username,
        String displayName,
        String bio,
        String avatarUrl,
        boolean isOwnProfile,
        boolean isFollowing,
        List<GenreResponse> favoriteGenres,
        ProfileStatsResponse stats,
        List<SphereNodeResponse> sphereNodes,
        List<RecentReviewResponse> recentReviews,
        List<ProfileUserResponse> followers,
        List<ProfileUserResponse> following,
        List<LibrarySummaryResponse> lists
) {
}
