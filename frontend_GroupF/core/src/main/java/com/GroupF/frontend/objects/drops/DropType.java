package com.GroupF.frontend.objects.drops;

public enum DropType {
    METAL_PARTS("Metal Parts", Category.MATERIAL, 1),
    CLOTH("Cloth", Category.MATERIAL, 1),
    GUNPOWDER("Gunpowder", Category.MATERIAL, 1),
    WOOD("Wood", Category.MATERIAL, 1),
    AMMO("Ammo", Category.AMMO, 16),
    HEALTH_ITEM("Health Item (Medkit)", Category.CONSUMABLE, 1),
    ARMOR("Armor Plate", Category.ARMOR, 1);

    public enum Category {
        MATERIAL,
        AMMO,
        CONSUMABLE,
        ARMOR
    }

    private final String displayName;
    private final Category category;
    private final int defaultAmount;

    DropType(String displayName, Category category, int defaultAmount) {
        this.displayName = displayName;
        this.category = category;
        this.defaultAmount = defaultAmount;
    }

    public String getDisplayName() {
        return displayName;
    }

    public Category getCategory() {
        return category;
    }

    public int getDefaultAmount() {
        return defaultAmount;
    }
}
