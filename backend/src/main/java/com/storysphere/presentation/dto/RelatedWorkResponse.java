package com.storysphere.presentation.dto;

public record RelatedWorkResponse(
        Long id,
        String kind,
        String title,
        String imageUrl,
        Integer year
) {
}
