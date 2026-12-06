package com.GroupF.frontend.settings;

import com.GroupF.frontend.hud.SaveStore;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GraphicsSettingsTest {
    static class MemoryStore implements SaveStore {
        final Map<String, Integer> values = new HashMap<>();
        @Override public int getInt(String key) { return values.getOrDefault(key, 0); }
        @Override public void putInt(String key, int value) { values.put(key, value); }
        @Override public void flush() { }
    }

    @Test
    void sensibleDefaults() {
        GraphicsSettings s = new GraphicsSettings(new MemoryStore());
        assertEquals(640, s.getWidth());
        assertEquals(GraphicsSettings.Display.WINDOWED, s.getDisplay());
        assertTrue(s.isVsync());
        assertEquals(60, s.getFpsLimit());
        assertEquals(100, s.getBrightness());
        assertEquals(FontChoice.PIXEL, s.getFont());
        assertTrue(s.isCrosshair());
    }

    @Test
    void savesAndLoadsEverything() {
        MemoryStore store = new MemoryStore();
        GraphicsSettings s = new GraphicsSettings(store);
        s.cycleResolution(1, 4);
        s.cycleDisplay(1);
        s.toggleVsync();
        s.cycleFps(1);
        s.toggleLights();
        s.changeBrightness(2);
        s.setFont(FontChoice.VT323);
        s.toggleCrosshair();
        s.save();
        GraphicsSettings loaded = new GraphicsSettings(store);
        assertEquals(960, loaded.getWidth());
        assertEquals(GraphicsSettings.Display.FULLSCREEN, loaded.getDisplay());
        assertFalse(loaded.isVsync());
        assertEquals(120, loaded.getFpsLimit());
        assertTrue(loaded.isHighLights());
        assertEquals(120, loaded.getBrightness());
        assertEquals(FontChoice.VT323, loaded.getFont());
        assertFalse(loaded.isCrosshair());
    }

    @Test
    void resolutionWrapsAndRespectsTheScreen() {
        GraphicsSettings s = new GraphicsSettings(new MemoryStore());
        s.cycleResolution(-1, 2);
        assertEquals(1280, s.getWidth(), "wraps to the biggest that fits");
        s.cycleResolution(1, 2);
        assertEquals(640, s.getWidth());
    }

    @Test
    void brightnessStaysInRange() {
        GraphicsSettings s = new GraphicsSettings(new MemoryStore());
        for (int i = 0; i < 20; i++) s.changeBrightness(1);
        assertEquals(GraphicsSettings.MAX_BRIGHTNESS, s.getBrightness());
        for (int i = 0; i < 20; i++) s.changeBrightness(-1);
        assertEquals(GraphicsSettings.MIN_BRIGHTNESS, s.getBrightness());
    }

    @Test
    void copyAndRevert() {
        GraphicsSettings s = new GraphicsSettings(new MemoryStore());
        GraphicsSettings before = s.copy();
        s.cycleResolution(1, 4);
        assertFalse(s.sameDisplayAs(before));
        s.copyFrom(before);
        assertTrue(s.sameDisplayAs(before));
    }
}
