package com.GroupF.frontend.commands;

import com.GroupF.frontend.objects.player.Player;
import com.GroupF.frontend.systems.BulletManager;

/**
 * Command Pattern:
 * Encapsulates player actions and keybind requests as executable commands.
 */
public interface Command {
    void execute(Player player, BulletManager bulletManager);
}
