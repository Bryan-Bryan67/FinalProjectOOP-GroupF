package com.GroupF.frontend.objects.weapons;

import com.GroupF.frontend.objects.weapons.strategies.*;

/**
 * Factory Pattern:
 * Centralizes creation of all Melee and Ranged weapons with their specific stats and attack strategies.
 */
public class WeaponFactory {
    public enum WeaponId {
        KNIFE,
        BASEBALL_BAT,
        KATANA,
        PISTOL,
        AK47,
        SHOTGUN,
        SNIPER
    }

    public static Weapon createWeapon(WeaponId id) {
        return switch (id) {
            case KNIFE -> createKnife();
            case BASEBALL_BAT -> createBaseballBat();
            case KATANA -> createKatana();
            case PISTOL -> createPistol();
            case AK47 -> createAK47();
            case SHOTGUN -> createShotgun();
            case SNIPER -> createSniper();
        };
    }

    // --- Melee Weapons ---
    public static MeleeWeapon createKnife() {
        return new MeleeWeapon("Knife", 25, 45f, 0.35f);
    }

    public static MeleeWeapon createBaseballBat() {
        return new MeleeWeapon("Baseball Bat", 45, 65f, 0.45f);
    }

    public static MeleeWeapon createKatana() {
        return new MeleeWeapon("Katana", 70, 80f, 0.40f);
    }

    // --- Ranged Weapons ---
    public static RangedWeapon createPistol() {
        return new RangedWeapon("Pistol", 30, 450f, 0.25f, 8, 0, false, new SingleShotStrategy());
    }

    public static RangedWeapon createAK47() {
        return new RangedWeapon("AK-47", 35, 550f, 0.12f, 30, 1, true, new AutomaticFireStrategy());
    }

    public static RangedWeapon createShotgun() {
        return new RangedWeapon("Shotgun", 18, 380f, 0.70f, 8, 0, false, new SpreadShotStrategy());
    }

    public static RangedWeapon createSniper() {
        return new RangedWeapon("Sniper", 180, 950f, 1.2f, 5, 2, false, new PiercingShotStrategy());
    }
}
