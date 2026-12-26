package com.storysphere.domain.model;

/**
 * A single hit from the global catalog search.
 */
public record SearchHit(
        Long id,
        SearchCategory category,
        String title,
        String subtitle,
        Integer year
) {
}
