package com.GroupF.frontend.states;

import com.GroupF.frontend.Assets;
import com.GroupF.frontend.demo.DemoEnemyFactory;
import com.GroupF.frontend.demo.DemoPlayer;
import com.GroupF.frontend.hud.GameHud;
import com.GroupF.frontend.hud.MaterialsCounter;
import com.GroupF.frontend.hud.PointsCounter;
import com.GroupF.frontend.map.GameMap;
import com.GroupF.frontend.waves.EnemyType;
import com.GroupF.frontend.waves.Wave;
import com.GroupF.frontend.waves.WaveEnemy;
import com.GroupF.frontend.waves.WaveFactory;
import com.GroupF.frontend.waves.WaveListener;
import com.GroupF.frontend.waves.WaveManager;
import com.GroupF.frontend.world.PlayerActor;
import com.GroupF.frontend.world.World;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

import java.util.Random;

/** The running game: map, player, enemies, waves and HUD. */
public class PlayState extends GameState implements World, WaveListener {
    private static final int WAVE_BONUS = 250;

    private final OrthographicCamera camera = new OrthographicCamera();
    private final Viewport view = new ExtendViewport(640, 480, camera);
    private final Vector2 aim = new Vector2();
    private final Vector2 center = new Vector2();

    private final GameMap map;
    private final WaveManager waves;
    private final PointsCounter points = new PointsCounter();
    private final MaterialsCounter materials = new MaterialsCounter();
    private final GameHud hud;
    private final PlayerActor player;

    public PlayState(GameStateManager states, Assets assets) {
        super(states, assets);
        Random random = new Random();
        map = new GameMap("maps/margonda.tmx", assets.batch);
        // Swap these two demo classes for Bryan's factory and Rifano's player.
        waves = new WaveManager(new WaveFactory(random), new DemoEnemyFactory(), map.getZombieSpawns(),
            map.getExtractionZone(), random);
        player = new DemoPlayer(map.getPlayerSpawn(), waves::getEnemies, points, materials, random);
        hud = new GameHud(assets);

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
        if (!player.isAlive()) {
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

    /** Hook for Alia: push the crafting menu as an overlay state here. */
    private void openCrafting() {
        hud.showBanner("Crafting menu not added yet");
    }

    private void followPlayer() {
        player.getHitbox().getCenter(center);
        float halfW = camera.viewportWidth / 2f;
        float halfH = camera.viewportHeight / 2f;
        // On very wide windows the map can be smaller than the view; centre it instead of clamping.
        camera.position.x = map.getWidth() <= halfW * 2f ? map.getWidth() / 2f
            : MathUtils.clamp(center.x, halfW, map.getWidth() - halfW);
        camera.position.y = map.getHeight() <= halfH * 2f ? map.getHeight() / 2f
            : MathUtils.clamp(center.y, halfH, map.getHeight() - halfH);
        camera.update();
    }

    @Override
    public void render() {
        view.apply();
        map.render(camera);

        assets.batch.setProjectionMatrix(camera.combined);
        assets.batch.begin();
        assets.font.getData().setScale(0.9f);
        assets.font.setColor(1f, 1f, 1f, 0.75f);
        for (GameMap.Label label : map.getLabels()) {
            assets.font.draw(assets.batch, label.text, label.x, label.y, 0f, Align.center, false);
        }
        assets.batch.end();

        Gdx.gl.glEnable(GL20.GL_BLEND);
        assets.shapes.setProjectionMatrix(camera.combined);
        assets.shapes.begin(ShapeRenderer.ShapeType.Filled);
        if (waves.getPhase() == WaveManager.Phase.EXTRACTION) {
            Rectangle zone = map.getExtractionZone();
            assets.shapes.setColor(new Color(0.2f, 0.9f, 0.4f, 0.35f));
            assets.shapes.rect(zone.x, zone.y, zone.width, zone.height);
        }
        for (WaveEnemy enemy : waves.getEnemies()) enemy.render(assets.shapes);
        player.render(assets.shapes);
        assets.shapes.end();

        applyUi();
        Gdx.gl.glEnable(GL20.GL_BLEND);
        hud.render(ui.getWorldWidth(), ui.getWorldHeight(), waves, atBench() ? "F: Craft" : "");
    }

    @Override public void onWaveStarted(Wave wave) { }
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
        followPlayer();
    }

    @Override
    public void dispose() {
        map.dispose();
    }
}
