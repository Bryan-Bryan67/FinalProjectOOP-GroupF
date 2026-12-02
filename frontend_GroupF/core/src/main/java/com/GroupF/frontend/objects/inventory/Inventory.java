package com.GroupF.frontend.objects.inventory;

import com.GroupF.frontend.objects.drops.DropType;
import com.GroupF.frontend.objects.weapons.*;

public class Inventory {
    // Crafting Materials
    private int metalParts = 0;
    private int cloth = 0;
    private int gunpowder = 0;
    private int wood = 0;

    // Consumables & Throwables
    private int medkits = 0;
    private int armorPlates = 0;
    private int bombs = 0;

    // Weapon Loadout (Slot 1: Primary, Slot 2: Secondary, Slot 3: Melee)
    private Weapon slot1Weapon;
    private Weapon slot2Weapon;
    private Weapon meleeWeapon;
    private int activeSlot = 3; // 1 = Primary, 2 = Secondary, 3 = Melee

    public Inventory() {
        // Player spawns with a fixed melee weapon (Knife)
        this.meleeWeapon = WeaponFactory.createKnife();
        this.activeSlot = 3;
    }

    public void addMaterial(DropType type, int amount) {
        switch (type) {
            case METAL_PARTS -> metalParts += amount;
            case CLOTH -> cloth += amount;
            case GUNPOWDER -> gunpowder += amount;
            case WOOD -> wood += amount;
            case HEALTH_ITEM -> medkits += amount;
            case ARMOR -> armorPlates += amount;
            default -> {}
        }
    }

    public Weapon getEquippedWeapon() {
        return switch (activeSlot) {
            case 1 -> slot1Weapon;
            case 2 -> slot2Weapon;
            case 3 -> meleeWeapon;
            default -> meleeWeapon;
        };
    }

    public void equipSlot(int slot) {
        if (slot == 1 && slot1Weapon != null) {
            activeSlot = 1;
        } else if (slot == 2 && slot2Weapon != null) {
            activeSlot = 2;
        } else if (slot == 3 && meleeWeapon != null) {
            activeSlot = 3;
        }
    }

    public void addAmmoToEquipped(int amount) {
        Weapon equipped = getEquippedWeapon();
        if (equipped != null && equipped.getType() == Weapon.WeaponType.RANGED) {
            equipped.addAmmo(amount);
        } else if (slot1Weapon != null) {
            slot1Weapon.addAmmo(amount);
        } else if (slot2Weapon != null) {
            slot2Weapon.addAmmo(amount);
        }
    }

    public boolean useMedkit() {
        if (medkits > 0) {
            medkits--;
            return true;
        }
        return false;
    }

    public boolean useArmorPlate() {
        if (armorPlates > 0) {
            armorPlates--;
            return true;
        }
        return false;
    }

    public boolean useBomb() {
        if (bombs > 0) {
            bombs--;
            return true;
        }
        return false;
    }

    // Material Getters & Setters
    public int getMetalParts() { return metalParts; }
    public void addMetalParts(int count) { this.metalParts += count; }
    public int getCloth() { return cloth; }
    public void addCloth(int count) { this.cloth += count; }
    public int getGunpowder() { return gunpowder; }
    public void addGunpowder(int count) { this.gunpowder += count; }
    public int getWood() { return wood; }
    public void addWood(int count) { this.wood += count; }

    // Consumables Getters & Setters
    public int getMedkits() { return medkits; }
    public void addMedkits(int count) { this.medkits += count; }
    public int getArmorPlates() { return armorPlates; }
    public void addArmorPlates(int count) { this.armorPlates += count; }
    public int getBombs() { return bombs; }
    public void addBombs(int count) { this.bombs += count; }

    // Weapon Slots
    public Weapon getSlot1Weapon() { return slot1Weapon; }
    public void setSlot1Weapon(Weapon slot1Weapon) { this.slot1Weapon = slot1Weapon; }
    public Weapon getSlot2Weapon() { return slot2Weapon; }
    public void setSlot2Weapon(Weapon slot2Weapon) { this.slot2Weapon = slot2Weapon; }
    public Weapon getMeleeWeapon() { return meleeWeapon; }
    public void setMeleeWeapon(Weapon meleeWeapon) { this.meleeWeapon = meleeWeapon; }
    public int getActiveSlot() { return activeSlot; }
}
