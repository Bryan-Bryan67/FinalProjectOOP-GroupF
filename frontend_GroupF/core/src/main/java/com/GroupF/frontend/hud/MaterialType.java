package com.GroupF.frontend.hud;

public enum MaterialType {
    METAL("icon_metal"),
    CLOTH("icon_cloth"),
    GUNPOWDER("icon_gunpowder"),
    WOOD("icon_wood");

    public final String icon;

    MaterialType(String icon) {
        this.icon = icon;
    }
}
