package com.GroupF.frontend.patterns.entityStrategy;

import com.GroupF.frontend.objects.GameObject;
import com.GroupF.frontend.objects.player.Player;

public interface EntityMovementPattern {
    void move(GameObject entity, Player player, float delta);
}
