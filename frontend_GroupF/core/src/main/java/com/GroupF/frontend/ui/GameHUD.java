package com.GroupF.frontend.ui;

import com.GroupF.frontend.objects.inventory.Inventory;
import com.GroupF.frontend.objects.weapons.Weapon;
import com.GroupF.frontend.observers.PlayerObserver;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

/**
 * Observer Pattern Implementation:
 * Displays real-time HUD bars for Health, Stamina, Armor, Ammo, and Material counters.
 */
public class GameHUD implements PlayerObserver {
    private int currentHp = 100;
    private int maxHp = 100;

    private float currentStamina = 100f;
    private float maxStamina = 100f;

    private int currentArmor = 0;
    private int maxArmor = 100;

    private int currentAmmo = 0;
    private int maxAmmo = 0;

    private String equippedWeaponName = "Knife";
    private int activeSlot = 3;

    private int metalParts = 0;
    private int cloth = 0;
    private int gunpowder = 0;
    private int wood = 0;
    private int medkits = 0;
    private int armorPlates = 0;
    private int bombs = 0;

    private final BitmapFont font = new BitmapFont();

    @Override
    public void onHealthChanged(int currentHp, int maxHp) {
        this.currentHp = currentHp;
        this.maxHp = maxHp;
    }

    @Override
    public void onStaminaChanged(float currentStamina, float maxStamina) {
        this.currentStamina = currentStamina;
        this.maxStamina = maxStamina;
    }

    @Override
    public void onArmorChanged(int currentArmor, int maxArmor) {
        this.currentArmor = currentArmor;
        this.maxArmor = maxArmor;
    }

    @Override
    public void onAmmoChanged(int currentAmmo, int maxAmmo, int reserveAmmo) {
        this.currentAmmo = currentAmmo;
        this.maxAmmo = maxAmmo;
    }

    @Override
    public void onWeaponEquipped(Weapon weapon, int slotIndex) {
        this.equippedWeaponName = (weapon != null) ? weapon.getName() : "None";
        this.activeSlot = slotIndex;
    }

    @Override
    public void onInventoryUpdated(Inventory inventory) {
        if (inventory != null) {
            this.metalParts = inventory.getMetalParts();
            this.cloth = inventory.getCloth();
            this.gunpowder = inventory.getGunpowder();
            this.wood = inventory.getWood();
            this.medkits = inventory.getMedkits();
            this.armorPlates = inventory.getArmorPlates();
            this.bombs = inventory.getBombs();
        }
    }

    public void render(ShapeRenderer shapeRenderer, SpriteBatch batch, float screenWidth, float screenHeight) {
        // 1. Render Status Bars via ShapeRenderer
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        float barX = 20f;
        float barWidth = 200f;
        float barHeight = 16f;

        // --- Health Bar ---
        float hpY = screenHeight - 35f;
        shapeRenderer.setColor(Color.DARK_GRAY);
        shapeRenderer.rect(barX, hpY, barWidth, barHeight);
        float hpPct = Math.max(0f, (float) currentHp / maxHp);
        shapeRenderer.setColor(Color.RED);
        shapeRenderer.rect(barX, hpY, barWidth * hpPct, barHeight);

        // --- Stamina Bar ---
        float staminaY = screenHeight - 60f;
        shapeRenderer.setColor(Color.DARK_GRAY);
        shapeRenderer.rect(barX, staminaY, barWidth, barHeight);
        float staminaPct = Math.max(0f, currentStamina / maxStamina);
        shapeRenderer.setColor(Color.ORANGE);
        shapeRenderer.rect(barX, staminaY, barWidth * staminaPct, barHeight);

        // --- Armor Bar ---
        float armorY = screenHeight - 85f;
        shapeRenderer.setColor(Color.DARK_GRAY);
        shapeRenderer.rect(barX, armorY, barWidth, barHeight);
        float armorPct = Math.max(0f, (float) currentArmor / maxArmor);
        shapeRenderer.setColor(Color.CYAN);
        shapeRenderer.rect(barX, armorY, barWidth * armorPct, barHeight);

        shapeRenderer.end();

        // 2. Render Text Stats & Inventory via SpriteBatch
        batch.begin();
        font.setColor(Color.WHITE);
        font.draw(batch, "HP: " + currentHp + " / " + maxHp, barX + barWidth + 10f, hpY + 13f);
        font.draw(batch, "Stamina: " + (int) currentStamina + " / " + (int) maxStamina, barX + barWidth + 10f, staminaY + 13f);
        font.draw(batch, "Armor: " + currentArmor + " / " + maxArmor, barX + barWidth + 10f, armorY + 13f);

        // Equipped Weapon
        font.draw(batch, "Equipped [Slot " + activeSlot + "]: " + equippedWeaponName +
                (maxAmmo > 0 ? " (Ammo: " + currentAmmo + " / " + maxAmmo + ")" : " (Melee)"),
                barX, screenHeight - 115f);

        // Materials & Consumables Summary
        String matStr = String.format("Materials: Wood: %d | Metal: %d | Cloth: %d | Gunpowder: %d",
                wood, metalParts, cloth, gunpowder);
        font.draw(batch, matStr, barX, screenHeight - 140f);

        String conStr = String.format("Consumables: [Q] Medkits: %d | Armor Plates: %d | [G] Bombs: %d",
                medkits, armorPlates, bombs);
        font.draw(batch, conStr, barX, screenHeight - 160f);

        font.draw(batch, "Controls: WASD (Move) | SHIFT (Sprint) | Left-Click (Shoot/Swing) | 1,2 (Guns) | 3 (Melee) | Q (Heal) | G (Bomb)",
                barX, 30f);
        batch.end();
    }

    public void dispose() {
        font.dispose();
    }
}
