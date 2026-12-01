package com.GroupF.frontend.world;

import com.GroupF.frontend.map.GameMap;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

// Player needs to implement this (Rifano)
public interface PlayerActor {
    Rectangle getHitbox();

    boolean isAlive();

    void takeDamage(float amount);

    // aim = mouse position in the world
    void update(float delta, GameMap map, Vector2 aim);

    void render(ShapeRenderer shapes);
}
