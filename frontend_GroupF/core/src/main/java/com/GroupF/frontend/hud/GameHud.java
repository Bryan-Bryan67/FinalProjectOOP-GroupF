package com.GroupF.frontend.hud;

import com.GroupF.frontend.Assets;
import com.GroupF.frontend.waves.Wave;
import com.GroupF.frontend.waves.WaveListener;
import com.GroupF.frontend.waves.WaveManager;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.Align;

import java.util.EnumMap;
import java.util.Map;

/** Points and Materials counters plus wave information. The top-left is left free for Alia's bars. */
public class GameHud implements PointsListener, MaterialsListener, WaveListener {
    private static final float MARGIN = 14f;
    private static final float ROW = 20f;

    private final Assets assets;
    private final Map<MaterialType, Integer> materials = new EnumMap<>(MaterialType.class);
    private int points;
    private String banner = "";
    private float bannerTimer;

    public GameHud(Assets assets) {
        this.assets = assets;
    }

    @Override public void onPointsChanged(int points) { this.points = points; }
    @Override public void onMaterialChanged(MaterialType type, int count) { materials.put(type, count); }
    @Override public void onWaveStarted(Wave wave) { showBanner(wave.getTitle()); }
    @Override public void onWaveCleared(Wave wave) { showBanner("WAVE " + wave.getNumber() + " CLEARED"); }
    @Override public void onExtractionOpened() { showBanner("EXTRACTION OPEN - GO NORTH"); }
    @Override public void onExtracted() { }

    public void showBanner(String text) {
        banner = text;
        bannerTimer = 2.5f;
    }

    public void update(float delta) {
        bannerTimer = Math.max(0f, bannerTimer - delta);
    }

    /** Expects the batch and shape projections to be set to the UI camera. */
    public void render(float width, float height, WaveManager waves, String prompt) {
        float right = width - MARGIN;
        float panelLeft = right - 125f;

        assets.shapes.begin(ShapeRenderer.ShapeType.Filled);
        assets.shapes.setColor(0f, 0f, 0f, 0.55f);
        assets.shapes.rect(panelLeft - 8f, height - 128f, right - panelLeft + 16f, 120f);
        float y = height - 60f;
        for (MaterialType type : MaterialType.values()) {
            assets.shapes.setColor(type.color);
            assets.shapes.rect(panelLeft, y, 11f, 11f);
            y -= ROW;
        }
        if (waves.getPhase() == WaveManager.Phase.EXTRACTION) {
            assets.shapes.setColor(0f, 0f, 0f, 0.6f);
            assets.shapes.rect(width / 2f - 100f, 60f, 200f, 12f);
            assets.shapes.setColor(Color.GOLD);
            assets.shapes.rect(width / 2f - 100f, 60f, 200f * waves.getExtractionProgress(), 12f);
        }
        assets.shapes.end();

        assets.batch.begin();
        text("POINTS", panelLeft, height - 20f, 1f, Color.GOLD, Align.left);
        text(String.valueOf(points), right, height - 20f, 1f, Color.WHITE, Align.right);
        y = height - 48f;
        for (MaterialType type : MaterialType.values()) {
            text(type.label, panelLeft + 18f, y, 0.9f, Color.LIGHT_GRAY, Align.left);
            text(String.valueOf(materials.getOrDefault(type, 0)), right, y, 0.9f, Color.WHITE, Align.right);
            y -= ROW;
        }
        text(status(waves), width / 2f, height - 16f, 1.1f, Color.WHITE, Align.center);
        if (bannerTimer > 0f) {
            text(banner, width / 2f, height * 0.72f, 2f, new Color(1f, 0.85f, 0.3f, Math.min(1f, bannerTimer)), Align.center);
        }
        if (!prompt.isEmpty()) text(prompt, width / 2f, 50f, 1.1f, Color.WHITE, Align.center);
        assets.batch.end();
    }

    private String status(WaveManager waves) {
        switch (waves.getPhase()) {
            case FIGHTING:
                return "Wave " + waves.getWave().getNumber() + "   Zombies left: " + waves.getRemaining();
            case INTERMISSION:
                return "Next wave in " + (int) Math.ceil(waves.getIntermissionLeft()) + "s";
            default:
                return "Reach the extraction zone";
        }
    }

    private void text(String value, float x, float y, float scale, Color color, int align) {
        assets.font.getData().setScale(scale);
        assets.font.setColor(color);
        assets.font.draw(assets.batch, value, x, y, 0f, align, false);
    }
}
