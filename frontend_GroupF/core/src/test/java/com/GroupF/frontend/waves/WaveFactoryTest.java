package com.GroupF.frontend.waves;

import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WaveFactoryTest {
    private final WaveFactory factory = new WaveFactory(new Random(1));

    @Test
    void bossWavesHaveExpectedBosses() {
        assertEquals(java.util.List.of(EnemyType.GUARDS, EnemyType.GUARDS), factory.create(WaveFactory.MINI_BOSS_WAVE).getEnemies());
        assertEquals(java.util.List.of(EnemyType.KING, EnemyType.GUARDS, EnemyType.GUARDS), factory.create(WaveFactory.FINAL_WAVE).getEnemies());
    }

    @Test
    void normalWavesGetBigger() {
        int last = 0;
        for (int wave = 1; wave < WaveFactory.FINAL_WAVE; wave++) {
            if (wave == WaveFactory.MINI_BOSS_WAVE) continue;
            int size = factory.create(wave).getEnemies().size();
            assertTrue(size > last, "wave " + wave + " should be bigger than the last one");
            last = size;
        }
    }

    @Test
    void harderEnemiesComeLater() {
        assertFalse(factory.create(1).getEnemies().contains(EnemyType.BASTION));
        assertFalse(factory.create(2).getEnemies().contains(EnemyType.MUTATED));
        assertTrue(factory.create(2).getEnemies().contains(EnemyType.BASTION));
        assertTrue(factory.create(3).getEnemies().contains(EnemyType.MUTATED));
    }

    @Test
    void spawnIntervalHasAFloor() {
        for (int wave = 1; wave <= 30; wave++) {
            assertTrue(factory.create(wave).getSpawnInterval() >= 0.35f);
        }
    }
}
