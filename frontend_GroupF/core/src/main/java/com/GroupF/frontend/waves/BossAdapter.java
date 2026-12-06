package com.GroupF.frontend.waves;

import com.GroupF.frontend.objects.enemies.Enemy;
import com.GroupF.frontend.systems.BulletManager;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

// Guards and King, so the HUD shows their health bar
public class BossAdapter extends EnemyAdapter implements Boss {
    public BossAdapter(Enemy enemy, Difficulty difficulty, BulletManager bullets, float drawSize,
                       TextureRegion fallback, TextureRegion shadow) {
        super(enemy, difficulty, bullets, drawSize, fallback, shadow);
    }

    @Override public String getBossName() { return enemy.getName(); }
    @Override public float getHealthFraction() { return enemy.getHp() / enemy.getMaxHp(); }
}
