package com.storysphere.presentation.dto;

public record SearchHitResponse(
        Long id,
        String category,
        String title,
        String subtitle,
        Integer year
) {
}
