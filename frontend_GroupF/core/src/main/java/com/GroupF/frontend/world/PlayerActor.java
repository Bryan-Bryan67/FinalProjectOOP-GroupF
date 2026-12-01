package com.GroupF.frontend.world;

import com.GroupF.frontend.map.GameMap;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

// Player has to implement this (Rifano)
public interface PlayerActor extends Drawable {
    Rectangle getHitbox();

    boolean isAlive();

    void takeDamage(float amount);

    // aim = mouse pos in the world
    void update(float delta, GameMap map, Vector2 aim);

    @Override
    default float getDepth() {
        return getHitbox().y;
    }
}
