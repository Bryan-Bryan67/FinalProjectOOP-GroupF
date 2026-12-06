package com.GroupF.frontend.map;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

// wood chips when a plank breaks. Object Pool Pattern so it doesnt make new objects every hit
public class Chips {
    private static final float GRAVITY = 260f;

    private static class Chip {
        float x, y, z, vx, vy, vz, spin, angle, life;
    }

    private final ArrayDeque<Chip> pool = new ArrayDeque<>();
    private final List<Chip> active = new ArrayList<>();
    private final TextureRegion sprite;

    public Chips(TextureRegion sprite) {
        this.sprite = sprite;
    }

    public void burst(float x, float y, int count) {
        for (int i = 0; i < count; i++) {
            Chip chip = pool.isEmpty() ? new Chip() : pool.poll();
            chip.x = x;
            chip.y = y;
            chip.z = 10f;
            chip.vx = MathUtils.random(-70f, 70f);
            chip.vy = MathUtils.random(-40f, 40f);
            chip.vz = MathUtils.random(60f, 140f);
            chip.spin = MathUtils.random(-500f, 500f);
            chip.angle = MathUtils.random(360f);
            chip.life = MathUtils.random(0.5f, 0.9f);
            active.add(chip);
        }
    }

    public void update(float delta) {
        Iterator<Chip> it = active.iterator();
        while (it.hasNext()) {
            Chip chip = it.next();
            chip.life -= delta;
            chip.vz -= GRAVITY * delta;
            chip.z = Math.max(0f, chip.z + chip.vz * delta);
            // stops sliding once its on the ground
            float friction = chip.z == 0f ? 0.2f : 1f;
            chip.x += chip.vx * delta * friction;
            chip.y += chip.vy * delta * friction;
            chip.angle += chip.spin * delta * friction;
            if (chip.life <= 0f) {
                it.remove();
                pool.offer(chip);
            }
        }
    }

    public void draw(SpriteBatch batch) {
        for (Chip chip : active) {
            batch.setColor(1f, 1f, 1f, Math.min(1f, chip.life * 3f));
            batch.draw(sprite, chip.x - 3f, chip.y + chip.z - 2f, 3f, 2f, 6f, 4f, 1f, 1f, chip.angle);
        }
        batch.setColor(1f, 1f, 1f, 1f);
    }

    int activeCount() { return active.size(); }
    int pooledCount() { return pool.size(); }
}
