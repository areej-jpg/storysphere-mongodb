package com.storysphere.infrastructure.persistence.adapter;

import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TasteMatchRepositoryAdapterTest {

    @Test
    void computesJaccardPercentageFromHighlyRatedWorkSets() {
        assertEquals(33, TasteMatchRepositoryAdapter.jaccardPercent(
                Set.of("BOOK:1", "MOVIE:2"),
                Set.of("MOVIE:2", "BOOK:3")
        ));
    }

    @Test
    void emptyTasteSetsHaveNoMatch() {
        assertEquals(0, TasteMatchRepositoryAdapter.jaccardPercent(Set.of(), Set.of()));
    }
}
