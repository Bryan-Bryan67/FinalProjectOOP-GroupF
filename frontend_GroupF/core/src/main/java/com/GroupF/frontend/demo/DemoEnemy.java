package com.GroupF.frontend.demo;

import com.GroupF.frontend.waves.Difficulty;
import com.GroupF.frontend.waves.EnemyType;
import com.GroupF.frontend.waves.WaveEnemy;
import com.GroupF.frontend.world.World;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

/** TEMPORARY stand-in for Bryan's enemies: chase, hit, and for bosses summon. No ranged attacks or armour. */
public class DemoEnemy implements WaveEnemy {
    private final Rectangle hitbox = new Rectangle(0, 0, 24, 24);
    private final Vector2 center = new Vector2();
    private final Vector2 direction = new Vector2();
    private final float speed;
    private final float damage;
    private final float radius;
    private final Color color;
    private final EnemyType[] summons;
    private float health;
    private float attackTimer;
    private float summonTimer = 4f;
    private int nextSummon;

    DemoEnemy(float x, float y, float health, float damage, float speed, float radius, Color color,
              Difficulty difficulty, EnemyType... summons) {
        hitbox.setCenter(x, y);
        hitbox.getCenter(center);
        this.health = health * difficulty.health;
        this.damage = damage * difficulty.damage;
        this.speed = speed * difficulty.speed;
        this.radius = radius;
        this.color = color;
        this.summons = summons;
    }

    @Override
    public void update(float delta, World world) {
        attackTimer -= delta;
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

    /** Returns true if this hit killed the enemy. */
    boolean hit(float amount) {
        health -= amount;
        return health <= 0f;
    }

    @Override
    public void render(ShapeRenderer shapes) {
        shapes.setColor(color);
        shapes.circle(center.x, center.y, radius);
    }

    @Override public Rectangle getHitbox() { return hitbox; }
    @Override public boolean isAlive() { return health > 0f; }
}
