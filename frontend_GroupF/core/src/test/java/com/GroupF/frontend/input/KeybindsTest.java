package com.GroupF.frontend.input;

import com.GroupF.frontend.hud.SaveStore;
import com.badlogic.gdx.Input;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class KeybindsTest {
    static class MemoryStore implements SaveStore {
        final Map<String, Integer> values = new HashMap<>();
        @Override public int getInt(String key) { return values.getOrDefault(key, 0); }
        @Override public void putInt(String key, int value) { values.put(key, value); }
        @Override public void flush() { }
    }

    static class FakeReader implements KeyReader {
        final Set<Integer> down = new HashSet<>();
        final Set<Integer> pressed = new HashSet<>();
        @Override public boolean isKeyPressed(int key) { return down.contains(key); }
        @Override public boolean isKeyJustPressed(int key) { return pressed.contains(key); }
        @Override public boolean isMouseLeftPressed() { return false; }
    }

    private final MemoryStore store = new MemoryStore();
    private final FakeReader reader = new FakeReader();

    @Test
    void startsWithTheGddKeys() {
        Keybinds keys = new Keybinds(store, reader);
        assertEquals(Input.Keys.W, keys.get(Action.MOVE_UP));
        assertEquals(Input.Keys.Q, keys.get(Action.HEAL));
        assertEquals(Input.Keys.E, keys.get(Action.INTERACT));
    }

    @Test
    void rebindingWorksAndTheOldKeyStopsWorking() {
        Keybinds keys = new Keybinds(store, reader);
        keys.set(Action.INTERACT, Input.Keys.R);
        reader.down.add(Input.Keys.E);
        assertFalse(keys.isDown(Action.INTERACT));
        reader.down.add(Input.Keys.R);
        assertTrue(keys.isDown(Action.INTERACT));
    }

    @Test
    void takenKeysSwap() {
        Keybinds keys = new Keybinds(store, reader);
        keys.set(Action.HEAL, Input.Keys.E);
        assertEquals(Input.Keys.E, keys.get(Action.HEAL));
        assertEquals(Input.Keys.Q, keys.get(Action.INTERACT), "interact gets heals old key");
    }

    @Test
    void savesAndLoads() {
        new Keybinds(store, reader).set(Action.SPRINT, Input.Keys.SPACE);
        assertEquals(Input.Keys.SPACE, new Keybinds(store, reader).get(Action.SPRINT));
    }

    @Test
    void resetGoesBackToDefaults() {
        Keybinds keys = new Keybinds(store, reader);
        keys.set(Action.PAUSE, Input.Keys.TAB);
        keys.resetDefaults();
        assertEquals(Input.Keys.P, keys.get(Action.PAUSE));
        assertEquals(Input.Keys.P, new Keybinds(store, reader).get(Action.PAUSE));
    }

    @Test
    void attackCantBeRebound() {
        Keybinds keys = new Keybinds(store, reader);
        keys.set(Action.ATTACK, Input.Keys.X);
        assertEquals(Keybinds.MOUSE_LEFT, keys.get(Action.ATTACK));
    }

    @Test
    void inputHandlerRunsTheBoundCommand() {
        Keybinds keys = new Keybinds(store, reader);
        InputHandler input = new InputHandler(keys);
        int[] paused = {0};
        input.bind(Action.PAUSE, () -> paused[0]++);
        input.update();
        reader.pressed.add(Input.Keys.P);
        input.update();
        assertEquals(1, paused[0]);
    }
}
