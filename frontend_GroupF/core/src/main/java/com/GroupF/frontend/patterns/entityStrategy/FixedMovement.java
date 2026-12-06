package com.GroupF.frontend.patterns.entityStrategy;

import com.GroupF.frontend.objects.GameObject;
import com.GroupF.frontend.objects.player.Player;

// stays where it is
public class FixedMovement implements EntityMovementPattern {
    @Override
    public void move(GameObject entity, Player player, float delta) {
    }
}
