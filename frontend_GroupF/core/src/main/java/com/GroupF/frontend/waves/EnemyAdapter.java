package com.GroupF.frontend.waves;

import com.GroupF.frontend.map.Barricade;
import com.GroupF.frontend.objects.player.Player;
import com.GroupF.frontend.objects.enemies.Bastion;
import com.GroupF.frontend.objects.enemies.Enemy;
import com.GroupF.frontend.objects.enemies.Guards;
import com.GroupF.frontend.objects.enemies.King;
import com.GroupF.frontend.objects.enemies.Mutated;
import com.GroupF.frontend.objects.enemies.Slasher;
import com.GroupF.frontend.systems.AssetManager;
import com.GroupF.frontend.systems.BulletManager;
import com.GroupF.frontend.world.World;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

// Adapter Pattern: makes Bryan's Enemy classes work in the wave system.
// Movement goes thru the map's pathfinding (around buildings, stops at barricades),
// attacks still use each enemy's own code
public class EnemyAdapter implements WaveEnemy {
    private static final float MUTATED_RANGE = 280f;
    private static final float BARRICADE_HIT_SECONDS = 1.5f;

    protected final Enemy enemy;
    private final BulletManager bullets;
    private final Difficulty difficulty;
    private final Rectangle hitbox = new Rectangle();
    private final Vector2 direction = new Vector2(0f, -1f);
    private final Vector2 center = new Vector2();
    private final float drawSize;
    private final TextureRegion fallback;
    private final TextureRegion shadow;
    private float hurtTimer;
    private float barricadeTimer;
    private float summonTimer = 5f;

    public EnemyAdapter(Enemy enemy, Difficulty difficulty, BulletManager bullets, float drawSize,
                        TextureRegion fallback, TextureRegion shadow) {
        this.enemy = enemy;
        this.difficulty = difficulty;
        this.bullets = bullets;
        this.drawSize = drawSize;
        this.fallback = fallback;
        this.shadow = shadow;
        enemy.setSpeed(enemy.getSpeed() * difficulty.speed);
        syncHitbox();
    }

    private void syncHitbox() {
        hitbox.set(enemy.getX(), enemy.getY(), enemy.getWidth(), enemy.getHeight());
    }

    @Override
    public void update(float delta, World world) {
        if (!isAlive()) return;
        hurtTimer -= delta;
        barricadeTimer -= delta;
        enemy.update(delta);
        Player player = world.getPlayer() instanceof Player ? (Player) world.getPlayer() : null;
        Rectangle target = world.getPlayer().getHitbox();
        hitbox.getCenter(center);
        float distance = center.dst(target.x + target.width / 2f, target.y + target.height / 2f);

        if (distance > 14f) move(delta, world);
        if (player == null) {
            // not the real player (tests), just touch damage
            if (hitbox.overlaps(target)) world.getPlayer().takeDamage(0.2f);
            return;
        }
        if (enemy instanceof Slasher s) s.checkPlayerCollision(player, delta);
        else if (enemy instanceof Bastion b) b.checkPlayerCollision(player, delta);
        else if (enemy instanceof Guards g) g.checkPlayerCollision(player, delta);
        else if (enemy instanceof King k) k.checkPlayerCollision(player, delta);
        else if (enemy instanceof Mutated m && distance < MUTATED_RANGE) m.shoot(player, bullets, delta);
        summon(world, delta);
    }

    private void move(float delta, World world) {
        world.getMap().directionToPlayer(hitbox, direction);
        float startX = hitbox.x;
        float startY = hitbox.y;
        float step = enemy.getSpeed() * delta;
        world.getMap().move(hitbox, direction.x * step, direction.y * step);
        enemy.setX(hitbox.x);
        enemy.setY(hitbox.y);
        // barely moved, something is in the way. If its a barricade, hit it
        boolean stuck = Math.abs(hitbox.x - startX) + Math.abs(hitbox.y - startY) < step * 0.3f;
        Barricade barricade = stuck ? world.barricadeAhead(hitbox, direction) : null;
        if (barricade != null && barricadeTimer <= 0f) {
            barricadeTimer = BARRICADE_HIT_SECONDS;
            barricade.hit();
        }
    }

    // Guards call in slashers, the King calls in a mix
    private void summon(World world, float delta) {
        if (!(enemy instanceof Guards) && !(enemy instanceof King)) return;
        summonTimer -= delta;
        if (summonTimer > 0f) return;
        summonTimer = enemy instanceof King ? 4f : 6f;
        EnemyType type = EnemyType.SLASHER;
        if (enemy instanceof King) type = new EnemyType[]{EnemyType.SLASHER, EnemyType.BASTION, EnemyType.MUTATED}[(int) (Math.random() * 3)];
        world.summon(type, center.x, center.y);
    }

    // tougher waves = the same hit does less
    @Override
    public boolean takeDamage(int damage) {
        if (!isAlive()) return false;
        hurtTimer = 0.15f;
        return enemy.takeDamage(Math.max(1, Math.round(damage / difficulty.health)));
    }

    @Override public int getScoreValue() { return (int) enemy.getScoreValue(); }
    @Override public boolean isAlive() { return enemy.isAlive(); }

    @Override
    public Rectangle getHitbox() {
        syncHitbox();
        return hitbox;
    }

    @Override
    public void draw(SpriteBatch batch) {
        if (!isAlive()) return;
        hitbox.getCenter(center);
        batch.draw(shadow, center.x - drawSize * 0.4f, center.y - drawSize * 0.5f, drawSize * 0.8f, drawSize * 0.4f);
        TextureRegion frame = AssetManager.getInstance().getRegion(enemy.getName() + (hurtTimer > 0f ? "Hit" : "") + facing());
        if (frame == null) frame = AssetManager.getInstance().getRegion(enemy.getName() + facing());
        if (frame == null) {
            batch.setColor(hurtTimer > 0f ? Color.RED : enemy.getColor());
            frame = fallback;
        } else if (hurtTimer > 0f) {
            batch.setColor(1f, 0.5f, 0.5f, 1f);
        }
        batch.draw(frame, center.x - drawSize / 2f, center.y - drawSize / 2f, drawSize, drawSize);
        batch.setColor(Color.WHITE);
    }

    // sprite sheet order is F (up), R, B (down), L
    private String facing() {
        if (Math.abs(direction.x) > Math.abs(direction.y)) return direction.x > 0f ? "R" : "L";
        return direction.y > 0f ? "F" : "B";
    }
}
