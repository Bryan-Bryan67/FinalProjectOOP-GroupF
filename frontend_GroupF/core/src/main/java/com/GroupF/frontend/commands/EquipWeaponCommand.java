package com.GroupF.frontend.commands;

import com.GroupF.frontend.objects.Player;
import com.GroupF.frontend.systems.BulletManager;

public class EquipWeaponCommand implements Command {
    private final int slotIndex;

    public EquipWeaponCommand(int slotIndex) {
        this.slotIndex = slotIndex;
    }

    @Override
    public void execute(Player player, BulletManager bulletManager) {
        if (player != null) {
            player.equipSlot(slotIndex);
        }
    }
}
