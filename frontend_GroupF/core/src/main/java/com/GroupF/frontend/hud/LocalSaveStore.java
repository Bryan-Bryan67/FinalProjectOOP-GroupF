package com.GroupF.frontend.hud;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;

// saves on this PC using libGDX Preferences
public class LocalSaveStore implements SaveStore {
    private final Preferences preferences;

    public LocalSaveStore(String name) {
        preferences = Gdx.app.getPreferences(name);
    }

    @Override public int getInt(String key) { return preferences.getInteger(key, 0); }
    @Override public void putInt(String key, int value) { preferences.putInteger(key, value); }
    @Override public void flush() { preferences.flush(); }
}
