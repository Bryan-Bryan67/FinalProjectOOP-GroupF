package com.GroupF.frontend.waves;

// Observer Pattern
public interface WaveListener {
    void onWaveStarted(Wave wave);

    void onWaveCleared(Wave wave);

    void onExtractionOpened();

    void onExtracted();

    // the bus engine got started, now survive the warm up
    default void onBusStarted() { }
}
