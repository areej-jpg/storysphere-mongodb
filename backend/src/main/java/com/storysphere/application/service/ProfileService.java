package com.storysphere.application.service;

import com.storysphere.application.dto.UpdateProfileCommand;
import com.storysphere.application.port.in.ManageProfileUseCase;
import com.storysphere.domain.exception.BusinessRuleViolationException;
import com.storysphere.domain.exception.ResourceNotFoundException;
import com.storysphere.domain.model.UserProfile;
import com.storysphere.domain.model.UserProfileIdentity;
import com.storysphere.domain.repository.ProfileRepository;
import org.springframework.stereotype.Service;

@Service
public class ProfileService implements ManageProfileUseCase {

    private static final int SPHERE_LIMIT = 24;
    private static final int REVIEW_LIMIT = 8;
    private static final int PEOPLE_LIMIT = 24;

    private final ProfileRepository profileRepository;

    public ProfileService(ProfileRepository profileRepository) {
        this.profileRepository = profileRepository;
    }

    @Override
    public UserProfile getProfile(Long profileUserId, Long viewerUserId) {
        return load(profileUserId, viewerUserId);
    }

    @Override
    public UserProfile updateMyProfile(Long userId, UpdateProfileCommand command) {
        requireIdentity(userId);
        String bio = command.bio() == null ? null : command.bio().trim();
        if (bio != null && bio.isEmpty()) {
            bio = null;
        }
        if (bio != null && bio.length() > 2000) {
            throw new BusinessRuleViolationException("Bio must be 2000 characters or fewer");
        }
        String avatarUrl = command.avatarUrl() == null ? null : command.avatarUrl().trim();
        if (avatarUrl != null && avatarUrl.isEmpty()) {
            avatarUrl = null;
        }
        if (avatarUrl != null && avatarUrl.length() > 512) {
            throw new BusinessRuleViolationException("Avatar URL must be 512 characters or fewer");
        }
        // Validated before any write so a rejected request changes nothing.
        if (command.favoriteGenreIds() != null && !profileRepository.genresExist(
                command.favoriteGenreIds().stream().filter(java.util.Objects::nonNull).toList())) {
            throw new ResourceNotFoundException("Genre not found");
        }
        profileRepository.updateProfile(userId, bio, avatarUrl);
        if (command.favoriteGenreIds() != null) {
            profileRepository.replaceFavoriteGenres(userId, command.favoriteGenreIds());
        }
        return load(userId, userId);
    }

    @Override
    public UserProfile follow(Long followerId, Long targetUserId) {
        requireIdentity(targetUserId);
        if (followerId.equals(targetUserId)) {
            throw new BusinessRuleViolationException("You cannot follow yourself");
        }
        profileRepository.follow(followerId, targetUserId);
        return load(targetUserId, followerId);
    }

    @Override
    public UserProfile unfollow(Long followerId, Long targetUserId) {
        requireIdentity(targetUserId);
        profileRepository.unfollow(followerId, targetUserId);
        return load(targetUserId, followerId);
    }

    private UserProfile load(Long profileUserId, Long viewerUserId) {
        UserProfileIdentity identity = requireIdentity(profileUserId);
        boolean ownProfile = viewerUserId != null && viewerUserId.equals(profileUserId);
        boolean following = !ownProfile && profileRepository.isFollowing(viewerUserId, profileUserId);

        return new UserProfile(
                identity.id(),
                identity.username(),
                identity.displayName(),
                identity.bio(),
                identity.avatarUrl(),
                ownProfile,
                following,
                profileRepository.findFavoriteGenres(profileUserId),
                profileRepository.findStats(profileUserId, ownProfile),
                profileRepository.findSphereNodes(profileUserId, SPHERE_LIMIT),
                profileRepository.findRecentReviews(profileUserId, REVIEW_LIMIT),
                profileRepository.findFollowers(profileUserId, PEOPLE_LIMIT),
                profileRepository.findFollowing(profileUserId, PEOPLE_LIMIT),
                profileRepository.findLibraries(profileUserId, ownProfile)
        );
    }

    private UserProfileIdentity requireIdentity(Long userId) {
        return profileRepository.findIdentity(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
    }
}
