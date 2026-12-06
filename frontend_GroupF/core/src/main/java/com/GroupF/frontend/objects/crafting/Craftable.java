package com.GroupF.frontend.systems.crafting;

import com.GroupF.frontend.objects.items.Inventory;
import com.GroupF.frontend.objects.player.Player;

public interface Craftable {
    String getName();
    void onCrafted(Inventory inv, Player player);
}
