package com.storysphere.presentation.dto;

import java.util.List;

public record UpdateProfileRequest(
        String bio,
        String avatarUrl,
        List<Long> favoriteGenreIds
) {
}
