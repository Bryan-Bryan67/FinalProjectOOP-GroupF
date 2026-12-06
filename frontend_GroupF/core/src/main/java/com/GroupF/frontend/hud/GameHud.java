package com.GroupF.frontend.hud;

import com.GroupF.frontend.Assets;
import com.GroupF.frontend.systems.AssetManager;
import com.GroupF.frontend.waves.Boss;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.GroupF.frontend.waves.Wave;
import com.GroupF.frontend.waves.WaveEnemy;
import com.GroupF.frontend.waves.WaveListener;
import com.GroupF.frontend.waves.WaveManager;
import com.GroupF.frontend.world.GameClock;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Align;

import java.util.EnumMap;
import java.util.Map;

// points and materials, top left is empty for the bars (Alia)
public class GameHud implements PointsListener, MaterialsListener, WaveListener {
    private static final float BANNER_TIME = 2.8f;
    private static final float ICON = 32f;
    private static final Color BONE = new Color(0.87f, 0.83f, 0.72f, 1f);
    private static final Color GOLD = new Color(0.94f, 0.76f, 0.32f, 1f);

    private final Assets assets;
    private final Map<MaterialType, Integer> materials = new EnumMap<>(MaterialType.class);
    private int points;
    private float shownPoints;
    private float shownBoss = 1f;
    private String banner = "";
    private float bannerTimer;
    private String promptKey;
    private String promptText;
    private String progressLabel;
    private float progressValue;
    private String toast = "";
    private float toastTimer;

    public GameHud(Assets assets) {
        this.assets = assets;
    }

    @Override public void onPointsChanged(int points) { this.points = points; }
    @Override public void onMaterialChanged(MaterialType type, int count) { materials.put(type, count); }
    @Override public void onWaveStarted(Wave wave) { showBanner(wave.getTitle()); }
    @Override public void onWaveCleared(Wave wave) { showBanner("Wave " + wave.getNumber() + " done"); }
    @Override public void onExtractionOpened() { showBanner("Get to the bus up north"); }
    @Override public void onBusStarted() { showBanner("Engine is starting, hold on"); }
    @Override public void onExtracted() { }

    public void showBanner(String text) {
        banner = text;
        bannerTimer = BANNER_TIME;
    }

    // small message above the prompt, like when a barricade falls
    public void showToast(String text) {
        toast = text;
        toastTimer = 2.5f;
    }

    // key and what it does, eg "E", "Rebuild". null key = no prompt
    public void setPrompt(String key, String text) {
        promptKey = key;
        promptText = text;
    }

    // bar at the bottom, null label = no bar
    public void setProgress(String label, float value) {
        progressLabel = label;
        progressValue = value;
    }

    public void update(float delta) {
        bannerTimer = Math.max(0f, bannerTimer - delta);
        toastTimer = Math.max(0f, toastTimer - delta);
        // points count up instead of jumping
        shownPoints = points - shownPoints < 1f ? points : MathUtils.lerp(shownPoints, points, Math.min(1f, delta * 8f));
    }

    // set the ui camera before calling this
    public void render(float width, float height, WaveManager waves, GameClock clock, Vector2 toExit) {
        assets.batch.begin();
        assets.batch.setColor(1f, 1f, 1f, 0.6f);
        assets.batch.draw(assets.vignette, 0f, 0f, width, height);
        assets.batch.setColor(Color.WHITE);
        drawPoints(width, height);
        drawMaterials(width, height);
        drawWave(width, height, waves);
        drawClock(width, height, clock);
        drawBoss(width, height, waves);
        drawBanner(width, height);
        if (progressLabel != null) drawProgress(width);
        if (toExit != null) drawExitArrow(width, height, toExit);
        if (promptKey != null) drawPrompt(width);
        if (toastTimer > 0f) drawToast(width);
        assets.batch.setColor(Color.WHITE);
        assets.batch.end();
    }

    private void drawPoints(float width, float height) {
        assets.panel.draw(assets.batch, width - 162f, height - 54f, 150f, 44f);
        icon("icon_star", width - 154f, height - 48f);
        assets.text(String.valueOf(Math.round(shownPoints)), width - 24f, height - 24f, 2f, GOLD, Align.right);
    }

    private void drawMaterials(float width, float height) {
        float y = height - 102f;
        assets.panel.draw(assets.batch, width - 102f, height - 206f, 90f, 144f);
        for (MaterialType type : MaterialType.values()) {
            TextureRegion art = AssetManager.getInstance().getRegion(type.sprite);
            if (art != null) assets.batch.draw(art, width - 94f, y, ICON, ICON);
            else icon(type.icon, width - 94f, y);
            int count = materials.getOrDefault(type, 0);
            assets.text(String.valueOf(count), width - 24f, y + 23f, 2f, count > 0 ? BONE : Color.GRAY, Align.right);
            y -= 33f;
        }
    }

