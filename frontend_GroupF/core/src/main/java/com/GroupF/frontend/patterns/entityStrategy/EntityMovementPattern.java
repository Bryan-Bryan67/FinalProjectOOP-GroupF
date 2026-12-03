package com.GroupF.frontend.patterns.entityStrategy;

import com.GroupF.frontend.objects.GameObject;

public interface EntityMovementPattern {
    void move(GameObject entity,float delta);
}
