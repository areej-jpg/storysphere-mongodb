package com.storysphere.application.dto;

import java.util.List;

public record UpdateProfileCommand(
        String bio,
        String avatarUrl,
        List<Long> favoriteGenreIds
) {
}
