package com.storysphere.presentation.dto;

public record TasteMatchWorkResponse(
        Long id,
        String kind,
        String title,
        String imageUrl,
        Integer year,
        int yourScore,
        int theirScore
) {
}
