package com.GroupF.frontend.world;

import com.GroupF.frontend.map.GameMap;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

/** What the play state needs from the player. Rifano's Player can implement this. */
public interface PlayerActor {
    Rectangle getHitbox();

    boolean isAlive();

    void takeDamage(float amount);

    /** aim is the mouse position in world coordinates. */
    void update(float delta, GameMap map, Vector2 aim);

    void render(ShapeRenderer shapes);
}
