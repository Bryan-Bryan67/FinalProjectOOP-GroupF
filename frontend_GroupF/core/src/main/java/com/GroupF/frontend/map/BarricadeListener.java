package com.GroupF.frontend.map;

// Observer Pattern, PlayState uses this for chips, points and the "door is down" message
public interface BarricadeListener {
    default void onPlankBroken(Barricade barricade) { }

    default void onBarricadeDown(Barricade barricade) { }

    default void onPlankAdded(Barricade barricade) { }

    // each of the two hammer hits when a plank goes on
    default void onHammer(Barricade barricade) { }
}
