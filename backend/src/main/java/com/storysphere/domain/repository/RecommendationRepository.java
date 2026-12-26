package com.storysphere.domain.repository;

import com.storysphere.domain.model.RecommendationItem;

import java.util.List;

public interface RecommendationRepository {

    List<RecommendationItem> findBySharedGenres(Long userId, int limit);

    List<RecommendationItem> findByFavoriteAuthors(Long userId, int limit);

    List<RecommendationItem> findByFavoriteDirectors(Long userId, int limit);

    List<RecommendationItem> findFromSimilarUsers(Long userId, int limit);

    List<RecommendationItem> findPopularFallback(Long userId, int limit);

    long countUserRatings(Long userId);
}
