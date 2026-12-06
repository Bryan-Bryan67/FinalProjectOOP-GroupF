package com.GroupF.frontend.waves;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DifficultyTest {
    @Test
    void waveOneIsNormalStats() {
        Difficulty d = Difficulty.forWave(1);
        assertEquals(1f, d.health, 0.0001f);
        assertEquals(1f, d.damage, 0.0001f);
        assertEquals(1f, d.speed, 0.0001f);
    }

    @Test
    void laterWavesAreStrongerButSpeedIsCapped() {
        assertTrue(Difficulty.forWave(9).health > Difficulty.forWave(2).health);
        assertEquals(1.4f, Difficulty.forWave(50).speed, 0.0001f);
    }
}
