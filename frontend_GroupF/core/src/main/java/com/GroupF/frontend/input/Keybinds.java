package com.GroupF.frontend.input;

import com.GroupF.frontend.hud.SaveStore;
import com.badlogic.gdx.Input;

import java.util.EnumMap;
import java.util.Map;

// which key does what. Changes save straight away
public class Keybinds {
    public static final int MOUSE_LEFT = -1;
    private static final String PREFIX = "key_";

    private final SaveStore store;
    private final KeyReader reader;
    private final Map<Action, Integer> keys = new EnumMap<>(Action.class);

    public Keybinds(SaveStore store, KeyReader reader) {
        this.store = store;
        this.reader = reader;
        for (Action action : Action.values()) {
            int saved = store.getInt(PREFIX + action.name());
            // 0 means nothing saved yet
            keys.put(action, saved == 0 || !action.canRebind() ? action.defaultKey : saved);
        }
    }

    public int get(Action action) {
        return keys.get(action);
    }

    // if another action already uses this key, they swap
    public void set(Action action, int key) {
        if (!action.canRebind() || key == MOUSE_LEFT) return;
        int old = keys.get(action);
        for (Action other : Action.values()) {
            if (other != action && keys.get(other) == key) {
                keys.put(other, old);
                store.putInt(PREFIX + other.name(), old);
            }
        }
        keys.put(action, key);
        store.putInt(PREFIX + action.name(), key);
        store.flush();
    }

    public void resetDefaults() {
        for (Action action : Action.values()) {
            keys.put(action, action.defaultKey);
            store.putInt(PREFIX + action.name(), 0);
        }
        store.flush();
    }

    public boolean isDown(Action action) {
        int key = keys.get(action);
        return key == MOUSE_LEFT ? reader.isMouseLeftPressed() : reader.isKeyPressed(key);
    }

    public boolean justPressed(Action action) {
        int key = keys.get(action);
        return key != MOUSE_LEFT && reader.isKeyJustPressed(key);
    }

    public String keyName(Action action) {
        int key = keys.get(action);
        if (key == MOUSE_LEFT) return "Click";
        String name = Input.Keys.toString(key);
        if (name == null) return "?";
        return name.replace("L-", "").replace("R-", "");
    }
}
