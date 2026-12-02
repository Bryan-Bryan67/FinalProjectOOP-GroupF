package com.GroupF.frontend.demo;

import com.GroupF.frontend.Assets;
import com.GroupF.frontend.waves.Boss;
import com.GroupF.frontend.waves.Difficulty;
import com.GroupF.frontend.waves.EnemyType;
import com.badlogic.gdx.graphics.Color;

// temp boss so the health bar can be tested
public class DemoBoss extends DemoEnemy implements Boss {
    private final String name;

    DemoBoss(String name, Assets assets, float x, float y, float health, float damage, float speed, float size,
             Color color, Difficulty difficulty, EnemyType... summons) {
        super(assets, x, y, health, damage, speed, size, color, difficulty, summons);
        this.name = name;
    }

    @Override public String getBossName() { return name; }
    @Override public float getHealthFraction() { return Math.max(0f, health / maxHealth); }
}
