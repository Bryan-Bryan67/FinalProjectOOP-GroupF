package com.GroupF.frontend.objects.drops;

import java.util.Random;

 //Factory Pattern:

public class DropFactory {
    private static final Random random = new Random();

    public static DropItem createDrop(DropPool pool, float x, float y, DropType type, int quantity) {
        if (pool == null) return null;
        return pool.obtain(x, y, type, quantity);
    }

    public static DropItem createDrop(DropPool pool, float x, float y, DropType type) {
        return createDrop(pool, x, y, type, type.getDefaultAmount());
    }

    public static DropItem createZombieLoot(DropPool pool, float x, float y) {
        int roll = random.nextInt(100);
        DropType selected;

        if (roll < 25) {
            selected = DropType.WOOD;
        } else if (roll < 45) {
            selected = DropType.METAL_PARTS;
        } else if (roll < 60) {
            selected = DropType.CLOTH;
        } else if (roll < 75) {
            selected = DropType.GUNPOWDER;
        } else if (roll < 88) {
            selected = DropType.AMMO;
        } else if (roll < 95) {
            selected = DropType.HEALTH_ITEM;
        } else {
            selected = DropType.ARMOR;
        }

        return createDrop(pool, x, y, selected, selected.getDefaultAmount());
    }
}
