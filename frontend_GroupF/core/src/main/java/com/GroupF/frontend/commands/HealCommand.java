package com.GroupF.frontend.commands;

import com.GroupF.frontend.objects.Player;
import com.GroupF.frontend.systems.BulletManager;

public class HealCommand implements Command {
    @Override
    public void execute(Player player, BulletManager bulletManager) {
        if (player != null) {
            player.useHealItem();
        }
    }
}
