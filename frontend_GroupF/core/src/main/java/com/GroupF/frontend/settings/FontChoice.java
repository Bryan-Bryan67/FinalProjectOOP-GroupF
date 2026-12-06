package com.GroupF.frontend.settings;

// fonts the player can pick. Pixel is drawn by us, the rest are free OFL fonts in assets/fonts
public enum FontChoice {
    PIXEL("Pixel", null, 0, 1f),
    PRESS_START("Press Start 2P", "fonts/PressStart2P-Regular.ttf", 8, 1f),
    VT323("VT323", "fonts/VT323-Regular.ttf", 16, 1f),
    PIXELIFY("Pixelify Sans", "fonts/PixelifySans-Regular.ttf", 16, 1f);

    public final String label;
    // null = built in bitmap font
    public final String file;
    // size the ttf gets drawn at (its own pixel grid), scale is a manual nudge on top of the auto match
    public final int size;
    public final float scale;

    FontChoice(String label, String file, int size, float scale) {
        this.label = label;
        this.file = file;
        this.size = size;
        this.scale = scale;
    }
}