    private void drawWave(float width, float height, WaveManager waves) {
        float left = width / 2f - 130f;
        assets.panel.draw(assets.batch, left, height - 54f, 260f, 44f);
        String icon;
        String text;
        switch (waves.getPhase()) {
            case FIGHTING:
                icon = "icon_skull";
                text = "Wave " + waves.getWave().getNumber() + "   " + waves.getRemaining() + " left";
                break;
            case INTERMISSION:
                icon = "icon_clock";
                text = "Next in " + (int) Math.ceil(waves.getIntermissionLeft());
                break;
            case STARTING_BUS:
                icon = "icon_clock";
                text = "Hold out";
                break;
            default:
                icon = "icon_arrow";
                text = "Get to the bus";
                break;
        }
        icon(icon, left + 10f, height - 48f);
        assets.text(text, left + 148f, height - 24f, 2f, BONE, Align.center);
    }

    private void drawClock(float width, float height, GameClock clock) {
        assets.panel.draw(assets.batch, width / 2f - 74f, height - 90f, 148f, 34f);
        assets.text("Day " + clock.getDay() + "  " + clock.getText(), width / 2f, height - 65f, 2f, BONE, Align.center);
    }

    private void drawBoss(float width, float height, WaveManager waves) {
        Boss boss = null;
        for (WaveEnemy enemy : waves.getEnemies()) {
            if (enemy instanceof Boss && enemy.isAlive()) {
                boss = (Boss) enemy;
                break;
            }
        }
        if (boss == null) {
            shownBoss = 1f;
            return;
        }
        // drains smoothly instead of jumping
        shownBoss = MathUtils.lerp(shownBoss, boss.getHealthFraction(), 0.15f);
        float left = width / 2f - 170f;
        float y = height - 146f;
        assets.panel.draw(assets.batch, left, y, 340f, 50f);
        assets.text(boss.getBossName(), width / 2f, y + 40f, 2f, BONE, Align.center);
        assets.bar.draw(assets.batch, left + 12f, y + 8f, 316f, 14f);
        assets.batch.draw(assets.ui.findRegion("boss_fill"), left + 15f, y + 11f, 310f * shownBoss, 8f);
    }

    private void drawBanner(float width, float height) {
        if (bannerTimer <= 0f) return;
        float fade = Math.min(1f, Math.min(bannerTimer, BANNER_TIME - bannerTimer) * 3f);
        float y = height * 0.68f;
        assets.batch.setColor(1f, 1f, 1f, fade);
        assets.batch.draw(assets.ui.findRegion("banner"), width / 2f - 300f, y, 600f, 68f);
        assets.batch.setColor(Color.WHITE);
        assets.text(banner, width / 2f, y + 45f, 3f, new Color(BONE.r, BONE.g, BONE.b, fade), Align.center);
    }

    private void drawProgress(float width) {
        float left = width / 2f - 110f;
        assets.bar.draw(assets.batch, left, 64f, 220f, 22f);
        assets.batch.draw(assets.ui.findRegion("bar_fill"), left + 4f, 68f, 212f * MathUtils.clamp(progressValue, 0f, 1f), 14f);
        assets.text(progressLabel, width / 2f, 108f, 2f, BONE, Align.center);
    }

    private void drawToast(float width) {
        float alpha = Math.min(1f, toastTimer * 2f);
        float w = toast.length() * 12f + 28f;
        assets.batch.setColor(1f, 1f, 1f, alpha);
        assets.panel.draw(assets.batch, (width - w) / 2f, 128f, w, 36f);
        assets.batch.setColor(Color.WHITE);
        assets.text(toast, width / 2f, 153f, 2f, new Color(0.95f, 0.55f, 0.45f, alpha), Align.center);
    }

    private void drawExitArrow(float width, float height, Vector2 direction) {
        float distance = Math.min(width, height) * 0.2f;
        assets.batch.draw(assets.ui.findRegion("icon_arrow"), width / 2f + direction.x * distance - 24f,
            height / 2f + direction.y * distance - 24f, 24f, 24f, 48f, 48f, 1f, 1f, direction.angleDeg() - 90f);
    }

    // key cap grows with the key name so "Shift" fits too
    private void drawPrompt(float width) {
        float keyWidth = Math.max(36f, promptKey.length() * 12f + 16f);
        float total = keyWidth + promptText.length() * 12f + 34f;
        float left = (width - total) / 2f;
        assets.panel.draw(assets.batch, left, 14f, total, 42f);
        assets.key.draw(assets.batch, left + 8f, 19f, keyWidth, 32f);
        assets.text(assets.flatFont, promptKey, left + 8f + keyWidth / 2f, 45f, 2f, new Color(0.2f, 0.18f, 0.18f, 1f), Align.center);
        assets.text(promptText, left + keyWidth + 18f, 44f, 2f, BONE, Align.left);
    }

    private void icon(String name, float x, float y) {
        assets.batch.draw(assets.ui.findRegion(name), x, y, ICON, ICON);
    }
}
