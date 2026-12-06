package com.GroupF.frontend.objects.items;

import java.util.HashMap;
import java.util.Map;

public class Inventory {
    private final Map<com.GroupF.frontend.objects.items.ItemType, Integer> materials = new HashMap<>();
    private final Map<String, Integer> items = new HashMap<>();

    public Inventory() {
        for (ItemType type : ItemType.values()) {
            if (type.isMaterial()) materials.put(type, 0);
        }
    }

    public void addMaterial(ItemType type, int amount) {
        if (!type.isMaterial()) return;
        materials.merge(type, amount, Integer::sum);
    }

    public boolean hasMaterial(ItemType type, int amount) {
        return materials.getOrDefault(type, 0) >= amount;
    }

    public boolean consumeMaterial(ItemType type, int amount) {
        if (!hasMaterial(type, amount)) return false;
        materials.put(type, materials.get(type) - amount);
        return true;
    }

    public int getMaterialCount(ItemType type) {
        return materials.getOrDefault(type, 0);
    }


    public void addItem(String itemId, int amount) {
        items.merge(itemId, amount, Integer::sum);
    }

    public boolean consumeItem(String itemId, int amount) {
        int cur = items.getOrDefault(itemId, 0);
        if (cur < amount) return false;
        items.put(itemId, cur - amount);
        return true;
    }

    public int getItemCount(String itemId) {
        return items.getOrDefault(itemId, 0);
    }
}
