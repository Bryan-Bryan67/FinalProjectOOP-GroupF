package com.GroupF.frontend.demo;

import com.GroupF.frontend.Assets;
import com.GroupF.frontend.waves.Difficulty;
import com.GroupF.frontend.waves.EnemyFactory;
import com.GroupF.frontend.waves.EnemyType;
import com.GroupF.frontend.waves.WaveEnemy;
import com.badlogic.gdx.graphics.Color;

// temp, swap with the real enemies later
public class DemoEnemyFactory implements EnemyFactory {
    private final Assets assets;

    public DemoEnemyFactory(Assets assets) {
        this.assets = assets;
    }

    @Override
    public WaveEnemy create(EnemyType type, float x, float y, Difficulty d) {
        switch (type) {
            case BASTION: return enemy(x, y, 140, 10, 60, 38, new Color(0.6f, 0.68f, 0.8f, 1f), d);
            case MUTATED: return enemy(x, y, 60, 6, 100, 32, new Color(0.75f, 0.55f, 0.85f, 1f), d);
            case GUARDS: return new DemoBoss("Guards", assets, x, y, 500, 12, 70, 50, new Color(0.95f, 0.65f, 0.35f, 1f), d,
                EnemyType.SLASHER);
            case KING: return new DemoBoss("King", assets, x, y, 900, 15, 65, 62, new Color(0.85f, 0.3f, 0.28f, 1f), d,
                EnemyType.SLASHER, EnemyType.BASTION, EnemyType.MUTATED);
            default: return enemy(x, y, 70, 6, 85, 32, new Color(0.62f, 0.75f, 0.45f, 1f), d);
        }
    }

    private WaveEnemy enemy(float x, float y, float health, float damage, float speed, float size, Color color,
                            Difficulty d, EnemyType... summons) {
        return new DemoEnemy(assets, x, y, health, damage, speed, size, color, d, summons);
    }
}
