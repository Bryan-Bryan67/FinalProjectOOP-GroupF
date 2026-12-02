package com.GroupF.frontend.objects.weapons.strategies;

import com.GroupF.frontend.objects.weapons.Weapon;
import com.GroupF.frontend.systems.BulletManager;


 // Strategy Pattern:
 // Melee swing
public class MeleeSwingStrategy implements AttackStrategy {
    private float lastSwingAngle;
    private boolean swinging = false;
    private float swingDuration = 0.15f;
    private float currentSwingTimer = 0f;

    @Override
    public boolean executeAttack(float originX, float originY, float targetX, float targetY,
                                 Weapon weapon, BulletManager bulletManager) {
        float dx = targetX - originX;
        float dy = targetY - originY;
        this.lastSwingAngle = (float) Math.toDegrees(Math.atan2(dy, dx));
        this.swinging = true;
        this.currentSwingTimer = swingDuration;
        return true;
    }

    public void update(float delta) {
        if (currentSwingTimer > 0f) {
            currentSwingTimer -= delta;
            if (currentSwingTimer <= 0f) {
                swinging = false;
            }
        }
    }

    public boolean isSwinging() {
        return swinging;
    }

    public float getLastSwingAngle() {
        return lastSwingAngle;
    }

    @Override
    public String getBehaviorName() {
        return "Melee Swing";
    }
}
