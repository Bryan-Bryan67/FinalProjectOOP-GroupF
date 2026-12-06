package com.GroupF.frontend.map;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ChipsTest {
    @Test
    void chipsGoBackToThePoolAndGetReused() {
        Chips chips = new Chips(null);
        chips.burst(0f, 0f, 8);
        assertEquals(8, chips.activeCount());
        for (int i = 0; i < 30; i++) chips.update(0.1f);
        assertEquals(0, chips.activeCount());
        assertEquals(8, chips.pooledCount());
        chips.burst(0f, 0f, 5);
        assertEquals(3, chips.pooledCount(), "used 5 from the pool instead of making new ones");
    }
}
