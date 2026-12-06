package com.GroupF.frontend.states;

import com.GroupF.frontend.objects.player.Player;

/**
 * State Pattern:
 * Manages player movement and physiological status (Walking, Sprinting, Exhausted).
 */
public interface PlayerState {
    void update(Player player, float delta, boolean isMoving, boolean sprintRequested);
    float getSpeedMultiplier(Player player);
    String getStateName();
}
