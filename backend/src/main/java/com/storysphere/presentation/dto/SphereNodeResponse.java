package com.storysphere.presentation.dto;

public record SphereNodeResponse(
        Long workId,
        String kind,
        String title,
        String creator,
        String synopsis,
        String imageUrl
) {
}
