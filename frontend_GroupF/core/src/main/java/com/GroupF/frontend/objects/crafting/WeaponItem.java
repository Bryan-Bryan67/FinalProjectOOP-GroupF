package com.GroupF.frontend.systems.crafting;

import com.GroupF.frontend.objects.items.Inventory;
import com.GroupF.frontend.objects.player.Player;

public class WeaponItem implements Craftable {
    private final String name;
    public WeaponItem(String name) { this.name = name; }
    public String getName() { return name; }
    public void onCrafted(Inventory inv, Player player) {

    }
}

class ConsumableItem implements Craftable {
    private final String name;
    private final int amount;
    public ConsumableItem(String name, int amount) { this.name = name; this.amount = amount; }
    public String getName() { return name; }
    public void onCrafted(Inventory inv, Player player) {
        inv.addItem(name, amount);
    }
}
