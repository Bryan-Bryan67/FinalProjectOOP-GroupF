package com.GroupF.frontend.states;

import com.GroupF.frontend.Assets;
import com.GroupF.frontend.demo.DemoEnemyFactory;
import com.GroupF.frontend.demo.DemoPlayer;
import com.GroupF.frontend.hud.GameHud;
import com.GroupF.frontend.hud.MaterialsCounter;
import com.GroupF.frontend.hud.PointsCounter;
import com.GroupF.frontend.map.GameMap;
import com.GroupF.frontend.systems.AssetManager;
import com.GroupF.frontend.waves.EnemyType;
import com.GroupF.frontend.waves.Wave;
import com.GroupF.frontend.waves.WaveEnemy;
import com.GroupF.frontend.waves.WaveFactory;
import com.GroupF.frontend.waves.WaveListener;
import com.GroupF.frontend.waves.WaveManager;
import com.GroupF.frontend.world.Drawable;
import com.GroupF.frontend.world.GameClock;
import com.GroupF.frontend.world.Lighting;
import com.GroupF.frontend.world.PlayerActor;
import com.GroupF.frontend.world.World;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

// the actual game
public class PlayState extends GameState implements World, WaveListener {
    private static final int WAVE_BONUS = 250;

    private final OrthographicCamera camera = new OrthographicCamera();
    private final Viewport view = new ExtendViewport(640, 480, camera);
    private final Vector2 aim = new Vector2();
    private final Vector2 center = new Vector2();
    private final Rectangle visible = new Rectangle();
    private final List<Drawable> drawables = new ArrayList<>();
    private final Vector2 toExit = new Vector2();
    private final Lighting lighting;
    private final GameClock clock = new GameClock();

    private final GameMap map;
    private final WaveManager waves;
    private final PointsCounter points = new PointsCounter();
    private final MaterialsCounter materials = new MaterialsCounter();
    private final GameHud hud;
    private final PlayerActor player;

    public PlayState(GameStateManager states, Assets assets) {
        super(states, assets);
        Random random = new Random();
        map = new GameMap("maps/margonda.tmx", assets);
        // TODO swap the demo classes with the real player and enemies
        waves = new WaveManager(new WaveFactory(random), new DemoEnemyFactory(assets), map.getZombieSpawns(),
            map.getExtractionZone(), random);
        player = new DemoPlayer(assets, map.getPlayerSpawn(), waves::getEnemies, points, materials, random);
        hud = new GameHud(assets);
        lighting = new Lighting(assets);
        updateLight(0f);

        points.addListener(hud);
        materials.addListener(hud);
        waves.addListener(hud);
        waves.addListener(this);
        waves.start();
    }

