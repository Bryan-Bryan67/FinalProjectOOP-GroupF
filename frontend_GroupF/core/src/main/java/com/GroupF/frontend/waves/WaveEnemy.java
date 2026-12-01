package com.GroupF.frontend.waves;

import com.GroupF.frontend.world.World;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;

// Enemy needs to implement this (Bryan)
public interface WaveEnemy {
    boolean isAlive();

    Rectangle getHitbox();

    void update(float delta, World world);

    void render(ShapeRenderer shapes);
}
