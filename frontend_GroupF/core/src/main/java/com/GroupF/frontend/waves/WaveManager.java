package com.GroupF.frontend.waves;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/** Runs the rounds: spawn, wait until cleared, rest, repeat, then open extraction after the King. */
public class WaveManager {
    public enum Phase { FIGHTING, INTERMISSION, EXTRACTION, EXTRACTED }

    public static final float INTERMISSION_SECONDS = 10f;
    public static final float EXTRACTION_SECONDS = 3f;
    private static final int MAX_ALIVE = 25;
    private static final float MIN_SPAWN_DISTANCE = 350f;

    private final WaveFactory waveFactory;
    private final EnemyFactory enemyFactory;
    private final List<Vector2> spawnPoints;
    private final Rectangle extractionZone;
    private final Random random;
    private final List<WaveEnemy> enemies = new ArrayList<>();
    private final List<WaveEnemy> readOnlyEnemies = Collections.unmodifiableList(enemies);
    private final List<WaveEnemy> arriving = new ArrayList<>();
    private final List<WaveListener> listeners = new ArrayList<>();
    private final Vector2 playerCenter = new Vector2();

    private Wave wave;
    private Phase phase = Phase.INTERMISSION;
    private int spawned;
    private float spawnTimer;
    private float intermissionTimer;
    private float extractionTimer;

    public WaveManager(WaveFactory waveFactory, EnemyFactory enemyFactory, List<Vector2> spawnPoints,
                       Rectangle extractionZone, Random random) {
        this.waveFactory = waveFactory;
        this.enemyFactory = enemyFactory;
        this.spawnPoints = spawnPoints;
        this.extractionZone = extractionZone;
        this.random = random;
    }

    public void addListener(WaveListener listener) {
        listeners.add(listener);
    }

    /** Starts wave 1 at once, as the GDD asks. Register listeners first. */
    public void start() {
        startWave(1);
    }

    /** Call once per frame, after enemies have been updated and damage resolved. */
    public void update(float delta, Rectangle player) {
        player.getCenter(playerCenter);
        enemies.addAll(arriving);
        arriving.clear();
        enemies.removeIf(enemy -> !enemy.isAlive());

        switch (phase) {
            case FIGHTING: updateFighting(delta); break;
            case INTERMISSION:
                intermissionTimer -= delta;
                if (intermissionTimer <= 0f) startWave(wave.getNumber() + 1);
                break;
            case EXTRACTION: updateExtraction(delta); break;
            default: break;
        }
    }

    private void updateFighting(float delta) {
        spawnTimer -= delta;
        boolean allSpawned = spawned >= wave.getEnemies().size();
        if (!allSpawned && spawnTimer <= 0f && enemies.size() < MAX_ALIVE) {
            Vector2 point = pickSpawnPoint();
            enemies.add(enemyFactory.create(wave.getEnemies().get(spawned), point.x, point.y, wave.getDifficulty()));
            spawned++;
            spawnTimer = wave.getSpawnInterval();
        } else if (allSpawned && enemies.isEmpty()) {
            finishWave();
        }
    }

    private void updateExtraction(float delta) {
        // Leaving the zone resets the countdown.
        extractionTimer = extractionZone.contains(playerCenter) ? extractionTimer + delta : 0f;
        if (extractionTimer >= EXTRACTION_SECONDS) {
            phase = Phase.EXTRACTED;
            for (WaveListener l : listeners) l.onExtracted();
        }
    }

    private void startWave(int number) {
        wave = waveFactory.create(number);
        phase = Phase.FIGHTING;
        spawned = 0;
        spawnTimer = 0f;
        for (WaveListener l : listeners) l.onWaveStarted(wave);
    }

    private void finishWave() {
        for (WaveListener l : listeners) l.onWaveCleared(wave);
        if (wave.getNumber() >= WaveFactory.FINAL_WAVE) {
            phase = Phase.EXTRACTION;
            for (WaveListener l : listeners) l.onExtractionOpened();
        } else {
            phase = Phase.INTERMISSION;
            intermissionTimer = INTERMISSION_SECONDS;
        }
    }

    /**
     * For Guards and King. The summoned enemy must also die before the wave clears. Ignored while the
     * field is full. Safe to call from inside an enemy's update.
     */
    public void summon(EnemyType type, float x, float y) {
        if (phase != Phase.FIGHTING || enemies.size() + arriving.size() >= MAX_ALIVE) return;
        arriving.add(enemyFactory.create(type, x, y, wave.getDifficulty()));
    }

    private Vector2 pickSpawnPoint() {
        List<Vector2> far = new ArrayList<>();
        for (Vector2 point : spawnPoints) {
            if (point.dst(playerCenter) >= MIN_SPAWN_DISTANCE) far.add(point);
        }
        List<Vector2> choices = far.isEmpty() ? spawnPoints : far;
        return choices.get(random.nextInt(choices.size()));
    }

    public List<WaveEnemy> getEnemies() { return readOnlyEnemies; }
    public Wave getWave() { return wave; }
    public Phase getPhase() { return phase; }
    public int getRemaining() { return wave.getEnemies().size() - spawned + enemies.size(); }
    public float getIntermissionLeft() { return Math.max(0f, intermissionTimer); }
    public float getExtractionProgress() { return Math.min(1f, extractionTimer / EXTRACTION_SECONDS); }
}
