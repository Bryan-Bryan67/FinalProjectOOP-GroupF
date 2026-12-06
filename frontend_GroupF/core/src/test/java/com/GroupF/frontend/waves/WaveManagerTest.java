package com.GroupF.frontend.waves;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WaveManagerTest {
    private static final float STEP = 0.1f;

    // one slasher per wave so the tests stay quick
    private static class TinyWaves extends WaveFactory {
        TinyWaves() {
            super(new Random(1));
        }

        @Override
        public Wave create(int number) {
            return new Wave(number, "Wave " + number, List.of(EnemyType.SLASHER), 0.5f, Difficulty.forWave(number));
        }
    }

    private final List<FakeEnemy> made = new ArrayList<>();
    private final List<String> events = new ArrayList<>();
    private final Rectangle exit = new Rectangle(0f, 2000f, 100f, 100f);
    private final Rectangle player = new Rectangle(0f, 0f, 24f, 24f);
    private List<Vector2> spawns;
    private WaveManager waves;

    @BeforeEach
    void setUp() {
        spawns = new ArrayList<>(List.of(new Vector2(500f, 0f)));
        waves = new WaveManager(new TinyWaves(), (type, x, y, d) -> add(new FakeEnemy(type, x, y)), spawns, exit,
            new Random(1));
        waves.addListener(new WaveListener() {
            @Override public void onWaveStarted(Wave wave) { events.add("start " + wave.getNumber()); }
            @Override public void onWaveCleared(Wave wave) { events.add("clear " + wave.getNumber()); }
            @Override public void onExtractionOpened() { events.add("exit open"); }
            @Override public void onExtracted() { events.add("extracted"); }
            @Override public void onBusStarted() { events.add("bus started"); }
        });
    }

    private FakeEnemy add(FakeEnemy enemy) {
        made.add(enemy);
        return enemy;
    }

    private void run(float seconds) {
        for (float t = 0f; t < seconds; t += STEP) waves.update(STEP, player);
    }

    private void killAll() {
        for (FakeEnemy enemy : made) enemy.alive = false;
    }

    @Test
    void firstWaveStartsRightAway() {
        waves.start();
        assertEquals(List.of("start 1"), events);
        assertEquals(WaveManager.Phase.FIGHTING, waves.getPhase());
    }

    @Test
    void nextWaveWaitsForKillsAndTheBreak() {
        waves.start();
        run(2f);
        assertEquals(1, made.size());
        assertEquals(WaveManager.Phase.FIGHTING, waves.getPhase(), "should not clear while the zombie is alive");

        killAll();
        run(STEP * 2);
        assertEquals(WaveManager.Phase.INTERMISSION, waves.getPhase());
        run(WaveManager.INTERMISSION_SECONDS - 1f);
        assertEquals(1, waves.getWave().getNumber(), "break is not over yet");
        run(1.5f);
        assertEquals(2, waves.getWave().getNumber());
    }

    @Test
    void summonedEnemiesHaveToDieToo() {
        waves.start();
        run(1f);
        waves.summon(EnemyType.SLASHER, 10f, 10f);
        made.get(0).alive = false;
        run(1f);
        assertEquals(WaveManager.Phase.FIGHTING, waves.getPhase(), "summoned zombie is still alive");
        killAll();
        run(STEP * 2);
        assertEquals(WaveManager.Phase.INTERMISSION, waves.getPhase());
    }

    private void reachTheBus() {
        waves.start();
        for (int i = 0; i < WaveFactory.FINAL_WAVE; i++) {
            run(1f);
            killAll();
            run(WaveManager.INTERMISSION_SECONDS + 1f);
        }
        assertEquals(WaveManager.Phase.EXTRACTION, waves.getPhase());
        assertTrue(events.contains("exit open"));
    }

    private void standAtDoor() {
        player.setPosition(30f, 2030f);
    }

    @Test
    void standingAtTheBusDoesNothingWithoutTheKey() {
        reachTheBus();
        standAtDoor();
        run(10f);
        assertEquals(WaveManager.Phase.EXTRACTION, waves.getPhase());
    }

    @Test
    void holdingTheKeyStartsTheBusLettingGoResets() {
        reachTheBus();
        standAtDoor();
        waves.setInteractHeld(true);
        run(1f);
        waves.setInteractHeld(false);
        run(STEP);
        assertEquals(0f, waves.getExtractionProgress(), "letting go resets the hold");
        waves.setInteractHeld(true);
        run(WaveManager.START_HOLD_SECONDS + 0.2f);
        assertEquals(WaveManager.Phase.STARTING_BUS, waves.getPhase());
        assertTrue(events.contains("bus started"));
    }

    @Test
    void busNeedsTheWholeWarmUpAndZombiesKeepComing() {
        reachTheBus();
        standAtDoor();
        waves.setInteractHeld(true);
        run(WaveManager.START_HOLD_SECONDS + 0.2f);
        int before = made.size();
        run(WaveManager.WARMUP_SECONDS - 2f);
        assertEquals(WaveManager.Phase.STARTING_BUS, waves.getPhase(), "engine not ready yet");
        assertTrue(made.size() > before + 5, "zombies should keep spawning during the warm up");
        run(3f);
        assertEquals(WaveManager.Phase.EXTRACTED, waves.getPhase());
        assertEquals("extracted", events.get(events.size() - 1));
    }

    @Test
    void busWaitsIfUrNotAtTheDoorWhenItsReady() {
        reachTheBus();
        standAtDoor();
        waves.setInteractHeld(true);
        run(WaveManager.START_HOLD_SECONDS + 0.2f);
        player.setPosition(0f, 0f);
        run(WaveManager.WARMUP_SECONDS + 1f);
        assertTrue(waves.isBusReady());
        assertEquals(WaveManager.Phase.STARTING_BUS, waves.getPhase());
        standAtDoor();
        run(STEP * 2);
        assertEquals(WaveManager.Phase.EXTRACTED, waves.getPhase());
    }

    @Test
    void spawnsAreNotTooCloseOrTooFar() {
        spawns.clear();
        spawns.add(new Vector2(100f, 0f));
        spawns.add(new Vector2(600f, 0f));
        spawns.add(new Vector2(5000f, 0f));
        waves.start();
        run(1f);
        made.get(0).getHitbox().getCenter(new Vector2());
        assertEquals(600f, made.get(0).getHitbox().getCenter(new Vector2()).x, 0.01f);
    }

    @Test
    void usesTheNearestOneWhenNothingIsInRange() {
        spawns.clear();
        spawns.add(new Vector2(9000f, 0f));
        spawns.add(new Vector2(3000f, 0f));
        waves.start();
        run(1f);
        assertEquals(3000f, made.get(0).getHitbox().getCenter(new Vector2()).x, 0.01f);
    }
}
