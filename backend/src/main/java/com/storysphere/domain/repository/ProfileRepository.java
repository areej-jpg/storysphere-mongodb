package com.storysphere.domain.repository;

import com.storysphere.domain.model.GenreRef;
import com.storysphere.domain.model.LibrarySummary;
import com.storysphere.domain.model.ProfileStats;
import com.storysphere.domain.model.ProfileUserRef;
import com.storysphere.domain.model.RecentReviewRef;
import com.storysphere.domain.model.SphereNodeRef;
import com.storysphere.domain.model.UserProfileIdentity;

import java.util.List;
import java.util.Optional;

public interface ProfileRepository {

    Optional<UserProfileIdentity> findIdentity(Long userId);

    List<GenreRef> findFavoriteGenres(Long userId);

    ProfileStats findStats(Long userId, boolean includePrivateLists);

    List<SphereNodeRef> findSphereNodes(Long userId, int limit);

    List<RecentReviewRef> findRecentReviews(Long userId, int limit);

    List<ProfileUserRef> findFollowers(Long userId, int limit);

    List<ProfileUserRef> findFollowing(Long userId, int limit);

    List<LibrarySummary> findLibraries(Long userId, boolean includePrivate);

    boolean isFollowing(Long followerId, Long followingId);

    void follow(Long followerId, Long followingId);

    void unfollow(Long followerId, Long followingId);

    void updateProfile(Long userId, String bio, String avatarUrl);

    boolean genresExist(List<Long> genreIds);

    void replaceFavoriteGenres(Long userId, List<Long> genreIds);
}
