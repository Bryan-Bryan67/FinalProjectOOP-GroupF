package com.GroupF.frontend.systems.crafting;

import com.GroupF.frontend.objects.items.Inventory;
import com.GroupF.frontend.objects.player.Player;

public class CraftingMenu {
    private final com.GroupF.frontend.systems.crafting.CraftingFactory factory;
    private final Inventory inventory;
    private final Player player;
    private boolean isOpen = false;

    public CraftingMenu(com.GroupF.frontend.systems.crafting.CraftingFactory f, Inventory inv, Player p) {
        this.factory = f; this.inventory = inv; this.player = p;
    }

    public void open()  { isOpen = true; }
    public void close() { isOpen = false; }
    public boolean isOpen() { return isOpen; }

    public void selectRecipe(String recipeId) {
        boolean success = factory.craft(recipeId, inventory, player);

    }
}
