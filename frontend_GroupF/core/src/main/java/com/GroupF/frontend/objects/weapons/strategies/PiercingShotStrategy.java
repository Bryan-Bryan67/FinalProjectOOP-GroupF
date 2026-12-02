package com.GroupF.frontend.objects.weapons.strategies;

import com.GroupF.frontend.objects.weapons.Weapon;
import com.GroupF.frontend.systems.BulletManager;
import com.badlogic.gdx.graphics.Color;


 //Strategy Pattern

public class PiercingShotStrategy implements AttackStrategy {
    private final float projectileSpeed;
    private final int maxPenetrations;

    public PiercingShotStrategy(float projectileSpeed, int maxPenetrations) {
        this.projectileSpeed = projectileSpeed;
        this.maxPenetrations = maxPenetrations;
    }

    public PiercingShotStrategy() {
        this(900f, 4);
    }

    @Override
    public boolean executeAttack(float originX, float originY, float targetX, float targetY,
                                 Weapon weapon, BulletManager bulletManager) {
        if (bulletManager == null) return false;

        float dx = targetX - originX;
        float dy = targetY - originY;
        float angleRad = (float) Math.atan2(dy, dx);

        float vx = (float) Math.cos(angleRad) * projectileSpeed;
        float vy = (float) Math.sin(angleRad) * projectileSpeed;

        // Sniper penetrates both enemies and armor
        bulletManager.spawnBullet(originX, originY, vx, vy, weapon.getDamage(), true,
                                 true, maxPenetrations, Color.CYAN);
        return true;
    }

    @Override
    public String getBehaviorName() {
        return "Piercing Shot";
    }
}
