package com.GroupF.frontend.demo;

import com.GroupF.frontend.waves.Difficulty;
import com.GroupF.frontend.waves.EnemyFactory;
import com.GroupF.frontend.waves.EnemyType;
import com.GroupF.frontend.waves.WaveEnemy;
import com.badlogic.gdx.graphics.Color;

/** TEMPORARY: replace with a factory that builds Bryan's Slasher, Bastion, Mutated, Guards and King. */
public class DemoEnemyFactory implements EnemyFactory {
    @Override
    public WaveEnemy create(EnemyType type, float x, float y, Difficulty d) {
        switch (type) {
            case BASTION: return new DemoEnemy(x, y, 140, 10, 60, 15, Color.SLATE, d);
            case MUTATED: return new DemoEnemy(x, y, 60, 6, 100, 11, Color.PURPLE, d);
            case GUARDS: return new DemoEnemy(x, y, 500, 12, 70, 20, Color.ORANGE, d, EnemyType.SLASHER);
            case KING: return new DemoEnemy(x, y, 900, 15, 65, 24, Color.MAROON, d,
                EnemyType.SLASHER, EnemyType.BASTION, EnemyType.MUTATED);
            default: return new DemoEnemy(x, y, 70, 6, 85, 12, Color.OLIVE, d);
        }
    }
}
