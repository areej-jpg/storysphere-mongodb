package com.storysphere.domain.model;

public record SphereNodeRef(
        Long workId,
        String kind,
        String title,
        String creator,
        String synopsis,
        String imageUrl
) {
}
