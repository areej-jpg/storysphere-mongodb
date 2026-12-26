package com.storysphere.application.service;

import com.storysphere.application.port.in.GetRecommendationsUseCase;
import com.storysphere.domain.model.RecommendationFeed;
import com.storysphere.domain.model.RecommendationItem;
import com.storysphere.domain.repository.RecommendationRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class RecommendationService implements GetRecommendationsUseCase {

    private static final int SECTION_LIMIT = 8;
    private static final int FOR_YOU_LIMIT = 12;

    private final RecommendationRepository recommendationRepository;

    public RecommendationService(RecommendationRepository recommendationRepository) {
        this.recommendationRepository = recommendationRepository;
    }

    @Override
    public RecommendationFeed forUser(Long userId) {
        if (userId == null) {
            return RecommendationFeed.empty();
        }

        List<RecommendationItem> byGenre = recommendationRepository.findBySharedGenres(userId, SECTION_LIMIT);
        List<RecommendationItem> byAuthors = recommendationRepository.findByFavoriteAuthors(userId, SECTION_LIMIT);
        List<RecommendationItem> byDirectors = recommendationRepository.findByFavoriteDirectors(userId, SECTION_LIMIT);
        List<RecommendationItem> fromSimilar = recommendationRepository.findFromSimilarUsers(userId, SECTION_LIMIT);

        if (recommendationRepository.countUserRatings(userId) == 0
                && byGenre.isEmpty()
                && byAuthors.isEmpty()
                && byDirectors.isEmpty()
                && fromSimilar.isEmpty()) {
            List<RecommendationItem> popular = recommendationRepository.findPopularFallback(userId, FOR_YOU_LIMIT);
            return new RecommendationFeed(popular, List.of(), List.of(), List.of(), List.of());
        }

        List<RecommendationItem> forYou = blend(byGenre, byAuthors, byDirectors, fromSimilar, FOR_YOU_LIMIT);
        if (forYou.isEmpty()) {
            forYou = recommendationRepository.findPopularFallback(userId, FOR_YOU_LIMIT);
        }

        return new RecommendationFeed(forYou, byGenre, byAuthors, byDirectors, fromSimilar);
    }

    @Override
    public RecommendationFeed forDiscovery() {
        return new RecommendationFeed(
                recommendationRepository.findPopularFallback(null, FOR_YOU_LIMIT),
                List.of(),
                List.of(),
                List.of(),
                List.of()
        );
    }

    private static List<RecommendationItem> blend(
            List<RecommendationItem> byGenre,
            List<RecommendationItem> byAuthors,
            List<RecommendationItem> byDirectors,
            List<RecommendationItem> fromSimilar,
            int limit
    ) {
        Map<String, RecommendationItem> merged = new LinkedHashMap<>();
        List<List<RecommendationItem>> lanes = List.of(byGenre, fromSimilar, byAuthors, byDirectors);
        int max = lanes.stream().mapToInt(List::size).max().orElse(0);
        for (int i = 0; i < max && merged.size() < limit; i++) {
            for (List<RecommendationItem> lane : lanes) {
                if (i < lane.size()) {
                    RecommendationItem item = lane.get(i);
                    merged.putIfAbsent(key(item), item);
                    if (merged.size() >= limit) {
                        break;
                    }
                }
            }
        }
        return new ArrayList<>(merged.values());
    }

    private static String key(RecommendationItem item) {
        return item.kind() + ":" + item.id();
    }
}
