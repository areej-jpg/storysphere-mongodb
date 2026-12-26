package com.storysphere.domain.model;

import java.util.List;

public record TasteMatch(
        Long userId,
        String displayName,
        int matchPercent,
        int yourRatedCount,
        int theirRatedCount,
        List<TasteMatchWork> sharedWorks,
        List<GenreRef> sharedGenres
) {
}
