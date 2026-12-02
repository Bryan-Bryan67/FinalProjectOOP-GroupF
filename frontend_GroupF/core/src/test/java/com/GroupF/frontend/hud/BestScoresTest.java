package com.GroupF.frontend.hud;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BestScoresTest {
    private static class MemoryStore implements ScoreStore {
        final Map<String, Integer> values = new HashMap<>();
        int flushes;

        @Override public int getInt(String key) { return values.getOrDefault(key, 0); }
        @Override public void putInt(String key, int value) { values.put(key, value); }
        @Override public void flush() { flushes++; }
    }

    @Test
    void onlyHigherPointsCountAsNewBest() {
        BestScores best = new BestScores(new MemoryStore());
        assertFalse(best.hasPlayed());
        assertTrue(best.record(500, 3, false));
        assertFalse(best.record(200, 2, false));
        assertTrue(best.record(900, 2, false));
        assertEquals(900, best.getPoints());
        assertEquals(3, best.getWave(), "best wave is kept even when points beat it on a shorter run");
    }

    @Test
    void countsWinsAndSavesEveryTime() {
        MemoryStore store = new MemoryStore();
        BestScores best = new BestScores(store);
        best.record(100, 10, true);
        best.record(50, 10, true);
        assertEquals(2, best.getWins());
        assertEquals(2, store.flushes);
    }
}
