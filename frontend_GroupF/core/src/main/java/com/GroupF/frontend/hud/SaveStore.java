package com.GroupF.frontend.hud;

// where stuff gets saved (best scores, keybinds). Right now its the PC, could be the backend later
public interface SaveStore {
    int getInt(String key);

    void putInt(String key, int value);

    void flush();
}
