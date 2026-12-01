package com.GroupF.frontend.waves;

// Factory Pattern, x and y are the center of the enemy
public interface EnemyFactory {
    WaveEnemy create(EnemyType type, float centerX, float centerY, Difficulty difficulty);
}
