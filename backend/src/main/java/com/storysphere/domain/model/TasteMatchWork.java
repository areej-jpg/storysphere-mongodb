package com.storysphere.domain.model;

public record TasteMatchWork(
        Long id,
        String kind,
        String title,
        String imageUrl,
        Integer year,
        int yourScore,
        int theirScore
) {
}
