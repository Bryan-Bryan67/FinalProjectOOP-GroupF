package com.GroupF.frontend.world;

import com.GroupF.frontend.map.GameMap;
import com.GroupF.frontend.waves.EnemyType;

/** The part of the running game that enemies are allowed to see. */
public interface World {
    PlayerActor getPlayer();

    GameMap getMap();

    /** Used by Guards and King. */
    void summon(EnemyType type, float x, float y);
}
