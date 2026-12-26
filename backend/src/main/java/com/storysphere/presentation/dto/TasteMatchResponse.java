package com.storysphere.presentation.dto;

import java.util.List;

public record TasteMatchResponse(
        Long userId,
        String displayName,
        int matchPercent,
        int yourRatedCount,
        int theirRatedCount,
        List<TasteMatchWorkResponse> sharedWorks,
        List<GenreResponse> sharedGenres
) {
}
