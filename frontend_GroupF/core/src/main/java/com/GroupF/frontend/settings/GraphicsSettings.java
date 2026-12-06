package com.GroupF.frontend.settings;

import com.GroupF.frontend.hud.SaveStore;

// the options screen values, saved straight away. Values are saved +1 so 0 means "never set"
public class GraphicsSettings {
    public enum Display { WINDOWED, FULLSCREEN, BORDERLESS }

    public static final int[][] RESOLUTIONS = {{640, 480}, {960, 600}, {1280, 720}, {1600, 900}, {1920, 1080}};
    // 0 = no limit
    public static final int[] FPS_LIMITS = {30, 60, 120, 0};
    public static final int MIN_BRIGHTNESS = 80;
    public static final int MAX_BRIGHTNESS = 130;

    private final SaveStore store;
    private int resolution;
    private Display display;
    private boolean vsync;
    private int fps;
    private boolean highLights;
    private int brightness;
    private FontChoice font;
    private boolean crosshair;

    public GraphicsSettings(SaveStore store) {
        this.store = store;
        resolution = load("resolution", 0, RESOLUTIONS.length);
        display = Display.values()[load("display", 0, Display.values().length)];
        vsync = load("vsync", 1, 2) == 1;
        fps = load("fps", 1, FPS_LIMITS.length);
        highLights = load("lights", 0, 2) == 1;
        brightness = clampBrightness(load("brightness", 100, MAX_BRIGHTNESS + 1));
        font = FontChoice.values()[load("font", 0, FontChoice.values().length)];
        crosshair = load("crosshair", 1, 2) == 1;
    }

    private int load(String key, int fallback, int limit) {
        int saved = store.getInt("gfx_" + key) - 1;
        return saved >= 0 && saved < limit ? saved : fallback;
    }

    public void save() {
        put("resolution", resolution);
        put("display", display.ordinal());
        put("vsync", vsync ? 1 : 0);
        put("fps", fps);
        put("lights", highLights ? 1 : 0);
        put("brightness", brightness);
        put("font", font.ordinal());
        put("crosshair", crosshair ? 1 : 0);
        store.flush();
    }

    private void put(String key, int value) {
        store.putInt("gfx_" + key, value + 1);
    }

    private static int clampBrightness(int value) {
        return Math.max(MIN_BRIGHTNESS, Math.min(MAX_BRIGHTNESS, value));
    }

    public GraphicsSettings copy() {
        GraphicsSettings c = new GraphicsSettings(store);
        c.resolution = resolution; c.display = display; c.vsync = vsync; c.fps = fps;
        c.highLights = highLights; c.brightness = brightness; c.font = font; c.crosshair = crosshair;
        return c;
    }

    public void copyFrom(GraphicsSettings o) {
        resolution = o.resolution; display = o.display; vsync = o.vsync; fps = o.fps;
        highLights = o.highLights; brightness = o.brightness; font = o.font; crosshair = o.crosshair;
    }

    // step = -1 or 1, wraps around. maxResolution stops it offering sizes bigger than the screen
    public void cycleResolution(int step, int maxResolution) {
        int count = Math.max(1, Math.min(RESOLUTIONS.length, maxResolution + 1));
        resolution = Math.floorMod(resolution + step, count);
    }

    public void cycleDisplay(int step) { display = Display.values()[Math.floorMod(display.ordinal() + step, Display.values().length)]; }
    public void cycleFps(int step) { fps = Math.floorMod(fps + step, FPS_LIMITS.length); }
    public void toggleVsync() { vsync = !vsync; }
    public void toggleLights() { highLights = !highLights; }
    public void toggleCrosshair() { crosshair = !crosshair; }
    public void changeBrightness(int step) { brightness = clampBrightness(brightness + step * 10); }
    public void setFont(FontChoice font) { this.font = font; }

    public int getResolution() { return resolution; }
    public int getWidth() { return RESOLUTIONS[resolution][0]; }
    public int getHeight() { return RESOLUTIONS[resolution][1]; }
    public Display getDisplay() { return display; }
    public boolean isVsync() { return vsync; }
    public int getFpsLimit() { return FPS_LIMITS[fps]; }
    public boolean isHighLights() { return highLights; }
    public int getBrightness() { return brightness; }
    public FontChoice getFont() { return font; }
    public boolean isCrosshair() { return crosshair; }

    // same screen size and mode means the confirm box isnt needed
    public boolean sameDisplayAs(GraphicsSettings o) {
        return resolution == o.resolution && display == o.display;
    }
}
