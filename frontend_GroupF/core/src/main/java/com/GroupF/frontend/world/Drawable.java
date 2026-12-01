package com.GroupF.frontend.world;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;

// anything drawn in the world, lower on the map = drawn later so it looks in front
public interface Drawable {
    float getDepth();

    void draw(SpriteBatch batch);
}
