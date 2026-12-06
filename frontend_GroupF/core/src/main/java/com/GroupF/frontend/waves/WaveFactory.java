package com.GroupF.frontend.waves;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

// Factory Pattern, makes each wave, boss waves too
public class WaveFactory {
    public static final int MINI_BOSS_WAVE = 5;
    public static final int FINAL_WAVE = 10;

    private final Random random;

    public WaveFactory(Random random) {
        this.random = random;
    }

    // zombies that keep coming while the bus warms up
    public Wave createEscape() {
        return new Wave(FINAL_WAVE, "Escape", List.of(EnemyType.SLASHER, EnemyType.SLASHER, EnemyType.MUTATED,
            EnemyType.SLASHER, EnemyType.BASTION), 1.1f, Difficulty.forWave(FINAL_WAVE));
    }

    public Wave create(int number) {
        Difficulty difficulty = Difficulty.forWave(number);
        if (number == MINI_BOSS_WAVE) {
            return new Wave(number, "Wave 5: Guards", List.of(EnemyType.GUARDS, EnemyType.GUARDS), 1f, difficulty);
        }
        if (number == FINAL_WAVE) {
            return new Wave(number, "Last wave: King", List.of(EnemyType.KING, EnemyType.GUARDS, EnemyType.GUARDS), 1f, difficulty);
        }
        int total = 5 + 3 * number;
        int bastions = number < 2 ? 0 : Math.round(total * Math.min(0.3f, 0.06f * number));
        int mutated = number < 3 ? 0 : Math.round(total * Math.min(0.3f, 0.05f * number));
        List<EnemyType> enemies = new ArrayList<>();
        for (int i = 0; i < total; i++) {
            if (i < bastions) enemies.add(EnemyType.BASTION);
            else if (i < bastions + mutated) enemies.add(EnemyType.MUTATED);
            else enemies.add(EnemyType.SLASHER);
        }
        Collections.shuffle(enemies, random);
        return new Wave(number, "Wave " + number, enemies, Math.max(0.35f, 1.2f - 0.09f * (number - 1)), difficulty);
    }
}
