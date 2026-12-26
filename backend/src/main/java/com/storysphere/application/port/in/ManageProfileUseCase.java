package com.storysphere.application.port.in;

import com.storysphere.application.dto.UpdateProfileCommand;
import com.storysphere.domain.model.UserProfile;

public interface ManageProfileUseCase {

    UserProfile getProfile(Long profileUserId, Long viewerUserId);

    UserProfile updateMyProfile(Long userId, UpdateProfileCommand command);

    UserProfile follow(Long followerId, Long targetUserId);

    UserProfile unfollow(Long followerId, Long targetUserId);
}
