package com.GroupF.frontend.demo;

import com.GroupF.frontend.hud.MaterialType;
import com.GroupF.frontend.hud.MaterialsCounter;
import com.GroupF.frontend.hud.PointsCounter;
import com.GroupF.frontend.map.GameMap;
import com.GroupF.frontend.waves.WaveEnemy;
import com.GroupF.frontend.world.PlayerActor;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

import java.util.List;
import java.util.Random;
import java.util.function.Supplier;

/** TEMPORARY stand-in for Rifano's player, weapons and drops so waves can be played and tested. */
public class DemoPlayer implements PlayerActor {
    private static final float MAX_HEALTH = 100f;
    private static final float REACH = 60f;

    private final Rectangle hitbox = new Rectangle(0, 0, 24, 24);
    private final Vector2 center = new Vector2();
    private final Vector2 facing = new Vector2(1, 0);
    private final Vector2 step = new Vector2();
    private final Vector2 toEnemy = new Vector2();
    private final Supplier<List<WaveEnemy>> enemies;
    private final PointsCounter points;
    private final MaterialsCounter materials;
    private final Random random;
    private float health = MAX_HEALTH;
    private float cooldown;

    public DemoPlayer(Vector2 spawn, Supplier<List<WaveEnemy>> enemies, PointsCounter points,
                      MaterialsCounter materials, Random random) {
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
    }

    @Override
    public void render(ShapeRenderer shapes) {
        if (cooldown > 0.2f) {
            shapes.setColor(1f, 1f, 1f, 0.35f);
            shapes.arc(center.x, center.y, REACH, facing.angleDeg() - 70f, 140f);
        }
        shapes.setColor(Color.SKY);
        shapes.circle(center.x, center.y, 12f);
        shapes.setColor(Color.LIGHT_GRAY);
        shapes.rectLine(center.x, center.y, center.x + facing.x * 20f, center.y + facing.y * 20f, 4f);
        shapes.setColor(Color.FIREBRICK);
        shapes.rect(center.x - 16f, center.y + 18f, 32f, 4f);
        shapes.setColor(Color.LIME);
        shapes.rect(center.x - 16f, center.y + 18f, 32f * health / MAX_HEALTH, 4f);
    }

    @Override public Rectangle getHitbox() { return hitbox; }
    @Override public boolean isAlive() { return health > 0f; }
}
