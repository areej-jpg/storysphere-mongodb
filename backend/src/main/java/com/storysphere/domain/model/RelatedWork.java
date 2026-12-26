package com.storysphere.domain.model;

public record RelatedWork(
        Long id,
        String kind,
        String title,
        String imageUrl,
        Integer year
) {
}
