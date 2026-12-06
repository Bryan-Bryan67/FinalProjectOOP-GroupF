package com.GroupF.frontend.hud;

public enum MaterialType {
    METAL("icon_metal", "Metal"),
    CLOTH("icon_cloth", "Cloth"),
    GUNPOWDER("icon_gunpowder", "Gunpowder"),
    WOOD("icon_wood", "Wood");

    // our own icon, and the sprite name in Bryan's materials.png (used when its loaded)
    public final String icon;
    public final String sprite;

    MaterialType(String icon, String sprite) {
        this.icon = icon;
        this.sprite = sprite;
    }
}
