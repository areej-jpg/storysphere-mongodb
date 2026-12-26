package com.storysphere.presentation.controller;

import com.storysphere.application.port.in.GetRecommendationsUseCase;
import com.storysphere.domain.exception.InvalidCredentialsException;
import com.storysphere.domain.model.RecommendationFeed;
import com.storysphere.domain.model.RecommendationItem;
import com.storysphere.domain.model.User;
import com.storysphere.presentation.dto.RecommendationFeedResponse;
import com.storysphere.presentation.dto.RecommendationItemResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/recommendations")
public class RecommendationController {

    private final GetRecommendationsUseCase getRecommendationsUseCase;

    public RecommendationController(GetRecommendationsUseCase getRecommendationsUseCase) {
        this.getRecommendationsUseCase = getRecommendationsUseCase;
    }

    @GetMapping
    public ResponseEntity<RecommendationFeedResponse> forCurrentUser(@AuthenticationPrincipal User user) {
        if (user == null || user.getId() == null) {
            throw InvalidCredentialsException.invalidLogin();
        }
        RecommendationFeed feed = getRecommendationsUseCase.forUser(user.getId());
        return ResponseEntity.ok(toResponse(feed));
    }

    @GetMapping("/discover")
    public ResponseEntity<RecommendationFeedResponse> discover() {
        return ResponseEntity.ok(toResponse(getRecommendationsUseCase.forDiscovery()));
    }

    private static RecommendationFeedResponse toResponse(RecommendationFeed feed) {
        return new RecommendationFeedResponse(
                feed.forYou().stream().map(RecommendationController::toItem).toList(),
                feed.byGenre().stream().map(RecommendationController::toItem).toList(),
                feed.byAuthors().stream().map(RecommendationController::toItem).toList(),
                feed.byDirectors().stream().map(RecommendationController::toItem).toList(),
                feed.fromSimilarUsers().stream().map(RecommendationController::toItem).toList()
        );
    }

    private static RecommendationItemResponse toItem(RecommendationItem item) {
        return new RecommendationItemResponse(
                item.id(),
                item.kind(),
                item.title(),
                item.imageUrl(),
                item.year(),
                item.reason(),
                item.strategy(),
                item.score()
        );
    }
}
