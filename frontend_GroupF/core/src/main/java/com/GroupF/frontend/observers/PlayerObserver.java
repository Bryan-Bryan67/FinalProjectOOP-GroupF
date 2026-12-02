package com.GroupF.frontend.observers;

import com.GroupF.frontend.objects.inventory.Inventory;
import com.GroupF.frontend.objects.weapons.Weapon;

/**
 * Observer Pattern:
 * Real-time event notifications for UI and HUD systems
 * (Health bar, Stamina bar, Armor bar, Ammo, Materials, etc.)
 */
public interface PlayerObserver {
    void onHealthChanged(int currentHp, int maxHp);
    void onStaminaChanged(float currentStamina, float maxStamina);
    void onArmorChanged(int currentArmor, int maxArmor);
    void onAmmoChanged(int currentAmmo, int maxAmmo, int reserveAmmo);
    void onWeaponEquipped(Weapon weapon, int slotIndex);
    void onInventoryUpdated(Inventory inventory);
}
