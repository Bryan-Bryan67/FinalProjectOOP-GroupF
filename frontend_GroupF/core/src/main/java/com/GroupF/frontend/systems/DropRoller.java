package com.GroupF.frontend.systems;

import com.GroupF.frontend.objects.drops.DropFactory;
import com.GroupF.frontend.objects.drops.DropPool;
import com.GroupF.frontend.objects.drops.DropType;
import com.badlogic.gdx.math.MathUtils;

// what a dead zombie drops, mostly materials so crafting has something to use
class DropRoller {
    private static final DropType[] MATERIALS = {DropType.METAL_PARTS, DropType.CLOTH, DropType.GUNPOWDER, DropType.WOOD};

    void roll(DropPool pool, float x, float y) {
        float r = MathUtils.random();
        if (r < 0.60f) DropFactory.createDrop(pool, x, y, MATERIALS[MathUtils.random(MATERIALS.length - 1)], MathUtils.random(1, 2));
        else if (r < 0.78f) DropFactory.createDrop(pool, x, y, DropType.AMMO, 16);
        else if (r < 0.87f) DropFactory.createDrop(pool, x, y, DropType.HEALTH_ITEM, 1);
        else if (r < 0.93f) DropFactory.createDrop(pool, x, y, DropType.ARMOR, 1);
    }
}
