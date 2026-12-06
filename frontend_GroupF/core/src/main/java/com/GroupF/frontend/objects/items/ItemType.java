package com.GroupF.frontend.objects.items;

public enum ItemType {
    METAL(true), CLOTH(true), GUNPOWDER(true), WOOD(true),
    AMMO(false), HEALTH_ITEM(false), ARMOR(false);

    private final boolean material;

    ItemType(boolean material) {
        this.material = material;
    }

    public boolean isMaterial() {
        return material;
    }
}
