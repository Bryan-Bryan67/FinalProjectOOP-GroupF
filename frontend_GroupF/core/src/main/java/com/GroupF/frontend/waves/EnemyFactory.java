package com.GroupF.frontend.waves;

/** Factory Pattern: the only place concrete enemy classes are created. Centre coordinates. */
public interface EnemyFactory {
    WaveEnemy create(EnemyType type, float centerX, float centerY, Difficulty difficulty);
}
