package com.GroupF.frontend.map;

import com.GroupF.frontend.world.Drawable;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

// a spot over a door or an alley. Starts empty, the player boards it up, zombies break it plank by plank
public class Barricade implements Drawable {
    public static final int MAX_PLANKS = 5;
    // how long a new plank takes to swing in, then the two hammer hits
    static final float SWING_TIME = 0.25f;
    static final float HAMMER_1 = 0.3f;
    static final float HAMMER_2 = 0.45f;
    private static final float[] TILT = {-3f, 2f, -1.5f, 3f, -2.5f};

    // front = door at the bottom of a building, back = gap in the back wall, alley = free standing fence
    public enum Kind { FRONT, BACK, ALLEY }

    // what happened when a plank went on
    public enum Added { FULL, BUILT, REPAIRED }

    private static class FlyingPlank {
        float x, y, z, vx, vz, angle, spin, life;
    }

    private final String name;
    private final Kind kind;
    private final int tileX;
    private final int tileY;
    private final Rectangle area;
    private final TextureRegion plank;
    private final TextureRegion cracked;
    private final TextureRegion frame;
    private final TextureRegion white;
    private final float[] age = new float[MAX_PLANKS];
    private final int[] side = new int[MAX_PLANKS];
    private final List<FlyingPlank> flying = new ArrayList<>();
    private final ArrayDeque<FlyingPlank> pool = new ArrayDeque<>();
    private BarricadeListener listener = new BarricadeListener() { };
    private int planks;
    // planks zombies broke that havent been put back yet, only these give points
    private int broken;
    private float shake;
    private float shakeStrength;
    private float wobble;

    public Barricade(String name, Kind kind, int tileX, int tileY, float tileSize, TextureRegion plank,
                     TextureRegion cracked, TextureRegion frame, TextureRegion white) {
        this.name = name;
        this.kind = kind;
        this.tileX = tileX;
        this.tileY = tileY;
        area = new Rectangle(tileX * tileSize, tileY * tileSize, tileSize, tileSize);
        this.plank = plank;
        this.cracked = cracked;
        this.frame = frame;
        this.white = white;
    }

    void setListener(BarricadeListener listener) {
        this.listener = listener;
    }

    // a zombie hits it, false if there was nothing to break
    public boolean hit() {
        if (planks == 0) return false;
        planks--;
        broken++;
        shake = 0.22f;
        // fewer planks left = it rattles harder
        shakeStrength = 1.5f + (MAX_PLANKS - planks) * 0.6f;
        launch(planks);
        listener.onPlankBroken(this);
        if (planks == 0) {
            wobble = 0.6f;
            listener.onBarricadeDown(this);
        }
        return true;
    }

    // sideFromPlayer is -1 or 1, the board swings in from that side
    public Added addPlank(int sideFromPlayer) {
        if (planks >= MAX_PLANKS) return Added.FULL;
        age[planks] = 0f;
        side[planks] = sideFromPlayer >= 0 ? 1 : -1;
        planks++;
        listener.onPlankAdded(this);
        if (broken > 0) {
            broken--;
            return Added.REPAIRED;
        }
        return Added.BUILT;
    }

    public void update(float delta) {
        shake = Math.max(0f, shake - delta);
        wobble = Math.max(0f, wobble - delta);
        for (int i = 0; i < planks; i++) {
            float before = age[i];
            age[i] += delta;
            if (before < HAMMER_1 && age[i] >= HAMMER_1 || before < HAMMER_2 && age[i] >= HAMMER_2) listener.onHammer(this);
        }
        Iterator<FlyingPlank> it = flying.iterator();
        while (it.hasNext()) {
            FlyingPlank p = it.next();
            p.life -= delta;
            p.vz -= 320f * delta;
            p.z = Math.max(0f, p.z + p.vz * delta);
            float friction = p.z == 0f ? 0.25f : 1f;
            p.x += p.vx * delta * friction;
            p.angle += p.spin * delta * friction;
            if (p.life <= 0f) {
                it.remove();
                pool.offer(p);
            }
        }
    }

    // the broken plank flies off spinning
    private void launch(int index) {
        FlyingPlank p = pool.isEmpty() ? new FlyingPlank() : pool.poll();
        p.x = area.x + area.width / 2f;
        p.y = plankY(index);
        p.z = 0f;
        p.vx = MathUtils.random(-90f, 90f);
        p.vz = MathUtils.random(90f, 150f);
        p.angle = TILT[index];
        p.spin = MathUtils.random(-540f, 540f);
        p.life = 0.8f;
        flying.add(p);
    }

    private float plankY(int i) {
        switch (kind) {
            case BACK: return area.y + 8f + i * 5f;
            case ALLEY: return area.y + 6f + i * 7f;
            default: return area.y + 4f + i * 6f;
        }
    }

    public boolean isUp() { return planks > 0; }
    public boolean isDamaged() { return planks < MAX_PLANKS; }
    public boolean wasBroken() { return broken > 0; }
    public int getPlanks() { return planks; }
    public String getName() { return name; }
    public Kind getKind() { return kind; }
    public int getTileX() { return tileX; }
    public int getTileY() { return tileY; }
    public Rectangle getArea() { return area; }
    public Vector2 getCenter(Vector2 out) { return area.getCenter(out); }
    float getAge(int plank) { return age[plank]; }
    int flyingCount() { return flying.size(); }

    // drawn a bit after the building so the wall doesnt cover it
    @Override
    public float getDepth() {
        return area.y - 2f;
    }

    @Override
    public void draw(SpriteBatch batch) {
        if (plank == null) return;
        float rattle = shake > 0f ? MathUtils.sin(shake * 90f) * shakeStrength : 0f;
        float sway = wobble > 0f ? MathUtils.sin(wobble * 30f) * wobble * 5f : 0f;
        if (frame != null) {
            batch.draw(frame, area.x, area.y, area.width / 2f, 0f, area.width, frame.getRegionHeight() * GameMap.SCALE,
                1f, 1f, sway);
        }
        float width = area.width;
        float height = 10f;
        for (int i = 0; i < planks; i++) {
            float t = Math.min(1f, age[i] / SWING_TIME);
            // swings in from the side, overshoots a bit, then settles
            float slide = (1f - Interpolation.swingOut.apply(t)) * 22f * side[i];
            float hammer = age[i] > HAMMER_1 && age[i] < HAMMER_2 + 0.08f ? MathUtils.sin(age[i] * 120f) * 1.5f : 0f;
            TextureRegion board = i == planks - 1 && broken > 0 ? cracked : plank;
            float x = area.x + slide + rattle;
            float y = plankY(i) + hammer;
            batch.setColor(1f, 1f, 1f, Math.min(1f, t * 3f));
            batch.draw(board, x, y, width / 2f, height / 2f, width, height, 1f, 1f, TILT[i] * t);
            // nails flash when the hammer hits
            if (white != null && (age[i] >= HAMMER_1 && age[i] < HAMMER_1 + 0.06f || age[i] >= HAMMER_2 && age[i] < HAMMER_2 + 0.06f)) {
                batch.setColor(1f, 0.95f, 0.7f, 1f);
                batch.draw(white, x + 2f, y + 3f, 3f, 3f);
                batch.draw(white, x + width - 5f, y + 3f, 3f, 3f);
            }
        }
        for (FlyingPlank p : flying) {
            batch.setColor(1f, 1f, 1f, Math.min(1f, p.life * 2.5f));
            batch.draw(cracked, p.x - width / 2f, p.y + p.z, width / 2f, height / 2f, width, height, 1f, 1f, p.angle);
        }
        batch.setColor(1f, 1f, 1f, 1f);
    }
}
