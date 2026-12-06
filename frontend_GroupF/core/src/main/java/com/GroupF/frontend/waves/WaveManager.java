package com.GroupF.frontend.waves;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

// handles the waves, the breaks and the bus escape at the end
public class WaveManager {
    // EXTRACTION = go start the bus, STARTING_BUS = engine warming up, survive it
    public enum Phase { FIGHTING, INTERMISSION, EXTRACTION, STARTING_BUS, EXTRACTED }

    public static final float INTERMISSION_SECONDS = 10f;
    public static final float START_HOLD_SECONDS = 2f;
    public static final float WARMUP_SECONDS = 20f;
    private static final int MAX_ALIVE = 25;
    static final float MIN_SPAWN_DISTANCE = 350f;
    // the map is big, spawning too far means waiting ages for them to walk over
    static final float MAX_SPAWN_DISTANCE = 1100f;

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
    private float holdTimer;
    private float busTimer;
    private boolean interactHeld;
    private Wave escape;
    private int escapeIndex;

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

    // set every frame before update, true while the interact key is held
    public void setInteractHeld(boolean held) {
        interactHeld = held;
    }

    // wave 1 starts right away so add listeners first
    public void start() {
        startWave(1);
    }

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
            case STARTING_BUS: updateBus(delta); break;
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

    // hold interact at the bus door to start it, letting go resets it
    private void updateExtraction(float delta) {
        holdTimer = atDoor() && interactHeld ? holdTimer + delta : 0f;
        if (holdTimer >= START_HOLD_SECONDS) {
            phase = Phase.STARTING_BUS;
            busTimer = WARMUP_SECONDS;
            escape = waveFactory.createEscape();
            spawnTimer = 0f;
            for (WaveListener l : listeners) l.onBusStarted();
        }
    }

    // zombies keep coming until the engine is ready, then u have to be at the door
    private void updateBus(float delta) {
        busTimer = Math.max(0f, busTimer - delta);
        spawnTimer -= delta;
        if (spawnTimer <= 0f && enemies.size() < MAX_ALIVE) {
            Vector2 point = pickSpawnPoint();
            EnemyType type = escape.getEnemies().get(escapeIndex++ % escape.getEnemies().size());
            enemies.add(enemyFactory.create(type, point.x, point.y, escape.getDifficulty()));
            spawnTimer = escape.getSpawnInterval();
        }
        if (busTimer <= 0f && atDoor()) {
            phase = Phase.EXTRACTED;
            for (WaveListener l : listeners) l.onExtracted();
        }
    }

    private boolean atDoor() {
        return extractionZone.contains(playerCenter);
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

    // for Guards and King, summoned enemies also have to die to clear the wave
    // gets added next frame, changing the list mid loop would crash
    public void summon(EnemyType type, float x, float y) {
        if (phase != Phase.FIGHTING || enemies.size() + arriving.size() >= MAX_ALIVE) return;
        arriving.add(enemyFactory.create(type, x, y, wave.getDifficulty()));
    }

    private Vector2 pickSpawnPoint() {
        List<Vector2> inRange = new ArrayList<>();
        Vector2 closest = null;
        for (Vector2 point : spawnPoints) {
            float distance = point.dst(playerCenter);
            if (distance < MIN_SPAWN_DISTANCE) continue;
            if (distance <= MAX_SPAWN_DISTANCE) inRange.add(point);
            if (closest == null || distance < closest.dst(playerCenter)) closest = point;
        }
        if (!inRange.isEmpty()) return inRange.get(random.nextInt(inRange.size()));
        // nothing in range, use the nearest one thats not too close
        if (closest != null) return closest;
        return spawnPoints.get(random.nextInt(spawnPoints.size()));
    }

    public List<WaveEnemy> getEnemies() { return readOnlyEnemies; }
    public Wave getWave() { return wave; }
    public Phase getPhase() { return phase; }
    public int getRemaining() { return wave.getEnemies().size() - spawned + enemies.size(); }
    public float getIntermissionLeft() { return Math.max(0f, intermissionTimer); }
    // how full the bar is: holding to start, then the engine warming up
    public float getExtractionProgress() {
        if (phase == Phase.EXTRACTION) return Math.min(1f, holdTimer / START_HOLD_SECONDS);
        if (phase == Phase.STARTING_BUS) return 1f - busTimer / WARMUP_SECONDS;
        return phase == Phase.EXTRACTED ? 1f : 0f;
    }

    public float getBusTimeLeft() { return busTimer; }
    public boolean isBusReady() { return phase == Phase.STARTING_BUS && busTimer <= 0f; }
    public Rectangle getBusDoor() { return extractionZone; }
}
