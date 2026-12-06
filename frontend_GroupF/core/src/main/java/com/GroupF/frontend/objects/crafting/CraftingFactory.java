package com.GroupF.frontend.systems.crafting;

import com.GroupF.frontend.objects.items.ItemType;
import com.GroupF.frontend.objects.items.Inventory;
import com.GroupF.frontend.objects.player.Player;

import java.util.HashMap;
import java.util.Map;

public class CraftingFactory {
    private final Map<String, Recipe> recipes = new HashMap<>();

    public CraftingFactory() { registerRecipes(); }

    private void registerRecipes() {
        add(new Recipe("BASEBALL_BAT", mats(ItemType.WOOD, 3), new WeaponItem("Baseball Bat")));
        add(new Recipe("KATANA", mats(ItemType.METAL, 5, ItemType.WOOD, 1), new WeaponItem("Katana")));
        add(new Recipe("AMMO", mats(ItemType.METAL, 1, ItemType.GUNPOWDER, 2), new ConsumableItem("Ammo", 8)));
        add(new Recipe("PISTOL", mats(ItemType.METAL, 5), new WeaponItem("Pistol")));
        add(new Recipe("AK47", mats(ItemType.METAL, 10, ItemType.WOOD, 5), new WeaponItem("AK-47")));
        add(new Recipe("SHOTGUN", mats(ItemType.METAL, 10, ItemType.WOOD, 5), new WeaponItem("Shotgun")));
        add(new Recipe("SNIPER", mats(ItemType.METAL, 15, ItemType.WOOD, 7), new WeaponItem("Sniper")));
        add(new Recipe("MEDKIT", mats(ItemType.CLOTH, 3), new ConsumableItem("Medkit", 1)));
        add(new Recipe("ARMOR", mats(ItemType.METAL, 3, ItemType.CLOTH, 1), new ConsumableItem("Armor Plate", 1)));
        add(new Recipe("BOMBS", mats(ItemType.GUNPOWDER, 5, ItemType.METAL, 3), new ConsumableItem("Bombs", 1)));
    }

    private void add(Recipe r) { recipes.put(r.id, r); }

    private Map<ItemType, Integer> mats(Object... pairs) {
        Map<ItemType, Integer> m = new HashMap<>();
        for (int i = 0; i < pairs.length; i += 2)
            m.put((ItemType) pairs[i], (Integer) pairs[i + 1]);
        return m;
    }

    public Map<String, Recipe> getRecipes() { return recipes; }

    public boolean craft(String recipeId, Inventory inv, Player player) {
        Recipe r = recipes.get(recipeId);
        if (r == null) return false;

        for (var e : r.materials.entrySet()) {
            if (!inv.hasMaterial(e.getKey(), e.getValue())) return false;
        }
        for (var e : r.materials.entrySet()) {
            inv.consumeMaterial(e.getKey(), e.getValue());
        }
        r.result.onCrafted(inv, player);
        return true;
    }
}
