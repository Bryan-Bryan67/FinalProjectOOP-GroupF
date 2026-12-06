package com.GroupF.frontend.objects.bullets;

import com.GroupF.frontend.objects.Collidable;
import com.GroupF.frontend.objects.GameObject;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

//Bullet entity supporting projectile physics, damage, armor penetration, and object pool recycling.

public class Bullet extends GameObject {
    private int damage;
    private float vx;
    private float vy;
    private float angle;
    private boolean isPlayerBullet;
    private boolean penetratesArmor;
    private int penetrationCount = 1; // 1 = hits 1 enemy and disappears, >1 = pierces multiple enemies
    private float lifeTime = 0f;
    private static final float MAX_LIFETIME = 3.0f;

    public Bullet() {
        super(0, 0, 6, 6, 400f, Color.YELLOW);
        this.active = false;
    }

    public void init(float x, float y, float vx, float vy, int damage, boolean isPlayerBullet,
                     boolean penetratesArmor, int penetrationCount, Color color) {
        this.x = x;
        this.y = y;
        this.vx = vx;
        this.vy = vy;
        this.damage = damage;
        this.isPlayerBullet = isPlayerBullet;
        this.penetratesArmor = penetratesArmor;
        this.penetrationCount = penetrationCount;
        this.color = (color != null) ? color : Color.YELLOW;
        this.angle = (float) Math.toDegrees(Math.atan2(vy, vx));
        this.speed = (float) Math.hypot(vx, vy);
        this.active = true;
        this.stateTime = 0f;
        this.lifeTime = 0f;
        float size = !isPlayerBullet ? 14f : (penetrationCount > 1 ? 10f : 6f);
        this.width = size;
        this.height = size;
    }

    @Override
    public void update(float delta) {
        super.update(delta);
        x += vx * delta;
        y += vy * delta;
        lifeTime += delta;
        if (lifeTime > MAX_LIFETIME) {
            destroy();
        }
    }

    @Override
    public void render(ShapeRenderer shapeRenderer) {
        if (shapeRenderer != null && color != null && active) {
            shapeRenderer.setColor(this.color);
            shapeRenderer.circle(x + width / 2f, y + height / 2f, width / 2f);
        }
    }

    public void onHitEnemy() {
        penetrationCount--;
        if (penetrationCount <= 0) {
            destroy();
        }
    }

    public boolean isOffScreen(float screenWidth, float screenHeight) {
        return x < -50 || x > screenWidth + 50 || y < -50 || y > screenHeight + 50;
    }

    public int getDamage() { return damage; }
    public boolean isPlayerBullet() { return isPlayerBullet; }
    public boolean penetratesArmor() { return penetratesArmor; }
    public int getPenetrationCount() { return penetrationCount; }
    public float getVx() { return vx; }
    public float getVy() { return vy; }
    public float getAngle() { return angle; }
}
