package com.GroupF.frontend.waves;

import java.util.List;

/** One round: which enemies arrive, how quickly, and how strong they are. */
public final class Wave {
    private final int number;
    private final String title;
    private final List<EnemyType> enemies;
    private final float spawnInterval;
    private final Difficulty difficulty;

    public Wave(int number, String title, List<EnemyType> enemies, float spawnInterval, Difficulty difficulty) {
        this.number = number;
        this.title = title;
        this.enemies = List.copyOf(enemies);
        this.spawnInterval = spawnInterval;
        this.difficulty = difficulty;
    }

    public int getNumber() { return number; }
    public String getTitle() { return title; }
    public List<EnemyType> getEnemies() { return enemies; }
    public float getSpawnInterval() { return spawnInterval; }
    public Difficulty getDifficulty() { return difficulty; }
}
