package com.GroupF.frontend.waves;

/** Observer Pattern: hooks for points, HUD banners, music and so on. */
public interface WaveListener {
    void onWaveStarted(Wave wave);

    void onWaveCleared(Wave wave);

    void onExtractionOpened();

    void onExtracted();
}
