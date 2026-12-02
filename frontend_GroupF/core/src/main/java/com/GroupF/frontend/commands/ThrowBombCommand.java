package com.GroupF.frontend.commands;

import com.GroupF.frontend.objects.Player;
import com.GroupF.frontend.systems.BulletManager;

public class ThrowBombCommand implements Command {
    private float targetX;
    private float targetY;

    public ThrowBombCommand() {}

    public void setTarget(float targetX, float targetY) {
        this.targetX = targetX;
        this.targetY = targetY;
    }

    @Override
    public void execute(Player player, BulletManager bulletManager) {
        if (player != null) {
            player.throwBomb(targetX, targetY);
        }
    }
}
