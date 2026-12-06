package com.GroupF.frontend.waves;

import com.GroupF.frontend.world.Drawable;
import com.GroupF.frontend.world.World;
import com.badlogic.gdx.math.Rectangle;

// Enemy has to implement this (Bryan)
public interface WaveEnemy extends Drawable {
    boolean isAlive();

    Rectangle getHitbox();

    void update(float delta, World world);

    // true if this hit killed it
    default boolean takeDamage(int damage) {
        return false;
    }

    // points for killing it
    default int getScoreValue() {
        return 100;
    }

    @Override
    default float getDepth() {
        return getHitbox().y;
    }
}
