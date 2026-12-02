package com.GroupF.frontend.objects.weapons.strategies;

import com.GroupF.frontend.objects.weapons.Weapon;
import com.GroupF.frontend.systems.BulletManager;
import com.badlogic.gdx.graphics.Color;

 // Strategy Pattern
 //Shoots 8 spread pellets

public class SpreadShotStrategy implements AttackStrategy {
    private final int pelletCount;
    private final float spreadAngleDegrees;
    private final float projectileSpeed;

    public SpreadShotStrategy(int pelletCount, float spreadAngleDegrees, float projectileSpeed) {
        this.pelletCount = pelletCount;
        this.spreadAngleDegrees = spreadAngleDegrees;
        this.projectileSpeed = projectileSpeed;
    }

    public SpreadShotStrategy() {
        // PDF specifies: "Shoots 8 bullets in a single fire"
        this(8, 36.0f, 480f);
    }

    @Override
    public boolean executeAttack(float originX, float originY, float targetX, float targetY,
                                 Weapon weapon, BulletManager bulletManager) {
        if (bulletManager == null) return false;

        float dx = targetX - originX;
        float dy = targetY - originY;
        float centerAngleDeg = (float) Math.toDegrees(Math.atan2(dy, dx));

        float startAngleDeg = centerAngleDeg - (spreadAngleDegrees / 2f);
        float stepDeg = (pelletCount > 1) ? (spreadAngleDegrees / (pelletCount - 1)) : 0f;

        boolean penetratesArmor = weapon.getArmorPenetration() > 0;

        for (int i = 0; i < pelletCount; i++) {
            float angleDeg = startAngleDeg + (i * stepDeg);
            float angleRad = (float) Math.toRadians(angleDeg);

            float vx = (float) Math.cos(angleRad) * projectileSpeed;
            float vy = (float) Math.sin(angleRad) * projectileSpeed;

            bulletManager.spawnBullet(originX, originY, vx, vy, weapon.getDamage(), true,
                                     penetratesArmor, 1, Color.CHARTREUSE);
        }
        return true;
    }

    @Override
    public String getBehaviorName() {
        return "Spread Shot (8 Pellets)";
    }
}
