package com.GroupF.frontend.waves;

import com.GroupF.frontend.Assets;
import com.GroupF.frontend.objects.enemies.Bastion;
import com.GroupF.frontend.objects.enemies.Guards;
import com.GroupF.frontend.objects.enemies.King;
import com.GroupF.frontend.objects.enemies.Mutated;
import com.GroupF.frontend.objects.enemies.Slasher;
import com.GroupF.frontend.systems.BulletManager;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

// Factory Pattern: makes the real enemies (Bryan's classes) for each wave
public class GameEnemyFactory implements EnemyFactory {
    private final BulletManager bullets;
    private final TextureRegion fallback;
    private final TextureRegion shadow;

    public GameEnemyFactory(Assets assets, BulletManager bullets) {
        this.bullets = bullets;
        fallback = assets.world.findRegion("zombie");
        shadow = assets.world.findRegion("shadow");
    }

    @Override
    public WaveEnemy create(EnemyType type, float x, float y, Difficulty d) {
        // enemies are 16x16, x and y here are the center
        float left = x - 8f;
        float bottom = y - 8f;
        switch (type) {
            case BASTION: return new EnemyAdapter(new Bastion(left, bottom), d, bullets, 34f, fallback, shadow);
            case MUTATED: return new EnemyAdapter(new Mutated(left, bottom), d, bullets, 32f, fallback, shadow);
            case GUARDS: return new BossAdapter(new Guards(left, bottom), d, bullets, 44f, fallback, shadow);
            case KING: return new BossAdapter(new King(left, bottom), d, bullets, 52f, fallback, shadow);
            default: return new EnemyAdapter(new Slasher(left, bottom), d, bullets, 32f, fallback, shadow);
        }
    }
}
