package com.GroupF.frontend.demo;

import com.GroupF.frontend.Assets;
import com.GroupF.frontend.hud.MaterialType;
import com.GroupF.frontend.hud.MaterialsCounter;
import com.GroupF.frontend.hud.PointsCounter;
import com.GroupF.frontend.map.GameMap;
import com.GroupF.frontend.waves.WaveEnemy;
import com.GroupF.frontend.world.PlayerActor;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

import java.util.List;
import java.util.Random;
import java.util.function.Supplier;

// temp player js for testing the waves
public class DemoPlayer implements PlayerActor {
    private static final float MAX_HEALTH = 100f;
    private static final float REACH = 60f;
    private static final float SIZE = 32f;

    private final Rectangle hitbox = new Rectangle(0, 0, 24, 24);
    private final Vector2 center = new Vector2();
    private final Vector2 facing = new Vector2(1, 0);
    private final Vector2 step = new Vector2();
    private final Vector2 toEnemy = new Vector2();
    private final Assets assets;
    // knife sprites in order: up, right, down, left
    private final TextureRegion[] knife = new TextureRegion[4];
    private final TextureRegion swing;
    private final TextureRegion shadow;
    private final Supplier<List<WaveEnemy>> enemies;
    private final PointsCounter points;
    private final MaterialsCounter materials;
    private final Random random;
    private float health = MAX_HEALTH;
    private float cooldown;
    private float hurtTimer;

    public DemoPlayer(Assets assets, Vector2 spawn, Supplier<List<WaveEnemy>> enemies, PointsCounter points,
                      MaterialsCounter materials, Random random) {
        this.assets = assets;
        for (int i = 0; i < 4; i++) knife[i] = new TextureRegion(assets.player, (4 + i) * 16, 2 * 16, 16, 16);
        swing = assets.world.findRegion("swing");
        shadow = assets.world.findRegion("shadow");
        hitbox.setCenter(spawn);
        hitbox.getCenter(center);
        this.enemies = enemies;
        this.points = points;
        this.materials = materials;
        this.random = random;
    }

    @Override
    public void update(float delta, GameMap map, Vector2 aim) {
        step.set(axis(Input.Keys.D, Input.Keys.RIGHT) - axis(Input.Keys.A, Input.Keys.LEFT),
            axis(Input.Keys.W, Input.Keys.UP) - axis(Input.Keys.S, Input.Keys.DOWN)).nor();
        float speed = Gdx.input.isKeyPressed(Input.Keys.SHIFT_LEFT) ? 220f : 150f;
        map.move(hitbox, step.x * speed * delta, step.y * speed * delta);
        hitbox.getCenter(center);
        facing.set(aim).sub(center).nor();

        hurtTimer -= delta;
        cooldown -= delta;
        if (Gdx.input.isButtonPressed(Input.Buttons.LEFT) && cooldown <= 0f) {
            cooldown = 0.35f;
            swing();
        }
    }

    private static int axis(int a, int b) {
        return Gdx.input.isKeyPressed(a) || Gdx.input.isKeyPressed(b) ? 1 : 0;
    }

    private void swing() {
        for (WaveEnemy target : enemies.get()) {
            if (!(target instanceof DemoEnemy) || !target.isAlive()) continue;
            target.getHitbox().getCenter(toEnemy).sub(center);
            if (toEnemy.len() > REACH || toEnemy.nor().dot(facing) < 0.3f) continue;
            if (((DemoEnemy) target).hit(40f)) {
                points.add(100);
                MaterialType[] types = MaterialType.values();
                materials.add(types[random.nextInt(types.length)], 1);
            }
        }
    }

    @Override
    public void takeDamage(float amount) {
        health = Math.max(0f, health - amount);
        hurtTimer = 0.15f;
    }

    @Override
    public void draw(SpriteBatch batch) {
        batch.draw(shadow, center.x - 14f, center.y - 18f, 28f, 14f);
        if (cooldown > 0.2f) {
            batch.setColor(1f, 1f, 1f, (cooldown - 0.2f) / 0.15f);
            batch.draw(swing, center.x - REACH, center.y, REACH, 0f, REACH * 2f, REACH, 1f, 1f, facing.angleDeg() - 90f);
        }
        // sprite is black so tinting wont show, use a red glow under it instead
        if (hurtTimer > 0f) {
            batch.setColor(1f, 0.1f, 0.1f, 0.8f);
            batch.draw(assets.light, center.x - 30f, center.y - 30f, 60f, 60f);
        }
        batch.setColor(Color.WHITE);
        batch.draw(knife[facingIndex()], center.x - SIZE / 2f, center.y - SIZE / 2f, SIZE, SIZE);

        batch.draw(assets.world.findRegion("bar_back"), center.x - 18f, center.y + 18f, 36f, 6f);
        batch.draw(assets.world.findRegion("bar_red"), center.x - 17f, center.y + 19f, 34f * health / MAX_HEALTH, 4f);
    }

    private int facingIndex() {
        if (Math.abs(facing.x) > Math.abs(facing.y)) return facing.x > 0f ? 1 : 3;
        return facing.y > 0f ? 0 : 2;
    }

    @Override public Rectangle getHitbox() { return hitbox; }
    @Override public boolean isAlive() { return health > 0f; }
}
