package com.storysphere.presentation.controller;

import com.storysphere.application.dto.UpdateProfileCommand;
import com.storysphere.application.port.in.ManageProfileUseCase;
import com.storysphere.domain.exception.InvalidCredentialsException;
import com.storysphere.domain.model.GenreRef;
import com.storysphere.domain.model.LibraryItemPreview;
import com.storysphere.domain.model.LibrarySummary;
import com.storysphere.domain.model.ProfileStats;
import com.storysphere.domain.model.ProfileUserRef;
import com.storysphere.domain.model.RecentReviewRef;
import com.storysphere.domain.model.SphereNodeRef;
import com.storysphere.domain.model.User;
import com.storysphere.domain.model.UserProfile;
import com.storysphere.presentation.dto.GenreResponse;
import com.storysphere.presentation.dto.LibraryItemPreviewResponse;
import com.storysphere.presentation.dto.LibrarySummaryResponse;
import com.storysphere.presentation.dto.ProfileResponse;
import com.storysphere.presentation.dto.ProfileStatsResponse;
import com.storysphere.presentation.dto.ProfileUserResponse;
import com.storysphere.presentation.dto.RecentReviewResponse;
import com.storysphere.presentation.dto.SphereNodeResponse;
import com.storysphere.presentation.dto.UpdateProfileRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
public class ProfileController {

    private final ManageProfileUseCase manageProfileUseCase;

    public ProfileController(ManageProfileUseCase manageProfileUseCase) {
        this.manageProfileUseCase = manageProfileUseCase;
    }

    @GetMapping("/me/profile")
    public ResponseEntity<ProfileResponse> myProfile(@AuthenticationPrincipal User user) {
        User current = requireUser(user);
        return ResponseEntity.ok(toResponse(manageProfileUseCase.getProfile(current.getId(), current.getId())));
    }

    @GetMapping("/{userId}/profile")
    public ResponseEntity<ProfileResponse> profile(
            @PathVariable Long userId,
            @AuthenticationPrincipal User viewer
    ) {
        Long viewerId = viewer == null ? null : viewer.getId();
        return ResponseEntity.ok(toResponse(manageProfileUseCase.getProfile(userId, viewerId)));
    }

    @PutMapping("/me/profile")
    public ResponseEntity<ProfileResponse> updateMyProfile(
            @AuthenticationPrincipal User user,
            @RequestBody UpdateProfileRequest request
    ) {
        User current = requireUser(user);
        UpdateProfileCommand command = new UpdateProfileCommand(
                request.bio(),
                request.avatarUrl(),
                request.favoriteGenreIds()
        );
        return ResponseEntity.ok(toResponse(manageProfileUseCase.updateMyProfile(current.getId(), command)));
    }

    @PostMapping("/{userId}/follow")
    public ResponseEntity<ProfileResponse> follow(
            @PathVariable Long userId,
            @AuthenticationPrincipal User user
    ) {
        User current = requireUser(user);
        return ResponseEntity.ok(toResponse(manageProfileUseCase.follow(current.getId(), userId)));
    }

    @DeleteMapping("/{userId}/follow")
    public ResponseEntity<ProfileResponse> unfollow(
            @PathVariable Long userId,
            @AuthenticationPrincipal User user
    ) {
        User current = requireUser(user);
        return ResponseEntity.ok(toResponse(manageProfileUseCase.unfollow(current.getId(), userId)));
    }

    private static User requireUser(User user) {
        if (user == null || user.getId() == null) {
            throw InvalidCredentialsException.invalidLogin();
        }
        return user;
    }

    private static ProfileResponse toResponse(UserProfile profile) {
        return new ProfileResponse(
                profile.id(),
                profile.username(),
                profile.displayName(),
                profile.bio(),
                profile.avatarUrl(),
                profile.ownProfile(),
                profile.following(),
                profile.favoriteGenres().stream().map(ProfileController::toGenre).toList(),
                toStats(profile.stats()),
                profile.sphereNodes().stream().map(ProfileController::toSphere).toList(),
                profile.recentReviews().stream().map(ProfileController::toReview).toList(),
                profile.followers().stream().map(ProfileController::toUser).toList(),
                profile.followingUsers().stream().map(ProfileController::toUser).toList(),
                profile.lists().stream().map(ProfileController::toLibrary).toList()
        );
    }

    private static GenreResponse toGenre(GenreRef genre) {
        return new GenreResponse(genre.id(), genre.name());
    }

    private static ProfileStatsResponse toStats(ProfileStats stats) {
        return new ProfileStatsResponse(
                stats.booksRated(),
                stats.moviesRated(),
                stats.reviewsWritten(),
                stats.listsCount(),
                stats.followersCount(),
                stats.followingCount()
        );
    }

    private static SphereNodeResponse toSphere(SphereNodeRef node) {
        return new SphereNodeResponse(
                node.workId(),
                node.kind(),
                node.title(),
                node.creator(),
                node.synopsis(),
                node.imageUrl()
        );
    }

    private static RecentReviewResponse toReview(RecentReviewRef review) {
        return new RecentReviewResponse(
                review.reviewId(),
                review.workId(),
                review.kind(),
                review.workTitle(),
                review.coverUrl(),
                review.title(),
                review.body(),
                review.createdAt()
        );
    }

    private static ProfileUserResponse toUser(ProfileUserRef user) {
        return new ProfileUserResponse(
                user.id(),
                user.username(),
                user.displayName(),
                user.avatarUrl()
        );
    }

    private static LibrarySummaryResponse toLibrary(LibrarySummary library) {
        return new LibrarySummaryResponse(
                library.id(),
                library.name(),
                library.description(),
                library.isPublic(),
                library.itemCount(),
                library.previewItems().stream().map(ProfileController::toPreview).toList()
        );
    }

    private static LibraryItemPreviewResponse toPreview(LibraryItemPreview item) {
        return new LibraryItemPreviewResponse(
                item.workId(),
                item.kind(),
                item.title(),
                item.imageUrl()
        );
    }
}
