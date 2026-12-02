package com.GroupF.frontend.waves;

// Guards and King implement this so the HUD can show their health bar (Bryan)
public interface Boss {
    String getBossName();

    // 1 = full health, 0 = dead
    float getHealthFraction();
}
