package com.GroupF.frontend.demo;

import com.GroupF.frontend.Assets;
import com.GroupF.frontend.waves.Difficulty;
import com.GroupF.frontend.waves.EnemyType;
import com.GroupF.frontend.waves.WaveEnemy;
import com.GroupF.frontend.world.World;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

// temp enemy for testing, no ranged attack or armor
public class DemoEnemy implements WaveEnemy {
    private final Rectangle hitbox = new Rectangle(0, 0, 24, 24);
    private final Vector2 center = new Vector2();
    private final Vector2 direction = new Vector2(0, -1);
    private final TextureRegion sprite;
    private final TextureRegion shadow;
    private final float speed;
    private final float damage;
    private final float size;
    private final Color color;
    private final EnemyType[] summons;
    protected float health;
    protected final float maxHealth;
    private float attackTimer;
    private float hurtTimer;
    private float summonTimer = 4f;
    private int nextSummon;

    DemoEnemy(Assets assets, float x, float y, float health, float damage, float speed, float size, Color color,
              Difficulty difficulty, EnemyType... summons) {
        hitbox.setCenter(x, y);
        hitbox.getCenter(center);
        sprite = assets.world.findRegion("zombie");
        shadow = assets.world.findRegion("shadow");
        this.health = health * difficulty.health;
        maxHealth = this.health;
        this.damage = damage * difficulty.damage;
        this.speed = speed * difficulty.speed;
        this.size = size;
        this.color = color;
        this.summons = summons;
    }

    @Override
    public void update(float delta, World world) {
        attackTimer -= delta;
        hurtTimer -= delta;
        if (hitbox.overlaps(world.getPlayer().getHitbox())) {
            if (attackTimer <= 0f) {
                attackTimer = 0.8f;
                world.getPlayer().takeDamage(damage);
            }
        } else {
            world.getMap().directionToPlayer(hitbox, direction);
            world.getMap().move(hitbox, direction.x * speed * delta, direction.y * speed * delta);
        }
        hitbox.getCenter(center);
        summonTimer -= delta;
        if (summons.length > 0 && summonTimer <= 0f) {
            summonTimer = 6f;
            world.summon(summons[nextSummon++ % summons.length], center.x, center.y);
        }
    }

    // true if it died
    boolean hit(float amount) {
        health -= amount;
        hurtTimer = 0.12f;
        return health <= 0f;
    }

    @Override
    public void draw(SpriteBatch batch) {
        batch.draw(shadow, center.x - size * 0.5f, center.y - size * 0.5f, size, size * 0.5f);
        batch.setColor(hurtTimer > 0f ? Color.RED : color);
        batch.draw(sprite, center.x - size / 2f, center.y - size / 2f, size / 2f, size / 2f, size, size, 1f, 1f,
            direction.angleDeg() - 90f);
        batch.setColor(Color.WHITE);
    }

    @Override public Rectangle getHitbox() { return hitbox; }
    @Override public boolean isAlive() { return health > 0f; }
}
