package com.GroupF.frontend.waves;

import com.GroupF.frontend.world.World;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;

/** What the wave system needs from an enemy. Bryan's Enemy base class can implement this. */
public interface WaveEnemy {
    boolean isAlive();

    Rectangle getHitbox();

    void update(float delta, World world);

    void render(ShapeRenderer shapes);
}
