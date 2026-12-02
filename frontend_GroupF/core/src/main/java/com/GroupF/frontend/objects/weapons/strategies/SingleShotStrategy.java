package com.GroupF.frontend.objects.weapons.strategies;

import com.GroupF.frontend.objects.weapons.Weapon;
import com.GroupF.frontend.systems.BulletManager;
import com.badlogic.gdx.graphics.Color;


//Strategy Pattern:
//Single shot

public class SingleShotStrategy implements AttackStrategy {
    private final float projectileSpeed;

    public SingleShotStrategy(float projectileSpeed) {
        this.projectileSpeed = projectileSpeed;
    }

    public SingleShotStrategy() {
        this(500f);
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

        boolean penetratesArmor = weapon.getArmorPenetration() > 0;
        bulletManager.spawnBullet(originX, originY, vx, vy, weapon.getDamage(), true,
                                 penetratesArmor, 1, Color.YELLOW);
        return true;
    }

    @Override
    public String getBehaviorName() {
        return "Single Shot";
    }
}
