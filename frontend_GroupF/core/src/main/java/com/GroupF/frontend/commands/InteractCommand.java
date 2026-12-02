package com.GroupF.frontend.commands;

import com.GroupF.frontend.objects.Player;
import com.GroupF.frontend.systems.BulletManager;

public class InteractCommand implements Command {
    @Override
    public void execute(Player player, BulletManager bulletManager) {
        System.out.println("[InteractCommand] Key F pressed: Accessing crafting bench / interactive station.");
    }
}
