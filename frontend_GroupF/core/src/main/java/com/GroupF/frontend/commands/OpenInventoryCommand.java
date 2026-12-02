package com.GroupF.frontend.commands;

import com.GroupF.frontend.objects.Player;
import com.GroupF.frontend.systems.BulletManager;

public class OpenInventoryCommand implements Command {
    @Override
    public void execute(Player player, BulletManager bulletManager) {
        System.out.println("[OpenInventoryCommand] Key I pressed: Toggling inventory display.");
    }
}