    @Override
    public void update(float delta) {
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE) || Gdx.input.isKeyJustPressed(Input.Keys.P)) {
            states.push(new PauseState(states, assets));
            return;
        }
        view.unproject(aim.set(Gdx.input.getX(), Gdx.input.getY()));
        player.update(delta, map, aim);
        map.updatePlayerPosition(player.getHitbox());
        for (WaveEnemy enemy : waves.getEnemies()) {
            if (enemy.isAlive()) enemy.update(delta, this);
        }
        hud.update(delta);
        clock.update(delta);
        updateLight(delta);
        map.updateProps(delta, player.getHitbox());
        if (!player.isAlive()) {
            AssetManager.getInstance().stopMusic();
            AssetManager.getInstance().playSound("player_death");
            states.push(new GameOverState(states, assets, points.getPoints(), waves.getWave().getNumber()));
            return;
        }
        waves.update(delta, player.getHitbox());
        if (atBench() && Gdx.input.isKeyJustPressed(Input.Keys.F)) openCrafting();
        followPlayer();
    }

    private boolean atBench() {
        return player.getHitbox().overlaps(map.getCraftingBench());
    }

    // TODO crafting menu goes here (Alia)
    private void openCrafting() {
        hud.showBanner("Crafting not done yet");
    }

    private void followPlayer() {
        player.getHitbox().getCenter(center);
        float halfW = camera.viewportWidth / 2f;
        float halfH = camera.viewportHeight / 2f;
        // js center the map if the window is wider than it
        camera.position.x = map.getWidth() <= halfW * 2f ? map.getWidth() / 2f
            : MathUtils.clamp(center.x, halfW, map.getWidth() - halfW);
        camera.position.y = map.getHeight() <= halfH * 2f ? map.getHeight() / 2f
            : MathUtils.clamp(center.y, halfH, map.getHeight() - halfH);
        camera.update();
    }

    private void updateLight(float delta) {
        lighting.update(delta, clock, map.isIndoors(player.getHitbox()));
    }

    // null if the arrow isnt needed
    private Vector2 directionToExit(Rectangle exit) {
        if (exit == null || exit.contains(center)) return null;
        return exit.getCenter(toExit).sub(center).nor();
    }

    private void drawExit(Rectangle exit) {
        float pulse = 0.55f + 0.45f * MathUtils.sin(lighting.getTime() * 4f);
        TextureRegion mark = assets.world.findRegion("exit_mark");
        assets.batch.setColor(1f, 1f, 1f, pulse);
        for (float x = exit.x; x < exit.x + exit.width; x += 32f) {
            for (float y = exit.y; y < exit.y + exit.height; y += 32f) assets.batch.draw(mark, x, y, 32f, 32f);
        }
        assets.batch.setColor(Color.WHITE);
    }

    @Override
    public void render() {
        player.getHitbox().getCenter(center);
        boolean exitOpen = waves.getPhase() == WaveManager.Phase.EXTRACTION || waves.getPhase() == WaveManager.Phase.EXTRACTED;
        Rectangle exit = exitOpen ? map.getExtractionZone() : null;
        // lights go first bc the buffer changes the viewport
        lighting.drawLights(camera, map.getLights(), center, aim, exit);
        view.apply();
        map.renderGround(camera);

        visible.set(camera.position.x - camera.viewportWidth / 2f, camera.position.y - camera.viewportHeight / 2f,
            camera.viewportWidth, camera.viewportHeight);
        drawables.clear();
        map.addVisibleProps(visible, drawables);
        drawables.addAll(waves.getEnemies());
        drawables.add(player);
        // things higher up the map are drawn first
        drawables.sort(Comparator.comparingDouble(Drawable::getDepth).reversed());

        assets.batch.setProjectionMatrix(camera.combined);
        assets.batch.begin();
        if (exit != null) drawExit(exit);
        map.drawShadows(assets.batch, visible);
        for (Drawable drawable : drawables) drawable.draw(assets.batch);
        assets.batch.end();
        lighting.apply(camera);

        applyUi();
        hud.render(ui.getWorldWidth(), ui.getWorldHeight(), waves, clock, directionToExit(exit), atBench() ? "F Craft" : "");
    }

    @Override
    public void onWaveStarted(Wave wave) {
        AssetManager audio = AssetManager.getInstance();
        audio.playSound("wave_countdown");
        int n = wave.getNumber();
        if (n >= 5) {
            audio.playMusic("final_wave_music", true);
        } else if (n >= 3) {
            audio.playMusic("mid_late_music", true);
        } else {
            audio.playMusic("early_music", true);
        }
    }
    @Override public void onWaveCleared(Wave wave) { points.add(WAVE_BONUS * wave.getNumber()); }
    @Override public void onExtractionOpened() { }
    @Override public void onExtracted() { states.push(new WinState(states, assets, points.getPoints())); }

    @Override public PlayerActor getPlayer() { return player; }
    @Override public GameMap getMap() { return map; }
    @Override public void summon(EnemyType type, float x, float y) { waves.summon(type, x, y); }

    @Override
    public void resize(int width, int height) {
        super.resize(width, height);
        view.update(width, height);
        lighting.resize(view.getWorldWidth(), view.getWorldHeight());
        followPlayer();
    }

    @Override
    public void dispose() {
        map.dispose();
        lighting.dispose();
    }
}
