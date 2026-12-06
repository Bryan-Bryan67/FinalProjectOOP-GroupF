package com.GroupF.frontend.world;

import com.GroupF.frontend.Assets;
import com.GroupF.frontend.map.GameMap;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;

// the old bus at the campus, it rattles when started and drives off north at the end
public class EscapeBus implements Drawable {
    private enum State { PARKED, RUNNING, LEAVING }

    private static final Color HEADLIGHT = new Color(1f, 0.95f, 0.75f, 0.9f);
    private static final Color TAIL = new Color(1f, 0.2f, 0.15f, 0.8f);

    private final Assets assets;
    private final TextureRegion sprite;
    private final Rectangle footprint;
    private State state = State.PARKED;
    private float time;
    private float offset;
    private float speed;

    public EscapeBus(Assets assets, Rectangle footprint) {
        this.assets = assets;
        this.footprint = footprint;
        sprite = assets.world.findRegion("bus");
    }

    public void start() {
        state = State.RUNNING;
    }

    public void leave() {
        state = State.LEAVING;
    }

    public void update(float delta) {
        time += delta;
        if (state == State.LEAVING) {
            speed = Math.min(420f, speed + 260f * delta);
            offset += speed * delta;
        }
    }

    public float getCenterX() { return footprint.x + footprint.width / 2f; }
    public float getCenterY() { return footprint.y + offset + footprint.height / 2f; }

    // headlights at the front (north end), tail lights at the back
    public void addLights(Lighting lighting) {
        if (state == State.PARKED) return;
        float top = footprint.y + offset + footprint.height + 40f;
        lighting.addGlow(footprint.x + 6f, top, 90f, HEADLIGHT);
        lighting.addGlow(footprint.x + footprint.width - 6f, top, 90f, HEADLIGHT);
        lighting.addGlow(getCenterX(), top + 90f, 150f, HEADLIGHT);
        lighting.addGlow(getCenterX(), footprint.y + offset + 8f, 50f, TAIL);
    }

    @Override
    public float getDepth() {
        return footprint.y + offset;
    }

    @Override
    public void draw(SpriteBatch batch) {
        float width = sprite.getRegionWidth() * GameMap.SCALE;
        float height = sprite.getRegionHeight() * GameMap.SCALE;
        // engine running makes it shake a little
        float shake = state == State.RUNNING ? MathUtils.sin(time * 55f) * 1.2f : 0f;
        float x = footprint.x + (footprint.width - width) / 2f + shake;
        float y = footprint.y + offset;
        if (state != State.PARKED) drawSmoke(batch, x + width - 12f, y);
        batch.draw(sprite, x, y, width, height);
    }

    // grey puffs from the exhaust at the back
    private void drawSmoke(SpriteBatch batch, float x, float y) {
        for (int i = 0; i < 5; i++) {
            float age = (time * 1.4f + i * 0.2f) % 1f;
            batch.setColor(0.35f, 0.35f, 0.36f, 0.45f * (1f - age));
            float size = 10f + age * 26f;
            batch.draw(assets.light, x - size / 2f + age * 14f, y - age * 30f - size / 2f, size, size);
        }
        batch.setColor(Color.WHITE);
    }
}
