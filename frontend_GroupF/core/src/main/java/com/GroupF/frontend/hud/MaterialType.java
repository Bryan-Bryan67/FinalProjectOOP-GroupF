package com.GroupF.frontend.hud;

import com.badlogic.gdx.graphics.Color;

public enum MaterialType {
    METAL("Metal", new Color(0.72f, 0.75f, 0.8f, 1f)),
    CLOTH("Cloth", new Color(0.85f, 0.65f, 0.6f, 1f)),
    GUNPOWDER("Gunpowder", new Color(0.4f, 0.4f, 0.42f, 1f)),
    WOOD("Wood", new Color(0.62f, 0.42f, 0.24f, 1f));

    public final String label;
    public final Color color;

    MaterialType(String label, Color color) {
        this.label = label;
        this.color = color;
    }
}
