package com.GroupF.frontend.world;

import com.GroupF.frontend.map.GameMap;
import com.GroupF.frontend.waves.EnemyType;

// things enemies can access
public interface World {
    PlayerActor getPlayer();

    GameMap getMap();

    void summon(EnemyType type, float x, float y);
}
