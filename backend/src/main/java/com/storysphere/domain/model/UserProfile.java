package com.storysphere.domain.model;

import java.util.List;

public record UserProfile(
        Long id,
        String username,
        String displayName,
        String bio,
        String avatarUrl,
        boolean ownProfile,
        boolean following,
        List<GenreRef> favoriteGenres,
        ProfileStats stats,
        List<SphereNodeRef> sphereNodes,
        List<RecentReviewRef> recentReviews,
        List<ProfileUserRef> followers,
        List<ProfileUserRef> followingUsers,
        List<LibrarySummary> lists
) {
}
