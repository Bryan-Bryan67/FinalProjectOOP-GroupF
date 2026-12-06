package com.GroupF.frontend.systems.crafting;

import com.GroupF.frontend.objects.items.ItemType;
import java.util.Map;

public class Recipe {
    public final String id;
    public final Map<ItemType, Integer> materials;
    public final Craftable result;

    public Recipe(String id, Map<ItemType, Integer> materials, Craftable result) {
        this.id = id;
        this.materials = materials;
        this.result = result;
    }
}
