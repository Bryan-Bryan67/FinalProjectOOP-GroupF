package com.GroupF.frontend.world;

import com.GroupF.frontend.map.Barricade;
import com.GroupF.frontend.map.GameMap;
import com.GroupF.frontend.waves.EnemyType;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

// stuff enemies can access
public interface World {
    PlayerActor getPlayer();

    GameMap getMap();

    void summon(EnemyType type, float x, float y);

    // the barricade in the way if a zombie walks this direction, null if theres none
    Barricade barricadeAhead(Rectangle hitbox, Vector2 direction);
}
