package com.storysphere.application.port.in;

import com.storysphere.domain.model.RecommendationFeed;

public interface GetRecommendationsUseCase {

    RecommendationFeed forUser(Long userId);

    RecommendationFeed forDiscovery();
}
