package com.GroupF.frontend.waves;

import com.GroupF.frontend.world.World;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;

// enemy that does nothing, tests kill it by hand
class FakeEnemy implements WaveEnemy {
    final EnemyType type;
    final Rectangle hitbox;
    boolean alive = true;

    FakeEnemy(EnemyType type, float x, float y) {
        this.type = type;
        hitbox = new Rectangle(x - 12f, y - 12f, 24f, 24f);
    }

    @Override public boolean isAlive() { return alive; }
    @Override public Rectangle getHitbox() { return hitbox; }
    @Override public void update(float delta, World world) { }
    @Override public void draw(SpriteBatch batch) { }
}
