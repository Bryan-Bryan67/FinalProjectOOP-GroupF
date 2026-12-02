package com.GroupF.frontend.hud;

// where best scores get saved. Right now its the PC, could be the backend later
public interface ScoreStore {
    int getInt(String key);

    void putInt(String key, int value);

    void flush();
}
