package com.GroupF.frontend.objects.weapons;

import com.GroupF.frontend.objects.GameObject;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

public class Bomb extends GameObject {
    private float targetX;
    private float targetY;
    private float vx;
    private float vy;
    private float fuseTimer = 1.0f;
    private boolean exploded = false;
    private float blastRadius = 120f;
    private int blastDamage = 250;
    private float blastRenderTimer = 0f;

    public Bomb(float startX, float startY, float targetX, float targetY) {
        super(startX, startY, 12, 12, 350f, Color.FIREBRICK);
        this.targetX = targetX;
        this.targetY = targetY;

        float dx = targetX - startX;
        float dy = targetY - startY;
        float dist = (float) Math.hypot(dx, dy);
        float timeToTarget = Math.max(0.2f, dist / speed);
        this.fuseTimer = Math.min(1.2f, timeToTarget);

        this.vx = dx / fuseTimer;
        this.vy = dy / fuseTimer;
    }

    @Override
    public void update(float delta) {
        super.update(delta);
        if (!exploded) {
            x += vx * delta;
            y += vy * delta;
            fuseTimer -= delta;
            if (fuseTimer <= 0f) {
                explode();
            }
        } else {
            blastRenderTimer -= delta;
            if (blastRenderTimer <= 0f) {
                destroy();
            }
        }
    }

    private void explode() {
        this.exploded = true;
        this.blastRenderTimer = 0.25f;
    }

    @Override
    public void render(ShapeRenderer shapeRenderer) {
        if (shapeRenderer != null && active) {
            if (!exploded) {
                shapeRenderer.setColor(this.color);
                shapeRenderer.circle(x + width / 2f, y + height / 2f, width / 2f);
            } else if (blastRenderTimer > 0f) {
                shapeRenderer.setColor(1f, 0.4f, 0.1f, 0.8f);
                shapeRenderer.circle(x, y, blastRadius);
            }
        }
    }

    public boolean isExploded() { return exploded; }
    public float getBlastRadius() { return blastRadius; }
    public int getBlastDamage() { return blastDamage; }
}
